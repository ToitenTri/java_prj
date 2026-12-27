package Dao;
import config.DBConnection;
import Model.HOPDONG;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
/** Truy cập hợp đồng và xử lý các bước đăng ký, xếp phòng, từ chối và trả phòng. */
public class HOPDONGDAO {


        /** Chuyển dòng truy vấn thành hợp đồng, giữ ngày trống khi cơ sở dữ liệu trả về NULL. */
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

        // Lấy danh sách hợp đồng đang Chờ duyệt
        public ArrayList<HOPDONG> getChoDuyet() throws SQLException {
            ArrayList<HOPDONG> ds = new ArrayList<>();
            String sql = "SELECT * FROM HOPDONG WHERE TrangThai = 'Chờ duyệt' ORDER BY MaHD";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    ds.add(mapHopDong(rs));
                }
            }
            return ds;
        }

        // Lấy danh sách hợp đồng Đã duyệt (dùng để lập hóa đơn)
        public ArrayList<HOPDONG> getDaDuyet() throws SQLException {
            ArrayList<HOPDONG> ds = new ArrayList<>();
            String sql = "SELECT * FROM HOPDONG WHERE TrangThai = 'Đã duyệt' ORDER BY MaHD";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    ds.add(mapHopDong(rs));
                }
            }
            return ds;
        }

        // Lấy danh sách hợp đồng của 1 sinh viên
        public ArrayList<HOPDONG> getByMaSV(String maSV) throws SQLException {
            ArrayList<HOPDONG> ds = new ArrayList<>();
            String sql = "SELECT * FROM HOPDONG WHERE MaSV = ? ORDER BY MaHD DESC";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, maSV);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        ds.add(mapHopDong(rs));
                    }
                }
            }
            return ds;
        }

        // Sinh viên đăng ký ở KTX -> tạo hợp đồng mới ở trạng thái 'Chờ duyệt'
        public String dangKy(String maSV, String hocKy, String namHoc) throws SQLException {
            try (Connection conn = DBConnection.getConnection()) {
                // Giữ khóa từ lúc kiểm tra đơn trùng đến lúc tạo mã và lưu đơn.
                DBConnection.lockCreation(conn, "hopdong");
                // Bước 1: Kiểm tra SV đã có hợp đồng Chờ duyệt hoặc Đã duyệt chưa
                String sqlCheck = "SELECT 1 FROM HOPDONG WHERE MaSV = ? AND TrangThai IN ('Chờ duyệt', 'Đã duyệt')";
                try (PreparedStatement ps = conn.prepareStatement(sqlCheck)) {
                    ps.setString(1, maSV);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            throw new IllegalStateException("Sinh viên đã có hợp đồng đang chờ duyệt hoặc còn hiệu lực.");
                        }
                    }
                }

                // Bước 2: Lấy tỷ lệ miễn giảm của sinh viên
                BigDecimal tyLeMienGiam;
                String sqlSV = "SELECT TyLeMienGiam FROM SINHVIEN WHERE MaSV = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlSV)) {
                    ps.setString(1, maSV);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("Không tìm thấy sinh viên: " + maSV);
                        }
                        tyLeMienGiam = rs.getBigDecimal("TyLeMienGiam");
                    }
                }

                // Bước 3: Tự sinh mã hợp đồng mới dạng HD009, HD010...
                int max = 0;
                String sqlMax = "SELECT COALESCE(MAX(CAST(SUBSTRING(MaHD, 3) AS UNSIGNED)), 0) FROM HOPDONG";
                try (PreparedStatement ps = conn.prepareStatement(sqlMax);
                     ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        max = rs.getInt(1);
                    }
                }
                String maHD = String.format("HD%03d", max + 1);

                // Bước 4: Thêm hợp đồng Chờ duyệt (chưa có phòng và nhân viên duyệt)
                String sqlInsert = """
                        INSERT INTO HOPDONG
                        (MaHD, MaSV, MaPhong, MaNV, HocKy, NamHoc,
                         NgayBatDau, NgayKetThuc, TienCoc, TyLeMienGiamApDung, TrangThai)
                        VALUES (?, ?, NULL, NULL, ?, ?, NULL, NULL, 0, ?, 'Chờ duyệt')
                        """;
                try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                    ps.setString(1, maHD);
                    ps.setString(2, maSV);
                    ps.setString(3, hocKy);
                    ps.setString(4, namHoc);
                    ps.setBigDecimal(5, tyLeMienGiam);
                    ps.executeUpdate();
                }

                return maHD;
            }
        }

        // Duyệt đăng ký và xếp phòng trong 1 transaction có khóa dòng SELECT ... FOR UPDATE
        public void duyet(String maHD, String maPhong, String maNV,
                          LocalDate ngayBatDau, LocalDate ngayKetThuc,
                          BigDecimal tienCoc) throws SQLException {
            try (Connection conn = DBConnection.getConnection()) {
                conn.setAutoCommit(false); // Bắt đầu giao dịch
                try {
                    // Bước 1: Khóa dòng hợp đồng và lấy giới tính sinh viên
                    String trangThaiHD;
                    String gioiTinhSV;
                    String sqlHD = """
                            SELECT h.TrangThai, sv.GioiTinh
                            FROM HOPDONG h
                            JOIN SINHVIEN sv ON h.MaSV = sv.MaSV
                            WHERE h.MaHD = ?
                            FOR UPDATE
                            """;
                    try (PreparedStatement ps = conn.prepareStatement(sqlHD)) {
                        ps.setString(1, maHD);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) {
                                throw new IllegalArgumentException("Không tìm thấy hợp đồng: " + maHD);
                            }
                            trangThaiHD = rs.getString("TrangThai");
                            gioiTinhSV = rs.getString("GioiTinh");
                        }
                    }

                    if (!"Chờ duyệt".equals(trangThaiHD)) {
                        throw new IllegalStateException("Chỉ được duyệt hợp đồng đang ở trạng thái Chờ duyệt.");
                    }

                    // Bước 2: Khóa dòng phòng và lấy giới tính khu + sức chứa
                    String gioiTinhKhu;
                    int sucChua;
                    String sqlPhong = "SELECT GioiTinhKhu, SucChua FROM PHONG WHERE MaPhong = ? FOR UPDATE";
                    try (PreparedStatement ps = conn.prepareStatement(sqlPhong)) {
                        ps.setString(1, maPhong);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) {
                                throw new IllegalArgumentException("Không tìm thấy phòng: " + maPhong);
                            }
                            gioiTinhKhu = rs.getString("GioiTinhKhu");
                            sucChua = rs.getInt("SucChua");
                        }
                    }

                    // Bước 3: Kiểm tra giới tính sinh viên có khớp giới tính khu phòng không
                    if (gioiTinhSV == null || !gioiTinhSV.equalsIgnoreCase(gioiTinhKhu)) {
                        throw new IllegalArgumentException(
                                "Giới tính sinh viên (" + gioiTinhSV + ") không khớp khu phòng (" + gioiTinhKhu + ").");
                    }

                    // Bước 4: Đếm số người đang ở trong phòng để kiểm tra sức chứa
                    int soDangO = 0;
                    String sqlDem = "SELECT COUNT(*) FROM HOPDONG WHERE MaPhong = ? AND TrangThai = 'Đã duyệt'";
                    try (PreparedStatement ps = conn.prepareStatement(sqlDem)) {
                        ps.setString(1, maPhong);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) {
                                soDangO = rs.getInt(1);
                            }
                        }
                    }
                    if (soDangO >= sucChua) {
                        throw new IllegalStateException(
                                "Phòng " + maPhong + " đã đủ người (" + soDangO + "/" + sucChua + ").");
                    }

                    // Bước 5: Cập nhật hợp đồng thành Đã duyệt
                    String sqlUpdateHD = """
                            UPDATE HOPDONG
                            SET MaPhong = ?, MaNV = ?, NgayBatDau = ?, NgayKetThuc = ?,
                                TienCoc = ?, TrangThai = 'Đã duyệt'
                            WHERE MaHD = ?
                            """;
                    try (PreparedStatement ps = conn.prepareStatement(sqlUpdateHD)) {
                        ps.setString(1, maPhong);
                        ps.setString(2, maNV);
                        setDate(ps, 3, ngayBatDau);
                        setDate(ps, 4, ngayKetThuc);
                        ps.setBigDecimal(5, tienCoc);
                        ps.setString(6, maHD);
                        ps.executeUpdate();
                    }

                    // Bước 6: Nếu sau khi thêm người này mà phòng đầy -> đổi sang Hết chỗ
                    if (soDangO + 1 >= sucChua) {
                        String sqlFull = "UPDATE PHONG SET TinhTrangPhong = 'Hết chỗ' WHERE MaPhong = ?";
                        try (PreparedStatement ps = conn.prepareStatement(sqlFull)) {
                            ps.setString(1, maPhong);
                            ps.executeUpdate();
                        }
                    }

                    conn.commit(); // Lưu tất cả thay đổi
                } catch (SQLException | RuntimeException ex) {
                    conn.rollback(); // Có lỗi thì hủy toàn bộ giao dịch
                    throw ex;
                } finally {
                    conn.setAutoCommit(true);
                }
            }
        }

        // Từ chối hợp đồng đang Chờ duyệt
        public boolean tuChoi(String maHD, String maNV) throws SQLException {
            String sql = "UPDATE HOPDONG SET MaNV = ?, TrangThai = 'Từ chối' WHERE MaHD = ? AND TrangThai = 'Chờ duyệt'";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, maNV);
                ps.setString(2, maHD);
                return ps.executeUpdate() > 0;
            }
        }

        // Kết thúc hợp đồng Đã duyệt -> Hết hạn và mở lại phòng Còn chỗ nếu chưa đầy
        public boolean ketThuc(String maHD) throws SQLException {
            try (Connection conn = DBConnection.getConnection()) {
                conn.setAutoCommit(false);
                try {
                    String maPhong;
                    String trangThai;
                    String sqlHD = "SELECT MaPhong, TrangThai FROM HOPDONG WHERE MaHD = ? FOR UPDATE";
                    try (PreparedStatement ps = conn.prepareStatement(sqlHD)) {
                        ps.setString(1, maHD);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) {
                                conn.rollback();
                                return false;
                            }
                            maPhong = rs.getString("MaPhong");
                            trangThai = rs.getString("TrangThai");
                        }
                    }

                    if (!"Đã duyệt".equals(trangThai)) {
                        conn.rollback();
                        return false;
                    }

                    // Chuyển hợp đồng sang Hết hạn
                    String sqlHetHan = "UPDATE HOPDONG SET TrangThai = 'Hết hạn' WHERE MaHD = ?";
                    try (PreparedStatement ps = conn.prepareStatement(sqlHetHan)) {
                        ps.setString(1, maHD);
                        ps.executeUpdate();
                    }

                    // Kiểm tra lại phòng: nếu còn dưới sức chứa thì mở lại 'Còn chỗ'
                    if (maPhong != null) {
                        int sucChua = 0;
                        String sqlPhong = "SELECT SucChua FROM PHONG WHERE MaPhong = ? FOR UPDATE";
                        try (PreparedStatement ps = conn.prepareStatement(sqlPhong)) {
                            ps.setString(1, maPhong);
                            try (ResultSet rs = ps.executeQuery()) {
                                if (rs.next()) {
                                    sucChua = rs.getInt("SucChua");
                                }
                            }
                        }

                        int soDangO = 0;
                        String sqlDem = "SELECT COUNT(*) FROM HOPDONG WHERE MaPhong = ? AND TrangThai = 'Đã duyệt'";
                        try (PreparedStatement ps = conn.prepareStatement(sqlDem)) {
                            ps.setString(1, maPhong);
                            try (ResultSet rs = ps.executeQuery()) {
                                if (rs.next()) {
                                    soDangO = rs.getInt(1);
                                }
                            }
                        }

                        if (soDangO < sucChua) {
                            String sqlConCho = "UPDATE PHONG SET TinhTrangPhong = 'Còn chỗ' WHERE MaPhong = ?";
                            try (PreparedStatement ps = conn.prepareStatement(sqlConCho)) {
                                ps.setString(1, maPhong);
                                ps.executeUpdate();
                            }
                        }
                    }

                    conn.commit();
                    return true;
                } catch (SQLException | RuntimeException ex) {
                    conn.rollback();
                    throw ex;
                } finally {
                    conn.setAutoCommit(true);
                }
            }
        }
}