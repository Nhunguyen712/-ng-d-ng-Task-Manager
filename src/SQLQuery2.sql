
USE QuanLyNhanSu;
GO


PRINT N'Đang tạo bảng NguoiDung...';
CREATE TABLE NguoiDung (
    MaNguoiDung INT PRIMARY KEY IDENTITY(1,1), 
    HoTen NVARCHAR(100) NOT NULL,
    Email NVARCHAR(100) UNIQUE NOT NULL,      
    ChucVu NVARCHAR(50)
);
PRINT N'==> Đã tạo bảng NguoiDung.';
GO

PRINT N'Đang tạo bảng TrangThai...';
CREATE TABLE TrangThai (
    MaTrangThai INT PRIMARY KEY,              
    TenTrangThai NVARCHAR(50) NOT NULL,
    MoTa NVARCHAR(200)
);
PRINT N'==> Đã tạo bảng TrangThai.';
GO


PRINT N'Đang tạo bảng DoUuTien...';
CREATE TABLE DoUuTien (
    MaUuTien INT PRIMARY KEY,                
    TenUuTien NVARCHAR(50) NOT NULL
);
PRINT N'==> Đã tạo bảng DoUuTien.';
GO


PRINT N'Đang tạo bảng DuAn...';
CREATE TABLE DuAn (
    MaDuAn INT PRIMARY KEY IDENTITY(1,1),
    TenDuAn NVARCHAR(150) NOT NULL,
    MoTa NVARCHAR(500)
);
PRINT N'==> Đã tạo bảng DuAn.';
GO


PRINT N'Đang tạo bảng NhiemVu (bản cải tiến)...';
CREATE TABLE NhiemVu (
    MaNhiemVu INT PRIMARY KEY IDENTITY(1,1),
    TieuDe NVARCHAR(255) NOT NULL,
    MoTa NVARCHAR(MAX),                      


    MaDuAn INT FOREIGN KEY REFERENCES DuAn(MaDuAn) ON DELETE SET NULL, 
    

    MaNguoiPhuTrach INT FOREIGN KEY REFERENCES NguoiDung(MaNguoiDung),
    

    MaTrangThai INT FOREIGN KEY REFERENCES TrangThai(MaTrangThai),
    

    MaUuTien INT FOREIGN KEY REFERENCES DoUuTien(MaUuTien),
    

    HanChot DATETIME,
    
    NgayTao DATETIME DEFAULT GETDATE(),      
    
 
    NgayHoanThanh DATETIME NULL             
);
PRINT N'==> Đã tạo bảng NhiemVu.';
GO


PRINT N'Đang tạo bảng BinhLuan...';
CREATE TABLE BinhLuan (
    MaBinhLuan INT PRIMARY KEY IDENTITY(1,1),
    

    MaNhiemVu INT FOREIGN KEY REFERENCES NhiemVu(MaNhiemVu) ON DELETE CASCADE,
    
    
    MaNguoiViet INT FOREIGN KEY REFERENCES NguoiDung(MaNguoiDung),
    
    NoiDung NVARCHAR(1000) NOT NULL,
    NgayViet DATETIME DEFAULT GETDATE()
);
PRINT N'==> Đã tạo bảng BinhLuan.';
GO


PRINT N'Đang thêm dữ liệu mẫu vào các bảng danh mục...';


INSERT INTO TrangThai (MaTrangThai, TenTrangThai, MoTa)
VALUES
(0, N'Cần làm (To Do)', N'Các task chưa được bắt đầu'),
(1, N'Đang làm (In Progress)', N'Các task đang được xử lý'),
(2, N'Hoàn thành (Done)', N'Các task đã làm xong');


INSERT INTO DoUuTien (MaUuTien, TenUuTien)
VALUES
(1, N'Thấp'),
(2, N'Trung bình'),
(3, N'Cao');

INSERT INTO NguoiDung (HoTen, Email, ChucVu)
VALUES
(N'Nguyễn Văn Quản Lý', 'manager@congty.com', N'Quản lý'),
(N'Trần Thị A', 'nhanvien.a@congty.com', N'Nhân viên'),
(N'Lê Văn B', 'nhanvien.b@congty.com', N'Nhân viên');


INSERT INTO DuAn (TenDuAn, MoTa)
VALUES
(N'Phát triển Website 2024', N'Xây dựng trang web TMĐT mới'),
(N'Marketing Chiến dịch 10/10', N'Các hoạt động quảng bá cho sự kiện'),
(N'Việc nội bộ', N'Các task chung không thuộc dự án nào');

PRINT N'==> Đã thêm dữ liệu mẫu.';
GO

PRINT N'Đang thêm cột TenDangNhap...';
ALTER TABLE NguoiDung
ADD TenDangNhap NVARCHAR(100) NULL; 
GO


PRINT N'Đang thêm cột MatKhau (văn bản thô)...';
ALTER TABLE NguoiDung
ADD MatKhau NVARCHAR(100) NULL; 
GO


UPDATE NguoiDung 
SET TenDangNhap = 'manager', MatKhau = '123' 
WHERE MaNguoiDung = 1; 

UPDATE NguoiDung 
SET TenDangNhap = 'nhanvienA', MatKhau = '456' 
WHERE MaNguoiDung = 2;

UPDATE NguoiDung 
SET TenDangNhap = 'nhanvienB', MatKhau = '789' 
WHERE MaNguoiDung = 3;
GO

PRINT N'Đang thêm ràng buộc NOT NULL cho TenDangNhap...';
ALTER TABLE NguoiDung
ALTER COLUMN TenDangNhap NVARCHAR(100) NOT NULL;
GO

PRINT N'Đang thêm ràng buộc UNIQUE cho TenDangNhap...';
ALTER TABLE NguoiDung
ADD CONSTRAINT UQ_TenDangNhap UNIQUE(TenDangNhap);
GO

PRINT N'HOÀN TẤT! Đã cập nhật bảng NguoiDung.';