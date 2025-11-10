
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;


public class LichLamViecUI extends JPanel {
    
    public LichLamViecUI() {
        setLayout(new BorderLayout(20, 20));
        setBackground(Color.decode("#181818")); 
        setBorder(new EmptyBorder(30, 30, 30, 30));

        JLabel title = new JLabel("LỊCH LÀM VIỆC VÀ GIAO VIỆC");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        
        JLabel content = new JLabel("<html><p style='color: gray; padding-top: 10px;'>Đây là nơi sẽ chứa lịch Kanban/Lịch trình chi tiết.</p></html>");
        content.setFont(new Font("Arial", Font.PLAIN, 14));
        
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(title, BorderLayout.NORTH);
        header.add(content, BorderLayout.CENTER);

        JTextArea calendarView = new JTextArea("Ngày hôm nay:\n- Task 1: Thiết kế Banner (Cao)\n- Task 2: Báo cáo Q3 (Khẩn cấp)");
        calendarView.setEditable(false);
        calendarView.setBackground(new Color(36, 40, 54));
        calendarView.setForeground(Color.WHITE);
        calendarView.setFont(new Font("Monospaced", Font.PLAIN, 16));
        JScrollPane scrollPane = new JScrollPane(calendarView);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        add(header, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

}