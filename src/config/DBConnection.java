package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Cung cấp kết nối JDBC dùng chung cho các lớp truy cập dữ liệu. */
public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/hau?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Bangkok";
    private static final String USER = "root";
    private static final String PASSWORD = "";


    /** Giữ khóa theo tên nghiệp vụ trên kết nối hiện tại
     * để các yêu cầu tạo mã không chạy đồng thời.
     * MySQL nhả khóa khi kết nối đóng. */
    public static void lockCreation(Connection conn, String entity) throws SQLException {
        try (var ps = conn.prepareStatement("SELECT GET_LOCK(CONCAT(DATABASE(), '.', ?), 5)")) {
            ps.setString(1, entity);
            try (var result = ps.executeQuery()) {
                if (!result.next() || result.getInt(1) != 1)
                    throw new SQLException("Đang có yêu cầu khác. Vui lòng thử lại.");
            }
        }
    }

    /** Mở kết nối MySQL.
     * Tham số JVM ktx.jdbc.url cho phép đổi cơ sở dữ liệu,
     * ví dụ khi chạy kiểm thử tích hợp. */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(System.getProperty("ktx.jdbc.url", URL), USER, PASSWORD);
    }
}
