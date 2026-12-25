package Model;
import java.math.BigDecimal;
public class PHONG {
    String MaPhong;
   String TenPhong;
     String TenKhu;
    String GioiTinhKhu;
     String LoaiPhong;
     int SucChua;
     BigDecimal DonGiaThang;
     String TinhTrangPhong;

    public PHONG() {
    }

    public PHONG(String MaPhong, String TenPhong, String TenKhu,
                 String GioiTinhKhu, String LoaiPhong, int SucChua,
                 BigDecimal DonGiaThang, String TinhTrangPhong) {
        this.MaPhong = MaPhong;
        this.TenPhong = TenPhong;
        this.TenKhu = TenKhu;
        this.GioiTinhKhu = GioiTinhKhu;
        this.LoaiPhong = LoaiPhong;
        this.SucChua = SucChua;
        this.DonGiaThang = DonGiaThang;
        this.TinhTrangPhong = TinhTrangPhong;
    }

    public String getMaPhong() { return MaPhong; }
    public void setMaPhong(String MaPhong) { this.MaPhong = MaPhong; }

    public String getTenPhong() { return TenPhong; }
    public void setTenPhong(String TenPhong) { this.TenPhong = TenPhong; }

    public String getTenKhu() { return TenKhu; }
    public void setTenKhu(String TenKhu) { this.TenKhu = TenKhu; }

    public String getGioiTinhKhu() { return GioiTinhKhu; }
    public void setGioiTinhKhu(String GioiTinhKhu) { this.GioiTinhKhu = GioiTinhKhu; }

    public String getLoaiPhong() { return LoaiPhong; }
    public void setLoaiPhong(String LoaiPhong) { this.LoaiPhong = LoaiPhong; }

    public int getSucChua() { return SucChua; }
    public void setSucChua(int SucChua) { this.SucChua = SucChua; }

    public BigDecimal getDonGiaThang() { return DonGiaThang; }
    public void setDonGiaThang(BigDecimal DonGiaThang) {
        this.DonGiaThang = DonGiaThang;
    }

    public String getTinhTrangPhong() { return TinhTrangPhong; }
    public void setTinhTrangPhong(String TinhTrangPhong) {
        this.TinhTrangPhong = TinhTrangPhong;
    }
}
