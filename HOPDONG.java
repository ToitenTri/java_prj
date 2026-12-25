package model;

import java.sql.Date;

public class HOPDONG {
    private String MaHD;
    private String MaSV;
    private String MaPhong;
    private String MaNV;
    private String HocKy;
    private String NamHoc;
    private Date NgayBatDau;
    private Date NgayKetThuc;
    private double TienCoc;
    private double TyLeMienGiamApDung;
    private String TrangThai;

    public HOPDONG() {
    }

    public HOPDONG(String maHD, String maSV, String maPhong, String maNV, String hocKy,
                   String namHoc, Date ngayBatDau, Date ngayKetThuc, double tienCoc,
                   double tyLeMienGiamApDung, String trangThai) {
        this.MaHD = maHD;
        this.MaSV = maSV;
        this.MaPhong = maPhong;
        this.MaNV = maNV;
        this.HocKy = hocKy;
        this.NamHoc = namHoc;
        this.NgayBatDau = ngayBatDau;
        this.NgayKetThuc = ngayKetThuc;
        this.TienCoc = tienCoc;
        this.TyLeMienGiamApDung = tyLeMienGiamApDung;
        this.TrangThai = trangThai;
    }

    public String getMaHD() {
        return MaHD;
    }

    public void setMaHD(String maHD) {
        MaHD = maHD;
    }

    public String getMaSV() {
        return MaSV;
    }

    public void setMaSV(String maSV) {
        MaSV = maSV;
    }

    public String getMaPhong() {
        return MaPhong;
    }

    public void setMaPhong(String maPhong) {
        MaPhong = maPhong;
    }

    public String getMaNV() {
        return MaNV;
    }

    public void setMaNV(String maNV) {
        MaNV = maNV;
    }

    public String getHocKy() {
        return HocKy;
    }

    public void setHocKy(String hocKy) {
        HocKy = hocKy;
    }

    public String getNamHoc() {
        return NamHoc;
    }

    public void setNamHoc(String namHoc) {
        NamHoc = namHoc;
    }

    public Date getNgayBatDau() {
        return NgayBatDau;
    }

    public void setNgayBatDau(Date ngayBatDau) {
        NgayBatDau = ngayBatDau;
    }

    public Date getNgayKetThuc() {
        return NgayKetThuc;
    }

    public void setNgayKetThuc(Date ngayKetThuc) {
        NgayKetThuc = ngayKetThuc;
    }

    public double getTienCoc() {
        return TienCoc;
    }

    public void setTienCoc(double tienCoc) {
        TienCoc = tienCoc;
    }

    public double getTyLeMienGiamApDung() {
        return TyLeMienGiamApDung;
    }

    public void setTyLeMienGiamApDung(double tyLeMienGiamApDung) {
        TyLeMienGiamApDung = tyLeMienGiamApDung;
    }

    public String getTrangThai() {
        return TrangThai;
    }

    public void setTrangThai(String trangThai) {
        TrangThai = trangThai;
    }
}
