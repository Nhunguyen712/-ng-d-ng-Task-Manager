// Tên file: DashboardPanel.java
import javax.swing.*;
import java.awt.*;
import javax.swing.border.EmptyBorder;
import java.sql.SQLException;
import java.util.List;

public class DashboardPanel extends JPanel {

    private final MyJDBC dbService = new MyJDBC();
    
    private JPanel taskListSection; 

    public DashboardPanel() {
        setLayout(new BorderLayout(20, 0));
        setBackground(new Color(18, 22, 32)); 
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBackground(new Color(18, 22, 32));
        
        // Thêm phần Task Section Placeholder
        leftPanel.add(createTaskSectionPlaceholder()); 

        JPanel rightPanel = createWeekStatsPanel();

        add(leftPanel, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);
    }

    // Tạo Khung chứa và bắt đầu tải dữ liệu trên một Thread riêng
    private JPanel createTaskSectionPlaceholder() {
        taskListSection = new JPanel();
        taskListSection.setLayout(new BoxLayout(taskListSection, BoxLayout.Y_AXIS));
        taskListSection.setBackground(new Color(18, 22, 32));
        taskListSection.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Tiêu đề
        JLabel title = new JLabel("CÔNG VIỆC HÔM NAY");
        title.setFont(new Font("Segoe UI", Font.BOLD, 13));
        title.setForeground(Color.LIGHT_GRAY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        taskListSection.add(title);
        taskListSection.add(Box.createVerticalStrut(10));
        
        JLabel loadingLabel = new JLabel("Đang tải dữ liệu...");
        loadingLabel.setForeground(Color.YELLOW);
        loadingLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        taskListSection.add(loadingLabel);

        // BẮT ĐẦU TẢI CSDL TRÊN THREAD RIÊNG
        new Thread(() -> loadTasks()).start();

        return taskListSection;
    }

    private void loadTasks() {
        try {
            // Lấy dữ liệu
            List<DashboardTask> tasks = dbService.getTodayTasks();
            
            // Cập nhật giao diện trên luồng UI chính
            SwingUtilities.invokeLater(() -> {
                taskListSection.removeAll();
                
                // Thêm lại tiêu đề
                JLabel title = new JLabel("CÔNG VIỆC HÔM NAY");
                title.setFont(new Font("Segoe UI", Font.BOLD, 13));
                title.setForeground(Color.LIGHT_GRAY);
                taskListSection.add(title);
                taskListSection.add(Box.createVerticalStrut(10));

                if (tasks.isEmpty()) {
                    JLabel empty = new JLabel("Không có công việc nào hôm nay.");
                    empty.setForeground(new Color(150, 150, 150));
                    empty.setFont(new Font("Segoe UI", Font.ITALIC, 12));
                    taskListSection.add(empty);
                } else {
                    for (DashboardTask task : tasks) {
                        // SỬA LỖI GỌI HÀM: Dùng getMauUuTienHex()
                        taskListSection.add(createTaskCard(
                            task.getTieuDe().toUpperCase(), 
                            task.getTenUuTien().toUpperCase(), 
                            Color.decode(task.getMauUuTienHex()), // Chuyển HEX String sang Color
                            task.getThoiGian()
                        ));
                        taskListSection.add(Box.createVerticalStrut(10));
                    }
                }
                taskListSection.revalidate();
                taskListSection.repaint();
            });

        } catch (SQLException e) {
            SwingUtilities.invokeLater(() -> {
                taskListSection.removeAll();
                JLabel title = new JLabel("CÔNG VIỆC HÔM NAY");
                title.setFont(new Font("Segoe UI", Font.BOLD, 13));
                title.setForeground(Color.LIGHT_GRAY);
                taskListSection.add(title);
                taskListSection.add(Box.createVerticalStrut(10));
                
                JLabel error = new JLabel("❌ Lỗi CSDL: " + e.getMessage());
                error.setForeground(Color.RED);
                taskListSection.add(error);
                taskListSection.revalidate();
                taskListSection.repaint();
            });
        }
    }
    
    // =====================================================
    // CÁC HÀM TIỆN ÍCH (Khôi phục)
    // =====================================================
    private JPanel createTaskCard(String title, String tenUuTien, Color priorityColor, String time) {
        // LƯU Ý: Hàm này chỉ là phiên bản rút gọn, bạn có thể thay thế bằng code chi tiết hơn.
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setOpaque(false);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel rounded = new RoundedPanel(16); // Sử dụng RoundedPanel từ file riêng
        rounded.setLayout(new BoxLayout(rounded, BoxLayout.Y_AXIS));
        rounded.setOpaque(false);
        rounded.setBackground(Color.decode("#363640"));
        rounded.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titleLabel.setForeground(Color.WHITE);

        JLabel priorityLabel = new JLabel("Ưu tiên: " + tenUuTien);
        priorityLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        priorityLabel.setForeground(priorityColor);
        
        JLabel timeLabel = new JLabel("Hạn: " + time);
        timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        timeLabel.setForeground(new Color(150, 150, 150));
        
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(titleLabel, BorderLayout.WEST);
        top.add(priorityLabel, BorderLayout.EAST); // Ưu tiên nằm ở góc

        rounded.add(top);
        rounded.add(Box.createVerticalStrut(5));
        rounded.add(timeLabel);

        card.add(rounded);
        return card;
    }

    private JPanel createWeekStatsPanel() {
        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(new Color(18, 22, 32));
        container.setPreferredSize(new Dimension(260, 0)); 
        container.setMinimumSize(new Dimension(260, 0));
        
        JPanel rounded = new RoundedPanel(28); 
        rounded.setLayout(new BoxLayout(rounded, BoxLayout.Y_AXIS));
        rounded.setOpaque(false);
        rounded.setBackground(new Color(24, 28, 40));
        rounded.setBorder(new EmptyBorder(30, 20, 30, 20));

        JLabel title = new JLabel("THÀNH TÍCH TUẦN", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 13));
        title.setForeground(Color.LIGHT_GRAY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        rounded.add(title);
        rounded.add(Box.createVerticalStrut(25));

        rounded.add(createCenteredStatItem("Đúng hạn", "22/24", new Color(80, 255, 100)));
        rounded.add(Box.createVerticalStrut(15));
        rounded.add(createCenteredStatItem("Đang thực hiện", "2", new Color(255, 215, 0)));
        rounded.add(Box.createVerticalStrut(15));
        rounded.add(createCenteredStatItem("Thời gian làm", "30 giờ", Color.WHITE));
        rounded.add(Box.createVerticalGlue());

        container.add(rounded, BorderLayout.CENTER);
        return container;
    }

    private JPanel createCenteredStatItem(String label, String value, Color color) {
        JPanel item = new JPanel();
        item.setLayout(new BoxLayout(item, BoxLayout.Y_AXIS));
        item.setOpaque(false);
        item.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lbl = new JLabel(label, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(new Color(190, 190, 190));
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel val = new JLabel(value, SwingConstants.CENTER);
        val.setFont(new Font("Segoe UI", Font.BOLD, 13));
        val.setForeground(color);
        val.setAlignmentX(Component.CENTER_ALIGNMENT);

        item.add(lbl);
        item.add(val);
        return item;
    }
    
    // HÀM MAIN ĐỂ CHẠY THỬ
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Dashboard Test");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            DashboardPanel dashboard = new DashboardPanel(); 
            frame.setContentPane(dashboard);
            frame.setSize(1200, 700);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
    
}