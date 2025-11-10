import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NhanVienDAO {

    /**
     * Query 1: Lấy tất cả nhân viên cho sidebar (từ bảng NguoiDung)
     */
    public List<NhanVien> getAllNhanVien() {
        List<NhanVien> list = new ArrayList<>();
        String sql = "SELECT MaNguoiDung, HoTen, ChucVu, Email " +
                     "FROM NguoiDung " +
                     "WHERE ChucVu = N'Nhân viên' " +
                     "ORDER BY HoTen";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                NhanVien nv = new NhanVien();
                nv.setId(rs.getInt("MaNguoiDung"));
                nv.setTen(rs.getString("HoTen"));
                nv.setChucVu(rs.getString("ChucVu"));
                // Lấy phòng ban từ email hoặc để null nếu không có
                String email = rs.getString("Email");
                if (email != null && email.contains("@")) {
                    // Có thể extract phòng ban từ email domain hoặc để null
                    nv.setPhongBan(null); // Có thể thêm logic lấy phòng ban nếu có bảng riêng
                } else {
                    nv.setPhongBan(null);
                }
                list.add(nv);
            }
        } catch (SQLException e) {
            System.err.println("Lỗi khi lấy danh sách nhân viên: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Query 2: Lấy thông tin thống kê của 1 nhân viên (từ bảng NguoiDung và NhiemVu)
     */
    public NhanVienStats getNhanVienStats(int nhanVienId) {
        NhanVienStats stats = null;
        // Query đảm bảo luôn trả về thông tin nhân viên, kể cả khi không có task
        // Sử dụng subquery để đảm bảo luôn có ít nhất 1 row
        String sql = "SELECT " +
                     "    nd.HoTen AS ten, " +
                     "    nd.ChucVu, " +
                     "    COALESCE((SELECT COUNT(*) FROM NhiemVu WHERE MaNguoiPhuTrach = nd.MaNguoiDung), 0) AS tong_cong_viec, " +
                     "    COALESCE((SELECT COUNT(*) FROM NhiemVu nv2 " +
                     "              INNER JOIN TrangThai tt2 ON nv2.MaTrangThai = tt2.MaTrangThai " +
                     "              WHERE nv2.MaNguoiPhuTrach = nd.MaNguoiDung " +
                     "              AND (tt2.TenTrangThai LIKE N'%Đang làm%' OR tt2.TenTrangThai LIKE N'%Đang thực hiện%' OR tt2.MaTrangThai = 1)), 0) AS dang_thuc_hien, " +
                     "    COALESCE((SELECT COUNT(*) FROM NhiemVu nv3 " +
                     "              INNER JOIN TrangThai tt3 ON nv3.MaTrangThai = tt3.MaTrangThai " +
                     "              WHERE nv3.MaNguoiPhuTrach = nd.MaNguoiDung " +
                     "              AND (tt3.TenTrangThai LIKE N'%Hoàn thành%' OR tt3.TenTrangThai LIKE N'%Đã duyệt%' OR tt3.MaTrangThai = 2)), 0) AS da_hoan_thanh " +
                     "FROM NguoiDung nd " +
                     "WHERE nd.MaNguoiDung = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, nhanVienId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats = new NhanVienStats();
                    stats.setTen(rs.getString("ten"));
                    stats.setChucVu(rs.getString("ChucVu"));
                    // Tính thời gian làm từ số giờ ước tính (có thể cải thiện sau)
                    // Tạm thời tính từ số task đã hoàn thành * 8 giờ (ước tính)
                    int daHoanThanh = rs.getInt("da_hoan_thanh");
                    stats.setThoiGianLam(daHoanThanh * 8); // Ước tính mỗi task = 8 giờ
                    stats.setTongCongViec(rs.getInt("tong_cong_viec"));
                    stats.setDangThucHien(rs.getInt("dang_thuc_hien"));
                    stats.setDaHoanThanh(daHoanThanh);
                } else {
                    // Nếu không tìm thấy nhân viên, vẫn tạo stats rỗng để tránh lỗi
                    System.err.println("Không tìm thấy nhân viên với ID: " + nhanVienId);
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi khi lấy thống kê nhân viên ID " + nhanVienId + ": " + e.getMessage());
            e.printStackTrace();
        }
        return stats;
    }

    /**
     * Query 3: Lấy danh sách công việc chi tiết của 1 nhân viên (từ bảng NhiemVu)
     */
    public List<CongViec> getCongViecCuaNhanVien(int nhanVienId) {
        List<CongViec> list = new ArrayList<>();
        String sql = "SELECT nv.TieuDe AS ten_congviec, tt.TenTrangThai AS trangthai, nv.MoTa AS mota_phu " +
                     "FROM NhiemVu nv " +
                     "LEFT JOIN TrangThai tt ON nv.MaTrangThai = tt.MaTrangThai " +
                     "WHERE nv.MaNguoiPhuTrach = ? " +
                     "ORDER BY nv.HanChot DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, nhanVienId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CongViec cv = new CongViec();
                    cv.setTenCongViec(rs.getString("ten_congviec"));
                    cv.setTrangThai(rs.getString("trangthai") != null ? rs.getString("trangthai") : "Chưa xác định");
                    cv.setMoTaPhu(rs.getString("mota_phu") != null ? rs.getString("mota_phu") : "");
                    list.add(cv);
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi khi lấy công việc của nhân viên ID " + nhanVienId + ": " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }
    
    /**
     * Query 4: Lấy task đang làm của nhân viên (để hiển thị trên card)
     */
    public String getTaskDangLam(int nhanVienId) {
        String sql = "SELECT TOP 1 nv.TieuDe " +
                     "FROM NhiemVu nv " +
                     "LEFT JOIN TrangThai tt ON nv.MaTrangThai = tt.MaTrangThai " +
                     "WHERE nv.MaNguoiPhuTrach = ? " +
                     "AND (tt.TenTrangThai LIKE N'%Đang làm%' OR tt.TenTrangThai LIKE N'%Đang thực hiện%' OR tt.TenTrangThai LIKE N'%Cần làm%') " +
                     "ORDER BY nv.HanChot ASC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, nhanVienId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("TieuDe");
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi khi lấy task đang làm của nhân viên ID " + nhanVienId + ": " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
}