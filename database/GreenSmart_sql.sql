USE [master];
GO
IF DB_ID(N'GreenSmart') IS NULL
    EXEC(N'CREATE DATABASE [GreenSmart]');
GO
USE [GreenSmart];
GO

IF OBJECT_ID(N'dbo.NhatKyHeThong', N'U') IS NOT NULL DROP TABLE dbo.NhatKyHeThong;
IF OBJECT_ID(N'dbo.KhuyenMai_SanPham', N'U') IS NOT NULL DROP TABLE dbo.KhuyenMai_SanPham;
IF OBJECT_ID(N'dbo.SanPhamSerial', N'U') IS NOT NULL DROP TABLE dbo.SanPhamSerial;
IF OBJECT_ID(N'dbo.ChiTietDoiTra', N'U') IS NOT NULL DROP TABLE dbo.ChiTietDoiTra;
IF OBJECT_ID(N'dbo.PhieuDoiTra', N'U') IS NOT NULL DROP TABLE dbo.PhieuDoiTra;
IF OBJECT_ID(N'dbo.ChiTietPhieuNhapHang', N'U') IS NOT NULL DROP TABLE dbo.ChiTietPhieuNhapHang;
IF OBJECT_ID(N'dbo.PhieuNhapHang', N'U') IS NOT NULL DROP TABLE dbo.PhieuNhapHang;
IF OBJECT_ID(N'dbo.ChiTietHoaDon', N'U') IS NOT NULL DROP TABLE dbo.ChiTietHoaDon;
IF OBJECT_ID(N'dbo.HoaDon', N'U') IS NOT NULL DROP TABLE dbo.HoaDon;
IF OBJECT_ID(N'dbo.ChuongTrinhKhuyenMai', N'U') IS NOT NULL DROP TABLE dbo.ChuongTrinhKhuyenMai;
IF OBJECT_ID(N'dbo.SanPham', N'U') IS NOT NULL DROP TABLE dbo.SanPham;
IF OBJECT_ID(N'dbo.KhachHang', N'U') IS NOT NULL DROP TABLE dbo.KhachHang;
IF OBJECT_ID(N'dbo.PhanCongCa', N'U') IS NOT NULL DROP TABLE dbo.PhanCongCa;
IF OBJECT_ID(N'dbo.CaLamViec', N'U') IS NOT NULL DROP TABLE dbo.CaLamViec;
IF OBJECT_ID(N'dbo.TaiKhoan', N'U') IS NOT NULL DROP TABLE dbo.TaiKhoan;
IF OBJECT_ID(N'dbo.NhanVien', N'U') IS NOT NULL DROP TABLE dbo.NhanVien;
GO

-- 1. NhanVien
CREATE TABLE NhanVien (
    MaNhanVien VARCHAR(5) NOT NULL PRIMARY KEY,
    HoTen NVARCHAR(100) NOT NULL,
    VaiTro NVARCHAR(20) NOT NULL,
    SDT VARCHAR(10) NOT NULL,
    Email VARCHAR(255) NULL,
    DiaChi NVARCHAR(255) NULL,
    SoCCCD VARCHAR(12) NOT NULL UNIQUE,
    HinhTheNV VARBINARY(MAX) NULL,
    GioiTinh NVARCHAR(4) NOT NULL,
    NgaySinh DATE NOT NULL,
    NgayBatDauLV DATE NOT NULL
);

INSERT INTO NhanVien (
    MaNhanVien, HoTen, VaiTro, SDT, Email, DiaChi, SoCCCD, HinhTheNV, GioiTinh, NgaySinh, NgayBatDauLV
)
VALUES
('QL001', N'Lê Văn Quang', N'Quản lý', '0900000001', 'quang@example.com', N'TP. Hồ Chí Minh', '079000000001', NULL, N'Nam', '1990-05-12', '2020-01-02'),
('NV001', N'Nguyễn Văn An', N'Bán hàng', '0900000002', 'an@example.com', N'TP. Hồ Chí Minh', '079000000002', NULL, N'Nam', '2000-08-20', '2024-01-02'),
('NV002', N'Trần Thị Bình', N'Bán hàng', '0900000003', 'binh@example.com', N'TP. Hồ Chí Minh', '079000000003', NULL, N'Nữ', '2001-03-15', '2024-01-02'),
('NV003', N'Phạm Minh Châu', N'Bán hàng', '0900000004', 'chau@example.com', N'TP. Hồ Chí Minh', '079000000004', NULL, N'Khác', '2002-11-02', '2025-01-02');

-- 2. TaiKhoan
CREATE TABLE TaiKhoan (
    TenDangNhap VARCHAR(5) NOT NULL PRIMARY KEY,
    Quyen VARCHAR(10) NOT NULL,
    MatKhauSalt BINARY(16) NOT NULL,
    MatKhauHash BINARY(32) NOT NULL,
    MaNhanVien VARCHAR(5) NOT NULL UNIQUE,
    LanDauDangNhap BIT NOT NULL DEFAULT 0,
    CONSTRAINT FK_TaiKhoan_NhanVien FOREIGN KEY(MaNhanVien) REFERENCES NhanVien(MaNhanVien)
);

-- Tài khoản mẫu dùng chung mật khẩu demo, mỗi tài khoản có salt riêng.
DECLARE @TaiKhoanMau TABLE (
    TenDangNhap VARCHAR(5), Quyen VARCHAR(10), MaNhanVien VARCHAR(5), LanDauDangNhap BIT,
    Salt BINARY(16) NOT NULL DEFAULT CRYPT_GEN_RANDOM(16)
);
INSERT INTO @TaiKhoanMau(TenDangNhap, Quyen, MaNhanVien, LanDauDangNhap) VALUES
('QL001', 'ADMIN', 'QL001', 0),
('NV001', 'BAN_HANG', 'NV001', 0),
('NV002', 'BAN_HANG', 'NV002', 0),
('NV003', 'BAN_HANG', 'NV003', 1);

INSERT INTO TaiKhoan(TenDangNhap, Quyen, MaNhanVien, LanDauDangNhap, MatKhauSalt, MatKhauHash)
SELECT TenDangNhap, Quyen, MaNhanVien, LanDauDangNhap, Salt,
       HASHBYTES('SHA2_256', Salt + CONVERT(VARBINARY(256), CONVERT(NVARCHAR(128), N'Green@123')))
FROM @TaiKhoanMau;

-- 3. CaLamViec
CREATE TABLE CaLamViec (
    MaCa VARCHAR(4) NOT NULL PRIMARY KEY,
    TenCa NVARCHAR(20) NOT NULL UNIQUE,
    GioBatDau TIME(0) NOT NULL,
    GioKetThuc TIME(0) NOT NULL
);

INSERT INTO CaLamViec (
    MaCa, TenCa, GioBatDau, GioKetThuc
)
VALUES
('CA01', N'Ca sáng', '08:00', '12:00'),
('CA02', N'Ca chiều', '12:00', '17:00'),
('CA03', N'Ca tối', '17:00', '21:30');

-- 4. PhanCongCa
CREATE TABLE PhanCongCa (
    MaPhanCong VARCHAR(20) NOT NULL PRIMARY KEY,
    MaNhanVien VARCHAR(5) NOT NULL FOREIGN KEY REFERENCES NhanVien(MaNhanVien),
    Ngay DATE NOT NULL,
    GhiChu NVARCHAR(255) NULL,
    MaCa VARCHAR(4) NOT NULL FOREIGN KEY REFERENCES CaLamViec(MaCa),
    TienQuyDauCa FLOAT(53) NOT NULL DEFAULT 0,
    TienMatThucDem FLOAT(53) NULL,
    TrangThai NVARCHAR(20) NOT NULL DEFAULT N'Chưa mở',
    GioMoCa DATETIME2(0) NULL,
    GioDongCa DATETIME2(0) NULL,
    MaQuay VARCHAR(15) NULL,
    MenhGiaDauCa VARCHAR(255) NULL,
    MenhGiaCuoiCa VARCHAR(255) NULL,
    UNIQUE(MaNhanVien,Ngay,MaCa),
    UNIQUE(MaPhanCong,MaNhanVien)
);

INSERT INTO PhanCongCa (
    MaPhanCong, MaNhanVien, Ngay, GhiChu, MaCa, TienQuyDauCa, TienMatThucDem, TrangThai, GioMoCa, GioDongCa, MaQuay, MenhGiaDauCa, MenhGiaCuoiCa
)
VALUES
('PC202610180001', 'NV001', '2026-10-18', N'Ca minh họa đã đối soát', 'CA01', 20000000, 168388000.00, N'Đã đóng', '2026-10-18T07:55:00', '2026-10-18T12:05:00', 'QUAY_01', '500000:30;200000:20;100000:10', '500000:330;200000:16;100000:1;50000:1;20000:1;10000:1;5000:1;2000:1;1000:1'),
('PC202610190001', 'NV001', '2026-10-19', N'Ca minh họa có hoàn tiền', 'CA01', 20000000, 5160000, N'Đã đóng', '2026-10-19T07:55:00', '2026-10-19T12:05:00', 'QUAY_01', '500000:30;200000:20;100000:10', '500000:10;100000:1;50000:1;5000:1;2000:2;1000:1'),
('PC202610190002', 'NV002', '2026-10-19', N'Ca minh họa chênh 10.000: tiền lẻ chưa bàn giao', 'CA01', 1000000, 2308000.00, N'Đã đóng', '2026-10-19T07:58:00', '2026-10-19T12:05:00', 'QUAY_02', '200000:3;100000:4', '500000:4;200000:1;100000:1;5000:1;2000:1;1000:1'),
('PC202610200001', 'NV001', '2026-10-20', N'Ca demo tháng 10 đã đóng đối soát', 'CA02', 20000000, 20000000, N'Đã đóng', '2026-10-20T12:10:00', '2026-10-20T17:05:00', 'QUAY_01', '500000:30;200000:20;100000:10', '500000:30;200000:20;100000:10'),
('PC202610200002', 'NV002', '2026-10-20', N'Đăng nhập NV002 để thử mở ca', 'CA02', 0, NULL, N'Chưa mở', NULL, NULL, 'QUAY_02', NULL, NULL),
('PC202610200003', 'NV003', '2026-10-20', N'Đăng nhập NV003 để thử mở ca', 'CA02', 0, NULL, N'Chưa mở', NULL, NULL, 'QUAY_03', NULL, NULL),
('PC202611180001', 'NV001', '2026-11-18', N'Ca bán hàng tháng 11 (Chuyển khoản QR)', 'CA01', 10000000, 10000000, N'Đã đóng', '2026-11-18T08:00:00', '2026-11-18T12:05:00', 'QUAY_01', '500000:20', '500000:20'),
('PC202611250001', 'NV002', '2026-11-25', N'Ca bán hàng cao điểm tháng 11 (Chuyển khoản QR)', 'CA02', 10000000, 10000000, N'Đã đóng', '2026-11-25T12:00:00', '2026-11-25T17:05:00', 'QUAY_02', '500000:20', '500000:20');

INSERT INTO PhanCongCa (
    MaPhanCong, MaNhanVien, Ngay, GhiChu, MaCa, TienQuyDauCa, TienMatThucDem, TrangThai, GioMoCa, GioDongCa, MaQuay, MenhGiaDauCa, MenhGiaCuoiCa
)
SELECT
    'PC' + CONVERT(VARCHAR(8), SYSDATETIME(), 112) + '0001',
    'NV001',
    CAST(SYSDATETIME() AS DATE),
    N'Ca hôm nay đang mở để bán hàng ngay',
    'CA01',
    20000000,
    NULL,
    N'Đang mở',
    SYSDATETIME(),
    NULL,
    'QUAY_01',
    '500000:30;200000:20;100000:10',
    NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PhanCongCa
    WHERE MaNhanVien = 'NV001' AND Ngay = CAST(SYSDATETIME() AS DATE) AND MaCa = 'CA01'
);

-- Phân công hôm nay cho NV002 (QUAY_02, giữ két) đủ 3 ca CA01–CA03 để demo mở ca trong giờ hành chính (08:00–21:30); giữ NV003 không có ca hôm nay để demo chặn đăng nhập
INSERT INTO PhanCongCa (
    MaPhanCong, MaNhanVien, Ngay, GhiChu, MaCa, TienQuyDauCa, TienMatThucDem, TrangThai, GioMoCa, GioDongCa, MaQuay, MenhGiaDauCa, MenhGiaCuoiCa
)
SELECT
    'PC' + CONVERT(VARCHAR(8), SYSDATETIME(), 112) + lich.HauTo,
    lich.MaNV,
    CAST(SYSDATETIME() AS DATE),
    lich.GhiChu,
    lich.MaCa,
    0,
    NULL,
    N'Chưa mở',
    NULL,
    NULL,
    lich.MaQuay,
    NULL,
    NULL
FROM (VALUES
    ('NV002', 'CA01', 'QUAY_02', '0002', N'Ca hôm nay chờ mở tại quầy 2 (Ca sáng)'),
    ('NV002', 'CA02', 'QUAY_02', '0005', N'Ca hôm nay chờ mở tại quầy 2 (Ca chiều)'),
    ('NV002', 'CA03', 'QUAY_02', '0006', N'Ca hôm nay chờ mở tại quầy 2 (Ca tối)')
) AS lich(MaNV, MaCa, MaQuay, HauTo, GhiChu)
WHERE NOT EXISTS (
    SELECT 1 FROM PhanCongCa p
    WHERE p.MaNhanVien = lich.MaNV
      AND p.Ngay = CAST(SYSDATETIME() AS DATE)
      AND p.MaCa = lich.MaCa
);

-- Phân công sẵn 14 ngày tiếp theo cho NV001 (QUAY_01) và NV002 (QUAY_02) đủ 3 ca CA01–CA03
INSERT INTO PhanCongCa (
    MaPhanCong, MaNhanVien, Ngay, GhiChu, MaCa, TienQuyDauCa, TienMatThucDem, TrangThai, GioMoCa, GioDongCa, MaQuay, MenhGiaDauCa, MenhGiaCuoiCa
)
SELECT
    'PC' + CONVERT(VARCHAR(8), DATEADD(DAY, d.SoNgay, CAST(SYSDATETIME() AS DATE)), 112) + lich.HauTo,
    lich.MaNV,
    DATEADD(DAY, d.SoNgay, CAST(SYSDATETIME() AS DATE)),
    N'Lịch trực định kỳ tuần tới',
    lich.MaCa,
    0,
    NULL,
    N'Chưa mở',
    NULL,
    NULL,
    lich.MaQuay,
    NULL,
    NULL
FROM (VALUES (1),(2),(3),(4),(5),(6),(7),(8),(9),(10),(11),(12),(13),(14)) AS d(SoNgay)
CROSS JOIN (VALUES
    ('NV001', 'CA01', 'QUAY_01', '0001'),
    ('NV002', 'CA01', 'QUAY_02', '0002'),
    ('NV001', 'CA02', 'QUAY_01', '0003'),
    ('NV001', 'CA03', 'QUAY_01', '0004'),
    ('NV002', 'CA02', 'QUAY_02', '0005'),
    ('NV002', 'CA03', 'QUAY_02', '0006')
) AS lich(MaNV, MaCa, MaQuay, HauTo)
WHERE NOT EXISTS (
    SELECT 1 FROM PhanCongCa p
    WHERE p.MaNhanVien = lich.MaNV
      AND p.Ngay = DATEADD(DAY, d.SoNgay, CAST(SYSDATETIME() AS DATE))
      AND p.MaCa = lich.MaCa
);

-- 5. KhachHang
CREATE TABLE KhachHang (
    MaKhachHang VARCHAR(10) NOT NULL PRIMARY KEY,
    HoTen NVARCHAR(100) NOT NULL,
    SoDienThoai VARCHAR(10) NOT NULL UNIQUE,
    DiaChi NVARCHAR(255) NULL,
    DiemTichLuy INT NOT NULL DEFAULT 0,
    Email VARCHAR(255) NULL
);

