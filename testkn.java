package config;

import java.sql.*;


public class testkn {
    public static void main(String[] args) throws SQLException {
        String sql = "SELECT MaPhong, TenPhong, SucChua, DonGiaThang FROM PHONG";
        try (Connection conn = DBconnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("Kết nối CSDL hau thành công!");
            while (rs.next()) {
                System.out.printf("%-6s | %-22s | %d người | %,.0f đ%n",
                        rs.getString("MaPhong"),
                        rs.getString("TenPhong"),
                        rs.getInt("SucChua"),
                        rs.getDouble("DonGiaThang"));
            }
        }
    }
}
