package Dao;
import config.DBConnection;
import Model.HOADON;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
/** Truy cập hóa đơn, tính tiền phòng và điện nước, ghi nhận thanh toán. */
public class HOADONDAO {

        /** Chuyển dòng hiện tại của kết quả SQL thành đối tượng hóa đơn. */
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

        private static final BigDecimal DON_GIA_DIEN = new BigDecimal("3000");
        private static final BigDecimal DON_GIA_NUOC = new BigDecimal("10000");
        private static final BigDecimal MOT_TRAM = new BigDecimal("100");

        /**
         * Tính các khoản theo thứ tự tiền phòng, tiền điện, tiền nước.
         * Tiền phòng trừ miễn giảm. Tiền điện nước được chia theo sức chứa của phòng.
         */
        public static BigDecimal[] tinhTien(BigDecimal donGiaThang, BigDecimal tyLeMienGiam, int sucChua,
                                            BigDecimal dienCu, BigDecimal dienMoi,
                                            BigDecimal nuocCu, BigDecimal nuocMoi) {
            if (sucChua <= 0) {
                throw new IllegalArgumentException("Sức chứa phòng phải lớn hơn 0.");
            }
            if (dienMoi.compareTo(dienCu) < 0) {
                throw new IllegalArgumentException("Chỉ số điện mới không được nhỏ hơn chỉ số điện cũ.");
            }
            if (nuocMoi.compareTo(nuocCu) < 0) {
                throw new IllegalArgumentException("Chỉ số nước mới không được nhỏ hơn chỉ số nước cũ.");
            }

            BigDecimal sc = BigDecimal.valueOf(sucChua);
            BigDecimal tienPhong = donGiaThang
                    .multiply(MOT_TRAM.subtract(tyLeMienGiam))
                    .divide(MOT_TRAM, 2, RoundingMode.HALF_UP);
            BigDecimal tienDien = dienMoi.subtract(dienCu)
                    .multiply(DON_GIA_DIEN)
                    .divide(sc, 2, RoundingMode.HALF_UP);
            BigDecimal tienNuoc = nuocMoi.subtract(nuocCu)
                    .multiply(DON_GIA_NUOC)
                    .divide(sc, 2, RoundingMode.HALF_UP);

            return new BigDecimal[]{tienPhong, tienDien, tienNuoc};
        }

