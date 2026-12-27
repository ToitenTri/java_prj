package config;

import Model.NHANVIEN;
import Model.SINHVIEN;

// Lưu đối tượng tài khoản hiện tại cho các nơi sử dụng phiên tĩnh.
public class Session {
    private static NHANVIEN tknv;
    private static SINHVIEN tksv;

    public static void login(NHANVIEN nv, SINHVIEN sv) {
        tknv = nv;
        tksv = sv;
    }

    /** Lưu tài khoản nhân viên và xóa tài khoản sinh viên của phiên trước. */
    public static void loginNhanVien(NHANVIEN nv) {
        tknv = nv;
        tksv = null;
    }

    /** Lưu tài khoản sinh viên và xóa tài khoản nhân viên của phiên trước. */
    public static void loginSinhVien(SINHVIEN sv) {
        tknv = null;
        tksv = sv;
    }

    /** Xóa cả hai tham chiếu tài khoản khi đăng xuất. */
    public static void logout() {
        tknv = null;
        tksv = null;
    }

    public static NHANVIEN gettknv() {
        return tknv;
    }

    public static SINHVIEN getTksv() {
        return tksv;
    }

    /** Trong phiên tĩnh, mọi tài khoản nhân viên đều có quyền quản trị. */
    public static boolean isAdmin() {
        return tknv != null;
    }

    public static boolean isHoSo() {
        return tknv != null &&
                "HOSO".equalsIgnoreCase(tknv.getVaiTro());
    }

    public static boolean isThuNgan() {
        return tknv != null &&
                "THUNGAN".equalsIgnoreCase(tknv.getVaiTro());
    }

    public static boolean isQuanLy() {
        return tknv != null &&
                "QUANLY".equalsIgnoreCase(tknv.getVaiTro());
    }

    public static boolean isSinhVien() {
        return tksv != null;
    }

    public static String getMaNV() {
        return tknv != null ? tknv.getMaNV() : null;
    }

    public static String getMaSV() {
        return tksv != null ? tksv.getMaSV() : null;
    }
}