INSERT INTO KhachHang (
    MaKhachHang, HoTen, SoDienThoai, DiaChi, DiemTichLuy, Email
)
VALUES
('KH20260001', N'Nguyễn Thanh Hà', '0900000101', N'Quận 1, TP. Hồ Chí Minh', 1450, 'ha@example.com'),
('KH20260002', N'Trần Quốc Huy', '0900000102', N'Gò Vấp, TP. Hồ Chí Minh', 12, 'huy@example.com'),
('KH20260003', N'Lê Ngọc Mai', '0900000103', N'Bình Thạnh, TP. Hồ Chí Minh', 0, 'mai@example.com'),
('KH20260004', N'Phạm Hoàng Nam', '0900000104', N'Thủ Đức, TP. Hồ Chí Minh', 0, NULL),
('KH20260005', N'Võ Thị Lan', '0900000105', N'Tân Bình, TP. Hồ Chí Minh', 0, NULL),
('KH20260006', N'Đặng Minh Khang', '0900000106', N'Bình Tân, TP. Hồ Chí Minh', 0, NULL),
('KH20260007', N'Bùi Thu Trang', '0900000107', N'Quận 7, TP. Hồ Chí Minh', 0, NULL),
('KH20260008', N'Hồ Gia Bảo', '0900000108', N'Quận 3, TP. Hồ Chí Minh', 0, NULL),
('KH20260009', N'Đỗ Phương Anh', '0900000109', N'Nhà Bè, TP. Hồ Chí Minh', 0, NULL),
('KH20260010', N'Dương Tuấn Kiệt', '0900000110', N'Quận 8, TP. Hồ Chí Minh', 0, NULL);

-- 6. SanPham
CREATE TABLE SanPham (
    MaSanPham VARCHAR(6) NOT NULL PRIMARY KEY,
    TenSanPham NVARCHAR(150) NOT NULL,
    LoaiHang NVARCHAR(50) NOT NULL,
    ThuongHieu NVARCHAR(50) NOT NULL,
    DonGiaBan FLOAT(53) NOT NULL,
    GiaNhap FLOAT(53) NOT NULL,
    ThongSoKiThuat NVARCHAR(MAX) NULL,
    XuatXu NVARCHAR(50) NOT NULL,
    TrangThai NVARCHAR(20) NOT NULL DEFAULT N'Đang bán',
    ThoiHanBaoHanh INT NOT NULL,
    SoLuongTon INT NOT NULL DEFAULT 0,
    HinhAnh NVARCHAR(255) NULL,
    MaVach VARCHAR(30) NOT NULL UNIQUE,
    QuanLySerial BIT NOT NULL DEFAULT 0,
    NgayNhapGanNhat DATE NULL
);

