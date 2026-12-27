package Dao;

import Model.ThongKeTongQuan;
import config.DBConnection;

import java.math.BigDecimal;
import java.sql.*;

/** Tổng hợp số liệu MySQL cho trang tổng quan của nhân viên. */
public class THONGKEDAO {

    // Hàm phụ chạy câu SELECT COUNT(*) để tránh lặp code
    private int dem(Connection conn, String sql) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    // Lấy toàn bộ số liệu tổng quan trong một kết nối
    public ThongKeTongQuan layThongKe() throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            int tongPhong = dem(conn, "SELECT COUNT(*) FROM PHONG");
            int phongConCho = dem(conn, "SELECT COUNT(*) FROM PHONG p WHERE " + PHONGDAO.VACANCY);
            int tongSinhVien = dem(conn, "SELECT COUNT(*) FROM SINHVIEN");
            int hdChoDuyet = dem(conn, "SELECT COUNT(*) FROM HOPDONG WHERE TrangThai = 'Chờ duyệt'");
            int hdDaDuyet = dem(conn, "SELECT COUNT(*) FROM HOPDONG WHERE TrangThai = 'Đã duyệt'");
            int hoaDonChuaTT = dem(conn, "SELECT COUNT(*) FROM HOADON WHERE TrangThaiThanhToan = 'Chưa thanh toán'");

            BigDecimal doanhThu = BigDecimal.ZERO;
            String sqlDoanhThu = """
                    SELECT COALESCE(SUM(TienPhong + TienDien + TienNuoc), 0)
                    FROM HOADON
                    WHERE TrangThaiThanhToan = 'Đã thanh toán'
                    """;
            try (PreparedStatement ps = conn.prepareStatement(sqlDoanhThu);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    doanhThu = rs.getBigDecimal(1);
                }
            }

            return new ThongKeTongQuan(
                    tongPhong, phongConCho, tongSinhVien,
                    hdChoDuyet, hdDaDuyet, hoaDonChuaTT, doanhThu
            );
        }
    }
}
