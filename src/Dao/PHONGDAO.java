package Dao;
import config.DBConnection;
import Model.PHONG;

import java.sql.*;
import java.util.ArrayList;
/** Truy cập danh mục phòng và truy vấn sức chứa, tình trạng chỗ ở. */
public class PHONGDAO {
    // Chuyển một dòng dữ liệu SQL thành đối tượng Phong
    static final String VACANCY = """
            (SELECT COUNT(*) FROM HOPDONG h
             WHERE h.MaPhong = p.MaPhong AND h.TrangThai = 'Đã duyệt') < p.SucChua
            """;
    private static final String ROOM_QUERY = "SELECT p.*, CASE WHEN " + VACANCY
            + " THEN 'Còn chỗ' ELSE 'Hết chỗ' END AS TrangThaiHienTai FROM PHONG p";

    private PHONG mapPhong(ResultSet rs) throws SQLException {
        return new PHONG(
                rs.getString("MaPhong"),
                rs.getString("TenPhong"),
                rs.getString("TenKhu"),
                rs.getString("GioiTinhKhu"),
                rs.getString("LoaiPhong"),
                rs.getInt("SucChua"),
                rs.getBigDecimal("DonGiaThang"),
                rs.getString("TrangThaiHienTai")
        );
    }

    // Lấy tất cả phòng
    public ArrayList<PHONG> getAll() throws SQLException {
        ArrayList<PHONG> ds = new ArrayList<>();
        String sql = ROOM_QUERY;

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
        String sql = ROOM_QUERY + " WHERE p.MaPhong = ?";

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

    // Lấy các phòng đang còn chỗ
    public ArrayList<PHONG> getConCho() throws SQLException {
        ArrayList<PHONG> ds = new ArrayList<>();
        String sql = ROOM_QUERY + " WHERE " + VACANCY + " ORDER BY p.MaPhong";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ds.add(mapPhong(rs));
            }
        }
        return ds;
    }

    // Lấy các phòng còn chỗ theo giới tính khu (Nam / Nữ)
    public ArrayList<PHONG> getConChoTheoGioiTinh(String gioiTinh) throws SQLException {
        ArrayList<PHONG> ds = new ArrayList<>();
        String sql = ROOM_QUERY + " WHERE " + VACANCY + " AND p.GioiTinhKhu = ? ORDER BY p.MaPhong";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, gioiTinh);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(mapPhong(rs));
                }
            }
        }
        return ds;
    }

    // Đếm số sinh viên đang ở trong phòng (hợp đồng đã duyệt)
    public int demDangO(String maPhong) throws SQLException {
        String sql = "SELECT COUNT(*) FROM HOPDONG WHERE MaPhong = ? AND TrangThai = 'Đã duyệt'";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maPhong);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    // Cập nhật tình trạng phòng ('Còn chỗ' / 'Hết chỗ')
    public boolean capNhatTinhTrang(String maPhong, String tinhTrang) throws SQLException {
        String sql = "UPDATE PHONG SET TinhTrangPhong = ? WHERE MaPhong = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tinhTrang);
            ps.setString(2, maPhong);
            return ps.executeUpdate() > 0;
        }
    }

    // Lấy danh sách các loại phòng hiện có (phục vụ màn hình đăng ký của SV)
    public ArrayList<String> getCacLoaiPhong() throws SQLException {
        ArrayList<String> ds = new ArrayList<>();
        String sql = "SELECT DISTINCT LoaiPhong FROM PHONG ORDER BY LoaiPhong";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ds.add(rs.getString("LoaiPhong"));
            }
        }
        return ds;
    }
}