INSERT INTO SanPham (
    MaSanPham, TenSanPham, LoaiHang, ThuongHieu, DonGiaBan, GiaNhap, ThongSoKiThuat, XuatXu, TrangThai, ThoiHanBaoHanh, SoLuongTon, HinhAnh, MaVach, QuanLySerial, NgayNhapGanNhat
)
VALUES
('SP0001', N'Smart TV Sony 4K 55 inch', N'Tivi', N'Sony', 14990000, 12500000, N'55 inch; 4K; Google TV; Wi-Fi; HDMI', N'Malaysia', N'Đang bán', 24, 23, N'resource/hinhanh/SP0001.png', '8938505970001', 1, '2026-09-15'),
('SP0002', N'Tủ lạnh LG Inverter 315 lít', N'Tủ lạnh', N'LG', 8990000, 7200000, N'315 lít; Inverter; ngăn đá trên', N'Việt Nam', N'Đang bán', 24, 27, N'resource/hinhanh/SP0002.png', '8938505970002', 1, '2026-09-25'),
('SP0003', N'Máy giặt Samsung 10 kg', N'Máy giặt', N'Samsung', 11990000, 9500000, N'10 kg; cửa trước; Digital Inverter', N'Việt Nam', N'Đang bán', 24, 29, N'resource/hinhanh/SP0003.png', '8938505970003', 1, '2026-10-10'),
('SP0004', N'Điều hòa Panasonic 1 HP', N'Điều hòa', N'Panasonic', 9990000, 8000000, N'1 HP; Inverter; lọc bụi; tiết kiệm điện', N'Thái Lan', N'Đang bán', 12, 30, N'resource/hinhanh/SP0004.png', '8938505970004', 1, '2026-09-15'),
('SP0005', N'Nồi cơm điện Sharp 1.8 lít', N'Gia dụng', N'Sharp', 1190000, 850000, N'1.8 lít; chống dính; giữ ấm', N'Thái Lan', N'Đang bán', 12, 30, N'resource/hinhanh/SP0005.png', '8938505970005', 0, '2026-09-15'),
('SP0006', N'Máy hút bụi Electrolux 1800 W', N'Gia dụng', N'Electrolux', 2490000, 1800000, N'1800 W; hộp bụi 1.5 lít; lọc HEPA', N'Trung Quốc', N'Đang bán', 24, 30, N'resource/hinhanh/SP0006.png', '8938505970006', 0, '2026-09-25'),
('SP0007', N'Lò vi sóng Toshiba 23 lít', N'Gia dụng', N'Toshiba', 2290000, 1700000, N'23 lít; 800 W; rã đông nhanh', N'Thái Lan', N'Đang bán', 12, 30, N'resource/hinhanh/SP0007.jpg', '8938505970007', 0, '2026-10-05'),
('SP0008', N'Quạt đứng Senko 65 W', N'Gia dụng', N'Senko', 590000, 400000, N'65 W; 3 tốc độ; điều chỉnh độ cao', N'Việt Nam', N'Đang bán', 12, 28, N'resource/hinhanh/SP0008.png', '8938505970008', 0, '2026-10-17'),
('SP0009', N'Máy lọc không khí Xiaomi 4 Lite', N'Gia dụng', N'Xiaomi', 2990000, 2200000, N'Lọc HEPA; diện tích 43 m²; cảm biến bụi', N'Trung Quốc', N'Đang bán', 12, 30, N'resource/hinhanh/SP0009.png', '8938505970009', 0, '2026-11-01'),
('SP0010', N'Bếp điện từ Philips 2100 W', N'Gia dụng', N'Philips', 1790000, 1250000, N'2100 W; mặt kính; điều khiển cảm ứng', N'Trung Quốc', N'Đang bán', 24, 30, N'resource/hinhanh/SP0010.png', '8938505970010', 0, '2026-11-15'),
('SP0011', N'Smart TV Samsung 4K 43 inch', N'Tivi', N'Samsung', 8490000, 6700000, N'43 inch; 4K; Tizen OS; Bluetooth', N'Việt Nam', N'Đang bán', 24, 30, N'resource/hinhanh/SP0011.jpg', '8938505970011', 1, '2026-10-17'),
('SP0012', N'Tủ lạnh Panasonic 234 lít', N'Tủ lạnh', N'Panasonic', 6990000, 5400000, N'234 lít; Inverter; kháng khuẩn', N'Việt Nam', N'Đang bán', 24, 30, N'resource/hinhanh/SP0012.png', '8938505970012', 1, '2026-11-05'),
('SP0013', N'Máy giặt LG 9 kg', N'Máy giặt', N'LG', 8990000, 7100000, N'9 kg; cửa trước; giặt hơi nước', N'Việt Nam', N'Đang bán', 24, 30, N'resource/hinhanh/SP0013.png', '8938505970013', 1, '2026-11-15'),
('SP0014', N'Ấm siêu tốc Sunhouse 1.8 lít', N'Gia dụng', N'Sunhouse', 390000, 250000, N'1.8 lít; inox; tự ngắt khi sôi', N'Việt Nam', N'Đang bán', 12, 3, N'resource/hinhanh/SP0014.jpg', '8938505970014', 0, '2026-09-15'),
('SP0015', N'Máy sấy tóc Panasonic 1600 W', N'Gia dụng', N'Panasonic', 490000, 320000, N'1600 W; gấp gọn; 3 chế độ sấy', N'Thái Lan', N'Đang bán', 12, 3, N'resource/hinhanh/SP0015.jpg', '8938505970015', 0, '2026-10-17'),
('SP0016', N'Bàn ủi hơi nước Philips 2000 W', N'Gia dụng', N'Philips', 990000, 700000, N'2000 W; chống dính; phun hơi liên tục', N'Trung Quốc', N'Đang bán', 24, 30, N'resource/hinhanh/SP0016.png', '8938505970016', 0, '2026-11-15'),
('SP0017', N'Smart TV QLED Samsung 4K 65 inch QA65Q60D', N'Tivi', N'Samsung', 18990000, 15600000, N'65 inch; QLED 4K; Quantum Processor Lite; Tizen OS; AirSlim', N'Việt Nam', N'Đang bán', 24, 12, N'resource/hinhanh/SP0017.png', '8938505970017', 1, '2026-09-12'),
('SP0018', N'Smart TV OLED LG 4K 55 inch OLED55C4PSA', N'Tivi', N'LG', 27990000, 23200000, N'55 inch; OLED evo 4K; 120Hz; Dolby Vision & Atmos; webOS 24', N'Indonesia', N'Đang bán', 24, 8, N'resource/hinhanh/SP0018.png', '8938505970018', 1, '2026-09-12'),
('SP0019', N'Google TV TCL QLED 4K 55 inch 55C655', N'Tivi', N'TCL', 10490000, 8400000, N'55 inch; QLED Pro 4K; Loa Onkyo; Điều khiển giọng nói tiếng Việt', N'Việt Nam', N'Đang bán', 24, 15, N'resource/hinhanh/SP0019.png', '8938505970019', 1, '2026-11-12'),
('SP0020', N'Android TV Casper Full HD 43 inch 43FGK610', N'Tivi', N'Casper', 5490000, 4300000, N'43 inch; Full HD; HDR10; Dolby Digital Plus; Google Assistant', N'Thái Lan', N'Đang bán', 24, 14, N'resource/hinhanh/SP0020.png', '8938505970020', 1, '2026-10-05'),
('SP0021', N'Tủ lạnh Samsung Inverter Side by Side 655 lít RS62R5001B4', N'Tủ lạnh', N'Samsung', 16490000, 13400000, N'655 lít; Side by Side; Digital Inverter; Công nghệ SpaceMax', N'Trung Quốc', N'Đang bán', 24, 9, N'resource/hinhanh/SP0021.png', '8938505970021', 1, '2026-09-12'),
('SP0022', N'Tủ lạnh Toshiba Inverter 409 lít GR-RT535WEA-PMV', N'Tủ lạnh', N'Toshiba', 11490000, 9300000, N'409 lít; Origin Inverter; Lấy nước ngoài; Khử mùi PureBio', N'Thái Lan', N'Đang bán', 24, 10, N'resource/hinhanh/SP0022.png', '8938505970022', 1, '2026-11-12'),
('SP0023', N'Tủ lạnh Aqua Inverter 186 lít AQR-T219FA', N'Tủ lạnh', N'Aqua', 4990000, 3950000, N'186 lít; Twin Inverter tiết kiệm điện; Kháng khuẩn Nano Fresh Ag+', N'Việt Nam', N'Đang bán', 24, 16, N'resource/hinhanh/SP0023.png', '8938505970023', 1, '2026-11-12'),
('SP0024', N'Tủ đông Sanaky Inverter 280 lít VH-4099W3', N'Tủ lạnh', N'Sanaky', 7890000, 6350000, N'280 lít; 1 ngăn đông 1 ngăn mát; Dàn lạnh đồng nguyên chất; Inverter', N'Việt Nam', N'Đang bán', 24, 8, N'resource/hinhanh/SP0024.png', '8938505970024', 1, '2026-09-12'),
('SP0025', N'Máy giặt sấy Electrolux Inverter giặt 10 kg - sấy 7 kg EWW1024P5WB', N'Máy giặt', N'Electrolux', 14490000, 11800000, N'Giặt 10 kg - Sấy 7 kg; EcoInverter; Giặt hơi nước HygienicCare', N'Thái Lan', N'Đang bán', 24, 10, N'resource/hinhanh/SP0025.png', '8938505970025', 1, '2026-09-12'),
('SP0026', N'Máy giặt cửa trên Aqua 9 kg AQW-S90CT', N'Máy giặt', N'Aqua', 4690000, 3700000, N'9 kg; Lồng đứng; Mâm giặt kháng khuẩn ABT; Vắt cực khô', N'Việt Nam', N'Đang bán', 24, 15, N'resource/hinhanh/SP0026.png', '8938505970026', 1, '2026-11-12'),
('SP0027', N'Máy sấy bơm nhiệt Samsung Heatpump 9 kg DV90TA240AE', N'Máy giặt', N'Samsung', 14990000, 12100000, N'9 kg; Sấy bơm nhiệt Heatpump tiết kiệm 50% điện; Cảm biến OptimalDry', N'Trung Quốc', N'Đang bán', 24, 7, N'resource/hinhanh/SP0027.png', '8938505970027', 1, '2026-09-12'),
('SP0028', N'Máy giặt Toshiba Inverter 9.5 kg TW-BK105S3V', N'Máy giặt', N'Toshiba', 7490000, 5950000, N'9.5 kg; Cửa trước; GreatWaves siêu sóng; Origin Inverter', N'Thái Lan', N'Đang bán', 24, 12, N'resource/hinhanh/SP0028.png', '8938505970028', 1, '2026-11-12'),
('SP0029', N'Điều hòa Daikin Inverter 1.5 HP ATKF35YVMV', N'Điều hòa', N'Daikin', 13990000, 11400000, N'1.5 HP (12.000 BTU); Inverter; Lọc khí Streamer & phin Enzyme Blue', N'Việt Nam', N'Đang bán', 12, 12, N'resource/hinhanh/SP0029.png', '8938505970029', 1, '2026-11-12'),
('SP0030', N'Điều hòa Casper Inverter 1 HP TC-09IS35', N'Điều hòa', N'Casper', 6290000, 4950000, N'1 HP (9.000 BTU); i-Saving Inverter; Làm lạnh nhanh Turbo 30 giây', N'Thái Lan', N'Đang bán', 36, 18, N'resource/hinhanh/SP0030.png', '8938505970030', 1, '2026-11-12'),
('SP0031', N'Điều hòa LG Inverter 2 HP V18WIN1', N'Điều hòa', N'LG', 15490000, 12600000, N'2 HP (18.000 BTU); Dual Inverter; Màng lọc bụi mịn PM2.5; Wi-Fi', N'Thái Lan', N'Đang bán', 24, 8, N'resource/hinhanh/SP0031.png', '8938505970031', 1, '2026-09-12'),
('SP0032', N'Điều hòa Gree Inverter 1 HP CHARM9CI', N'Điều hòa', N'Gree', 7690000, 6100000, N'1 HP (9.000 BTU); Real Inverter; Cảm biến nhiệt độ I Feel; Cold Plasma', N'Trung Quốc', N'Đang bán', 36, 10, N'resource/hinhanh/SP0032.png', '8938505970032', 1, '2026-09-12'),
('SP0033', N'Điện thoại iPhone 16 Pro Max 256GB VN/A', N'Điện thoại', N'Apple', 33990000, 29800000, N'6.9 inch Super Retina XDR; Chip A18 Pro; Camera 48MP 5x; Titan tự nhiên', N'Trung Quốc', N'Đang bán', 12, 12, N'resource/hinhanh/SP0033.png', '8938505970033', 1, '2026-11-12'),
('SP0034', N'Điện thoại iPhone 15 128GB VN/A', N'Điện thoại', N'Apple', 19490000, 16800000, N'6.1 inch OLED Dynamic Island; Chip A16 Bionic; Camera 48MP; USB-C', N'Trung Quốc', N'Đang bán', 12, 14, N'resource/hinhanh/SP0034.png', '8938505970034', 1, '2026-11-12'),
('SP0035', N'Điện thoại Samsung Galaxy S24 Ultra 5G 12GB/256GB', N'Điện thoại', N'Samsung', 27990000, 23800000, N'6.8 inch Dynamic AMOLED 2X; Snapdragon 8 Gen 3; Galaxy AI; Bút S-Pen', N'Việt Nam', N'Đang bán', 12, 10, N'resource/hinhanh/SP0035.png', '8938505970035', 1, '2026-11-12'),
('SP0036', N'Điện thoại Samsung Galaxy A55 5G 8GB/128GB', N'Điện thoại', N'Samsung', 9490000, 7750000, N'6.6 inch Super AMOLED 120Hz; Exynos 1480; Kháng nước IP67; Viền kim loại', N'Việt Nam', N'Đang bán', 12, 16, N'resource/hinhanh/SP0036.png', '8938505970036', 1, '2026-11-12'),
('SP0037', N'Điện thoại Xiaomi Redmi Note 13 Pro 8GB/256GB', N'Điện thoại', N'Xiaomi', 6890000, 5450000, N'6.67 inch AMOLED 120Hz; Camera 200MP OIS; Sạc nhanh 67W; Pin 5000mAh', N'Trung Quốc', N'Đang bán', 18, 18, N'resource/hinhanh/SP0037.png', '8938505970037', 1, '2026-11-12'),
('SP0038', N'Điện thoại OPPO Reno12 5G 12GB/256GB', N'Điện thoại', N'OPPO', 11990000, 9650000, N'6.7 inch AMOLED cong 3D 120Hz; Nhiếp ảnh AI; Sạc siêu nhanh SuperVOOC 80W', N'Trung Quốc', N'Đang bán', 12, 12, N'resource/hinhanh/SP0038.png', '8938505970038', 1, '2026-09-12'),
('SP0039', N'Laptop Apple MacBook Air 13 inch M3 16GB/256GB', N'Laptop', N'Apple', 27490000, 23900000, N'13.6 inch Liquid Retina; Chip Apple M3 8 nhân; RAM 16GB; SSD 256GB; 1.24 kg', N'Trung Quốc', N'Đang bán', 12, 8, N'resource/hinhanh/SP0039.png', '8938505970039', 1, '2026-11-12'),
('SP0040', N'Laptop Asus Vivobook 15 X1504VA i5-1335U/16GB/512GB', N'Laptop', N'Asus', 14990000, 12400000, N'15.6 inch FHD; Intel Core i5-1335U; RAM 16GB; SSD 512GB; Bản lề mở 180 độ', N'Trung Quốc', N'Đang bán', 24, 11, N'resource/hinhanh/SP0040.png', '8938505970040', 1, '2026-11-12'),
('SP0041', N'Laptop Dell Inspiron 15 3520 i5-1235U/16GB/512GB', N'Laptop', N'Dell', 15490000, 12900000, N'15.6 inch FHD 120Hz; Intel Core i5-1235U; RAM 16GB; SSD 512GB; Win 11 + Office', N'Trung Quốc', N'Đang bán', 12, 10, N'resource/hinhanh/SP0041.png', '8938505970041', 1, '2026-11-12'),
('SP0042', N'Laptop HP Pavilion 15 eg3093TU i5-1335U/16GB/512GB', N'Laptop', N'HP', 16990000, 14100000, N'15.6 inch FHD IPS; Intel Core i5-1335U; Vỏ kim loại bạc; Âm thanh B&O', N'Trung Quốc', N'Đang bán', 12, 9, N'resource/hinhanh/SP0042.png', '8938505970042', 1, '2026-09-12'),
('SP0043', N'Laptop Gaming Acer Nitro V ANV15 i5-13420H/16GB/512GB/RTX4050', N'Laptop', N'Acer', 22990000, 19200000, N'15.6 inch FHD 144Hz; Core i5-13420H; RTX 4050 6GB; Tản nhiệt 2 quạt', N'Trung Quốc', N'Đang bán', 12, 7, N'resource/hinhanh/SP0043.png', '8938505970043', 1, '2026-09-12'),
('SP0044', N'Máy tính bảng iPad Gen 10 WiFi 64GB', N'Máy tính bảng', N'Apple', 9490000, 7950000, N'10.9 inch Liquid Retina; Chip A14 Bionic; USB-C; Camera ngang 12MP', N'Trung Quốc', N'Đang bán', 12, 10, N'resource/hinhanh/SP0044.png', '8938505970044', 1, '2026-11-12'),
('SP0045', N'Máy tính bảng Samsung Galaxy Tab A9+ WiFi 4GB/64GB', N'Máy tính bảng', N'Samsung', 5490000, 4350000, N'11 inch 90Hz; Snapdragon 695; 4 loa Dolby Atmos; Samsung DeX', N'Việt Nam', N'Đang bán', 12, 12, N'resource/hinhanh/SP0045.png', '8938505970045', 1, '2026-11-12'),
('SP0046', N'Máy tính bảng Xiaomi Pad 6 WiFi 8GB/256GB', N'Máy tính bảng', N'Xiaomi', 8490000, 6850000, N'11 inch WQHD+ 144Hz; Snapdragon 870; Pin 8840mAh sạc nhanh 33W', N'Trung Quốc', N'Đang bán', 18, 9, N'resource/hinhanh/SP0046.png', '8938505970046', 1, '2026-09-12'),
('SP0047', N'Máy lọc nước RO Karofi KAQ-U05 Pro 10 lõi', N'Lọc nước & Bình tắm', N'Karofi', 5990000, 4500000, N'10 lõi Smax; Màng RO Mỹ 100 GPD; Công suất 20 lít/giờ; Tủ kính tràn viền', N'Việt Nam', N'Đang bán', 36, 12, N'resource/hinhanh/SP0047.png', '8938505970047', 1, '2026-11-12'),
('SP0048', N'Máy lọc nước RO nóng nguội lạnh Kangaroo KG10A3 10 lõi', N'Lọc nước & Bình tắm', N'Kangaroo', 7490000, 5750000, N'10 lõi lọc tạo nước Hydrogen; 2 vòi 3 chế độ Nóng - Nguội - Lạnh', N'Việt Nam', N'Đang bán', 24, 10, N'resource/hinhanh/SP0048.png', '8938505970048', 1, '2026-09-12'),
('SP0049', N'Máy nước nóng trực tiếp Ariston Aures Premium 4.5P 4500W', N'Lọc nước & Bình tắm', N'Ariston', 3390000, 2550000, N'4500 W; Có bơm trợ lực êm; Cầu dao chống giật ELCB lưỡng cực; Vỏ IP25', N'Việt Nam', N'Đang bán', 24, 11, N'resource/hinhanh/SP0049.png', '8938505970049', 1, '2026-11-12'),
('SP0050', N'Máy nước nóng gián tiếp Ferroli QQ EVO 20 lít 2500W', N'Lọc nước & Bình tắm', N'Ferroli', 2790000, 2050000, N'Bình chứa 20 lít tráng men Titan; 2500 W; Thanh nhiệt tráng bạc kháng khuẩn', N'Việt Nam', N'Đang bán', 24, 9, N'resource/hinhanh/SP0050.png', '8938505970050', 1, '2026-09-12'),
('SP0051', N'Nồi chiên không dầu Philips HD9280/90 6.2 lít', N'Gia dụng', N'Philips', 3290000, 2450000, N'6.2 lít (1.2 kg thực phẩm); 2000 W; Công nghệ Rapid Air; Kết nối NutriU Wi-Fi', N'Trung Quốc', N'Đang bán', 24, 22, N'resource/hinhanh/SP0051.png', '8938505970051', 0, '2026-11-12'),
('SP0052', N'Nồi chiên không dầu Sunhouse SHD4026 6 lít', N'Gia dụng', N'Sunhouse', 1690000, 1180000, N'6 lít; 1750 W; Vỏ inox chống bám bẩn; Giỏ chiên chống dính Whitford', N'Trung Quốc', N'Đang bán', 12, 25, N'resource/hinhanh/SP0052.png', '8938505970052', 0, '2026-11-12'),
('SP0053', N'Nồi áp suất điện đa năng Bluestone PCB-5629 5 lít', N'Gia dụng', N'Bluestone', 1890000, 1350000, N'5 lít; 900 W; Lòng nồi hợp kim nhôm dày 2mm; Van xả áp tự động an toàn', N'Trung Quốc', N'Đang bán', 24, 18, N'resource/hinhanh/SP0053.png', '8938505970053', 0, '2026-09-12'),
('SP0054', N'Máy xay sinh tố đa năng Panasonic MX-MG53C1CRA 1.5 lít', N'Gia dụng', N'Panasonic', 1590000, 1150000, N'Cối thủy tinh 1.5 lít + cối xay thịt + cối xay hạt; Lưỡi dao răng cưa 4 cánh', N'Trung Quốc', N'Đang bán', 12, 20, N'resource/hinhanh/SP0054.png', '8938505970054', 0, '2026-11-12'),
('SP0055', N'Máy ép chậm Kangaroo KG200SJ 200W', N'Gia dụng', N'Kangaroo', 2190000, 1580000, N'200 W; Ống tiếp nguyên liệu lớn 78mm; Giữ trọn 95% vitamin; Chế độ làm kem', N'Trung Quốc', N'Đang bán', 12, 16, N'resource/hinhanh/SP0055.png', '8938505970055', 0, '2026-09-12'),
('SP0056', N'Lò nướng thùng Sanaky VH-3599S2D 35 lít', N'Gia dụng', N'Sanaky', 1550000, 1100000, N'35 lít; 1600 W; Xiên quay nướng gà nguyên con; Quạt đối lưu nhiệt đều', N'Trung Quốc', N'Đang bán', 24, 15, N'resource/hinhanh/SP0056.png', '8938505970056', 0, '2026-09-12'),
('SP0057', N'Bếp hồng ngoại đơn Midea MIR-T2015DC 2000W', N'Gia dụng', N'Midea', 890000, 620000, N'2000 W; Không kén nồi; Mặt kính Ceramic chịu nhiệt; Bảng cảm ứng tiếng Việt', N'Trung Quốc', N'Đang bán', 12, 24, N'resource/hinhanh/SP0057.png', '8938505970057', 0, '2026-11-12'),
('SP0058', N'Máy rửa chén độc lập Hafele HDW-F60G 15 bộ', N'Gia dụng', N'Hafele', 13990000, 11100000, N'15 bộ châu Âu; 8 chương trình rửa; Sấy khô tăng cường; Tiết kiệm nước 9.8L', N'Thổ Nhĩ Kỳ', N'Đang bán', 24, 6, N'resource/hinhanh/SP0058.png', '8938505970058', 1, '2026-09-12'),
('SP0059', N'Robot hút bụi lau nhà Xiaomi Robot Vacuum X20+', N'Gia dụng', N'Xiaomi', 11490000, 9100000, N'Lực hút 6000 Pa; Trạm sạc tự giặt & sấy giẻ + tự đổ rác; Điều hướng LDS Laser', N'Trung Quốc', N'Đang bán', 12, 9, N'resource/hinhanh/SP0059.png', '8938505970059', 1, '2026-11-12'),
('SP0060', N'Loa thanh Soundbar Samsung HW-B550 2.1 kênh 410W', N'Âm thanh', N'Samsung', 3690000, 2750000, N'Tổng công suất 410 W; Kèm loa Subwoofer không dây; DTS Virtual:X; Bass Boost', N'Việt Nam', N'Đang bán', 12, 10, N'resource/hinhanh/SP0060.png', '8938505970060', 1, '2026-11-12'),
('SP0061', N'Loa kéo Karaoke Dalton TS-12G400X 400W kèm 2 Micro', N'Âm thanh', N'Dalton', 5890000, 4450000, N'400 W; Bass 3 tấc (30 cm); Bình ắc-quy hát 4-6 giờ; Tặng kèm 2 micro UHF kim loại', N'Việt Nam', N'Đang bán', 12, 8, N'resource/hinhanh/SP0061.png', '8938505970061', 1, '2026-09-12'),
('SP0062', N'Loa Bluetooth chống nước JBL Charge 5 40W', N'Âm thanh', N'JBL', 3990000, 3050000, N'40 W JBL Original Pro Sound; Pin 20 giờ; Kháng nước bụi IP67; Sạc ngược thiết bị', N'Trung Quốc', N'Đang bán', 12, 15, N'resource/hinhanh/SP0062.png', '8938505970062', 0, '2026-11-12'),
('SP0063', N'Tai nghe Bluetooth Apple AirPods 4 chống ồn chủ động', N'Âm thanh', N'Apple', 4790000, 3890000, N'Chip Apple H2; Chống ồn chủ động ANC; Âm thanh không gian; Hộp sạc USB-C', N'Việt Nam', N'Đang bán', 12, 12, N'resource/hinhanh/SP0063.png', '8938505970063', 1, '2026-11-12'),
('SP0064', N'Chuột không dây Silent Logitech M331', N'Phụ kiện số', N'Logitech', 390000, 260000, N'Click giảm ồn 90%; Độ phân giải 1000 DPI; Đầu thu USB Unifying; Pin dùng 18 tháng', N'Trung Quốc', N'Đang bán', 12, 35, N'resource/hinhanh/SP0064.png', '8938505970064', 0, '2026-11-12'),
('SP0065', N'Pin sạc dự phòng Anker PowerCore 10000mAh 22.5W A1257', N'Phụ kiện số', N'Anker', 650000, 450000, N'10.000 mAh; Sạc nhanh PowerIQ 22.5W & PD 20W; Màn hình LED phần trăm pin', N'Trung Quốc', N'Đang bán', 18, 30, N'resource/hinhanh/SP0065.png', '8938505970065', 0, '2026-11-12'),
('SP0066', N'Camera IP WiFi trong nhà xoay 360 độ Imou Ranger 2 2MP', N'Phụ kiện số', N'Imou', 550000, 380000, N'Full HD 1080P; Xoay ngang 355 độ; Phát hiện con người AI; Đàm thoại 2 chiều', N'Trung Quốc', N'Đang bán', 24, 28, N'resource/hinhanh/SP0066.png', '8938505970066', 0, '2026-11-12'),
('SP0067', N'Điện thoại Samsung Galaxy S24+ 5G 12GB/256GB', N'Điện thoại', N'Samsung', 21990000, 18500000, N'6.7 inch Dynamic AMOLED 2X 120Hz; Exynos 2400; Galaxy AI; Pin 4900mAh sạc 45W', N'Việt Nam', N'Đang bán', 12, 10, N'resource/hinhanh/SP0067.png', '8938505970067', 1, '2026-11-12'),
('SP0068', N'Điện thoại Xiaomi 14 5G 12GB/256GB Leica', N'Điện thoại', N'Xiaomi', 20990000, 17600000, N'6.36 inch AMOLED 120Hz; Snapdragon 8 Gen 3; Camera Leica 50MP; Sạc nhanh 90W', N'Trung Quốc', N'Đang bán', 24, 9, N'resource/hinhanh/SP0068.png', '8938505970068', 1, '2026-11-12'),
('SP0069', N'Điện thoại iPhone 16 128GB VN/A', N'Điện thoại', N'Apple', 22990000, 19800000, N'6.1 inch Super Retina XDR; Chip Apple A18; Camera Fusion 48MP; Nút Camera Control', N'Trung Quốc', N'Đang bán', 12, 11, N'resource/hinhanh/SP0069.png', '8938505970069', 1, '2026-11-12'),
('SP0070', N'Điện thoại OPPO Find X8 5G 16GB/512GB', N'Điện thoại', N'OPPO', 22490000, 18900000, N'6.59 inch AMOLED 120Hz; Dimensity 9400; Camera Hasselblad 50MP; Pin 5630mAh sạc 80W', N'Trung Quốc', N'Đang bán', 18, 8, N'resource/hinhanh/SP0070.png', '8938505970070', 1, '2026-11-12');

-- 7. ChuongTrinhKhuyenMai
CREATE TABLE ChuongTrinhKhuyenMai (
    MaKhuyenMai VARCHAR(9) NOT NULL PRIMARY KEY,
    TenChuongTrinh NVARCHAR(100) NOT NULL,
    GiaTriGiam FLOAT(53) NOT NULL,
    NgayBatDau DATE NOT NULL,
    NgayKetThuc DATE NOT NULL,
    TrangThai NVARCHAR(20) NOT NULL DEFAULT N'Đang áp dụng',
    MucTieu NVARCHAR(150) NOT NULL DEFAULT N'Giải phóng hàng tồn kho',
    LoaiKhuyenMai VARCHAR(20) NOT NULL DEFAULT 'GIAM_PHAN_TRAM',
    DonToiThieu FLOAT(53) NOT NULL DEFAULT 0,
    GiamToiDa FLOAT(53) NULL,
    MaSanPhamTang VARCHAR(6) NULL FOREIGN KEY REFERENCES SanPham(MaSanPham),
    SoLuongTang INT NOT NULL DEFAULT 0
);

