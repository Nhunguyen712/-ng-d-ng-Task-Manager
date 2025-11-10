import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;


public class AnalyticsDashboardUI extends JPanel {
    
    private final MyJDBC dbService;
    
    public AnalyticsDashboardUI() {
        this.dbService = new MyJDBC();
        setLayout(new BorderLayout());
        setBackground(new Color(18, 22, 32));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Header
        JLabel title = new JLabel(" Phân tích & Thống kê");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        title.setBorder(new EmptyBorder(0, 0, 20, 0));
        add(title, BorderLayout.NORTH);
        
        // Stats grid
        JPanel statsGrid = createStatsGrid();
        add(statsGrid, BorderLayout.CENTER);
        
        loadAnalytics();
    }
    
    private JPanel createStatsGrid() {
        JPanel grid = new JPanel(new GridLayout(2, 3, 20, 20));
        grid.setBackground(new Color(18, 22, 32));
        
        // Stat cards sẽ được thêm vào đây
        for (int i = 0; i < 6; i++) {
            grid.add(createStatCard("Metric " + (i+1), "0", new Color(100, 100, 100)));
        }
        
        return grid;
    }
    
    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new RoundedPanel(16);
        card.setLayout(new BorderLayout(15, 15));
        card.setBackground(new Color(30, 34, 46));
        card.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        titleLabel.setForeground(new Color(200, 200, 200));
        card.add(titleLabel, BorderLayout.NORTH);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLabel.setForeground(color);
        card.add(valueLabel, BorderLayout.CENTER);
        
        return card;
    }
    
    private void loadAnalytics() {
        new Thread(() -> {
            try {
                int totalTasks = dbService.getTotalTaskCount();
                int overdueTasks = dbService.getOverdueTaskCount();
                int inProgress = dbService.getInProgressTaskCount();
                int completedToday = dbService.getCompletedTodayCount();
                
                SwingUtilities.invokeLater(() -> {
                    // Update stat cards với dữ liệu thực
                    // TODO: Implement update logic
                });
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }).start();
    }
}

