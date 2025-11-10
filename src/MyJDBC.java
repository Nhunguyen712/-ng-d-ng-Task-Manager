// Tên file: MyJDBC.java
import java.sql.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList; 
import java.util.List; 

public class MyJDBC {

    // --- CẤU HÌNH KẾT NỐI (SQL Authentication) ---
    private final String serverName = "MAIINOSAKA\\SQLEXPRESS"; 
    private final String dbName = "QuanLyNhanSu";           
    private final String dbUser = "java_app_user";          
    private final String dbPassword = "Password123!";       
    
    private final String connectionUrl = String.format(
        "jdbc:sqlserver://%s;databaseName=%s;encrypt=true;trustServerCertificate=true",
        serverName, dbName
    );

    // ========================================================
    // PHẦN 1: LOGIC ĐĂNG NHẬP (READ)
    // ========================================================

    /**
     * Phương thức 1: Kiểm tra Đăng nhập và LẤY VAI TRÒ (ChucVu)
     */
    public String kiemTraDangNhapBangEmail(String email, String matKhau) {
        String sql = "SELECT ChucVu FROM NguoiDung WHERE Email = ? AND MatKhau = ?";
        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, email);
            pstmt.setString(2, matKhau);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("ChucVu"); 
                }
            }
        } catch (SQLException e) {
            System.out.println("Lỗi khi giao tiếp với CSDL.");
            e.printStackTrace();
        }
        return null; 
    }
    
    /**
     * Phương thức 1b: Kiểm tra Đăng nhập bằng TenDangNhap (cho Quản lý)
     */
    public String kiemTraDangNhapBangTenDangNhap(String tenDangNhap, String matKhau) {
        String sql = "SELECT ChucVu FROM NguoiDung WHERE TenDangNhap = ? AND MatKhau = ?";
        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, tenDangNhap);
            pstmt.setString(2, matKhau);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("ChucVu"); 
                }
            }
        } catch (SQLException e) {
            System.out.println("Lỗi khi giao tiếp với CSDL.");
            e.printStackTrace();
        }
        return null; 
    }
    
    /**
     * Phương thức 1c: Lấy thông tin user (HoTen) từ Email
     */
    public String getHoTenByEmail(String email) {
        String sql = "SELECT HoTen FROM NguoiDung WHERE Email = ?";
        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, email);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("HoTen"); 
                }
            }
        } catch (SQLException e) {
            System.out.println("Lỗi khi giao tiếp với CSDL.");
            e.printStackTrace();
        }
        return null; 
    }
    
    /**
     * Phương thức 1d: Lấy thông tin user (HoTen) từ TenDangNhap
     */
    public String getHoTenByTenDangNhap(String tenDangNhap) {
        String sql = "SELECT HoTen FROM NguoiDung WHERE TenDangNhap = ?";
        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, tenDangNhap);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("HoTen"); 
                }
            }
        } catch (SQLException e) {
            System.out.println("Lỗi khi giao tiếp với CSDL.");
            e.printStackTrace();
        }
        return null; 
    }

    // ========================================================
    // PHẦN 2: LOGIC LẤY DỮ LIỆU CHUNG & LỌC (READ, FILTER)
    // ========================================================
    
    /**
     * Hàm 2: Lấy danh sách Task cho Giao diện Báo cáo (Có tùy chọn Lọc/Tìm kiếm)
     */
    public List<TaskCardData> getTatCaNhiemVu(String searchKey, String trangThaiLoc, String uuTienLoc, String sortBy) throws SQLException {
        
        List<TaskCardData> taskList = new ArrayList<>();
        
        // Cần MaTrangThai nếu có lọc
        Integer maTrangThaiLoc = null;
        if (trangThaiLoc != null && !trangThaiLoc.trim().isEmpty() && !trangThaiLoc.equals("Tất cả")) {
            maTrangThaiLoc = getMaTrangThai(trangThaiLoc);
        }
        
        // Cần MaUuTien nếu có lọc
        Integer maUuTienLoc = null;
        if (uuTienLoc != null && !uuTienLoc.trim().isEmpty() && !uuTienLoc.equals("Tất cả")) {
            maUuTienLoc = getMaUuTien(uuTienLoc);
        }
        
        String sql = "SELECT nv.MaNhiemVu, nv.TieuDe, nv.MoTa, nd.HoTen AS TenNguoiPhuTrach, du.TenUuTien, tt.TenTrangThai, nv.HanChot, nv.NgayHoanThanh " +
                     "FROM NhiemVu nv " +
                     "LEFT JOIN NguoiDung nd ON nv.MaNguoiPhuTrach = nd.MaNguoiDung " +
                     "LEFT JOIN DoUuTien du ON nv.MaUuTien = du.MaUuTien " +
                     "LEFT JOIN TrangThai tt ON nv.MaTrangThai = tt.MaTrangThai " +
                     "WHERE 1=1 "; 

        // === LÔ GIC LỌC/TÌM KIẾM ===
        List<Object> params = new ArrayList<>();
        
        if (searchKey != null && !searchKey.trim().isEmpty()) {
            sql += " AND nv.TieuDe LIKE ? ";
            params.add("%" + searchKey.trim() + "%");
        }
        
        if (maTrangThaiLoc != null) {
            sql += " AND nv.MaTrangThai = ? ";
            params.add(maTrangThaiLoc);
        }
        
        if (maUuTienLoc != null) {
            sql += " AND nv.MaUuTien = ? ";
            params.add(maUuTienLoc);
        }
        // ===============================================================
        
        // Sắp xếp theo deadline
        if (sortBy != null && sortBy.equals("ASC")) {
            sql += " ORDER BY nv.HanChot ASC";
        } else {
        sql += " ORDER BY nv.HanChot DESC"; 
        } 

        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }
            
            try(ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    
                    String tenTrangThai = rs.getString("TenTrangThai");
                    Timestamp hanChotTS = rs.getTimestamp("HanChot");

                    String mauTrangThaiHex;
                    if (tenTrangThai != null && tenTrangThai.equals("Hoàn thành (Done)")) {
                        mauTrangThaiHex = "#00d26a"; 
                    } else if (tenTrangThai != null && tenTrangThai.equals("Đang làm (In Progress)")) {
                        mauTrangThaiHex = "#ffcc00"; 
                    } else {
                        mauTrangThaiHex = "#808080"; // Cần làm (To Do)
                    }
                    
                    String hanChot = hanChotTS != null ? 
                                     hanChotTS.toLocalDateTime().format(DateTimeFormatter.ofPattern("d/MM/yyyy HH:mm")) : "N/A";

                    TaskCardData task = new TaskCardData(
                        rs.getInt("MaNhiemVu"), 
                        rs.getString("TieuDe"), 
                        rs.getString("MoTa"), 
                        tenTrangThai, 
                        mauTrangThaiHex, 
                        rs.getString("TenUuTien"), 
                        rs.getString("TenNguoiPhuTrach"), 
                        hanChot, 
                        (rs.getTimestamp("NgayHoanThanh") != null)
                    );
                    
                    taskList.add(task);
                }
            }
        }
        return taskList; 
    }
    
    /**
     * Hàm 2b: Overload tương thích ngược (chỉ có searchKey và trangThaiLoc)
     */
    public List<TaskCardData> getTatCaNhiemVu(String searchKey, String trangThaiLoc) throws SQLException {
        return getTatCaNhiemVu(searchKey, trangThaiLoc, null, null);
    }
    
    /**
     * Phương thức 3: Lấy Task cho Dashboard (chỉ lấy Task hôm nay)
     */
    public List<DashboardTask> getTodayTasks() throws SQLException {
        List<DashboardTask> tasks = new ArrayList<>();
        
        String sql = "SELECT nv.TieuDe, ut.TenUuTien, nv.HanChot " +
                     "FROM NhiemVu nv " + 
                     "JOIN DoUuTien ut ON nv.MaUuTien = ut.MaUuTien " +
                     "WHERE CAST(nv.HanChot AS DATE) = CAST(GETDATE() AS DATE) " +
                     "ORDER BY nv.HanChot ASC";
        
        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                String tieuDe = rs.getString("TieuDe");
                String tenUuTien = rs.getString("TenUuTien"); // Đổi tên biến để khớp với constructor
                Timestamp hanChotTS = rs.getTimestamp("HanChot"); 

                String mauUuTienHex;
                if (tenUuTien != null && tenUuTien.equals("Cao")) {
                    mauUuTienHex = "#FF5722"; 
                } else if (tenUuTien != null && tenUuTien.equals("Trung bình")) {
                    mauUuTienHex = "#FFD700"; 
                } else {
                    mauUuTienHex = "#787878";
                }

                String thoiGian = "N/A";
                if (hanChotTS != null) { 
                    thoiGian = hanChotTS.toLocalDateTime().format(DateTimeFormatter.ofPattern("HH:mm dd/MM"));
                }
                
                // Sử dụng DashboardTask từ file riêng (constructor: tieuDe, tenUuTien, mauUuTienHex, thoiGian)
                tasks.add(new DashboardTask(tieuDe, tenUuTien, mauUuTienHex, thoiGian));
            }
        }
        return tasks;
    }
    
    /**
     * Hàm 4: Đếm tổng số Task đang Quá hạn (chưa hoàn thành)
     */
    public int getOverdueTaskCount() throws SQLException {
        String sql = "SELECT COUNT(MaNhiemVu) AS OverdueCount " +
                     "FROM NhiemVu " +
                     "WHERE HanChot < GETDATE() AND MaTrangThai != 2";

        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("OverdueCount");
            }
        }
        return 0;
    }

    /**
     * Hàm 5: Đếm TỔNG SỐ Task trong hệ thống (Đơn giản)
     */
    public int getTotalTaskCount() throws SQLException {
        String sql = "SELECT COUNT(MaNhiemVu) AS TotalCount FROM NhiemVu";

        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("TotalCount");
            }
        }
        return 0;
    }
    
    /**
     * Hàm 6: Đếm số Task hôm nay (deadline hôm nay)
     */
    public int getTodayTaskCount() throws SQLException {
        String sql = "SELECT COUNT(MaNhiemVu) AS TodayCount " +
                     "FROM NhiemVu " +
                     "WHERE CAST(HanChot AS DATE) = CAST(GETDATE() AS DATE)";

        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("TodayCount");
            }
        }
        return 0;
    }
    
    /**
     * Hàm 7: Đếm số Task đã hoàn thành hôm nay
     */
    public int getCompletedTodayCount() throws SQLException {
        String sql = "SELECT COUNT(MaNhiemVu) AS CompletedCount " +
                     "FROM NhiemVu " +
                     "WHERE MaTrangThai = 2 " + // Hoàn thành
                     "AND CAST(NgayHoanThanh AS DATE) = CAST(GETDATE() AS DATE)";

        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("CompletedCount");
            }
        }
        return 0;
    }
    
    /**
     * Hàm 8: Đếm số Task đang thực hiện (In Progress)
     */
    public int getInProgressTaskCount() throws SQLException {
        String sql = "SELECT COUNT(MaNhiemVu) AS InProgressCount " +
                     "FROM NhiemVu " +
                     "WHERE MaTrangThai = 1"; // Đang làm

        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("InProgressCount");
            }
        }
        return 0;
    }
    
    /**
     * Hàm 9: Đếm tổng số nhân viên (Team online)
     */
    public int getTeamOnlineCount() throws SQLException {
        String sql = "SELECT COUNT(MaNguoiDung) AS TeamCount " +
                     "FROM NguoiDung " +
                     "WHERE ChucVu = 'Nhân viên'";

        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("TeamCount");
            }
        }
        return 0;
    }
    
    // ========================================================
    // PHẦN 3: LOGIC TẠO TASK (CREATE) VÀ HỖ TRỢ
    // ========================================================
    
    /**
     * Hàm 10: Lấy MaUuTien từ TenUuTien (Hàm hỗ trợ)
     */
    private int getMaUuTien(String tenUuTien) throws SQLException {
        String sql = "SELECT MaUuTien FROM DoUuTien WHERE TenUuTien = ?";
        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, tenUuTien);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("MaUuTien");
                }
            }
        }
        throw new SQLException("Không tìm thấy MaUuTien cho: " + tenUuTien);
    }
    
    /**
     * Hàm 11: Tạo Task mới (Chức năng CREATE chính)
     */
    public int createNewTask(String tieuDe, String moTa, int maNguoiGiao, String tenUuTien, String hanChotStr, Integer maDuAn) throws SQLException {
        int maUuTien = getMaUuTien(tenUuTien); 
        
        String sql = "INSERT INTO NhiemVu (TieuDe, MoTa, MaNguoiPhuTrach, MaUuTien, MaTrangThai, HanChot, MaDuAn) " +
                     "VALUES (?, ?, ?, ?, 0, ?, ?)";
                     
        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, tieuDe);
            pstmt.setString(2, moTa);
            pstmt.setInt(3, maNguoiGiao);
            pstmt.setInt(4, maUuTien);
            pstmt.setString(5, hanChotStr); 
            if (maDuAn != null) {
                pstmt.setInt(6, maDuAn);
            } else {
                pstmt.setNull(6, java.sql.Types.INTEGER);
            }
            
            int affectedRows = pstmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Tạo Task thất bại, không có dòng nào được thêm.");
            }

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1); // Trả về MaNhiemVu mới
                } else {
                    throw new SQLException("Tạo Task thất bại, không lấy được ID.");
                }
            }
        }
    }
    
    /**
     * Hàm 11b: Tạo Task mới (Overload không có MaDuAn - tương thích ngược)
     */
    public int createNewTask(String tieuDe, String moTa, int maNguoiGiao, String tenUuTien, String hanChotStr) throws SQLException {
        return createNewTask(tieuDe, moTa, maNguoiGiao, tenUuTien, hanChotStr, null);
    }
    
    /**
     * Hàm 12: Lấy danh sách dự án cho ComboBox
     */
    public List<String[]> getAllDuAnForCombobox() throws SQLException {
        List<String[]> duAnList = new ArrayList<>();
        String sql = "SELECT MaDuAn, TenDuAn FROM DuAn ORDER BY TenDuAn";
        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                duAnList.add(new String[]{String.valueOf(rs.getInt(1)), rs.getString(2)});
            }
        }
        return duAnList;
    }
    
    /**
     * Hàm 13: Lấy danh sách người dùng cho ComboBox (Load Người Phụ Trách)
     */
    public List<String[]> getAllUsersForCombobox() throws SQLException {
        List<String[]> userList = new ArrayList<>();
        String sql = "SELECT MaNguoiDung, HoTen FROM NguoiDung ORDER BY HoTen";
        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                userList.add(new String[]{rs.getString(1), rs.getString(2)});
            }
        }
        return userList;
    }

    /**
     * Hàm 14: Lấy danh sách độ ưu tiên cho ComboBox (Load Độ Ưu Tiên)
     */
    public List<String> getAllUuTien() throws SQLException {
        List<String> uuTienList = new ArrayList<>();
        String sql = "SELECT TenUuTien FROM DoUuTien ORDER BY MaUuTien DESC"; 
        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                uuTienList.add(rs.getString("TenUuTien"));
            }
        }
        return uuTienList;
    }

    /**
     * Hàm 15: Lấy danh sách Trạng Thái cho ComboBox (Load Bộ lọc Trạng Thái)
     */
    public List<String> getAllTrangThai() throws SQLException {
        List<String> statusList = new ArrayList<>();
        String sql = "SELECT TenTrangThai FROM TrangThai ORDER BY MaTrangThai ASC"; 
        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                statusList.add(rs.getString("TenTrangThai"));
            }
        }
        return statusList;
    }
    
    /**
     * Hàm hỗ trợ: Lấy MaTrangThai từ TenTrangThai
     */
    private int getMaTrangThai(String tenTrangThai) throws SQLException {
        String sql = "SELECT MaTrangThai FROM TrangThai WHERE TenTrangThai = ?";
        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, tenTrangThai);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("MaTrangThai");
                }
            }
        }
        throw new SQLException("Không tìm thấy MaTrangThai cho: " + tenTrangThai);
    }
    
    // ========================================================
    // PHẦN 4: CHỨC NĂNG UPDATE / DELETE (CRUD)
    // ========================================================
    
    /**
     * Hàm 16: Cập nhật Trạng thái Task (UPDATE)
     */
    public void updateTaskStatus(int maNhiemVu, int maTrangThaiMoi) throws SQLException {
        String sql = "UPDATE NhiemVu SET MaTrangThai = ?";
        
        if (maTrangThaiMoi == 2) {
            sql += ", NgayHoanThanh = GETDATE()"; 
        } else {
            sql += ", NgayHoanThanh = NULL";
        }
        sql += " WHERE MaNhiemVu = ?";
        
        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, maTrangThaiMoi);
            pstmt.setInt(2, maNhiemVu);
            
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Cập nhật trạng thái thất bại: Không tìm thấy Task ID " + maNhiemVu);
            }
        }
    }

    /**
     * Hàm 17: Xóa Task (DELETE)
     */
    public void deleteTask(int maNhiemVu) throws SQLException {
        String sql = "DELETE FROM NhiemVu WHERE MaNhiemVu = ?";
        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, maNhiemVu);
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected == 0) {
                throw new SQLException("Xóa Task thất bại: Không tìm thấy Task ID " + maNhiemVu);
            }
        }
    }

    /**
     * Hàm 18: Xuất dữ liệu Task sang định dạng List<String[]> (cho CSV)
     */
    public List<String[]> getTasksForCSVReport() throws SQLException {
        List<String[]> reportData = new ArrayList<>();
        
        // Thêm header
        reportData.add(new String[]{"Tieu De", "Phu Trach", "Trang Thai", "Han Chot", "Ngay Tao"});

        String sql = "SELECT nv.TieuDe, nd.HoTen, tt.TenTrangThai, nv.HanChot, nv.NgayTao " +
                     "FROM NhiemVu nv " +
                     "JOIN NguoiDung nd ON nv.MaNguoiPhuTrach = nd.MaNguoiDung " +
                     "JOIN TrangThai tt ON nv.MaTrangThai = tt.MaTrangThai " +
                     "WHERE nv.NgayTao >= DATEADD(day, -14, GETDATE()) " + // Lọc Task tạo trong 14 ngày
                     "ORDER BY nv.NgayTao DESC";

        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                String hanChot = rs.getTimestamp("HanChot") != null ? 
                                 rs.getTimestamp("HanChot").toString() : "N/A";
                String ngayTao = rs.getTimestamp("NgayTao") != null ? 
                                 rs.getTimestamp("NgayTao").toString() : "N/A";

                reportData.add(new String[]{
                    rs.getString("TieuDe"),
                    rs.getString("HoTen"),
                    rs.getString("TenTrangThai"),
                    hanChot,
                    ngayTao
                });
            }
        }
        return reportData;
    }

    /**
     * Hàm 19: Test kết nối database
     */
    public boolean testConnection() {
        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword)) {
            return true;
        } catch (SQLException e) {
            System.err.println("Lỗi kết nối CSDL: " + e.getMessage());
            return false;
        }
    }
    
    // ========================================================
    // PHẦN 5: CHỨC NĂNG NỘP BÁO CÁO VÀ ĐÁNH GIÁ
    // ========================================================
    
    /**
     * Hàm 20: Lấy MaNguoiDung từ Email
     */
    public int getMaNguoiDungByEmail(String email) throws SQLException {
        String sql = "SELECT MaNguoiDung FROM NguoiDung WHERE Email = ?";
        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, email);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("MaNguoiDung");
                }
            }
        }
        throw new SQLException("Không tìm thấy người dùng với email: " + email);
    }
    
    /**
     * Hàm 21: Lấy MaNguoiDung từ TenDangNhap
     */
    public int getMaNguoiDungByTenDangNhap(String tenDangNhap) throws SQLException {
        String sql = "SELECT MaNguoiDung FROM NguoiDung WHERE TenDangNhap = ?";
        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, tenDangNhap);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("MaNguoiDung");
                }
            }
        }
        throw new SQLException("Không tìm thấy người dùng với tên đăng nhập: " + tenDangNhap);
    }
    
    /**
     * Hàm 21b: Lấy Email từ TenDangNhap
     */
    public String getEmailByTenDangNhap(String tenDangNhap) throws SQLException {
        String sql = "SELECT Email FROM NguoiDung WHERE TenDangNhap = ?";
        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, tenDangNhap);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("Email");
                }
            }
        }
        throw new SQLException("Không tìm thấy email với tên đăng nhập: " + tenDangNhap);
    }
    
    /**
     * Hàm 22: Lấy thông tin Task theo ID
     */
    public TaskCardData getTaskById(int maNhiemVu) throws SQLException {
        String sql = "SELECT nv.MaNhiemVu, nv.TieuDe, nv.MoTa, nd.HoTen AS TenNguoiPhuTrach, " +
                     "du.TenUuTien, tt.TenTrangThai, nv.HanChot, nv.NgayHoanThanh " +
                     "FROM NhiemVu nv " +
                     "LEFT JOIN NguoiDung nd ON nv.MaNguoiPhuTrach = nd.MaNguoiDung " +
                     "LEFT JOIN DoUuTien du ON nv.MaUuTien = du.MaUuTien " +
                     "LEFT JOIN TrangThai tt ON nv.MaTrangThai = tt.MaTrangThai " +
                     "WHERE nv.MaNhiemVu = ?";
        
        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, maNhiemVu);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String tenTrangThai = rs.getString("TenTrangThai");
                    Timestamp hanChotTS = rs.getTimestamp("HanChot");
                    
                    String mauTrangThaiHex;
                    if (tenTrangThai != null && tenTrangThai.equals("Hoàn thành (Done)")) {
                        mauTrangThaiHex = "#00d26a";
                    } else if (tenTrangThai != null && tenTrangThai.equals("Đang làm (In Progress)")) {
                        mauTrangThaiHex = "#ffcc00";
                    } else if (tenTrangThai != null && tenTrangThai.contains("Đã nộp")) {
                        mauTrangThaiHex = "#2196F3";
                    } else if (tenTrangThai != null && tenTrangThai.contains("Đã duyệt")) {
                        mauTrangThaiHex = "#4CAF50";
                    } else if (tenTrangThai != null && tenTrangThai.contains("Từ chối")) {
                        mauTrangThaiHex = "#F44336";
                    } else {
                        mauTrangThaiHex = "#808080";
                    }
                    
                    String hanChot = hanChotTS != null ? 
                                     hanChotTS.toLocalDateTime().format(DateTimeFormatter.ofPattern("d/MM/yyyy HH:mm")) : "N/A";
                    
                    return new TaskCardData(
                        rs.getInt("MaNhiemVu"),
                        rs.getString("TieuDe"),
                        rs.getString("MoTa"),
                        tenTrangThai,
                        mauTrangThaiHex,
                        rs.getString("TenUuTien"),
                        rs.getString("TenNguoiPhuTrach"),
                        hanChot,
                        (rs.getTimestamp("NgayHoanThanh") != null)
                    );
                }
            }
        }
        throw new SQLException("Không tìm thấy Task với ID: " + maNhiemVu);
    }
    
    /**
     * Hàm 23: Nộp báo cáo (Nhân viên)
     * @param maNhiemVu ID của nhiệm vụ
     * @param maNguoiNop ID của người nộp
     * @param ghiChu Ghi chú báo cáo
     * @param duongDanFile Đường dẫn file đã upload
     * @param tenFile Tên file gốc
     * @param kichThuocFile Kích thước file (bytes)
     */
    public void submitReport(int maNhiemVu, int maNguoiNop, String ghiChu, 
                             String duongDanFile, String tenFile, long kichThuocFile) throws SQLException {
        Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
        try {
            conn.setAutoCommit(false);
            
            // 1. Lưu báo cáo vào bảng BaoCaoNhiemVu
            String sql1 = "INSERT INTO BaoCaoNhiemVu (MaNhiemVu, MaNguoiNop, GhiChu, DuongDanFile, TenFile, KichThuocFile) " +
                         "VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement pstmt1 = conn.prepareStatement(sql1)) {
                pstmt1.setInt(1, maNhiemVu);
                pstmt1.setInt(2, maNguoiNop);
                pstmt1.setString(3, ghiChu);
                pstmt1.setString(4, duongDanFile);
                pstmt1.setString(5, tenFile);
                pstmt1.setLong(6, kichThuocFile);
                pstmt1.executeUpdate();
            }
            
            // 2. Cập nhật trạng thái task thành "Đã nộp" (MaTrangThai = 3)
            String sql2 = "UPDATE NhiemVu SET MaTrangThai = 3 WHERE MaNhiemVu = ?";
            try (PreparedStatement pstmt2 = conn.prepareStatement(sql2)) {
                pstmt2.setInt(1, maNhiemVu);
                pstmt2.executeUpdate();
            }
            
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
            conn.close();
        }
    }
    
    /**
     * Hàm 24: Đánh giá công việc (Quản lý)
     * @param maNhiemVu ID của nhiệm vụ
     * @param maNguoiDanhGia ID của người đánh giá (quản lý)
     * @param diemDanhGia Điểm đánh giá (1-5)
     * @param nhanXet Nhận xét
     * @param trangThaiDanhGia "approved" hoặc "rejected"
     */
    public void evaluateWork(int maNhiemVu, int maNguoiDanhGia, int diemDanhGia, 
                             String nhanXet, String trangThaiDanhGia) throws SQLException {
        Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
        try {
            conn.setAutoCommit(false);
            
            // 1. Cập nhật báo cáo với đánh giá
            String sql1 = "UPDATE BaoCaoNhiemVu " +
                         "SET MaNguoiDanhGia = ?, DiemDanhGia = ?, NhanXet = ?, " +
                         "TrangThaiDanhGia = ?, NgayDanhGia = GETDATE() " +
                         "WHERE MaNhiemVu = ? AND MaNguoiDanhGia IS NULL";
            try (PreparedStatement pstmt1 = conn.prepareStatement(sql1)) {
                pstmt1.setInt(1, maNguoiDanhGia);
                pstmt1.setInt(2, diemDanhGia);
                pstmt1.setString(3, nhanXet);
                pstmt1.setString(4, trangThaiDanhGia);
                pstmt1.setInt(5, maNhiemVu);
                pstmt1.executeUpdate();
            }
            
            // 2. Cập nhật trạng thái task
            int maTrangThaiMoi;
            if ("approved".equalsIgnoreCase(trangThaiDanhGia)) {
                maTrangThaiMoi = 4; // Đã duyệt
            } else {
                maTrangThaiMoi = 5; // Từ chối
            }
            
            String sql2 = "UPDATE NhiemVu SET MaTrangThai = ? WHERE MaNhiemVu = ?";
            try (PreparedStatement pstmt2 = conn.prepareStatement(sql2)) {
                pstmt2.setInt(1, maTrangThaiMoi);
                pstmt2.setInt(2, maNhiemVu);
                pstmt2.executeUpdate();
            }
            
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
            conn.close();
        }
    }
    
    /**
     * Hàm 25: Lấy MaTrangThai từ tên trạng thái (hỗ trợ cho các trạng thái mới)
     */
    public int getMaTrangThaiByName(String tenTrangThai) throws SQLException {
        return getMaTrangThai(tenTrangThai);
    }
    
    /**
     * Hàm 26: Lấy danh sách tin nhắn cho user
     */
    public List<MessageData> getMessages(int maNguoiNhan) throws SQLException {
        List<MessageData> messages = new ArrayList<>();
        String sql = "SELECT tn.MaTinNhan, tn.TieuDe, tn.NoiDung, tn.DaDoc, tn.NgayGui, " +
                     "ng.HoTen AS TenNguoiGui, nv.TieuDe AS TenNhiemVu " +
                     "FROM TinNhan tn " +
                     "LEFT JOIN NguoiDung ng ON tn.MaNguoiGui = ng.MaNguoiDung " +
                     "LEFT JOIN NhiemVu nv ON tn.MaNhiemVu = nv.MaNhiemVu " +
                     "WHERE tn.MaNguoiNhan = ? " +
                     "ORDER BY tn.NgayGui DESC";
        
        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, maNguoiNhan);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    messages.add(new MessageData(
                        rs.getInt("MaTinNhan"),
                        rs.getString("TenNguoiGui"),
                        rs.getString("TieuDe"),
                        rs.getString("NoiDung"),
                        rs.getBoolean("DaDoc"),
                        rs.getTimestamp("NgayGui"),
                        rs.getString("TenNhiemVu")
                    ));
                }
            }
        }
        return messages;
    }
    
    /**
     * Hàm 27: Gửi tin nhắn
     */
    public void sendMessage(int maNguoiGui, int maNguoiNhan, String tieuDe, String noiDung, Integer maNhiemVu) throws SQLException {
        String sql = "INSERT INTO TinNhan (MaNguoiGui, MaNguoiNhan, TieuDe, NoiDung, MaNhiemVu) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, maNguoiGui);
            pstmt.setInt(2, maNguoiNhan);
            pstmt.setString(3, tieuDe);
            pstmt.setString(4, noiDung);
            if (maNhiemVu != null) {
                pstmt.setInt(5, maNhiemVu);
            } else {
                pstmt.setNull(5, java.sql.Types.INTEGER);
            }
            pstmt.executeUpdate();
        }
    }
    
    /**
     * Hàm 28: Lấy danh sách task yêu thích
     */
    public List<TaskCardData> getFavoriteTasks(int maNguoiDung) throws SQLException {
        List<TaskCardData> tasks = new ArrayList<>();
        String sql = "SELECT nv.MaNhiemVu, nv.TieuDe, nv.MoTa, nd.HoTen AS TenNguoiPhuTrach, " +
                     "du.TenUuTien, tt.TenTrangThai, nv.HanChot, nv.NgayHoanThanh " +
                     "FROM YeuThich yt " +
                     "JOIN NhiemVu nv ON yt.MaNhiemVu = nv.MaNhiemVu " +
                     "LEFT JOIN NguoiDung nd ON nv.MaNguoiPhuTrach = nd.MaNguoiDung " +
                     "LEFT JOIN DoUuTien du ON nv.MaUuTien = du.MaUuTien " +
                     "LEFT JOIN TrangThai tt ON nv.MaTrangThai = tt.MaTrangThai " +
                     "WHERE yt.MaNguoiDung = ? " +
                     "ORDER BY yt.NgayThem DESC";
        
        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, maNguoiDung);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String tenTrangThai = rs.getString("TenTrangThai");
                    String mauTrangThaiHex = getStatusColor(tenTrangThai);
                    String hanChot = formatDateTime(rs.getTimestamp("HanChot"));
                    
                    tasks.add(new TaskCardData(
                        rs.getInt("MaNhiemVu"),
                        rs.getString("TieuDe"),
                        rs.getString("MoTa"),
                        tenTrangThai,
                        mauTrangThaiHex,
                        rs.getString("TenUuTien"),
                        rs.getString("TenNguoiPhuTrach"),
                        hanChot,
                        (rs.getTimestamp("NgayHoanThanh") != null)
                    ));
                }
            }
        }
        return tasks;
    }
    
    /**
     * Hàm 29: Thêm/Xóa yêu thích
     */
    public void toggleFavorite(int maNguoiDung, int maNhiemVu) throws SQLException {
        // Kiểm tra đã yêu thích chưa
        String checkSql = "SELECT COUNT(*) FROM YeuThich WHERE MaNguoiDung = ? AND MaNhiemVu = ?";
        boolean exists = false;
        
        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             PreparedStatement pstmt = conn.prepareStatement(checkSql)) {
            pstmt.setInt(1, maNguoiDung);
            pstmt.setInt(2, maNhiemVu);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    exists = true;
                }
            }
        }
        
        if (exists) {
            // Xóa yêu thích
            String deleteSql = "DELETE FROM YeuThich WHERE MaNguoiDung = ? AND MaNhiemVu = ?";
            try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
                 PreparedStatement pstmt = conn.prepareStatement(deleteSql)) {
                pstmt.setInt(1, maNguoiDung);
                pstmt.setInt(2, maNhiemVu);
                pstmt.executeUpdate();
            }
        } else {
            // Thêm yêu thích
            String insertSql = "INSERT INTO YeuThich (MaNguoiDung, MaNhiemVu) VALUES (?, ?)";
            try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
                 PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                pstmt.setInt(1, maNguoiDung);
                pstmt.setInt(2, maNhiemVu);
                pstmt.executeUpdate();
            }
        }
    }
    
    /**
     * Hàm 30: Lấy tasks theo date range (cho Calendar)
     */
    public List<TaskCardData> getTasksByDateRange(java.time.LocalDate startDate, java.time.LocalDate endDate) throws SQLException {
        List<TaskCardData> tasks = new ArrayList<>();
        String sql = "SELECT nv.MaNhiemVu, nv.TieuDe, nv.MoTa, nd.HoTen AS TenNguoiPhuTrach, " +
                     "du.TenUuTien, tt.TenTrangThai, nv.HanChot, nv.NgayHoanThanh " +
                     "FROM NhiemVu nv " +
                     "LEFT JOIN NguoiDung nd ON nv.MaNguoiPhuTrach = nd.MaNguoiDung " +
                     "LEFT JOIN DoUuTien du ON nv.MaUuTien = du.MaUuTien " +
                     "LEFT JOIN TrangThai tt ON nv.MaTrangThai = tt.MaTrangThai " +
                     "WHERE CAST(nv.HanChot AS DATE) BETWEEN ? AND ? " +
                     "ORDER BY nv.HanChot ASC";
        
        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setDate(1, java.sql.Date.valueOf(startDate));
            pstmt.setDate(2, java.sql.Date.valueOf(endDate));
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String tenTrangThai = rs.getString("TenTrangThai");
                    String mauTrangThaiHex = getStatusColor(tenTrangThai);
                    String hanChot = formatDateTime(rs.getTimestamp("HanChot"));
                    
                    tasks.add(new TaskCardData(
                        rs.getInt("MaNhiemVu"),
                        rs.getString("TieuDe"),
                        rs.getString("MoTa"),
                        tenTrangThai,
                        mauTrangThaiHex,
                        rs.getString("TenUuTien"),
                        rs.getString("TenNguoiPhuTrach"),
                        hanChot,
                        (rs.getTimestamp("NgayHoanThanh") != null)
                    ));
                }
            }
        }
        return tasks;
    }
    
    // ========================================================
    // PHẦN 6: CÁC METHOD HỖ TRỢ CHO TASK MANAGEMENT
    // ========================================================

    /**
     * Hàm 31: Kiểm tra xem task đã được đánh giá chưa
     */
    public boolean isTaskEvaluated(int maNhiemVu) throws SQLException {
        String sql = "SELECT COUNT(*) FROM BaoCaoNhiemVu WHERE MaNhiemVu = ? AND MaNguoiDanhGia IS NOT NULL";
        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, maNhiemVu);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    /**
     * Hàm 32: Lấy thông tin đánh giá của task (nếu có)
     */
    public EvaluationData getEvaluationInfo(int maNhiemVu) throws SQLException {
        String sql = "SELECT bcnv.MaNguoiDanhGia, nd.HoTen AS TenNguoiDanhGia, bcnv.DiemDanhGia, " +
                     "bcnv.NhanXet, bcnv.TrangThaiDanhGia, bcnv.NgayDanhGia " +
                     "FROM BaoCaoNhiemVu bcnv " +
                     "LEFT JOIN NguoiDung nd ON bcnv.MaNguoiDanhGia = nd.MaNguoiDung " +
                     "WHERE bcnv.MaNhiemVu = ? AND bcnv.MaNguoiDanhGia IS NOT NULL";
        
        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, maNhiemVu);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new EvaluationData(
                        rs.getInt("MaNguoiDanhGia"),
                        rs.getString("TenNguoiDanhGia"),
                        rs.getInt("DiemDanhGia"),
                        rs.getString("NhanXet"),
                        rs.getString("TrangThaiDanhGia"),
                        rs.getTimestamp("NgayDanhGia")
                    );
                }
            }
        }
        return null;
    }

    /**
     * Hàm 33: Lấy danh sách trạng thái cho bộ lọc (bao gồm cả trạng thái mới)
     */
    public List<String> getAllTrangThaiForFilter() throws SQLException {
        List<String> statusList = new ArrayList<>();
        String sql = "SELECT TenTrangThai FROM TrangThai ORDER BY MaTrangThai ASC";
        
        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            
            while (rs.next()) {
                statusList.add(rs.getString("TenTrangThai"));
            }
        }
        return statusList;
    }

    /**
     * Hàm 34: Lấy thông tin báo cáo của task
     */
    public ReportData getTaskReportInfo(int maNhiemVu) throws SQLException {
        String sql = "SELECT bcnv.MaNguoiNop, nd.HoTen AS TenNguoiNop, bcnv.GhiChu, " +
                     "bcnv.TenFile, bcnv.KichThuocFile, bcnv.NgayNop " +
                     "FROM BaoCaoNhiemVu bcnv " +
                     "LEFT JOIN NguoiDung nd ON bcnv.MaNguoiNop = nd.MaNguoiDung " +
                     "WHERE bcnv.MaNhiemVu = ?";
        
        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, maNhiemVu);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new ReportData(
                        rs.getInt("MaNguoiNop"),
                        rs.getString("TenNguoiNop"),
                        rs.getString("GhiChu"),
                        rs.getString("TenFile"),
                        rs.getLong("KichThuocFile"),
                        rs.getTimestamp("NgayNop")
                    );
                }
            }
        }
        return null;
    }

    /**
     * Hàm 35: Kiểm tra xem task có báo cáo chưa (đã nộp chưa)
     */
    public boolean hasTaskReport(int maNhiemVu) throws SQLException {
        String sql = "SELECT COUNT(*) FROM BaoCaoNhiemVu WHERE MaNhiemVu = ?";
        try (Connection conn = DriverManager.getConnection(connectionUrl, dbUser, dbPassword);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, maNhiemVu);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    // Helper methods
    private String getStatusColor(String tenTrangThai) {
        if (tenTrangThai == null) return "#808080";
        if (tenTrangThai.contains("Hoàn thành")) return "#00d26a";
        if (tenTrangThai.contains("Đang làm")) return "#ffcc00";
        if (tenTrangThai.contains("Đã nộp")) return "#2196F3";
        if (tenTrangThai.contains("Đã duyệt")) return "#4CAF50";
        if (tenTrangThai.contains("Từ chối")) return "#F44336";
        return "#808080";
    }
    
    private String formatDateTime(java.sql.Timestamp timestamp) {
        if (timestamp == null) return "N/A";
        return timestamp.toLocalDateTime().format(DateTimeFormatter.ofPattern("d/MM/yyyy HH:mm"));
    }
}

