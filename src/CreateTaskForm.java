// Tên file: CreateTaskForm.java
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.util.HashMap; 
import java.util.Map;
import java.util.List;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException; 

// Sử dụng JDialog thay vì JFrame để nó hoạt động như một cửa sổ pop-up
public class CreateTaskForm extends JDialog {

    private final MyJDBC dbService; 
    
    // Các trường nhập liệu (đã sửa tên)
    private JTextField txtTitle, txtDeadline;
    private JTextArea txtDescription;
    private JComboBox<String> cmbAssignee, cmbPriority, cmbDuAn;
    
    // Map để lưu trữ MaNguoiDung tương ứng với tên hiển thị
    private final Map<String, Integer> mapNguoiGiao = new HashMap<>();
    
    // Map để lưu trữ MaDuAn tương ứng với tên hiển thị (có thể null)
    private final Map<String, Integer> mapDuAn = new HashMap<>(); 
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Constructor: Nhận JFrame cha để đặt vị trí
    public CreateTaskForm(Component parent) {
        this(parent, -1);
    }
    
    // Constructor overload: Nhận JFrame cha và nhanVienId để tự động chọn
    public CreateTaskForm(Component parent, int nhanVienId) {
        // CHỈ GIỮ LẠI MỘT LỆNH GỌI CONSTRUCTOR CHA
        super(SwingUtilities.getWindowAncestor(parent) instanceof Window ? 
              (Window) SwingUtilities.getWindowAncestor(parent) : null, 
              "Thêm nhiệm vụ mới", ModalityType.APPLICATION_MODAL);
        
        this.dbService = new MyJDBC();
        
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE); 
        setSize(550, 650);
        setLocationRelativeTo(parent);
        
