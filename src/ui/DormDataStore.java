package ui;

import Dao.HOADONDAO;
import Dao.HOPDONGDAO;
import Dao.NHANVIENDAO;
import Dao.PHONGDAO;
import Dao.SINHVIENDAO;
import Dao.THONGKEDAO;
import Model.HOADON;
import Model.HOPDONG;
import Model.NHANVIEN;
import Model.PHONG;
import Model.SINHVIEN;
import Model.ThongKeTongQuan;
import config.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Lớp dữ liệu trung tâm cho toàn bộ giao diện Java Swing.
 * - Ưu tiên kết nối MySQL (bảng hau) thông qua các DAO có sẵn.
 * - Nếu chưa bật MySQL, tự động dùng dữ liệu mẫu khớp 100% với src/Database/hau.sql
 *   và áp dụng đúng các quy tắc nghiệp vụ (giới tính khu, sức chứa, công thức điện nước, trạng thái).
 */
public class DormDataStore {
    private static final DormDataStore INSTANCE = new DormDataStore();

    private final PHONGDAO phongDao = new PHONGDAO();
    private final SINHVIENDAO sinhVienDao = new SINHVIENDAO();
    private final NHANVIENDAO nhanVienDao = new NHANVIENDAO();
    private final HOPDONGDAO hopDongDao = new HOPDONGDAO();
    private final HOADONDAO hoaDonDao = new HOADONDAO();
    private final THONGKEDAO thongKeDao = new THONGKEDAO();

    private final List<PHONG> demoRooms = new ArrayList<>();
    private final List<SINHVIEN> demoStudents = new ArrayList<>();
    private final List<NHANVIEN> demoStaff = new ArrayList<>();
    private final List<HOPDONG> demoContracts = new ArrayList<>();
    private final List<HOADON> demoInvoices = new ArrayList<>();
    private final List<Runnable> changeListeners = new ArrayList<>();

    private boolean usingDatabase = false;

    private DormDataStore() {
        seedDemoDataMatchingSql();
        checkConnection();
    }

    public static DormDataStore getInstance() {
        return INSTANCE;
    }

    public void addChangeListener(Runnable listener) {
        if (listener != null && !changeListeners.contains(listener)) {
            changeListeners.add(listener);
        }
    }

    public void removeChangeListener(Runnable listener) {
        changeListeners.remove(listener);
    }

    private void notifyChanged() {
        for (Runnable r : new ArrayList<>(changeListeners)) {
            r.run();
        }
    }

    /**
     * Kiểm tra kết nối MySQL thực tế.
     */
    public boolean checkConnection() {
        try (Connection conn = DBConnection.getConnection()) {
            usingDatabase = conn != null && !conn.isClosed();
        } catch (Exception ignored) {
            usingDatabase = false;
        }
        return usingDatabase;
    }

    public boolean isUsingDatabase() {
        return usingDatabase;
    }

    public String getModeLabel() {
        return usingDatabase ? "MySQL: hau" : "Dữ liệu mẫu (offline)";
    }

