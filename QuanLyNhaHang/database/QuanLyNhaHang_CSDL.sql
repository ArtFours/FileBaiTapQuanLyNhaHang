USE master;
GO
IF DB_ID('QuanLyNhaHang') IS NOT NULL
BEGIN
    ALTER DATABASE QuanLyNhaHang SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE QuanLyNhaHang;
END
GO
CREATE DATABASE QuanLyNhaHang;
GO
USE QuanLyNhaHang;
GO

--LoaiMonAn
CREATE TABLE LOAIMON (
    MaLoai  CHAR(5)       NOT NULL,
    TenLoai NVARCHAR(50)  NOT NULL,
    CONSTRAINT PK_LOAIMON PRIMARY KEY (MaLoai),
    CONSTRAINT UQ_LOAIMON_TenLoai UNIQUE (TenLoai)
);

--MonAn
CREATE TABLE MON (
    MaMon     CHAR(6)       NOT NULL,
    TenMon    NVARCHAR(100) NOT NULL,
    MaLoai    CHAR(5)       NOT NULL,
    DonGia    DECIMAL(12,0) NOT NULL,
    DonViTinh NVARCHAR(20)  NOT NULL CONSTRAINT DF_MON_DVT DEFAULT N'Phần',
    TrangThai NVARCHAR(20)  NOT NULL CONSTRAINT DF_MON_TT  DEFAULT N'Còn bán',
    CONSTRAINT PK_MON PRIMARY KEY (MaMon),
    CONSTRAINT FK_MON_LOAIMON FOREIGN KEY (MaLoai) REFERENCES LOAIMON(MaLoai),
    CONSTRAINT CK_MON_DonGia CHECK (DonGia > 0),
    CONSTRAINT CK_MON_TrangThai CHECK (TrangThai IN (N'Còn bán', N'Ngừng bán'))
);

--Ban
CREATE TABLE BAN (
    MaBan     CHAR(5)      NOT NULL,
    TenBan    NVARCHAR(30) NOT NULL,
    KhuVuc    NVARCHAR(30) NOT NULL,
    SoGhe     INT          NOT NULL,
    TrangThai NVARCHAR(20) NOT NULL CONSTRAINT DF_BAN_TT DEFAULT N'Trống',
    CONSTRAINT PK_BAN PRIMARY KEY (MaBan),
    CONSTRAINT UQ_BAN_TenBan UNIQUE (TenBan),
    CONSTRAINT CK_BAN_SoGhe CHECK (SoGhe > 0),
    CONSTRAINT CK_BAN_TrangThai CHECK (TrangThai IN (N'Trống', N'Có khách', N'Đã đặt'))
);

--NhanVien
CREATE TABLE NHANVIEN (
    MaNV        CHAR(6)       NOT NULL,
    HoTen       NVARCHAR(100) NOT NULL,
    GioiTinh    NVARCHAR(3)   NOT NULL,
    NgaySinh    DATE          NOT NULL,
    SoDienThoai VARCHAR(11)   NOT NULL,
    DiaChi      NVARCHAR(200) NULL,
    ChucVu      NVARCHAR(30)  NOT NULL,
    NgayVaoLam  DATE          NOT NULL CONSTRAINT DF_NV_NgayVaoLam DEFAULT GETDATE(),
    CONSTRAINT PK_NHANVIEN PRIMARY KEY (MaNV),
    CONSTRAINT UQ_NHANVIEN_SDT UNIQUE (SoDienThoai),
    CONSTRAINT CK_NHANVIEN_GioiTinh CHECK (GioiTinh IN (N'Nam', N'Nữ')),
    CONSTRAINT CK_NHANVIEN_ChucVu CHECK (ChucVu IN (N'Quản lý', N'Thu ngân', N'Phục vụ', N'Đầu bếp'))
);

