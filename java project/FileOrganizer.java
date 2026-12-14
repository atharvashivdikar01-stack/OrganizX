
import java.io.File;
import java.io.IOException;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Base64;
import java.util.UUID;
import java.util.zip.ZipFile;

public class FileOrganizer {

    private static final String HISTORY_FILE = "organizx_history.txt";
    private static final String UNDO_FILE = "organizx_undo_history.txt";

    // ORGANIZATION REPORT

    public static class OrganizationReport {

        public Map<String, Integer> counts = new LinkedHashMap<>();
        public int skipped = 0;
        public int errors = 0;

        public OrganizationReport() {
            counts.put("Images", 0);
            counts.put("Documents", 0);
            counts.put("Videos", 0);
            counts.put("Music", 0);
            counts.put("Others", 0);
        }

        public int getTotalMoved() {
            int total = 0;
            for (int count : counts.values()) {
                total += count;
            }
            return total;
        }

        public String getReport() {

            StringBuilder result = new StringBuilder();

            result.append("ORGANIZATION REPORT\n\n");

            for (Map.Entry<String, Integer> entry : counts.entrySet()) {
                result.append(entry.getKey())
                      .append(": ")
                      .append(entry.getValue())
                      .append("\n");
            }

            result.append("\nTotal Files Moved: ").append(getTotalMoved());
            result.append("\nSkipped Files: ").append(skipped);
            result.append("\nErrors: ").append(errors);

            return result.toString();
        }
    }

    // CHECK STRING SIGNATURE

    private static boolean startsWith(
            byte[] data, int length, String signature) {

        byte[] expected = signature.getBytes(StandardCharsets.US_ASCII);

        if (length < expected.length) {
            return false;
        }

        for (int i = 0; i < expected.length; i++) {
            if (data[i] != expected[i]) {
                return false;
            }
        }

        return true;
    }

    // CHECK BYTE SIGNATURE

    private static boolean startsWith(
            byte[] data, int length, byte[] signature) {

        if (length < signature.length) {
            return false;
        }

        for (int i = 0; i < signature.length; i++) {
            if (data[i] != signature[i]) {
                return false;
            }
        }

        return true;
    }

    // DETECT ZIP-BASED OFFICE DOCUMENTS

    private static String getOfficeCategory(File file) {

        try (ZipFile zip = new ZipFile(file)) {

            if (zip.getEntry("word/document.xml") != null ||
                zip.getEntry("xl/workbook.xml") != null ||
                zip.getEntry("ppt/presentation.xml") != null) {

                return "Documents";
            }

        } catch (Exception e) {
            System.out.println("Office file check failed: " + file.getName());
        }

        return "Others";
    }

    // IDENTIFY ACTUAL FILE CATEGORY

