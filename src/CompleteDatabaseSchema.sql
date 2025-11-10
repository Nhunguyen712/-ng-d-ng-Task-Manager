
USE QuanLyNhanSu;
GO


PRINT N'Đang tạo bảng TinNhan...';
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[TinNhan]') AND type in (N'U'))
BEGIN
    CREATE TABLE TinNhan (
        MaTinNhan INT PRIMARY KEY IDENTITY(1,1),
        MaNguoiGui INT FOREIGN KEY REFERENCES NguoiDung(MaNguoiDung),
        MaNguoiNhan INT FOREIGN KEY REFERENCES NguoiDung(MaNguoiDung),
        TieuDe NVARCHAR(255) NOT NULL,
        NoiDung NVARCHAR(MAX) NOT NULL,
        DaDoc BIT DEFAULT 0, -- Đã đọc chưa
        NgayGui DATETIME DEFAULT GETDATE(),
        MaNhiemVu INT FOREIGN KEY REFERENCES NhiemVu(MaNhiemVu) NULL, -- Liên kết với task (nếu có)
        LoaiTinNhan NVARCHAR(50) DEFAULT 'thong_bao' -- 'thong_bao', 'yeu_cau', 'phan_hoi'
    );
    PRINT N'==> Đã tạo bảng TinNhan.';
END
ELSE
BEGIN
    PRINT N'==> Bảng TinNhan đã tồn tại.';
END
GO

-- ========================================================
-- 2. BẢNG WORKSPACE (Không gian làm việc)
-- ========================================================
PRINT N'Đang tạo bảng Workspace...';
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[Workspace]') AND type in (N'U'))
BEGIN
    CREATE TABLE Workspace (
        MaWorkspace INT PRIMARY KEY IDENTITY(1,1),
        TenWorkspace NVARCHAR(150) NOT NULL,
        MoTa NVARCHAR(500),
        MaNguoiTao INT FOREIGN KEY REFERENCES NguoiDung(MaNguoiDung),
        NgayTao DATETIME DEFAULT GETDATE(),
        MauSac NVARCHAR(7) DEFAULT '#6366F1' -- Màu hex cho workspace
    );
    PRINT N'==> Đã tạo bảng Workspace.';
END
ELSE
BEGIN
    PRINT N'==> Bảng Workspace đã tồn tại.';
END
GO

-- ========================================================
-- 3. BẢNG THÀNH VIÊN WORKSPACE
-- ========================================================
PRINT N'Đang tạo bảng WorkspaceThanhVien...';
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[WorkspaceThanhVien]') AND type in (N'U'))
BEGIN
    CREATE TABLE WorkspaceThanhVien (
        MaWorkspace INT FOREIGN KEY REFERENCES Workspace(MaWorkspace) ON DELETE CASCADE,
        MaNguoiDung INT FOREIGN KEY REFERENCES NguoiDung(MaNguoiDung) ON DELETE CASCADE,
        VaiTro NVARCHAR(50) DEFAULT 'member', -- 'owner', 'admin', 'member'
        NgayThamGia DATETIME DEFAULT GETDATE(),
        PRIMARY KEY (MaWorkspace, MaNguoiDung)
    );
    PRINT N'==> Đã tạo bảng WorkspaceThanhVien.';
END
ELSE
BEGIN
    PRINT N'==> Bảng WorkspaceThanhVien đã tồn tại.';
END
GO

-- ========================================================
-- 4. BẢNG FAVORITES (Yêu thích)
-- ========================================================
PRINT N'Đang tạo bảng YeuThich...';
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[YeuThich]') AND type in (N'U'))
BEGIN
    CREATE TABLE YeuThich (
        MaYeuThich INT PRIMARY KEY IDENTITY(1,1),
        MaNguoiDung INT FOREIGN KEY REFERENCES NguoiDung(MaNguoiDung) ON DELETE CASCADE,
        MaNhiemVu INT FOREIGN KEY REFERENCES NhiemVu(MaNhiemVu) ON DELETE CASCADE,
        NgayThem DATETIME DEFAULT GETDATE(),
        UNIQUE(MaNguoiDung, MaNhiemVu) -- Mỗi user chỉ có thể yêu thích 1 task 1 lần
    );
    PRINT N'==> Đã tạo bảng YeuThich.';
END
ELSE
BEGIN
    PRINT N'==> Bảng YeuThich đã tồn tại.';
END
GO