--TAIKHOAN
CREATE TABLE TAIKHOAN (
    TenDangNhap VARCHAR(30)  NOT NULL,
    MatKhau     VARCHAR(100) NOT NULL,
    MaNV        CHAR(6)      NOT NULL,
    Quyen       NVARCHAR(20) NOT NULL CONSTRAINT DF_TK_Quyen DEFAULT N'Nhân viên',
    CONSTRAINT PK_TAIKHOAN PRIMARY KEY (TenDangNhap),
    CONSTRAINT UQ_TAIKHOAN_MaNV UNIQUE (MaNV),
    CONSTRAINT FK_TAIKHOAN_NHANVIEN FOREIGN KEY (MaNV) REFERENCES NHANVIEN(MaNV),
    CONSTRAINT CK_TAIKHOAN_Quyen CHECK (Quyen IN (N'Admin', N'Nhân viên'))
);

--KHACHHANG
CREATE TABLE KHACHHANG (
    MaKH        CHAR(6)       NOT NULL,
    HoTen       NVARCHAR(100) NOT NULL,
    SoDienThoai VARCHAR(11)   NOT NULL,
    DiaChi      NVARCHAR(200) NULL,
    DiemTichLuy INT           NOT NULL CONSTRAINT DF_KH_Diem DEFAULT 0,
    CONSTRAINT PK_KHACHHANG PRIMARY KEY (MaKH),
    CONSTRAINT UQ_KHACHHANG_SDT UNIQUE (SoDienThoai),
    CONSTRAINT CK_KHACHHANG_Diem CHECK (DiemTichLuy >= 0)
);

--DATBAN
CREATE TABLE DATBAN (
    MaDatBan  CHAR(7)       NOT NULL,
    MaKH      CHAR(6)       NOT NULL,
    MaBan     CHAR(5)       NOT NULL,
    NgayDat   DATE          NOT NULL,
    GioDen    TIME          NOT NULL,
    SoNguoi   INT           NOT NULL,
    TrangThai NVARCHAR(20)  NOT NULL CONSTRAINT DF_DB_TT DEFAULT N'Chờ nhận bàn',
    GhiChu    NVARCHAR(200) NULL,
    CONSTRAINT PK_DATBAN PRIMARY KEY (MaDatBan),
    CONSTRAINT FK_DATBAN_KHACHHANG FOREIGN KEY (MaKH)  REFERENCES KHACHHANG(MaKH),
    CONSTRAINT FK_DATBAN_BAN       FOREIGN KEY (MaBan) REFERENCES BAN(MaBan),
    CONSTRAINT CK_DATBAN_SoNguoi CHECK (SoNguoi > 0),
    CONSTRAINT CK_DATBAN_TrangThai CHECK (TrangThai IN (N'Chờ nhận bàn', N'Đã nhận bàn', N'Đã hủy'))
);

--HOADON
CREATE TABLE HOADON (
    MaHD      CHAR(7)       NOT NULL,
    MaBan     CHAR(5)       NOT NULL,
    MaNV      CHAR(6)       NOT NULL,
    MaKH      CHAR(6)       NULL,
    NgayLap   DATETIME      NOT NULL CONSTRAINT DF_HD_NgayLap DEFAULT GETDATE(),
    GiamGia   DECIMAL(5,2)  NOT NULL CONSTRAINT DF_HD_GiamGia DEFAULT 0,
    TongTien  DECIMAL(14,0) NOT NULL CONSTRAINT DF_HD_TongTien DEFAULT 0,
    TrangThai NVARCHAR(20)  NOT NULL CONSTRAINT DF_HD_TT DEFAULT N'Chưa thanh toán',
    CONSTRAINT PK_HOADON PRIMARY KEY (MaHD),
    CONSTRAINT FK_HOADON_BAN       FOREIGN KEY (MaBan) REFERENCES BAN(MaBan),
    CONSTRAINT FK_HOADON_NHANVIEN  FOREIGN KEY (MaNV)  REFERENCES NHANVIEN(MaNV),
    CONSTRAINT FK_HOADON_KHACHHANG FOREIGN KEY (MaKH)  REFERENCES KHACHHANG(MaKH),
    CONSTRAINT CK_HOADON_GiamGia CHECK (GiamGia BETWEEN 0 AND 100),
    CONSTRAINT CK_HOADON_TongTien CHECK (TongTien >= 0),
    CONSTRAINT CK_HOADON_TrangThai CHECK (TrangThai IN (N'Chưa thanh toán', N'Đã thanh toán'))
);

