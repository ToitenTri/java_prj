import Dao.AuthService;
import Dao.HOADONDAO;
import Dao.HOPDONGDAO;
import Model.UserSession.AccountType;
import config.DBConnection;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Kiểm thử nghiệp vụ với MySQL. Chỉ chạy trên bản sao mới của hau.sql tên ktx_workflow_test. */
public class KtxWorkflowIntegrationTest {
    public static void main(String[] args) throws Exception {
        try (var connection = DBConnection.getConnection()) {
            if (!"ktx_workflow_test".equals(connection.getCatalog()))
                throw new IllegalStateException("Chỉ chạy trên bản sao ktx_workflow_test.");
        }
        var auth = new AuthService();
        var student = auth.authenticate(AccountType.SINH_VIEN, "74DCTT20008", "123456");
        var staff = auth.authenticate(AccountType.NHAN_VIEN, "admin", "123456");
        check(student != null && staff != null, "Đăng nhập bằng MySQL");
        check(auth.authenticate(AccountType.NHAN_VIEN, "admin", "invalid") == null, "Sai mật khẩu");
        var contracts = new HOPDONGDAO();
        var bills = new HOADONDAO();
        var zero = BigDecimal.ZERO;
        var today = LocalDate.now();
        for (String role : new String[]{"hoso", "quanly", "thungan"}) {
            var account = auth.authenticate(AccountType.NHAN_VIEN, role, "123456");
            check(account != null && role.equalsIgnoreCase(account.getRole()), "Đăng nhập " + role);
        }
        var rooms = new Dao.PHONGDAO();
        var room = new Model.PHONG("TEST-1", "Phòng test", "A1", "Nam", "Đơn", 1, BigDecimal.TEN, "Còn chỗ");
        var students = new Dao.SINHVIENDAO();
        var fixture = new Model.SINHVIEN("TEST-SV", "Sinh viên test", "Nam", "", "", "L1", "CNTT", "", zero, "test");
        check(rooms.insert(room) && students.insert(fixture), "Thêm phòng và sinh viên");
        try {
            room.setTenPhong("Đã sửa");
            fixture.setHoTen("Tên mới");
            check(rooms.update(room) && "Đã sửa".equals(rooms.getById("TEST-1").getTenPhong()), "Sửa phòng");
            check(students.update(fixture) && students.updateContact("TEST-SV", "0900000000", "test@example.com")
                    && "test@example.com".equals(students.getById("TEST-SV").getEmail()), "Sửa và tải lại hồ sơ sinh viên");
            var staffDao = new Dao.NHANVIENDAO();
            String originalPhone = staffDao.getById(staff.getId()).getSoDienThoai();
            try {
                check(staffDao.updateContact(staff.getId(), "0910000000")
                        && "0910000000".equals(staffDao.getById(staff.getId()).getSoDienThoai()), "Lưu hồ sơ nhân viên");
            } finally {
                staffDao.updateContact(staff.getId(), originalPhone);
            }
            var one = contracts.dangKy("TEST-SV", "HK2", "2026-2027");
            var two = contracts.dangKy(student.getId(), "HK2", "2026-2027");
            try {
                contracts.duyet(one, "TEST-1", staff.getId(), today, today.plusMonths(2), zero);
                boolean full = false;
                try { contracts.duyet(two, "TEST-1", staff.getId(), today, today.plusMonths(2), zero); }
                catch (IllegalStateException expected) { full = true; }
                check(full && "Chờ duyệt".equals(contracts.getById(two).getTrangThai()), "Chặn phòng đầy và rollback");
                check(contracts.tuChoi(two, staff.getId()), "Từ chối đơn");
                check(contracts.ketThuc(one) && "Còn chỗ".equals(rooms.getById("TEST-1").getTinhTrangPhong()), "Trả phòng");
            } finally {
                contracts.delete(one);
                contracts.delete(two);
            }
        } finally {
            check(students.delete("TEST-SV") && rooms.delete("TEST-1"), "Xóa dữ liệu thử");
        }
        String id = contracts.dangKy(student.getId(), "HK2", "2026-2027");
        String bill = null;
        try {
            boolean duplicateBlocked = false;
            try { contracts.dangKy(student.getId(), "HK2", "2026-2027"); }
            catch (IllegalStateException expected) { duplicateBlocked = true; }
            check(duplicateBlocked, "Chặn đăng ký trùng");
            contracts.duyet(id, "A1-101", staff.getId(), today, today.plusMonths(5), zero);
            check("Đã duyệt".equals(contracts.getById(id).getTrangThai()), "Duyệt hợp đồng");
            bill = bills.lapHoaDon(id, staff.getId(), "2027-02", zero, BigDecimal.TEN, zero, BigDecimal.ONE, today.plusDays(10));
            boolean duplicatePeriod = false;
            try { bills.lapHoaDon(id, staff.getId(), "02/2027", zero, BigDecimal.TEN, zero, BigDecimal.ONE, today.plusDays(10)); }
            catch (IllegalStateException expected) { duplicatePeriod = true; }
            check(duplicatePeriod, "Chặn hóa đơn cùng kỳ khác định dạng");
            check(bills.thanhToan(bill) && !bills.thanhToan(bill), "Thu tiền đúng một lần");
            var loggedIn = auth.authenticate(AccountType.SINH_VIEN, student.getUsername(), "123456");
            String paidId = bill;
            check(bills.getByMaSV(loggedIn.getId()).stream().anyMatch(b -> paidId.equals(b.getMaHoaDon())
                    && "Đã thanh toán".equals(b.getTrangThaiThanhToan())), "Tải lại hóa đơn đã thanh toán");
            check(bills.getByMaSV("74DCTT20001").stream().noneMatch(b -> paidId.equals(b.getMaHoaDon())), "Phân tách hóa đơn sinh viên");
        } finally {
            if (bill != null) bills.delete(bill);
            contracts.delete(id);
        }
    }

    private static void check(boolean valid, String name) {
        if (!valid) throw new AssertionError(name);
        System.out.println("[PASS] " + name);
    }
}
