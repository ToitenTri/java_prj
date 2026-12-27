package Model;
import java.math.BigDecimal;
import java.util.Date;
/** Hóa đơn của một hợp đồng theo kỳ, gồm chỉ số điện nước, các khoản tiền và thông tin thanh toán. */
public class HOADON {
     String MaHoaDon;
     String MaHD;
     // Mã nhân viên lập hóa đơn.
     String MaNV;
     String KyHoaDon;
     BigDecimal ChiSoDienCu;
     BigDecimal ChiSoDienMoi;
     BigDecimal ChiSoNuocCu;
     BigDecimal ChiSoNuocMoi;
     BigDecimal TienPhong;
     BigDecimal TienDien;
     BigDecimal TienNuoc;
     Date HanNop;
     String TrangThaiThanhToan;
     Date NgayThanhToan;

    public HOADON() {
    }

    public HOADON(String maHoaDon, String maHD, String maNV, String kyHoaDon,
                  BigDecimal chiSoDienCu, BigDecimal chiSoDienMoi, BigDecimal chiSoNuocCu, BigDecimal chiSoNuocMoi,
                  BigDecimal tienPhong, BigDecimal tienDien, BigDecimal tienNuoc, Date hanNop,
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

    public String getMaHoaDon() { return MaHoaDon; }
    public void setMaHoaDon(String maHoaDon) { this.MaHoaDon = maHoaDon; }

    public String getMaHD() { return MaHD; }
    public void setMaHD(String maHD) { this.MaHD = maHD; }

    public String getMaNV() { return MaNV; }
    public void setMaNV(String maNV) { this.MaNV = maNV; }

    public String getKyHoaDon() { return KyHoaDon; }
    public void setKyHoaDon(String kyHoaDon) { this.KyHoaDon = kyHoaDon; }

    public BigDecimal getChiSoDienCu() { return ChiSoDienCu; }
    public void setChiSoDienCu(BigDecimal chiSoDienCu) {
        this.ChiSoDienCu = chiSoDienCu;
    }

    public BigDecimal getChiSoDienMoi() { return ChiSoDienMoi; }
    public void setChiSoDienMoi(BigDecimal chiSoDienMoi) {
        this.ChiSoDienMoi = chiSoDienMoi;
    }

    public BigDecimal getChiSoNuocCu() { return ChiSoNuocCu; }
    public void setChiSoNuocCu(BigDecimal chiSoNuocCu) {
        this.ChiSoNuocCu = chiSoNuocCu;
    }

    public BigDecimal getChiSoNuocMoi() { return ChiSoNuocMoi; }
    public void setChiSoNuocMoi(BigDecimal chiSoNuocMoi) {
        this.ChiSoNuocMoi = chiSoNuocMoi;
    }

    public BigDecimal getTienPhong() { return TienPhong; }
    public void setTienPhong(BigDecimal tienPhong) {
        this.TienPhong = tienPhong;
    }

    public BigDecimal getTienDien() { return TienDien; }
    public void setTienDien(BigDecimal tienDien) {
        this.TienDien = tienDien;
    }

    public BigDecimal getTienNuoc() { return TienNuoc; }
    public void setTienNuoc(BigDecimal tienNuoc) {
        this.TienNuoc = tienNuoc;
    }

    public Date getHanNop() { return HanNop; }
    public void setHanNop(Date hanNop) { this.HanNop = hanNop; }

    public String getTrangThaiThanhToan() {
        return TrangThaiThanhToan;
    }
    public void setTrangThaiThanhToan(String trangThaiThanhToan) {
        this.TrangThaiThanhToan = trangThaiThanhToan;
    }

    public Date getNgayThanhToan() { return NgayThanhToan; }
    public void setNgayThanhToan(Date ngayThanhToan) {
        this.NgayThanhToan = ngayThanhToan;
    }

    // Tính tổng tiền hóa đơn = Tiền phòng + Tiền điện + Tiền nước
    public BigDecimal getTongTien() {
        BigDecimal p = TienPhong != null ? TienPhong : BigDecimal.ZERO;
        BigDecimal d = TienDien != null ? TienDien : BigDecimal.ZERO;
        BigDecimal n = TienNuoc != null ? TienNuoc : BigDecimal.ZERO;
        return p.add(d).add(n);
    }
}