-- ========================================================
-- 5. BẢNG TASK ASSIGNMENT (Phân công nhiệm vụ - mở rộng)
-- ========================================================
PRINT N'Đang thêm cột vào bảng NhiemVu...';
IF NOT EXISTS (SELECT * FROM sys.columns WHERE object_id = OBJECT_ID(N'[dbo].[NhiemVu]') AND name = 'MaNguoiGiao')
BEGIN
    ALTER TABLE NhiemVu
    ADD MaNguoiGiao INT FOREIGN KEY REFERENCES NguoiDung(MaNguoiDung) NULL; -- Người giao việc
    PRINT N'==> Đã thêm cột MaNguoiGiao vào NhiemVu.';
END
ELSE
BEGIN
    PRINT N'==> Cột MaNguoiGiao đã tồn tại.';
END
GO

IF NOT EXISTS (SELECT * FROM sys.columns WHERE object_id = OBJECT_ID(N'[dbo].[NhiemVu]') AND name = 'CanDuyet')
BEGIN
    ALTER TABLE NhiemVu
    ADD CanDuyet BIT DEFAULT 0; -- Task có cần duyệt không
    PRINT N'==> Đã thêm cột CanDuyet vào NhiemVu.';
END
ELSE
BEGIN
    PRINT N'==> Cột CanDuyet đã tồn tại.';
END
GO

-- ========================================================
-- 6. BẢNG TASK HISTORY (Lịch sử thay đổi task)
-- ========================================================
PRINT N'Đang tạo bảng LichSuNhiemVu...';
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[LichSuNhiemVu]') AND type in (N'U'))
BEGIN
    CREATE TABLE LichSuNhiemVu (
        MaLichSu INT PRIMARY KEY IDENTITY(1,1),
        MaNhiemVu INT FOREIGN KEY REFERENCES NhiemVu(MaNhiemVu) ON DELETE CASCADE,
        MaNguoiThucHien INT FOREIGN KEY REFERENCES NguoiDung(MaNguoiDung),
        HanhDong NVARCHAR(100) NOT NULL, -- 'created', 'updated', 'status_changed', 'assigned', etc.
        ChiTiet NVARCHAR(MAX), -- Chi tiết thay đổi (JSON hoặc text)
        NgayThucHien DATETIME DEFAULT GETDATE()
    );
    PRINT N'==> Đã tạo bảng LichSuNhiemVu.';
END
ELSE
BEGIN
    PRINT N'==> Bảng LichSuNhiemVu đã tồn tại.';
END
GO

-- ========================================================
-- 7. BẢNG TASK TAGS (Nhãn/Tag cho task)
-- ========================================================
PRINT N'Đang tạo bảng Nhan...';
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[Nhan]') AND type in (N'U'))
BEGIN
    CREATE TABLE Nhan (
        MaNhan INT PRIMARY KEY IDENTITY(1,1),
        TenNhan NVARCHAR(50) NOT NULL UNIQUE,
        MauSac NVARCHAR(7) DEFAULT '#6366F1', -- Màu hex
        MoTa NVARCHAR(200)
    );
    PRINT N'==> Đã tạo bảng Nhan.';
END
ELSE
BEGIN
    PRINT N'==> Bảng Nhan đã tồn tại.';
END
GO

PRINT N'Đang tạo bảng NhiemVuNhan...';
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[NhiemVuNhan]') AND type in (N'U'))
BEGIN
    CREATE TABLE NhiemVuNhan (
        MaNhiemVu INT FOREIGN KEY REFERENCES NhiemVu(MaNhiemVu) ON DELETE CASCADE,
        MaNhan INT FOREIGN KEY REFERENCES Nhan(MaNhan) ON DELETE CASCADE,
        PRIMARY KEY (MaNhiemVu, MaNhan)
    );
    PRINT N'==> Đã tạo bảng NhiemVuNhan.';
END
ELSE
BEGIN
    PRINT N'==> Bảng NhiemVuNhan đã tồn tại.';
END
GO

-- ========================================================
-- 8. BẢNG TASK DEPENDENCIES (Phụ thuộc giữa các task)
-- ========================================================
PRINT N'Đang tạo bảng PhuThuocNhiemVu...';
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[PhuThuocNhiemVu]') AND type in (N'U'))
BEGIN
    CREATE TABLE PhuThuocNhiemVu (
        MaNhiemVuCha INT FOREIGN KEY REFERENCES NhiemVu(MaNhiemVu) ON DELETE CASCADE,
        MaNhiemVuCon INT FOREIGN KEY REFERENCES NhiemVu(MaNhiemVu) ON DELETE CASCADE,
        LoaiPhuThuoc NVARCHAR(50) DEFAULT 'finish_to_start', -- 'finish_to_start', 'start_to_start', etc.
        PRIMARY KEY (MaNhiemVuCha, MaNhiemVuCon),
        CHECK (MaNhiemVuCha != MaNhiemVuCon) 
    );
    PRINT N'==> Đã tạo bảng PhuThuocNhiemVu.';
