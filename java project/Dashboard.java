
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public class Dashboard {

    private JFrame frame;

    private JLabel folderLabel;
    private JLabel totalLabel;
    private JLabel imagesLabel;
    private JLabel documentsLabel;
    private JLabel videosLabel;
    private JLabel musicLabel;
    private JLabel othersLabel;
    private JLabel statusLabel;

    private File selectedFolder;
    private String currentUsername = "admin";

    private JButton browseButton;

    private final List<JButton> actionButtons =
            new ArrayList<JButton>();

    private final Color DARK_BLUE = new Color(30, 50, 90);
    private final Color BACKGROUND = new Color(245, 247, 250);
    private final Color WHITE = Color.WHITE;

    public Dashboard() {
        this("admin");
    }

    public Dashboard(String username) {
        this.currentUsername = username;
        createDashboard();
    }

    // CREATE DASHBOARD

    private void createDashboard() {

        frame = new JFrame("OrganizX - Smart File Organizer");

        frame.setSize(1000, 700);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());
        frame.getContentPane().setBackground(BACKGROUND);

        // LEFT SIDEBAR

        JPanel sidebar = new JPanel();

        sidebar.setPreferredSize(new Dimension(210, 700));
        sidebar.setBackground(DARK_BLUE);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(25, 15, 20, 15));

        JLabel logo = new JLabel("OrganizX");
        logo.setFont(new Font("Arial", Font.BOLD, 27));
        logo.setForeground(WHITE);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("SMART FILE ORGANIZER");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 10));
        subtitle.setForeground(Color.LIGHT_GRAY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(subtitle);
        sidebar.add(Box.createVerticalStrut(50));

        addSidebarButton(sidebar, "Dashboard",
                () -> updateStatistics());

        addSidebarButton(sidebar, "Organize Files",
                () -> organizeFiles());

        addSidebarButton(sidebar, "Undo Organization",
                () -> undoOrganization());

        addSidebarButton(sidebar, "Search Files",
                () -> searchFiles());

        addSidebarButton(sidebar, "Duplicate Finder",
                () -> findDuplicates());

        addSidebarButton(sidebar, "History",
                () -> showHistory());

        sidebar.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("OrganizX v1.2");
        footer.setForeground(Color.LIGHT_GRAY);
        footer.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(footer);

        frame.add(sidebar, BorderLayout.WEST);

        // MAIN CONTENT

        JPanel mainPanel = new JPanel();

        mainPanel.setBackground(BACKGROUND);
        mainPanel.setLayout(new BorderLayout(15, 15));
        mainPanel.setBorder(new EmptyBorder(25, 25, 20, 25));

        // HEADER

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BACKGROUND);

        JLabel heading = new JLabel("Dashboard");
        heading.setFont(new Font("Arial", Font.BOLD, 28));
        heading.setForeground(DARK_BLUE);

        JLabel welcome = new JLabel(
                "Welcome, " + currentUsername
                + "! Smart File Organizer");

        welcome.setFont(new Font("Arial", Font.PLAIN, 14));
        welcome.setForeground(Color.GRAY);

        JPanel headingPanel = new JPanel();

        headingPanel.setBackground(BACKGROUND);
        headingPanel.setLayout(
                new BoxLayout(headingPanel, BoxLayout.Y_AXIS));

        headingPanel.add(heading);
        headingPanel.add(Box.createVerticalStrut(5));
        headingPanel.add(welcome);

        header.add(headingPanel, BorderLayout.WEST);

        mainPanel.add(header, BorderLayout.NORTH);

        // CENTER CONTENT

        JPanel centerPanel = new JPanel();

        centerPanel.setBackground(BACKGROUND);
        centerPanel.setLayout(
                new BoxLayout(centerPanel, BoxLayout.Y_AXIS));

        // FOLDER SELECTION

        JPanel folderPanel = new JPanel(
                new BorderLayout(10, 10));

        folderPanel.setBackground(WHITE);
        folderPanel.setBorder(
                new EmptyBorder(18, 18, 18, 18));

        folderPanel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 100));

        JLabel folderTitle = new JLabel("Selected Folder");

        folderTitle.setFont(
                new Font("Arial", Font.BOLD, 16));

        folderTitle.setForeground(DARK_BLUE);

        folderLabel = new JLabel("No folder selected");

        folderLabel.setFont(
                new Font("Arial", Font.PLAIN, 13));

        folderLabel.setForeground(Color.GRAY);

        browseButton = createButton("Browse Folder");

        browseButton.addActionListener(e -> selectFolder());

        folderPanel.add(folderLabel, BorderLayout.CENTER);

        JPanel folderText = new JPanel();

        folderText.setBackground(WHITE);
        folderText.setLayout(
                new BoxLayout(folderText, BoxLayout.Y_AXIS));

        folderText.add(folderTitle);
        folderText.add(Box.createVerticalStrut(8));
        folderText.add(folderLabel);

        folderPanel.add(folderText, BorderLayout.CENTER);
        folderPanel.add(browseButton, BorderLayout.EAST);

        actionButtons.add(browseButton);

        centerPanel.add(folderPanel);
        centerPanel.add(Box.createVerticalStrut(20));

        // STATISTICS TITLE

        JLabel statsTitle = new JLabel("File Statistics");

        statsTitle.setFont(
                new Font("Arial", Font.BOLD, 20));

        statsTitle.setForeground(DARK_BLUE);
        statsTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        centerPanel.add(statsTitle);
        centerPanel.add(Box.createVerticalStrut(12));

        // STATISTICS CARDS

        JPanel statsPanel = new JPanel(
                new GridLayout(2, 3, 12, 12));

        statsPanel.setBackground(BACKGROUND);

        statsPanel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 210));

        totalLabel = addStatCard(statsPanel, "Total Files");
        imagesLabel = addStatCard(statsPanel, "Images");
        documentsLabel = addStatCard(statsPanel, "Documents");
        videosLabel = addStatCard(statsPanel, "Videos");
        musicLabel = addStatCard(statsPanel, "Music");
        othersLabel = addStatCard(statsPanel, "Others");

        centerPanel.add(statsPanel);
        centerPanel.add(Box.createVerticalStrut(25));

        // QUICK ACTIONS

        JLabel actionTitle = new JLabel("Quick Actions");

        actionTitle.setFont(
                new Font("Arial", Font.BOLD, 20));

        actionTitle.setForeground(DARK_BLUE);
        actionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        centerPanel.add(actionTitle);
        centerPanel.add(Box.createVerticalStrut(12));

        JPanel actionPanel = new JPanel(
                new GridLayout(2, 2, 12, 12));

        actionPanel.setBackground(BACKGROUND);

        actionPanel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 130));

        JButton organizeButton = createButton("Organize Files");
        JButton searchButton = createButton("Search Files");
        JButton duplicateButton = createButton("Find Duplicates");
        JButton undoButton = createButton("Undo Organization");

        organizeButton.addActionListener(e -> organizeFiles());
        searchButton.addActionListener(e -> searchFiles());
        duplicateButton.addActionListener(e -> findDuplicates());
        undoButton.addActionListener(e -> undoOrganization());

        actionPanel.add(organizeButton);
        actionPanel.add(searchButton);
        actionPanel.add(duplicateButton);
        actionPanel.add(undoButton);

        actionButtons.add(organizeButton);
        actionButtons.add(searchButton);
        actionButtons.add(duplicateButton);
        actionButtons.add(undoButton);

        centerPanel.add(actionPanel);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // BOTTOM STATUS

        JPanel bottomPanel = new JPanel(new BorderLayout());

        bottomPanel.setBackground(BACKGROUND);

        statusLabel = new JLabel(
                "Ready - Select a folder to get started.");

        statusLabel.setFont(
                new Font("Arial", Font.PLAIN, 12));

        statusLabel.setForeground(DARK_BLUE);

        bottomPanel.add(statusLabel, BorderLayout.WEST);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        frame.add(mainPanel, BorderLayout.CENTER);

        frame.setVisible(true);
    }

    // BACKGROUND TASK HANDLER

    private <T> void runInBackground(
            String message,
            Callable<T> task,
            Consumer<T> onSuccess) {

        setButtonsEnabled(false);
        statusLabel.setText(message);

        SwingWorker<T, Void> worker =
                new SwingWorker<T, Void>() {

            @Override
            protected T doInBackground() throws Exception {
                return task.call();
            }

            @Override
            protected void done() {

                try {

                    T result = get();

                    onSuccess.accept(result);

                } catch (Exception e) {

                    Throwable cause = e.getCause();

                    String error = cause != null
                            ? cause.getMessage()
                            : e.getMessage();

                    JOptionPane.showMessageDialog(
                            frame,
                            "Operation failed:\n" + error,
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );

                    statusLabel.setText("Operation failed.");

                } finally {

                    setButtonsEnabled(true);
                }
            }
        };

        worker.execute();
    }

    private void setButtonsEnabled(boolean enabled) {

        for (JButton button : actionButtons) {
            button.setEnabled(enabled);
        }
    }

    // SIDEBAR BUTTON

    private void addSidebarButton(
            JPanel panel, String name, Runnable action) {

        JButton button = new JButton(name);

        button.setMaximumSize(new Dimension(180, 42));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setBackground(DARK_BLUE);
        button.setForeground(WHITE);

        button.setFont(
                new Font("Arial", Font.BOLD, 13));

        button.setFocusPainted(false);
        button.setBorderPainted(false);

        button.setHorizontalAlignment(
                SwingConstants.LEFT);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        button.addActionListener(e -> action.run());

        panel.add(button);
        panel.add(Box.createVerticalStrut(12));

        actionButtons.add(button);
    }

    // STATISTICS CARD

    private JLabel addStatCard(
            JPanel panel, String title) {

        JPanel card = new JPanel();

        card.setBackground(WHITE);

        card.setLayout(
                new BoxLayout(card, BoxLayout.Y_AXIS));

        card.setBorder(
                new EmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
                new Font("Arial", Font.BOLD, 13));

        titleLabel.setForeground(Color.GRAY);

        JLabel valueLabel = new JLabel("0");

        valueLabel.setFont(
                new Font("Arial", Font.BOLD, 25));

        valueLabel.setForeground(DARK_BLUE);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(valueLabel);

        panel.add(card);

        return valueLabel;
    }

    // BUTTON DESIGN

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setBackground(DARK_BLUE);
        button.setForeground(WHITE);

        button.setFont(
                new Font("Arial", Font.BOLD, 13));

        button.setFocusPainted(false);

        button.setBorder(
                new EmptyBorder(12, 15, 12, 15));

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    // SELECT FOLDER

    private void selectFolder() {

        JFileChooser chooser = new JFileChooser();

        chooser.setFileSelectionMode(
                JFileChooser.DIRECTORIES_ONLY);

        int result = chooser.showOpenDialog(frame);

        if (result == JFileChooser.APPROVE_OPTION) {

            selectedFolder = chooser.getSelectedFile();

            folderLabel.setText(
                    selectedFolder.getAbsolutePath());

            updateStatistics();

            statusLabel.setText(
                    "Folder selected successfully.");
        }
    }

    // UPDATE STATISTICS

    private void updateStatistics() {

        if (selectedFolder == null) {

            JOptionPane.showMessageDialog(
                    frame, "Please select a folder first.");

            return;
        }

        final File folder = selectedFolder;

        runInBackground(
                "Updating file statistics...",

                () -> FileOrganizer.getStatistics(folder),

                stats -> applyStatistics(stats)
        );
    }

    private void applyStatistics(Map<String, Integer> stats) {

        int total = 0;

        for (int count : stats.values()) {
            total += count;
        }

        totalLabel.setText(String.valueOf(total));

        imagesLabel.setText(
                String.valueOf(stats.getOrDefault("Images", 0)));

        documentsLabel.setText(
                String.valueOf(stats.getOrDefault("Documents", 0)));

        videosLabel.setText(
                String.valueOf(stats.getOrDefault("Videos", 0)));

        musicLabel.setText(
                String.valueOf(stats.getOrDefault("Music", 0)));

        othersLabel.setText(
                String.valueOf(stats.getOrDefault("Others", 0)));

        statusLabel.setText("Statistics updated.");
    }

    // ORGANIZE FILES

    private void organizeFiles() {

        if (selectedFolder == null) {

            JOptionPane.showMessageDialog(
                    frame, "Please select a folder first.");

            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                frame,
                "Are you sure you want to organize this folder?",
                "Confirm Organization",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        final File folder = selectedFolder;

        runInBackground(
                "Organizing files... Please wait.",

                () -> {

                    FileOrganizer.OrganizationReport report =
                            FileOrganizer.organize(folder);

                    boolean saved = DatabaseManager.saveHistory(
                            currentUsername,
                            folder.getAbsolutePath(),
                            report.counts.get("Images"),
                            report.counts.get("Documents"),
                            report.counts.get("Videos"),
                            report.counts.get("Music"),
                            report.counts.get("Others"),
                            report.getTotalMoved(),
                            report.skipped,
                            report.errors
                    );

                    Map<String, Integer> stats =
                            FileOrganizer.getStatistics(folder);

                    String message = report.getReport();

                    if (saved) {
                        message += "\nHistory saved in MySQL.";
                    } else {
                        message += "\nWarning: History could not be saved in MySQL.";
                    }

                    return new OperationResult(message, stats);
                },

                result -> {

                    applyStatistics(result.statistics);

                    JOptionPane.showMessageDialog(
                            frame, result.message);

                    statusLabel.setText(
                            "File organization completed.");
                }
        );
    }

    // UNDO ORGANIZATION

    private void undoOrganization() {

        if (selectedFolder == null) {

            JOptionPane.showMessageDialog(
                    frame,
                    "Please select a folder first."
            );

            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                frame,
                "Do you want to restore files to their original locations?",
                "Confirm Undo",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        final File folder = selectedFolder;

        runInBackground(
                "Restoring files... Please wait.",

                () -> {

                    String result =
                            FileOrganizer.undoLastOrganization();

                    Map<String, Integer> stats =
                            FileOrganizer.getStatistics(folder);

                    return new OperationResult(result, stats);
                },

                result -> {

                    applyStatistics(result.statistics);

                    JOptionPane.showMessageDialog(
                            frame,
                            result.message,
                            "Undo Organization",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                    statusLabel.setText(
                            "Undo operation completed.");
                }
        );
    }

    // SEARCH FILES

    private void searchFiles() {

        if (selectedFolder == null) {

            JOptionPane.showMessageDialog(
                    frame, "Please select a folder first.");

            return;
        }

        String keyword = JOptionPane.showInputDialog(
                frame, "Enter file name or keyword:");

        if (keyword == null || keyword.trim().isEmpty()) {
            return;
        }

        final File folder = selectedFolder;
        final String searchKeyword = keyword.trim();

        runInBackground(
                "Searching files... Please wait.",

                () -> {

                    List<File> results =
                            FileOrganizer.searchFiles(
                                    folder, searchKeyword);

                    StringBuilder output = new StringBuilder();

                    if (results.isEmpty()) {

                        output.append("No matching files found.");

                    } else {

                        for (File file : results) {

                            output.append(file.getAbsolutePath());
                            output.append("\n\n");
                        }
                    }

                    return output.toString();
                },

                output -> {

                    showTextWindow(
                            "Search Results", output);

                    statusLabel.setText("Search completed.");
                }
        );
    }

    // FIND DUPLICATES

    private void findDuplicates() {

        if (selectedFolder == null) {

            JOptionPane.showMessageDialog(
                    frame, "Please select a folder first.");

            return;
        }

        final File folder = selectedFolder;

        runInBackground(
                "Checking duplicate files... Please wait.",

                () -> {

                    List<String> duplicates =
                            FileOrganizer.findDuplicates(folder);

                    StringBuilder output = new StringBuilder();

                    if (duplicates.isEmpty()) {

                        output.append("No duplicate files found.");

                    } else {

                        output.append("DUPLICATE FILES FOUND\n\n");

                        for (String duplicate : duplicates) {

                            output.append(duplicate);
                            output.append("\n\n");
                        }
                    }

                    return output.toString();
                },

                output -> {

                    showTextWindow(
                            "Duplicate Finder", output);

                    statusLabel.setText(
                            "Duplicate scan completed.");
                }
        );
    }

    // SHOW HISTORY

    private void showHistory() {

        runInBackground(
                "Loading organization history...",

                () -> DatabaseManager.getHistoryFromDatabase(
                        currentUsername, ""),

                history -> {

                    showTextWindow(
                            "Organization History", history);

                    statusLabel.setText(
                            "Organization history loaded.");
                }
        );
    }

    // TEXT WINDOW

    private void showTextWindow(
            String title, String content) {

        JFrame window = new JFrame(title);

        JTextArea area = new JTextArea(content);

        area.setEditable(false);

        area.setFont(
                new Font("Arial", Font.PLAIN, 13));

        area.setMargin(
                new Insets(10, 10, 10, 10));

        JScrollPane scrollPane =
                new JScrollPane(area);

        window.add(scrollPane);

        window.setSize(650, 450);
        window.setLocationRelativeTo(frame);
        window.setDefaultCloseOperation(
                JFrame.DISPOSE_ON_CLOSE);

        window.setVisible(true);
    }

    // RESULT CLASS

    private static class OperationResult {

        String message;
        Map<String, Integer> statistics;

        OperationResult(
                String message,
                Map<String, Integer> statistics) {

            this.message = message;
            this.statistics = statistics;
        }
    }
}
