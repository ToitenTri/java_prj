package model;

public class SINHVIEN {
    private String MaSV;
    private String HoTen;
    private String GioiTinh;
    private String SoDienThoai;
    private String Email;
    private String Lop;
    private String Khoa;
    private String DoiTuongUuTien;
    private double TyLeMienGiam;
    private String MatKhau;

    public SINHVIEN() {
    }

    public SINHVIEN(String maSV, String hoTen, String gioiTinh, String soDienThoai,
                    String email, String lop, String khoa, String doiTuongUuTien,
                    double tyLeMienGiam, String matKhau) {
        this.MaSV = maSV;
        this.HoTen = hoTen;
        this.GioiTinh = gioiTinh;
        this.SoDienThoai = soDienThoai;
        this.Email = email;
        this.Lop = lop;
        this.Khoa = khoa;
        this.DoiTuongUuTien = doiTuongUuTien;
        this.TyLeMienGiam = tyLeMienGiam;
        this.MatKhau = matKhau;
    }

    public String getMaSV() {
        return MaSV;
    }

    public void setMaSV(String maSV) {
        MaSV = maSV;
    }

    public String getHoTen() {
        return HoTen;
    }

    public void setHoTen(String hoTen) {
        HoTen = hoTen;
    }

    public String getGioiTinh() {
        return GioiTinh;
    }

    public void setGioiTinh(String gioiTinh) {
        GioiTinh = gioiTinh;
    }

    public String getSoDienThoai() {
        return SoDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        SoDienThoai = soDienThoai;
    }

    public String getEmail() {
        return Email;
    }

    public void setEmail(String email) {
        Email = email;
    }

    public String getLop() {
        return Lop;
    }

    public void setLop(String lop) {
        Lop = lop;
    }

    public String getKhoa() {
        return Khoa;
    }

    public void setKhoa(String khoa) {
        Khoa = khoa;
    }

    public String getDoiTuongUuTien() {
        return DoiTuongUuTien;
    }

    public void setDoiTuongUuTien(String doiTuongUuTien) {
        DoiTuongUuTien = doiTuongUuTien;
    }

    public double getTyLeMienGiam() {
        return TyLeMienGiam;
    }

    public void setTyLeMienGiam(double tyLeMienGiam) {
        TyLeMienGiam = tyLeMienGiam;
    }

    public String getMatKhau() {
        return MatKhau;
    }

    public void setMatKhau(String matKhau) {
        MatKhau = matKhau;
    }
}
