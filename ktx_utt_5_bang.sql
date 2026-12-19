-- =====================================================
-- CSDL QUAN LY KY TUC XA UTT - BAN RUT GON 5 BANG
-- Bang: PHONG, SINHVIEN, NHANVIEN, HOPDONG, HOADON
-- =====================================================
DROP DATABASE IF EXISTS hau;
CREATE DATABASE hau CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hau;

-- 1. PHONG (da gop khu nha + loai phong)
CREATE TABLE PHONG (
    MaPhong        VARCHAR(20)   PRIMARY KEY,
    TenPhong       VARCHAR(30)   NOT NULL,
    TenKhu         VARCHAR(100)  NOT NULL,
    GioiTinhKhu    VARCHAR(10)   NOT NULL,                       -- Nam / Nữ
    LoaiPhong      VARCHAR(100)  NOT NULL,
    SucChua        INT           NOT NULL,
    DonGiaThang    DECIMAL(12,2) NOT NULL,
    TinhTrangPhong VARCHAR(50)   NOT NULL DEFAULT 'Còn chỗ',     -- chỉ 2 giá trị: Còn chỗ / Hết chỗ
    CHECK (TinhTrangPhong IN ('Còn chỗ','Hết chỗ'))
);

-- 2. SINHVIEN (MaSV cung la ten dang nhap)
CREATE TABLE SINHVIEN (
    MaSV           VARCHAR(20)   PRIMARY KEY,
    HoTen          VARCHAR(100)  NOT NULL,
    GioiTinh       VARCHAR(10),
    SoDienThoai    VARCHAR(15),
    Email          VARCHAR(100),
    Lop            VARCHAR(30),
    Khoa           VARCHAR(100),
    DoiTuongUuTien VARCHAR(100),                                 -- NULL neu khong thuoc dien uu tien
    TyLeMienGiam   DECIMAL(5,2)  NOT NULL DEFAULT 0.00,
    MatKhau        VARCHAR(100)  NOT NULL
);

-- 3. NHANVIEN (kem tai khoan dang nhap + phan quyen)
CREATE TABLE NHANVIEN (
    MaNV           VARCHAR(20)   PRIMARY KEY,
    HoTen          VARCHAR(100)  NOT NULL,
    SoDienThoai    VARCHAR(15),
    ChucVu         VARCHAR(100),
    TenTK          VARCHAR(50)   NOT NULL UNIQUE,
    MatKhau        VARCHAR(100)  NOT NULL,
    VaiTro         VARCHAR(20)   NOT NULL,                       -- ADMIN / HOSO / THUNGAN / QUANLY
    CHECK (VaiTro IN ('ADMIN','HOSO','THUNGAN','QUANLY'))
);

-- 4. HOPDONG (da gop don dang ky: TrangThai cho biet cho duyet / da duyet / het han / tu choi...)
CREATE TABLE HOPDONG (
    MaHD               VARCHAR(20)   PRIMARY KEY,
    MaSV               VARCHAR(20)   NOT NULL,
    MaPhong            VARCHAR(20)   NULL,                       -- NULL khi chua xep phong
    MaNV               VARCHAR(20)   NULL,                       -- NULL khi chua duyet
    HocKy              VARCHAR(20)   NOT NULL,
    NamHoc             VARCHAR(20)   NOT NULL,
    NgayBatDau         DATE,
    NgayKetThuc        DATE,
    TienCoc            DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    TyLeMienGiamApDung DECIMAL(5,2)  NOT NULL DEFAULT 0.00,
    TrangThai          VARCHAR(50)   NOT NULL DEFAULT 'Chờ duyệt',
    CHECK (TrangThai IN ('Chờ duyệt','Đã duyệt','Hết hạn','Từ chối')),
    FOREIGN KEY (MaSV)    REFERENCES SINHVIEN (MaSV),
    FOREIGN KEY (MaPhong) REFERENCES PHONG (MaPhong),
    FOREIGN KEY (MaNV)    REFERENCES NHANVIEN (MaNV)
);