    private static String getCategory(File file) {

        String name = file.getName().toLowerCase();

        try (InputStream input = new FileInputStream(file)) {

            byte[] header = new byte[16];
            int length = input.read(header);

            if (length >= 4) {

                // PDF
                if (startsWith(header, length, "%PDF-")) {
                    return "Documents";
                }

                // JPEG
                if ((header[0] & 0xFF) == 0xFF &&
                    (header[1] & 0xFF) == 0xD8 &&
                    (header[2] & 0xFF) == 0xFF) {
                    return "Images";
                }

                // PNG
                if (startsWith(header, length,
                        new byte[]{(byte)137, 80, 78, 71, 13, 10, 26, 10})) {
                    return "Images";
                }

                // GIF
                if (startsWith(header, length, "GIF87a") ||
                    startsWith(header, length, "GIF89a")) {
                    return "Images";
                }

                // BMP
                if (startsWith(header, length, "BM")) {
                    return "Images";
                }

                // TIFF
                if ((header[0] == 'I' && header[1] == 'I' &&
                     header[2] == 42 && header[3] == 0) ||
                    (header[0] == 'M' && header[1] == 'M' &&
                     header[2] == 0 && header[3] == 42)) {
                    return "Images";
                }

                // WEBP
                if (length >= 12 &&
                    startsWith(header, length, "RIFF") &&
                    header[8] == 'W' && header[9] == 'E' &&
                    header[10] == 'B' && header[11] == 'P') {
                    return "Images";
                }

                // WAV
                if (length >= 12 &&
                    startsWith(header, length, "RIFF") &&
                    header[8] == 'W' && header[9] == 'A' &&
                    header[10] == 'V' && header[11] == 'E') {
                    return "Music";
                }

                // AVI
                if (length >= 12 &&
                    startsWith(header, length, "RIFF") &&
                    header[8] == 'A' && header[9] == 'V' &&
                    header[10] == 'I') {
                    return "Videos";
                }

                // FLAC
                if (startsWith(header, length, "fLaC")) {
                    return "Music";
                }

                // OGG
                if (startsWith(header, length, "OggS")) {
                    return "Music";
                }

                // MP3
                if (startsWith(header, length, "ID3") ||
                    ((header[0] & 0xFF) == 0xFF &&
                     (header[1] & 0xE0) == 0xE0)) {
                    return "Music";
                }

                // FLV
                if (startsWith(header, length, "FLV")) {
                    return "Videos";
                }

                // MP4 / MOV / M4A
                if (length >= 12 &&
                    header[4] == 'f' && header[5] == 't' &&
                    header[6] == 'y' && header[7] == 'p') {

                    if (name.endsWith(".m4a")) {
                        return "Music";
                    }

                    return "Videos";
                }

                // ZIP-BASED OFFICE FILES
                if ((header[0] & 0xFF) == 0x50 &&
                    (header[1] & 0xFF) == 0x4B) {
                    return getOfficeCategory(file);
                }
            }

        } catch (Exception e) {
            System.out.println("File detection error: " + file.getName());
        }

        // FALLBACK FOR FORMATS WITHOUT CHECKED SIGNATURES

        if (name.endsWith(".doc") || name.endsWith(".xls") ||
            name.endsWith(".ppt") || name.endsWith(".txt") ||
            name.endsWith(".csv") || name.endsWith(".rtf")) {
            return "Documents";
        }

        if (name.endsWith(".pdf") || name.endsWith(".docx") ||
            name.endsWith(".xlsx") || name.endsWith(".pptx")) {
            return "Documents";
        }

        if (name.endsWith(".jpg") || name.endsWith(".jpeg") ||
            name.endsWith(".png") || name.endsWith(".gif") ||
            name.endsWith(".bmp") || name.endsWith(".webp") ||
            name.endsWith(".svg") || name.endsWith(".tiff")) {
            return "Images";
        }

        if (name.endsWith(".mp3") || name.endsWith(".wav") ||
            name.endsWith(".aac") || name.endsWith(".flac") ||
            name.endsWith(".ogg") || name.endsWith(".m4a")) {
            return "Music";
        }

        if (name.endsWith(".mp4") || name.endsWith(".mkv") ||
            name.endsWith(".avi") || name.endsWith(".mov") ||
            name.endsWith(".wmv") || name.endsWith(".webm") ||
            name.endsWith(".flv")) {
            return "Videos";
        }

        return "Others";
    }

    // ORGANIZE FILES

    public static OrganizationReport organize(File folder) {

        OrganizationReport report = new OrganizationReport();

        if (folder == null || !folder.isDirectory()) {
            report.errors++;
            return report;
        }

        String batchId = UUID.randomUUID().toString();

        organizeRecursively(folder, report, batchId);

        saveHistory(folder, report);

        return report;
    }

    private static void organizeRecursively(
            File folder,
            OrganizationReport report,
            String batchId) {

        File[] files = folder.listFiles();

        if (files == null) {
            report.errors++;
            return;
        }

        for (File file : files) {

            if (file.isDirectory()) {

                String dirName = file.getName();

                if (!dirName.equals("Images") &&
                    !dirName.equals("Documents") &&
                    !dirName.equals("Videos") &&
                    !dirName.equals("Music") &&
                    !dirName.equals("Others")) {

                    organizeRecursively(file, report, batchId);
                }

                continue;
            }

            try {

                String category = getCategory(file);

                File categoryFolder = new File(folder, category);

                if (!categoryFolder.exists() &&
                    !categoryFolder.mkdirs()) {
                    report.errors++;
                    continue;
                }

                File destination = new File(categoryFolder, file.getName());

                if (destination.exists()) {
                    report.skipped++;
                    continue;
                }

                Files.move(file.toPath(), destination.toPath());

                try {

                    saveUndoRecord(
                            batchId,
                            file.getAbsolutePath(),
                            destination.getAbsolutePath()
                    );

                } catch (IOException historyError) {

                    try {
                        Files.move(destination.toPath(), file.toPath());
                    } catch (IOException restoreError) {
                        System.out.println(restoreError.getMessage());
                    }

                    report.errors++;
                    continue;
                }

                report.counts.put(
                        category,
                        report.counts.get(category) + 1
                );

            } catch (Exception e) {

                report.errors++;

                System.out.println(
                        "Error organizing " + file.getName()
                        + ": " + e.getMessage()
                );
            }
        }
    }

