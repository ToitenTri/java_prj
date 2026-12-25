package model;

public class NHANVIEN {
    private String MaNV;
    private String HoTen;
    private String SoDienThoai;
    private String ChucVu;
    private String TenTK;
    private String MatKhau;
    private String VaiTro;

    public NHANVIEN() {
    }

    public NHANVIEN(String maNV, String hoTen, String soDienThoai, String chucVu,
                    String tenTK, String matKhau, String vaiTro) {
        this.MaNV = maNV;
        this.HoTen = hoTen;
        this.SoDienThoai = soDienThoai;
        this.ChucVu = chucVu;
        this.TenTK = tenTK;
        this.MatKhau = matKhau;
        this.VaiTro = vaiTro;
    }

    public String getMaNV() {
        return MaNV;
    }

    public void setMaNV(String maNV) {
        MaNV = maNV;
    }

    public String getHoTen() {
        return HoTen;
    }

    public void setHoTen(String hoTen) {
        HoTen = hoTen;
    }

    public String getSoDienThoai() {
        return SoDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        SoDienThoai = soDienThoai;
    }

    public String getChucVu() {
        return ChucVu;
    }

    public void setChucVu(String chucVu) {
        ChucVu = chucVu;
    }

    public String getTenTK() {
        return TenTK;
    }

    public void setTenTK(String tenTK) {
        TenTK = tenTK;
    }

    public String getMatKhau() {
        return MatKhau;
    }

    public void setMatKhau(String matKhau) {
        MatKhau = matKhau;
    }

    public String getVaiTro() {
        return VaiTro;
    }

    public void setVaiTro(String vaiTro) {
        VaiTro = vaiTro;
    }
}