-- 5. HOADON (da gop chi so dien nuoc)
CREATE TABLE HOADON (
    MaHoaDon           VARCHAR(20)   PRIMARY KEY,
    MaHD               VARCHAR(20)   NOT NULL,
    MaNV               VARCHAR(20)   NOT NULL,
    KyHoaDon           VARCHAR(20)   NOT NULL,                   -- vi du 10/2026
    ChiSoDienCu        DECIMAL(10,2) NOT NULL,
    ChiSoDienMoi       DECIMAL(10,2) NOT NULL,
    ChiSoNuocCu        DECIMAL(10,2) NOT NULL,
    ChiSoNuocMoi       DECIMAL(10,2) NOT NULL,
    TienPhong          DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    TienDien           DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    TienNuoc           DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    HanNop             DATE          NOT NULL,
    TrangThaiThanhToan VARCHAR(50)   NOT NULL DEFAULT 'Chưa thanh toán',
    NgayThanhToan      DATE          NULL,
    FOREIGN KEY (MaHD) REFERENCES HOPDONG (MaHD),
    FOREIGN KEY (MaNV) REFERENCES NHANVIEN (MaNV)
);

-- ================= DU LIEU MAU KTX UTT =================

INSERT INTO PHONG VALUES
('A1-101', 'Phòng A1-101', 'Tòa nhà A1 (Nam)', 'Nam', 'Dịch vụ 4 người',      4, 320000, 'Còn chỗ'),
('A1-102', 'Phòng A1-102', 'Tòa nhà A1 (Nam)', 'Nam', 'Tiêu chuẩn 6 người',   6, 175000, 'Còn chỗ'),
('A1-201', 'Phòng A1-201', 'Tòa nhà A1 (Nam)', 'Nam', 'Tiêu chuẩn 8 người',   8, 150000, 'Còn chỗ'),
('A1-202', 'Phòng A1-202', 'Tòa nhà A1 (Nam)', 'Nam', 'Dịch vụ 4 người',      4, 320000, 'Hết chỗ'),
('A2-101', 'Phòng A2-101', 'Tòa nhà A2 (Nữ)',  'Nữ',  'Dịch vụ 4 người',      4, 320000, 'Còn chỗ'),
('A2-102', 'Phòng A2-102', 'Tòa nhà A2 (Nữ)',  'Nữ',  'Tiêu chuẩn 6 người',   6, 175000, 'Còn chỗ'),
('A2-201', 'Phòng A2-201', 'Tòa nhà A2 (Nữ)',  'Nữ',  'Tiêu chuẩn 8 người',   8, 150000, 'Còn chỗ');

INSERT INTO SINHVIEN VALUES
('74DCTT20001', 'Nguyễn Minh An',  'Nam', '0981112201', 'an.nm@utt.edu.vn',    '74DCTT21', 'Công nghệ thông tin', NULL,                  0,   '123456'),
('74DCTT20002', 'Trần Quốc Bảo',   'Nam', '0981112202', 'bao.tq@utt.edu.vn',   '74DCTT21', 'Công nghệ thông tin', 'Con thương binh',     50,  '123456'),
('74DCTT20003', 'Lê Hoàng Cường',  'Nam', '0981112203', 'cuong.lh@utt.edu.vn', '73DCHT22', 'Công trình',          'Hộ nghèo',            100, '123456'),
('74DCTT20004', 'Phạm Thị Dung',   'Nữ',  '0981112204', 'dung.pt@utt.edu.vn',  '74DCKT21', 'Kinh tế vận tải',     'Dân tộc thiểu số',    30,  '123456'),
('74DCTT20005', 'Vũ Thu Hà',       'Nữ',  '0981112205', 'ha.vt@utt.edu.vn',    '74DCKT21', 'Kinh tế vận tải',     NULL,                  0,   '123456'),
('74DCTT20006', 'Hoàng Văn Kiên',  'Nam', '0981112206', 'kien.hv@utt.edu.vn',  '74DCTT22', 'Công nghệ thông tin', NULL,                  0,   '123456'),
('74DCTT20007', 'Đỗ Thị Lan',      'Nữ',  '0981112207', 'lan.dt@utt.edu.vn',   '74DCTT22', 'Công nghệ thông tin', 'Hộ cận nghèo',        50,  '123456'),
('74DCTT20008', 'Bùi Đức Mạnh',    'Nam', '0981112208', 'manh.bd@utt.edu.vn',  '73DCCO21', 'Cơ khí',              NULL,                  0,   '123456');