--CHITIETHOADON
CREATE TABLE CHITIETHOADON (
    MaHD    CHAR(7)       NOT NULL,
    MaMon   CHAR(6)       NOT NULL,
    SoLuong INT           NOT NULL,
    DonGia  DECIMAL(12,0) NOT NULL,
    CONSTRAINT PK_CTHD PRIMARY KEY (MaHD, MaMon),
    CONSTRAINT FK_CTHD_HOADON FOREIGN KEY (MaHD)  REFERENCES HOADON(MaHD) ON DELETE CASCADE,
    CONSTRAINT FK_CTHD_MON    FOREIGN KEY (MaMon) REFERENCES MON(MaMon),
    CONSTRAINT CK_CTHD_SoLuong CHECK (SoLuong > 0),
    CONSTRAINT CK_CTHD_DonGia CHECK (DonGia > 0)
);

--NGUYENLIEU
CREATE TABLE NGUYENLIEU (
    MaNL       CHAR(6)       NOT NULL,
    TenNL      NVARCHAR(100) NOT NULL,
    DonViTinh  NVARCHAR(20)  NOT NULL,
    SoLuongTon DECIMAL(10,2) NOT NULL CONSTRAINT DF_NL_Ton DEFAULT 0,
    CONSTRAINT PK_NGUYENLIEU PRIMARY KEY (MaNL),
    CONSTRAINT UQ_NGUYENLIEU_TenNL UNIQUE (TenNL),
    CONSTRAINT CK_NGUYENLIEU_Ton CHECK (SoLuongTon >= 0)
);

--CONGTHUC
CREATE TABLE CONGTHUC (
    MaMon   CHAR(6)       NOT NULL,
    MaNL    CHAR(6)       NOT NULL,
    SoLuong DECIMAL(10,2) NOT NULL,
    CONSTRAINT PK_CONGTHUC PRIMARY KEY (MaMon, MaNL),
    CONSTRAINT FK_CONGTHUC_MON       FOREIGN KEY (MaMon) REFERENCES MON(MaMon) ON DELETE CASCADE,
    CONSTRAINT FK_CONGTHUC_NGUYENLIEU FOREIGN KEY (MaNL) REFERENCES NGUYENLIEU(MaNL),
    CONSTRAINT CK_CONGTHUC_SoLuong CHECK (SoLuong > 0)
);
GO

-- DU LIEU MAU
INSERT INTO LOAIMON VALUES ('LM1', N'Khai vị'), ('LM2', N'Món chính'), ('LM3', N'Món lẩu'), ('LM4', N'Đồ uống'), ('LM5', N'Tráng miệng');

INSERT INTO MON (MaMon, TenMon, MaLoai, DonGia, DonViTinh) VALUES
('M0N1', N'Gỏi ngó sen tôm thịt', 'LM1', 85000,  N'Đĩa'),
('M0N2', N'Chả giò hải sản',      'LM1', 65000,  N'Đĩa'),
('M0N3', N'Cơm chiên dương châu', 'LM2', 70000,  N'Đĩa'),
('M0N4', N'Bò lúc lắc',           'LM2', 150000, N'Đĩa'),
('M0N5', N'Lẩu thái hải sản',     'LM3', 320000, N'Nồi'),
('M0N6', N'Trà đào cam sả',       'LM4', 35000,  N'Ly'),
('M0N7', N'Bia Tiger',            'LM4', 25000,  N'Lon'),
('M0N8', N'Chè khúc bạch',        'LM5', 30000,  N'Ly');

