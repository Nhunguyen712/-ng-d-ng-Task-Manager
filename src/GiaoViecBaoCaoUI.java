

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent; // Thêm import cho ActionEvent

public class GiaoViecBaoCaoUI extends JPanel {

    private final MyJDBC dbService;
    private final String userEmail; // Email của user đăng nhập
    private JPanel taskListPanel;
    
    // Các thành phần UI cho Lọc/Tìm kiếm
    private JTextField txtSearch;
    private JComboBox<String> cmbTrangThaiLoc;
    private JComboBox<String> cmbUuTienLoc;
    private JComboBox<String> cmbSortBy;
    private JButton btnSearch;

    public GiaoViecBaoCaoUI(String userEmail) {
        this.dbService = new MyJDBC();
        this.userEmail = userEmail; 
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(new Color(18, 22, 32)); 

        // 1. Panel cho Lọc/Tìm kiếm
        JPanel filterPanel = createFilterPanel();
        add(filterPanel, BorderLayout.NORTH);

        // 2. Panel chứa danh sách Task
        taskListPanel = new JPanel();
        taskListPanel.setLayout(new BoxLayout(taskListPanel, BoxLayout.Y_AXIS));
        taskListPanel.setBackground(new Color(18, 22, 32)); 
        
        JScrollPane scrollPane = new JScrollPane(taskListPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        add(scrollPane, BorderLayout.CENTER);

        // Khởi tạo và tải dữ liệu lần đầu (Không có lọc)
        loadTrangThai();
        loadUuTien();
        loadTasks(null, null, null, null);
    }
    
    // ==========================================================
    // KHỞI TẠO UI LỌC/TÌM KIẾM
    // ==========================================================
    private JPanel createFilterPanel() {
        // 1. Panel chính
        JPanel mainFilterPanel = new RoundedPanel(12);
        mainFilterPanel.setLayout(new BoxLayout(mainFilterPanel, BoxLayout.Y_AXIS));
        mainFilterPanel.setBackground(new Color(30, 34, 46)); 
        mainFilterPanel.setBorder(new EmptyBorder(10, 15, 10, 15));

        // 2. Hàng trên (Top Row)
        JPanel topRowPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topRowPanel.setOpaque(false);

        // Ô tìm kiếm
        txtSearch = new JTextField(30);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtSearch.setBackground(new Color(40, 44, 56));
        txtSearch.setForeground(Color.WHITE);
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(50, 54, 66)),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        txtSearch.setCaretColor(Color.WHITE);
        topRowPanel.add(txtSearch);

        // Nút Tìm kiếm
        btnSearch = new JButton("Tìm kiếm / Lọc");
        btnSearch.setBackground(new Color(123, 104, 238)); // Purple
        btnSearch.setForeground(Color.WHITE);
        btnSearch.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnSearch.setFocusPainted(false);
        btnSearch.setBorder(new EmptyBorder(8, 16, 8, 16));
        topRowPanel.add(btnSearch);
        
        // >>> NÚT GIAO VIỆC MÀ BẠN MUỐN <<<
        JButton btnAddTask = new JButton("Kiểm tra");
        btnAddTask.setBackground(new Color(76, 175, 80)); // Green
        btnAddTask.setForeground(Color.WHITE);
        btnAddTask.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnAddTask.setFocusPainted(false);
        btnAddTask.setBorder(new EmptyBorder(8, 16, 8, 16));
        // >>> SỰ KIỆN CLICK ĐỂ MỞ POPUP <<<
        btnAddTask.addActionListener(e -> openCreateTaskForm());
        topRowPanel.add(btnAddTask);
        
        // 3. Hàng dưới (Bottom Row)
        JPanel bottomRowPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        bottomRowPanel.setOpaque(false); 

        // ComboBox Lọc Trạng thái
        cmbTrangThaiLoc = new JComboBox<>();
        cmbTrangThaiLoc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbTrangThaiLoc.setBackground(new Color(40, 44, 56));
        cmbTrangThaiLoc.setForeground(Color.WHITE);
        
        // ComboBox Lọc Độ ưu tiên
        cmbUuTienLoc = new JComboBox<>();
        cmbUuTienLoc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbUuTienLoc.setBackground(new Color(40, 44, 56));
        cmbUuTienLoc.setForeground(Color.WHITE);
        
        // ComboBox Sắp xếp
        cmbSortBy = new JComboBox<>(new String[]{"Hạn chót (Giảm dần)", "Hạn chót (Tăng dần)"});
        cmbSortBy.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbSortBy.setBackground(new Color(40, 44, 56));
        cmbSortBy.setForeground(Color.WHITE);
        
        // Thêm vào hàng dưới
        JLabel lblStatus = new JLabel("Trạng thái:");
        lblStatus.setForeground(new Color(200, 200, 200));
        bottomRowPanel.add(lblStatus);
        bottomRowPanel.add(cmbTrangThaiLoc);
        
        JLabel lblPriority = new JLabel("Độ ưu tiên:");
        lblPriority.setForeground(new Color(200, 200, 200));
        bottomRowPanel.add(lblPriority);
        bottomRowPanel.add(cmbUuTienLoc);
        
        JLabel lblSort = new JLabel("Sắp xếp:");
        lblSort.setForeground(new Color(200, 200, 200));
        bottomRowPanel.add(lblSort);
        bottomRowPanel.add(cmbSortBy);

        // 4. Thêm Action Listener (cho tất cả)
        ActionListener filterListener = e -> {
            String searchKey = txtSearch.getText();
            String trangThaiLoc = (String) cmbTrangThaiLoc.getSelectedItem();
            String uuTienLoc = (String) cmbUuTienLoc.getSelectedItem();
            String sortBy = cmbSortBy.getSelectedIndex() == 1 ? "ASC" : "DESC";
            loadTasks(searchKey, trangThaiLoc, uuTienLoc, sortBy);
        };
        
        btnSearch.addActionListener(filterListener);
        txtSearch.addActionListener(filterListener);
        cmbTrangThaiLoc.addActionListener(filterListener);
        cmbUuTienLoc.addActionListener(filterListener);
        cmbSortBy.addActionListener(filterListener);

        // 5. Thêm 2 hàng vào panel chính
        mainFilterPanel.add(topRowPanel);
        mainFilterPanel.add(bottomRowPanel);
        
        return mainFilterPanel;
    }
    
