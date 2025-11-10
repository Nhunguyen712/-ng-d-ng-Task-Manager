
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.border.EmptyBorder;

public class EmployeeMainUI extends JFrame {

    private static final String AVATAR_PATH = "D:\\app\\khi.jpg";
    private final String username;
    private final String email;
    private JPanel contentPanel;
    private JPanel sidebar;
    private JLabel lblCurrentScreen;
    
    // Views constants
    private static final String VIEW_LIST = "List View";
    private static final String VIEW_KANBAN = "Kanban View";
    private static final String VIEW_CALENDAR = "Calendar View";
    
    // ClickUp Dark Mode Colors
    private static final Color BG_PRIMARY = new Color(15, 15, 15);
    private static final Color BG_SECONDARY = new Color(24, 24, 24);
    private static final Color BG_CARD = new Color(30, 30, 30);
    private static final Color TEXT_PRIMARY = new Color(255, 255, 255);
    private static final Color TEXT_SECONDARY = new Color(180, 180, 180);

    public EmployeeMainUI(String username, String email) {
        this.username = username;
        this.email = email;
        setTitle("Task Management - " + username);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 800);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_PRIMARY);
        
        sidebar = createEnhancedSidebar();
        add(sidebar, BorderLayout.WEST);
        
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(BG_PRIMARY);
        add(contentPanel, BorderLayout.CENTER);
        
        JPanel topBar = createTopBar();
        contentPanel.add(topBar, BorderLayout.NORTH);
        
        // Default view (chuyển về Dashboard)
        showView("Dashboard");
        
        setVisible(true);
    }
    
    private JPanel createEnhancedSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(BG_PRIMARY);
        sidebar.setPreferredSize(new Dimension(260, getHeight()));
        sidebar.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JLabel logo = new JLabel("TASKFLOW", SwingConstants.CENTER);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logo.setForeground(TEXT_PRIMARY);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(20));
        
        JPanel profilePanel = createProfileSection();
        sidebar.add(profilePanel);
        sidebar.add(Box.createVerticalStrut(20));
        
        // Workspace section
        addSectionHeader(sidebar, "WORKSPACE");
        addSidebarItem(sidebar, " Trang chủ", () -> showView("Dashboard"));
        sidebar.add(Box.createVerticalStrut(10));
        
        // Views section
        addSectionHeader(sidebar, "VIEWS");
        addSidebarItem(sidebar, " Danh sách công việc", () -> showView(VIEW_LIST));
        addSidebarItem(sidebar, " Kanban Board", () -> showView(VIEW_KANBAN));
        addSidebarItem(sidebar, " Calendar View", () -> showView(VIEW_CALENDAR));
        sidebar.add(Box.createVerticalStrut(15));
        
        // Báo cáo section
        addSectionHeader(sidebar, "BÁO CÁO");
        addSidebarItem(sidebar, " Báo cáo công việc", () -> showBaoCaoCongViec());
        sidebar.add(Box.createVerticalStrut(15));
        
        // Tools section
        addSectionHeader(sidebar, "CÔNG CỤ");
        addSidebarItem(sidebar, " Hộp thư", () -> showInbox());
        addSidebarItem(sidebar, " Task quá hạn", () -> showOverdueTasks());
        sidebar.add(Box.createVerticalStrut(15));
        
        // Settings & Logout
        sidebar.add(Box.createVerticalGlue());
        addSidebarItem(sidebar, " Cài đặt", () -> showSettings());
        addSidebarItem(sidebar, " Đăng xuất", () -> logout());
        
        return sidebar;
    }
    
    private JPanel createProfileSection() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setOpaque(false);
        
        JLabel avatar = createAvatar();
        panel.add(avatar, BorderLayout.WEST);
        
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);
        
        JLabel nameLabel = new JLabel(username);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        nameLabel.setForeground(TEXT_PRIMARY);
        
        JLabel roleLabel = new JLabel("Nhân viên");
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        roleLabel.setForeground(TEXT_SECONDARY);
        
        infoPanel.add(nameLabel);
        infoPanel.add(roleLabel);
        panel.add(infoPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JLabel createAvatar() {
        JLabel avatar = new JLabel();
        try {
            File file = new File(AVATAR_PATH);
            int size = 45;
            BufferedImage img = ImageIO.read(file);
            Image scaledImg = img.getScaledInstance(size, size, Image.SCALE_SMOOTH);
            
            BufferedImage circleImage = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = circleImage.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setClip(new Ellipse2D.Float(0, 0, size, size));
            g2.drawImage(scaledImg, 0, 0, size, size, null);
            g2.setClip(null);
            g2.setStroke(new BasicStroke(2f));
            g2.setColor(TEXT_PRIMARY);
            g2.drawOval(0, 0, size - 1, size - 1);
            g2.dispose();
            
            avatar.setIcon(new ImageIcon(circleImage));
        } catch (Exception e) {
            avatar.setText("NV");
            avatar.setFont(new Font("Arial", Font.BOLD, 30));
            avatar.setForeground(TEXT_SECONDARY);
        }
        return avatar;
    }
    
    private void addSectionHeader(JPanel parent, String text) {
        JLabel header = new JLabel(text);
        header.setFont(new Font("Segoe UI", Font.BOLD, 11));
        header.setForeground(TEXT_SECONDARY);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.setBorder(new EmptyBorder(10, 5, 5, 5));
        parent.add(header);
    }
    
    private void addSidebarItem(JPanel parent, String text, Runnable action) {
        JLabel item = new JLabel(text);
        item.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        item.setForeground(new Color(220, 220, 220));
        item.setOpaque(true);
        item.setBackground(BG_CARD);
        item.setBorder(new EmptyBorder(8, 12, 8, 12));
        item.setAlignmentX(Component.LEFT_ALIGNMENT);
        item.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        item.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                item.setBackground(new Color(40, 40, 40));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                item.setBackground(BG_CARD);
            }
            @Override
            public void mouseClicked(MouseEvent e) {
                action.run();
            }
        });
        
        parent.add(item);
        parent.add(Box.createVerticalStrut(3));
    }
    
    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout(15, 10));
        topBar.setBackground(BG_SECONDARY);
        topBar.setBorder(new EmptyBorder(12, 20, 12, 20));
        topBar.setPreferredSize(new Dimension(getWidth(), 60));
        
        lblCurrentScreen = new JLabel("Trang chủ");
        lblCurrentScreen.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblCurrentScreen.setForeground(TEXT_PRIMARY);
        topBar.add(lblCurrentScreen, BorderLayout.WEST);
        
        JTextField searchField = new JTextField("Tìm kiếm task...");
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setBackground(BG_CARD);
        searchField.setForeground(TEXT_SECONDARY);
        searchField.setBorder(new EmptyBorder(8, 12, 8, 12));
        searchField.setPreferredSize(new Dimension(400, 35));
        topBar.add(searchField, BorderLayout.CENTER);
        
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightPanel.setOpaque(false);
        
        JButton btnNotifications = new JButton("Thông báo");
        btnNotifications.setBackground(BG_CARD);
        btnNotifications.setForeground(TEXT_PRIMARY);
        btnNotifications.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        rightPanel.add(btnNotifications);
        
        JLabel lblUsername = new JLabel("Nhân viên " + username);
        lblUsername.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblUsername.setForeground(TEXT_SECONDARY);
        rightPanel.add(lblUsername);
        
        topBar.add(rightPanel, BorderLayout.EAST);
        
        return topBar;
    }
    
    private void showView(String viewName) {
        contentPanel.removeAll();
        contentPanel.add(createTopBar(), BorderLayout.NORTH);
        
        JPanel viewPanel = null;
        String displayName = viewName;
        switch (viewName) {
            case "Dashboard":
            default:
                viewPanel = new DashboardPanel();
                displayName = "Trang chủ";
                break;
            case VIEW_LIST:
                // GiaoViecBaoCaoUI là UI cho nhân viên xem task và nộp báo cáo
                viewPanel = new GiaoViecBaoCaoUI(email);
                displayName = "Danh sách công việc";
                break;
            case VIEW_KANBAN:
                viewPanel = new KanbanBoardUI(email);
                displayName = "Kanban Board";
                break;
            case VIEW_CALENDAR:
                viewPanel = new CalendarViewUI();
                displayName = "Calendar View";
                break;
        }
        
        if (viewPanel != null) {
            contentPanel.add(viewPanel, BorderLayout.CENTER);
        }
        
        contentPanel.revalidate();
        contentPanel.repaint();
        setTitle("Task Management - " + displayName);
        if (lblCurrentScreen != null) {
            lblCurrentScreen.setText(displayName);
        }
    }
    
    /**
     * Hiển thị màn hình Báo cáo công việc - xem lịch sử báo cáo đã nộp
     */
    private void showBaoCaoCongViec() {
        contentPanel.removeAll();
        contentPanel.add(createTopBar(), BorderLayout.NORTH);
        
        // Tạo panel hiển thị lịch sử báo cáo
        JPanel baoCaoPanel = createBaoCaoPanel();
        contentPanel.add(baoCaoPanel, BorderLayout.CENTER);
        
        contentPanel.revalidate();
        contentPanel.repaint();
        if (lblCurrentScreen != null) {
            lblCurrentScreen.setText("Báo cáo công việc");
        }
    }
    
    /**
     * Tạo panel hiển thị lịch sử báo cáo đã nộp
     */
    private JPanel createBaoCaoPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_PRIMARY);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Header
        JLabel header = new JLabel("Lịch sử báo cáo công việc");
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setForeground(TEXT_PRIMARY);
        panel.add(header, BorderLayout.NORTH);
        
        // Table để hiển thị báo cáo
        String[] columns = {"ID Task", "Tiêu đề", "Ngày nộp", "Trạng thái", "File đính kèm", "Ghi chú"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable table = new JTable(model);
        table.setBackground(BG_CARD);
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(new Color(50, 50, 50));
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        // Load dữ liệu báo cáo
        loadBaoCaoData(model);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * Load dữ liệu báo cáo từ database
     */
    private void loadBaoCaoData(DefaultTableModel model) {
        try {
            MyJDBC dbService = new MyJDBC();
            int maNguoiDung = dbService.getMaNguoiDungByEmail(email != null ? email : "");
            
            // Query để lấy lịch sử báo cáo
            String sql = "SELECT bc.MaNhiemVu, nv.TieuDe, bc.NgayNop, " +
                        "CASE WHEN nv.MaTrangThai = 3 THEN 'Đã nộp' " +
                        "     WHEN nv.MaTrangThai = 4 THEN 'Đã duyệt' " +
                        "     WHEN nv.MaTrangThai = 5 THEN 'Từ chối' " +
                        "     ELSE 'Chưa xác định' END AS TrangThai, " +
                        "bc.TenFile, bc.GhiChu " +
                        "FROM BaoCaoNhiemVu bc " +
                        "INNER JOIN NhiemVu nv ON bc.MaNhiemVu = nv.MaNhiemVu " +
                        "WHERE bc.MaNguoiNop = ? " +
                        "ORDER BY bc.NgayNop DESC";
            
            java.sql.Connection conn = DatabaseConnection.getConnection();
            java.sql.PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, maNguoiDung);
            java.sql.ResultSet rs = ps.executeQuery();
            
            model.setRowCount(0);
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("MaNhiemVu"),
                    rs.getString("TieuDe"),
                    rs.getTimestamp("NgayNop"),
                    rs.getString("TrangThai"),
                    rs.getString("TenFile"),
                    rs.getString("GhiChu")
                };
                model.addRow(row);
            }
            
            rs.close();
            ps.close();
            conn.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi khi tải dữ liệu báo cáo: " + e.getMessage(), 
                "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showFavorites() {
        JOptionPane.showMessageDialog(this, "Tính năng Yêu thích đang phát triển", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showProjects() {
        showView(VIEW_LIST);
    }
    
    private void showInbox() {
        try {
            int maNguoiDung = new MyJDBC().getMaNguoiDungByEmail(email != null ? email : "");
            contentPanel.removeAll();
            contentPanel.add(createTopBar(), BorderLayout.NORTH);
            
            // TODO: Giả sử bạn có file InboxUI.java là một JPanel
            // contentPanel.add(new InboxUI(maNguoiDung), BorderLayout.CENTER);
            
            // Tạm thời hiển thị thông báo
            JOptionPane.showMessageDialog(this, "Chuyển sang màn hình Hộp thư (chưa implement)");

            contentPanel.revalidate();
            contentPanel.repaint();
            if (lblCurrentScreen != null) {
                lblCurrentScreen.setText("Hộp thư");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showOverdueTasks() {
        // TODO: Mở màn hình GiaoViecBaoCaoUI (vì nó là list view của nhân viên)
        // Hoặc mở TaskManagementUI với filter
        
        JOptionPane.showMessageDialog(this, "Chuyển sang màn hình Task quá hạn (chưa implement)");
        // showView(VIEW_LIST);
    }
    
    private void showSettings() {
        JOptionPane.showMessageDialog(this, "Tính năng Cài đặt đang phát triển", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn đăng xuất?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            // *** ĐÃ SỬA: Bỏ ghi chú dòng này để gọi LoginUIResizable ***
            SwingUtilities.invokeLater(() -> new LoginUIResizable().setVisible(true));
        }
    }
    
    // Hàm main để chạy test (nếu cần)
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Test với tư cách nhân viên
            new EmployeeMainUI("Employee Name", "employee@example.com").setVisible(true);
        });
    }
}