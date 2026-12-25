package Dao;
import Database.DBConnection;
import Model.HOPDONG;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
public class HOPDONGDAO {

    public class HopDongDAO {

        private HOPDONG mapHopDong(ResultSet rs) throws SQLException {
            Date batDau = rs.getDate("NgayBatDau");
            Date ketThuc = rs.getDate("NgayKetThuc");

            return new HOPDONG(
                    rs.getString("MaHD"),
                    rs.getString("MaSV"),
                    rs.getString("MaPhong"),
                    rs.getString("MaNV"),
                    rs.getString("HocKy"),
                    rs.getString("NamHoc"),
                    batDau == null ? null : batDau.toLocalDate(),
                    ketThuc == null ? null : ketThuc.toLocalDate(),
                    rs.getBigDecimal("TienCoc"),
                    rs.getBigDecimal("TyLeMienGiamApDung"),
                    rs.getString("TrangThai")
            );
        }

        private void setDate(PreparedStatement ps, int index, LocalDate date)
                throws SQLException {
            if (date == null) {
                ps.setNull(index, Types.DATE);
            } else {
                ps.setDate(index, Date.valueOf(date));
            }
        }

        private void setValues(PreparedStatement ps, HOPDONG hd)
                throws SQLException {
            ps.setString(1, hd.getMaSV());
            ps.setString(2, hd.getMaPhong());
            ps.setString(3, hd.getMaNV());
            ps.setString(4, hd.getHocKy());
            ps.setString(5, hd.getNamHoc());
            setDate(ps, 6, hd.getNgayBatDau());
            setDate(ps, 7, hd.getNgayKetThuc());
            ps.setBigDecimal(8, hd.getTienCoc());
            ps.setBigDecimal(9, hd.getTyLeMienGiamApDung());
            ps.setString(10, hd.getTrangThai());
        }

        public ArrayList<HOPDONG> getAll() throws SQLException {
            ArrayList<HOPDONG> ds = new ArrayList<>();
            String sql = "SELECT * FROM HOPDONG";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    ds.add(mapHopDong(rs));
                }
            }
            return ds;
        }

        public HOPDONG getById(String maHD) throws SQLException {
            String sql = "SELECT * FROM HOPDONG WHERE MaHD=?";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, maHD);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapHopDong(rs);
                    }
                }
            }
            return null;
        }

        public boolean insert(HOPDONG hd) throws SQLException {
            String sql = """
                INSERT INTO HOPDONG
                (MaHD, MaSV, MaPhong, MaNV, HocKy, NamHoc,
                 NgayBatDau, NgayKetThuc, TienCoc,
                 TyLeMienGiamApDung, TrangThai)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, hd.getMaHD());
                ps.setString(2, hd.getMaSV());
                ps.setString(3, hd.getMaPhong());
                ps.setString(4, hd.getMaNV());
                ps.setString(5, hd.getHocKy());
                ps.setString(6, hd.getNamHoc());
                setDate(ps, 7, hd.getNgayBatDau());
                setDate(ps, 8, hd.getNgayKetThuc());
                ps.setBigDecimal(9, hd.getTienCoc());
                ps.setBigDecimal(10, hd.getTyLeMienGiamApDung());
                ps.setString(11, hd.getTrangThai());

                return ps.executeUpdate() > 0;
            }
        }

        public boolean update(HOPDONG hd) throws SQLException {
            String sql = """
                UPDATE HOPDONG SET
                MaSV=?, MaPhong=?, MaNV=?, HocKy=?, NamHoc=?,
                NgayBatDau=?, NgayKetThuc=?, TienCoc=?,
                TyLeMienGiamApDung=?, TrangThai=?
                WHERE MaHD=?
                """;

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                setValues(ps, hd);
                ps.setString(11, hd.getMaHD());

                return ps.executeUpdate() > 0;
            }
        }

        public boolean delete(String maHD) throws SQLException {
            String sql = "DELETE FROM HOPDONG WHERE MaHD=?";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, maHD);
                return ps.executeUpdate() > 0;
            }
        }
    }
}
