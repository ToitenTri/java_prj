package model;

public class PHONG {
    private String MaPhong;
    private String TenPhong;
    private String TenKhu;
    private String GioiTinhKhu;
    private String LoaiPhong;
    private int SucChua;
    private double DonGiaThang;
    private String TinhTrangPhong;

    public PHONG() {
    }

    public PHONG(String maPhong, String tenPhong, String tenKhu, String gioiTinhKhu,
                 String loaiPhong, int sucChua, double donGiaThang, String tinhTrangPhong) {
        this.MaPhong = maPhong;
        this.TenPhong = tenPhong;
        this.TenKhu = tenKhu;
        this.GioiTinhKhu = gioiTinhKhu;
        this.LoaiPhong = loaiPhong;
        this.SucChua = sucChua;
        this.DonGiaThang = donGiaThang;
        this.TinhTrangPhong = tinhTrangPhong;
    }

    public String getMaPhong() {
        return MaPhong;
    }

    public void setMaPhong(String maPhong) {
        MaPhong = maPhong;
    }

    public String getTenPhong() {
        return TenPhong;
    }

    public void setTenPhong(String tenPhong) {
        TenPhong = tenPhong;
    }

    public String getTenKhu() {
        return TenKhu;
    }

    public void setTenKhu(String tenKhu) {
        TenKhu = tenKhu;
    }

    public String getGioiTinhKhu() {
        return GioiTinhKhu;
    }

    public void setGioiTinhKhu(String gioiTinhKhu) {
        GioiTinhKhu = gioiTinhKhu;
    }

    public String getLoaiPhong() {
        return LoaiPhong;
    }

    public void setLoaiPhong(String loaiPhong) {
        LoaiPhong = loaiPhong;
    }

    public int getSucChua() {
        return SucChua;
    }

    public void setSucChua(int sucChua) {
        SucChua = sucChua;
    }

    public double getDonGiaThang() {
        return DonGiaThang;
    }

    public void setDonGiaThang(double donGiaThang) {
        DonGiaThang = donGiaThang;
    }

    public String getTinhTrangPhong() {
        return TinhTrangPhong;
    }

    public void setTinhTrangPhong(String tinhTrangPhong) {
        TinhTrangPhong = tinhTrangPhong;
    }
}
