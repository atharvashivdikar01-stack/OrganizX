import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DatabaseManager {
    public static boolean initializeDatabase() {
        String users = "CREATE TABLE IF NOT EXISTS users (user_id INT AUTO_INCREMENT PRIMARY KEY, username VARCHAR(50) UNIQUE NOT NULL, password VARCHAR(255) NOT NULL, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";
        String history = "CREATE TABLE IF NOT EXISTS organization_history (history_id INT AUTO_INCREMENT PRIMARY KEY, username VARCHAR(50), folder_path VARCHAR(500), images INT DEFAULT 0, documents INT DEFAULT 0, videos INT DEFAULT 0, music INT DEFAULT 0, others INT DEFAULT 0, total_files INT DEFAULT 0, skipped_files INT DEFAULT 0, error_files INT DEFAULT 0, organization_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";
        try (Connection c = DBConnection.getConnection()) {
            if (c == null) return false;
            try (PreparedStatement a = c.prepareStatement(users); PreparedStatement b = c.prepareStatement(history)) { a.executeUpdate(); b.executeUpdate(); }
            return true;
        } catch (SQLException e) { System.out.println("Database setup error: " + e.getMessage()); return false; }
    }

    public static boolean saveHistory(String username, String folderPath, int images, int documents, int videos, int music, int others, int totalFiles, int skippedFiles, int errorFiles) {
        String sql = "INSERT INTO organization_history (username, folder_path, images, documents, videos, music, others, total_files, skipped_files, error_files) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, username); ps.setString(2, folderPath); ps.setInt(3, images); ps.setInt(4, documents); ps.setInt(5, videos); ps.setInt(6, music); ps.setInt(7, others); ps.setInt(8, totalFiles); ps.setInt(9, skippedFiles); ps.setInt(10, errorFiles);
                return ps.executeUpdate() == 1;
            }
        } catch (SQLException e) { System.out.println("Database save error: " + e.getMessage()); return false; }
    }

    public static String getHistoryFromDatabase(String username, String date) {
        boolean filterDate = date != null && !date.trim().isEmpty();
        String sql = "SELECT * FROM organization_history WHERE username = ?" + (filterDate ? " AND DATE(organization_date) = ?" : "") + " ORDER BY organization_date DESC";
        StringBuilder out = new StringBuilder();
        try (Connection c = DBConnection.getConnection()) {
            if (c == null) return "Database connection failed. Check XAMPP MySQL and Connector/J.";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, username); if (filterDate) ps.setString(2, date.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        out.append("History ID: ").append(rs.getInt("history_id")).append("\nFolder: ").append(rs.getString("folder_path"))
                           .append("\nImages: ").append(rs.getInt("images")).append(" | Documents: ").append(rs.getInt("documents"))
                           .append(" | Videos: ").append(rs.getInt("videos")).append(" | Music: ").append(rs.getInt("music"))
                           .append(" | Others: ").append(rs.getInt("others")).append("\nTotal: ").append(rs.getInt("total_files"))
                           .append(" | Skipped: ").append(rs.getInt("skipped_files")).append(" | Errors: ").append(rs.getInt("error_files"))
                           .append("\nDate: ").append(rs.getTimestamp("organization_date")).append("\n----------------------------------------\n\n");
                    }
                }
            }
        } catch (SQLException e) { return "Unable to retrieve history: " + e.getMessage(); }
        return out.length() == 0 ? "No history found for this user/filter." : out.toString();
    }
}
