// Tên file: EnhancedMainUI.java
// ĐÃ CẬP NHẬT: Thêm lại mục "Đánh giá nhân viên" vào sidebar

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.border.EmptyBorder;

public class EnhancedMainUI extends JFrame {
    
    private static final String AVATAR_PATH = "D:\\app\\khi.jpg";
    private final String username;
    private final String managerEmail;
    private JPanel contentPanel;
    private JPanel sidebar;
    
    private static final String VIEW_LIST = "List View";
    
    public EnhancedMainUI(String username, String email) {
        this.username = username;
        this.managerEmail = email;
        setTitle("Task Management - " + username);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 800);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(18, 22, 32));
        
        sidebar = createEnhancedSidebar();
        add(sidebar, BorderLayout.WEST);
        
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(new Color(18, 22, 32));
        add(contentPanel, BorderLayout.CENTER);
        
        JPanel topBar = createTopBar();
        contentPanel.add(topBar, BorderLayout.NORTH);
        
        showView("Dashboard");
        
        setVisible(true);
    }
    
    private JPanel createEnhancedSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(15, 18, 15));
        sidebar.setPreferredSize(new Dimension(260, getHeight()));
        sidebar.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JLabel logo = new JLabel(" TASKFLOW", SwingConstants.CENTER);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(20));
        
        JPanel profilePanel = createProfileSection();
        sidebar.add(profilePanel);
        sidebar.add(Box.createVerticalStrut(20));
        
        addSectionHeader(sidebar, "WORKSPACE");
        addSidebarItem(sidebar, " Trang chủ", () -> showView("Dashboard"));
        sidebar.add(Box.createVerticalStrut(15));
        
        if (managerEmail != null) {
            addSectionHeader(sidebar, "QUẢN LÝ");
            addSidebarItem(sidebar, " Quản lý nhân viên", () -> showEmployeeManagement());
            addSidebarItem(sidebar, " Reports", () -> showReports());
            
            // *** MỤC ĐÃ ĐƯỢC THÊM LẠI ***
            addSidebarItem(sidebar, " Đánh giá nhân viên", () -> showEmployeeEvaluation());
            
            sidebar.add(Box.createVerticalStrut(15));
        }
        
        addSectionHeader(sidebar, "CÔNG CỤ");
        addSidebarItem(sidebar, " Giao việc mới", () -> {
            SwingUtilities.invokeLater(() -> new CreateTaskForm(this));
        });
        addSidebarItem(sidebar, " Hộp thư", () -> showInbox());
        addSidebarItem(sidebar, " Task quá hạn", () -> showOverdueTasks());
        sidebar.add(Box.createVerticalStrut(15));
        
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
        nameLabel.setForeground(Color.WHITE);
        JLabel roleLabel = new JLabel(managerEmail != null ? "Quản lý" : "Nhân viên");
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        roleLabel.setForeground(new Color(150, 150, 150));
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
            g2.setColor(Color.WHITE);
            g2.drawOval(0, 0, size - 1, size - 1);
            g2.dispose();
            avatar.setIcon(new ImageIcon(circleImage));
        } catch (Exception e) {
            avatar.setText("QL");
            avatar.setFont(new Font("Arial", Font.BOLD, 30));
            avatar.setForeground(Color.LIGHT_GRAY);
        }
        return avatar;
    }
    
    private void addSectionHeader(JPanel parent, String text) {
        JLabel header = new JLabel(text);
        header.setFont(new Font("Segoe UI", Font.BOLD, 11));
        header.setForeground(new Color(150, 150, 150));
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.setBorder(new EmptyBorder(10, 5, 5, 5));
        parent.add(header);
    }
    
    private void addSidebarItem(JPanel parent, String text, Runnable action) {
        JLabel item = new JLabel(text);
        item.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        item.setForeground(new Color(200, 200, 200));
        item.setOpaque(true);
        item.setBackground(new Color(20, 24, 28));
        item.setBorder(new EmptyBorder(8, 12, 8, 12));
        item.setAlignmentX(Component.LEFT_ALIGNMENT);
        item.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        item.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { item.setBackground(new Color(40, 44, 56)); }
            @Override public void mouseExited(MouseEvent e) { item.setBackground(new Color(20, 24, 28)); }
            @Override public void mouseClicked(MouseEvent e) { action.run(); }
        });
        
        parent.add(item);
        parent.add(Box.createVerticalStrut(3));
    }
    
    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout(15, 10));
        topBar.setBackground(new Color(24, 28, 40));
        topBar.setBorder(new EmptyBorder(12, 20, 12, 20));
        topBar.setPreferredSize(new Dimension(getWidth(), 60));
        
        JTextField searchField = new JTextField(" Tìm kiếm task...");
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setBackground(new Color(30, 34, 46));
        searchField.setForeground(new Color(200, 200, 200));
        searchField.setBorder(new EmptyBorder(8, 12, 8, 12));
        searchField.setPreferredSize(new Dimension(400, 35));
        topBar.add(searchField, BorderLayout.WEST);
        
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightPanel.setOpaque(false);
        JButton btnNotifications = new JButton("Thông báo");
        btnNotifications.setBackground(new Color(30, 34, 46));
        btnNotifications.setForeground(Color.WHITE);
        btnNotifications.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        rightPanel.add(btnNotifications);
        topBar.add(rightPanel, BorderLayout.EAST);
        
        return topBar;
    }
    
    private void showView(String viewName) {
        contentPanel.removeAll();
        contentPanel.add(createTopBar(), BorderLayout.NORTH);
        
        JPanel viewPanel = null;
        switch (viewName) {
            case "Dashboard":
                viewPanel = new DashboardPanel();
                break;
            case VIEW_LIST: 
            default:
                viewPanel = new TaskManagementUI(managerEmail);
                viewName = "List View";
                break;
        }
        
        if (viewPanel != null) {
            contentPanel.add(viewPanel, BorderLayout.CENTER);
        }
        
        contentPanel.revalidate();
        contentPanel.repaint();
        setTitle("Task Management - " + viewName);
    }
    
    // --- Các hàm xử lý sự kiện ---
    
    private void showEmployeeManagement() {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Quản lý nhân viên");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setContentPane(new QuanLyNhanVienUI()); // Đặt JPanel vào frame
            frame.pack();
            frame.setLocationRelativeTo(this);
            frame.setVisible(true);
        });
    }
    
    private void showReports() {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Báo cáo & Xuất CSV");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setContentPane(new TaskManagementUI(managerEmail));
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    // *** HÀM MỚI ĐƯỢC THÊM LẠI ***
    private void showEmployeeEvaluation() {
        contentPanel.removeAll();
        contentPanel.add(createTopBar(), BorderLayout.NORTH);
        
        JPanel evaluationPanel = createEvaluationPanel(); // Gọi hàm helper bên dưới
        contentPanel.add(evaluationPanel, BorderLayout.CENTER);
        
        contentPanel.revalidate();
        contentPanel.repaint();
        setTitle("Task Management - Đánh giá nhân viên");
    }

    // *** HÀM HELPER MỚI ĐƯỢC THÊM LẠI (TỪ MAINUI) ***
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
    
    private void showInbox() {
        try {
            int maNguoiDung = new MyJDBC().getMaNguoiDungByEmail(managerEmail != null ? managerEmail : "");
            contentPanel.removeAll();
            contentPanel.add(createTopBar(), BorderLayout.NORTH);
            // TODO: Tạo file InboxUI.java
            // contentPanel.add(new InboxUI(maNguoiDung), BorderLayout.CENTER);
            JOptionPane.showMessageDialog(this, "Chuyển sang màn hình Hộp thư (chưa implement)");
            contentPanel.revalidate();
            contentPanel.repaint();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showOverdueTasks() {
        showView(VIEW_LIST);
    }
    
    private void showSettings() {
        JOptionPane.showMessageDialog(this, "Tính năng Cài đặt đang phát triển", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn đăng xuất?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            SwingUtilities.invokeLater(() -> new LoginUIResizable().setVisible(true));
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new EnhancedMainUI("Manager Name", "manager@example.com").setVisible(true);
        });
    }
}