INSERT INTO BAN (MaBan, TenBan, KhuVuc, SoGhe) VALUES
('B1', N'Bàn 01', N'Tầng 1', 4), ('B2', N'Bàn 02', N'Tầng 1', 4),
('B3', N'Bàn 03', N'Tầng 1', 6), ('B4', N'Bàn 04', N'Tầng 2', 8),
('B5', N'VIP 01', N'Phòng VIP', 12);

INSERT INTO NHANVIEN (MaNV, HoTen, GioiTinh, NgaySinh, SoDienThoai, DiaChi, ChucVu) VALUES
('NV1', N'Trần Văn An',  N'Nam', '1990-05-12', '04354354343', N'Hà Nội', N'Quản lý'),
('NV2', N'Trần Thị Ánh',  N'Nữ',  '1998-08-20', '0898978787', N'Cà Mau', N'Thu ngân'),
('NV3', N'Lê Minh Dương',  N'Nam', '2000-01-15', '0296656446', N'Tuyên Quang', N'Phục vụ'),
('NV4', N'Phạm Thu Huỳnh',  N'Nữ',  '1995-11-02', '0786553543', N'TP HCM', N'Đầu bếp');

INSERT INTO TAIKHOAN VALUES
('NguyenDucToan',   '123456', 'NV1', N'Admin'),
('thungan', '123456', 'NV2', N'Nhân viên');

INSERT INTO KHACHHANG (MaKH, HoTen, SoDienThoai, DiaChi, DiemTichLuy) VALUES
('KH1', N'Hoàng Văn Tuấn', '0986544321', N'Hà Nội', 120),
('KH2', N'Vũ Thị Hoẹ',   '09765435210', N'Hà Nội', 40);

INSERT INTO DATBAN (MaDatBan, MaKH, MaBan, NgayDat, GioDen, SoNguoi, GhiChu) VALUES
('DB1', 'KH1', 'B5', '2026-11-01', '18:30', 10, N'Tiệc sinh nhật'),
('DB2', 'KH2', 'B2', '2026-11-02', '19:00', 4,  NULL);

INSERT INTO HOADON (MaHD, MaBan, MaNV, MaKH, NgayLap, GiamGia, TongTien, TrangThai) VALUES
('HD1', 'B1', 'NV2', 'KH1', '2026-10-28 19:15', 5, 0, N'Đã thanh toán'),
('HD2', 'B3', 'NV2', NULL,     '2026-10-29 12:10', 0, 0, N'Chưa thanh toán');

INSERT INTO CHITIETHOADON VALUES
('HD1', 'M0N1', 1, 85000), ('HD1', 'M0N4', 2, 150000), ('HD1', 'M0N6', 2, 35000),
('HD2', 'M0N5', 1, 320000), ('HD2', 'M0N7', 4, 25000);

--TongTien = tong(SoLuong*DonGia) * (1 - GiamGia/100)
UPDATE H SET TongTien = T.Tong * (1 - H.GiamGia/100)
FROM HOADON H JOIN (SELECT MaHD, SUM(SoLuong*DonGia) AS Tong FROM CHITIETHOADON GROUP BY MaHD) T ON H.MaHD = T.MaHD;

INSERT INTO NGUYENLIEU (MaNL, TenNL, DonViTinh, SoLuongTon) VALUES
('NL1', N'Thịt bò',  N'kg', 20), ('NL2', N'Tôm',  N'kg', 15),
('NL3', N'Gạo',      N'kg', 50), ('NL4', N'Trứng gà', N'quả', 200);

INSERT INTO CONGTHUC VALUES
('M0N1', 'NL2', 0.10), ('M0N3', 'NL3', 0.15), ('M0N3', 'NL4', 1),
('M0N4', 'NL1', 0.20), ('M0N5', 'NL2', 0.50);
GO
