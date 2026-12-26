
/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `hau` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */;

USE `hau`;
DROP TABLE IF EXISTS `HOADON`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `HOADON` (
  `MaHoaDon` varchar(20) NOT NULL,
  `MaHD` varchar(20) NOT NULL,
  `MaNV` varchar(20) NOT NULL,
  `KyHoaDon` varchar(20) NOT NULL,
  `ChiSoDienCu` decimal(10,2) NOT NULL,
  `ChiSoDienMoi` decimal(10,2) NOT NULL,
  `ChiSoNuocCu` decimal(10,2) NOT NULL,
  `ChiSoNuocMoi` decimal(10,2) NOT NULL,
  `TienPhong` decimal(12,2) NOT NULL DEFAULT 0.00,
  `TienDien` decimal(12,2) NOT NULL DEFAULT 0.00,
  `TienNuoc` decimal(12,2) NOT NULL DEFAULT 0.00,
  `HanNop` date NOT NULL,
  `TrangThaiThanhToan` varchar(50) NOT NULL DEFAULT 'Chưa thanh toán',
  `NgayThanhToan` date DEFAULT NULL,
  PRIMARY KEY (`MaHoaDon`),
  KEY `MaHD` (`MaHD`),
  KEY `MaNV` (`MaNV`),
  CONSTRAINT `hoadon_ibfk_1` FOREIGN KEY (`MaHD`) REFERENCES `HOPDONG` (`MaHD`),
  CONSTRAINT `hoadon_ibfk_2` FOREIGN KEY (`MaNV`) REFERENCES `NHANVIEN` (`MaNV`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `HOADON` WRITE;
/*!40000 ALTER TABLE `HOADON` DISABLE KEYS */;
INSERT INTO `HOADON` VALUES
('HDon001','HD001','NV04','10/2026',120.00,160.00,40.00,52.00,320000.00,30000.00,30000.00,'2026-10-24','Đã thanh toán','2026-10-22'),
('HDon002','HD002','NV04','10/2026',120.00,160.00,40.00,52.00,160000.00,30000.00,30000.00,'2026-10-24','Chưa thanh toán',NULL),
('HDon003','HD004','NV04','10/2026',200.00,230.00,60.00,70.00,224000.00,22500.00,25000.00,'2026-10-24','Đã thanh toán','2026-10-21'),
('HDon004','HD005','NV04','10/2026',200.00,230.00,60.00,70.00,320000.00,22500.00,25000.00,'2026-10-24','Chưa thanh toán',NULL);
/*!40000 ALTER TABLE `HOADON` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `HOPDONG`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `HOPDONG` (
  `MaHD` varchar(20) NOT NULL,
  `MaSV` varchar(20) NOT NULL,
  `MaPhong` varchar(20) DEFAULT NULL,
  `MaNV` varchar(20) DEFAULT NULL,
  `HocKy` varchar(20) NOT NULL,
  `NamHoc` varchar(20) NOT NULL,
  `NgayBatDau` date DEFAULT NULL,
  `NgayKetThuc` date DEFAULT NULL,
  `TienCoc` decimal(12,2) NOT NULL DEFAULT 0.00,
  `TyLeMienGiamApDung` decimal(5,2) NOT NULL DEFAULT 0.00,
  `TrangThai` varchar(50) NOT NULL DEFAULT 'Chờ duyệt',
  PRIMARY KEY (`MaHD`),
  KEY `MaSV` (`MaSV`),
  KEY `MaPhong` (`MaPhong`),
  KEY `MaNV` (`MaNV`),
  CONSTRAINT `hopdong_ibfk_1` FOREIGN KEY (`MaSV`) REFERENCES `SINHVIEN` (`MaSV`),
  CONSTRAINT `hopdong_ibfk_2` FOREIGN KEY (`MaPhong`) REFERENCES `PHONG` (`MaPhong`),
  CONSTRAINT `hopdong_ibfk_3` FOREIGN KEY (`MaNV`) REFERENCES `NHANVIEN` (`MaNV`),
  CONSTRAINT `CONSTRAINT_1` CHECK (`TrangThai` in ('Chờ duyệt','Đã duyệt','Hết hạn','Từ chối'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `HOPDONG` WRITE;
/*!40000 ALTER TABLE `HOPDONG` DISABLE KEYS */;
INSERT INTO `HOPDONG` VALUES
('HD001','74DCTT20001','A1-101','NV02','HK1','2026-2027','2026-09-01','2027-02-01',320000.00,0.00,'Đã duyệt'),
('HD002','74DCTT20002','A1-101','NV02','HK1','2026-2027','2026-09-01','2026-12-20',320000.00,50.00,'Đã duyệt'),
('HD003','74DCTT20003','A1-102','NV02','HK1','2026-2027','2026-09-01','2027-02-01',175000.00,100.00,'Đã duyệt'),
('HD004','74DCTT20004','A2-101','NV02','HK1','2026-2027','2026-09-01','2027-02-01',320000.00,30.00,'Đã duyệt'),
('HD005','74DCTT20005','A2-101','NV02','HK1','2026-2027','2026-09-01','2026-12-25',320000.00,0.00,'Đã duyệt'),
('HD006','74DCTT20006',NULL,NULL,'HK1','2026-2027',NULL,NULL,0.00,0.00,'Chờ duyệt'),
('HD007','74DCTT20007',NULL,NULL,'HK1','2026-2027',NULL,NULL,0.00,50.00,'Chờ duyệt'),
('HD008','74DCTT20008',NULL,'NV02','HK1','2026-2027',NULL,NULL,0.00,0.00,'Từ chối');
/*!40000 ALTER TABLE `HOPDONG` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `NHANVIEN`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `NHANVIEN` (
  `MaNV` varchar(20) NOT NULL,
  `HoTen` varchar(100) NOT NULL,
  `SoDienThoai` varchar(15) DEFAULT NULL,
  `ChucVu` varchar(100) DEFAULT NULL,
  `TenTK` varchar(50) NOT NULL,
  `MatKhau` varchar(100) NOT NULL,
  `VaiTro` varchar(20) NOT NULL,
  PRIMARY KEY (`MaNV`),
  UNIQUE KEY `TenTK` (`TenTK`),
  CONSTRAINT `CONSTRAINT_1` CHECK (`VaiTro` in ('ADMIN','HOSO','THUNGAN','QUANLY'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `NHANVIEN` WRITE;
/*!40000 ALTER TABLE `NHANVIEN` DISABLE KEYS */;
INSERT INTO `NHANVIEN` VALUES
('NV01','Nguyễn Văn Hùng','0912345601','Lãnh đạo BQL KTX','admin','123456','ADMIN'),
('NV02','Nguyễn Văn Đạt','0912345602','Tổ Hồ sơ - Sinh viên','hoso','123456','HOSO'),
('NV03','Trần Minh Quân','0912345603','Tổ Quản lý tòa nhà','quanly','123456','QUANLY'),
('NV04','Lê Thị Mai','0912345604','Tổ Kế toán - Thu ngân','thungan','123456','THUNGAN');
/*!40000 ALTER TABLE `NHANVIEN` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `PHONG`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `PHONG` (
  `MaPhong` varchar(20) NOT NULL,
  `TenPhong` varchar(30) NOT NULL,
  `TenKhu` varchar(100) NOT NULL,
  `GioiTinhKhu` varchar(10) NOT NULL,
  `LoaiPhong` varchar(100) NOT NULL,
  `SucChua` int(11) NOT NULL,
  `DonGiaThang` decimal(12,2) NOT NULL,
  `TinhTrangPhong` varchar(50) NOT NULL DEFAULT 'Còn chỗ',
  PRIMARY KEY (`MaPhong`),
  CONSTRAINT `CONSTRAINT_1` CHECK (`TinhTrangPhong` in ('Còn chỗ','Hết chỗ'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `PHONG` WRITE;
/*!40000 ALTER TABLE `PHONG` DISABLE KEYS */;
INSERT INTO `PHONG` VALUES
('A1-101','Phòng A1-101','Tòa nhà A1 (Nam)','Nam','Dịch vụ 4 người',4,320000.00,'Còn chỗ'),
('A1-102','Phòng A1-102','Tòa nhà A1 (Nam)','Nam','Tiêu chuẩn 6 người',6,175000.00,'Còn chỗ'),
('A1-201','Phòng A1-201','Tòa nhà A1 (Nam)','Nam','Tiêu chuẩn 8 người',8,150000.00,'Còn chỗ'),
('A1-202','Phòng A1-202','Tòa nhà A1 (Nam)','Nam','Dịch vụ 4 người',4,320000.00,'Hết chỗ'),
('A2-101','Phòng A2-101','Tòa nhà A2 (Nữ)','Nữ','Dịch vụ 4 người',4,320000.00,'Còn chỗ'),
('A2-102','Phòng A2-102','Tòa nhà A2 (Nữ)','Nữ','Tiêu chuẩn 6 người',6,175000.00,'Còn chỗ'),
('A2-201','Phòng A2-201','Tòa nhà A2 (Nữ)','Nữ','Tiêu chuẩn 8 người',8,150000.00,'Còn chỗ');
/*!40000 ALTER TABLE `PHONG` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `SINHVIEN`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `SINHVIEN` (
  `MaSV` varchar(20) NOT NULL,
  `HoTen` varchar(100) NOT NULL,
  `GioiTinh` varchar(10) DEFAULT NULL,
  `SoDienThoai` varchar(15) DEFAULT NULL,
  `Email` varchar(100) DEFAULT NULL,
  `Lop` varchar(30) DEFAULT NULL,
  `Khoa` varchar(100) DEFAULT NULL,
  `DoiTuongUuTien` varchar(100) DEFAULT NULL,
  `TyLeMienGiam` decimal(5,2) NOT NULL DEFAULT 0.00,
  `MatKhau` varchar(100) NOT NULL,
  PRIMARY KEY (`MaSV`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `SINHVIEN` WRITE;
/*!40000 ALTER TABLE `SINHVIEN` DISABLE KEYS */;
INSERT INTO `SINHVIEN` VALUES
('74DCTT20001','Nguyễn Minh An','Nam','0981112201','an.nm@utt.edu.vn','74DCTT21','Công nghệ thông tin',NULL,0.00,'123456'),
('74DCTT20002','Trần Quốc Bảo','Nam','0981112202','bao.tq@utt.edu.vn','74DCTT21','Công nghệ thông tin','Con thương binh',50.00,'123456'),
('74DCTT20003','Lê Hoàng Cường','Nam','0981112203','cuong.lh@utt.edu.vn','73DCHT22','Công trình','Hộ nghèo',100.00,'123456'),
('74DCTT20004','Phạm Thị Dung','Nữ','0981112204','dung.pt@utt.edu.vn','74DCKT21','Kinh tế vận tải','Dân tộc thiểu số',30.00,'123456'),
('74DCTT20005','Vũ Thu Hà','Nữ','0981112205','ha.vt@utt.edu.vn','74DCKT21','Kinh tế vận tải',NULL,0.00,'123456'),
('74DCTT20006','Hoàng Văn Kiên','Nam','0981112206','kien.hv@utt.edu.vn','74DCTT22','Công nghệ thông tin',NULL,0.00,'123456'),
('74DCTT20007','Đỗ Thị Lan','Nữ','0981112207','lan.dt@utt.edu.vn','74DCTT22','Công nghệ thông tin','Hộ cận nghèo',50.00,'123456'),
('74DCTT20008','Bùi Đức Mạnh','Nam','0981112208','manh.bd@utt.edu.vn','73DCCO21','Cơ khí',NULL,0.00,'123456');
/*!40000 ALTER TABLE `SINHVIEN` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

