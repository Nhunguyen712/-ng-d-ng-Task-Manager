import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent; 
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;


public class QuanLyNhanVienUI extends JPanel {

    // Màu sắc
    private final Color COLOR_BACKGROUND = new Color(33, 37, 43);
    private final Color COLOR_SIDEBAR = new Color(23, 27, 33);
    private final Color COLOR_CARD = new Color(43, 47, 53);
    private final Color COLOR_WHITE = Color.WHITE;
    private final Color COLOR_GRAY = Color.GRAY;
    private final Color COLOR_ORANGE = new Color(253, 126, 20);
    private final Color COLOR_PINK = new Color(220, 53, 69);
    private final Color COLOR_GREEN = new Color(25, 135, 84);
    private final Color COLOR_BLUE_BUTTON = new Color(52, 58, 218); // Màu nút Giao việc

    // DAO
    private NhanVienDAO nhanVienDAO;

    // Components
    private JPanel sidebarPanel;
    private JPanel taskListPanel;
    private JLabel tenNhanVienLabel;
    private JLabel tongCongViecLabel;
    private JLabel dangThucHienLabel;
    private JLabel daHoanThanhLabel;
    private JLabel thoiGianLamLabel;
    private JLabel chucVuNhanVienLabel;
    
    // Lưu nhân viên đang được chọn
    private int currentNhanVienId = -1;
    
    // Lưu filter hiện tại
    private String currentFilter = "TẤT CẢ";

    public QuanLyNhanVienUI() {
        this.nhanVienDAO = new NhanVienDAO();
        
        initUI();
        loadSidebar();
        
        // Tự động chọn nhân viên đầu tiên nếu có
        List<NhanVien> list = nhanVienDAO.getAllNhanVien();
        if (list != null && !list.isEmpty()) {
            updateContentPanel(list.get(0).getId());
        }
    }

