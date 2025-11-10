import javax.swing.*;
import java.awt.*;
import javax.swing.border.EmptyBorder;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.DayOfWeek;

class TopBarPanel extends JPanel { 
    
    private final MyJDBC dbService = new MyJDBC();
    private JLabel greetingLabel;
    private JLabel dateLabel;
    private JLabel todayTaskValueLabel;
    private JLabel todayTaskSubLabel;
    private JProgressBar todayTaskProgress;
    private JLabel inProgressValueLabel;
    private JLabel teamOnlineValueLabel;

    public TopBarPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS)); 
        setBackground(new Color(24, 24, 32));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // ===== HEADER =====
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(24, 24, 32));
        
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBackground(new Color(24, 24, 32));

        greetingLabel = new JLabel("Xin chào 👋");
        greetingLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        greetingLabel.setForeground(Color.WHITE);
        greetingLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        dateLabel = new JLabel();
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        dateLabel.setForeground(new Color(180, 180, 180));
        dateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        updateDate();

        leftPanel.add(greetingLabel);
        leftPanel.add(Box.createVerticalStrut(3));
        leftPanel.add(dateLabel);
        
        headerPanel.add(leftPanel, BorderLayout.WEST);
        add(headerPanel);
        add(Box.createVerticalStrut(10));

        // ===== THỐNG KÊ =====
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        statsPanel.setBackground(new Color(24, 24, 32));
        statsPanel.setBorder(new EmptyBorder(10, 5, 0, 5));

        // Tạo các card với JLabel để có thể cập nhật
        JPanel card1 = createStatCard("Công việc hôm nay", todayTaskValueLabel = new JLabel("0"), 
                todayTaskSubLabel = new JLabel("0 đã hoàn thành"), 
                todayTaskProgress = new JProgressBar(0, 1), new Color(128, 90, 255), true);
        
        JPanel card2 = createStatCard("Đang thực hiện", inProgressValueLabel = new JLabel("0"), 
                new JLabel("công việc"), null, new Color(255, 100, 40), false);
        
        JLabel overdueValueLabel = new JLabel("0");
        JPanel card3 = createStatCard("Task quá hạn", overdueValueLabel, 
                new JLabel("cần xử lý"), null, new Color(255, 80, 80), false);
        
        JPanel card4 = createStatCard("Team online", teamOnlineValueLabel = new JLabel("0"), 
                new JLabel("nhân viên"), null, new Color(90, 160, 255), false);

        statsPanel.add(card1);
        statsPanel.add(card2);
        statsPanel.add(card3);
        statsPanel.add(card4);

        add(statsPanel);
        
        // Tải dữ liệu động
        loadStats(overdueValueLabel);
    }
    
    private void updateDate() {
        LocalDate today = LocalDate.now();
        DayOfWeek dayOfWeek = today.getDayOfWeek();
        String[] dayNames = {"Chủ nhật", "Thứ 2", "Thứ 3", "Thứ 4", "Thứ 5", "Thứ 6", "Thứ 7"};
        String dayName = dayNames[dayOfWeek.getValue() % 7];
        String dateStr = dayName + ", " + today.format(DateTimeFormatter.ofPattern("d 'tháng' M, yyyy"));
        dateLabel.setText(dateStr);
    }
    
    private void loadStats(JLabel overdueValueLabel) {
        new Thread(() -> {
            try {
                int todayCount = dbService.getTodayTaskCount();
                int completedToday = dbService.getCompletedTodayCount();
                int inProgress = dbService.getInProgressTaskCount();
                int overdue = dbService.getOverdueTaskCount();
                int teamCount = dbService.getTeamOnlineCount();
                
                SwingUtilities.invokeLater(() -> {
                    todayTaskValueLabel.setText(String.valueOf(todayCount));
                    todayTaskSubLabel.setText(completedToday + " đã hoàn thành");
                    if (todayCount > 0) {
                        todayTaskProgress.setMaximum(todayCount);
                        todayTaskProgress.setValue(completedToday);
                    } else {
                        todayTaskProgress.setMaximum(1);
                        todayTaskProgress.setValue(0);
                    }
                    
                    inProgressValueLabel.setText(String.valueOf(inProgress));
                    overdueValueLabel.setText(String.valueOf(overdue));
                    teamOnlineValueLabel.setText(String.valueOf(teamCount));
                });
            } catch (SQLException e) {
                e.printStackTrace();
                SwingUtilities.invokeLater(() -> {
                    todayTaskValueLabel.setText("Lỗi");
                    inProgressValueLabel.setText("Lỗi");
                    overdueValueLabel.setText("Lỗi");
                    teamOnlineValueLabel.setText("Lỗi");
                });
            }
        }).start();
    }

    // ===== TẠO THẺ CARD =====
    private JPanel createStatCard(String title, JLabel valueLabel, JLabel subLabel, JProgressBar progressBar, Color accentColor, boolean showProgress) {
        JPanel card = new RoundedPanel(20);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(new Color(31, 31, 45));
        card.setBorder(new EmptyBorder(15, 20, 15, 20));
        card.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);
        contentPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subLabel.setForeground(new Color(180, 180, 180));
        subLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        contentPanel.add(valueLabel);
        contentPanel.add(Box.createVerticalStrut(5));
        contentPanel.add(subLabel);

        // ===== THANH TIẾN ĐỘ =====
        if (showProgress && progressBar != null) {
            progressBar.setForeground(accentColor);
            progressBar.setBackground(new Color(60, 60, 75));
            progressBar.setBorderPainted(false);
            progressBar.setPreferredSize(new Dimension(150, 6));
            progressBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 6));
            contentPanel.add(Box.createVerticalStrut(10));
            contentPanel.add(progressBar);
            progressBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(contentPanel);

        return card;
    }
}
