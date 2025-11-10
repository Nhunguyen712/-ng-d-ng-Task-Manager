USE QuanLyNhanSu;
GO

PRINT N'Đang thêm dữ liệu mẫu cho Quản lý nhân viên...';

-- Đảm bảo có nhân viên (nếu chưa có)
IF NOT EXISTS (SELECT 1 FROM NguoiDung WHERE ChucVu = N'Nhân viên')
BEGIN
    PRINT N'Thêm nhân viên mẫu...';
    INSERT INTO NguoiDung (HoTen, Email, ChucVu, TenDangNhap, MatKhau)
    VALUES
    (N'Trần Thị A', 'nhanvien.a@congty.com', N'Nhân viên', 'nhanvienA', '456'),
    (N'Lê Văn B', 'nhanvien.b@congty.com', N'Nhân viên', 'nhanvienB', '789'),
    (N'Phạm Thị C', 'nhanvien.c@congty.com', N'Nhân viên', 'nhanvienC', '101'),
    (N'Nguyễn Văn D', 'nhanvien.d@congty.com', N'Nhân viên', 'nhanvienD', '202');
    PRINT N'==> Đã thêm nhân viên mẫu.';
END
ELSE
BEGIN
    PRINT N'==> Đã có nhân viên trong database.';
END
GO

-- Đảm bảo có dự án (nếu chưa có)
IF NOT EXISTS (SELECT 1 FROM DuAn)
BEGIN
    PRINT N'Thêm dự án mẫu...';
    INSERT INTO DuAn (TenDuAn, MoTa)
    VALUES
    (N'Phát triển Website 2024', N'Xây dựng trang web TMĐT mới'),
    (N'Marketing Chiến dịch 10/10', N'Các hoạt động quảng bá cho sự kiện'),
    (N'Việc nội bộ', N'Các task chung không thuộc dự án nào');
    PRINT N'==> Đã thêm dự án mẫu.';
END
GO

-- Thêm nhiệm vụ mẫu cho nhân viên
-- Lấy ID của nhân viên đầu tiên
DECLARE @NhanVienA INT, @NhanVienB INT, @NhanVienC INT, @NhanVienD INT;
DECLARE @DuAn1 INT, @DuAn2 INT;

SELECT @NhanVienA = MaNguoiDung FROM NguoiDung WHERE Email = 'nhanvien.a@congty.com';
SELECT @NhanVienB = MaNguoiDung FROM NguoiDung WHERE Email = 'nhanvien.b@congty.com';
SELECT @NhanVienC = MaNguoiDung FROM NguoiDung WHERE Email = 'nhanvien.c@congty.com';
SELECT @NhanVienD = MaNguoiDung FROM NguoiDung WHERE Email = 'nhanvien.d@congty.com';

SELECT TOP 1 @DuAn1 = MaDuAn FROM DuAn WHERE TenDuAn LIKE N'%Website%';
SELECT TOP 1 @DuAn2 = MaDuAn FROM DuAn WHERE TenDuAn LIKE N'%Marketing%';

-- Xóa các nhiệm vụ cũ nếu có (tùy chọn)
-- DELETE FROM NhiemVu WHERE MaNguoiPhuTrach IN (@NhanVienA, @NhanVienB, @NhanVienC, @NhanVienD);

-- Thêm nhiệm vụ mẫu
IF @NhanVienA IS NOT NULL
BEGIN
    PRINT N'Thêm nhiệm vụ cho nhân viên A...';
    INSERT INTO NhiemVu (TieuDe, MoTa, MaNguoiPhuTrach, MaTrangThai, MaUuTien, HanChot, MaDuAn)
    VALUES
    (N'Thiết kế giao diện trang chủ', N'Thiết kế UI/UX cho trang chủ website mới', @NhanVienA, 1, 3, DATEADD(day, 5, GETDATE()), @DuAn1),
    (N'Viết code HTML/CSS', N'Chuyển đổi design thành code HTML/CSS responsive', @NhanVienA, 0, 2, DATEADD(day, 10, GETDATE()), @DuAn1),
    (N'Test và sửa lỗi', N'Kiểm thử và sửa các lỗi phát hiện được', @NhanVienA, 2, 1, DATEADD(day, -2, GETDATE()), @DuAn1);
END

IF @NhanVienB IS NOT NULL
BEGIN
    PRINT N'Thêm nhiệm vụ cho nhân viên B...';
    INSERT INTO NhiemVu (TieuDe, MoTa, MaNguoiPhuTrach, MaTrangThai, MaUuTien, HanChot, MaDuAn)
    VALUES
    (N'Viết nội dung quảng cáo', N'Soạn thảo nội dung cho chiến dịch marketing', @NhanVienB, 1, 3, DATEADD(day, 3, GETDATE()), @DuAn2),
    (N'Thiết kế banner quảng cáo', N'Thiết kế các banner cho Facebook, Google Ads', @NhanVienB, 0, 2, DATEADD(day, 7, GETDATE()), @DuAn2),
    (N'Phân tích hiệu quả quảng cáo', N'Thu thập và phân tích số liệu từ các kênh quảng cáo', @NhanVienB, 2, 1, DATEADD(day, -5, GETDATE()), @DuAn2);
END

IF @NhanVienC IS NOT NULL
BEGIN
    PRINT N'Thêm nhiệm vụ cho nhân viên C...';
    INSERT INTO NhiemVu (TieuDe, MoTa, MaNguoiPhuTrach, MaTrangThai, MaUuTien, HanChot, MaDuAn)
    VALUES
    (N'Cập nhật database', N'Cập nhật thông tin khách hàng vào hệ thống', @NhanVienC, 1, 2, DATEADD(day, 2, GETDATE()), NULL),
    (N'Chuẩn bị báo cáo tuần', N'Tổng hợp và chuẩn bị báo cáo công việc tuần này', @NhanVienC, 0, 3, DATEADD(day, 1, GETDATE()), NULL);
END

IF @NhanVienD IS NOT NULL
BEGIN
    PRINT N'Thêm nhiệm vụ cho nhân viên D...';
    INSERT INTO NhiemVu (TieuDe, MoTa, MaNguoiPhuTrach, MaTrangThai, MaUuTien, HanChot, MaDuAn)
    VALUES
    (N'Kiểm tra hệ thống', N'Kiểm tra và bảo trì hệ thống máy chủ', @NhanVienD, 2, 1, DATEADD(day, -1, GETDATE()), NULL),
    (N'Backup dữ liệu', N'Sao lưu dữ liệu định kỳ', @NhanVienD, 0, 2, DATEADD(day, 14, GETDATE()), NULL);
END

PRINT N'==> Đã thêm dữ liệu mẫu cho Quản lý nhân viên.';
PRINT N'';
PRINT N'Kiểm tra dữ liệu:';
SELECT 
    nd.HoTen AS N'Tên nhân viên',
    COUNT(nv.MaNhiemVu) AS N'Tổng công việc',
    SUM(CASE WHEN nv.MaTrangThai = 1 THEN 1 ELSE 0 END) AS N'Đang thực hiện',
    SUM(CASE WHEN nv.MaTrangThai = 2 THEN 1 ELSE 0 END) AS N'Đã hoàn thành'
FROM NguoiDung nd
LEFT JOIN NhiemVu nv ON nd.MaNguoiDung = nv.MaNguoiPhuTrach
WHERE nd.ChucVu = N'Nhân viên'
GROUP BY nd.MaNguoiDung, nd.HoTen
ORDER BY nd.HoTen;
GO