        initUI();
        loadDataForComboboxes(nhanVienId);
        setVisible(true);
    }
    
    // Hàm khởi tạo UI
    private void initUI() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5); 
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // --- 1. Tiêu đề Header ---
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel lblTitleHeader = new JLabel("NHẬP THÔNG TIN NHIỆM VỤ");
        lblTitleHeader.setFont(new Font("Segoe UI", Font.BOLD, 18));
        panel.add(lblTitleHeader, gbc);
        
        // --- 2. Tiêu đề Task ---
        gbc.gridy++;
        gbc.gridwidth = 1;
        panel.add(createLabel("Tiêu đề Task:"), gbc);
        gbc.gridx = 1;
        txtTitle = new JTextField(20);
        panel.add(txtTitle, gbc);

        // --- 3. Người phụ trách ---
        gbc.gridy++;
        gbc.gridx = 0;
        panel.add(createLabel("Giao cho:"), gbc);
        gbc.gridx = 1;
        cmbAssignee = new JComboBox<>();
        panel.add(cmbAssignee, gbc);

        // --- 4. Độ ưu tiên ---
        gbc.gridy++;
        gbc.gridx = 0;
        panel.add(createLabel("Độ ưu tiên:"), gbc);
        gbc.gridx = 1;
        cmbPriority = new JComboBox<>();
        panel.add(cmbPriority, gbc);
        
        // --- 4b. Dự án (Tùy chọn) ---
        gbc.gridy++;
        gbc.gridx = 0;
        panel.add(createLabel("Dự án (Tùy chọn):"), gbc);
        gbc.gridx = 1;
        cmbDuAn = new JComboBox<>();
        panel.add(cmbDuAn, gbc);
        
        // --- 5. Hạn chót ---
        gbc.gridy++;
        gbc.gridx = 0;
        panel.add(createLabel("Hạn chót (YYYY-MM-DD HH:mm:ss):"), gbc);
        gbc.gridx = 1;
        txtDeadline = new JTextField(LocalDateTime.now().plusDays(1)
            .format(DATE_FORMATTER));
        panel.add(txtDeadline, gbc);
        
        // --- 6. Mô tả ---
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(createLabel("Mô Tả:"), gbc);

        gbc.gridy++;
        txtDescription = new JTextArea(10, 20);
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        JScrollPane scrollMoTa = new JScrollPane(txtDescription);
        gbc.weighty = 1.0; 
        panel.add(scrollMoTa, gbc);
        
        // --- 7. Nút Tạo Task ---
        gbc.gridy++;
        gbc.weighty = 0.0; 
        JButton btnCreate = new JButton("Tạo Nhiệm Vụ");
        btnCreate.setBackground(new Color(60, 90, 200));
        btnCreate.setForeground(Color.WHITE);
        btnCreate.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnCreate.addActionListener(e -> xuLyGiaoViec());
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(btnCreate);

        // Thêm các phần tử vào content pane
        getContentPane().add(panel, BorderLayout.CENTER);
        getContentPane().add(buttonPanel, BorderLayout.SOUTH);
    }
    
    // Hàm tiện ích tạo Label
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(new Color(50, 50, 50));
        return label;
    }

    // Tải dữ liệu từ CSDL vào ComboBox
    private void loadDataForComboboxes() {
        loadDataForComboboxes(-1);
    }
    
    // Overload: Tải dữ liệu và tự động chọn nhân viên nếu có nhanVienId
    private void loadDataForComboboxes(int nhanVienId) {
        try {
            // Tải Người Phụ Trách
            List<String[]> users = dbService.getAllUsersForCombobox(); 
            cmbAssignee.removeAllItems();
            String selectedUserName = null;
            if (users != null) {
                for (String[] user : users) {
                    cmbAssignee.addItem(user[1]);
                    mapNguoiGiao.put(user[1], Integer.parseInt(user[0]));
                    // Nếu có nhanVienId, tìm tên nhân viên tương ứng
                    if (nhanVienId != -1 && Integer.parseInt(user[0]) == nhanVienId) {
                        selectedUserName = user[1];
                    }
                }
            }
            // Tự động chọn nhân viên nếu có
            if (selectedUserName != null) {
                cmbAssignee.setSelectedItem(selectedUserName);
            }
            
            // Tải Độ Ưu Tiên
            List<String> priorities = dbService.getAllUuTien();
            cmbPriority.removeAllItems();
            if (priorities != null) {
                for (String tenUuTien : priorities) {
                    cmbPriority.addItem(tenUuTien);
                }
            }
            
            // Tải Dự án (Tùy chọn)
            List<String[]> duAns = dbService.getAllDuAnForCombobox();
            cmbDuAn.removeAllItems();
            cmbDuAn.addItem("Không có dự án"); // Tùy chọn không có dự án
            if (duAns != null) {
                for (String[] duAn : duAns) {
                    cmbDuAn.addItem(duAn[1]);
                    mapDuAn.put(duAn[1], Integer.parseInt(duAn[0]));
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Lỗi tải dữ liệu CSDL: " + e.getMessage(), 
                "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Xử lý khi nhấn nút "Giao việc"
    private void xuLyGiaoViec() {
        String tieuDe = txtTitle.getText().trim();
        String moTa = txtDescription.getText().trim();
        String hanChotStr = txtDeadline.getText().trim();
        String tenNguoiGiao = (String) cmbAssignee.getSelectedItem();
        String tenUuTien = (String) cmbPriority.getSelectedItem();
        String tenDuAn = (String) cmbDuAn.getSelectedItem();
        
        // 1. Kiểm tra đầu vào
        if (tieuDe.isEmpty() || tenNguoiGiao == null || tenUuTien == null) {
            JOptionPane.showMessageDialog(this, 
                "Vui lòng nhập Tiêu đề và chọn đầy đủ thông tin.", 
                "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // 2. Kiểm tra format Hạn Chót
            LocalDateTime.parse(hanChotStr, DATE_FORMATTER); 
            
            // 3. Lấy MaNguoiDung từ Map
            Integer maNguoiGiao = mapNguoiGiao.get(tenNguoiGiao);

            if (maNguoiGiao == null) {
                JOptionPane.showMessageDialog(this, 
                    "Lỗi: Không tìm thấy Mã người dùng.", 
                    "Lỗi Logic", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // 4. Lấy MaDuAn từ Map (có thể null nếu chọn "Không có dự án")
            Integer maDuAn = null;
            if (tenDuAn != null && !tenDuAn.equals("Không có dự án")) {
                maDuAn = mapDuAn.get(tenDuAn);
            }

            // 5. Gọi hàm CREATE từ MyJDBC
            int newTaskId = dbService.createNewTask(
                tieuDe, moTa, maNguoiGiao, tenUuTien, hanChotStr, maDuAn);
            
            // 5. Thông báo và đóng Form
            JOptionPane.showMessageDialog(this, 
                "Tạo nhiệm vụ thành công! ID: " + newTaskId, 
                "Thành công", JOptionPane.INFORMATION_MESSAGE);
            
            dispose(); 

        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, 
                "Hạn Chót không đúng định dạng. Vui lòng nhập theo: yyyy-MM-dd HH:mm:ss", 
                "Lỗi Định Dạng", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Lỗi khi lưu CSDL: " + e.getMessage(), 
                "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Đã xảy ra lỗi không mong muốn: " + e.getMessage(), 
                "Lỗi", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    // Hàm MAIN để kiểm tra riêng lẻ (DEBUG)
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame(); 
            new CreateTaskForm(frame);
        });
    }
}