        // Lấy danh sách hóa đơn theo mã hợp đồng
        public ArrayList<HOADON> getByHopDong(String maHD) throws SQLException {
            ArrayList<HOADON> ds = new ArrayList<>();
            String sql = "SELECT * FROM HOADON WHERE MaHD = ? ORDER BY MaHoaDon DESC";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, maHD);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        ds.add(mapHoaDon(rs));
                    }
                }
            }
            return ds;
        }

        // Lấy danh sách hóa đơn của 1 sinh viên
        public ArrayList<HOADON> getByMaSV(String maSV) throws SQLException {
            ArrayList<HOADON> ds = new ArrayList<>();
            String sql = """
                    SELECT hd.* FROM HOADON hd
                    JOIN HOPDONG h ON hd.MaHD = h.MaHD
                    WHERE h.MaSV = ?
                    ORDER BY hd.MaHoaDon DESC
                    """;

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, maSV);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        ds.add(mapHoaDon(rs));
                    }
                }
            }
            return ds;
        }

        // Lấy các hóa đơn chưa thanh toán
        public ArrayList<HOADON> getChuaThanhToan() throws SQLException {
            ArrayList<HOADON> ds = new ArrayList<>();
            String sql = "SELECT * FROM HOADON WHERE TrangThaiThanhToan = 'Chưa thanh toán' ORDER BY HanNop";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    ds.add(mapHoaDon(rs));
                }
            }
            return ds;
        }

        // Lập hóa đơn mới theo kỳ (Sequence 2.5.3) -> trả về mã HDonNNN
        public String lapHoaDon(String maHD, String maNV, String kyHoaDon,
                                BigDecimal dienCu, BigDecimal dienMoi,
                                BigDecimal nuocCu, BigDecimal nuocMoi,
                                LocalDate hanNop) throws SQLException {
            // Quy về cùng một tháng để đối chiếu được kỳ cũ và kỳ nhập theo hai định dạng.
            var format = java.time.format.DateTimeFormatter.ofPattern("MM/uuuu")
                    .withResolverStyle(java.time.format.ResolverStyle.STRICT);
            var period = kyHoaDon.contains("/") ? java.time.YearMonth.parse(kyHoaDon, format)
                    : java.time.YearMonth.parse(kyHoaDon);
            try (Connection conn = DBConnection.getConnection()) {
                DBConnection.lockCreation(conn, "hoadon");
                // Bước 1: Lấy thông tin hợp đồng + phòng và kiểm tra Đã duyệt
                String sqlInfo = """
                        SELECT h.TrangThai, h.TyLeMienGiamApDung, p.DonGiaThang, p.SucChua
                        FROM HOPDONG h
                        JOIN PHONG p ON h.MaPhong = p.MaPhong
                        WHERE h.MaHD = ?
                        """;
                BigDecimal tyLeMienGiam;
                BigDecimal donGiaThang;
                int sucChua;
                try (PreparedStatement ps = conn.prepareStatement(sqlInfo)) {
                    ps.setString(1, maHD);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalStateException("Hợp đồng không tồn tại hoặc chưa được xếp phòng.");
                        }
                        if (!"Đã duyệt".equals(rs.getString("TrangThai"))) {
                            throw new IllegalStateException("Chỉ được lập hóa đơn cho hợp đồng Đã duyệt.");
                        }
                        tyLeMienGiam = rs.getBigDecimal("TyLeMienGiamApDung");
                        donGiaThang = rs.getBigDecimal("DonGiaThang");
                        sucChua = rs.getInt("SucChua");
                    }
                }

                // Bước 2: Kiểm tra trùng kỳ hóa đơn cho cùng hợp đồng
                String sqlCheck = "SELECT 1 FROM HOADON WHERE MaHD = ? AND KyHoaDon IN (?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlCheck)) {
                    ps.setString(1, maHD);
                    ps.setString(2, period.toString());
                    ps.setString(3, period.format(format));
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            throw new IllegalStateException("Hợp đồng " + maHD + " đã có hóa đơn kỳ " + kyHoaDon + ".");
                        }
                    }
                }

                // Bước 3: Kiểm tra chỉ số & tính tiền phòng, điện, nước
                BigDecimal[] tien = tinhTien(donGiaThang, tyLeMienGiam, sucChua,
                        dienCu, dienMoi, nuocCu, nuocMoi);

                // Bước 4: Tự sinh mã HDonNNN
                int max = 0;
                String sqlMax = "SELECT COALESCE(MAX(CAST(SUBSTRING(MaHoaDon, 5) AS UNSIGNED)), 0) FROM HOADON";
                try (PreparedStatement ps = conn.prepareStatement(sqlMax);
                     ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        max = rs.getInt(1);
                    }
                }
                String maHoaDon = String.format("HDon%03d", max + 1);

                // Bước 5: Lưu hóa đơn với trạng thái Chưa thanh toán
                String sqlInsert = """
                        INSERT INTO HOADON
                        (MaHoaDon, MaHD, MaNV, KyHoaDon,
                         ChiSoDienCu, ChiSoDienMoi, ChiSoNuocCu, ChiSoNuocMoi,
                         TienPhong, TienDien, TienNuoc, HanNop, TrangThaiThanhToan, NgayThanhToan)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'Chưa thanh toán', NULL)
                        """;
                try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                    ps.setString(1, maHoaDon);
                    ps.setString(2, maHD);
                    ps.setString(3, maNV);
                    ps.setString(4, period.format(format));
                    ps.setBigDecimal(5, dienCu);
                    ps.setBigDecimal(6, dienMoi);
                    ps.setBigDecimal(7, nuocCu);
                    ps.setBigDecimal(8, nuocMoi);
                    ps.setBigDecimal(9, tien[0]);
                    ps.setBigDecimal(10, tien[1]);
                    ps.setBigDecimal(11, tien[2]);
                    ps.setDate(12, java.sql.Date.valueOf(hanNop));
                    ps.executeUpdate();
                }

                return maHoaDon;
            }
        }

        // Ghi nhận sinh viên đã nộp tiền
        public boolean thanhToan(String maHoaDon) throws SQLException {
            String sql = """
                    UPDATE HOADON
                    SET TrangThaiThanhToan = 'Đã thanh toán', NgayThanhToan = ?
                    WHERE MaHoaDon = ? AND TrangThaiThanhToan = 'Chưa thanh toán'
                    """;

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setDate(1, java.sql.Date.valueOf(LocalDate.now()));
                ps.setString(2, maHoaDon);
                return ps.executeUpdate() > 0;
            }
        }
    }
