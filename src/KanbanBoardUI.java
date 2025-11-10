import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.dnd.*; // Import Kéo-Thả
import java.sql.SQLException;
import java.util.List;
import java.io.IOException; // Import cho IO

public class KanbanBoardUI extends JPanel {
    
    private final MyJDBC dbService;
    private JPanel kanbanContainer;
    private final String userEmail;
    
    // Khai báo các cột Kanban
    private JPanel todoColumn;
    private JPanel inProgressColumn;
    private JPanel submittedColumn;
    private JPanel approvedColumn;
    private JPanel doneColumn;
    private JPanel rejectedColumn;
    
    // Khai báo "Hương vị" (Loại dữ liệu) mà chúng ta kéo
    private static final DataFlavor TASK_CARD_DATA_FLAVOR = new DataFlavor(TaskCardData.class, "TaskCardData");

    public KanbanBoardUI(String userEmail) {
        this.dbService = new MyJDBC();
        this.userEmail = userEmail;
        setLayout(new BorderLayout());
        setBackground(new Color(18, 22, 32)); // Dark background
        
        // Header (ĐÃ CÓ NÚT "THÊM MỚI")
        JPanel header = createHeader();
        add(header, BorderLayout.NORTH);
        
        // Kanban board
        kanbanContainer = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        kanbanContainer.setBackground(new Color(18, 22, 32));
        kanbanContainer.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JScrollPane scrollPane = new JScrollPane(kanbanContainer);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        add(scrollPane, BorderLayout.CENTER);
        
        // Load tasks
        loadKanbanTasks();
    }
    