INSERT INTO ChuongTrinhKhuyenMai (
    MaKhuyenMai, TenChuongTrinh, GiaTriGiam, NgayBatDau, NgayKetThuc, TrangThai, MucTieu, LoaiKhuyenMai, DonToiThieu, GiamToiDa, MaSanPhamTang, SoLuongTang
)
VALUES
('KM2026001', N'Ưu đãi điện máy 10%', 10, '2026-09-20', '2027-12-31', N'Đang áp dụng', N'Giải phóng hàng tồn kho tivi, điều hòa lâu ngày', 'GIAM_PHAN_TRAM', 10000000, 15000000, NULL, 0),
('KM2026002', N'Tiết kiệm gia dụng 5%', 5, '2026-09-20', '2027-12-31', N'Đang áp dụng', N'Kích cầu mua sắm máy giặt và gia dụng', 'GIAM_PHAN_TRAM', 0, 2000000, NULL, 0),
('KM2026003', N'Chương trình đã kết thúc', 15, '2026-08-21', '2026-09-10', N'Hết hạn', N'Giải phóng hàng tồn kho đầu mùa', 'GIAM_PHAN_TRAM', 0, NULL, NULL, 0),
('KM2026004', N'Ưu đãi tạm ngưng', 8, '2026-10-10', '2026-10-30', N'Tạm ngưng', N'Giải phóng hàng tồn kho', 'GIAM_PHAN_TRAM', 0, NULL, NULL, 0),
('KM2026005', N'Giảm trực tiếp 500K đơn từ 5 triệu', 500000, '2026-10-01', '2027-12-31', N'Đang áp dụng', N'Tăng giá trị đơn hàng tủ lạnh và máy giặt', 'GIAM_TIEN', 5000000, 500000, NULL, 0),
('KM2026006', N'Mua điện máy lớn tặng Bàn ủi Philips', 0, '2026-10-01', '2027-12-31', N'Đang áp dụng', N'Giải phóng hàng tồn kho kèm quà tặng gia dụng', 'MUA_TANG', 8000000, NULL, 'SP0016', 1),
('KM2026007', N'Tuần lễ Điện thoại & Laptop giảm 8%', 8, '2026-10-15', '2027-12-31', N'Đang áp dụng', N'Kích cầu mua sắm Điện thoại, Laptop và Máy tính bảng', 'GIAM_PHAN_TRAM', 6000000, 3000000, NULL, 0),
('KM2026008', N'Mua Laptop hoặc Điện thoại tặng Chuột Logitech', 0, '2026-10-15', '2027-12-31', N'Đang áp dụng', N'Tăng giá trị đơn hàng công nghệ kèm quà phụ kiện số', 'MUA_TANG', 10000000, NULL, 'SP0064', 1);

-- 8. HoaDon
CREATE TABLE HoaDon (
    NgayThanhToan datetime2(0) NULL,
    SoTienDaThu DECIMAL(19,2) NULL CONSTRAINT CK_HoaDon_SoTienDaThu
        CHECK (SoTienDaThu >= 0 AND SoTienDaThu % 1000 = 0),
    MaHoaDon VARCHAR(17) NOT NULL PRIMARY KEY,
    MaKhachHang VARCHAR(10) NULL FOREIGN KEY REFERENCES KhachHang(MaKhachHang),
    MaNhanVien VARCHAR(5) NOT NULL FOREIGN KEY REFERENCES NhanVien(MaNhanVien),
    NgayLap DATETIME2(0) NOT NULL DEFAULT SYSDATETIME(),
    HinhThucThanhToan NVARCHAR(30) NULL,
    TrangThaiThanhToan NVARCHAR(20) NOT NULL DEFAULT N'Chưa thanh toán',
    ThueSuatVAT FLOAT(53) NOT NULL DEFAULT 0.10,
    MaPhanCong VARCHAR(20) NOT NULL,
    DiemSuDung INT NOT NULL DEFAULT 0,
    MaKhuyenMai VARCHAR(9) NULL FOREIGN KEY REFERENCES ChuongTrinhKhuyenMai(MaKhuyenMai),
    SoTienGiamKM FLOAT(53) NOT NULL DEFAULT 0,
    CONSTRAINT FK_HoaDon_PhanCong FOREIGN KEY(MaPhanCong,MaNhanVien) REFERENCES PhanCongCa(MaPhanCong,MaNhanVien)
);

INSERT INTO HoaDon (
    MaHoaDon, MaKhachHang, MaNhanVien, NgayLap, HinhThucThanhToan, TrangThaiThanhToan, ThueSuatVAT, MaPhanCong, DiemSuDung, MaKhuyenMai, SoTienGiamKM
)
VALUES
('HD20261018CA01001', 'KH20260001', 'NV001', '2026-10-18T10:00:00', N'Tiền mặt', N'Đã thanh toán', 0.10, 'PC202610180001', 0, 'KM2026001', 11992000),
('HD20261019CA01001', 'KH20260001', 'NV001', '2026-10-19T10:00:00', N'Chuyển khoản QR', N'Đã thanh toán', 0.10, 'PC202610190001', 10, 'KM2026002', 599500),
('HD20261019CA01002', 'KH20260002', 'NV002', '2026-10-19T10:00:00', N'Tiền mặt', N'Đã thanh toán', 0.10, 'PC202610190002', 0, NULL, 0),
('HD20261020CA02001', 'KH20260003', 'NV001', '2026-10-20T12:10:00', NULL, N'Đã hủy', 0.10, 'PC202610200001', 0, NULL, 0),
('HD20261019CA01003', NULL, 'NV001', '2026-10-19T11:00:00', NULL, N'Đã hủy', 0.10, 'PC202610190001', 0, NULL, 0),
('HD20261118CA01001', 'KH20260004', 'NV001', '2026-11-18T10:15:00', N'Chuyển khoản QR', N'Đã thanh toán', 0.10, 'PC202611180001', 0, 'KM2026005', 500000),
('HD20261125CA02001', 'KH20260005', 'NV002', '2026-11-25T15:20:00', N'Chuyển khoản QR', N'Đã thanh toán', 0.10, 'PC202611250001', 0, 'KM2026007', 3000000);

-- 9. ChiTietHoaDon
UPDATE h SET NgayThanhToan=CASE WHEN CAST(h.NgayLap AS date)=ca.Ngay THEN h.NgayLap ELSE CAST(ca.Ngay AS datetime2) END
FROM dbo.HoaDon h JOIN dbo.PhanCongCa ca ON ca.MaPhanCong=h.MaPhanCong WHERE h.TrangThaiThanhToan=N'Đã thanh toán';

CREATE TABLE ChiTietHoaDon (
    MaHoaDon VARCHAR(17) NOT NULL FOREIGN KEY REFERENCES HoaDon(MaHoaDon),
    MaSanPham VARCHAR(6) NOT NULL FOREIGN KEY REFERENCES SanPham(MaSanPham),
    SoLuong INT NOT NULL,
    DonGia FLOAT(53) NOT NULL,
    GiaVonLucBan DECIMAL(19,2) NULL,
    LaQuaTang BIT NOT NULL DEFAULT 0,
    DanhSachSerial NVARCHAR(MAX) NULL,
    PRIMARY KEY (MaHoaDon, MaSanPham, LaQuaTang)
);

INSERT INTO ChiTietHoaDon (
    MaHoaDon, MaSanPham, SoLuong, DonGia, LaQuaTang, DanhSachSerial
)
VALUES
('HD20261018CA01001', 'SP0001', 8, 14990000, 0, 'SN-SP0001-0001;SN-SP0001-0002;SN-SP0001-0003;SN-SP0001-0004;SN-SP0001-0005;SN-SP0001-0006;SN-SP0001-0007;SN-SP0001-0008'),
('HD20261018CA01001', 'SP0002', 3, 8990000, 0, 'SN-SP0002-0001;SN-SP0002-0002;SN-SP0002-0003'),
('HD20261019CA01001', 'SP0003', 1, 11990000, 0, 'SN-SP0003-0001'),
('HD20261019CA01002', 'SP0008', 2, 590000, 0, NULL),
('HD20261020CA02001', 'SP0005', 1, 1190000, 0, NULL),
('HD20261019CA01003', 'SP0007', 1, 2290000, 0, NULL),
('HD20261118CA01001', 'SP0017', 1, 18990000, 0, 'SN-SP0017-0001'),
('HD20261118CA01001', 'SP0022', 1, 11490000, 0, 'SN-SP0022-0001'),
('HD20261125CA02001', 'SP0033', 2, 33990000, 0, 'SN-SP0033-0001;SN-SP0033-0002'),
('HD20261118CA01001', 'SP0034', 1, 19490000, 0, 'SN-SP0034-0001'),
('HD20261125CA02001', 'SP0035', 1, 27990000, 0, 'SN-SP0035-0001'),
('HD20261125CA02001', 'SP0039', 1, 27490000, 0, 'SN-SP0039-0001'),
('HD20261118CA01001', 'SP0051', 3, 3290000, 0, NULL),
('HD20261125CA02001', 'SP0063', 2, 4790000, 0, 'SN-SP0063-0001;SN-SP0063-0002'),
('HD20261125CA02001', 'SP0064', 5, 390000, 0, NULL),
('HD20261118CA01001', 'SP0065', 4, 650000, 0, NULL);

-- Lưu số thu đã làm tròn cho các hóa đơn thanh toán trong bộ dữ liệu demo.
UPDATE h SET SoTienDaThu = ROUND((d.TienHang - h.SoTienGiamKM - h.DiemSuDung * 1000.0)
                                * (1 + h.ThueSuatVAT), -3)
FROM dbo.HoaDon h
CROSS APPLY (
    SELECT SUM(SoLuong * DonGia) AS TienHang
    FROM dbo.ChiTietHoaDon WHERE MaHoaDon = h.MaHoaDon AND LaQuaTang=0
) d
WHERE h.TrangThaiThanhToan=N'Đã thanh toán';

-- 10. PhieuNhapHang
CREATE TABLE PhieuNhapHang (
    MaPhieuNhap VARCHAR(20) NOT NULL PRIMARY KEY,
    NgayLap DATETIME2(0) NOT NULL DEFAULT SYSDATETIME(),
    SoChungTu NVARCHAR(50) NULL,
    NhaCungCap NVARCHAR(150) NOT NULL,
    NguoiGiao NVARCHAR(100) NULL,
    MaNhanVienLap VARCHAR(5) NOT NULL FOREIGN KEY REFERENCES NhanVien(MaNhanVien),
    MaQuanLyDuyet VARCHAR(5) NULL FOREIGN KEY REFERENCES NhanVien(MaNhanVien),
    TrangThai NVARCHAR(20) NOT NULL DEFAULT N'Chờ duyệt',
    NgayDuyet DATETIME2(0) NULL,
    LyDoTuChoi NVARCHAR(255) NULL
);

INSERT INTO PhieuNhapHang (
    MaPhieuNhap, NgayLap, SoChungTu, NhaCungCap, NguoiGiao, MaNhanVienLap, MaQuanLyDuyet, TrangThai, NgayDuyet, LyDoTuChoi
)
VALUES
('PN202600001', '2026-10-17T09:00:00', 'CT-001', N'Nhà phân phối Minh Phát', N'Nguyễn Tài', 'NV002', 'QL001', N'Đã nhập', '2026-10-17T10:00:00', NULL),
('PN202600002', '2026-10-20T12:10:00', 'CT-002', N'Nhà phân phối An Khang', N'Trần Long', 'NV001', NULL, N'Chờ duyệt', NULL, NULL),
('PN202600003', '2026-10-19T09:00:00', 'CT-003', N'Nhà phân phối Minh Phát', N'Nguyễn Tài', 'NV002', 'QL001', N'Từ chối', '2026-10-19T10:00:00', N'Số lượng chứng từ không khớp hàng giao'),
('PN202600004', '2026-09-12T08:30:00', 'CT-004', N'Tổng kho Điện máy Hoàng Gia', N'Lê Quốc Bảo', 'NV001', 'QL001', N'Đã nhập', '2026-09-12T09:30:00', NULL),
('PN202600005', '2026-11-12T08:30:00', 'CT-005', N'Công ty Phân phối Công nghệ Số Việt', N'Trần Minh Khoa', 'NV002', 'QL001', N'Đã nhập', '2026-11-12T09:30:00', NULL);

-- 11. ChiTietPhieuNhapHang
CREATE TABLE ChiTietPhieuNhapHang (
    MaPhieuNhap VARCHAR(20) NOT NULL FOREIGN KEY REFERENCES PhieuNhapHang(MaPhieuNhap),
    MaSanPham VARCHAR(6) NOT NULL FOREIGN KEY REFERENCES SanPham(MaSanPham),
    SoLuong INT NOT NULL,
    DonGiaNhap FLOAT(53) NOT NULL,
    DanhSachSerialTam NVARCHAR(MAX) NULL,
    ThanhTien AS CONVERT(FLOAT(53), ROUND(SoLuong*DonGiaNhap, 2)),
    PRIMARY KEY(MaPhieuNhap,MaSanPham)
);

INSERT INTO ChiTietPhieuNhapHang (
    MaPhieuNhap, MaSanPham, SoLuong, DonGiaNhap, DanhSachSerialTam
)
VALUES
('PN202600001', 'SP0001', 30, 12500000, NULL),
('PN202600001', 'SP0002', 30, 7200000, NULL),
('PN202600001', 'SP0003', 30, 9500000, NULL),
('PN202600001', 'SP0004', 30, 8000000, NULL),
('PN202600001', 'SP0005', 30, 850000, NULL),
('PN202600001', 'SP0006', 30, 1800000, NULL),
('PN202600001', 'SP0007', 30, 1700000, NULL),
('PN202600001', 'SP0008', 30, 400000, NULL),
('PN202600001', 'SP0009', 30, 2200000, NULL),
('PN202600001', 'SP0010', 30, 1250000, NULL),
('PN202600001', 'SP0011', 30, 6700000, NULL),
('PN202600001', 'SP0012', 30, 5400000, NULL),
('PN202600001', 'SP0013', 30, 7100000, NULL),
('PN202600001', 'SP0014', 3, 250000, NULL),
('PN202600001', 'SP0015', 3, 320000, NULL),
('PN202600001', 'SP0016', 30, 700000, NULL),
('PN202600002', 'SP0001', 2, 12500000, 'SN-SP0001-0031;SN-SP0001-0032'),
('PN202600002', 'SP0014', 5, 250000, NULL),
('PN202600003', 'SP0002', 2, 7200000, 'SN-SP0002-0031;SN-SP0002-0032'),
('PN202600004', 'SP0017', 13, 15600000, NULL),
('PN202600004', 'SP0018', 8, 23200000, NULL),
('PN202600005', 'SP0019', 15, 8400000, NULL),
('PN202600004', 'SP0020', 14, 4300000, NULL),
('PN202600004', 'SP0021', 9, 13400000, NULL),
('PN202600005', 'SP0022', 11, 9300000, NULL),
('PN202600005', 'SP0023', 16, 3950000, NULL),
('PN202600004', 'SP0024', 8, 6350000, NULL),
('PN202600004', 'SP0025', 10, 11800000, NULL),
('PN202600005', 'SP0026', 15, 3700000, NULL),
('PN202600004', 'SP0027', 7, 12100000, NULL),
('PN202600005', 'SP0028', 12, 5950000, NULL),
('PN202600005', 'SP0029', 12, 11400000, NULL),
('PN202600005', 'SP0030', 18, 4950000, NULL),
('PN202600004', 'SP0031', 8, 12600000, NULL),
('PN202600004', 'SP0032', 10, 6100000, NULL),
('PN202600005', 'SP0033', 14, 29800000, NULL),
('PN202600005', 'SP0034', 15, 16800000, NULL),
('PN202600005', 'SP0035', 11, 23800000, NULL),
('PN202600005', 'SP0036', 16, 7750000, NULL),
('PN202600005', 'SP0037', 18, 5450000, NULL),
('PN202600004', 'SP0038', 12, 9650000, NULL),
('PN202600005', 'SP0039', 9, 23900000, NULL),
('PN202600005', 'SP0040', 11, 12400000, NULL),
('PN202600005', 'SP0041', 10, 12900000, NULL),
('PN202600004', 'SP0042', 9, 14100000, NULL),
('PN202600004', 'SP0043', 7, 19200000, NULL),
('PN202600005', 'SP0044', 10, 7950000, NULL),
('PN202600005', 'SP0045', 12, 4350000, NULL),
('PN202600004', 'SP0046', 9, 6850000, NULL),
('PN202600005', 'SP0047', 12, 4500000, NULL),
('PN202600004', 'SP0048', 10, 5750000, NULL),
('PN202600005', 'SP0049', 11, 2550000, NULL),
('PN202600004', 'SP0050', 9, 2050000, NULL),
('PN202600005', 'SP0051', 25, 2450000, NULL),
('PN202600005', 'SP0052', 25, 1180000, NULL),
('PN202600004', 'SP0053', 18, 1350000, NULL),
('PN202600005', 'SP0054', 20, 1150000, NULL),
('PN202600004', 'SP0055', 16, 1580000, NULL),
('PN202600004', 'SP0056', 15, 1100000, NULL),
('PN202600005', 'SP0057', 24, 620000, NULL),
('PN202600004', 'SP0058', 6, 11100000, NULL),
('PN202600005', 'SP0059', 9, 9100000, NULL),
('PN202600005', 'SP0060', 10, 2750000, NULL),
('PN202600004', 'SP0061', 8, 4450000, NULL),
('PN202600005', 'SP0062', 15, 3050000, NULL),
('PN202600005', 'SP0063', 14, 3890000, NULL),
('PN202600005', 'SP0064', 40, 260000, NULL),
('PN202600005', 'SP0065', 34, 450000, NULL),
('PN202600005', 'SP0066', 28, 380000, NULL),
('PN202600005', 'SP0067', 10, 18500000, NULL),
('PN202600005', 'SP0068', 9, 17600000, NULL),
('PN202600005', 'SP0069', 11, 19800000, NULL),
('PN202600005', 'SP0070', 8, 18900000, NULL);

