# Roadmap Phát Triển Tính Năng "Quản Lý Nhân Viên"

## ✅ Đã Hoàn Thành

### 1. **Cải thiện nút "Giao việc"**
- ✅ Tự động chọn nhân viên đang xem trong form giao việc
- ✅ Refresh dữ liệu sau khi giao việc thành công
- ✅ Validation: yêu cầu chọn nhân viên trước khi giao việc

### 2. **Filter theo phòng ban**
- ✅ Filter "TẤT CẢ" - hiển thị tất cả nhân viên
- ✅ Filter "MARKETING" - chỉ hiển thị nhân viên Marketing
- ✅ Filter "CÁC BAN KHÁC" - hiển thị nhân viên không thuộc Marketing
- ✅ UI cập nhật trạng thái filter button khi click

## 🚀 Tính Năng Cần Phát Triển Tiếp

### 3. **Form xem Profile chi tiết nhân viên** (Ưu tiên: Cao)
**Mục tiêu:** Hiển thị thông tin đầy đủ về nhân viên

**Tính năng:**
- Thông tin cá nhân: Họ tên, Email, Chức vụ, Phòng ban, Ngày vào làm
- Lịch sử công việc: Timeline các task đã làm, đang làm, đã hoàn thành
- Thống kê chi tiết: 
  - Số task theo từng tháng
  - Tỷ lệ hoàn thành đúng hạn
  - Đánh giá từ quản lý
- Biểu đồ hiệu suất: Line chart thể hiện xu hướng làm việc

**Cách mở:** Double-click vào card nhân viên hoặc nút "Xem chi tiết"

---

### 4. **Biểu đồ hiệu suất nhân viên** (Ưu tiên: Trung bình)
**Mục tiêu:** Trực quan hóa hiệu suất làm việc

**Tính năng:**
- Bar chart: So sánh số task hoàn thành giữa các nhân viên
- Pie chart: Phân bổ task theo trạng thái (Cần làm, Đang làm, Hoàn thành)
- Line chart: Xu hướng hoàn thành task theo thời gian
- Heatmap: Mức độ bận rộn theo ngày trong tuần

**Thư viện:** Có thể dùng JFreeChart hoặc tự vẽ với Graphics2D

---

### 5. **Export báo cáo CSV** (Ưu tiên: Trung bình)
**Mục tiêu:** Xuất dữ liệu để phân tích ngoài

**Tính năng:**
- Export danh sách nhân viên + thống kê
- Export lịch sử công việc của từng nhân viên
- Export báo cáo tổng hợp theo phòng ban
- Format CSV với encoding UTF-8 (hỗ trợ tiếng Việt)

**Vị trí:** Nút "Export CSV" ở góc trên bên phải

---

### 6. **CRUD Nhân viên** (Ưu tiên: Cao)
**Mục tiêu:** Quản lý thông tin nhân viên

**Tính năng:**
- **Thêm nhân viên mới:**
  - Form nhập: Họ tên, Email, Chức vụ, Phòng ban, Mật khẩu
  - Validation: Email unique, mật khẩu tối thiểu 6 ký tự
- **Sửa thông tin nhân viên:**
  - Form chỉnh sửa với dữ liệu hiện tại
  - Có thể đổi phòng ban, chức vụ
- **Xóa nhân viên:**
  - Xác nhận trước khi xóa
  - Xử lý foreign key (có thể chuyển task sang nhân viên khác)

**Vị trí:** Menu "Quản lý" > "Thêm/Sửa/Xóa nhân viên"

---

### 7. **Tìm kiếm nhân viên** (Ưu tiên: Thấp)
**Mục tiêu:** Tìm nhanh nhân viên trong danh sách

**Tính năng:**
- Search box ở đầu sidebar
- Tìm theo: Tên, Email, Phòng ban
- Real-time filtering khi gõ

---

### 8. **Sắp xếp nhân viên** (Ưu tiên: Thấp)
**Mục tiêu:** Sắp xếp danh sách theo tiêu chí

