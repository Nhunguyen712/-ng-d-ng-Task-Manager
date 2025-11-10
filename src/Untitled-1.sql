
USE QuanLyNhanSu;
GO


UPDATE NguoiDung
SET 
    Email = LTRIM(RTRIM(Email)),
    MatKhau = LTRIM(RTRIM(MatKhau));

GO