-- 12. PhieuDoiTra
CREATE TABLE PhieuDoiTra (
    ChoDoiSoatChi bit NOT NULL DEFAULT 0,
    MaPhieuDoiTra VARCHAR(20) NOT NULL PRIMARY KEY,
    MaHoaDonGoc VARCHAR(17) NOT NULL FOREIGN KEY REFERENCES HoaDon(MaHoaDon),
    MaNhanVienLap VARCHAR(5) NOT NULL FOREIGN KEY REFERENCES NhanVien(MaNhanVien),
    MaQuanLyDuyet VARCHAR(5) NULL FOREIGN KEY REFERENCES NhanVien(MaNhanVien),
    MaPhanCongHoanTien VARCHAR(20) NULL FOREIGN KEY REFERENCES PhanCongCa(MaPhanCong),
    NgayLap DATETIME2(0) NOT NULL DEFAULT SYSDATETIME(),
    LyDo NVARCHAR(255) NOT NULL,
    TrangThai NVARCHAR(20) NOT NULL DEFAULT N'Chờ duyệt',
    NgayDuyet DATETIME2(0) NULL,
    LyDoTuChoi NVARCHAR(255) NULL,
    UNIQUE(MaPhieuDoiTra,MaHoaDonGoc)
);

INSERT INTO PhieuDoiTra (
    MaPhieuDoiTra, MaHoaDonGoc, MaNhanVienLap, MaQuanLyDuyet, MaPhanCongHoanTien, NgayLap, LyDo, TrangThai, NgayDuyet, LyDoTuChoi
)
VALUES
('DT202600001', 'HD20261018CA01001', 'NV001', 'QL001', 'PC202610190001', '2026-10-19T08:00:00', N'Khách trả một sản phẩm', N'Hoàn tất', '2026-10-19T09:00:00', NULL),
('DT202600002', 'HD20261018CA01001', 'NV001', NULL, NULL, '2026-10-20T12:10:00', N'Khách yêu cầu trả hàng', N'Chờ duyệt', NULL, NULL),
('DT202600003', 'HD20261018CA01001', 'NV001', 'QL001', NULL, '2026-10-20T12:10:00', N'Khách thay đổi nhu cầu', N'Đã duyệt', '2026-10-20T12:10:00', NULL),
('DT202600004', 'HD20261018CA01001', 'NV001', 'QL001', NULL, '2026-10-20T12:10:00', N'Yêu cầu không phù hợp', N'Từ chối', '2026-10-20T12:10:00', N'Hàng không đủ điều kiện tiếp nhận');

-- 13. ChiTietDoiTra
CREATE TABLE ChiTietDoiTra (
    MaPhieuDoiTra VARCHAR(20) NOT NULL,
    MaHoaDon VARCHAR(17) NOT NULL,
    MaSanPham VARCHAR(6) NOT NULL,
    SoLuongTra INT NOT NULL,
    TinhTrangHang NVARCHAR(255) NOT NULL,
    LaQuaTang BIT NOT NULL DEFAULT 0,
    LoaiTinhTrang NVARCHAR(20) NOT NULL DEFAULT N'Nguyên vẹn',
    DanhSachSerialTra NVARCHAR(MAX) NULL,
    PRIMARY KEY (MaPhieuDoiTra, MaHoaDon, MaSanPham, LaQuaTang, LoaiTinhTrang),
    CONSTRAINT FK_ChiTietDoiTra_DongGoc FOREIGN KEY (MaHoaDon, MaSanPham, LaQuaTang) REFERENCES ChiTietHoaDon(MaHoaDon, MaSanPham, LaQuaTang),
    CONSTRAINT FK_ChiTietDoiTra_PhieuGoc FOREIGN KEY (MaPhieuDoiTra, MaHoaDon) REFERENCES PhieuDoiTra(MaPhieuDoiTra, MaHoaDonGoc)
);

INSERT INTO ChiTietDoiTra (
    MaPhieuDoiTra, MaHoaDon, MaSanPham, SoLuongTra, TinhTrangHang, LaQuaTang, LoaiTinhTrang, DanhSachSerialTra
)
VALUES
('DT202600001', 'HD20261018CA01001', 'SP0001', 1, N'Đã kiểm tra và tiếp nhận', 0, N'Nguyên vẹn', 'SN-SP0001-0001'),
('DT202600002', 'HD20261018CA01001', 'SP0001', 1, N'Đủ phụ kiện, chờ kiểm tra duyệt', 0, N'Nguyên vẹn', 'SN-SP0001-0002'),
('DT202600003', 'HD20261018CA01001', 'SP0001', 1, N'Đã được quản lý kiểm tra', 0, N'Nguyên vẹn', 'SN-SP0001-0003'),
('DT202600004', 'HD20261018CA01001', 'SP0001', 1, N'Thiếu phụ kiện', 0, N'Lỗi đổi trả', 'SN-SP0001-0004');

-- 14. SanPhamSerial
CREATE TABLE SanPhamSerial (
    SoSerial VARCHAR(40) NOT NULL PRIMARY KEY,
    MaSanPham VARCHAR(6) NOT NULL FOREIGN KEY REFERENCES SanPham(MaSanPham),
    MaPhieuNhap VARCHAR(20) NULL FOREIGN KEY REFERENCES PhieuNhapHang(MaPhieuNhap),
    NgayNhap DATETIME2(0) NOT NULL DEFAULT SYSDATETIME(),
    TrangThai NVARCHAR(25) NOT NULL DEFAULT N'Trong kho',
    MaHoaDonHienTai VARCHAR(17) NULL FOREIGN KEY REFERENCES HoaDon(MaHoaDon)
);

-- SP0001: 30 máy nhập PN202600001 (SN-SP0001-0001 hoàn trả nguyên vẹn từ DT202600001 về kho; 0002..0008 đã bán trên HD20261018CA01001; 0009..0030 trong kho => 23 Trong kho)
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0001-0001', 'SP0001', 'PN202600001', '2026-09-15T09:00:00', N'Trong kho', NULL),
('SN-SP0001-0002', 'SP0001', 'PN202600001', '2026-09-15T09:00:00', N'Đã bán', 'HD20261018CA01001'),
('SN-SP0001-0003', 'SP0001', 'PN202600001', '2026-09-15T09:00:00', N'Đã bán', 'HD20261018CA01001'),
('SN-SP0001-0004', 'SP0001', 'PN202600001', '2026-09-15T09:00:00', N'Đã bán', 'HD20261018CA01001'),
('SN-SP0001-0005', 'SP0001', 'PN202600001', '2026-09-15T09:00:00', N'Đã bán', 'HD20261018CA01001'),
('SN-SP0001-0006', 'SP0001', 'PN202600001', '2026-09-15T09:00:00', N'Đã bán', 'HD20261018CA01001'),
('SN-SP0001-0007', 'SP0001', 'PN202600001', '2026-09-15T09:00:00', N'Đã bán', 'HD20261018CA01001'),
('SN-SP0001-0008', 'SP0001', 'PN202600001', '2026-09-15T09:00:00', N'Đã bán', 'HD20261018CA01001'),
('SN-SP0001-0009', 'SP0001', 'PN202600001', '2026-09-15T09:00:00', N'Trong kho', NULL),
('SN-SP0001-0010', 'SP0001', 'PN202600001', '2026-09-15T09:00:00', N'Trong kho', NULL),
('SN-SP0001-0011', 'SP0001', 'PN202600001', '2026-09-15T09:00:00', N'Trong kho', NULL),
('SN-SP0001-0012', 'SP0001', 'PN202600001', '2026-09-15T09:00:00', N'Trong kho', NULL),
('SN-SP0001-0013', 'SP0001', 'PN202600001', '2026-09-15T09:00:00', N'Trong kho', NULL),
('SN-SP0001-0014', 'SP0001', 'PN202600001', '2026-09-15T09:00:00', N'Trong kho', NULL),
('SN-SP0001-0015', 'SP0001', 'PN202600001', '2026-09-15T09:00:00', N'Trong kho', NULL),
('SN-SP0001-0016', 'SP0001', 'PN202600001', '2026-09-15T09:00:00', N'Trong kho', NULL),
('SN-SP0001-0017', 'SP0001', 'PN202600001', '2026-09-15T09:00:00', N'Trong kho', NULL),
('SN-SP0001-0018', 'SP0001', 'PN202600001', '2026-09-15T09:00:00', N'Trong kho', NULL),
('SN-SP0001-0019', 'SP0001', 'PN202600001', '2026-09-15T09:00:00', N'Trong kho', NULL),
('SN-SP0001-0020', 'SP0001', 'PN202600001', '2026-09-15T09:00:00', N'Trong kho', NULL),
('SN-SP0001-0021', 'SP0001', 'PN202600001', '2026-09-15T09:00:00', N'Trong kho', NULL),
('SN-SP0001-0022', 'SP0001', 'PN202600001', '2026-09-15T09:00:00', N'Trong kho', NULL),
('SN-SP0001-0023', 'SP0001', 'PN202600001', '2026-09-15T09:00:00', N'Trong kho', NULL),
('SN-SP0001-0024', 'SP0001', 'PN202600001', '2026-09-15T09:00:00', N'Trong kho', NULL),
('SN-SP0001-0025', 'SP0001', 'PN202600001', '2026-09-15T09:00:00', N'Trong kho', NULL),
('SN-SP0001-0026', 'SP0001', 'PN202600001', '2026-09-15T09:00:00', N'Trong kho', NULL),
('SN-SP0001-0027', 'SP0001', 'PN202600001', '2026-09-15T09:00:00', N'Trong kho', NULL),
('SN-SP0001-0028', 'SP0001', 'PN202600001', '2026-09-15T09:00:00', N'Trong kho', NULL),
('SN-SP0001-0029', 'SP0001', 'PN202600001', '2026-09-15T09:00:00', N'Trong kho', NULL),
('SN-SP0001-0030', 'SP0001', 'PN202600001', '2026-09-15T09:00:00', N'Trong kho', NULL);

-- SP0002: 30 máy nhập PN202600001 (0001..0003 đã bán trên HD20261018CA01001; 0004..0030 trong kho => 27 Trong kho)
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0002-0001', 'SP0002', 'PN202600001', '2026-09-25T09:00:00', N'Đã bán', 'HD20261018CA01001'),
('SN-SP0002-0002', 'SP0002', 'PN202600001', '2026-09-25T09:00:00', N'Đã bán', 'HD20261018CA01001'),
('SN-SP0002-0003', 'SP0002', 'PN202600001', '2026-09-25T09:00:00', N'Đã bán', 'HD20261018CA01001'),
('SN-SP0002-0004', 'SP0002', 'PN202600001', '2026-09-25T09:00:00', N'Trong kho', NULL),
('SN-SP0002-0005', 'SP0002', 'PN202600001', '2026-09-25T09:00:00', N'Trong kho', NULL),
('SN-SP0002-0006', 'SP0002', 'PN202600001', '2026-09-25T09:00:00', N'Trong kho', NULL),
('SN-SP0002-0007', 'SP0002', 'PN202600001', '2026-09-25T09:00:00', N'Trong kho', NULL),
('SN-SP0002-0008', 'SP0002', 'PN202600001', '2026-09-25T09:00:00', N'Trong kho', NULL),
('SN-SP0002-0009', 'SP0002', 'PN202600001', '2026-09-25T09:00:00', N'Trong kho', NULL),
('SN-SP0002-0010', 'SP0002', 'PN202600001', '2026-09-25T09:00:00', N'Trong kho', NULL),
('SN-SP0002-0011', 'SP0002', 'PN202600001', '2026-09-25T09:00:00', N'Trong kho', NULL),
('SN-SP0002-0012', 'SP0002', 'PN202600001', '2026-09-25T09:00:00', N'Trong kho', NULL),
('SN-SP0002-0013', 'SP0002', 'PN202600001', '2026-09-25T09:00:00', N'Trong kho', NULL),
('SN-SP0002-0014', 'SP0002', 'PN202600001', '2026-09-25T09:00:00', N'Trong kho', NULL),
('SN-SP0002-0015', 'SP0002', 'PN202600001', '2026-09-25T09:00:00', N'Trong kho', NULL),
('SN-SP0002-0016', 'SP0002', 'PN202600001', '2026-09-25T09:00:00', N'Trong kho', NULL),
('SN-SP0002-0017', 'SP0002', 'PN202600001', '2026-09-25T09:00:00', N'Trong kho', NULL),
('SN-SP0002-0018', 'SP0002', 'PN202600001', '2026-09-25T09:00:00', N'Trong kho', NULL),
('SN-SP0002-0019', 'SP0002', 'PN202600001', '2026-09-25T09:00:00', N'Trong kho', NULL),
('SN-SP0002-0020', 'SP0002', 'PN202600001', '2026-09-25T09:00:00', N'Trong kho', NULL),
('SN-SP0002-0021', 'SP0002', 'PN202600001', '2026-09-25T09:00:00', N'Trong kho', NULL),
('SN-SP0002-0022', 'SP0002', 'PN202600001', '2026-09-25T09:00:00', N'Trong kho', NULL),
('SN-SP0002-0023', 'SP0002', 'PN202600001', '2026-09-25T09:00:00', N'Trong kho', NULL),
('SN-SP0002-0024', 'SP0002', 'PN202600001', '2026-09-25T09:00:00', N'Trong kho', NULL),
('SN-SP0002-0025', 'SP0002', 'PN202600001', '2026-09-25T09:00:00', N'Trong kho', NULL),
('SN-SP0002-0026', 'SP0002', 'PN202600001', '2026-09-25T09:00:00', N'Trong kho', NULL),
('SN-SP0002-0027', 'SP0002', 'PN202600001', '2026-09-25T09:00:00', N'Trong kho', NULL),
('SN-SP0002-0028', 'SP0002', 'PN202600001', '2026-09-25T09:00:00', N'Trong kho', NULL),
('SN-SP0002-0029', 'SP0002', 'PN202600001', '2026-09-25T09:00:00', N'Trong kho', NULL),
('SN-SP0002-0030', 'SP0002', 'PN202600001', '2026-09-25T09:00:00', N'Trong kho', NULL);