    private void initUI() {
        // SỬA 3: Thiết lập layout và màu nền cho JPanel này
        this.setBackground(COLOR_BACKGROUND);
        this.setLayout(new BorderLayout());
       

        // --- Sidebar (Bên trái) ---
        sidebarPanel = new JPanel();
        sidebarPanel.setBackground(COLOR_SIDEBAR);
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        sidebarPanel.setPreferredSize(new Dimension(300, 0));
        
        JScrollPane sidebarScrollPane = new JScrollPane(sidebarPanel);
        sidebarScrollPane.setBorder(null);
        sidebarScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        // --- Content Panel (Bên phải) ---
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(COLOR_BACKGROUND);
        contentPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

        // 1. Header (Thông tin thống kê)
        JPanel headerPanel = new JPanel(new GridLayout(2, 4, 10, 10));
        headerPanel.setOpaque(false);

        tenNhanVienLabel = createLabel("", 24, Font.BOLD, COLOR_WHITE);
        chucVuNhanVienLabel = createTagLabel("", COLOR_ORANGE);
        JPanel tenPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tenPanel.setOpaque(false);
        tenPanel.add(tenNhanVienLabel);
        tenPanel.add(chucVuNhanVienLabel);

        tongCongViecLabel = createStatLabel("0", "TỔNG CÔNG VIỆC");
        dangThucHienLabel = createStatLabel("0", "ĐANG THỰC HIỆN");
        daHoanThanhLabel = createStatLabel("0", "ĐÃ HOÀN THÀNH");
        thoiGianLamLabel = createStatLabel("0", "GIỜ", "THỜI GIAN LÀM");

        headerPanel.add(tenPanel);
        headerPanel.add(new JLabel()); headerPanel.add(new JLabel()); headerPanel.add(new JLabel());
        headerPanel.add(tongCongViecLabel);
        headerPanel.add(dangThucHienLabel);
        headerPanel.add(daHoanThanhLabel);
        headerPanel.add(thoiGianLamLabel);
        
        contentPanel.add(headerPanel, BorderLayout.NORTH);

        // 2. Task List (Danh sách công việc)
        taskListPanel = new JPanel();
        taskListPanel.setBackground(COLOR_BACKGROUND);
        taskListPanel.setLayout(new BoxLayout(taskListPanel, BoxLayout.Y_AXIS));

        JScrollPane taskScrollPane = new JScrollPane(taskListPanel);
        taskScrollPane.setBorder(null);
        taskScrollPane.getViewport().setBackground(COLOR_BACKGROUND);
        
        contentPanel.add(taskScrollPane, BorderLayout.CENTER);

        // --- 3. NÚT GIAO VIỆC (Code bạn cần) ---
        JPanel southPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        southPanel.setBackground(COLOR_BACKGROUND);
        southPanel.setBorder(new EmptyBorder(10, 0, 10, 0));
        
        JButton btnGiaoViec = new JButton("Giao việc");
        btnGiaoViec.setBackground(COLOR_BLUE_BUTTON);
        btnGiaoViec.setForeground(COLOR_WHITE);
        btnGiaoViec.setFont(new Font("Arial", Font.BOLD, 14));
        btnGiaoViec.setFocusPainted(false);
        btnGiaoViec.setBorder(new EmptyBorder(10, 20, 10, 20));
        
        // *** ĐÂY LÀ PHẦN XỬ LÝ CLICK MÀ BẠN YÊU CẦU ***
        btnGiaoViec.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (currentNhanVienId == -1) {
                    JOptionPane.showMessageDialog(QuanLyNhanVienUI.this, 
                        "Vui lòng chọn nhân viên trước khi giao việc.", 
                        "Thông báo", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                // Mở popup CreateTaskForm với nhân viên đã chọn
                CreateTaskForm form = new CreateTaskForm(QuanLyNhanVienUI.this, currentNhanVienId);
                // Refresh sau khi form đóng
                form.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosed(java.awt.event.WindowEvent windowEvent) {
                        if (currentNhanVienId != -1) {
                            updateContentPanel(currentNhanVienId);
                        }
                    }
                });
            }
        });
        
        southPanel.add(btnGiaoViec);
        contentPanel.add(southPanel, BorderLayout.SOUTH);
        // --- KẾT THÚC PHẦN NÚT ---

        // SỬA 4: Thêm các panel vào "this" (JPanel) thay vì "JFrame"
        this.add(sidebarScrollPane, BorderLayout.WEST);
        this.add(contentPanel, BorderLayout.CENTER);
    }

    /**
     * Tải danh sách nhân viên lên sidebar (bên trái)
     */
    private void loadSidebar() {
        sidebarPanel.removeAll();
        List<NhanVien> list = nhanVienDAO.getAllNhanVien(); 

        // Tạo filter buttons với action listeners
        JButton btnTatCa = createFilterButton("TẤT CẢ", currentFilter.equals("TẤT CẢ"));
        btnTatCa.addActionListener(e -> filterByDepartment("TẤT CẢ"));
        sidebarPanel.add(btnTatCa);
        
        JButton btnMarketing = createFilterButton("MARKETING", currentFilter.equals("MARKETING"));
        btnMarketing.addActionListener(e -> filterByDepartment("MARKETING"));
        sidebarPanel.add(btnMarketing);
        
        JButton btnCacBanKhac = createFilterButton("CÁC BAN KHÁC", currentFilter.equals("CÁC BAN KHÁC"));
        btnCacBanKhac.addActionListener(e -> filterByDepartment("CÁC BAN KHÁC"));
        sidebarPanel.add(btnCacBanKhac);
        
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Filter danh sách theo phòng ban
        List<NhanVien> filteredList = filterNhanVienList(list, currentFilter);
        
        if (filteredList != null && !filteredList.isEmpty()) {
            for (NhanVien nv : filteredList) {
                JPanel card = createNhanVienCard(nv);
                sidebarPanel.add(card);
                sidebarPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            }
        } else {
            // Hiển thị thông báo nếu không có nhân viên
            JLabel noDataLabel = new JLabel("Không có nhân viên");
            noDataLabel.setForeground(COLOR_GRAY);
            noDataLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            sidebarPanel.add(noDataLabel);
        }
        
        sidebarPanel.revalidate();
        sidebarPanel.repaint();
    }

    /**
     * Cập nhật nội dung bên phải khi click vào một nhân viên
     */
    public void updateContentPanel(int nhanVienId) {
        // Lưu nhân viên hiện tại
        this.currentNhanVienId = nhanVienId;
        
        NhanVienStats stats = nhanVienDAO.getNhanVienStats(nhanVienId);
        if (stats == null) {
            // Hiển thị thông báo nếu không có dữ liệu
            tenNhanVienLabel.setText("Không tìm thấy dữ liệu");
            tongCongViecLabel.setText(String.format("<html><div style='font-size: 16pt; font-weight: bold;'>0</div>TỔNG CÔNG VIỆC</html>"));
            dangThucHienLabel.setText(String.format("<html><div style='font-size: 16pt; font-weight: bold;'>0</div>ĐANG THỰC HIỆN</html>"));
            daHoanThanhLabel.setText(String.format("<html><div style='font-size: 16pt; font-weight: bold;'>0</div>ĐÃ HOÀN THÀNH</html>"));
            thoiGianLamLabel.setText(String.format("<html><div style='font-size: 16pt; font-weight: bold;'>0 giờ</div>THỜI GIAN LÀM</html>"));
            chucVuNhanVienLabel.setVisible(false);
            taskListPanel.removeAll();
            taskListPanel.revalidate();
            taskListPanel.repaint();
            return;
        }

        tenNhanVienLabel.setText(stats.getTen());
        
        // Hiển thị chức vụ từ stats
        if (stats.getChucVu() != null && !stats.getChucVu().isEmpty()) {
            chucVuNhanVienLabel.setText(stats.getChucVu().toUpperCase());
            chucVuNhanVienLabel.setBackground(COLOR_ORANGE);
            chucVuNhanVienLabel.setVisible(true);
        } else {
            chucVuNhanVienLabel.setVisible(false);
        }

        tongCongViecLabel.setText(String.format("<html><div style='font-size: 16pt; font-weight: bold;'>%d</div>TỔNG CÔNG VIỆC</html>", stats.getTongCongViec()));
        dangThucHienLabel.setText(String.format("<html><div style='font-size: 16pt; font-weight: bold;'>%d</div>ĐANG THỰC HIỆN</html>", stats.getDangThucHien()));
        daHoanThanhLabel.setText(String.format("<html><div style='font-size: 16pt; font-weight: bold;'>%d</div>ĐÃ HOÀN THÀNH</html>", stats.getDaHoanThanh()));
        thoiGianLamLabel.setText(String.format("<html><div style='font-size: 16pt; font-weight: bold;'>%d giờ</div>THỜI GIAN LÀM</html>", stats.getThoiGianLam()));

        taskListPanel.removeAll();
        List<CongViec> tasks = nhanVienDAO.getCongViecCuaNhanVien(nhanVienId);

        for (CongViec cv : tasks) {
            JPanel taskCard = createTaskCard(cv);
            taskListPanel.add(taskCard);
            taskListPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        taskListPanel.revalidate();
        taskListPanel.repaint();
    }


    // --- Các hàm tiện ích (Helper) để tạo UI ---

    private JPanel createNhanVienCard(NhanVien nv) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(COLOR_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(COLOR_GRAY, 1),
            new EmptyBorder(10, 10, 10, 10)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        JPanel infoPanel = new JPanel();
        infoPanel.setOpaque(false);
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));

        JPanel namePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        namePanel.setOpaque(false);
        namePanel.add(createLabel(nv.getTen(), 14, Font.BOLD, COLOR_WHITE));
        
        if (nv.getChucVu() != null) {
            namePanel.add(Box.createRigidArea(new Dimension(5, 0)));
            namePanel.add(createTagLabel(nv.getChucVu().toUpperCase(), COLOR_ORANGE));
        }
        if (nv.getPhongBan() != null) {
             namePanel.add(Box.createRigidArea(new Dimension(5, 0)));
            namePanel.add(createTagLabel(nv.getPhongBan().toUpperCase(), COLOR_PINK));
        }

        infoPanel.add(namePanel);
        infoPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // Lấy task đang làm từ database
        String taskDangLam = nhanVienDAO.getTaskDangLam(nv.getId());
        if (taskDangLam != null && !taskDangLam.isEmpty()) {
            infoPanel.add(createTagLabel("ĐANG THỰC HIỆN", COLOR_GREEN));
            infoPanel.add(createLabel(taskDangLam, 12, Font.PLAIN, COLOR_WHITE));
        } else {
            infoPanel.add(createTagLabel("KHÔNG CÓ TASK", COLOR_GRAY));
            infoPanel.add(createLabel("Chưa có công việc được giao", 12, Font.PLAIN, COLOR_GRAY));
        }

        card.add(infoPanel, BorderLayout.CENTER);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                updateContentPanel(nv.getId());
            }
            @Override public void mouseEntered(MouseEvent e) {
                card.setBackground(COLOR_CARD.brighter());
                card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
            @Override public void mouseExited(MouseEvent e) {
                card.setBackground(COLOR_CARD);
            }
        });

        return card;
    }

    private JPanel createTaskCard(CongViec cv) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(COLOR_CARD);
        card.setBorder(new EmptyBorder(15, 15, 15, 15));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        
        Color tagColor = cv.getTrangThai().equals("Đang thực hiện") ? COLOR_GREEN : COLOR_GRAY;
        card.add(createTagLabel(cv.getTrangThai().toUpperCase(), tagColor));
        card.add(Box.createRigidArea(new Dimension(0, 5)));

        card.add(createLabel(cv.getTenCongViec(), 16, Font.BOLD, COLOR_WHITE));
        card.add(Box.createRigidArea(new Dimension(0, 5)));

        card.add(createLabel(cv.getMoTaPhu(), 12, Font.PLAIN, COLOR_GRAY));
        
        return card;
    }
    
    private JLabel createLabel(String text, int fontSize, int fontStyle, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", fontStyle, fontSize));
        label.setForeground(color);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }
    
    private JLabel createTagLabel(String text, Color bgColor) {
        JLabel tag = new JLabel(text);
        tag.setFont(new Font("Arial", Font.BOLD, 9));
        tag.setForeground(COLOR_WHITE);
        tag.setBackground(bgColor);
        tag.setOpaque(true);
        tag.setBorder(new EmptyBorder(3, 5, 3, 5));
        tag.setAlignmentX(Component.LEFT_ALIGNMENT);
        return tag;
    }

    /**
     * Filter danh sách nhân viên theo phòng ban
     */
    private List<NhanVien> filterNhanVienList(List<NhanVien> list, String filter) {
        if (list == null || filter == null || filter.equals("TẤT CẢ")) {
            return list;
        }
        
        List<NhanVien> filtered = new java.util.ArrayList<>();
        for (NhanVien nv : list) {
            String phongBan = nv.getPhongBan();
            if (filter.equals("MARKETING")) {
                // Filter theo Marketing (dựa vào phòng ban nếu có)
                if (phongBan != null && phongBan.toUpperCase().contains("MARKETING")) {
                    filtered.add(nv);
                }
            } else if (filter.equals("CÁC BAN KHÁC")) {
                // Filter các phòng ban khác (không phải Marketing)
                if (phongBan == null || !phongBan.toUpperCase().contains("MARKETING")) {
                    filtered.add(nv);
                }
            }
        }
        return filtered;
    }
    
    /**
     * Xử lý khi click vào filter button
     */
    private void filterByDepartment(String filter) {
        currentFilter = filter;
        loadSidebar();
    }
    
    private JButton createFilterButton(String text, boolean active) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 15, 10, 15));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        if (active) {
            button.setBackground(new Color(73, 80, 87));
            button.setForeground(COLOR_WHITE);
        } else {
            button.setBackground(COLOR_SIDEBAR);
            button.setForeground(COLOR_GRAY);
            button.setBorder(new LineBorder(COLOR_GRAY, 1));
        }
        return button;
    }
    
    private JLabel createStatLabel(String value, String text) {
        return createStatLabel(value, "", text);
    }
    
    private JLabel createStatLabel(String value, String unit, String text) {
        String html = String.format(
            "<html><div style='font-size: 16pt; font-weight: bold;'>%s<span style='font-size: 10pt;'>%s</span></div>%s</html>",
            value, unit, text
        );
        JLabel label = new JLabel(html);
        label.setForeground(COLOR_WHITE);
        label.setFont(new Font("Arial", Font.PLAIN, 10));
        label.setVerticalAlignment(SwingConstants.TOP);
        return label;
    }

    /**
     * SỬA 5: Hàm main để test 
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Quản lý nhân viên");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            
            // Bạn cần các file NhanVienDAO và các POJO để chạy
            frame.setContentPane(new QuanLyNhanVienUI());
            
            frame.pack(); // Tự động điều chỉnh kích thước
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}