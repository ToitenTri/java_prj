package Dao;
import Database.DBConnection;
import Model.PHONG;

import java.sql.*;
import java.util.ArrayList;
public class PHONGDAO {
    // Chuyển một dòng dữ liệu SQL thành đối tượng Phong
    private PHONG mapPhong(ResultSet rs) throws SQLException {
        return new PHONG(
                rs.getString("MaPhong"),
                rs.getString("TenPhong"),
                rs.getString("TenKhu"),
                rs.getString("GioiTinhKhu"),
                rs.getString("LoaiPhong"),
                rs.getInt("SucChua"),
                rs.getBigDecimal("DonGiaThang"),
                rs.getString("TinhTrangPhong")
        );
    }

    // Lấy tất cả phòng
    public ArrayList<PHONG> getAll() throws SQLException {
        ArrayList<PHONG> ds = new ArrayList<>();
        String sql = "SELECT * FROM PHONG";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ds.add(mapPhong(rs));
            }
        }
        return ds;
    }

    // Tìm phòng theo mã
    public PHONG getById(String maPhong) throws SQLException {
        String sql = "SELECT * FROM PHONG WHERE MaPhong = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maPhong);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapPhong(rs);
                }
            }
        }
        return null;
    }

    // Thêm phòng
    public boolean insert(PHONG p) throws SQLException {
        String sql = "INSERT INTO PHONG VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getMaPhong());
            ps.setString(2, p.getTenPhong());
            ps.setString(3, p.getTenKhu());
            ps.setString(4, p.getGioiTinhKhu());
            ps.setString(5, p.getLoaiPhong());
            ps.setInt(6, p.getSucChua());
            ps.setBigDecimal(7, p.getDonGiaThang());
            ps.setString(8, p.getTinhTrangPhong());

            return ps.executeUpdate() > 0;
        }
    }

    // Sửa thông tin phòng
    public boolean update(PHONG p) throws SQLException {
        String sql = """
                UPDATE PHONG SET
                TenPhong = ?, TenKhu = ?, GioiTinhKhu = ?,
                LoaiPhong = ?, SucChua = ?, DonGiaThang = ?,
                TinhTrangPhong = ?
                WHERE MaPhong = ?
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getTenPhong());
            ps.setString(2, p.getTenKhu());
            ps.setString(3, p.getGioiTinhKhu());
            ps.setString(4, p.getLoaiPhong());
            ps.setInt(5, p.getSucChua());
            ps.setBigDecimal(6, p.getDonGiaThang());
            ps.setString(7, p.getTinhTrangPhong());
            ps.setString(8, p.getMaPhong());

            return ps.executeUpdate() > 0;
        }
    }

    // Xóa phòng
    public boolean delete(String maPhong) throws SQLException {
        String sql = "DELETE FROM PHONG WHERE MaPhong = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maPhong);
            return ps.executeUpdate() > 0;
        }
    }
}
