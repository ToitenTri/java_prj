package Model;

import java.math.BigDecimal;

/** Hồ sơ sinh viên gồm thông tin học tập, liên hệ, diện ưu tiên và tài khoản. */
public class SINHVIEN {
         String MaSV;
         String HoTen;
         String GioiTinh;
         String SoDienThoai;
         String Email;
         String Lop;
         String Khoa;
         String DoiTuongUuTien;
         // Tỷ lệ miễn giảm theo phần trăm, chẳng hạn 50 là giảm 50%.
         BigDecimal TyLeMienGiam;
         String MatKhau;

        public SINHVIEN() {
        }

        public SINHVIEN(String MaSV, String HoTen, String GioiTinh,
                        String SoDienThoai, String Email, String Lop,
                        String Khoa, String DoiTuongUuTien,
                        BigDecimal TyLeMienGiam, String MatKhau) {
            this.MaSV = MaSV;
            this.HoTen = HoTen;
            this.GioiTinh = GioiTinh;
            this.SoDienThoai = SoDienThoai;
            this.Email = Email;
            this.Lop = Lop;
            this.Khoa = Khoa;
            this.DoiTuongUuTien = DoiTuongUuTien;
            this.TyLeMienGiam = TyLeMienGiam;
            this.MatKhau = MatKhau;
        }

        public String getMaSV() { return MaSV; }
        public void setMaSV(String MaSV) { this.MaSV = MaSV; }

        public String getHoTen() { return HoTen; }
        public void setHoTen(String HoTen) { this.HoTen = HoTen; }

        public String getGioiTinh() { return GioiTinh; }
        public void setGioiTinh(String GioiTinh) { this.GioiTinh = GioiTinh; }

        public String getSoDienThoai() { return SoDienThoai; }
        public void setSoDienThoai(String SoDienThoai) {
            this.SoDienThoai = SoDienThoai;
        }

        public String getEmail() { return Email; }
        public void setEmail(String Email) { this.Email = Email; }

        public String getLop() { return Lop; }
        public void setLop(String Lop) { this.Lop = Lop; }

        public String getKhoa() { return Khoa; }
        public void setKhoa(String Khoa) { this.Khoa = Khoa; }

        public String getDoiTuongUuTien() { return DoiTuongUuTien; }
        public void setDoiTuongUuTien(String DoiTuongUuTien) {
            this.DoiTuongUuTien = DoiTuongUuTien;
        }

        public BigDecimal getTyLeMienGiam() { return TyLeMienGiam; }
        public void setTyLeMienGiam(BigDecimal TyLeMienGiam) {
            this.TyLeMienGiam = TyLeMienGiam;
        }

        public String getMatKhau() { return MatKhau; }
        public void setMatKhau(String MatKhau) { this.MatKhau = MatKhau; }
    }