INSERT INTO NHANVIEN VALUES
('NV01', 'Nguyễn Văn Hùng', '0912345601', 'Lãnh đạo BQL KTX',    'admin',    '123456', 'ADMIN'),
('NV02', 'Nguyễn Văn Đạt',  '0912345602', 'Tổ Hồ sơ - Sinh viên', 'hoso',     '123456', 'HOSO'),
('NV03', 'Trần Minh Quân',  '0912345603', 'Tổ Quản lý tòa nhà',   'quanly',   '123456', 'QUANLY'),
('NV04', 'Lê Thị Mai',      '0912345604', 'Tổ Kế toán - Thu ngân','thungan',  '123456', 'THUNGAN');

-- HD001-HD005: hop dong da duyet | HD006-HD008: don dang ky chua xep phong
INSERT INTO HOPDONG VALUES
('HD001', '74DCTT20001', 'A1-101', 'NV02', 'HK1', '2026-2027', '2026-09-01', '2027-02-01', 320000, 0,   'Đã duyệt'),
('HD002', '74DCTT20002', 'A1-101', 'NV02', 'HK1', '2026-2027', '2026-09-01', '2026-12-20', 320000, 50,  'Đã duyệt'),
('HD003', '74DCTT20003', 'A1-102', 'NV02', 'HK1', '2026-2027', '2026-09-01', '2027-02-01', 175000, 100, 'Đã duyệt'),
('HD004', '74DCTT20004', 'A2-101', 'NV02', 'HK1', '2026-2027', '2026-09-01', '2027-02-01', 320000, 30,  'Đã duyệt'),
('HD005', '74DCTT20005', 'A2-101', 'NV02', 'HK1', '2026-2027', '2026-09-01', '2026-12-25', 320000, 0,   'Đã duyệt'),
('HD006', '74DCTT20006', NULL,     NULL,   'HK1', '2026-2027', NULL,         NULL,         0,      0,   'Chờ duyệt'),
('HD007', '74DCTT20007', NULL,     NULL,   'HK1', '2026-2027', NULL,         NULL,         0,      50,  'Chờ duyệt'),
('HD008', '74DCTT20008', NULL,     'NV02', 'HK1', '2026-2027', NULL,         NULL,         0,      0,   'Từ chối');

-- Don gia: dien 3.000 d/kWh, nuoc 10.000 d/m3; tien dien, nuoc chia deu theo suc chua phong (4 nguoi)
-- TienPhong = DonGiaThang x (1 - TyLeMienGiam/100)
INSERT INTO HOADON VALUES
('HDon001', 'HD001', 'NV04', '10/2026', 120, 160, 40, 52, 320000, 30000, 30000, '2026-10-24', 'Đã thanh toán',   '2026-10-22'),
('HDon002', 'HD002', 'NV04', '10/2026', 120, 160, 40, 52, 160000, 30000, 30000, '2026-10-24', 'Chưa thanh toán', NULL),
('HDon003', 'HD004', 'NV04', '10/2026', 200, 230, 60, 70, 224000, 22500, 25000, '2026-10-24', 'Đã thanh toán',   '2026-10-21'),
('HDon004', 'HD005', 'NV04', '10/2026', 200, 230, 60, 70, 320000, 22500, 25000, '2026-10-24', 'Chưa thanh toán', NULL);