// ========================================================
// CLASS DỮ LIỆU BỔ SUNG
// ========================================================

/**
 * Lớp dữ liệu cho Đánh giá
 */
class EvaluationData {
    private int maNguoiDanhGia;
    private String tenNguoiDanhGia;
    private int diemDanhGia;
    private String nhanXet;
    private String trangThaiDanhGia;
    private java.sql.Timestamp ngayDanhGia;
    
    public EvaluationData(int maNguoiDanhGia, String tenNguoiDanhGia, int diemDanhGia, 
                         String nhanXet, String trangThaiDanhGia, java.sql.Timestamp ngayDanhGia) {
        this.maNguoiDanhGia = maNguoiDanhGia;
        this.tenNguoiDanhGia = tenNguoiDanhGia;
        this.diemDanhGia = diemDanhGia;
        this.nhanXet = nhanXet;
        this.trangThaiDanhGia = trangThaiDanhGia;
        this.ngayDanhGia = ngayDanhGia;
    }
    
    // Getters
    public int getMaNguoiDanhGia() { return maNguoiDanhGia; }
    public String getTenNguoiDanhGia() { return tenNguoiDanhGia; }
    public int getDiemDanhGia() { return diemDanhGia; }
    public String getNhanXet() { return nhanXet; }
    public String getTrangThaiDanhGia() { return trangThaiDanhGia; }
    public java.sql.Timestamp getNgayDanhGia() { return ngayDanhGia; }
}