    // SAVE UNDO RECORD

    private static void saveUndoRecord(
            String batchId,
            String originalPath,
            String newPath) throws IOException {

        String original = Base64.getEncoder().encodeToString(
                originalPath.getBytes(StandardCharsets.UTF_8));

        String destination = Base64.getEncoder().encodeToString(
                newPath.getBytes(StandardCharsets.UTF_8));

        String record = batchId + "|" + original + "|" +
                destination + System.lineSeparator();

        Files.write(
                Paths.get(UNDO_FILE),
                record.getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        );
    }

    // UNDO ORGANIZATION

    public static String undoLastOrganization() {

        Path undoPath = Paths.get(UNDO_FILE);

        if (!Files.exists(undoPath)) {
            return "No organization history available to undo.";
        }

        try {

            List<String> records = Files.readAllLines(
                    undoPath, StandardCharsets.UTF_8);

            if (records.isEmpty()) {
                return "No organization history available to undo.";
            }

            String lastBatchId = null;

            for (int i = records.size() - 1; i >= 0; i--) {

                String[] parts = records.get(i).split("\\|", -1);

                if (parts.length == 3) {
                    lastBatchId = parts[0];
                    break;
                }
            }

            if (lastBatchId == null) {
                return "No valid undo records found.";
            }

            int restored = 0;
            int failed = 0;

            List<String> remainingRecords = new ArrayList<>();

            for (int i = records.size() - 1; i >= 0; i--) {

                String record = records.get(i);
                String[] parts = record.split("\\|", -1);

                if (parts.length != 3 ||
                    !parts[0].equals(lastBatchId)) {

                    remainingRecords.add(0, record);
                    continue;
                }

                try {

                    String originalPath = new String(
                            Base64.getDecoder().decode(parts[1]),
                            StandardCharsets.UTF_8);

                    String newPath = new String(
                            Base64.getDecoder().decode(parts[2]),
                            StandardCharsets.UTF_8);

                    Path original = Paths.get(originalPath);
                    Path destination = Paths.get(newPath);

                    if (!Files.exists(destination) ||
                        Files.exists(original)) {

                        failed++;
                        remainingRecords.add(0, record);
                        continue;
                    }

                    Path parent = original.getParent();

                    if (parent != null) {
                        Files.createDirectories(parent);
                    }

                    Files.move(destination, original);
                    restored++;

                } catch (Exception e) {

                    failed++;
                    remainingRecords.add(0, record);
                }
            }

            Files.write(
                    undoPath,
                    remainingRecords,
                    StandardCharsets.UTF_8
            );

            return "UNDO RESULT\n\n"
                    + "Files Restored: " + restored + "\n"
                    + "Files Not Restored: " + failed;

        } catch (Exception e) {
            return "Unable to undo organization: " + e.getMessage();
        }
    }

    // SAVE HISTORY

    private static void saveHistory(
            File folder,
            OrganizationReport report) {

        try {

            DateTimeFormatter formatter =
                    DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

            String date = LocalDateTime.now().format(formatter);

            StringBuilder data = new StringBuilder();

            data.append("\n====================================\n");
            data.append("ORGANIZX ORGANIZATION HISTORY\n");
            data.append("Date: ").append(date).append("\n");
            data.append("Folder: ")
                    .append(folder.getAbsolutePath())
                    .append("\n");

            data.append(report.getReport()).append("\n");

            Files.write(
                    Paths.get(HISTORY_FILE),
                    data.toString().getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );

        } catch (IOException e) {
            System.out.println(
                    "Unable to save history: " + e.getMessage());
        }
    }

