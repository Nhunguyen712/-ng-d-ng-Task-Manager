import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;


public class GanttChartUI extends JPanel {
    
    private final MyJDBC dbService;
    private JPanel ganttPanel;
    
    public GanttChartUI() {
        this.dbService = new MyJDBC();
        setLayout(new BorderLayout());
        setBackground(new Color(18, 22, 32));
        
        // Header
        JPanel header = createHeader();
        add(header, BorderLayout.NORTH);
        
        // Gantt chart area
        ganttPanel = new JPanel();
        ganttPanel.setLayout(new BoxLayout(ganttPanel, BoxLayout.Y_AXIS));
        ganttPanel.setBackground(new Color(18, 22, 32));
        
        JScrollPane scrollPane = new JScrollPane(ganttPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);
        
        loadGanttData();
    }
    
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(15, 10));
        header.setBackground(new Color(24, 28, 40));
        header.setBorder(new EmptyBorder(15, 20, 15, 20));
        
        JLabel title = new JLabel("Gantt Chart");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        
        return header;
    }
    
    private void loadGanttData() {
        ganttPanel.removeAll();
        
        try {
            List<TaskCardData> tasks = dbService.getTatCaNhiemVu(null, null, null, null);
            
            for (TaskCardData task : tasks) {
                JPanel ganttBar = createGanttBar(task);
                ganttPanel.add(ganttBar);
                ganttPanel.add(Box.createVerticalStrut(5));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
        
        ganttPanel.revalidate();
        ganttPanel.repaint();
    }
    
    private JPanel createGanttBar(TaskCardData task) {
        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setBackground(new Color(30, 34, 46));
        bar.setBorder(new EmptyBorder(10, 15, 10, 15));
        bar.setPreferredSize(new Dimension(getWidth(), 50));
        
        // Task name
        JLabel nameLabel = new JLabel(task.getTieuDe());
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setPreferredSize(new Dimension(200, 30));
        bar.add(nameLabel, BorderLayout.WEST);
        
        // Timeline bar (placeholder)
        JPanel timelineBar = new JPanel();
        timelineBar.setBackground(Color.decode(task.getMauTrangThaiHex()));
        timelineBar.setPreferredSize(new Dimension(300, 30));
        bar.add(timelineBar, BorderLayout.CENTER);
        
        // Deadline
        JLabel deadlineLabel = new JLabel("Gantt Chart" + task.getHanChot());
        deadlineLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        deadlineLabel.setForeground(new Color(150, 150, 150));
        bar.add(deadlineLabel, BorderLayout.EAST);
        
        return bar;
    }
}

