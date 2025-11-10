// Tên file: TaskCardData.java
// (Lớp này được tạo dựa trên cách TaskManagementUI gọi nó)
public class TaskCardData {
    private int maNhiemVu;
    private String tieuDe;
    private String moTa;
    private String tenTrangThai;
    private String mauTrangThaiHex;
    private String tenUuTien;
    private String tenNguoiPhuTrach;
    private String hanChot;
    private boolean daHoanThanh;

    public TaskCardData(int maNhiemVu, String tieuDe, String moTa, String tenTrangThai, 
                        String mauTrangThaiHex, String tenUuTien, String tenNguoiPhuTrach, 
                        String hanChot, boolean daHoanThanh) {
        this.maNhiemVu = maNhiemVu;
        this.tieuDe = tieuDe;
        this.moTa = moTa;
        this.tenTrangThai = tenTrangThai;
        this.mauTrangThaiHex = mauTrangThaiHex;
        this.tenUuTien = tenUuTien;
        this.tenNguoiPhuTrach = tenNguoiPhuTrach;
        this.hanChot = hanChot;
        this.daHoanThanh = daHoanThanh;
    }

    // Getters
    public int getMaNhiemVu() { return maNhiemVu; }
    public String getTieuDe() { return tieuDe; }
    public String getMoTa() { return moTa; }
    public String getTenTrangThai() { return tenTrangThai; }
    public String getMauTrangThaiHex() { return mauTrangThaiHex; }
    public String getTenUuTien() { return tenUuTien; }
    public String getTenNguoiPhuTrach() { return tenNguoiPhuTrach; }
    public String getHanChot() { return hanChot; }
    public boolean isDaHoanThanh() { return daHoanThanh; }
}