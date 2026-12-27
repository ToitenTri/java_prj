package Dao;
import config.DBConnection;
import Model.NHANVIEN;

import java.sql.*;
import java.util.ArrayList;
/** Đọc và cập nhật thông tin nhân viên cùng dữ liệu tài khoản trong MySQL. */
public class NHANVIENDAO {


        /** Chuyển dòng hiện tại của kết quả SQL thành đối tượng nhân viên. */
        private NHANVIEN mapNhanVien(ResultSet rs) throws SQLException {
            return new NHANVIEN(
                    rs.getString("MaNV"),
                    rs.getString("HoTen"),
                    rs.getString("SoDienThoai"),
                    rs.getString("ChucVu"),
                    rs.getString("TenTK"),
                    rs.getString("MatKhau"),
                    rs.getString("VaiTro")
            );
        }

        public ArrayList<NHANVIEN> getAll() throws SQLException {
            ArrayList<NHANVIEN> ds = new ArrayList<>();
            String sql = "SELECT * FROM NHANVIEN";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    ds.add(mapNhanVien(rs));
                }
            }
            return ds;
        }

        public NHANVIEN getById(String maNV) throws SQLException {
            String sql = "SELECT * FROM NHANVIEN WHERE MaNV = ?";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, maNV);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapNhanVien(rs);
                    }
                }
            }
            return null;
        }

        public boolean insert(NHANVIEN nv) throws SQLException {
            String sql = "INSERT INTO NHANVIEN VALUES (?, ?, ?, ?, ?, ?, ?)";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, nv.getMaNV());
                ps.setString(2, nv.getHoTen());
                ps.setString(3, nv.getSoDienThoai());
                ps.setString(4, nv.getChucVu());
                ps.setString(5, nv.getTenTK());
                ps.setString(6, nv.getMatKhau());
                ps.setString(7, nv.getVaiTro());

                return ps.executeUpdate() > 0;
            }
        }

        public boolean update(NHANVIEN nv) throws SQLException {
            String sql = """
                UPDATE NHANVIEN SET
                HoTen=?, SoDienThoai=?, ChucVu=?,
                TenTK=?, MatKhau=?, VaiTro=?
                WHERE MaNV=?
                """;

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, nv.getHoTen());
                ps.setString(2, nv.getSoDienThoai());
                ps.setString(3, nv.getChucVu());
                ps.setString(4, nv.getTenTK());
                ps.setString(5, nv.getMatKhau());
                ps.setString(6, nv.getVaiTro());
                ps.setString(7, nv.getMaNV());

                return ps.executeUpdate() > 0;
            }
        }

        public boolean delete(String maNV) throws SQLException {
            String sql = "DELETE FROM NHANVIEN WHERE MaNV = ?";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, maNV);
                return ps.executeUpdate() > 0;
            }
        }
        // Đăng nhập nhân viên bằng TenTK và MatKhau
        public NHANVIEN dangNhap(String tenTK, String matKhau) throws SQLException {
            String sql = "SELECT * FROM NHANVIEN WHERE TenTK = ? AND MatKhau = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, tenTK);
                ps.setString(2, matKhau);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapNhanVien(rs);
                    } else {
                        return null;
                    }
                }
            }
        }

        // Kiểm tra trùng tên tài khoản (excludeMaNV == null khi thêm mới, khác null khi sửa)
        public boolean existsTenTK(String tenTK, String excludeMaNV) throws SQLException {
            String sql;
            if (excludeMaNV == null) {
                sql = "SELECT 1 FROM NHANVIEN WHERE TenTK = ?";
                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, tenTK);
                    try (ResultSet rs = ps.executeQuery()) {
                        return rs.next();
                    }
                }
            } else {
                sql = "SELECT 1 FROM NHANVIEN WHERE TenTK = ? AND MaNV <> ?";
                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, tenTK);
                    ps.setString(2, excludeMaNV);
                    try (ResultSet rs = ps.executeQuery()) {
                        return rs.next();
                    }
                }
            }
        }

    /** Cập nhật số điện thoại theo mã nhân viên. */
    public boolean updateContact(String id, String phone) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE NHANVIEN SET SoDienThoai=? WHERE MaNV=?")) {
            ps.setString(1, phone);
            ps.setString(2, id);
            return ps.executeUpdate() > 0;
        }
    }
}
