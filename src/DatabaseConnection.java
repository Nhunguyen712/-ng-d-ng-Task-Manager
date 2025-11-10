import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    // !!! QUAN TRỌNG: THAY ĐỔI CÁC THÔNG SỐ NÀY CHO PHÙ HỢP VỚI BẠN
    // Ví dụ cho SQL Server
    private static final String DB_URL = "jdbc:sqlserver://MAIINOSAKA\\SQLEXPRESS;databaseName=QuanLyNhanSu;encrypt=false";
    private static final String USER = "java_app_user"; // Username SQL
    private static final String PASS = "Password123!"; // Password SQL
    
    // Ví dụ cho MySQL:
    // private static final String DB_URL = "jdbc:mysql://localhost:3306/TenDatabaseCuaBan";

    public static Connection getConnection() {
        try {
            // Nếu dùng MySQL, bạn có thể cần thêm: Class.forName("com.mysql.cj.jdbc.Driver"); 
            return DriverManager.getConnection(DB_URL, USER, PASS);
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Không thể kết nối đến cơ sở dữ liệu!", e);
        }
    }
}