END
ELSE
BEGIN
    PRINT N'==> Bảng PhuThuocNhiemVu đã tồn tại.';
END
GO

-- ========================================================
-- 9. BẢNG TASK CHECKLIST (Danh sách công việc con)
-- ========================================================
PRINT N'Đang tạo bảng ChecklistItem...';
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[ChecklistItem]') AND type in (N'U'))
BEGIN
    CREATE TABLE ChecklistItem (
        MaChecklist INT PRIMARY KEY IDENTITY(1,1),
        MaNhiemVu INT FOREIGN KEY REFERENCES NhiemVu(MaNhiemVu) ON DELETE CASCADE,
        NoiDung NVARCHAR(500) NOT NULL,
        DaHoanThanh BIT DEFAULT 0,
        ThuTu INT DEFAULT 0, -- Thứ tự hiển thị
        NgayTao DATETIME DEFAULT GETDATE()
    );
    PRINT N'==> Đã tạo bảng ChecklistItem.';
END
ELSE
BEGIN
    PRINT N'==> Bảng ChecklistItem đã tồn tại.';
END
GO

-- ========================================================
-- 10. BẢNG NOTIFICATIONS (Thông báo hệ thống)
-- ========================================================
PRINT N'Đang tạo bảng ThongBao...';
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[ThongBao]') AND type in (N'U'))
BEGIN
    CREATE TABLE ThongBao (
        MaThongBao INT PRIMARY KEY IDENTITY(1,1),
        MaNguoiNhan INT FOREIGN KEY REFERENCES NguoiDung(MaNguoiDung) ON DELETE CASCADE,
        TieuDe NVARCHAR(255) NOT NULL,
        NoiDung NVARCHAR(MAX),
        LoaiThongBao NVARCHAR(50) DEFAULT 'info', -- 'info', 'warning', 'error', 'success'
        DaDoc BIT DEFAULT 0,
        NgayTao DATETIME DEFAULT GETDATE(),
        MaNhiemVu INT FOREIGN KEY REFERENCES NhiemVu(MaNhiemVu) ON DELETE SET NULL
    );
    PRINT N'==> Đã tạo bảng ThongBao.';
END
ELSE
BEGIN
    PRINT N'==> Bảng ThongBao đã tồn tại.';
END
GO

-- ========================================================
-- 11. THÊM DỮ LIỆU MẪU
-- ========================================================
PRINT N'Đang thêm dữ liệu mẫu...';

-- Thêm workspace mẫu
IF NOT EXISTS (SELECT 1 FROM Workspace WHERE TenWorkspace = N'Workspace Mặc định')
BEGIN
    INSERT INTO Workspace (TenWorkspace, MoTa, MaNguoiTao, MauSac)
    VALUES (N'Workspace Mặc định', N'Không gian làm việc chính', 1, '#6366F1');
    
    -- Thêm thành viên vào workspace
    INSERT INTO WorkspaceThanhVien (MaWorkspace, MaNguoiDung, VaiTro)
    SELECT 1, MaNguoiDung, CASE WHEN ChucVu = N'Quản lý' THEN 'owner' ELSE 'member' END
    FROM NguoiDung;
    
    PRINT N'==> Đã tạo workspace mẫu.';
END
GO

-- Thêm nhãn mẫu
IF NOT EXISTS (SELECT 1 FROM Nhan WHERE TenNhan = N'Quan trọng')
BEGIN
    INSERT INTO Nhan (TenNhan, MauSac, MoTa) VALUES
    (N'Quan trọng', '#F44336', N'Task quan trọng cần ưu tiên'),
    (N'Khẩn cấp', '#FF9800', N'Task cần hoàn thành gấp'),
    (N'Đang xem xét', '#2196F3', N'Task đang được xem xét'),
    (N'Hoàn thành', '#4CAF50', N'Task đã hoàn thành');
    PRINT N'==> Đã thêm nhãn mẫu.';
END
GO

PRINT N'HOÀN TẤT! Đã cập nhật database schema.';

