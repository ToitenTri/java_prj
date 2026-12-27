package Model;

/** Thông tin định danh, liên hệ, chức vụ và tài khoản của nhân viên KTX. */
public class NHANVIEN {
     String MaNV;
     String HoTen;
     String SoDienThoai;
     String ChucVu;
     String TenTK;
     String MatKhau;
     String VaiTro;

    public NHANVIEN() {
    }

    public NHANVIEN(String MaNV, String HoTen, String SoDienThoai,
                    String ChucVu, String TenTK, String MatKhau,
                    String VaiTro) {
        this.MaNV = MaNV;
        this.HoTen = HoTen;
        this.SoDienThoai = SoDienThoai;
        this.ChucVu = ChucVu;
        this.TenTK = TenTK;
        this.MatKhau = MatKhau;
        this.VaiTro = VaiTro;
    }

    public String getMaNV() { return MaNV; }
    public void setMaNV(String MaNV) { this.MaNV = MaNV; }

    public String getHoTen() { return HoTen; }
    public void setHoTen(String HoTen) { this.HoTen = HoTen; }

    public String getSoDienThoai() { return SoDienThoai; }
    public void setSoDienThoai(String SoDienThoai) {
        this.SoDienThoai = SoDienThoai;
    }

    public String getChucVu() { return ChucVu; }
    public void setChucVu(String ChucVu) { this.ChucVu = ChucVu; }

    public String getTenTK() { return TenTK; }
    public void setTenTK(String TenTK) { this.TenTK = TenTK; }

    public String getMatKhau() { return MatKhau; }
    public void setMatKhau(String MatKhau) { this.MatKhau = MatKhau; }

    public String getVaiTro() { return VaiTro; }
    public void setVaiTro(String VaiTro) { this.VaiTro = VaiTro; }
}
