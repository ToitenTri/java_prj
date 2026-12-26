package config;

import Model.NHANVIEN;
import Model.SINHVIEN;

//ng dungf đang được đăng nhập
public class Session {
    private static NHANVIEN tknv;
    private static SINHVIEN tksv;

    public static void login(NHANVIEN nv, SINHVIEN sv) {
        tknv = nv;
        tksv = sv;
    }

    public static void loginNhanVien(NHANVIEN nv) {
        tknv = nv;
        tksv = null;
    }

    public static void loginSinhVien(SINHVIEN sv) {
        tknv = null;
        tksv = sv;
    }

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

    public static boolean isAdmin() {
        return tknv != null &&
                "ADMIN".equalsIgnoreCase(tknv.getVaiTro());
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