    // >>> HÀM MỞ CREATETASKFORM <<<
    private void openCreateTaskForm() {
        CreateTaskForm form = new CreateTaskForm(this);
        form.setVisible(true);
        
        // Tạo một thread để theo dõi khi form đóng
        new Thread(() -> {
            while (form.isVisible()) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    break;
                }
            }
            // Khi form đã đóng, tải lại danh sách
            SwingUtilities.invokeLater(() -> {
                String sortBy = cmbSortBy.getSelectedIndex() == 1 ? "ASC" : "DESC";
                loadTasks(txtSearch.getText(), (String) cmbTrangThaiLoc.getSelectedItem(), 
                            (String) cmbUuTienLoc.getSelectedItem(), sortBy);
            });
        }).start();
    }

    // ==========================================================
    // LOGIC CSDL VÀ HIỂN THỊ
    // ==========================================================
    
    private void loadTrangThai() {
        try {
            List<String> statuses = dbService.getAllTrangThai();
            cmbTrangThaiLoc.addItem("Tất cả"); 
            if (statuses != null) {
                for (String status : statuses) {
                    cmbTrangThaiLoc.addItem(status);
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải Trạng thái: " + e.getMessage(), "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadUuTien() {
        try {
            List<String> uuTiens = dbService.getAllUuTien();
            cmbUuTienLoc.addItem("Tất cả");
            if (uuTiens != null) {
                for (String uuTien : uuTiens) {
                    cmbUuTienLoc.addItem(uuTien);
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải Độ ưu tiên: " + e.getMessage(), "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void loadTasks(String searchKey, String trangThaiLoc, String uuTienLoc, String sortBy) {
        taskListPanel.removeAll();
        try {
            List<TaskCardData> tasks = dbService.getTatCaNhiemVu(searchKey, trangThaiLoc, uuTienLoc, sortBy);
            if (tasks.isEmpty()) {
                JLabel lblNoTask = new JLabel("Không tìm thấy nhiệm vụ nào phù hợp.", SwingConstants.CENTER);
                lblNoTask.setFont(new Font("Segoe UI", Font.ITALIC, 14));
                lblNoTask.setAlignmentX(Component.CENTER_ALIGNMENT);
                taskListPanel.add(Box.createVerticalStrut(20));
                taskListPanel.add(lblNoTask);
            } else {
                for (TaskCardData task : tasks) {
                    TaskCard card = new TaskCard(task, this::handleTaskAction); 
                    taskListPanel.add(card);
                    taskListPanel.add(Box.createVerticalStrut(10));
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi khi tải danh sách nhiệm vụ: " + e.getMessage(), "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
        taskListPanel.revalidate();
        taskListPanel.repaint();
    }
    
    // ==========================================================
    // LOGIC XỬ LÝ SỰ KIỆN TỪ TASK CARD
    // ==========================================================
    private void handleTaskAction(int maNhiemVu, String action) {
        try {
            switch (action) {
                case "bat_dau":
                    dbService.updateTaskStatus(maNhiemVu, 1);
                    break;
                case "nop_bao_cao":
                    if (userEmail == null || userEmail.isEmpty()) {
                        JOptionPane.showMessageDialog(this, 
                            "Không thể nộp báo cáo: Thiếu thông tin người dùng.", 
                            "Lỗi", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    SwingUtilities.invokeLater(() -> {
                        try {
                            int maNguoiNop = dbService.getMaNguoiDungByEmail(userEmail);
                            Component parentComponent = SwingUtilities.getWindowAncestor(this);
                            
                            // Mở form Nộp Báo Cáo
                            NopBaoCaoForm form = new NopBaoCaoForm(parentComponent, maNhiemVu, maNguoiNop);
                            form.setVisible(true);
                            
                            // Refresh sau khi form đóng
                            form.addWindowListener(new java.awt.event.WindowAdapter() {
                                @Override
                                public void windowClosed(java.awt.event.WindowEvent windowEvent) {
                                    String sortBy = cmbSortBy.getSelectedIndex() == 1 ? "ASC" : "DESC";
                                    loadTasks(txtSearch.getText(), (String) cmbTrangThaiLoc.getSelectedItem(), 
                                            (String) cmbUuTienLoc.getSelectedItem(), sortBy);
                                }
                            });
                        } catch (SQLException e) {
                            JOptionPane.showMessageDialog(this, 
                                "Lỗi khi lấy thông tin người dùng: " + e.getMessage(), 
                                "Lỗi", JOptionPane.ERROR_MESSAGE);
                        }
                    });
                    return; 
                case "hoan_thanh":
                    dbService.updateTaskStatus(maNhiemVu, 2); 
                    JOptionPane.showMessageDialog(this, "Nhiệm vụ ID " + maNhiemVu + " đã được đánh dấu Hoàn thành.", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                    break;
                case "xoa":
                    int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn xóa nhiệm vụ ID " + maNhiemVu + "?", "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        dbService.deleteTask(maNhiemVu);
                        JOptionPane.showMessageDialog(this, "Nhiệm vụ ID " + maNhiemVu + " đã được xóa.", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                    }
                    break;
                case "sua":
                    JOptionPane.showMessageDialog(this, "Tính năng SỬA cho ID " + maNhiemVu + " chưa được triển khai.", "Thông báo", JOptionPane.WARNING_MESSAGE);
                    return;
            }
            String sortBy = cmbSortBy.getSelectedIndex() == 1 ? "ASC" : "DESC";
            loadTasks(txtSearch.getText(), (String) cmbTrangThaiLoc.getSelectedItem(), 
                        (String) cmbUuTienLoc.getSelectedItem(), sortBy);
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi khi thực hiện hành động: " + e.getMessage(), "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
        
    // ==========================================================
    // INNER CLASS: TASK CARD
    // ==========================================================
    private class TaskCard extends JPanel {
        private final TaskCardData taskData;
        private final TaskActionListener listener;
        
        public TaskCard(TaskCardData data, TaskActionListener listener) {
            this.taskData = data;
            this.listener = listener;
            setLayout(new BorderLayout());
            setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(50, 54, 66)), 
                new EmptyBorder(10, 10, 10, 10)
            ));
            setBackground(new Color(30, 34, 46)); 
            
            String trangThai = data.getTenTrangThai(); 
            
            JLabel lblTitle = new JLabel("ID: " + data.getMaNhiemVu() + " | " + data.getTieuDe());
            lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
            
            if (trangThai != null && trangThai.contains("Từ chối")) {
                lblTitle.setForeground(Color.decode("#F44336")); // Đỏ
            } else if (trangThai != null && (trangThai.contains("Đã duyệt") || trangThai.contains("Hoàn thành"))) {
                lblTitle.setForeground(Color.decode("#4CAF50")); // Xanh lá
            } else {
                lblTitle.setForeground(Color.WHITE); // Mặc định
            }
            
            JLabel lblMeta = new JLabel("Phụ trách: " + data.getTenNguoiPhuTrach() + 
                                       " | Hạn chót: " + data.getHanChot() + 
                                       " | Trạng thái: " + data.getTenTrangThai());
            lblMeta.setForeground(new Color(200, 200, 200)); 
            
            JPanel infoPanel = new JPanel(new GridLayout(2, 1));
            infoPanel.setBackground(new Color(30, 34, 46)); 
            infoPanel.add(lblTitle);
            infoPanel.add(lblMeta);
            
            add(infoPanel, BorderLayout.CENTER);
            
            JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 5));
            actionPanel.setBackground(new Color(30, 34, 46));
            
            
            if (trangThai != null) {
                if (trangThai.contains("Cần làm")) {
                    JButton btnStart = new JButton("▶ Bắt đầu");
                    btnStart.setBackground(new Color(33, 150, 243)); 
                    btnStart.setForeground(Color.WHITE);
                    btnStart.setFont(new Font("Segoe UI", Font.BOLD, 11));
                    btnStart.addActionListener(e -> listener.onTaskAction(data.getMaNhiemVu(), "bat_dau"));
                    actionPanel.add(btnStart);
                }
                
                if (trangThai.contains("Đang làm")) {
                    JButton btnSubmit = new JButton(" Nộp báo cáo");
                    btnSubmit.setBackground(new Color(255, 152, 0)); // Cam
                    btnSubmit.setForeground(Color.WHITE);
                    btnSubmit.setFont(new Font("Segoe UI", Font.BOLD, 11));
                    btnSubmit.addActionListener(e -> listener.onTaskAction(data.getMaNhiemVu(), "nop_bao_cao"));
                    actionPanel.add(btnSubmit);
                }
                
                if (trangThai.contains("Từ chối")) {
                    JButton btnResubmit = new JButton("Nộp lại báo cáo");
                    btnResubmit.setBackground(new Color(244, 67, 54)); // Đỏ
                    btnResubmit.setForeground(Color.WHITE);
                    btnResubmit.setFont(new Font("Segoe UI", Font.BOLD, 11));
                    btnResubmit.addActionListener(e -> listener.onTaskAction(data.getMaNhiemVu(), "nop_bao_cao"));
                    actionPanel.add(btnResubmit);
                }
            }
            
            boolean isTaskEndState = (trangThai != null && (trangThai.contains("Hoàn thành") || trangThai.contains("Đã duyệt")));
            
            if (!isTaskEndState) {
                if(trangThai != null && !trangThai.contains("Từ chối")) {
                    JButton btnComplete = new JButton("Hoàn thành");
                    btnComplete.setBackground(Color.decode("#00d26a"));
                    btnComplete.setForeground(Color.WHITE);
                    btnComplete.addActionListener(e -> listener.onTaskAction(data.getMaNhiemVu(), "hoan_thanh"));
                    actionPanel.add(btnComplete);
                }

                JButton btnDelete = new JButton("Xóa");
                btnDelete.setBackground(Color.RED);
                btnDelete.setForeground(Color.WHITE);
                btnDelete.addActionListener(e -> listener.onTaskAction(data.getMaNhiemVu(), "xoa"));
                actionPanel.add(btnDelete);
            }
            
            add(actionPanel, BorderLayout.EAST);
        }
    }
    
    // Interface để TaskCard gọi về GiaoViecBaoCaoUI
    private interface TaskActionListener {
        void onTaskAction(int maNhiemVu, String action);
    }
    
    // Lớp nội bộ để vẽ panel bo góc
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
            // Không vẽ border ở đây
        }
    }
}