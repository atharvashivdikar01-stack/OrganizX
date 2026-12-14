
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.io.FileInputStream;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class FileOrganizer {

    private static final String HISTORY_FILE = "organizx_history.txt";

    // Organization Report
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

            result.append("\nTotal Files Moved: ")
                    .append(getTotalMoved());

            result.append("\nSkipped Files: ")
                    .append(skipped);

            result.append("\nErrors: ")
                    .append(errors);

            return result.toString();
        }
    }

    // Identify file category
    private static String getCategory(String fileName) {

        String name = fileName.toLowerCase();

        if (name.endsWith(".jpg") || name.endsWith(".jpeg") ||
                name.endsWith(".png") || name.endsWith(".gif") ||
                name.endsWith(".bmp") || name.endsWith(".webp") ||
                name.endsWith(".svg") || name.endsWith(".tiff")) {

            return "Images";
        }

        if (name.endsWith(".pdf") ||
                name.endsWith(".docx") ||
                name.endsWith(".doc") || name.endsWith(".txt") ||
                name.endsWith(".xlsx") || name.endsWith(".xls") ||
                name.endsWith(".pptx") || name.endsWith(".ppt") ||
                name.endsWith(".csv") || name.endsWith(".rtf")) {

            return "Documents";
        }

        if (name.endsWith(".mp4") ||
                name.endsWith(".mkv") ||
                name.endsWith(".avi") || name.endsWith(".mov") ||
                name.endsWith(".wmv") || name.endsWith(".webm") ||
                name.endsWith(".flv")) {

            return "Videos";
        }

        if (name.endsWith(".mp3") ||
                name.endsWith(".wav") || name.endsWith(".aac") ||
                name.endsWith(".flac") || name.endsWith(".ogg") ||
                name.endsWith(".m4a")) {

            return "Music";
        }

        return "Others";
    }

    // Organize files in the selected folder and its subfolders.
    public static OrganizationReport organize(File folder) {
        OrganizationReport report = new OrganizationReport();
        if (folder == null || !folder.isDirectory()) {
            report.errors++;
            return report;
        }
        organizeRecursively(folder, report);
        saveHistory(folder, report);
        return report;
    }

    private static void organizeRecursively(File folder, OrganizationReport report) {
        File[] files = folder.listFiles();
        if (files == null) {
            report.errors++;
            return;
        }
        for (File file : files) {
            if (file.isDirectory()) {
                String dirName = file.getName();
                if (!dirName.equals("Images") && !dirName.equals("Documents") &&
                    !dirName.equals("Videos") && !dirName.equals("Music") &&
                    !dirName.equals("Others")) {
                    organizeRecursively(file, report);
                }
                continue;
            }
            try {
                String category = getCategory(file.getName());
                File categoryFolder = new File(folder, category);
                if (!categoryFolder.exists() && !categoryFolder.mkdirs()) {
                    report.errors++;
                    continue;
                }
                File destination = new File(categoryFolder, file.getName());
                if (destination.exists()) {
                    report.skipped++;
                    continue;
                }
                Files.move(file.toPath(), destination.toPath());
                report.counts.put(category, report.counts.get(category) + 1);
            } catch (Exception e) {
                report.errors++;
                System.out.println("Error organizing " + file.getName() + ": " + e.getMessage());
            }
        }
    }

    // Save history to text file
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
                    "Unable to save text history: " + e.getMessage()
            );
        }
    }

    // Search files
    public static List<File> searchFiles(
            File folder,
            String keyword) {

        List<File> results = new ArrayList<>();

        if (folder == null || !folder.exists()) {
            return results;
        }

        File[] files = folder.listFiles();

        if (files == null) {
            return results;
        }

        for (File file : files) {

            if (file.isDirectory()) {

                results.addAll(searchFiles(file, keyword));

            } else if (file.getName().toLowerCase()
                    .contains(keyword.toLowerCase())) {

                results.add(file);
            }
        }

        return results;
    }

    // Find duplicate files
    public static List<String> findDuplicates(File folder) {

        List<String> duplicates = new ArrayList<>();

        Map<String, List<File>> fileMap = new HashMap<>();

        if (folder == null || !folder.exists()) {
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

    // Find file hashes recursively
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
                            hash,
                            key -> new ArrayList<>()
                    ).add(file);

                } catch (Exception e) {

                    System.out.println(
                            "Unable to check: " + file.getName()
                    );
                }
            }
        }
    }

    // Generate SHA-256 hash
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

    // Read text history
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

    // Get file statistics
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

    // Count files recursively
    private static void countFiles(
            File folder,
            Map<String, Integer> statistics) {

        if (folder == null || !folder.exists()) {
            return;
        }

        File[] files = folder.listFiles();

        if (files == null) {
            return;
        }

        for (File file : files) {

            if (file.isDirectory()) {

                countFiles(file, statistics);

            } else {

                String category = getCategory(file.getName());

                statistics.put(
                        category,
                        statistics.get(category) + 1
                );
            }
        }
    }
}