-- SP0003: 30 máy nhập PN202600001 (0001 đã bán trên HD20261019CA01001; 0002..0030 trong kho => 29 Trong kho)
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0003-0001', 'SP0003', 'PN202600001', '2026-10-10T09:00:00', N'Đã bán', 'HD20261019CA01001'),
('SN-SP0003-0002', 'SP0003', 'PN202600001', '2026-10-10T09:00:00', N'Trong kho', NULL),
('SN-SP0003-0003', 'SP0003', 'PN202600001', '2026-10-10T09:00:00', N'Trong kho', NULL),
('SN-SP0003-0004', 'SP0003', 'PN202600001', '2026-10-10T09:00:00', N'Trong kho', NULL),
('SN-SP0003-0005', 'SP0003', 'PN202600001', '2026-10-10T09:00:00', N'Trong kho', NULL),
('SN-SP0003-0006', 'SP0003', 'PN202600001', '2026-10-10T09:00:00', N'Trong kho', NULL),
('SN-SP0003-0007', 'SP0003', 'PN202600001', '2026-10-10T09:00:00', N'Trong kho', NULL),
('SN-SP0003-0008', 'SP0003', 'PN202600001', '2026-10-10T09:00:00', N'Trong kho', NULL),
('SN-SP0003-0009', 'SP0003', 'PN202600001', '2026-10-10T09:00:00', N'Trong kho', NULL),
('SN-SP0003-0010', 'SP0003', 'PN202600001', '2026-10-10T09:00:00', N'Trong kho', NULL),
('SN-SP0003-0011', 'SP0003', 'PN202600001', '2026-10-10T09:00:00', N'Trong kho', NULL),
('SN-SP0003-0012', 'SP0003', 'PN202600001', '2026-10-10T09:00:00', N'Trong kho', NULL),
('SN-SP0003-0013', 'SP0003', 'PN202600001', '2026-10-10T09:00:00', N'Trong kho', NULL),
('SN-SP0003-0014', 'SP0003', 'PN202600001', '2026-10-10T09:00:00', N'Trong kho', NULL),
('SN-SP0003-0015', 'SP0003', 'PN202600001', '2026-10-10T09:00:00', N'Trong kho', NULL),
('SN-SP0003-0016', 'SP0003', 'PN202600001', '2026-10-10T09:00:00', N'Trong kho', NULL),
('SN-SP0003-0017', 'SP0003', 'PN202600001', '2026-10-10T09:00:00', N'Trong kho', NULL),
('SN-SP0003-0018', 'SP0003', 'PN202600001', '2026-10-10T09:00:00', N'Trong kho', NULL),
('SN-SP0003-0019', 'SP0003', 'PN202600001', '2026-10-10T09:00:00', N'Trong kho', NULL),
('SN-SP0003-0020', 'SP0003', 'PN202600001', '2026-10-10T09:00:00', N'Trong kho', NULL),
('SN-SP0003-0021', 'SP0003', 'PN202600001', '2026-10-10T09:00:00', N'Trong kho', NULL),
('SN-SP0003-0022', 'SP0003', 'PN202600001', '2026-10-10T09:00:00', N'Trong kho', NULL),
('SN-SP0003-0023', 'SP0003', 'PN202600001', '2026-10-10T09:00:00', N'Trong kho', NULL),
('SN-SP0003-0024', 'SP0003', 'PN202600001', '2026-10-10T09:00:00', N'Trong kho', NULL),
('SN-SP0003-0025', 'SP0003', 'PN202600001', '2026-10-10T09:00:00', N'Trong kho', NULL),
('SN-SP0003-0026', 'SP0003', 'PN202600001', '2026-10-10T09:00:00', N'Trong kho', NULL),
('SN-SP0003-0027', 'SP0003', 'PN202600001', '2026-10-10T09:00:00', N'Trong kho', NULL),
('SN-SP0003-0028', 'SP0003', 'PN202600001', '2026-10-10T09:00:00', N'Trong kho', NULL),
('SN-SP0003-0029', 'SP0003', 'PN202600001', '2026-10-10T09:00:00', N'Trong kho', NULL),
('SN-SP0003-0030', 'SP0003', 'PN202600001', '2026-10-10T09:00:00', N'Trong kho', NULL);

-- SP0004: 30 máy trong kho (lô > 60 ngày)
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0004-0001', 'SP0004', 'PN202600001', '2026-09-15T09:30:00', N'Trong kho', NULL),
('SN-SP0004-0002', 'SP0004', 'PN202600001', '2026-09-15T09:30:00', N'Trong kho', NULL),
('SN-SP0004-0003', 'SP0004', 'PN202600001', '2026-09-15T09:30:00', N'Trong kho', NULL),
('SN-SP0004-0004', 'SP0004', 'PN202600001', '2026-09-15T09:30:00', N'Trong kho', NULL),
('SN-SP0004-0005', 'SP0004', 'PN202600001', '2026-09-15T09:30:00', N'Trong kho', NULL),
('SN-SP0004-0006', 'SP0004', 'PN202600001', '2026-09-15T09:30:00', N'Trong kho', NULL),
('SN-SP0004-0007', 'SP0004', 'PN202600001', '2026-09-15T09:30:00', N'Trong kho', NULL),
('SN-SP0004-0008', 'SP0004', 'PN202600001', '2026-09-15T09:30:00', N'Trong kho', NULL),
('SN-SP0004-0009', 'SP0004', 'PN202600001', '2026-09-15T09:30:00', N'Trong kho', NULL),
('SN-SP0004-0010', 'SP0004', 'PN202600001', '2026-09-15T09:30:00', N'Trong kho', NULL),
('SN-SP0004-0011', 'SP0004', 'PN202600001', '2026-09-15T09:30:00', N'Trong kho', NULL),
('SN-SP0004-0012', 'SP0004', 'PN202600001', '2026-09-15T09:30:00', N'Trong kho', NULL),
('SN-SP0004-0013', 'SP0004', 'PN202600001', '2026-09-15T09:30:00', N'Trong kho', NULL),
('SN-SP0004-0014', 'SP0004', 'PN202600001', '2026-09-15T09:30:00', N'Trong kho', NULL),
('SN-SP0004-0015', 'SP0004', 'PN202600001', '2026-09-15T09:30:00', N'Trong kho', NULL),
('SN-SP0004-0016', 'SP0004', 'PN202600001', '2026-09-15T09:30:00', N'Trong kho', NULL),
('SN-SP0004-0017', 'SP0004', 'PN202600001', '2026-09-15T09:30:00', N'Trong kho', NULL),
('SN-SP0004-0018', 'SP0004', 'PN202600001', '2026-09-15T09:30:00', N'Trong kho', NULL),
('SN-SP0004-0019', 'SP0004', 'PN202600001', '2026-09-15T09:30:00', N'Trong kho', NULL),
('SN-SP0004-0020', 'SP0004', 'PN202600001', '2026-09-15T09:30:00', N'Trong kho', NULL),
('SN-SP0004-0021', 'SP0004', 'PN202600001', '2026-09-15T09:30:00', N'Trong kho', NULL),
('SN-SP0004-0022', 'SP0004', 'PN202600001', '2026-09-15T09:30:00', N'Trong kho', NULL),
('SN-SP0004-0023', 'SP0004', 'PN202600001', '2026-09-15T09:30:00', N'Trong kho', NULL),
('SN-SP0004-0024', 'SP0004', 'PN202600001', '2026-09-15T09:30:00', N'Trong kho', NULL),
('SN-SP0004-0025', 'SP0004', 'PN202600001', '2026-09-15T09:30:00', N'Trong kho', NULL),
('SN-SP0004-0026', 'SP0004', 'PN202600001', '2026-09-15T09:30:00', N'Trong kho', NULL),
('SN-SP0004-0027', 'SP0004', 'PN202600001', '2026-09-15T09:30:00', N'Trong kho', NULL),
('SN-SP0004-0028', 'SP0004', 'PN202600001', '2026-09-15T09:30:00', N'Trong kho', NULL),
('SN-SP0004-0029', 'SP0004', 'PN202600001', '2026-09-15T09:30:00', N'Trong kho', NULL),
('SN-SP0004-0030', 'SP0004', 'PN202600001', '2026-09-15T09:30:00', N'Trong kho', NULL);

-- SP0011: 30 máy trong kho (15 máy lô cũ > 45 ngày + 15 máy lô 17/10)
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0011-0001', 'SP0011', 'PN202600001', '2026-09-20T09:00:00', N'Trong kho', NULL),
('SN-SP0011-0002', 'SP0011', 'PN202600001', '2026-09-20T09:00:00', N'Trong kho', NULL),
('SN-SP0011-0003', 'SP0011', 'PN202600001', '2026-09-20T09:00:00', N'Trong kho', NULL),
('SN-SP0011-0004', 'SP0011', 'PN202600001', '2026-09-20T09:00:00', N'Trong kho', NULL),
('SN-SP0011-0005', 'SP0011', 'PN202600001', '2026-09-20T09:00:00', N'Trong kho', NULL),
('SN-SP0011-0006', 'SP0011', 'PN202600001', '2026-09-20T09:00:00', N'Trong kho', NULL),
('SN-SP0011-0007', 'SP0011', 'PN202600001', '2026-09-20T09:00:00', N'Trong kho', NULL),
('SN-SP0011-0008', 'SP0011', 'PN202600001', '2026-09-20T09:00:00', N'Trong kho', NULL),
('SN-SP0011-0009', 'SP0011', 'PN202600001', '2026-09-20T09:00:00', N'Trong kho', NULL),
('SN-SP0011-0010', 'SP0011', 'PN202600001', '2026-09-20T09:00:00', N'Trong kho', NULL),
('SN-SP0011-0011', 'SP0011', 'PN202600001', '2026-09-20T09:00:00', N'Trong kho', NULL),
('SN-SP0011-0012', 'SP0011', 'PN202600001', '2026-09-20T09:00:00', N'Trong kho', NULL),
('SN-SP0011-0013', 'SP0011', 'PN202600001', '2026-09-20T09:00:00', N'Trong kho', NULL),
('SN-SP0011-0014', 'SP0011', 'PN202600001', '2026-09-20T09:00:00', N'Trong kho', NULL),
('SN-SP0011-0015', 'SP0011', 'PN202600001', '2026-09-20T09:00:00', N'Trong kho', NULL),
('SN-SP0011-0016', 'SP0011', 'PN202600001', '2026-10-17T10:00:00', N'Trong kho', NULL),
('SN-SP0011-0017', 'SP0011', 'PN202600001', '2026-10-17T10:00:00', N'Trong kho', NULL),
('SN-SP0011-0018', 'SP0011', 'PN202600001', '2026-10-17T10:00:00', N'Trong kho', NULL),
('SN-SP0011-0019', 'SP0011', 'PN202600001', '2026-10-17T10:00:00', N'Trong kho', NULL),
('SN-SP0011-0020', 'SP0011', 'PN202600001', '2026-10-17T10:00:00', N'Trong kho', NULL),
('SN-SP0011-0021', 'SP0011', 'PN202600001', '2026-10-17T10:00:00', N'Trong kho', NULL),
('SN-SP0011-0022', 'SP0011', 'PN202600001', '2026-10-17T10:00:00', N'Trong kho', NULL),
('SN-SP0011-0023', 'SP0011', 'PN202600001', '2026-10-17T10:00:00', N'Trong kho', NULL),
('SN-SP0011-0024', 'SP0011', 'PN202600001', '2026-10-17T10:00:00', N'Trong kho', NULL),
('SN-SP0011-0025', 'SP0011', 'PN202600001', '2026-10-17T10:00:00', N'Trong kho', NULL),
('SN-SP0011-0026', 'SP0011', 'PN202600001', '2026-10-17T10:00:00', N'Trong kho', NULL),
('SN-SP0011-0027', 'SP0011', 'PN202600001', '2026-10-17T10:00:00', N'Trong kho', NULL),
('SN-SP0011-0028', 'SP0011', 'PN202600001', '2026-10-17T10:00:00', N'Trong kho', NULL),
('SN-SP0011-0029', 'SP0011', 'PN202600001', '2026-10-17T10:00:00', N'Trong kho', NULL),
('SN-SP0011-0030', 'SP0011', 'PN202600001', '2026-10-17T10:00:00', N'Trong kho', NULL);

-- SP0012: 30 máy trong kho (10 máy lô cũ > 45 ngày + 20 máy lô 05/11)
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0012-0001', 'SP0012', 'PN202600001', '2026-09-18T09:00:00', N'Trong kho', NULL),
('SN-SP0012-0002', 'SP0012', 'PN202600001', '2026-09-18T09:00:00', N'Trong kho', NULL),
('SN-SP0012-0003', 'SP0012', 'PN202600001', '2026-09-18T09:00:00', N'Trong kho', NULL),
('SN-SP0012-0004', 'SP0012', 'PN202600001', '2026-09-18T09:00:00', N'Trong kho', NULL),
('SN-SP0012-0005', 'SP0012', 'PN202600001', '2026-09-18T09:00:00', N'Trong kho', NULL),
('SN-SP0012-0006', 'SP0012', 'PN202600001', '2026-09-18T09:00:00', N'Trong kho', NULL),
('SN-SP0012-0007', 'SP0012', 'PN202600001', '2026-09-18T09:00:00', N'Trong kho', NULL),
('SN-SP0012-0008', 'SP0012', 'PN202600001', '2026-09-18T09:00:00', N'Trong kho', NULL),
('SN-SP0012-0009', 'SP0012', 'PN202600001', '2026-09-18T09:00:00', N'Trong kho', NULL),
('SN-SP0012-0010', 'SP0012', 'PN202600001', '2026-09-18T09:00:00', N'Trong kho', NULL),
('SN-SP0012-0011', 'SP0012', 'PN202600001', '2026-11-05T10:00:00', N'Trong kho', NULL),
('SN-SP0012-0012', 'SP0012', 'PN202600001', '2026-11-05T10:00:00', N'Trong kho', NULL),
('SN-SP0012-0013', 'SP0012', 'PN202600001', '2026-11-05T10:00:00', N'Trong kho', NULL),
('SN-SP0012-0014', 'SP0012', 'PN202600001', '2026-11-05T10:00:00', N'Trong kho', NULL),
('SN-SP0012-0015', 'SP0012', 'PN202600001', '2026-11-05T10:00:00', N'Trong kho', NULL),
('SN-SP0012-0016', 'SP0012', 'PN202600001', '2026-11-05T10:00:00', N'Trong kho', NULL),
('SN-SP0012-0017', 'SP0012', 'PN202600001', '2026-11-05T10:00:00', N'Trong kho', NULL),
('SN-SP0012-0018', 'SP0012', 'PN202600001', '2026-11-05T10:00:00', N'Trong kho', NULL),
('SN-SP0012-0019', 'SP0012', 'PN202600001', '2026-11-05T10:00:00', N'Trong kho', NULL),
('SN-SP0012-0020', 'SP0012', 'PN202600001', '2026-11-05T10:00:00', N'Trong kho', NULL),
('SN-SP0012-0021', 'SP0012', 'PN202600001', '2026-11-05T10:00:00', N'Trong kho', NULL),
('SN-SP0012-0022', 'SP0012', 'PN202600001', '2026-11-05T10:00:00', N'Trong kho', NULL),
('SN-SP0012-0023', 'SP0012', 'PN202600001', '2026-11-05T10:00:00', N'Trong kho', NULL),
('SN-SP0012-0024', 'SP0012', 'PN202600001', '2026-11-05T10:00:00', N'Trong kho', NULL),
('SN-SP0012-0025', 'SP0012', 'PN202600001', '2026-11-05T10:00:00', N'Trong kho', NULL),
('SN-SP0012-0026', 'SP0012', 'PN202600001', '2026-11-05T10:00:00', N'Trong kho', NULL),
('SN-SP0012-0027', 'SP0012', 'PN202600001', '2026-11-05T10:00:00', N'Trong kho', NULL),
('SN-SP0012-0028', 'SP0012', 'PN202600001', '2026-11-05T10:00:00', N'Trong kho', NULL),
('SN-SP0012-0029', 'SP0012', 'PN202600001', '2026-11-05T10:00:00', N'Trong kho', NULL),
('SN-SP0012-0030', 'SP0012', 'PN202600001', '2026-11-05T10:00:00', N'Trong kho', NULL);

