package decorator;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class CachedDocument extends AbstractDecorator{
    private final String gcsPath;
    private static final String DB_URL = "jdbc:sqlite:cache.db";

    public CachedDocument(Document smartDocument, String gcsPath) {
        super(smartDocument);
        this.gcsPath = gcsPath;
        initDb();
    }

    private void initDb() {
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            String sql = "CREATE TABLE IF NOT EXISTS doc_cache " +
                    "(path TEXT PRIMARY KEY, content TEXT)";
            stmt.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public String parse() {
        String cachedResult = getFromCache(gcsPath);
        if (cachedResult != null) {
            System.out.println("Returning content from Local Cache.");
            return cachedResult;
        }

        System.out.println("Cache miss. calling Google Cloud Vision...");
        String parsedContent = super.parse();

        saveToCache(gcsPath, parsedContent);

        return parsedContent;
    }

    private String getFromCache(String path) {
        String sql = "SELECT content FROM doc_cache WHERE path = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, path);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("content");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private void saveToCache(String path, String content) {
        String sql = "INSERT INTO doc_cache(path, content) VALUES(?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, path);
            pstmt.setString(2, content);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
