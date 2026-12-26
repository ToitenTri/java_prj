package Model;

import java.math.BigDecimal;

// Chứa số liệu tổng hợp cho màn hình Tổng quan (Dashboard)
public class ThongKeTongQuan {
    private int tongPhong;
    private int phongConCho;
    private int tongSinhVien;
    private int hopDongChoDuyet;
    private int hopDongDaDuyet;
    private int hoaDonChuaThanhToan;
    private BigDecimal tongDoanhThuDaThu;

    public ThongKeTongQuan(int tongPhong, int phongConCho, int tongSinhVien,
                           int hopDongChoDuyet, int hopDongDaDuyet,
                           int hoaDonChuaThanhToan, BigDecimal tongDoanhThuDaThu) {
        this.tongPhong = tongPhong;
        this.phongConCho = phongConCho;
        this.tongSinhVien = tongSinhVien;
        this.hopDongChoDuyet = hopDongChoDuyet;
        this.hopDongDaDuyet = hopDongDaDuyet;
        this.hoaDonChuaThanhToan = hoaDonChuaThanhToan;
        this.tongDoanhThuDaThu = tongDoanhThuDaThu;
    }

    public int getTongPhong() { return tongPhong; }
    public int getPhongConCho() { return phongConCho; }
    public int getTongSinhVien() { return tongSinhVien; }
    public int getHopDongChoDuyet() { return hopDongChoDuyet; }
    public int getHopDongDaDuyet() { return hopDongDaDuyet; }
    public int getHoaDonChuaThanhToan() { return hoaDonChuaThanhToan; }
    public BigDecimal getTongDoanhThuDaThu() { return tongDoanhThuDaThu; }
}
