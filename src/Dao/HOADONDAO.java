package Dao;
import Database.DBConnection;
import Model.HOADON;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
public class HOADONDAO {

        private HOADON mapHoaDon(ResultSet rs) throws SQLException {
            java.sql.Date hanNop = rs.getDate("HanNop");
            java.sql.Date ngayThanhToan = rs.getDate("NgayThanhToan");

            return new HOADON(
                    rs.getString("MaHoaDon"),
                    rs.getString("MaHD"),
                    rs.getString("MaNV"),
                    rs.getString("KyHoaDon"),
                    rs.getBigDecimal("ChiSoDienCu"),
                    rs.getBigDecimal("ChiSoDienMoi"),
                    rs.getBigDecimal("ChiSoNuocCu"),
                    rs.getBigDecimal("ChiSoNuocMoi"),
                    rs.getBigDecimal("TienPhong"),
                    rs.getBigDecimal("TienDien"),
                    rs.getBigDecimal("TienNuoc"),
                    hanNop,
                    rs.getString("TrangThaiThanhToan"),
                    ngayThanhToan
            );
        }

    private void setDate(PreparedStatement ps, int index, java.util.Date date)
            throws SQLException {
        if (date == null) {
            ps.setNull(index, Types.DATE);
        } else {
            ps.setDate(index, new java.sql.Date(date.getTime()));
        }
    }

        public ArrayList<HOADON> getAll() throws SQLException {
            ArrayList<HOADON> ds = new ArrayList<>();
            String sql = "SELECT * FROM HOADON";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    ds.add(mapHoaDon(rs));
                }
            }
            return ds;
        }

        public HOADON getById(String maHoaDon) throws SQLException {
            String sql = "SELECT * FROM HOADON WHERE MaHoaDon=?";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, maHoaDon);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapHoaDon(rs);
                    }
                }
            }
            return null;
        }

        public boolean insert(HOADON h) throws SQLException {
            String sql = """
                INSERT INTO HOADON
                (MaHoaDon, MaHD, MaNV, KyHoaDon,
                 ChiSoDienCu, ChiSoDienMoi,
                 ChiSoNuocCu, ChiSoNuocMoi,
                 TienPhong, TienDien, TienNuoc,
                 HanNop, TrangThaiThanhToan, NgayThanhToan)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, h.getMaHoaDon());
                ps.setString(2, h.getMaHD());
                ps.setString(3, h.getMaNV());
                ps.setString(4, h.getKyHoaDon());
                ps.setBigDecimal(5, h.getChiSoDienCu());
                ps.setBigDecimal(6, h.getChiSoDienMoi());
                ps.setBigDecimal(7, h.getChiSoNuocCu());
                ps.setBigDecimal(8, h.getChiSoNuocMoi());
                ps.setBigDecimal(9, h.getTienPhong());
                ps.setBigDecimal(10, h.getTienDien());
                ps.setBigDecimal(11, h.getTienNuoc());
                setDate(ps, 12, h.getHanNop());
                ps.setString(13, h.getTrangThaiThanhToan());
                setDate(ps, 14, h.getNgayThanhToan());

                return ps.executeUpdate() > 0;
            }
        }

        public boolean update(HOADON h) throws SQLException {
            String sql = """
                UPDATE HOADON SET
                MaHD=?, MaNV=?, KyHoaDon=?,
                ChiSoDienCu=?, ChiSoDienMoi=?,
                ChiSoNuocCu=?, ChiSoNuocMoi=?,
                TienPhong=?, TienDien=?, TienNuoc=?,
                HanNop=?, TrangThaiThanhToan=?, NgayThanhToan=?
                WHERE MaHoaDon=?
                """;

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, h.getMaHD());
                ps.setString(2, h.getMaNV());
                ps.setString(3, h.getKyHoaDon());
                ps.setBigDecimal(4, h.getChiSoDienCu());
                ps.setBigDecimal(5, h.getChiSoDienMoi());
                ps.setBigDecimal(6, h.getChiSoNuocCu());
                ps.setBigDecimal(7, h.getChiSoNuocMoi());
                ps.setBigDecimal(8, h.getTienPhong());
                ps.setBigDecimal(9, h.getTienDien());
                ps.setBigDecimal(10, h.getTienNuoc());
                setDate(ps, 11, h.getHanNop());
                ps.setString(12, h.getTrangThaiThanhToan());
                setDate(ps, 13, h.getNgayThanhToan());
                ps.setString(14, h.getMaHoaDon());

                return ps.executeUpdate() > 0;
            }
        }

        public boolean delete(String maHoaDon) throws SQLException {
            String sql = "DELETE FROM HOADON WHERE MaHoaDon=?";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, maHoaDon);
                return ps.executeUpdate() > 0;
            }
        }
    }

