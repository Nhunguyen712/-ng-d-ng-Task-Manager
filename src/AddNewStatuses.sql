-- Script để thêm các trạng thái mới và bảng lưu file đính kèm
USE QuanLyNhanSu;
GO

-- Thêm các trạng thái mới
PRINT N'Đang thêm các trạng thái mới...';

-- Kiểm tra và thêm trạng thái "Đã nộp" (Submitted)
IF NOT EXISTS (SELECT 1 FROM TrangThai WHERE MaTrangThai = 3)
BEGIN
    INSERT INTO TrangThai (MaTrangThai, TenTrangThai, MoTa)
    VALUES (3, N'Đã nộp (Submitted)', N'Task đã được nhân viên nộp báo cáo');
    PRINT N'==> Đã thêm trạng thái: Đã nộp (Submitted)';
END
ELSE
BEGIN
    PRINT N'==> Trạng thái "Đã nộp" đã tồn tại.';
END
GO

-- Kiểm tra và thêm trạng thái "Đã duyệt" (Approved)
IF NOT EXISTS (SELECT 1 FROM TrangThai WHERE MaTrangThai = 4)
BEGIN
    INSERT INTO TrangThai (MaTrangThai, TenTrangThai, MoTa)
    VALUES (4, N'Đã duyệt (Approved)', N'Task đã được quản lý duyệt');
    PRINT N'==> Đã thêm trạng thái: Đã duyệt (Approved)';
END
ELSE
BEGIN
    PRINT N'==> Trạng thái "Đã duyệt" đã tồn tại.';
END
GO

-- Kiểm tra và thêm trạng thái "Từ chối" (Rejected)
IF NOT EXISTS (SELECT 1 FROM TrangThai WHERE MaTrangThai = 5)
BEGIN
    INSERT INTO TrangThai (MaTrangThai, TenTrangThai, MoTa)
    VALUES (5, N'Từ chối (Rejected)', N'Task đã bị quản lý từ chối');
    PRINT N'==> Đã thêm trạng thái: Từ chối (Rejected)';
END
ELSE
BEGIN
    PRINT N'==> Trạng thái "Từ chối" đã tồn tại.';
END
GO

-- Tạo bảng lưu file đính kèm và ghi chú báo cáo
PRINT N'Đang tạo bảng BaoCaoNhiemVu...';
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[BaoCaoNhiemVu]') AND type in (N'U'))
BEGIN
    CREATE TABLE BaoCaoNhiemVu (
        MaBaoCao INT PRIMARY KEY IDENTITY(1,1),
        MaNhiemVu INT FOREIGN KEY REFERENCES NhiemVu(MaNhiemVu) ON DELETE CASCADE,
        MaNguoiNop INT FOREIGN KEY REFERENCES NguoiDung(MaNguoiDung),
        GhiChu NVARCHAR(MAX) NOT NULL,
        DuongDanFile NVARCHAR(500), -- Đường dẫn file đã upload
        TenFile NVARCHAR(255), -- Tên file gốc
        KichThuocFile BIGINT, -- Kích thước file (bytes)
        NgayNop DATETIME DEFAULT GETDATE(),
        MaNguoiDanhGia INT FOREIGN KEY REFERENCES NguoiDung(MaNguoiDung) NULL, -- Quản lý đánh giá
        DiemDanhGia INT NULL, -- Điểm đánh giá 1-5 sao
        NhanXet NVARCHAR(MAX) NULL, -- Nhận xét của quản lý
        TrangThaiDanhGia NVARCHAR(50) NULL, -- 'approved' hoặc 'rejected'
        NgayDanhGia DATETIME NULL
    );
    PRINT N'==> Đã tạo bảng BaoCaoNhiemVu.';
END
ELSE
BEGIN
    PRINT N'==> Bảng BaoCaoNhiemVu đã tồn tại.';
END
GO

PRINT N'HOÀN TẤT! Đã cập nhật database.';

