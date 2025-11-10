import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException; // <-- THÊM IMPORT
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter; // <-- THÊM IMPORT
import java.util.List;
import java.util.HashMap;
import java.util.Map;


public class CalendarViewUI extends JPanel {
    
    private final MyJDBC dbService;
    private JPanel calendarGrid;
    private YearMonth currentMonth;
    private Map<LocalDate, Integer> taskCountMap;
    private JLabel monthLabel; // <-- THÊM BIẾN NÀY
    
    public CalendarViewUI() {
        this.dbService = new MyJDBC();
        this.currentMonth = YearMonth.now();
        this.taskCountMap = new HashMap<>();
        setLayout(new BorderLayout());
        setBackground(new Color(18, 22, 32));
        
        // Header với navigation
        JPanel header = createCalendarHeader();
        add(header, BorderLayout.NORTH);
        
        // Calendar grid
        calendarGrid = new JPanel(new GridLayout(0, 7, 5, 5));
        calendarGrid.setBackground(new Color(18, 22, 32));
        calendarGrid.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JScrollPane scrollPane = new JScrollPane(calendarGrid);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);
        
        loadCalendar();
    }
    
    private JPanel createCalendarHeader() {
        JPanel header = new JPanel(new BorderLayout(15, 10));
        header.setBackground(new Color(24, 28, 40));
        header.setBorder(new EmptyBorder(15, 20, 15, 20));
        
        // Month navigation
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        navPanel.setOpaque(false);
        
        JButton btnPrev = new JButton("◀");
        btnPrev.addActionListener(e -> {
            currentMonth = currentMonth.minusMonths(1);
            loadCalendar();
        });
        
        // Khởi tạo monthLabel ở đây
        monthLabel = new JLabel();
        monthLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        monthLabel.setForeground(Color.WHITE);
        updateMonthLabel(monthLabel); // Cập nhật lần đầu
        
        JButton btnNext = new JButton("▶");
        btnNext.addActionListener(e -> {
            currentMonth = currentMonth.plusMonths(1);
            loadCalendar();
        });
        
        navPanel.add(btnPrev);
        navPanel.add(monthLabel);
        navPanel.add(btnNext);
        
        header.add(navPanel, BorderLayout.WEST);
        
        JButton btnToday = new JButton("Hôm nay");
        btnToday.setBackground(new Color(33, 150, 243));
        btnToday.setForeground(Color.WHITE);
        btnToday.addActionListener(e -> {
            currentMonth = YearMonth.now();
            loadCalendar();
        });
        header.add(btnToday, BorderLayout.EAST);
        
        return header;
    }
    
    private void updateMonthLabel(JLabel label) {
        // Định dạng tháng/năm
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM yyyy");
        label.setText(currentMonth.format(formatter));
    }
    
    private void loadCalendar() {
        calendarGrid.removeAll();
        updateMonthLabel(this.monthLabel); // <-- CẬP NHẬT LABEL THÁNG
        
        // Day headers
        String[] dayNames = {"CN", "T2", "T3", "T4", "T5", "T6", "T7"};
        for (String day : dayNames) {
            JLabel dayHeader = new JLabel(day, SwingConstants.CENTER);
            dayHeader.setFont(new Font("Segoe UI", Font.BOLD, 12));
            dayHeader.setForeground(new Color(200, 200, 200));
            dayHeader.setOpaque(true);
            dayHeader.setBackground(new Color(30, 34, 46));
            calendarGrid.add(dayHeader);
        }
        
        // Load tasks for the month
        loadTasksForMonth(); // <-- BÂY GIỜ SẼ CHẠY THẬT
        
        // Calendar days
        LocalDate firstDay = currentMonth.atDay(1);
        int daysInMonth = currentMonth.lengthOfMonth();
        // Sửa logic ngày bắt đầu (0=Thứ 2, 6=Chủ Nhật)
        int startDayOfWeek = firstDay.getDayOfWeek().getValue() % 7; // 0 = CN, 1 = T2 ... 6 = T7
        
        // Empty cells before first day
        for (int i = 0; i < startDayOfWeek; i++) {
            calendarGrid.add(createEmptyDayCell());
        }
        
        // Days of month
        for (int day = 1; day <= daysInMonth; day++) {
            LocalDate date = currentMonth.atDay(day);
            calendarGrid.add(createDayCell(date, day));
        }
        
        calendarGrid.revalidate();
        calendarGrid.repaint();
    }
    
    private JPanel createDayCell(LocalDate date, int day) {
        // (Giữ nguyên code)
        JPanel cell = new RoundedPanel(8);
        cell.setLayout(new BorderLayout(5, 5));
        cell.setBackground(new Color(30, 34, 46));
        cell.setBorder(new EmptyBorder(8, 8, 8, 8));
        cell.setPreferredSize(new Dimension(120, 100));
        
        // Day number
        JLabel dayLabel = new JLabel(String.valueOf(day));
        dayLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        dayLabel.setForeground(Color.WHITE);
        cell.add(dayLabel, BorderLayout.NORTH);
        
        // Task count
        int taskCount = taskCountMap.getOrDefault(date, 0);
        if (taskCount > 0) {
            String taskText = (taskCount == 1) ? "1 task" : taskCount + " tasks";
            JLabel countLabel = new JLabel(taskText);
            countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            countLabel.setForeground(new Color(100, 200, 255));
            cell.add(countLabel, BorderLayout.CENTER);
        }
        
        // Highlight today
        if (date.equals(LocalDate.now())) {
            cell.setBackground(new Color(33, 150, 243, 50));
            cell.setBorder(BorderFactory.createLineBorder(new Color(33, 150, 243), 2));
        }
        
        return cell;
    }
    
    private JPanel createEmptyDayCell() {
        // (Giữ nguyên code)
        JPanel cell = new JPanel();
        cell.setBackground(new Color(18, 22, 32));
        cell.setPreferredSize(new Dimension(120, 100));
        return cell;
    }
    
    // === SỬA LẠI HÀM NÀY ===
    private void loadTasksForMonth() {
        taskCountMap.clear();
        try {
            // 1. Lấy ngày đầu và cuối tháng
            LocalDate startDate = currentMonth.atDay(1);
            LocalDate endDate = currentMonth.atEndOfMonth();
            
            // 2. Gọi Hàm 30 từ MyJDBC.java (Hàm này đã có trong code MyJDBC của bạn)
            List<TaskCardData> tasks = dbService.getTasksByDateRange(startDate, endDate);
            
            // 3. Đếm số task cho mỗi ngày
            for (TaskCardData task : tasks) {
                LocalDate taskDate = parseDate(task.getHanChot()); // Dùng hàm parseDate
                if (taskDate != null) {
                    taskCountMap.put(taskDate, taskCountMap.getOrDefault(taskDate, 0) + 1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi tải dữ liệu lịch: " + e.getMessage(), "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // === THÊM HÀM MỚI NÀY ===
    /**
     * Chuyển đổi chuỗi Hạn chót (từ TaskCardData) sang LocalDate.
     * Định dạng của TaskCardData là "d/MM/yyyy HH:mm".
     */
    private LocalDate parseDate(String hanChotString) {
        if (hanChotString == null || hanChotString.equals("N/A")) {
            return null;
        }
        try {
            // Định dạng này phải khớp 100% với định dạng trong MyJDBC (Hàm formatDateTime)
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d/MM/yyyy HH:mm");
            return LocalDate.parse(hanChotString, formatter);
        } catch (Exception e) {
            // In ra lỗi nếu định dạng ngày tháng bị sai
            System.err.println("Lỗi parse ngày: " + hanChotString + " - " + e.getMessage());
            return null;
        }
    }
    
    // Lớp nội bộ để vẽ panel bo góc (Giữ nguyên)
    private class RoundedPanel extends JPanel {
        private int cornerRadius = 15;
        public RoundedPanel(int radius) {
            super();
            this.cornerRadius = radius;
            setOpaque(false);
        }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Dimension arcs = new Dimension(cornerRadius, cornerRadius);
            int width = getWidth();
            int height = getHeight();
            Graphics2D graphics = (Graphics2D) g;
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setColor(getBackground());
            graphics.fillRoundRect(0, 0, width-1, height-1, arcs.width, arcs.height);
            graphics.setColor(getForeground());
        }
    }
}