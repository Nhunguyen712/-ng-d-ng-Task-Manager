import java.awt.Color; 
import java.sql.Timestamp; 


public class DashboardTask {
    
    private String tieuDe;
    private String tenUuTien;
    private String mauUuTienHex; // LƯU DƯỚI DẠNG STRING
    private String thoiGian;     // LƯU DƯỚI DẠNG STRING (ĐÃ FORMAT)

    public DashboardTask(String tieuDe, String tenUuTien, String mauUuTienHex, String thoiGian) {
        this.tieuDe = tieuDe;
        this.tenUuTien = tenUuTien;
        this.mauUuTienHex = mauUuTienHex;
        this.thoiGian = thoiGian; 
    }

    public String getTieuDe() { return tieuDe; }
    public String getTenUuTien() { return tenUuTien; }
    public String getThoiGian() { return thoiGian; } // Trả về String
    public String getMauUuTienHex() { return mauUuTienHex; }
}