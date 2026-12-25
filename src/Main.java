import Database.DBConnection;

import java.sql.*;

public class Main {
    public static void main(String[] args) {
        String[] bang = {"PHONG", "SINHVIEN", "NHANVIEN", "HOPDONG", "HOADON"};

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement()) {

            System.out.println("Kết nối thành công!");
            for (String b : bang) {
                try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + b)) {
                    rs.next();
                    System.out.println(b + ": " + rs.getInt(1) + " dòng");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}