    // SEARCH FILES

    public static List<File> searchFiles(File folder, String keyword) {

        List<File> results = new ArrayList<>();

        if (folder == null || !folder.exists() ||
            !folder.isDirectory()) {
            return results;
        }

        if (keyword == null || keyword.trim().isEmpty()) {
            return results;
        }

        String search = keyword.trim().toLowerCase();

        searchFilesRecursively(folder, search, results);

        return results;
    }

    private static void searchFilesRecursively(
            File folder,
            String keyword,
            List<File> results) {

        File[] files = folder.listFiles();

        if (files == null) {
            return;
        }

        for (File file : files) {

            if (file.isDirectory()) {
                searchFilesRecursively(file, keyword, results);
            } else if (file.getName().toLowerCase().contains(keyword)) {
                results.add(file);
            }
        }
    }

    // FIND DUPLICATES

    public static List<String> findDuplicates(File folder) {

        List<String> duplicates = new ArrayList<>();
        Map<String, List<File>> fileMap = new HashMap<>();

        if (folder == null || !folder.exists() ||
            !folder.isDirectory()) {
            return duplicates;
        }

        findFilesAndHashes(folder, fileMap);

        for (Map.Entry<String, List<File>> entry : fileMap.entrySet()) {

            List<File> matchingFiles = entry.getValue();

            if (matchingFiles.size() > 1) {

                duplicates.add("Duplicate group:");

                for (File file : matchingFiles) {
                    duplicates.add(file.getAbsolutePath());
                }

                duplicates.add("");
            }
        }

        return duplicates;
    }

    private static void findFilesAndHashes(
            File folder,
            Map<String, List<File>> fileMap) {

        File[] files = folder.listFiles();

        if (files == null) {
            return;
        }

        for (File file : files) {

            if (file.isDirectory()) {
                findFilesAndHashes(file, fileMap);
            } else {

                try {

                    String hash = getFileHash(file);

                    fileMap.computeIfAbsent(
                            hash, key -> new ArrayList<>()
                    ).add(file);

                } catch (Exception e) {
                    System.out.println(
                            "Unable to check: " + file.getName());
                }
            }
        }
    }

    // SHA-256 HASH

    private static String getFileHash(File file) throws Exception {

        MessageDigest digest = MessageDigest.getInstance("SHA-256");

        byte[] buffer = new byte[8192];

        try (InputStream input = new FileInputStream(file)) {

            int bytesRead;

            while ((bytesRead = input.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }
        }

        byte[] hashBytes = digest.digest();

        StringBuilder result = new StringBuilder();

        for (byte b : hashBytes) {
            result.append(String.format("%02x", b & 0xff));
        }

        return result.toString();
    }

    // READ HISTORY

    public static String getHistory() {

        try {

            Path path = Paths.get(HISTORY_FILE);

            if (!Files.exists(path)) {
                return "No text history found.";
            }

            byte[] data = Files.readAllBytes(path);

            return new String(data, StandardCharsets.UTF_8);

        } catch (IOException e) {
            return "Unable to read history: " + e.getMessage();
        }
    }

    // GET STATISTICS

    public static Map<String, Integer> getStatistics(File folder) {

        Map<String, Integer> statistics = new LinkedHashMap<>();

        statistics.put("Images", 0);
        statistics.put("Documents", 0);
        statistics.put("Videos", 0);
        statistics.put("Music", 0);
        statistics.put("Others", 0);

        countFiles(folder, statistics);

        return statistics;
    }

    // COUNT FILES

    private static void countFiles(
            File folder,
            Map<String, Integer> statistics) {

        if (folder == null || !folder.exists() ||
            !folder.isDirectory()) {
            return;
        }

        File[] files = folder.listFiles();

        if (files == null) {
            return;
        }

        for (File file : files) {

            if (file.isDirectory()) {

                String folderName = file.getName();

                if (folderName.equals("Images") ||
                    folderName.equals("Documents") ||
                    folderName.equals("Videos") ||
                    folderName.equals("Music") ||
                    folderName.equals("Others")) {
                    continue;
                }

                countFiles(file, statistics);

            } else {

                String category = getCategory(file);

                statistics.put(
                        category,
                        statistics.get(category) + 1
                );
            }
        }
    }
}
