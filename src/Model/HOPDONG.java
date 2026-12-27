package Model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Biểu diễn đơn đăng ký nội trú và hợp đồng sau khi được duyệt. */
public class HOPDONG {
     String MaHD;
     String MaSV;
     // Đơn chờ duyệt có thể chưa có phòng và nhân viên xử lý.
     String MaPhong;
     String MaNV;
     String HocKy;
     String NamHoc;
     LocalDate NgayBatDau;
     LocalDate NgayKetThuc;
     BigDecimal TienCoc;
     // Mức miễn giảm lưu riêng trên hợp đồng để dùng khi lập hóa đơn.
     BigDecimal TyLeMienGiamApDung;
     String TrangThai;

    public HOPDONG() {
    }

    public HOPDONG(String maHD, String maSV, String maPhong,
                   String maNV, String hocKy, String namHoc,
                   LocalDate ngayBatDau, LocalDate ngayKetThuc,
                   BigDecimal tienCoc, BigDecimal tyLeMienGiamApDung,
                   String trangThai) {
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

    public String getMaHD() { return MaHD; }
    public void setMaHD(String maHD) { this.MaHD = maHD; }

    public String getMaSV() { return MaSV; }
    public void setMaSV(String maSV) { this.MaSV = maSV; }

    public String getMaPhong() { return MaPhong; }
    public void setMaPhong(String maPhong) { this.MaPhong = maPhong; }

    public String getMaNV() { return MaNV; }
    public void setMaNV(String maNV) { this.MaNV = maNV; }

    public String getHocKy() { return HocKy; }
    public void setHocKy(String hocKy) { this.HocKy = hocKy; }

    public String getNamHoc() { return NamHoc; }
    public void setNamHoc(String namHoc) { this.NamHoc = namHoc; }

    public LocalDate getNgayBatDau() { return NgayBatDau; }
    public void setNgayBatDau(LocalDate ngayBatDau) {
        this.NgayBatDau = ngayBatDau;
    }

    public LocalDate getNgayKetThuc() { return NgayKetThuc; }
    public void setNgayKetThuc(LocalDate ngayKetThuc) {
        this.NgayKetThuc = ngayKetThuc;
    }

    public BigDecimal getTienCoc() { return TienCoc; }
    public void setTienCoc(BigDecimal tienCoc) { this.TienCoc = tienCoc; }

    public BigDecimal getTyLeMienGiamApDung() {
        return TyLeMienGiamApDung;
    }
    public void setTyLeMienGiamApDung(BigDecimal tyLeMienGiamApDung) {
        this.TyLeMienGiamApDung = tyLeMienGiamApDung;
    }

    public String getTrangThai() { return TrangThai; }
    public void setTrangThai(String trangThai) {
        this.TrangThai = trangThai;
    }
}