    /**
     * Dữ liệu mẫu khớp 100% với src/Database/hau.sql và ktx_utt_5_bang.sql.
     */
    private void seedDemoDataMatchingSql() {
        demoRooms.clear();
        demoRooms.add(new PHONG("A1-101", "Phòng A1-101", "Tòa nhà A1 (Nam)", "Nam", "Dịch vụ 4 người", 4, new BigDecimal("320000.00"), "Còn chỗ"));
        demoRooms.add(new PHONG("A1-102", "Phòng A1-102", "Tòa nhà A1 (Nam)", "Nam", "Tiêu chuẩn 6 người", 6, new BigDecimal("175000.00"), "Còn chỗ"));
        demoRooms.add(new PHONG("A1-201", "Phòng A1-201", "Tòa nhà A1 (Nam)", "Nam", "Tiêu chuẩn 8 người", 8, new BigDecimal("150000.00"), "Còn chỗ"));
        demoRooms.add(new PHONG("A1-202", "Phòng A1-202", "Tòa nhà A1 (Nam)", "Nam", "Dịch vụ 4 người", 4, new BigDecimal("320000.00"), "Hết chỗ"));
        demoRooms.add(new PHONG("A2-101", "Phòng A2-101", "Tòa nhà A2 (Nữ)", "Nữ", "Dịch vụ 4 người", 4, new BigDecimal("320000.00"), "Còn chỗ"));
        demoRooms.add(new PHONG("A2-102", "Phòng A2-102", "Tòa nhà A2 (Nữ)", "Nữ", "Tiêu chuẩn 6 người", 6, new BigDecimal("175000.00"), "Còn chỗ"));
        demoRooms.add(new PHONG("A2-201", "Phòng A2-201", "Tòa nhà A2 (Nữ)", "Nữ", "Tiêu chuẩn 8 người", 8, new BigDecimal("150000.00"), "Còn chỗ"));

        demoStudents.clear();
        demoStudents.add(new SINHVIEN("74DCTT20001", "Nguyễn Minh An", "Nam", "0981112201", "an.nm@utt.edu.vn", "74DCTT21", "Công nghệ thông tin", null, new BigDecimal("0.00"), "123456"));
        demoStudents.add(new SINHVIEN("74DCTT20002", "Trần Quốc Bảo", "Nam", "0981112202", "bao.tq@utt.edu.vn", "74DCTT21", "Công nghệ thông tin", "Con thương binh", new BigDecimal("50.00"), "123456"));
        demoStudents.add(new SINHVIEN("74DCTT20003", "Lê Hoàng Cường", "Nam", "0981112203", "cuong.lh@utt.edu.vn", "73DCHT22", "Công trình", "Hộ nghèo", new BigDecimal("100.00"), "123456"));
        demoStudents.add(new SINHVIEN("74DCTT20004", "Phạm Thị Dung", "Nữ", "0981112204", "dung.pt@utt.edu.vn", "74DCKT21", "Kinh tế vận tải", "Dân tộc thiểu số", new BigDecimal("30.00"), "123456"));
        demoStudents.add(new SINHVIEN("74DCTT20005", "Vũ Thu Hà", "Nữ", "0981112205", "ha.vt@utt.edu.vn", "74DCKT21", "Kinh tế vận tải", null, new BigDecimal("0.00"), "123456"));
        demoStudents.add(new SINHVIEN("74DCTT20006", "Hoàng Văn Kiên", "Nam", "0981112206", "kien.hv@utt.edu.vn", "74DCTT22", "Công nghệ thông tin", null, new BigDecimal("0.00"), "123456"));
        demoStudents.add(new SINHVIEN("74DCTT20007", "Đỗ Thị Lan", "Nữ", "0981112207", "lan.dt@utt.edu.vn", "74DCTT22", "Công nghệ thông tin", "Hộ cận nghèo", new BigDecimal("50.00"), "123456"));
        demoStudents.add(new SINHVIEN("74DCTT20008", "Bùi Đức Mạnh", "Nam", "0981112208", "manh.bd@utt.edu.vn", "73DCCO21", "Cơ khí", null, new BigDecimal("0.00"), "123456"));

        demoStaff.clear();
        demoStaff.add(new NHANVIEN("NV01", "Nguyễn Văn Hùng", "0912345601", "Lãnh đạo BQL KTX", "admin", "123456", "ADMIN"));
        demoStaff.add(new NHANVIEN("NV02", "Nguyễn Văn Đạt", "0912345602", "Tổ Hồ sơ - Sinh viên", "hoso", "123456", "HOSO"));
        demoStaff.add(new NHANVIEN("NV03", "Trần Minh Quân", "0912345603", "Tổ Quản lý tòa nhà", "quanly", "123456", "QUANLY"));
        demoStaff.add(new NHANVIEN("NV04", "Lê Thị Mai", "0912345604", "Tổ Kế toán - Thu ngân", "thungan", "123456", "THUNGAN"));

        demoContracts.clear();
        demoContracts.add(new HOPDONG("HD001", "74DCTT20001", "A1-101", "NV02", "HK1", "2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 2, 1), new BigDecimal("320000.00"), new BigDecimal("0.00"), "Đã duyệt"));
        demoContracts.add(new HOPDONG("HD002", "74DCTT20002", "A1-101", "NV02", "HK1", "2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 20), new BigDecimal("320000.00"), new BigDecimal("50.00"), "Đã duyệt"));
        demoContracts.add(new HOPDONG("HD003", "74DCTT20003", "A1-102", "NV02", "HK1", "2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 2, 1), new BigDecimal("175000.00"), new BigDecimal("100.00"), "Đã duyệt"));
        demoContracts.add(new HOPDONG("HD004", "74DCTT20004", "A2-101", "NV02", "HK1", "2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 2, 1), new BigDecimal("320000.00"), new BigDecimal("30.00"), "Đã duyệt"));
        demoContracts.add(new HOPDONG("HD005", "74DCTT20005", "A2-101", "NV02", "HK1", "2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 25), new BigDecimal("320000.00"), new BigDecimal("0.00"), "Đã duyệt"));
        demoContracts.add(new HOPDONG("HD006", "74DCTT20006", null, null, "HK1", "2026-2027", null, null, BigDecimal.ZERO, new BigDecimal("0.00"), "Chờ duyệt"));
        demoContracts.add(new HOPDONG("HD007", "74DCTT20007", null, null, "HK1", "2026-2027", null, null, BigDecimal.ZERO, new BigDecimal("50.00"), "Chờ duyệt"));
        demoContracts.add(new HOPDONG("HD008", "74DCTT20008", null, "NV02", "HK1", "2026-2027", null, null, BigDecimal.ZERO, new BigDecimal("0.00"), "Từ chối"));

        demoInvoices.clear();
        demoInvoices.add(new HOADON("HDon001", "HD001", "NV04", "10/2026",
                new BigDecimal("120.00"), new BigDecimal("160.00"),
                new BigDecimal("40.00"), new BigDecimal("52.00"),
                new BigDecimal("320000.00"), new BigDecimal("30000.00"), new BigDecimal("30000.00"),
                Date.valueOf(LocalDate.of(2026, 10, 24)), "Đã thanh toán", Date.valueOf(LocalDate.of(2026, 10, 22))));
        demoInvoices.add(new HOADON("HDon002", "HD002", "NV04", "10/2026",
                new BigDecimal("120.00"), new BigDecimal("160.00"),
                new BigDecimal("40.00"), new BigDecimal("52.00"),
                new BigDecimal("160000.00"), new BigDecimal("30000.00"), new BigDecimal("30000.00"),
                Date.valueOf(LocalDate.of(2026, 10, 24)), "Chưa thanh toán", null));
        demoInvoices.add(new HOADON("HDon003", "HD004", "NV04", "10/2026",
                new BigDecimal("200.00"), new BigDecimal("230.00"),
                new BigDecimal("60.00"), new BigDecimal("70.00"),
                new BigDecimal("224000.00"), new BigDecimal("22500.00"), new BigDecimal("25000.00"),
                Date.valueOf(LocalDate.of(2026, 10, 24)), "Đã thanh toán", Date.valueOf(LocalDate.of(2026, 10, 21))));
        demoInvoices.add(new HOADON("HDon004", "HD005", "NV04", "10/2026",
                new BigDecimal("200.00"), new BigDecimal("230.00"),
                new BigDecimal("60.00"), new BigDecimal("70.00"),
                new BigDecimal("320000.00"), new BigDecimal("22500.00"), new BigDecimal("25000.00"),
                Date.valueOf(LocalDate.of(2026, 10, 24)), "Chưa thanh toán", null));
    }

    // ==================== TỔNG QUAN ====================

    public ThongKeTongQuan getOverviewStats() {
        if (usingDatabase) {
            try {
                return thongKeDao.layThongKe();
            } catch (SQLException ignored) {
                usingDatabase = false;
            }
        }
        int tongPhong = demoRooms.size();
        int phongConCho = 0;
        for (PHONG p : demoRooms) {
            if ("Còn chỗ".equals(p.getTinhTrangPhong())) phongConCho++;
        }
        int tongSV = demoStudents.size();
        int choDuyet = 0;
        int daDuyet = 0;
        for (HOPDONG hd : demoContracts) {
            if ("Chờ duyệt".equals(hd.getTrangThai())) choDuyet++;
            else if ("Đã duyệt".equals(hd.getTrangThai())) daDuyet++;
        }
        int hdChuaTT = 0;
        BigDecimal doanhThu = BigDecimal.ZERO;
        for (HOADON h : demoInvoices) {
            if ("Chưa thanh toán".equals(h.getTrangThaiThanhToan())) hdChuaTT++;
            else if ("Đã thanh toán".equals(h.getTrangThaiThanhToan())) doanhThu = doanhThu.add(h.getTongTien());
        }
        return new ThongKeTongQuan(tongPhong, phongConCho, tongSV, choDuyet, daDuyet, hdChuaTT, doanhThu);
    }

    // ==================== PHÒNG ====================

    public List<PHONG> getAllRooms() {
        if (usingDatabase) {
            try {
                List<PHONG> list = phongDao.getAll();
                list.sort(Comparator.comparing(PHONG::getMaPhong));
                return list;
            } catch (SQLException ignored) {
                usingDatabase = false;
            }
        }
        List<PHONG> copy = new ArrayList<>(demoRooms);
        copy.sort(Comparator.comparing(PHONG::getMaPhong));
        return copy;
    }

    public PHONG getRoomById(String maPhong) {
        if (maPhong == null) return null;
        for (PHONG p : getAllRooms()) {
            if (maPhong.equalsIgnoreCase(p.getMaPhong())) return p;
        }
        return null;
    }

    public int countOccupants(String maPhong) {
        if (maPhong == null) return 0;
        if (usingDatabase) {
            try {
                return phongDao.demDangO(maPhong);
            } catch (SQLException ignored) {
                usingDatabase = false;
            }
        }
        int count = 0;
        for (HOPDONG hd : demoContracts) {
            if (maPhong.equalsIgnoreCase(hd.getMaPhong()) && "Đã duyệt".equals(hd.getTrangThai())) {
                count++;
            }
        }
        return count;
    }

    public void addRoom(PHONG p) throws Exception {
        if (p.getMaPhong() == null || p.getMaPhong().trim().isEmpty()) {
            throw new IllegalArgumentException("Mã phòng không được để trống.");
        }
        if (p.getSucChua() <= 0) {
            throw new IllegalArgumentException("Sức chứa phải lớn hơn 0.");
        }
        if (p.getDonGiaThang() == null || p.getDonGiaThang().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Đơn giá không hợp lệ.");
        }
        if (getRoomById(p.getMaPhong()) != null) {
            throw new IllegalStateException("Mã phòng " + p.getMaPhong() + " đã tồn tại.");
        }
        if (usingDatabase) {
            phongDao.insert(p);
        } else {
            demoRooms.add(p);
        }
        notifyChanged();
    }

    public void updateRoom(PHONG p) throws Exception {
        if (p.getSucChua() <= 0) {
            throw new IllegalArgumentException("Sức chứa phải lớn hơn 0.");
        }
        if (p.getDonGiaThang() == null || p.getDonGiaThang().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Đơn giá không hợp lệ.");
        }
        if (usingDatabase) {
            phongDao.update(p);
        } else {
            for (int i = 0; i < demoRooms.size(); i++) {
                if (demoRooms.get(i).getMaPhong().equalsIgnoreCase(p.getMaPhong())) {
                    demoRooms.set(i, p);
                    break;
                }
            }
        }
        notifyChanged();
    }

    public void deleteRoom(String maPhong) throws Exception {
        for (HOPDONG hd : getAllContracts()) {
            if (maPhong.equalsIgnoreCase(hd.getMaPhong())) {
                throw new IllegalStateException("Không thể xóa phòng " + maPhong + " vì đang có hợp đồng liên quan (" + hd.getMaHD() + ").");
            }
        }
        if (usingDatabase) {
            phongDao.delete(maPhong);
        } else {
            demoRooms.removeIf(p -> p.getMaPhong().equalsIgnoreCase(maPhong));
        }
        notifyChanged();
    }

    // ==================== SINH VIÊN ====================

    public List<SINHVIEN> getAllStudents() {
        if (usingDatabase) {
            try {
                List<SINHVIEN> list = sinhVienDao.getAll();
                list.sort(Comparator.comparing(SINHVIEN::getMaSV));
                return list;
            } catch (SQLException ignored) {
                usingDatabase = false;
            }
        }
        List<SINHVIEN> copy = new ArrayList<>(demoStudents);
        copy.sort(Comparator.comparing(SINHVIEN::getMaSV));
        return copy;
    }

    public SINHVIEN getStudentById(String maSV) {
        if (maSV == null) return null;
        if (usingDatabase) {
            try {
                return sinhVienDao.getById(maSV);
            } catch (SQLException ignored) {
                usingDatabase = false;
            }
        }
        for (SINHVIEN sv : demoStudents) {
            if (maSV.equalsIgnoreCase(sv.getMaSV())) return sv;
        }
        return null;
    }

    public void addStudent(SINHVIEN sv) throws Exception {
        if (sv.getMaSV() == null || sv.getMaSV().trim().isEmpty()
                || sv.getHoTen() == null || sv.getHoTen().trim().isEmpty()) {
            throw new IllegalArgumentException("Mã sinh viên và họ tên không được để trống.");
        }
        if (getStudentById(sv.getMaSV()) != null) {
            throw new IllegalStateException("Mã sinh viên " + sv.getMaSV() + " đã tồn tại.");
        }
        if (usingDatabase) {
            sinhVienDao.insert(sv);
        } else {
            demoStudents.add(sv);
        }
        notifyChanged();
    }

    public void updateStudent(SINHVIEN sv) throws Exception {
        if (sv.getHoTen() == null || sv.getHoTen().trim().isEmpty()) {
            throw new IllegalArgumentException("Họ tên không được để trống.");
        }
        if (usingDatabase) {
            sinhVienDao.update(sv);
        } else {
            for (int i = 0; i < demoStudents.size(); i++) {
                if (demoStudents.get(i).getMaSV().equalsIgnoreCase(sv.getMaSV())) {
                    demoStudents.set(i, sv);
                    break;
                }
            }
        }
        notifyChanged();
    }

    public void deleteStudent(String maSV) throws Exception {
        for (HOPDONG hd : getAllContracts()) {
            if (maSV.equalsIgnoreCase(hd.getMaSV())) {
                throw new IllegalStateException("Không thể xóa sinh viên " + maSV + " vì đang có hợp đồng " + hd.getMaHD() + ".");
            }
        }
        if (usingDatabase) {
            sinhVienDao.delete(maSV);
        } else {
            demoStudents.removeIf(sv -> sv.getMaSV().equalsIgnoreCase(maSV));
        }
        notifyChanged();
    }

    public void updateStudentContact(String maSV, String sdt, String email) throws Exception {
        SINHVIEN sv = getStudentById(maSV);
        if (sv == null) throw new IllegalArgumentException("Không tìm thấy sinh viên.");
        if (!sdt.isEmpty() && !sdt.matches("\\d{9,11}")) {
            throw new IllegalArgumentException("Số điện thoại phải gồm 9-11 chữ số.");
        }
        if (!email.isEmpty() && !email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            throw new IllegalArgumentException("Email không đúng định dạng.");
        }
        sv.setSoDienThoai(sdt);
        sv.setEmail(email);
        updateStudent(sv);
    }

    public void changeStudentPassword(String maSV, String oldPass, String newPass) throws Exception {
        SINHVIEN sv = getStudentById(maSV);
        if (sv == null) throw new IllegalArgumentException("Không tìm thấy sinh viên.");
        if (!sv.getMatKhau().equals(oldPass)) {
            throw new IllegalArgumentException("Mật khẩu hiện tại không đúng.");
        }
        if (newPass == null || newPass.length() < 4) {
            throw new IllegalArgumentException("Mật khẩu mới phải có ít nhất 4 ký tự.");
        }
        sv.setMatKhau(newPass);
        updateStudent(sv);
    }

    /**
     * Lấy trạng thái cư trú hiển thị của SV dựa trên bảng HOPDONG.
     */
    public String getStudentDisplayStatus(String maSV) {
        String fallback = "Chưa đăng ký";
        for (HOPDONG hd : getAllContracts()) {
            if (!maSV.equalsIgnoreCase(hd.getMaSV())) continue;
            if ("Đã duyệt".equals(hd.getTrangThai())) return "Đang ở";
            if ("Chờ duyệt".equals(hd.getTrangThai())) fallback = "Chờ duyệt";
            else if ("Hết hạn".equals(hd.getTrangThai()) && "Chưa đăng ký".equals(fallback)) fallback = "Hết hạn";
            else if ("Từ chối".equals(hd.getTrangThai()) && "Chưa đăng ký".equals(fallback)) fallback = "Từ chối";
        }
        return fallback;
    }

    public String getStudentCurrentRoom(String maSV) {
        for (HOPDONG hd : getAllContracts()) {
            if (maSV.equalsIgnoreCase(hd.getMaSV()) && "Đã duyệt".equals(hd.getTrangThai()) && hd.getMaPhong() != null) {
                return hd.getMaPhong();
            }
        }
        return "—";
    }

    // ==================== NHÂN VIÊN ====================

    public List<NHANVIEN> getAllStaff() {
        if (usingDatabase) {
            try {
                List<NHANVIEN> list = nhanVienDao.getAll();
                list.sort(Comparator.comparing(NHANVIEN::getMaNV));
                return list;
            } catch (SQLException ignored) {
                usingDatabase = false;
            }
        }
        return new ArrayList<>(demoStaff);
    }

    public NHANVIEN getStaffById(String maNV) {
        if (maNV == null) return null;
        if (usingDatabase) {
            try {
                return nhanVienDao.getById(maNV);
            } catch (SQLException ignored) {
                usingDatabase = false;
            }
        }
        for (NHANVIEN nv : demoStaff) {
            if (maNV.equalsIgnoreCase(nv.getMaNV())) return nv;
        }
        return null;
    }

    public void updateStaffPhone(String maNV, String sdt) throws Exception {
        if (!sdt.matches("\\d{9,11}")) {
            throw new IllegalArgumentException("Số điện thoại phải gồm 9-11 chữ số.");
        }
        NHANVIEN nv = getStaffById(maNV);
        if (nv == null) throw new IllegalArgumentException("Không tìm thấy nhân viên.");
        nv.setSoDienThoai(sdt);
        if (usingDatabase) {
            nhanVienDao.update(nv);
        }
        notifyChanged();
    }

    public void changeStaffPassword(String maNV, String oldPass, String newPass) throws Exception {
        NHANVIEN nv = getStaffById(maNV);
        if (nv == null) throw new IllegalArgumentException("Không tìm thấy nhân viên.");
        if (!nv.getMatKhau().equals(oldPass)) {
            throw new IllegalArgumentException("Mật khẩu hiện tại không đúng.");
        }
        if (newPass == null || newPass.length() < 4) {
            throw new IllegalArgumentException("Mật khẩu mới phải có ít nhất 4 ký tự.");
        }
        nv.setMatKhau(newPass);
        if (usingDatabase) {
            nhanVienDao.update(nv);
        }
        notifyChanged();
    }

    // ==================== HỢP ĐỒNG ====================

    public List<HOPDONG> getAllContracts() {
        if (usingDatabase) {
            try {
                List<HOPDONG> list = hopDongDao.getAll();
                list.sort(Comparator.comparing(HOPDONG::getMaHD));
                return list;
            } catch (SQLException ignored) {
                usingDatabase = false;
            }
        }
        List<HOPDONG> copy = new ArrayList<>(demoContracts);
        copy.sort(Comparator.comparing(HOPDONG::getMaHD));
        return copy;
    }

    public List<HOPDONG> getContractsByStudent(String maSV) {
        if (usingDatabase) {
            try {
                return hopDongDao.getByMaSV(maSV);
            } catch (SQLException ignored) {
                usingDatabase = false;
            }
        }
        List<HOPDONG> result = new ArrayList<>();
        for (HOPDONG hd : demoContracts) {
            if (maSV.equalsIgnoreCase(hd.getMaSV())) result.add(hd);
        }
        result.sort(Comparator.comparing(HOPDONG::getMaHD).reversed());
        return result;
    }

    public String registerContract(String maSV, String hocKy, String namHoc) throws Exception {
        if (usingDatabase) {
            String newId = hopDongDao.dangKy(maSV, hocKy, namHoc);
            notifyChanged();
            return newId;
        }
        for (HOPDONG hd : demoContracts) {
            if (maSV.equalsIgnoreCase(hd.getMaSV())
                    && ("Chờ duyệt".equals(hd.getTrangThai()) || "Đã duyệt".equals(hd.getTrangThai()))) {
                throw new IllegalStateException("Sinh viên đã có hợp đồng đang chờ duyệt hoặc còn hiệu lực (" + hd.getMaHD() + ").");
            }
        }
        SINHVIEN sv = getStudentById(maSV);
        if (sv == null) {
            throw new IllegalArgumentException("Không tìm thấy sinh viên: " + maSV);
        }
        String newId = generateNextContractId();
        HOPDONG hd = new HOPDONG(newId, maSV, null, null, hocKy, namHoc, null, null,
                BigDecimal.ZERO, sv.getTyLeMienGiam(), "Chờ duyệt");
        demoContracts.add(hd);
        notifyChanged();
        return newId;
    }

    public void approveContract(String maHD, String maPhong, String maNV,
                                LocalDate start, LocalDate end, BigDecimal deposit) throws Exception {
        if (start == null || end == null || !end.isAfter(start)) {
            throw new IllegalArgumentException("Ngày kết thúc phải sau ngày bắt đầu.");
        }
        if (deposit == null || deposit.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Tiền cọc không hợp lệ.");
        }
        if (usingDatabase) {
            hopDongDao.duyet(maHD, maPhong, maNV, start, end, deposit);
            notifyChanged();
            return;
        }
        HOPDONG target = null;
        for (HOPDONG hd : demoContracts) {
            if (maHD.equalsIgnoreCase(hd.getMaHD())) {
                target = hd;
                break;
            }
        }
        if (target == null) throw new IllegalArgumentException("Không tìm thấy hợp đồng: " + maHD);
        if (!"Chờ duyệt".equals(target.getTrangThai())) {
            throw new IllegalStateException("Chỉ được duyệt hợp đồng đang ở trạng thái Chờ duyệt.");
        }
        SINHVIEN sv = getStudentById(target.getMaSV());
        PHONG room = getRoomById(maPhong);
        if (room == null) throw new IllegalArgumentException("Không tìm thấy phòng: " + maPhong);
        if (sv == null || sv.getGioiTinh() == null || !sv.getGioiTinh().equalsIgnoreCase(room.getGioiTinhKhu())) {
            throw new IllegalArgumentException("Giới tính sinh viên không khớp khu phòng (" + room.getGioiTinhKhu() + ").");
        }
        int occ = countOccupants(maPhong);
        if (occ >= room.getSucChua()) {
            throw new IllegalStateException("Phòng " + maPhong + " đã đủ người (" + occ + "/" + room.getSucChua() + ").");
        }
        target.setMaPhong(maPhong);
        target.setMaNV(maNV);
        target.setNgayBatDau(start);
        target.setNgayKetThuc(end);
        target.setTienCoc(deposit);
        target.setTrangThai("Đã duyệt");
        if (occ + 1 >= room.getSucChua()) {
            room.setTinhTrangPhong("Hết chỗ");
        }
        notifyChanged();
    }

    public void rejectContract(String maHD, String maNV) throws Exception {
        if (usingDatabase) {
            if (!hopDongDao.tuChoi(maHD, maNV)) {
                throw new IllegalStateException("Chỉ có thể từ chối hợp đồng đang Chờ duyệt.");
            }
            notifyChanged();
            return;
        }
        for (HOPDONG hd : demoContracts) {
            if (maHD.equalsIgnoreCase(hd.getMaHD())) {
                if (!"Chờ duyệt".equals(hd.getTrangThai())) {
                    throw new IllegalStateException("Chỉ có thể từ chối hợp đồng đang Chờ duyệt.");
                }
                hd.setMaNV(maNV);
                hd.setTrangThai("Từ chối");
                notifyChanged();
                return;
            }
        }
        throw new IllegalArgumentException("Không tìm thấy hợp đồng: " + maHD);
    }

    public void endContract(String maHD) throws Exception {
        if (usingDatabase) {
            if (!hopDongDao.ketThuc(maHD)) {
                throw new IllegalStateException("Chỉ có thể kết thúc hợp đồng đang Đã duyệt.");
            }
            notifyChanged();
            return;
        }
        for (HOPDONG hd : demoContracts) {
            if (maHD.equalsIgnoreCase(hd.getMaHD())) {
                if (!"Đã duyệt".equals(hd.getTrangThai())) {
                    throw new IllegalStateException("Chỉ có thể kết thúc hợp đồng đang Đã duyệt.");
                }
                String maPhong = hd.getMaPhong();
                hd.setTrangThai("Hết hạn");
                if (maPhong != null) {
                    PHONG room = getRoomById(maPhong);
                    if (room != null && countOccupants(maPhong) < room.getSucChua()) {
                        room.setTinhTrangPhong("Còn chỗ");
                    }
                }
                notifyChanged();
                return;
            }
        }
        throw new IllegalArgumentException("Không tìm thấy hợp đồng: " + maHD);
    }

    private String generateNextContractId() {
        int max = 0;
        for (HOPDONG hd : demoContracts) {
            try {
                int num = Integer.parseInt(hd.getMaHD().substring(2));
                if (num > max) max = num;
            } catch (Exception ignored) {
            }
        }
        return String.format("HD%03d", max + 1);
    }

    // ==================== HÓA ĐƠN ====================

    public List<HOADON> getAllInvoices() {
        if (usingDatabase) {
            try {
                List<HOADON> list = hoaDonDao.getAll();
                list.sort(Comparator.comparing(HOADON::getMaHoaDon));
                return list;
            } catch (SQLException ignored) {
                usingDatabase = false;
            }
        }
        List<HOADON> copy = new ArrayList<>(demoInvoices);
        copy.sort(Comparator.comparing(HOADON::getMaHoaDon));
        return copy;
    }

    public List<HOADON> getInvoicesByStudent(String maSV) {
        if (usingDatabase) {
            try {
                return hoaDonDao.getByMaSV(maSV);
            } catch (SQLException ignored) {
                usingDatabase = false;
            }
        }
        List<String> myContracts = new ArrayList<>();
        for (HOPDONG hd : demoContracts) {
            if (maSV.equalsIgnoreCase(hd.getMaSV())) {
                myContracts.add(hd.getMaHD());
            }
        }
        List<HOADON> result = new ArrayList<>();
        for (HOADON h : demoInvoices) {
            if (myContracts.contains(h.getMaHD())) result.add(h);
        }
        result.sort(Comparator.comparing(HOADON::getMaHoaDon).reversed());
        return result;
    }

    public String createInvoice(String maHD, String maNV, String kyHoaDon,
                                BigDecimal dienCu, BigDecimal dienMoi,
                                BigDecimal nuocCu, BigDecimal nuocMoi,
                                LocalDate hanNop) throws Exception {
        if (kyHoaDon == null || kyHoaDon.trim().isEmpty()) {
            throw new IllegalArgumentException("Kỳ hóa đơn không được để trống (VD: 11/2026).");
        }
        if (hanNop == null) {
            throw new IllegalArgumentException("Vui lòng nhập hạn nộp hợp lệ (yyyy-MM-dd).");
        }
        if (usingDatabase) {
            String id = hoaDonDao.lapHoaDon(maHD, maNV, kyHoaDon.trim(), dienCu, dienMoi, nuocCu, nuocMoi, hanNop);
            notifyChanged();
            return id;
        }
        HOPDONG hd = null;
        for (HOPDONG item : demoContracts) {
            if (maHD.equalsIgnoreCase(item.getMaHD())) {
                hd = item;
                break;
            }
        }
        if (hd == null || !"Đã duyệt".equals(hd.getTrangThai()) || hd.getMaPhong() == null) {
            throw new IllegalStateException("Chỉ được lập hóa đơn cho hợp đồng Đã duyệt và đã xếp phòng.");
        }
        for (HOADON existing : demoInvoices) {
            if (maHD.equalsIgnoreCase(existing.getMaHD()) && kyHoaDon.trim().equals(existing.getKyHoaDon())) {
                throw new IllegalStateException("Hợp đồng " + maHD + " đã có hóa đơn kỳ " + kyHoaDon.trim() + ".");
            }
        }
        PHONG room = getRoomById(hd.getMaPhong());
        if (room == null) throw new IllegalStateException("Không tìm thấy phòng của hợp đồng.");

        // Dùng đúng công thức chuẩn trong HOADONDAO.tinhTien
        BigDecimal[] tien = HOADONDAO.tinhTien(
                room.getDonGiaThang(), hd.getTyLeMienGiamApDung(), room.getSucChua(),
                dienCu, dienMoi, nuocCu, nuocMoi
        );
        int max = 0;
        for (HOADON h : demoInvoices) {
            try {
                int num = Integer.parseInt(h.getMaHoaDon().substring(4));
                if (num > max) max = num;
            } catch (Exception ignored) {
            }
        }
        String newId = String.format("HDon%03d", max + 1);
        HOADON invoice = new HOADON(newId, hd.getMaHD(), maNV, kyHoaDon.trim(),
                dienCu, dienMoi, nuocCu, nuocMoi,
                tien[0], tien[1], tien[2],
                Date.valueOf(hanNop), "Chưa thanh toán", null);
        demoInvoices.add(invoice);
        notifyChanged();
        return newId;
    }

    public void payInvoice(String maHoaDon) throws Exception {
        if (usingDatabase) {
            if (!hoaDonDao.thanhToan(maHoaDon)) {
                throw new IllegalStateException("Hóa đơn đã thanh toán hoặc không tồn tại.");
            }
            notifyChanged();
            return;
        }
        for (HOADON h : demoInvoices) {
            if (maHoaDon.equalsIgnoreCase(h.getMaHoaDon())) {
                if ("Đã thanh toán".equals(h.getTrangThaiThanhToan())) {
                    throw new IllegalStateException("Hóa đơn đã được thanh toán trước đó.");
                }
                h.setTrangThaiThanhToan("Đã thanh toán");
                h.setNgayThanhToan(Date.valueOf(LocalDate.now()));
                notifyChanged();
                return;
            }
        }
        throw new IllegalArgumentException("Không tìm thấy hóa đơn: " + maHoaDon);
    }
}
