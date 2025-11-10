import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileWriter;
import java.sql.SQLException;
import java.util.List;

public class TaskManagementUI extends JPanel {

    private final MyJDBC dbService = new MyJDBC();
    private final String managerEmail;
    private JTable taskTable;
    private DefaultTableModel tableModel;
    
    private JTextField txtSearch;
    private JComboBox<String> cmbStatusFilter;
    private JComboBox<String> cmbUuTienFilter;
    private JComboBox<String> cmbSortBy;

    public TaskManagementUI() {
        this(null);
    }
    
    public TaskManagementUI(String managerEmail) {
        this.managerEmail = managerEmail;
        System.out.println(" TaskManagementUI created with managerEmail: " + managerEmail);
        
        try {
            initializeUI();
            loadInitialData();
            System.out.println("TaskManagementUI initialized successfully");
        } catch (Exception e) {
            System.out.println("Lỗi khởi tạo UI: " + e.getMessage());
            e.printStackTrace();
            showErrorDialog("Lỗi khởi tạo giao diện: " + e.getMessage());
        }
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(240, 240, 240));
        
        // Initialize components
        initializeTable();
        JPanel controlPanel = createControlPanel();
        JPanel actionPanel = createActionButtons();
        
        // Layout organization
        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.add(controlPanel, BorderLayout.NORTH);
        northPanel.add(actionPanel, BorderLayout.SOUTH);
        
