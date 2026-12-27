
import Dao.HOADONDAO;
import Dao.AuthService;
import Model.HOADON;
import Model.HOPDONG;
import Model.NHANVIEN;
import Model.PHONG;
import Model.SINHVIEN;
import Model.ThongKeTongQuan;
import Model.UserSession;
import Model.UserSession.AccountType;
import config.DBConnection;
import config.Session;
import ui.EmployeeDashboardFrame;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Date;

public class ProjectTest {
    private static int passed = 0;
    private static int failed = 0;
    private static int skipped = 0;

    public static void main(String[] args) {
        System.out.println("=== BAT DAU CHAY TEST DU AN java_prj ===\n");

        run("Model.HOADON.getTongTien - day du gia tri", ProjectTest::testHoaDonTongTienFull);
        run("Model.HOADON.getTongTien - mot so truong null", ProjectTest::testHoaDonTongTienWithNulls);
        run("Model.HOADON.getTongTien - tat ca null", ProjectTest::testHoaDonTongTienAllNull);
        run("Model.UserSession - constructor & gender null", ProjectTest::testUserSession);
        run("Model.NHANVIEN/SINHVIEN/PHONG/HOPDONG/ThongKeTongQuan", ProjectTest::testModelsBasic);

        run("config.Session - dang nhap nhan vien & phan quyen", ProjectTest::testSessionNhanVienRoles);
        run("config.Session - dang nhap sinh vien & logout", ProjectTest::testSessionSinhVienAndLogout);
        run("config.Session - role khong phan biet hoa thuong", ProjectTest::testSessionCaseInsensitiveRole);

        run("AuthService - dang nhap sinh vien hop le (demo)", ProjectTest::testAuthStudentValid);
        run("AuthService - dang nhap nhan vien hop le (demo)", ProjectTest::testAuthStaffValid);
        run("AuthService - sai mat khau / sai tai khoan / rong / null", ProjectTest::testAuthInvalid);

        run("HOADONDAO.tinhTien - khong mien giam", ProjectTest::testTinhTienNoDiscount);
        run("HOADONDAO.tinhTien - co mien giam 50% va 100%", ProjectTest::testTinhTienWithDiscount);
        run("HOADONDAO.tinhTien - lam tron HALF_UP", ProjectTest::testTinhTienRounding);
        run("HOADONDAO.tinhTien - tieu thu bang 0", ProjectTest::testTinhTienZeroUsage);
        run("HOADONDAO.tinhTien - suc chua <= 0 nem loi", ProjectTest::testTinhTienInvalidCapacity);
        run("HOADONDAO.tinhTien - chi so dien/nuoc moi nho hon cu nem loi", ProjectTest::testTinhTienInvalidReadings);

        run("EmployeeDashboardFrame - phan quyen theo vai tro", ProjectTest::testDashboardRolePermissions);

        checkDatabaseConnection();

        System.out.println("\n=== KET QUA ===");
        System.out.printf("PASS: %d | FAIL: %d | SKIP: %d%n", passed, failed, skipped);

        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void run(String name, Runnable test) {
        try {
            test.run();
            passed++;
            System.out.println("[PASS] " + name);
        } catch (Throwable t) {
            failed++;
            System.out.println("[FAIL] " + name + " -> " + t.getMessage());
        }
    }

    private static void checkDatabaseConnection() {
        String name = "DBConnection - MySQL localhost:3306/hau";
        try (Connection conn = DBConnection.getConnection()) {
            if (conn != null && !conn.isClosed()) {
                passed++;
                System.out.println("[PASS] " + name);
            } else {
                failed++;
                System.out.println("[FAIL] " + name + " -> Connection is null or closed");
            }
        } catch (SQLException e) {
            skipped++;
            System.out.println("[SKIP] " + name + " -> Khong ket noi duoc MySQL (" + e.getMessage() + ")");
        }
    }

    private static void assertEquals(Object expected, Object actual, String msg) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(msg + " | expected=" + expected + ", actual=" + actual);
        }
    }

    private static void assertBigDecimalEquals(String expected, BigDecimal actual, String msg) {
        BigDecimal exp = new BigDecimal(expected);
        if (actual == null || exp.compareTo(actual) != 0) {
            throw new AssertionError(msg + " | expected=" + expected + ", actual=" + actual);
        }
    }

    private static void assertTrue(boolean condition, String msg) {
        if (!condition) {
            throw new AssertionError(msg);
        }
    }

    private static void assertFalse(boolean condition, String msg) {
        if (condition) {
            throw new AssertionError(msg);
        }
    }

    private static void assertNull(Object actual, String msg) {
        if (actual != null) {
            throw new AssertionError(msg + " | expected=null, actual=" + actual);
        }
    }

    private static void assertThrows(Class<? extends Throwable> expectedType, Runnable action, String msg) {
        try {
            action.run();
        } catch (Throwable t) {
            if (expectedType.isInstance(t)) {
                return;
            }
            throw new AssertionError(msg + " | expected=" + expectedType.getSimpleName()
                    + ", actual=" + t.getClass().getSimpleName());
        }
        throw new AssertionError(msg + " | expected exception " + expectedType.getSimpleName() + " nhung khong nem loi");
    }

    private static void testHoaDonTongTienFull() {
        HOADON hd = new HOADON(
                "HDon001", "HD001", "NV04", "05/2026",
                new BigDecimal("100"), new BigDecimal("120"),
                new BigDecimal("10"), new BigDecimal("15"),
                new BigDecimal("400000"),
                new BigDecimal("15000"),
                new BigDecimal("12500"),
                new Date(), "Chưa thanh toán", null
        );
        assertBigDecimalEquals("427500", hd.getTongTien(), "Tong tien hoa don sai");
    }

    private static void testHoaDonTongTienWithNulls() {
        HOADON hd = new HOADON();
        hd.setTienPhong(new BigDecimal("350000.50"));
        hd.setTienDien(null);
        hd.setTienNuoc(new BigDecimal("10000.25"));
        assertBigDecimalEquals("360000.75", hd.getTongTien(), "Tong tien khi co null sai");
    }

    private static void testHoaDonTongTienAllNull() {
        HOADON hd = new HOADON();
        assertBigDecimalEquals("0", hd.getTongTien(), "Tong tien khi tat ca null phai la 0");
    }

    private static void testUserSession() {
        UserSession s = new UserSession(AccountType.NHAN_VIEN, "NV01", "admin", "Nguyen Van Hung", "ADMIN", "BQL", null);
        assertEquals(AccountType.NHAN_VIEN, s.getAccountType(), "accountType");
        assertEquals("NV01", s.getId(), "id");
        assertEquals("admin", s.getUsername(), "username");
        assertEquals("ADMIN", s.getRole(), "role");
        assertEquals("", s.getGender(), "gender null phai thanh chuoi rong");
    }

    private static void testModelsBasic() {
        NHANVIEN nv = new NHANVIEN("NV01", "Hung", "0901", "Truong ban", "admin", "123", "ADMIN");
        assertEquals("NV01", nv.getMaNV(), "NHANVIEN MaNV");
        assertEquals("ADMIN", nv.getVaiTro(), "NHANVIEN VaiTro");

        SINHVIEN sv = new SINHVIEN("74DCTT20001", "An", "Nam", "0902", "an@utt.edu.vn", "74DCTT21", "CNTT", "Khong", new BigDecimal("0"), "123456");
        assertEquals("74DCTT20001", sv.getMaSV(), "SINHVIEN MaSV");
        assertBigDecimalEquals("0", sv.getTyLeMienGiam(), "SINHVIEN TyLeMienGiam");

        PHONG p = new PHONG("P101", "Phong 101", "Khu A", "Nam", "Thuong", 4, new BigDecimal("500000"), "Còn chỗ");
        assertEquals(4, p.getSucChua(), "PHONG SucChua");
        assertBigDecimalEquals("500000", p.getDonGiaThang(), "PHONG DonGiaThang");

        LocalDate bd = LocalDate.of(2026, 9, 1);
        LocalDate kt = LocalDate.of(2027, 1, 31);
        HOPDONG hd = new HOPDONG("HD001", sv.getMaSV(), p.getMaPhong(), nv.getMaNV(), "HK1", "2026-2027", bd, kt, new BigDecimal("500000"), BigDecimal.ZERO, "Đã duyệt");
        assertEquals(bd, hd.getNgayBatDau(), "HOPDONG NgayBatDau");
        assertEquals("Đã duyệt", hd.getTrangThai(), "HOPDONG TrangThai");

        ThongKeTongQuan tk = new ThongKeTongQuan(10, 4, 25, 3, 18, 5, new BigDecimal("12500000"));
        assertEquals(10, tk.getTongPhong(), "TK tongPhong");
        assertEquals(4, tk.getPhongConCho(), "TK phongConCho");
        assertEquals(25, tk.getTongSinhVien(), "TK tongSinhVien");
        assertEquals(3, tk.getHopDongChoDuyet(), "TK hdChoDuyet");
        assertEquals(18, tk.getHopDongDaDuyet(), "TK hdDaDuyet");
        assertEquals(5, tk.getHoaDonChuaThanhToan(), "TK hoaDonChuaTT");
        assertBigDecimalEquals("12500000", tk.getTongDoanhThuDaThu(), "TK doanhThu");
    }

    private static void testSessionNhanVienRoles() {
        Session.logout();
        assertNull(Session.getMaNV(), "Truoc login MaNV phai null");

        Session.loginNhanVien(new NHANVIEN("NV01", "A", "0", "BQL", "admin", "123", "ADMIN"));
        assertTrue(Session.isAdmin(), "Phai la ADMIN");
        assertFalse(Session.isHoSo(), "Khong phai HOSO");
        assertFalse(Session.isThuNgan(), "Khong phai THUNGAN");
        assertFalse(Session.isQuanLy(), "Khong phai QUANLY");
        assertFalse(Session.isSinhVien(), "Khong phai SinhVien");
        assertEquals("NV01", Session.getMaNV(), "MaNV sai");
        assertNull(Session.getMaSV(), "MaSV phai null khi NV login");

        Session.loginNhanVien(new NHANVIEN("NV02", "B", "0", "HoSo", "hoso", "123", "HOSO"));
        assertTrue(Session.isHoSo(), "Phai la HOSO");

        Session.loginNhanVien(new NHANVIEN("NV03", "C", "0", "QuanLy", "quanly", "123", "QUANLY"));
        assertTrue(Session.isQuanLy(), "Phai la QUANLY");

        Session.loginNhanVien(new NHANVIEN("NV04", "D", "0", "ThuNgan", "thungan", "123", "THUNGAN"));
        assertTrue(Session.isThuNgan(), "Phai la THUNGAN");
    }

    private static void testSessionSinhVienAndLogout() {
        SINHVIEN sv = new SINHVIEN();
        sv.setMaSV("74DCTT20001");
        Session.loginSinhVien(sv);

        assertTrue(Session.isSinhVien(), "Phai la SinhVien");
        assertFalse(Session.isAdmin(), "Khong phai ADMIN");
        assertEquals("74DCTT20001", Session.getMaSV(), "MaSV sai");
        assertNull(Session.getMaNV(), "MaNV phai null khi SV login");

        Session.logout();
        assertFalse(Session.isSinhVien(), "Sau logout isSinhVien phai false");
        assertNull(Session.gettknv(), "Sau logout tknv phai null");
        assertNull(Session.getTksv(), "Sau logout tksv phai null");
        assertNull(Session.getMaSV(), "Sau logout MaSV phai null");
    }

    private static void testSessionCaseInsensitiveRole() {
        Session.loginNhanVien(new NHANVIEN("NV01", "A", "0", "BQL", "admin", "123", "admin"));
        assertTrue(Session.isAdmin(), "Role 'admin' thuong van phai duoc nhan la ADMIN");
        Session.logout();
    }

    private static void testAuthStudentValid() {
        AuthService auth = new AuthService();
        UserSession s = auth.authenticateDemo(AccountType.SINH_VIEN, " 74DCTT20001 ", "123456");
        assertTrue(s != null, "SV hop le phai dang nhap thanh cong");
        assertEquals("74DCTT20001", s.getId(), "MaSV sai");
        assertEquals("SINHVIEN", s.getRole(), "Role sai");
        assertEquals("Nam", s.getGender(), "Gioi tinh sai");
    }

    private static void testAuthStaffValid() {
        AuthService auth = new AuthService();
        UserSession s = auth.authenticateDemo(AccountType.NHAN_VIEN, "ADMIN", "123456");
        assertTrue(s != null, "NV hop le phai dang nhap thanh cong");
        assertEquals("NV01", s.getId(), "MaNV sai");
        assertEquals("ADMIN", s.getRole(), "Role sai");
    }

    private static void testAuthInvalid() {
        AuthService auth = new AuthService();
        assertNull(auth.authenticateDemo(AccountType.SINH_VIEN, "74DCTT20001", "sai"), "Sai mat khau SV");
        assertNull(auth.authenticateDemo(AccountType.SINH_VIEN, "khongtontai", "123456"), "Khong ton tai SV");
        assertNull(auth.authenticateDemo(AccountType.NHAN_VIEN, "admin", "sai"), "Sai mat khau NV");
        assertNull(auth.authenticateDemo(AccountType.NHAN_VIEN, "   ", "123456"), "Username chi co khoang trang");
        assertNull(auth.authenticateDemo(AccountType.NHAN_VIEN, null, "123456"), "Username null");
        assertNull(auth.authenticateDemo(AccountType.NHAN_VIEN, "admin", null), "Password null");
        assertNull(auth.authenticateDemo(AccountType.NHAN_VIEN, "admin", ""), "Password rong");
    }

    private static void testTinhTienNoDiscount() {
        BigDecimal[] tien = HOADONDAO.tinhTien(
                new BigDecimal("400000"), new BigDecimal("0"), 4,
                new BigDecimal("100"), new BigDecimal("120"),
                new BigDecimal("10"), new BigDecimal("18")
        );
        assertBigDecimalEquals("400000.00", tien[0], "Tien phong sai");
        assertBigDecimalEquals("15000.00", tien[1], "Tien dien sai");
        assertBigDecimalEquals("20000.00", tien[2], "Tien nuoc sai");
    }

    private static void testTinhTienWithDiscount() {
        BigDecimal[] tien50 = HOADONDAO.tinhTien(
                new BigDecimal("500000"), new BigDecimal("50"), 5,
                new BigDecimal("0"), new BigDecimal("50"),
                new BigDecimal("0"), new BigDecimal("10")
        );
        assertBigDecimalEquals("250000.00", tien50[0], "Tien phong giam 50% sai");
        assertBigDecimalEquals("30000.00", tien50[1], "Tien dien sai");
        assertBigDecimalEquals("20000.00", tien50[2], "Tien nuoc sai");

        BigDecimal[] tien100 = HOADONDAO.tinhTien(
                new BigDecimal("500000"), new BigDecimal("100"), 5,
                BigDecimal.ZERO, BigDecimal.ZERO,
                BigDecimal.ZERO, BigDecimal.ZERO
        );
        assertBigDecimalEquals("0.00", tien100[0], "Tien phong giam 100% phai bang 0");
    }

    private static void testTinhTienRounding() {
        BigDecimal[] tien = HOADONDAO.tinhTien(
                new BigDecimal("300000"), new BigDecimal("33.33"), 3,
                new BigDecimal("0"), new BigDecimal("1"),
                new BigDecimal("0"), new BigDecimal("1")
        );
        assertBigDecimalEquals("200010.00", tien[0], "Tien phong giam 33.33% sai");
        assertBigDecimalEquals("1000.00", tien[1], "Tien dien chia 3 sai");
        assertBigDecimalEquals("3333.33", tien[2], "Tien nuoc chia 3 lam tron HALF_UP sai");
    }

    private static void testTinhTienZeroUsage() {
        BigDecimal[] tien = HOADONDAO.tinhTien(
                new BigDecimal("450000"), BigDecimal.ZERO, 6,
                new BigDecimal("150"), new BigDecimal("150"),
                new BigDecimal("25"), new BigDecimal("25")
        );
        assertBigDecimalEquals("450000.00", tien[0], "Tien phong sai");
        assertBigDecimalEquals("0.00", tien[1], "Tien dien bang 0");
        assertBigDecimalEquals("0.00", tien[2], "Tien nuoc bang 0");
    }

    private static void testTinhTienInvalidCapacity() {
        assertThrows(IllegalArgumentException.class, () -> HOADONDAO.tinhTien(
                new BigDecimal("400000"), BigDecimal.ZERO, 0,
                BigDecimal.ZERO, BigDecimal.ONE, BigDecimal.ZERO, BigDecimal.ONE
        ), "sucChua = 0 phai nem IllegalArgumentException");

        assertThrows(IllegalArgumentException.class, () -> HOADONDAO.tinhTien(
                new BigDecimal("400000"), BigDecimal.ZERO, -2,
                BigDecimal.ZERO, BigDecimal.ONE, BigDecimal.ZERO, BigDecimal.ONE
        ), "sucChua < 0 phai nem IllegalArgumentException");
    }

    private static void testTinhTienInvalidReadings() {
        assertThrows(IllegalArgumentException.class, () -> HOADONDAO.tinhTien(
                new BigDecimal("400000"), BigDecimal.ZERO, 4,
                new BigDecimal("100"), new BigDecimal("99"),
                new BigDecimal("10"), new BigDecimal("10")
        ), "dienMoi < dienCu phai nem IllegalArgumentException");

        assertThrows(IllegalArgumentException.class, () -> HOADONDAO.tinhTien(
                new BigDecimal("400000"), BigDecimal.ZERO, 4,
                new BigDecimal("100"), new BigDecimal("100"),
                new BigDecimal("20"), new BigDecimal("19")
        ), "nuocMoi < nuocCu phai nem IllegalArgumentException");
    }

    private static void testDashboardRolePermissions() {
        assertTrue(EmployeeDashboardFrame.canAccessPage("ADMIN", EmployeeDashboardFrame.PAGE_OVERVIEW), "ADMIN OVERVIEW");
        assertTrue(EmployeeDashboardFrame.canAccessPage("admin", EmployeeDashboardFrame.PAGE_STUDENTS), "admin STUDENTS");
        assertTrue(EmployeeDashboardFrame.canAccessPage("ADMIN", EmployeeDashboardFrame.PAGE_ROOMS), "ADMIN ROOMS");
        assertTrue(EmployeeDashboardFrame.canAccessPage("ADMIN", EmployeeDashboardFrame.PAGE_CONTRACTS), "ADMIN CONTRACTS");
        assertTrue(EmployeeDashboardFrame.canAccessPage("ADMIN", EmployeeDashboardFrame.PAGE_INVOICES), "ADMIN INVOICES");
        assertTrue(EmployeeDashboardFrame.canAccessPage("ADMIN", EmployeeDashboardFrame.PAGE_PROFILE), "ADMIN PROFILE");

        assertTrue(EmployeeDashboardFrame.canAccessPage("HOSO", EmployeeDashboardFrame.PAGE_OVERVIEW), "HOSO OVERVIEW");
        assertTrue(EmployeeDashboardFrame.canAccessPage("HOSO", EmployeeDashboardFrame.PAGE_STUDENTS), "HOSO STUDENTS");
        assertTrue(EmployeeDashboardFrame.canAccessPage("HOSO", EmployeeDashboardFrame.PAGE_ROOMS), "HOSO ROOMS");
        assertTrue(EmployeeDashboardFrame.canAccessPage("HOSO", EmployeeDashboardFrame.PAGE_CONTRACTS), "HOSO CONTRACTS");
        assertFalse(EmployeeDashboardFrame.canAccessPage("HOSO", EmployeeDashboardFrame.PAGE_INVOICES), "HOSO INVOICES");
        assertTrue(EmployeeDashboardFrame.canAccessPage("HOSO", EmployeeDashboardFrame.PAGE_PROFILE), "HOSO PROFILE");

        assertTrue(EmployeeDashboardFrame.canAccessPage("QUANLY", EmployeeDashboardFrame.PAGE_OVERVIEW), "QUANLY OVERVIEW");
        assertTrue(EmployeeDashboardFrame.canAccessPage("QUANLY", EmployeeDashboardFrame.PAGE_STUDENTS), "QUANLY STUDENTS");
        assertTrue(EmployeeDashboardFrame.canAccessPage("QUANLY", EmployeeDashboardFrame.PAGE_ROOMS), "QUANLY ROOMS");
        assertFalse(EmployeeDashboardFrame.canAccessPage("QUANLY", EmployeeDashboardFrame.PAGE_CONTRACTS), "QUANLY CONTRACTS");
        assertFalse(EmployeeDashboardFrame.canAccessPage("QUANLY", EmployeeDashboardFrame.PAGE_INVOICES), "QUANLY INVOICES");
        assertTrue(EmployeeDashboardFrame.canAccessPage("QUANLY", EmployeeDashboardFrame.PAGE_PROFILE), "QUANLY PROFILE");

        assertTrue(EmployeeDashboardFrame.canAccessPage("THUNGAN", EmployeeDashboardFrame.PAGE_OVERVIEW), "THUNGAN OVERVIEW");
        assertFalse(EmployeeDashboardFrame.canAccessPage("THUNGAN", EmployeeDashboardFrame.PAGE_STUDENTS), "THUNGAN STUDENTS");
        assertFalse(EmployeeDashboardFrame.canAccessPage("THUNGAN", EmployeeDashboardFrame.PAGE_ROOMS), "THUNGAN ROOMS");
        assertTrue(EmployeeDashboardFrame.canAccessPage("THUNGAN", EmployeeDashboardFrame.PAGE_CONTRACTS), "THUNGAN CONTRACTS");
        assertTrue(EmployeeDashboardFrame.canAccessPage("THUNGAN", EmployeeDashboardFrame.PAGE_INVOICES), "THUNGAN INVOICES");
        assertTrue(EmployeeDashboardFrame.canAccessPage("THUNGAN", EmployeeDashboardFrame.PAGE_PROFILE), "THUNGAN PROFILE");
    }
}
