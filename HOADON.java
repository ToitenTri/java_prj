package model;

import java.sql.Date;

public class HOADON {
    private String MaHoaDon;
    private String MaHD;
    private String MaNV;
    private String KyHoaDon;
    private double ChiSoDienCu;
    private double ChiSoDienMoi;
    private double ChiSoNuocCu;
    private double ChiSoNuocMoi;
    private double TienPhong;
    private double TienDien;
    private double TienNuoc;
    private Date HanNop;
    private String TrangThaiThanhToan;
    private Date NgayThanhToan;

    public HOADON() {
    }

    public HOADON(String maHoaDon, String maHD, String maNV, String kyHoaDon,
                  double chiSoDienCu, double chiSoDienMoi, double chiSoNuocCu, double chiSoNuocMoi,
                  double tienPhong, double tienDien, double tienNuoc, Date hanNop,
                  String trangThaiThanhToan, Date ngayThanhToan) {
        this.MaHoaDon = maHoaDon;
        this.MaHD = maHD;
        this.MaNV = maNV;
        this.KyHoaDon = kyHoaDon;
        this.ChiSoDienCu = chiSoDienCu;
        this.ChiSoDienMoi = chiSoDienMoi;
        this.ChiSoNuocCu = chiSoNuocCu;
        this.ChiSoNuocMoi = chiSoNuocMoi;
        this.TienPhong = tienPhong;
        this.TienDien = tienDien;
        this.TienNuoc = tienNuoc;
        this.HanNop = hanNop;
        this.TrangThaiThanhToan = trangThaiThanhToan;
        this.NgayThanhToan = ngayThanhToan;
    }

    public String getMaHoaDon() {
        return MaHoaDon;
    }

    public void setMaHoaDon(String maHoaDon) {
        MaHoaDon = maHoaDon;
    }

    public String getMaHD() {
        return MaHD;
    }

    public void setMaHD(String maHD) {
        MaHD = maHD;
    }

    public String getMaNV() {
        return MaNV;
    }

    public void setMaNV(String maNV) {
        MaNV = maNV;
    }

    public String getKyHoaDon() {
        return KyHoaDon;
    }

    public void setKyHoaDon(String kyHoaDon) {
        KyHoaDon = kyHoaDon;
    }

    public double getChiSoDienCu() {
        return ChiSoDienCu;
    }

    public void setChiSoDienCu(double chiSoDienCu) {
        ChiSoDienCu = chiSoDienCu;
    }

    public double getChiSoDienMoi() {
        return ChiSoDienMoi;
    }

    public void setChiSoDienMoi(double chiSoDienMoi) {
        ChiSoDienMoi = chiSoDienMoi;
    }

    public double getChiSoNuocCu() {
        return ChiSoNuocCu;
    }

    public void setChiSoNuocCu(double chiSoNuocCu) {
        ChiSoNuocCu = chiSoNuocCu;
    }

    public double getChiSoNuocMoi() {
        return ChiSoNuocMoi;
    }

    public void setChiSoNuocMoi(double chiSoNuocMoi) {
        ChiSoNuocMoi = chiSoNuocMoi;
    }

    public double getTienPhong() {
        return TienPhong;
    }

    public void setTienPhong(double tienPhong) {
        TienPhong = tienPhong;
    }

    public double getTienDien() {
        return TienDien;
    }

    public void setTienDien(double tienDien) {
        TienDien = tienDien;
    }

    public double getTienNuoc() {
        return TienNuoc;
    }

    public void setTienNuoc(double tienNuoc) {
        TienNuoc = tienNuoc;
    }

    public double getTongTien() {
        return TienPhong + TienDien + TienNuoc;
    }

    public Date getHanNop() {
        return HanNop;
    }

    public void setHanNop(Date hanNop) {
        HanNop = hanNop;
    }

    public String getTrangThaiThanhToan() {
        return TrangThaiThanhToan;
    }

    public void setTrangThaiThanhToan(String trangThaiThanhToan) {
        TrangThaiThanhToan = trangThaiThanhToan;
    }

    public Date getNgayThanhToan() {
        return NgayThanhToan;
    }

    public void setNgayThanhToan(Date ngayThanhToan) {
        NgayThanhToan = ngayThanhToan;
    }
}