    // === HÀM HEADER (ĐÃ SỬA) ===
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(15, 10));
        header.setBackground(new Color(24, 28, 40));
        header.setBorder(new EmptyBorder(15, 20, 15, 20));
        
        JLabel title = new JLabel(" Kanban Board");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        
        // --- SỬA ĐỔI: Thêm panel cho 2 nút ---
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightPanel.setOpaque(false); // Trong suốt
        
        // Nút Thêm nhiệm vụ (MỚI)
        JButton btnAdd = new JButton("Thêm nhiệm vụ");
        btnAdd.setBackground(new Color(76, 175, 80)); // Màu xanh lá
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnAdd.addActionListener(e -> openCreateTaskForm()); // <-- Gọi hàm mới
        
        // Nút Làm mới (cũ)
        JButton btnRefresh = new JButton(" Làm mới");
        btnRefresh.setBackground(new Color(33, 150, 243));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 12)); // Thêm font cho đồng bộ
        btnRefresh.addActionListener(e -> loadKanbanTasks());
        
        rightPanel.add(btnAdd); // Thêm nút mới
        rightPanel.add(btnRefresh);
        header.add(rightPanel, BorderLayout.EAST); // Thêm panel chứa 2 nút
        // --- KẾT THÚC SỬA ĐỔI ---
        
        return header;
    }
    
    // === HÀM MỚI: MỞ FORM TẠO TASK ===
    /**
     * Mở form tạo task mới và refresh board khi form đóng.
     */
    private void openCreateTaskForm() {
        // 'this' là KanbanBoardUI (một Component), nên nó là parent hợp lệ
        // Giả sử CreateTaskForm đã có trong dự án (được dùng bởi TaskManagementUI)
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
            // Khi form đã đóng (form.isVisible() == false), tải lại Kanban
            SwingUtilities.invokeLater(() -> {
                loadKanbanTasks();
            });
        }).start();
    }
    
    // === HÀM loadKanbanTasks (ĐÃ CẬP NHẬT) ===
    private void loadKanbanTasks() {
        kanbanContainer.removeAll();
        
        try {
            // Tạo các cột Kanban
            todoColumn = createKanbanColumn("Cần làm (To Do)", new Color(100, 100, 100), 0);
            inProgressColumn = createKanbanColumn("Đang làm", new Color(255, 204, 0), 1);
            submittedColumn = createKanbanColumn("Đã nộp", new Color(33, 150, 243), 3);
            rejectedColumn = createKanbanColumn("Từ chối", new Color(244, 67, 54), 5); 
            approvedColumn = createKanbanColumn("Đã duyệt", new Color(76, 175, 80), 4);
            doneColumn = createKanbanColumn("Hoàn thành", new Color(76, 175, 80), 2);
            
            // Lấy container chứa task từ mỗi cột
            JPanel todoTasks = (JPanel) todoColumn.getClientProperty("taskContainer");
            JPanel inProgressTasks = (JPanel) inProgressColumn.getClientProperty("taskContainer");
            JPanel submittedTasks = (JPanel) submittedColumn.getClientProperty("taskContainer");
            JPanel rejectedTasks = (JPanel) rejectedColumn.getClientProperty("taskContainer");
            JPanel approvedTasks = (JPanel) approvedColumn.getClientProperty("taskContainer");
            JPanel doneTasks = (JPanel) doneColumn.getClientProperty("taskContainer");
            
            // Lấy label đếm
            JLabel todoCount = (JLabel) todoColumn.getClientProperty("countLabel");
            JLabel inProgressCount = (JLabel) inProgressColumn.getClientProperty("countLabel");
            JLabel submittedCount = (JLabel) submittedColumn.getClientProperty("countLabel");
            JLabel rejectedCount = (JLabel) rejectedColumn.getClientProperty("countLabel");
            JLabel approvedCount = (JLabel) approvedColumn.getClientProperty("countLabel");
            JLabel doneCount = (JLabel) doneColumn.getClientProperty("countLabel");

            // Load tasks và phân bố vào các cột
            List<TaskCardData> allTasks = dbService.getTatCaNhiemVu(null, null, null, null);
            
            // Biến đếm
            int[] counts = new int[6]; // 0=todo, 1=progress, 2=done, 3=submitted, 4=approved, 5=rejected

            for (TaskCardData task : allTasks) {
                String status = task.getTenTrangThai();
                JPanel card = createTaskCard(task); // Tạo card (đã có logic kéo)
                
                if (status != null) {
                    if (status.contains("Cần làm")) {
                        todoTasks.add(card);
                        todoTasks.add(Box.createVerticalStrut(10));
                        counts[0]++;
                    } else if (status.contains("Đang làm")) {
                        inProgressTasks.add(card);
                        inProgressTasks.add(Box.createVerticalStrut(10));
                        counts[1]++;
                    } else if (status.contains("Đã nộp")) {
                        submittedTasks.add(card);
                        submittedTasks.add(Box.createVerticalStrut(10));
                        counts[3]++;
                    } else if (status.contains("Từ chối")) { 
                        rejectedTasks.add(card);
                        rejectedTasks.add(Box.createVerticalStrut(10));
                        counts[5]++;
                    } else if (status.contains("Đã duyệt")) {
                        approvedTasks.add(card);
                        approvedTasks.add(Box.createVerticalStrut(10));
                        counts[4]++;
                    } else if (status.contains("Hoàn thành")) {
                        doneTasks.add(card);
                        doneTasks.add(Box.createVerticalStrut(10));
                        counts[2]++;
                    }
                }
            }
            
            // Cập nhật số lượng
            todoCount.setText(String.valueOf(counts[0]));
            inProgressCount.setText(String.valueOf(counts[1]));
            doneCount.setText(String.valueOf(counts[2]));
            submittedCount.setText(String.valueOf(counts[3]));
            approvedCount.setText(String.valueOf(counts[4]));
            rejectedCount.setText(String.valueOf(counts[5]));
            
            kanbanContainer.add(todoColumn);
            kanbanContainer.add(inProgressColumn);
            kanbanContainer.add(submittedColumn);
            kanbanContainer.add(rejectedColumn);
            kanbanContainer.add(approvedColumn);
            kanbanContainer.add(doneColumn);
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
        
        kanbanContainer.revalidate();
        kanbanContainer.repaint();
    }
    
    // === HÀM createKanbanColumn (Giữ nguyên) ===
    private JPanel createKanbanColumn(String title, Color color, int statusId) {
        JPanel column = new JPanel();
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS)); 
        column.setBackground(new Color(30, 34, 46));
        column.setBorder(BorderFactory.createLineBorder(color, 1)); 
        column.setPreferredSize(new Dimension(280, 600));
        column.setMinimumSize(new Dimension(280, 400));
        
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        header.setBorder(new EmptyBorder(8, 8, 8, 8));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(Color.WHITE);
        header.add(titleLabel, BorderLayout.WEST);
        
        // Count badge
        JLabel countLabel = new JLabel("0"); 
        countLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        countLabel.setForeground(color);
        countLabel.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        countLabel.setOpaque(true);
        countLabel.setBackground(new Color(color.getRed(), color.getGreen(), color.getBlue(), 30));
        header.add(countLabel, BorderLayout.EAST);
        
        column.add(header);
        column.add(Box.createVerticalStrut(5));
        
        // Task container
        JPanel taskContainer = new JPanel();
        taskContainer.setLayout(new BoxLayout(taskContainer, BoxLayout.Y_AXIS));
        taskContainer.setOpaque(false);
        taskContainer.setBorder(new EmptyBorder(0, 8, 0, 8));
        
        // Lưu trữ thông tin cột
        column.putClientProperty("statusId", statusId);
        column.putClientProperty("taskContainer", taskContainer); 
        column.putClientProperty("countLabel", countLabel); 

        // KÍCH HOẠT THẢ (DROP)
        ColumnDropTargetListener dropListener = new ColumnDropTargetListener(column);
        new DropTarget(column, DnDConstants.ACTION_MOVE, dropListener, true);
        new DropTarget(taskContainer, DnDConstants.ACTION_MOVE, dropListener, true);

        // Thêm JScrollPane
        JScrollPane scroll = new JScrollPane(taskContainer);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        
        column.add(scroll); 
        
        return column;
    }
    
    // === HÀM createTaskCard (Giữ nguyên) ===
    private JPanel createTaskCard(TaskCardData task) {
        JPanel card = new JPanel(); 
        card.setLayout(new BorderLayout(10, 5));
        card.setBackground(new Color(40, 44, 56));
        card.setBorder(new EmptyBorder(12, 12, 12, 12));
        card.setPreferredSize(new Dimension(250, 80)); 
        card.setMaximumSize(new Dimension(250, 80)); 
        
        card.putClientProperty("taskData", task);

        // Title
        JLabel titleLabel = new JLabel(task.getTieuDe()); 
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titleLabel.setForeground(Color.WHITE);
        card.add(titleLabel, BorderLayout.NORTH);
        
        // Assignee
        JLabel assigneeLabel = new JLabel(task.getTenNguoiPhuTrach());
        assigneeLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        assigneeLabel.setForeground(new Color(180, 180, 180));
        card.add(assigneeLabel, BorderLayout.SOUTH);
        
        // KÍCH HOẠT KÉO (DRAG)
        DragGestureListener dgl = e -> {
            e.startDrag(DragSource.DefaultMoveDrop, new TaskTransferable(task));
        };
        DragSource ds = new DragSource();
        ds.createDefaultDragGestureRecognizer(card, DnDConstants.ACTION_MOVE, dgl);
        
        return card;
    }
    

    // ==========================================================
    // CÁC LỚP NỘI BỘ KÉO-THẢ (Giữ nguyên)
    // ==========================================================

    /**
     * Lớp (1) - Định nghĩa dữ liệu được kéo (Một TaskCardData)
     */
    private static class TaskTransferable implements Transferable {
        private TaskCardData task;

        public TaskTransferable(TaskCardData task) {
            this.task = task;
        }

        @Override
        public DataFlavor[] getTransferDataFlavors() {
            return new DataFlavor[]{TASK_CARD_DATA_FLAVOR};
        }

        @Override
        public boolean isDataFlavorSupported(DataFlavor flavor) {
            return flavor.equals(TASK_CARD_DATA_FLAVOR);
        }

        @Override
        public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException, IOException {
            if (isDataFlavorSupported(flavor)) {
                return task;
            }
            throw new UnsupportedFlavorException(flavor);
        }
    }

    /**
     * Lớp (2) - Lắng nghe sự kiện THẢ vào một cột
     */
    private class ColumnDropTargetListener extends DropTargetAdapter {
        private JPanel columnPanel; // Panel của cột (ví dụ: todoColumn)

        public ColumnDropTargetListener(JPanel columnPanel) {
            this.columnPanel = columnPanel;
        }

        @Override
        public void drop(DropTargetDropEvent dtde) {
            try {
                // 1. Lấy dữ liệu (task) đang được kéo
                Transferable tr = dtde.getTransferable();
                TaskCardData task = (TaskCardData) tr.getTransferData(TASK_CARD_DATA_FLAVOR);

                // 2. Lấy MaTrangThai MỚI (từ cột được thả vào)
                int newStatusId = (int) columnPanel.getClientProperty("statusId");

                // 3. Lấy MaTrangThai CŨ (từ CSDL)
                int oldStatusId = dbService.getMaTrangThaiByName(task.getTenTrangThai());

                // 4. Kiểm tra
                if (newStatusId == oldStatusId) {
                    dtde.rejectDrop(); // Từ chối thả nếu thả vào chính cột cũ
                    return;
                }
                
                // 5. === CẬP NHẬT CSDL ===
                dbService.updateTaskStatus(task.getMaNhiemVu(), newStatusId);
                
                // 6. Thông báo thành công và tải lại toàn bộ board
                dtde.acceptDrop(DnDConstants.ACTION_MOVE);
                dtde.dropComplete(true);
                
                // Tải lại toàn bộ Kanban để cập nhật giao diện
                loadKanbanTasks();
                
                // (Tùy chọn: Thêm ToastNotification nếu bạn có)
                // ToastNotification.show(KanbanBoardUI.this, "Cập nhật trạng thái thành công!", "success");

            } catch (Exception e) {
                e.printStackTrace();
                dtde.rejectDrop();
                JOptionPane.showMessageDialog(KanbanBoardUI.this, "Lỗi khi thả task: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}