**Tính năng:**
- Sort by: Tên A-Z, Số task giảm dần, Tỷ lệ hoàn thành
- Dropdown "Sắp xếp" ở đầu sidebar

---

### 9. **Thống kê tổng hợp** (Ưu tiên: Trung bình)
**Mục tiêu:** Dashboard tổng quan về nhân viên

**Tính năng:**
- Tổng số nhân viên
- Số nhân viên đang bận (có task đang làm)
- Số nhân viên rảnh (không có task)
- Top 5 nhân viên hoàn thành nhiều task nhất
- Phân bổ nhân viên theo phòng ban

**Vị trí:** Tab "Tổng quan" ở đầu màn hình

---

### 10. **Đánh giá hiệu suất** (Ưu tiên: Thấp)
**Mục tiêu:** Quản lý đánh giá định kỳ

**Tính năng:**
- Form đánh giá: Điểm số (1-5), Nhận xét, Ngày đánh giá
- Lưu vào bảng `DanhGiaNhanVien` (cần tạo)
- Hiển thị lịch sử đánh giá trong profile
- Biểu đồ điểm số theo thời gian

---

## 📋 Database Schema Cần Bổ Sung

### Bảng `PhongBan` (nếu chưa có)
```sql
CREATE TABLE PhongBan (
    MaPhongBan INT PRIMARY KEY IDENTITY(1,1),
    TenPhongBan NVARCHAR(100) NOT NULL,
    MoTa NVARCHAR(500)
);
```

### Bảng `DanhGiaNhanVien` (cho tính năng đánh giá)
```sql
CREATE TABLE DanhGiaNhanVien (
    MaDanhGia INT PRIMARY KEY IDENTITY(1,1),
    MaNhanVien INT FOREIGN KEY REFERENCES NguoiDung(MaNguoiDung),
    MaNguoiDanhGia INT FOREIGN KEY REFERENCES NguoiDung(MaNguoiDung),
    DiemSo INT CHECK (DiemSo >= 1 AND DiemSo <= 5),
    NhanXet NVARCHAR(1000),
    NgayDanhGia DATETIME DEFAULT GETDATE()
);
```

### Cột `PhongBan` trong `NguoiDung` (nếu chưa có)
```sql
ALTER TABLE NguoiDung
ADD MaPhongBan INT FOREIGN KEY REFERENCES PhongBan(MaPhongBan);
```

---

## 🎯 Thứ Tự Ưu Tiên Phát Triển

1. **Giai đoạn 1 (Ngay):** ✅ Đã hoàn thành
   - Cải thiện nút Giao việc
   - Filter theo phòng ban

2. **Giai đoạn 2 (Tiếp theo):**
   - CRUD Nhân viên (#6)
   - Form Profile chi tiết (#3)

3. **Giai đoạn 3:**
   - Export CSV (#5)
   - Thống kê tổng hợp (#9)

4. **Giai đoạn 4:**
   - Biểu đồ hiệu suất (#4)
   - Tìm kiếm & Sắp xếp (#7, #8)

5. **Giai đoạn 5:**
   - Đánh giá hiệu suất (#10)

---

## 💡 Gợi Ý Cải Tiến UX

1. **Loading states:** Hiển thị loading khi load dữ liệu
2. **Toast notifications:** Thông báo thành công/lỗi khi CRUD
3. **Keyboard shortcuts:** 
   - `Ctrl+F`: Tìm kiếm
   - `Ctrl+N`: Thêm nhân viên mới
   - `Enter`: Giao việc
4. **Dark mode:** Đã có, nhưng có thể cải thiện thêm
5. **Responsive:** Điều chỉnh layout khi resize window

---

## 📝 Notes

- Tất cả tính năng cần hỗ trợ tiếng Việt
- Đảm bảo validation và error handling đầy đủ
- Cân nhắc performance khi có nhiều nhân viên (pagination)
- Backup database trước khi thêm tính năng mới