-- SP0013: 30 máy mới nhập 15/11 trong kho
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0013-0001', 'SP0013', 'PN202600001', '2026-11-15T10:00:00', N'Trong kho', NULL),
('SN-SP0013-0002', 'SP0013', 'PN202600001', '2026-11-15T10:00:00', N'Trong kho', NULL),
('SN-SP0013-0003', 'SP0013', 'PN202600001', '2026-11-15T10:00:00', N'Trong kho', NULL),
('SN-SP0013-0004', 'SP0013', 'PN202600001', '2026-11-15T10:00:00', N'Trong kho', NULL),
('SN-SP0013-0005', 'SP0013', 'PN202600001', '2026-11-15T10:00:00', N'Trong kho', NULL),
('SN-SP0013-0006', 'SP0013', 'PN202600001', '2026-11-15T10:00:00', N'Trong kho', NULL),
('SN-SP0013-0007', 'SP0013', 'PN202600001', '2026-11-15T10:00:00', N'Trong kho', NULL),
('SN-SP0013-0008', 'SP0013', 'PN202600001', '2026-11-15T10:00:00', N'Trong kho', NULL),
('SN-SP0013-0009', 'SP0013', 'PN202600001', '2026-11-15T10:00:00', N'Trong kho', NULL),
('SN-SP0013-0010', 'SP0013', 'PN202600001', '2026-11-15T10:00:00', N'Trong kho', NULL),
('SN-SP0013-0011', 'SP0013', 'PN202600001', '2026-11-15T10:00:00', N'Trong kho', NULL),
('SN-SP0013-0012', 'SP0013', 'PN202600001', '2026-11-15T10:00:00', N'Trong kho', NULL),
('SN-SP0013-0013', 'SP0013', 'PN202600001', '2026-11-15T10:00:00', N'Trong kho', NULL),
('SN-SP0013-0014', 'SP0013', 'PN202600001', '2026-11-15T10:00:00', N'Trong kho', NULL),
('SN-SP0013-0015', 'SP0013', 'PN202600001', '2026-11-15T10:00:00', N'Trong kho', NULL),
('SN-SP0013-0016', 'SP0013', 'PN202600001', '2026-11-15T10:00:00', N'Trong kho', NULL),
('SN-SP0013-0017', 'SP0013', 'PN202600001', '2026-11-15T10:00:00', N'Trong kho', NULL),
('SN-SP0013-0018', 'SP0013', 'PN202600001', '2026-11-15T10:00:00', N'Trong kho', NULL),
('SN-SP0013-0019', 'SP0013', 'PN202600001', '2026-11-15T10:00:00', N'Trong kho', NULL),
('SN-SP0013-0020', 'SP0013', 'PN202600001', '2026-11-15T10:00:00', N'Trong kho', NULL),
('SN-SP0013-0021', 'SP0013', 'PN202600001', '2026-11-15T10:00:00', N'Trong kho', NULL),
('SN-SP0013-0022', 'SP0013', 'PN202600001', '2026-11-15T10:00:00', N'Trong kho', NULL),
('SN-SP0013-0023', 'SP0013', 'PN202600001', '2026-11-15T10:00:00', N'Trong kho', NULL),
('SN-SP0013-0024', 'SP0013', 'PN202600001', '2026-11-15T10:00:00', N'Trong kho', NULL),
('SN-SP0013-0025', 'SP0013', 'PN202600001', '2026-11-15T10:00:00', N'Trong kho', NULL),
('SN-SP0013-0026', 'SP0013', 'PN202600001', '2026-11-15T10:00:00', N'Trong kho', NULL),
('SN-SP0013-0027', 'SP0013', 'PN202600001', '2026-11-15T10:00:00', N'Trong kho', NULL),
('SN-SP0013-0028', 'SP0013', 'PN202600001', '2026-11-15T10:00:00', N'Trong kho', NULL),
('SN-SP0013-0029', 'SP0013', 'PN202600001', '2026-11-15T10:00:00', N'Trong kho', NULL),
('SN-SP0013-0030', 'SP0013', 'PN202600001', '2026-11-15T10:00:00', N'Trong kho', NULL);

-- SP0017: 12 Trong kho + 1 Đã bán
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0017-0001', 'SP0017', 'PN202600004', '2026-09-12T09:00:00', N'Đã bán', 'HD20261118CA01001'),
('SN-SP0017-0002', 'SP0017', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0017-0003', 'SP0017', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0017-0004', 'SP0017', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0017-0005', 'SP0017', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0017-0006', 'SP0017', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0017-0007', 'SP0017', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0017-0008', 'SP0017', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0017-0009', 'SP0017', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0017-0010', 'SP0017', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0017-0011', 'SP0017', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0017-0012', 'SP0017', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0017-0013', 'SP0017', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL);

-- SP0018: 8 Trong kho
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0018-0001', 'SP0018', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0018-0002', 'SP0018', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0018-0003', 'SP0018', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0018-0004', 'SP0018', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0018-0005', 'SP0018', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0018-0006', 'SP0018', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0018-0007', 'SP0018', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0018-0008', 'SP0018', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL);

-- SP0019: 15 Trong kho
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0019-0001', 'SP0019', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0019-0002', 'SP0019', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0019-0003', 'SP0019', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0019-0004', 'SP0019', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0019-0005', 'SP0019', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0019-0006', 'SP0019', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0019-0007', 'SP0019', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0019-0008', 'SP0019', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0019-0009', 'SP0019', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0019-0010', 'SP0019', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0019-0011', 'SP0019', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0019-0012', 'SP0019', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0019-0013', 'SP0019', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0019-0014', 'SP0019', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0019-0015', 'SP0019', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL);

-- SP0020: 14 Trong kho
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0020-0001', 'SP0020', 'PN202600004', '2026-10-05T09:00:00', N'Trong kho', NULL),
('SN-SP0020-0002', 'SP0020', 'PN202600004', '2026-10-05T09:00:00', N'Trong kho', NULL),
('SN-SP0020-0003', 'SP0020', 'PN202600004', '2026-10-05T09:00:00', N'Trong kho', NULL),
('SN-SP0020-0004', 'SP0020', 'PN202600004', '2026-10-05T09:00:00', N'Trong kho', NULL),
('SN-SP0020-0005', 'SP0020', 'PN202600004', '2026-10-05T09:00:00', N'Trong kho', NULL),
('SN-SP0020-0006', 'SP0020', 'PN202600004', '2026-10-05T09:00:00', N'Trong kho', NULL),
('SN-SP0020-0007', 'SP0020', 'PN202600004', '2026-10-05T09:00:00', N'Trong kho', NULL),
('SN-SP0020-0008', 'SP0020', 'PN202600004', '2026-10-05T09:00:00', N'Trong kho', NULL),
('SN-SP0020-0009', 'SP0020', 'PN202600004', '2026-10-05T09:00:00', N'Trong kho', NULL),
('SN-SP0020-0010', 'SP0020', 'PN202600004', '2026-10-05T09:00:00', N'Trong kho', NULL),
('SN-SP0020-0011', 'SP0020', 'PN202600004', '2026-10-05T09:00:00', N'Trong kho', NULL),
('SN-SP0020-0012', 'SP0020', 'PN202600004', '2026-10-05T09:00:00', N'Trong kho', NULL),
('SN-SP0020-0013', 'SP0020', 'PN202600004', '2026-10-05T09:00:00', N'Trong kho', NULL),
('SN-SP0020-0014', 'SP0020', 'PN202600004', '2026-10-05T09:00:00', N'Trong kho', NULL);

-- SP0021: 9 Trong kho
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0021-0001', 'SP0021', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0021-0002', 'SP0021', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0021-0003', 'SP0021', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0021-0004', 'SP0021', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0021-0005', 'SP0021', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0021-0006', 'SP0021', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0021-0007', 'SP0021', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0021-0008', 'SP0021', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0021-0009', 'SP0021', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL);

-- SP0022: 10 Trong kho + 1 Đã bán
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0022-0001', 'SP0022', 'PN202600005', '2026-11-12T09:00:00', N'Đã bán', 'HD20261118CA01001'),
('SN-SP0022-0002', 'SP0022', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0022-0003', 'SP0022', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0022-0004', 'SP0022', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0022-0005', 'SP0022', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0022-0006', 'SP0022', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0022-0007', 'SP0022', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0022-0008', 'SP0022', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0022-0009', 'SP0022', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0022-0010', 'SP0022', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0022-0011', 'SP0022', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL);

-- SP0023: 16 Trong kho
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0023-0001', 'SP0023', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0023-0002', 'SP0023', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0023-0003', 'SP0023', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0023-0004', 'SP0023', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0023-0005', 'SP0023', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0023-0006', 'SP0023', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0023-0007', 'SP0023', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0023-0008', 'SP0023', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0023-0009', 'SP0023', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0023-0010', 'SP0023', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0023-0011', 'SP0023', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0023-0012', 'SP0023', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0023-0013', 'SP0023', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0023-0014', 'SP0023', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0023-0015', 'SP0023', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0023-0016', 'SP0023', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL);

-- SP0024: 8 Trong kho
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0024-0001', 'SP0024', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0024-0002', 'SP0024', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0024-0003', 'SP0024', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0024-0004', 'SP0024', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0024-0005', 'SP0024', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0024-0006', 'SP0024', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0024-0007', 'SP0024', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0024-0008', 'SP0024', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL);

-- SP0025: 10 Trong kho
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0025-0001', 'SP0025', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0025-0002', 'SP0025', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0025-0003', 'SP0025', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0025-0004', 'SP0025', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0025-0005', 'SP0025', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0025-0006', 'SP0025', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0025-0007', 'SP0025', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0025-0008', 'SP0025', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0025-0009', 'SP0025', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0025-0010', 'SP0025', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL);

-- SP0026: 15 Trong kho
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0026-0001', 'SP0026', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0026-0002', 'SP0026', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0026-0003', 'SP0026', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0026-0004', 'SP0026', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0026-0005', 'SP0026', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0026-0006', 'SP0026', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0026-0007', 'SP0026', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0026-0008', 'SP0026', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0026-0009', 'SP0026', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0026-0010', 'SP0026', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0026-0011', 'SP0026', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0026-0012', 'SP0026', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0026-0013', 'SP0026', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0026-0014', 'SP0026', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0026-0015', 'SP0026', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL);

-- SP0027: 7 Trong kho
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0027-0001', 'SP0027', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0027-0002', 'SP0027', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0027-0003', 'SP0027', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0027-0004', 'SP0027', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0027-0005', 'SP0027', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0027-0006', 'SP0027', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0027-0007', 'SP0027', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL);

-- SP0028: 12 Trong kho
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0028-0001', 'SP0028', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0028-0002', 'SP0028', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0028-0003', 'SP0028', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0028-0004', 'SP0028', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0028-0005', 'SP0028', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0028-0006', 'SP0028', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0028-0007', 'SP0028', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0028-0008', 'SP0028', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0028-0009', 'SP0028', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0028-0010', 'SP0028', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0028-0011', 'SP0028', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0028-0012', 'SP0028', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL);

-- SP0029: 12 Trong kho
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0029-0001', 'SP0029', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0029-0002', 'SP0029', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0029-0003', 'SP0029', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0029-0004', 'SP0029', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0029-0005', 'SP0029', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0029-0006', 'SP0029', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0029-0007', 'SP0029', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0029-0008', 'SP0029', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0029-0009', 'SP0029', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0029-0010', 'SP0029', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0029-0011', 'SP0029', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0029-0012', 'SP0029', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL);

-- SP0030: 18 Trong kho
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0030-0001', 'SP0030', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0030-0002', 'SP0030', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0030-0003', 'SP0030', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0030-0004', 'SP0030', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0030-0005', 'SP0030', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0030-0006', 'SP0030', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0030-0007', 'SP0030', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0030-0008', 'SP0030', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0030-0009', 'SP0030', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0030-0010', 'SP0030', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0030-0011', 'SP0030', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0030-0012', 'SP0030', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0030-0013', 'SP0030', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0030-0014', 'SP0030', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0030-0015', 'SP0030', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0030-0016', 'SP0030', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0030-0017', 'SP0030', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0030-0018', 'SP0030', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL);

-- SP0031: 8 Trong kho
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0031-0001', 'SP0031', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0031-0002', 'SP0031', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0031-0003', 'SP0031', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0031-0004', 'SP0031', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0031-0005', 'SP0031', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0031-0006', 'SP0031', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0031-0007', 'SP0031', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0031-0008', 'SP0031', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL);

-- SP0032: 10 Trong kho
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0032-0001', 'SP0032', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0032-0002', 'SP0032', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0032-0003', 'SP0032', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0032-0004', 'SP0032', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0032-0005', 'SP0032', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0032-0006', 'SP0032', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0032-0007', 'SP0032', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0032-0008', 'SP0032', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0032-0009', 'SP0032', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0032-0010', 'SP0032', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL);

-- SP0033: 12 Trong kho + 2 Đã bán
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0033-0001', 'SP0033', 'PN202600005', '2026-11-12T09:00:00', N'Đã bán', 'HD20261125CA02001'),
('SN-SP0033-0002', 'SP0033', 'PN202600005', '2026-11-12T09:00:00', N'Đã bán', 'HD20261125CA02001'),
('SN-SP0033-0003', 'SP0033', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0033-0004', 'SP0033', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0033-0005', 'SP0033', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0033-0006', 'SP0033', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0033-0007', 'SP0033', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0033-0008', 'SP0033', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0033-0009', 'SP0033', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0033-0010', 'SP0033', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0033-0011', 'SP0033', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0033-0012', 'SP0033', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0033-0013', 'SP0033', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0033-0014', 'SP0033', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL);

-- SP0034: 14 Trong kho + 1 Đã bán
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0034-0001', 'SP0034', 'PN202600005', '2026-11-12T09:00:00', N'Đã bán', 'HD20261118CA01001'),
('SN-SP0034-0002', 'SP0034', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0034-0003', 'SP0034', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0034-0004', 'SP0034', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0034-0005', 'SP0034', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0034-0006', 'SP0034', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0034-0007', 'SP0034', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0034-0008', 'SP0034', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0034-0009', 'SP0034', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0034-0010', 'SP0034', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0034-0011', 'SP0034', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0034-0012', 'SP0034', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0034-0013', 'SP0034', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0034-0014', 'SP0034', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0034-0015', 'SP0034', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL);

-- SP0035: 10 Trong kho + 1 Đã bán
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0035-0001', 'SP0035', 'PN202600005', '2026-11-12T09:00:00', N'Đã bán', 'HD20261125CA02001'),
('SN-SP0035-0002', 'SP0035', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0035-0003', 'SP0035', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0035-0004', 'SP0035', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0035-0005', 'SP0035', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0035-0006', 'SP0035', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0035-0007', 'SP0035', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0035-0008', 'SP0035', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0035-0009', 'SP0035', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0035-0010', 'SP0035', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0035-0011', 'SP0035', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL);

-- SP0036: 16 Trong kho
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0036-0001', 'SP0036', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0036-0002', 'SP0036', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0036-0003', 'SP0036', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0036-0004', 'SP0036', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0036-0005', 'SP0036', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0036-0006', 'SP0036', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0036-0007', 'SP0036', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0036-0008', 'SP0036', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0036-0009', 'SP0036', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0036-0010', 'SP0036', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0036-0011', 'SP0036', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0036-0012', 'SP0036', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0036-0013', 'SP0036', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0036-0014', 'SP0036', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0036-0015', 'SP0036', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0036-0016', 'SP0036', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL);

-- SP0037: 18 Trong kho
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0037-0001', 'SP0037', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0037-0002', 'SP0037', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0037-0003', 'SP0037', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0037-0004', 'SP0037', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0037-0005', 'SP0037', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0037-0006', 'SP0037', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0037-0007', 'SP0037', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0037-0008', 'SP0037', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0037-0009', 'SP0037', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0037-0010', 'SP0037', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0037-0011', 'SP0037', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0037-0012', 'SP0037', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0037-0013', 'SP0037', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0037-0014', 'SP0037', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0037-0015', 'SP0037', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0037-0016', 'SP0037', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0037-0017', 'SP0037', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0037-0018', 'SP0037', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL);

-- SP0038: 12 Trong kho
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0038-0001', 'SP0038', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0038-0002', 'SP0038', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0038-0003', 'SP0038', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0038-0004', 'SP0038', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0038-0005', 'SP0038', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0038-0006', 'SP0038', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0038-0007', 'SP0038', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0038-0008', 'SP0038', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0038-0009', 'SP0038', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0038-0010', 'SP0038', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0038-0011', 'SP0038', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0038-0012', 'SP0038', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL);

