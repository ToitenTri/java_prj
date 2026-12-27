package Dao;
import config.DBConnection;
import Model.SINHVIEN;

import java.sql.*;
import java.util.ArrayList;

/** Đọc và cập nhật hồ sơ sinh viên trong MySQL thông qua JDBC. */
public class SINHVIENDAO {

    /** Chuyển dòng hiện tại của kết quả SQL thành đối tượng sinh viên. */
    private SINHVIEN mapSinhVien(ResultSet rs) throws SQLException {
        return new SINHVIEN(
                rs.getString("MaSV"),
                rs.getString("HoTen"),
                rs.getString("GioiTinh"),
                rs.getString("SoDienThoai"),
                rs.getString("Email"),
                rs.getString("Lop"),
                rs.getString("Khoa"),
                rs.getString("DoiTuongUuTien"),
                rs.getBigDecimal("TyLeMienGiam"),
                rs.getString("MatKhau")
        );
    }

    public ArrayList<SINHVIEN> getAll() throws SQLException {
        ArrayList<SINHVIEN> ds = new ArrayList<>();
        String sql = "SELECT * FROM SINHVIEN";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ds.add(mapSinhVien(rs));
            }
        }
        return ds;
    }

    public SINHVIEN getById(String maSV) throws SQLException {
        String sql = "SELECT * FROM SINHVIEN WHERE MaSV = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maSV);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapSinhVien(rs);
                }
            }
        }
        return null;
    }

    public boolean insert(SINHVIEN sv) throws SQLException {
        String sql = "INSERT INTO SINHVIEN VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, sv.getMaSV());
            ps.setString(2, sv.getHoTen());
            ps.setString(3, sv.getGioiTinh());
            ps.setString(4, sv.getSoDienThoai());
            ps.setString(5, sv.getEmail());
            ps.setString(6, sv.getLop());
            ps.setString(7, sv.getKhoa());
            ps.setString(8, sv.getDoiTuongUuTien());
            ps.setBigDecimal(9, sv.getTyLeMienGiam());
            ps.setString(10, sv.getMatKhau());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(SINHVIEN sv) throws SQLException {
        String sql = """
                UPDATE SINHVIEN SET
                HoTen=?, GioiTinh=?, SoDienThoai=?, Email=?,
                Lop=?, Khoa=?, DoiTuongUuTien=?,
                TyLeMienGiam=?, MatKhau=?
                WHERE MaSV=?
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, sv.getHoTen());
            ps.setString(2, sv.getGioiTinh());
            ps.setString(3, sv.getSoDienThoai());
            ps.setString(4, sv.getEmail());
            ps.setString(5, sv.getLop());
            ps.setString(6, sv.getKhoa());
            ps.setString(7, sv.getDoiTuongUuTien());
            ps.setBigDecimal(8, sv.getTyLeMienGiam());
            ps.setString(9, sv.getMatKhau());
            ps.setString(10, sv.getMaSV());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(String maSV) throws SQLException {
        String sql = "DELETE FROM SINHVIEN WHERE MaSV = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maSV);
            return ps.executeUpdate() > 0;
        }
    }

    // Đăng nhập sinh viên bằng MaSV và MatKhau
    public SINHVIEN dangNhap(String maSV, String matKhau) throws SQLException {
        String sql = "SELECT * FROM SINHVIEN WHERE MaSV = ? AND MatKhau = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maSV);
            ps.setString(2, matKhau);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapSinhVien(rs);
                } else {
                    return null;
                }
            }
        }
    }

    // Tìm sinh viên theo mã, họ tên, lớp hoặc khoa
    public ArrayList<SINHVIEN> timKiem(String tuKhoa) throws SQLException {
        ArrayList<SINHVIEN> ds = new ArrayList<>();
        String sql = "SELECT * FROM SINHVIEN WHERE MaSV LIKE ? OR HoTen LIKE ? OR Lop LIKE ? OR Khoa LIKE ? ORDER BY MaSV";
        String key = "%" + (tuKhoa == null ? "" : tuKhoa.trim()) + "%";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, key);
            ps.setString(2, key);
            ps.setString(3, key);
            ps.setString(4, key);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(mapSinhVien(rs));
                }
            }
        }
        return ds;
    }

    /** Chỉ cập nhật số điện thoại và email theo mã sinh viên. */
    public boolean updateContact(String id, String phone, String email) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE SINHVIEN SET SoDienThoai=?, Email=? WHERE MaSV=?")) {
            ps.setString(1, phone);
            ps.setString(2, email);
            ps.setString(3, id);
            return ps.executeUpdate() > 0;
        }
    }
}