/**
 * Lớp dữ liệu cho Báo cáo
 */
class ReportData {
    private int maNguoiNop;
    private String tenNguoiNop;
    private String ghiChu;
    private String tenFile;
    private long kichThuocFile;
    private java.sql.Timestamp ngayNop;
    
    public ReportData(int maNguoiNop, String tenNguoiNop, String ghiChu, 
                     String tenFile, long kichThuocFile, java.sql.Timestamp ngayNop) {
        this.maNguoiNop = maNguoiNop;
        this.tenNguoiNop = tenNguoiNop;
        this.ghiChu = ghiChu;
        this.tenFile = tenFile;
        this.kichThuocFile = kichThuocFile;
        this.ngayNop = ngayNop;
    }
    
    // Getters
    public int getMaNguoiNop() { return maNguoiNop; }
    public String getTenNguoiNop() { return tenNguoiNop; }
    public String getGhiChu() { return ghiChu; }
    public String getTenFile() { return tenFile; }
    public long getKichThuocFile() { return kichThuocFile; }
    public java.sql.Timestamp getNgayNop() { return ngayNop; }
}

/**
 * Lớp dữ liệu cho Message
 */
class MessageData {
    private int maTinNhan;
    private String tenNguoiGui;
    private String tieuDe;
    private String noiDung;
    private boolean daDoc;
    private java.sql.Timestamp ngayGui;
    private String tenNhiemVu;
    
    public MessageData(int maTinNhan, String tenNguoiGui, String tieuDe, String noiDung, 
                       boolean daDoc, java.sql.Timestamp ngayGui, String tenNhiemVu) {
        this.maTinNhan = maTinNhan;
        this.tenNguoiGui = tenNguoiGui;
        this.tieuDe = tieuDe;
        this.noiDung = noiDung;
        this.daDoc = daDoc;
        this.ngayGui = ngayGui;
        this.tenNhiemVu = tenNhiemVu;
    }
    
    // Getters
    public int getMaTinNhan() { return maTinNhan; }
    public String getTenNguoiGui() { return tenNguoiGui; }
    public String getTieuDe() { return tieuDe; }
    public String getNoiDung() { return noiDung; }
    public boolean isDaDoc() { return daDoc; }
    public java.sql.Timestamp getNgayGui() { return ngayGui; }
    public String getTenNhiemVu() { return tenNhiemVu; }
}