-- SP0039: 8 Trong kho + 1 Đã bán
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0039-0001', 'SP0039', 'PN202600005', '2026-11-12T09:00:00', N'Đã bán', 'HD20261125CA02001'),
('SN-SP0039-0002', 'SP0039', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0039-0003', 'SP0039', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0039-0004', 'SP0039', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0039-0005', 'SP0039', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0039-0006', 'SP0039', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0039-0007', 'SP0039', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0039-0008', 'SP0039', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0039-0009', 'SP0039', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL);

-- SP0040: 11 Trong kho
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0040-0001', 'SP0040', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0040-0002', 'SP0040', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0040-0003', 'SP0040', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0040-0004', 'SP0040', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0040-0005', 'SP0040', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0040-0006', 'SP0040', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0040-0007', 'SP0040', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0040-0008', 'SP0040', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0040-0009', 'SP0040', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0040-0010', 'SP0040', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0040-0011', 'SP0040', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL);

-- SP0041: 10 Trong kho
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0041-0001', 'SP0041', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0041-0002', 'SP0041', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0041-0003', 'SP0041', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0041-0004', 'SP0041', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0041-0005', 'SP0041', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0041-0006', 'SP0041', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0041-0007', 'SP0041', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0041-0008', 'SP0041', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0041-0009', 'SP0041', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0041-0010', 'SP0041', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL);

-- SP0042: 9 Trong kho
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0042-0001', 'SP0042', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0042-0002', 'SP0042', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0042-0003', 'SP0042', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0042-0004', 'SP0042', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0042-0005', 'SP0042', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0042-0006', 'SP0042', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0042-0007', 'SP0042', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0042-0008', 'SP0042', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0042-0009', 'SP0042', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL);

-- SP0043: 7 Trong kho
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0043-0001', 'SP0043', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0043-0002', 'SP0043', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0043-0003', 'SP0043', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0043-0004', 'SP0043', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0043-0005', 'SP0043', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0043-0006', 'SP0043', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0043-0007', 'SP0043', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL);

-- SP0044: 10 Trong kho
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0044-0001', 'SP0044', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0044-0002', 'SP0044', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0044-0003', 'SP0044', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0044-0004', 'SP0044', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0044-0005', 'SP0044', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0044-0006', 'SP0044', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0044-0007', 'SP0044', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0044-0008', 'SP0044', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0044-0009', 'SP0044', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0044-0010', 'SP0044', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL);

-- SP0045: 12 Trong kho
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0045-0001', 'SP0045', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0045-0002', 'SP0045', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0045-0003', 'SP0045', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0045-0004', 'SP0045', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0045-0005', 'SP0045', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0045-0006', 'SP0045', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0045-0007', 'SP0045', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0045-0008', 'SP0045', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0045-0009', 'SP0045', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0045-0010', 'SP0045', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0045-0011', 'SP0045', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0045-0012', 'SP0045', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL);

-- SP0046: 9 Trong kho
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0046-0001', 'SP0046', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0046-0002', 'SP0046', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0046-0003', 'SP0046', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0046-0004', 'SP0046', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0046-0005', 'SP0046', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0046-0006', 'SP0046', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0046-0007', 'SP0046', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0046-0008', 'SP0046', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0046-0009', 'SP0046', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL);

-- SP0047: 12 Trong kho
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0047-0001', 'SP0047', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0047-0002', 'SP0047', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0047-0003', 'SP0047', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0047-0004', 'SP0047', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0047-0005', 'SP0047', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0047-0006', 'SP0047', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0047-0007', 'SP0047', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0047-0008', 'SP0047', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0047-0009', 'SP0047', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0047-0010', 'SP0047', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0047-0011', 'SP0047', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0047-0012', 'SP0047', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL);

-- SP0048: 10 Trong kho
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0048-0001', 'SP0048', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0048-0002', 'SP0048', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0048-0003', 'SP0048', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0048-0004', 'SP0048', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0048-0005', 'SP0048', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0048-0006', 'SP0048', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0048-0007', 'SP0048', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0048-0008', 'SP0048', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0048-0009', 'SP0048', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0048-0010', 'SP0048', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL);

-- SP0049: 11 Trong kho
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0049-0001', 'SP0049', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0049-0002', 'SP0049', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0049-0003', 'SP0049', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0049-0004', 'SP0049', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0049-0005', 'SP0049', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0049-0006', 'SP0049', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0049-0007', 'SP0049', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0049-0008', 'SP0049', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0049-0009', 'SP0049', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0049-0010', 'SP0049', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0049-0011', 'SP0049', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL);

-- SP0050: 9 Trong kho
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0050-0001', 'SP0050', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0050-0002', 'SP0050', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0050-0003', 'SP0050', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0050-0004', 'SP0050', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0050-0005', 'SP0050', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0050-0006', 'SP0050', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0050-0007', 'SP0050', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0050-0008', 'SP0050', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0050-0009', 'SP0050', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL);

-- SP0058: 6 Trong kho
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0058-0001', 'SP0058', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0058-0002', 'SP0058', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0058-0003', 'SP0058', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0058-0004', 'SP0058', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0058-0005', 'SP0058', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0058-0006', 'SP0058', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL);

-- SP0059: 9 Trong kho
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0059-0001', 'SP0059', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0059-0002', 'SP0059', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0059-0003', 'SP0059', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0059-0004', 'SP0059', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0059-0005', 'SP0059', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0059-0006', 'SP0059', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0059-0007', 'SP0059', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0059-0008', 'SP0059', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0059-0009', 'SP0059', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL);

-- SP0060: 10 Trong kho
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0060-0001', 'SP0060', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0060-0002', 'SP0060', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0060-0003', 'SP0060', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0060-0004', 'SP0060', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0060-0005', 'SP0060', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0060-0006', 'SP0060', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0060-0007', 'SP0060', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0060-0008', 'SP0060', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0060-0009', 'SP0060', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0060-0010', 'SP0060', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL);

-- SP0061: 8 Trong kho
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0061-0001', 'SP0061', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0061-0002', 'SP0061', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0061-0003', 'SP0061', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0061-0004', 'SP0061', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0061-0005', 'SP0061', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0061-0006', 'SP0061', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0061-0007', 'SP0061', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL),
('SN-SP0061-0008', 'SP0061', 'PN202600004', '2026-09-12T09:00:00', N'Trong kho', NULL);

-- SP0063: 12 Trong kho + 2 Đã bán
INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0063-0001', 'SP0063', 'PN202600005', '2026-11-12T09:00:00', N'Đã bán', 'HD20261125CA02001'),
('SN-SP0063-0002', 'SP0063', 'PN202600005', '2026-11-12T09:00:00', N'Đã bán', 'HD20261125CA02001'),
('SN-SP0063-0003', 'SP0063', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0063-0004', 'SP0063', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0063-0005', 'SP0063', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0063-0006', 'SP0063', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0063-0007', 'SP0063', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0063-0008', 'SP0063', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0063-0009', 'SP0063', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0063-0010', 'SP0063', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0063-0011', 'SP0063', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0063-0012', 'SP0063', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0063-0013', 'SP0063', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0063-0014', 'SP0063', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL);

INSERT INTO SanPhamSerial (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)
VALUES
('SN-SP0067-0001', 'SP0067', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0067-0002', 'SP0067', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0067-0003', 'SP0067', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0067-0004', 'SP0067', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0067-0005', 'SP0067', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0067-0006', 'SP0067', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0067-0007', 'SP0067', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0067-0008', 'SP0067', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0067-0009', 'SP0067', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0067-0010', 'SP0067', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0068-0001', 'SP0068', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0068-0002', 'SP0068', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0068-0003', 'SP0068', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0068-0004', 'SP0068', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0068-0005', 'SP0068', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0068-0006', 'SP0068', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0068-0007', 'SP0068', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0068-0008', 'SP0068', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0068-0009', 'SP0068', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0069-0001', 'SP0069', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0069-0002', 'SP0069', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0069-0003', 'SP0069', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0069-0004', 'SP0069', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0069-0005', 'SP0069', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0069-0006', 'SP0069', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0069-0007', 'SP0069', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0069-0008', 'SP0069', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0069-0009', 'SP0069', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0069-0010', 'SP0069', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0069-0011', 'SP0069', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0070-0001', 'SP0070', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0070-0002', 'SP0070', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0070-0003', 'SP0070', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0070-0004', 'SP0070', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0070-0005', 'SP0070', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0070-0006', 'SP0070', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0070-0007', 'SP0070', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL),
('SN-SP0070-0008', 'SP0070', 'PN202600005', '2026-11-12T09:00:00', N'Trong kho', NULL);

-- 15. KhuyenMai_SanPham
CREATE TABLE KhuyenMai_SanPham (
    MaKhuyenMai VARCHAR(9) NOT NULL FOREIGN KEY REFERENCES ChuongTrinhKhuyenMai(MaKhuyenMai) ON DELETE CASCADE,
    MaSanPham VARCHAR(6) NOT NULL FOREIGN KEY REFERENCES SanPham(MaSanPham),
    PRIMARY KEY (MaKhuyenMai, MaSanPham)
);

INSERT INTO KhuyenMai_SanPham (MaKhuyenMai, MaSanPham)
VALUES
('KM2026001', 'SP0001'),
('KM2026001', 'SP0004'),
('KM2026001', 'SP0011'),
('KM2026002', 'SP0003'),
('KM2026002', 'SP0005'),
('KM2026002', 'SP0006'),
('KM2026002', 'SP0007'),
('KM2026002', 'SP0009'),
('KM2026002', 'SP0010'),
('KM2026003', 'SP0008'),
('KM2026003', 'SP0014'),
('KM2026004', 'SP0012'),
('KM2026004', 'SP0015'),
('KM2026005', 'SP0002'),
('KM2026005', 'SP0012'),
('KM2026005', 'SP0013'),
('KM2026006', 'SP0001'),
('KM2026006', 'SP0002'),
('KM2026006', 'SP0003'),
('KM2026006', 'SP0004'),
('KM2026001', 'SP0017'),
('KM2026001', 'SP0018'),
('KM2026001', 'SP0031'),
('KM2026001', 'SP0032'),
('KM2026002', 'SP0051'),
('KM2026002', 'SP0052'),
('KM2026002', 'SP0053'),
('KM2026002', 'SP0054'),
('KM2026002', 'SP0055'),
('KM2026002', 'SP0058'),
('KM2026002', 'SP0059'),
('KM2026002', 'SP0062'),
('KM2026005', 'SP0021'),
('KM2026005', 'SP0022'),
('KM2026005', 'SP0024'),
('KM2026005', 'SP0025'),
('KM2026005', 'SP0027'),
('KM2026005', 'SP0047'),
('KM2026005', 'SP0048'),
('KM2026006', 'SP0017'),
('KM2026006', 'SP0018'),
('KM2026006', 'SP0021'),
('KM2026006', 'SP0025'),
('KM2026007', 'SP0033'),
('KM2026007', 'SP0034'),
('KM2026007', 'SP0035'),
('KM2026007', 'SP0036'),
('KM2026007', 'SP0037'),
('KM2026007', 'SP0038'),
('KM2026007', 'SP0039'),
('KM2026007', 'SP0040'),
('KM2026007', 'SP0041'),
('KM2026007', 'SP0042'),
('KM2026007', 'SP0043'),
('KM2026007', 'SP0044'),
('KM2026007', 'SP0046'),
('KM2026008', 'SP0033'),
('KM2026008', 'SP0035'),
('KM2026008', 'SP0039'),
('KM2026008', 'SP0040'),
('KM2026008', 'SP0041'),
('KM2026008', 'SP0042'),
('KM2026008', 'SP0043'),
('KM2026007', 'SP0067'),
('KM2026007', 'SP0068'),
('KM2026007', 'SP0069'),
('KM2026007', 'SP0070'),
('KM2026008', 'SP0067'),
('KM2026008', 'SP0068'),
('KM2026008', 'SP0069'),
('KM2026008', 'SP0070');

-- 16. NhatKyHeThong
CREATE TABLE NhatKyHeThong (
    MaLog BIGINT IDENTITY(1,1) PRIMARY KEY,
    TenDangNhap VARCHAR(5) NOT NULL FOREIGN KEY REFERENCES TaiKhoan(TenDangNhap),
    MaPhanCong VARCHAR(20) NULL FOREIGN KEY REFERENCES PhanCongCa(MaPhanCong),
    HanhDong NVARCHAR(40) NOT NULL,
    ThoiGian DATETIME2(0) NOT NULL DEFAULT SYSDATETIME(),
    ChiTiet NVARCHAR(255) NULL
);

INSERT INTO NhatKyHeThong (
    TenDangNhap, MaPhanCong, HanhDong, ThoiGian, ChiTiet
)
VALUES
('QL001', NULL, N'DUYET_NHAP_HANG', '2026-10-17T10:00:00', N'Duyệt phiếu nhập PN202600001 gồm 16 mặt hàng'),
('NV001', 'PC202610180001', N'MO_CA', '2026-10-18T07:55:00', N'Mở ca CA01 tại QUAY_01 với quỹ đầu ca 20,000,000đ'),
('NV001', 'PC202610180001', N'THANH_TOAN_HOA_DON', '2026-10-18T10:00:00', N'Thanh toán tiền mặt hóa đơn HD20261018CA01001'),
('NV001', 'PC202610180001', N'DONG_CA', '2026-10-18T12:05:00', N'Đóng ca CA01 tại QUAY_01, thực đếm 168,388,000đ'),
('QL001', NULL, N'DUYET_DOI_TRA', '2026-10-19T09:00:00', N'Hoàn tất phiếu đổi trả DT202600001 cho Serial SN-SP0001-0001'),
('NV001', 'PC202610190001', N'HUY_HOA_DON', '2026-10-19T11:05:00', N'Hủy hóa đơn nháp HD20261019CA01003');

GO

ALTER TABLE dbo.KhachHang ADD CONSTRAINT CK_KhachHang_MaTheoNam CHECK (
    DATALENGTH(MaKhachHang) = 10 AND MaKhachHang COLLATE Latin1_General_100_BIN2
    LIKE 'KH[1-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9]' AND RIGHT(MaKhachHang, 4) <> '0000'
);
ALTER TABLE dbo.PhieuNhapHang ADD CONSTRAINT CK_PhieuNhapHang_MaTheoNam CHECK (
    DATALENGTH(MaPhieuNhap) = 11 AND MaPhieuNhap COLLATE Latin1_General_100_BIN2
    LIKE 'PN[1-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9]' AND RIGHT(MaPhieuNhap, 5) <> '00000'
);
ALTER TABLE dbo.PhieuDoiTra ADD CONSTRAINT CK_PhieuDoiTra_MaTheoNam CHECK (
    DATALENGTH(MaPhieuDoiTra) = 11 AND MaPhieuDoiTra COLLATE Latin1_General_100_BIN2
    LIKE 'DT[1-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9]' AND RIGHT(MaPhieuDoiTra, 5) <> '00000'
);
GO

-- Cập nhật giá vốn cho cơ sở dữ liệu đang sử dụng
IF COL_LENGTH(N'dbo.ChiTietHoaDon', N'GiaVonLucBan') IS NULL
    ALTER TABLE dbo.ChiTietHoaDon ADD GiaVonLucBan DECIMAL(19,2) NULL;
GO
UPDATE d SET GiaVonLucBan = COALESCE(g.DonGiaNhap, sp.GiaNhap)
FROM dbo.ChiTietHoaDon d
JOIN dbo.HoaDon h ON h.MaHoaDon=d.MaHoaDon
JOIN dbo.SanPham sp ON sp.MaSanPham=d.MaSanPham
OUTER APPLY (
    SELECT TOP (1) ct.DonGiaNhap
    FROM dbo.ChiTietPhieuNhapHang ct
    JOIN dbo.PhieuNhapHang pn ON pn.MaPhieuNhap=ct.MaPhieuNhap
    WHERE ct.MaSanPham=d.MaSanPham AND pn.TrangThai=N'Đã nhập'
      AND pn.NgayDuyet<=h.NgayThanhToan
    ORDER BY pn.NgayDuyet DESC, pn.MaPhieuNhap DESC
) g
WHERE h.TrangThaiThanhToan=N'Đã thanh toán' AND d.GiaVonLucBan IS NULL;
GO
