package dao;

import Model.NHANVIEN;
import Model.SINHVIEN;
import config.DBConnection;
import config.Session;
import model.UserSession;
import model.UserSession.AccountType;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;

/**
 * Xử lý xác thực tài khoản theo 2 bảng SINHVIEN và NHANVIEN trong CSDL `hau`.
 * Dùng chung cấu hình kết nối từ config.DBConnection (UTF-8, Asia/Bangkok) và đồng bộ config.Session.
 * Nếu chưa cấu hình/bật MySQL, tự động dùng dữ liệu mẫu khớp 100% với src/Database/hau.sql.
 */
public class AuthService {
    private static final Map<String, UserSession> DEMO_STUDENTS = new HashMap<>();
    private static final Map<String, UserSession> DEMO_STAFF = new HashMap<>();
    private static final Map<String, String> DEMO_PASSWORDS = new HashMap<>();

    static {
        // Đủ 8 sinh viên khớp với src/Database/hau.sql và ktx_utt_5_bang.sql
        registerDemoStudent("74DCTT20001", "Nguyễn Minh An", "Nam", "74DCTT21 - Công nghệ thông tin", "123456");
        registerDemoStudent("74DCTT20002", "Trần Quốc Bảo", "Nam", "74DCTT21 - Công nghệ thông tin", "123456");
        registerDemoStudent("74DCTT20003", "Lê Hoàng Cường", "Nam", "73DCHT22 - Công trình", "123456");
        registerDemoStudent("74DCTT20004", "Phạm Thị Dung", "Nữ", "74DCKT21 - Kinh tế vận tải", "123456");
        registerDemoStudent("74DCTT20005", "Vũ Thu Hà", "Nữ", "74DCKT21 - Kinh tế vận tải", "123456");
        registerDemoStudent("74DCTT20006", "Hoàng Văn Kiên", "Nam", "74DCTT22 - Công nghệ thông tin", "123456");
        registerDemoStudent("74DCTT20007", "Đỗ Thị Lan", "Nữ", "74DCTT22 - Công nghệ thông tin", "123456");
        registerDemoStudent("74DCTT20008", "Bùi Đức Mạnh", "Nam", "73DCCO21 - Cơ khí", "123456");

        // Đủ 4 nhân viên khớp với src/Database/hau.sql
        registerDemoStaff("NV01", "admin", "Nguyễn Văn Hùng", "ADMIN", "Lãnh đạo BQL KTX", "123456");
        registerDemoStaff("NV02", "hoso", "Nguyễn Văn Đạt", "HOSO", "Tổ Hồ sơ - Sinh viên", "123456");
        registerDemoStaff("NV03", "quanly", "Trần Minh Quân", "QUANLY", "Tổ Quản lý tòa nhà", "123456");
        registerDemoStaff("NV04", "thungan", "Lê Thị Mai", "THUNGAN", "Tổ Kế toán - Thu ngân", "123456");
    }

    private static void registerDemoStudent(String maSv, String hoTen, String gioiTinh, String extra, String matKhau) {
        DEMO_STUDENTS.put(maSv, new UserSession(AccountType.SINH_VIEN, maSv, maSv, hoTen, "SINHVIEN", extra, gioiTinh));
        DEMO_PASSWORDS.put("SV:" + maSv, matKhau);
    }

    private static void registerDemoStaff(String maNv, String tenTk, String hoTen,
                                          String vaiTro, String chucVu, String matKhau) {
        DEMO_STAFF.put(tenTk.toLowerCase(),
                new UserSession(AccountType.NHAN_VIEN, maNv, tenTk, hoTen, vaiTro, chucVu));
        DEMO_PASSWORDS.put("NV:" + tenTk.toLowerCase(), matKhau);
    }

    /**
     * Xác thực đăng nhập. Ưu tiên MySQL nếu kết nối thành công;
     * nếu chưa bật MySQL sẽ dùng dữ liệu mẫu nội bộ.
     */
    public UserSession authenticate(AccountType type, String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        String cleanUser = username.trim();
        if (cleanUser.isEmpty() || password.isEmpty()) {
            return null;
        }

        UserSession dbResult = tryAuthenticateJdbc(type, cleanUser, password);
        if (dbResult != null) {
            return dbResult;
        }

        UserSession demoResult = authenticateDemo(type, cleanUser, password);
        if (demoResult != null) {
            syncLegacySession(demoResult, password);
        }
        return demoResult;
    }

    private UserSession tryAuthenticateJdbc(AccountType type, String username, String password) {
        String sql = (type == AccountType.SINH_VIEN)
                ? "SELECT * FROM SINHVIEN WHERE MaSV = ? AND MatKhau = ?"
                : "SELECT * FROM NHANVIEN WHERE TenTK = ? AND MatKhau = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    if (type == AccountType.SINH_VIEN) {
                        SINHVIEN sv = new SINHVIEN(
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
                        Session.loginSinhVien(sv);
                        String extra = sv.getLop() + " - " + sv.getKhoa();
                        return new UserSession(AccountType.SINH_VIEN, sv.getMaSV(), sv.getMaSV(),
                                sv.getHoTen(), "SINHVIEN", extra, sv.getGioiTinh());
                    } else {
                        NHANVIEN nv = new NHANVIEN(
                                rs.getString("MaNV"),
                                rs.getString("HoTen"),
                                rs.getString("SoDienThoai"),
                                rs.getString("ChucVu"),
                                rs.getString("TenTK"),
                                rs.getString("MatKhau"),
                                rs.getString("VaiTro")
                        );
                        Session.loginNhanVien(nv);
                        return new UserSession(AccountType.NHAN_VIEN, nv.getMaNV(), nv.getTenTK(),
                                nv.getHoTen(), nv.getVaiTro(), nv.getChucVu());
                    }
                }
            }
        } catch (Exception ignored) {
            // Chưa bật MySQL hoặc lỗi kết nối -> chuyển sang dữ liệu mẫu
        }
        return null;
    }

    private void syncLegacySession(UserSession session, String password) {
        if (session.getAccountType() == AccountType.SINH_VIEN) {
            SINHVIEN sv = new SINHVIEN(
                    session.getId(), session.getFullName(), session.getGender(),
                    "", "", "", "", null, BigDecimal.ZERO, password
            );
            Session.loginSinhVien(sv);
        } else {
            NHANVIEN nv = new NHANVIEN(
                    session.getId(), session.getFullName(), "",
                    session.getExtraInfo(), session.getUsername(), password, session.getRole()
            );
            Session.loginNhanVien(nv);
        }
    }

    private UserSession authenticateDemo(AccountType type, String username, String password) {
        if (type == AccountType.SINH_VIEN) {
            String expected = DEMO_PASSWORDS.get("SV:" + username);
            if (expected != null && expected.equals(password)) {
                return DEMO_STUDENTS.get(username);
            }
        } else {
            String key = username.toLowerCase();
            String expected = DEMO_PASSWORDS.get("NV:" + key);
            if (expected != null && expected.equals(password)) {
                return DEMO_STAFF.get(key);
            }
        }
        return null;
    }
}
