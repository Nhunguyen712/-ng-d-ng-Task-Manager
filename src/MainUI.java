import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;


public class MainUI extends JFrame {
    private static final String AVATAR_PATH = "D:\\app\\khi.jpg";
    
    private JPanel contentPanel;
    private final String username; 
    public MainUI() {
        this("Quản Lý Ánh"); 
    }
    
    private String managerEmail; // Email của quản lý để lấy user ID
    
    public MainUI(String username) {
        this(username, null);
    }
    
    public MainUI(String username, String email) {
        this.username = username;
        this.managerEmail = email;
        setTitle("Quản Lý Nhiệm Vụ - Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1300, 750);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel sidebar = createSidebar();
        add(sidebar, BorderLayout.WEST);

        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(new Color(24, 24, 32));

        // Tạm thời tạo một panel giữ chỗ cho TopBarPanel (giả sử cao 50px)
        JPanel topBarPlaceholder = new JPanel();
        topBarPlaceholder.setPreferredSize(new Dimension(Integer.MAX_VALUE, 50));
        topBarPlaceholder.setBackground(new Color(24, 24, 32));
        contentPanel.add(topBarPlaceholder, BorderLayout.NORTH);

        // Hiển thị Dashboard mặc định
        showPanel(new DashboardPanel(), "Dashboard Tổng quan");

        add(contentPanel, BorderLayout.CENTER);

        setVisible(true);
    }
    
    /**
     * Hàm chuyển đổi nội dung chính
     */
    private void showPanel(JPanel panel, String title) {
        // Xóa panel cũ (giữ lại topBarPlaceholder ở index 0)
        if (contentPanel.getComponentCount() > 1) {
            contentPanel.remove(1); // Panel nội dung luôn là index 1 (sau TopBar)
        }
        
        // Thêm panel mới và cập nhật tiêu đề
        contentPanel.add(panel, BorderLayout.CENTER);
        setTitle("Quản Lý Nhiệm Vụ - " + title);
        
        // Vẽ lại giao diện
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    // ====================================================================
    // KHỐI CODE HỖ TRỢ (ĐÃ KHÔI PHỤC VÀ SỬA LỖI BIÊN DỊCH)
    // ====================================================================

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(280, getHeight()));
        sidebar.setBackground(new Color(26, 26, 26));
        sidebar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane();
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(new Color(26, 26, 26));

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBackground(new Color(26, 26, 26));

        // 1. PROFILE (Giữ nguyên)
        JPanel profilePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        profilePanel.setBackground(new Color(26, 26, 26));

        // Hiển thị thông tin user từ Login
        JLabel avatar = createAvatar(); 
        JLabel nameLabel = new JLabel("<html><b>" + username + "</b><br><font color='gray'>Quản lý Team</font></html>");
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        profilePanel.add(avatar);
        profilePanel.add(nameLabel);
        topPanel.add(profilePanel);

        // 2. THANH TÌM KIẾM (Giữ nguyên)
        JTextField searchField = new JTextField("Tìm kiếm Task...");
        searchField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        searchField.setBackground(new Color(40, 40, 40));
        searchField.setForeground(Color.WHITE);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        topPanel.add(Box.createVerticalStrut(10));
        topPanel.add(searchField);

        // 3. MENU CHÍNH (ĐÃ TỐI ƯU HÓA)
        topPanel.add(Box.createVerticalStrut(10));

        // --- NHÓM 1: CÔNG CỤ CHÍNH (QUẢN LÝ) ---
        addGroupLabel(topPanel, "CÔNG CỤ");
        addMenuSection(topPanel, "Trang chủ", 0); // Dashboard
        addMenuSection(topPanel, "Giao việc mới", 10); // Mở CreateTaskForm
        addMenuSection(topPanel, "Quản lý Task & Báo cáo", 10); // Mở TaskManagementUI (có CRUD + CSV)

        // --- NHÓM 2: QUẢN LÝ NHÂN SỰ ---
        addGroupLabel(topPanel, "NHÂN SỰ");
        addMenuSection(topPanel, "Quản lý nhân viên", 10); // Chi tiết nhân viên
        addMenuSection(topPanel, "Hiệu suất team", 10);
        addMenuSection(topPanel, "Đánh giá nhân viên", 10);

        // --- NHÓM 3: LỊCH & XEM NHANH ---
        addGroupLabel(topPanel, "XEM NHANH");
        addMenuSection(topPanel, "Công việc và lịch", 10); // Lịch Kanban/Lịch trình
        addMenuSection(topPanel, "Task hôm nay", 10); // Filter task hôm nay
        addMenuSection(topPanel, "Task quá hạn", 10); // Filter task quá hạn

        // === Xóa bỏ các mục Dự án và Phòng ban không cần thiết ===
        
        scrollPane.setViewportView(topPanel);
        sidebar.add(scrollPane, BorderLayout.CENTER);

        // Cài đặt và Đăng xuất (ở dưới cùng)
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setBackground(new Color(26, 26, 26));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        JLabel settingsLabel = new JLabel("⚙ Cài đặt");
        settingsLabel.setForeground(Color.WHITE);
        settingsLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        settingsLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        settingsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        addHoverEffect(settingsLabel);
        
        JLabel logoutLabel = new JLabel("🚪 Đăng xuất");
        logoutLabel.setForeground(new Color(255, 100, 100));
        logoutLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        logoutLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        logoutLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutLabel.setOpaque(true);
        logoutLabel.setBackground(new Color(26, 26, 26));
        logoutLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int confirm = JOptionPane.showConfirmDialog(MainUI.this, 
                    "Bạn có chắc chắn muốn đăng xuất?", 
                    "Xác nhận đăng xuất", 
                    JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    dispose();
                    new LoginUIResizable().setVisible(true);
                }
            }
            @Override
            public void mouseEntered(MouseEvent e) {
                logoutLabel.setBackground(new Color(60, 60, 60));
                logoutLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                logoutLabel.setBackground(new Color(26, 26, 26));
            }
        });
        
        bottomPanel.add(settingsLabel);
        bottomPanel.add(logoutLabel);
        sidebar.add(bottomPanel, BorderLayout.SOUTH);

        return sidebar;
    }

    // === ĐỊNH NGHĨA CÁC HÀM HỖ TRỢ ĐÃ KHÔI PHỤC ===

    private JLabel createAvatar() {
        JLabel avatar = new JLabel();
        try {
            File file = new File(AVATAR_PATH);
            int size = 50;
            BufferedImage img = ImageIO.read(file);
            Image scaledImg = img.getScaledInstance(size, size, Image.SCALE_SMOOTH);

            BufferedImage circleImage = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = circleImage.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setClip(new Ellipse2D.Float(0, 0, size, size));
            g2.drawImage(scaledImg, 0, 0, size, size, null);
            g2.setClip(null);
            g2.setStroke(new BasicStroke(2f));
            g2.setColor(Color.WHITE);
            g2.drawOval(0, 0, size - 1, size - 1);
            g2.dispose();

            avatar.setIcon(new ImageIcon(circleImage));
        } catch (Exception e) {
            avatar.setText("Người dùngdùng");
            avatar.setFont(new Font("Arial", Font.BOLD, 30));
            avatar.setForeground(Color.LIGHT_GRAY);
        }
        return avatar;
    }

    private void addGroupLabel(JPanel parent, String text) {
        JLabel label = new JLabel(text);
        label.setForeground(new Color(180, 180, 180));
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setBorder(BorderFactory.createEmptyBorder(10, 0, 4, 0));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(label);
    }

    private void addMenuSection(JPanel parent, String text, int indentLeft) {
        JLabel item = new JLabel(text);
        item.setForeground(Color.WHITE);
        item.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        item.setOpaque(true);
        item.setBackground(new Color(26, 26, 26));
        item.setBorder(BorderFactory.createEmptyBorder(5, 10 + indentLeft, 5, 10));
        item.setAlignmentX(Component.LEFT_ALIGNMENT);
        addHoverEffect(item);

        // === XỬ LÝ SỰ KIỆN CHO CÁC MENU ===
        item.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (text.equals("Trang chủ")) {
                    // Hiển thị Dashboard
                    showPanel(new DashboardPanel(), "Dashboard Tổng quan");
                } else if (text.equals("Giao việc mới")) {
                    SwingUtilities.invokeLater(() -> {
                        new CreateTaskForm(MainUI.this); 
                    });
                } else if (text.equals("Quản lý Task & Báo cáo")) {
                  
                    SwingUtilities.invokeLater(() -> {
                        JFrame taskMgtFrame = new JFrame("Quản lý Task & Báo cáo");
                        taskMgtFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                        taskMgtFrame.setContentPane(new TaskManagementUI(managerEmail));
                        taskMgtFrame.pack();
                        taskMgtFrame.setLocationRelativeTo(null);
                        taskMgtFrame.setVisible(true);
                    });
                } else if (text.equals("Công việc và lịch")) {
                    // TODO: Implement LichLamViecUI
                    JOptionPane.showMessageDialog(MainUI.this, "Tính năng Lịch làm việc đang phát triển", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                } else if (text.equals("Quản lý nhân viên")) {
                    SwingUtilities.invokeLater(() -> {
                        JFrame newFrame = new JFrame("Quản lý nhân viên");
                        newFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                        newFrame.setContentPane(new QuanLyNhanVienUI()); 
                        newFrame.pack(); 
                        newFrame.setLocationRelativeTo(null);
                        newFrame.setVisible(true);
                    });
                } else if (text.equals("Hiệu suất team")) {
            
                    JPanel performancePanel = createPerformancePanel();
                    showPanel(performancePanel, "Hiệu suất team");
                } else if (text.equals("Đánh giá nhân viên")) {
                   
                    JPanel evaluationPanel = createEvaluationPanel();
                    showPanel(evaluationPanel, "Đánh giá nhân viên");
                } else if (text.equals("Task hôm nay")) {
                    // Mở TaskManagementUI với filter "Hôm nay"
                    SwingUtilities.invokeLater(() -> {
                        JFrame todayFrame = new JFrame("Task hôm nay");
                        todayFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                        TaskManagementUI taskUI = new TaskManagementUI();
                        todayFrame.setContentPane(taskUI);
                        todayFrame.pack();
                        todayFrame.setLocationRelativeTo(null);
                        todayFrame.setVisible(true);
                       
                    });
                } else if (text.equals("Task quá hạn")) {
                 
                    SwingUtilities.invokeLater(() -> {
                        JFrame overdueFrame = new JFrame("Task quá hạn");
                        overdueFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                        TaskManagementUI taskUI = new TaskManagementUI(managerEmail);
                        overdueFrame.setContentPane(taskUI);
                        overdueFrame.pack();
                        overdueFrame.setLocationRelativeTo(null);
                        overdueFrame.setVisible(true);
                   
                    });
                }
            }
        });

        parent.add(item);
    }

    private void addHoverEffect(JLabel label) {
        label.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                label.setBackground(new Color(60, 60, 60));
                label.setCursor(new Cursor(Cursor.HAND_CURSOR));
                label.setOpaque(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                label.setBackground(new Color(26, 26, 26));
            }
        });
    }
    
    /**
     * Tạo panel hiệu suất team (placeholder)
     */
    private JPanel createPerformancePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(24, 24, 32));
        
        JLabel title = new JLabel("Hiệu suất team", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(50, 0, 20, 0));
        
        JLabel content = new JLabel("<html><div style='text-align: center; color: #cccccc;'>" +
                "<p style='font-size: 16px;'>Tính năng đang được phát triển</p>" +
                "<p style='font-size: 14px; margin-top: 20px;'>Sẽ hiển thị thống kê hiệu suất team, biểu đồ, và báo cáo chi tiết</p>" +
                "</div></html>", SwingConstants.CENTER);
        
        panel.add(title, BorderLayout.NORTH);
        panel.add(content, BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * Tạo panel đánh giá nhân viên (placeholder)
     */
    private JPanel createEvaluationPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(24, 24, 32));
        
        JLabel title = new JLabel("Đánh giá nhân viên", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(50, 0, 20, 0));
        
        JLabel content = new JLabel("<html><div style='text-align: center; color: #cccccc;'>" +
                "<p style='font-size: 16px;'>Tính năng đang được phát triển</p>" +
                "<p style='font-size: 14px; margin-top: 20px;'>Sẽ hiển thị form đánh giá nhân viên, lịch sử đánh giá, và thống kê</p>" +
                "</div></html>", SwingConstants.CENTER);
        
        panel.add(title, BorderLayout.NORTH);
        panel.add(content, BorderLayout.CENTER);
        
        return panel;
    }

    public static void main(String[] args) {
        // Nếu có tham số username từ args, dùng nó; nếu không dùng default
        String username = (args != null && args.length > 0) ? args[0] : "Quản Lý Ánh";
        SwingUtilities.invokeLater(() -> new MainUI(username));
    }
}