        add(northPanel, BorderLayout.NORTH);
        add(new JScrollPane(taskTable), BorderLayout.CENTER);
        
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }
    
    private void initializeTable() {
        String[] columnNames = {"ID", "Tiêu đề", "Người phụ trách", "Trạng thái", "Ưu tiên", "Hạn chót"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table non-editable
            }
        };
        
        taskTable = new JTable(tableModel);
        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taskTable.setRowHeight(30);
        taskTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        taskTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        taskTable.getTableHeader().setBackground(new Color(70, 130, 180));
        taskTable.getTableHeader().setForeground(Color.WHITE);
        
        // Better selection colors
        taskTable.setSelectionBackground(new Color(173, 216, 230));
        taskTable.setSelectionForeground(Color.BLACK);
        
        // Add selection listener for debug
        taskTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = taskTable.getSelectedRow();
                if (selectedRow != -1) {
                    System.out.println("Selected task: " + 
                        tableModel.getValueAt(selectedRow, 0) + " - " + 
                        tableModel.getValueAt(selectedRow, 1));
                }
            }
        });
    }
    
    private JPanel createControlPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(70, 130, 180), 2),
            "Bộ lọc & Xuất báo cáo"
        ));
        
        // Filter panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        filterPanel.setBackground(Color.WHITE);
        
        // Initialize components
        txtSearch = new JTextField(20);
        txtSearch.setToolTipText("Tìm kiếm theo tiêu đề task");
        
        cmbStatusFilter = new JComboBox<>();
        cmbUuTienFilter = new JComboBox<>();
        cmbSortBy = new JComboBox<>(new String[]{"Hạn chót (Mới nhất)", "Hạn chót (Cũ nhất)"});
        
        // Filter button
        JButton btnFilter = createStyledButton(" Tìm kiếm / Lọc", new Color(70, 130, 180));
        
        // Export button
        JButton btnExport = createStyledButton(" Xuất CSV", new Color(34, 139, 34));
        
        // Add components to filter panel
        filterPanel.add(new JLabel("Tiêu đề:"));
        filterPanel.add(txtSearch);
        filterPanel.add(new JLabel("Trạng thái:"));
        filterPanel.add(cmbStatusFilter);
        filterPanel.add(new JLabel("Ưu tiên:"));
        filterPanel.add(cmbUuTienFilter);
        filterPanel.add(new JLabel("Sắp xếp:"));
        filterPanel.add(cmbSortBy);
        filterPanel.add(btnFilter);
        
        // Export panel
        JPanel exportPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        exportPanel.setBackground(Color.WHITE);
        exportPanel.add(btnExport);
        
        // Action listeners
        ActionListener filterListener = e -> applyFilters();
        btnFilter.addActionListener(filterListener);
        txtSearch.addActionListener(filterListener);
        cmbStatusFilter.addActionListener(filterListener);
        cmbUuTienFilter.addActionListener(filterListener);
        cmbSortBy.addActionListener(filterListener);
        
        btnExport.addActionListener(e -> xuLyXuatCSV());
        
        mainPanel.add(filterPanel, BorderLayout.CENTER);
        mainPanel.add(exportPanel, BorderLayout.EAST);
        
        return mainPanel;
    }
    
    private JPanel createActionButtons() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(70, 130, 180), 2),
            "Thao tác"
        ));
        
        // Create buttons with better styling
        JButton btnAdd = createStyledButton(" Thêm Task", new Color(34, 139, 34));
        JButton btnComplete = createStyledButton(" Hoàn thành", new Color(46, 204, 113));
        JButton btnInProgress = createStyledButton(" Đang làm", new Color(241, 196, 15));
        JButton btnEvaluate = createStyledButton(" Đánh giá", new Color(155, 89, 182));
        JButton btnDelete = createStyledButton(" Xóa", new Color(231, 76, 60));
        
        // Add action listeners
        btnAdd.addActionListener(e -> addNewTask());
        btnComplete.addActionListener(e -> updateStatus(2));
        btnInProgress.addActionListener(e -> updateStatus(1));
        btnEvaluate.addActionListener(e -> evaluateWork());
        btnDelete.addActionListener(e -> deleteTask());
        
        // Add buttons to panel
        panel.add(btnAdd);
        panel.add(btnComplete);
        panel.add(btnInProgress);
        panel.add(btnEvaluate);
        panel.add(btnDelete);
        
        return panel;
    }
    
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color.darker(), 1),
            BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });
        
        return button;
    }
    
    private void loadInitialData() {
        System.out.println("Loading initial data...");
        
        // Load filter data
        loadStatusFilterData();
        loadUuTienFilterData();
        
        // Load task data
        applyFilters();
        
        System.out.println("Initial data loaded successfully");
    }
    
    private void loadStatusFilterData() {
        try {
            cmbStatusFilter.removeAllItems();
            cmbStatusFilter.addItem("Tất cả");
            
            List<String> statuses = dbService.getAllTrangThai();
            if (statuses != null && !statuses.isEmpty()) {
                for (String status : statuses) {
                    cmbStatusFilter.addItem(status);
                }
                System.out.println("Loaded " + statuses.size() + " status filters");
            } else {
                System.out.println(" No status data found");
            }
        } catch (SQLException e) {
            System.out.println(" Error loading status filters: " + e.getMessage());
            showErrorDialog("Lỗi tải danh sách trạng thái: " + e.getMessage());
        }
    }
    
    private void loadUuTienFilterData() {
        try {
            cmbUuTienFilter.removeAllItems();
            cmbUuTienFilter.addItem("Tất cả");
            
            List<String> uuTiens = dbService.getAllUuTien();
            if (uuTiens != null && !uuTiens.isEmpty()) {
                for (String uuTien : uuTiens) {
                    cmbUuTienFilter.addItem(uuTien);
                }
                System.out.println(" Loaded " + uuTiens.size() + " priority filters");
            } else {
                System.out.println("No priority data found");
            }
        } catch (SQLException e) {
            System.out.println("Error loading priority filters: " + e.getMessage());
            showErrorDialog("Lỗi tải danh sách ưu tiên: " + e.getMessage());
        }
    }
    
    private void applyFilters() {
        String searchKey = txtSearch.getText().trim();
        String statusFilter = (String) cmbStatusFilter.getSelectedItem();
        String uuTienFilter = (String) cmbUuTienFilter.getSelectedItem();
        String sortBy = cmbSortBy.getSelectedIndex() == 1 ? "ASC" : "DESC";
        
        System.out.println(" Applying filters - Search: '" + searchKey + 
                          "', Status: " + statusFilter + 
                          ", Priority: " + uuTienFilter + 
                          ", Sort: " + sortBy);
        
        loadTaskData(searchKey, statusFilter, uuTienFilter, sortBy);
    }
    
    private void loadTaskData(String searchKey, String statusFilter, String uuTienFilter, String sortBy) {
        System.out.println(" Loading task data...");
        
        SwingWorker<List<TaskCardData>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<TaskCardData> doInBackground() throws Exception {
                return dbService.getTatCaNhiemVu(searchKey, statusFilter, uuTienFilter, sortBy);
            }
            
            @Override
            protected void done() {
                try {
                    List<TaskCardData> tasks = get();
                    tableModel.setRowCount(0);
                    
                    System.out.println(" Loaded " + tasks.size() + " tasks");
                    
                    int submittedCount = 0;
                    for (TaskCardData task : tasks) {
                        tableModel.addRow(new Object[]{
                            task.getMaNhiemVu(),
                            task.getTieuDe(),
                            task.getTenNguoiPhuTrach(),
                            task.getTenTrangThai(),
                            task.getTenUuTien(),
                            task.getHanChot()
                        });
                        
                        if (isTrangThaiDaNop(task.getTenTrangThai())) {
                            submittedCount++;
                        }
                    }
                    
                    System.out.println(" Table updated with " + tasks.size() + " tasks");
                    System.out.println(" Tasks ready for evaluation: " + submittedCount);
                    
                    if (tasks.isEmpty()) {
                        System.out.println("No tasks found with current filters");
                    }
                    
                } catch (Exception e) {
                    System.out.println(" Error loading task data: " + e.getMessage());
                    showErrorDialog("Lỗi tải dữ liệu: " + e.getMessage());
                }
            }
        };
        
        worker.execute();
    }
    
    private void addNewTask() {
        System.out.println("Add new task clicked");
        try {
            CreateTaskForm form = new CreateTaskForm(this);
            form.setVisible(true);
            
            // Refresh when form is closed
            form.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosed(java.awt.event.WindowEvent e) {
                    System.out.println("Create task form closed - refreshing data");
                    refreshTaskData();
                }
            });
        } catch (Exception e) {
            System.out.println(" Error opening create task form: " + e.getMessage());
            showErrorDialog("Lỗi mở form tạo task: " + e.getMessage());
        }
    }
    
    private void updateStatus(int maTrangThaiMoi) {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarningDialog("Vui lòng chọn một task để cập nhật trạng thái.");
            return;
        }
        
        int maNhiemVu = (int) tableModel.getValueAt(selectedRow, 0);
        String taskTitle = (String) tableModel.getValueAt(selectedRow, 1);
        String statusName = maTrangThaiMoi == 2 ? "Hoàn thành" : "Đang làm";
        
        System.out.println(" Updating task " + maNhiemVu + " to status: " + statusName);
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Bạn có chắc muốn đánh dấu task '" + taskTitle + "' là '" + statusName + "'?",
            "Xác nhận cập nhật",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            new Thread(() -> {
                try {
                    dbService.updateTaskStatus(maNhiemVu, maTrangThaiMoi);
                    
                    SwingUtilities.invokeLater(() -> {
                        refreshTaskData();
                        showSuccessDialog("Đã cập nhật trạng thái task thành công!");
                        System.out.println("Task status updated successfully");
                    });
                    
                } catch (SQLException e) {
                    SwingUtilities.invokeLater(() -> {
                        System.out.println("Error updating task status: " + e.getMessage());
                        showErrorDialog("Lỗi cập nhật trạng thái: " + e.getMessage());
                    });
                }
            }).start();
        }
    }
    
    private void deleteTask() {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarningDialog("Vui lòng chọn một task để xóa.");
            return;
        }
        
        int maNhiemVu = (int) tableModel.getValueAt(selectedRow, 0);
        String taskTitle = (String) tableModel.getValueAt(selectedRow, 1);
        
        System.out.println(" Delete task: " + maNhiemVu + " - " + taskTitle);
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Bạn có CHẮC CHẮN muốn xóa task '" + taskTitle + "'?\nHành động này không thể hoàn tác!",
            "Xác nhận xóa",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            new Thread(() -> {
                try {
                    dbService.deleteTask(maNhiemVu);
                    
                    SwingUtilities.invokeLater(() -> {
                        refreshTaskData();
                        showSuccessDialog("Đã xóa task thành công!");
                        System.out.println("Task deleted successfully");
                    });
                    
                } catch (SQLException e) {
                    SwingUtilities.invokeLater(() -> {
                        System.out.println(" Error deleting task: " + e.getMessage());
                        showErrorDialog("Lỗi xóa task: " + e.getMessage());
                    });
                }
            }).start();
        }
    }
    
    private void evaluateWork() {
        System.out.println("=================================================================");
        System.out.println(" EVALUATE BUTTON CLICKED - STARTING EVALUATION PROCESS");
        System.out.println("=================================================================");
        
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow == -1) {
            System.out.println(" NO TASK SELECTED - Showing warning dialog");
            showWarningDialog("Vui lòng chọn một task từ bảng để đánh giá.");
            return;
        }
        
        // Get task info
        int maNhiemVu = (int) tableModel.getValueAt(selectedRow, 0);
        String tieuDe = (String) tableModel.getValueAt(selectedRow, 1);
        String trangThai = (String) tableModel.getValueAt(selectedRow, 3);
        
        System.out.println(" SELECTED TASK INFO:");
        System.out.println("   - ID: " + maNhiemVu);
        System.out.println("   - Title: " + tieuDe);
        System.out.println("   - Status: " + trangThai);
        System.out.println("   - Manager Email: " + managerEmail);
        
        // Check if task status is eligible for evaluation
        if (!isTrangThaiDaNop(trangThai)) {
            System.out.println("TASK NOT ELIGIBLE - Status: " + trangThai);
            showWarningDialog(
                "Chỉ có thể đánh giá các task đã được nộp báo cáo.\n\n" +
                "Trạng thái hiện tại: " + trangThai + "\n" +
                "Trạng thái cần có: Đã nộp, Da nop, Nộp, Submitted\n\n" +
                "Vui lòng chọn task có trạng thái phù hợp."
            );
            return;
        }
        
        // Check manager permissions
        if (managerEmail == null || managerEmail.trim().isEmpty()) {
            System.out.println(" NO MANAGER EMAIL - Cannot proceed");
            showErrorDialog("Lỗi: Không xác định được quyền quản lý.\nVui lòng đăng nhập lại.");
            return;
        }
        
        System.out.println("ALL CHECKS PASSED - Proceeding with evaluation...");
        
        // Get manager ID and open evaluation form
        new Thread(() -> {
            try {
                System.out.println("Getting manager ID for email: " + managerEmail);
                int maNguoiDanhGia = dbService.getMaNguoiDungByEmail(managerEmail);
                System.out.println(" Manager ID: " + maNguoiDanhGia);
                
                if (maNguoiDanhGia <= 0) {
                    throw new SQLException("Không tìm thấy quản lý với email: " + managerEmail);
                }
                
                // Check if task already evaluated
                boolean isEvaluated = false;
                try {
                    isEvaluated = dbService.isTaskEvaluated(maNhiemVu);
                    System.out.println("Task evaluation status: " + (isEvaluated ? "ALREADY EVALUATED" : "NOT EVALUATED"));
                } catch (Exception e) {
                    System.out.println(" Could not check evaluation status: " + e.getMessage());
                }
                
                final boolean finalIsEvaluated = isEvaluated;
                
                SwingUtilities.invokeLater(() -> {
                    if (finalIsEvaluated) {
                        int option = JOptionPane.showConfirmDialog(this,
                            "Task này đã được đánh giá trước đó.\nBạn có muốn chỉnh sửa đánh giá không?",
                            "Task đã được đánh giá",
                            JOptionPane.YES_NO_OPTION);
                        
                        if (option != JOptionPane.YES_OPTION) {
                            System.out.println("User cancelled editing existing evaluation");
                            return;
                        }
                    }
                    
                    System.out.println("OPENING EVALUATION FORM...");
                    try {
                        DanhGiaCongViecForm evalForm = new DanhGiaCongViecForm(this, maNhiemVu, maNguoiDanhGia);
                        evalForm.setVisible(true);
                        
                        evalForm.addWindowListener(new java.awt.event.WindowAdapter() {
                            @Override
                            public void windowClosed(java.awt.event.WindowEvent e) {
                                System.out.println("Evaluation form closed - Refreshing data...");
                                refreshTaskData();
                            }
                        });
                        
                        System.out.println(" EVALUATION FORM OPENED SUCCESSFULLY!");
                        
                    } catch (Exception e) {
                        System.out.println("Error opening evaluation form: " + e.getMessage());
                        e.printStackTrace();
                        showErrorDialog("Lỗi mở form đánh giá: " + e.getMessage());
                    }
                });
                
            } catch (SQLException e) {
                System.out.println(" DATABASE ERROR: " + e.getMessage());
                e.printStackTrace();
                SwingUtilities.invokeLater(() -> {
                    showErrorDialog("Lỗi database: " + e.getMessage());
                });
            } catch (Exception e) {
                System.out.println(" UNEXPECTED ERROR: " + e.getMessage());
                e.printStackTrace();
                SwingUtilities.invokeLater(() -> {
                    showErrorDialog("Lỗi: " + e.getMessage());
                });
            }
        }).start();
    }
    
    private boolean isTrangThaiDaNop(String trangThai) {
        if (trangThai == null) return false;
        
        String trangThaiLower = trangThai.toLowerCase().trim();
        boolean isEligible = trangThaiLower.contains("đã nộp") || 
                           trangThaiLower.contains("da nop") ||
                           trangThaiLower.contains("nộp") ||
                           trangThaiLower.contains("nop") ||
                           trangThaiLower.contains("submitted");
        
        System.out.println(" Status check: '" + trangThai + "' -> Eligible: " + isEligible);
        return isEligible;
    }
    
    private void refreshTaskData() {
        System.out.println("Refreshing task data...");
        applyFilters();
    }
    
    private void xuLyXuatCSV() {
        System.out.println("Exporting CSV report...");
        
        new Thread(() -> {
            try {
                List<String[]> reportData = dbService.getTasksForCSVReport();
                
                SwingUtilities.invokeLater(() -> {
                    JFileChooser fileChooser = new JFileChooser();
                    fileChooser.setDialogTitle("Lưu báo cáo CSV");
                    fileChooser.setSelectedFile(new File("BaoCaoTask_" + System.currentTimeMillis() + ".csv"));
                    
                    if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                        File fileToSave = fileChooser.getSelectedFile();
                        
                        try (FileWriter writer = new FileWriter(fileToSave, java.nio.charset.StandardCharsets.UTF_8)) {
                            writer.write('\uFEFF'); // BOM for UTF-8
                            
                            for (String[] row : reportData) {
                                String[] escapedRow = new String[row.length];
                                for(int i = 0; i < row.length; i++) {
                                    escapedRow[i] = "\"" + (row[i] != null ? row[i].replace("\"", "\"\"") : "") + "\"";
                                }
                                writer.write(String.join(",", escapedRow) + "\n");
                            }
                            
                            System.out.println("CSV exported successfully: " + fileToSave.getAbsolutePath());
                            showSuccessDialog("Xuất báo cáo thành công!\nFile: " + fileToSave.getName());
                        }
                    }
                });
                
            } catch (Exception e) {
                System.out.println(" Error exporting CSV: " + e.getMessage());
                SwingUtilities.invokeLater(() -> {
                    showErrorDialog("Lỗi xuất CSV: " + e.getMessage());
                });
            }
        }).start();
    }
    
    // Utility methods for showing dialogs
    private void showErrorDialog(String message) {
        JOptionPane.showMessageDialog(this, message, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
    
    private void showWarningDialog(String message) {
        JOptionPane.showMessageDialog(this, message, "Cảnh báo", JOptionPane.WARNING_MESSAGE);
    }
    
    private void showSuccessDialog(String message) {
        JOptionPane.showMessageDialog(this, message, "Thành công", JOptionPane.INFORMATION_MESSAGE);
    }
    
    // Main method for testing
    public static void main(String[] args) {
        System.out.println(" STARTING TASK MANAGEMENT UI - DEBUG MODE");
        
        // Test database connection first
        MyJDBC db = new MyJDBC();
        System.out.println("🔌 Testing database connection...");
        if (!db.testConnection()) {
            System.out.println(" DATABASE CONNECTION FAILED!");
            JOptionPane.showMessageDialog(null, 
                "Không thể kết nối database!\nKiểm tra:\n" +
                "- SQL Server có đang chạy?\n" +
                "- Database 'QuanLyNhanSu' có tồn tại?\n" +
                "- User 'java_app_user' có quyền truy cập?", 
                "Lỗi Database", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        System.out.println("Database connection successful");
        
        // Launch UI
        SwingUtilities.invokeLater(() -> {
            try {
                JFrame frame = new JFrame("Task Management System - DEBUG MODE");
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.setSize(1200, 700);
                frame.setLocationRelativeTo(null);
                
                // Use a test manager email - CHANGE THIS TO REAL EMAIL
                String testManagerEmail = "manager@company.com"; 
                System.out.println("👨‍💼 Using manager email: " + testManagerEmail);
                
                TaskManagementUI taskUI = new TaskManagementUI(testManagerEmail);
                frame.add(taskUI);
                
                frame.setVisible(true);
                System.out.println(" UI LAUNCHED SUCCESSFULLY!");
                System.out.println("\n DEBUG INSTRUCTIONS:");
                System.out.println("1. Check console for loaded tasks");
                System.out.println("2. Select a task with status 'Đã nộp'");
                System.out.println("3. Click ' Đánh giá' button");
                System.out.println("4. Watch console for debug messages");
                
            } catch (Exception e) {
                System.out.println("ERROR LAUNCHING UI: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }
}