package dao;

import model.UserSession;
import model.UserSession.AccountType;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;

/**
 * Xử lý xác thực tài khoản theo 2 bảng SINHVIEN và NHANVIEN trong CSDL `hau`.
 * Hỗ trợ kết nối MySQL JDBC và có sẵn dữ liệu mẫu từ ktx_utt_5_bang.sql để chạy thử ngay.
 */
public class AuthService {
    private static final String JDBC_URL  = "jdbc:mysql://localhost:3306/hau?useSSL=false&serverTimezone=UTC";
    private static final String JDBC_USER = "root";
    private static final String JDBC_PASS = "";

    private static final Map<String, UserSession> DEMO_STUDENTS = new HashMap<>();
    private static final Map<String, UserSession> DEMO_STAFF = new HashMap<>();
    private static final Map<String, String> DEMO_PASSWORDS = new HashMap<>();

    static {
        // Dữ liệu mẫu khớp với ktx_utt_5_bang.sql
        registerDemoStudent("74DCTT20001", "Nguyễn Minh An", "Nam", "74DCTT21 - Công nghệ thông tin", "123456");
        registerDemoStudent("74DCTT20002", "Trần Quốc Bảo", "Nam", "74DCTT21 - Công nghệ thông tin", "123456");
        registerDemoStudent("74DCTT20003", "Lê Hoàng Cường", "Nam", "73DCHT22 - Công trình", "123456");
        registerDemoStudent("74DCTT20004", "Phạm Thị Dung", "Nữ", "74DCKT21 - Kinh tế vận tải", "123456");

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
     * Xác thực đăng nhập. Ưu tiên MySQL nếu có driver & kết nối thành công;
     * nếu chưa cấu hình MySQL sẽ dùng dữ liệu mẫu nội bộ.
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

        return authenticateDemo(type, cleanUser, password);
    }

    private UserSession tryAuthenticateJdbc(AccountType type, String username, String password) {
        String sql = (type == AccountType.SINH_VIEN)
                ? "SELECT MaSV, HoTen, GioiTinh, Lop, Khoa FROM SINHVIEN WHERE MaSV = ? AND MatKhau = ?"
                : "SELECT MaNV, TenTK, HoTen, VaiTro, ChucVu FROM NHANVIEN WHERE TenTK = ? AND MatKhau = ?";

        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    if (type == AccountType.SINH_VIEN) {
                        String maSv = rs.getString("MaSV");
                        String hoTen = rs.getString("HoTen");
                        String gioiTinh = rs.getString("GioiTinh");
                        String extra = rs.getString("Lop") + " - " + rs.getString("Khoa");
                        return new UserSession(AccountType.SINH_VIEN, maSv, maSv, hoTen, "SINHVIEN", extra, gioiTinh);
                    } else {
                        String maNv = rs.getString("MaNV");
                        String tenTk = rs.getString("TenTK");
                        String hoTen = rs.getString("HoTen");
                        String vaiTro = rs.getString("VaiTro");
                        String chucVu = rs.getString("ChucVu");
                        return new UserSession(AccountType.NHAN_VIEN, maNv, tenTk, hoTen, vaiTro, chucVu);
                    }
                }
            }
        } catch (Exception ignored) {
            // Chưa cài MySQL Connector hoặc chưa bật MySQL -> chuyển sang dữ liệu mẫu
        }
        return null;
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
