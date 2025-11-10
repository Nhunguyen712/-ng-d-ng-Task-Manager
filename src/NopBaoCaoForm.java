import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;

/**
 * Form nộp báo cáo cho nhân viên
 */
public class NopBaoCaoForm extends JDialog {
    
    private final MyJDBC dbService;
    private final int maNhiemVu;
    private final int maNguoiNop;
    private final JTextArea txtGhiChu;
    private final JLabel lblFileInfo;
    private final JButton btnXoaFile;
    private File selectedFile;
    private final Component parentComponent; // Đổi từ JPanel sang Component để nhận cả JFrame và JPanel
    
    // Constructor nhận JFrame
    public NopBaoCaoForm(JFrame parent, int maNhiemVu, int maNguoiNop) {
        this((Component)parent, maNhiemVu, maNguoiNop);
    }
    
    // Constructor nhận Component (JFrame hoặc JPanel)
    public NopBaoCaoForm(Component parent, int maNhiemVu, int maNguoiNop) {
        super(SwingUtilities.getWindowAncestor(parent) instanceof Window ? 
              (Window) SwingUtilities.getWindowAncestor(parent) : null, 
              "Nộp báo cáo", ModalityType.APPLICATION_MODAL);
        this.dbService = new MyJDBC();
        this.maNhiemVu = maNhiemVu;
        this.maNguoiNop = maNguoiNop;
        this.parentComponent = parent;
        
        setSize(600, 500);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        
        // Panel chính
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(Color.WHITE);
        
        // Tiêu đề
        JLabel lblTitle = new JLabel("📋 Nộp báo cáo nhiệm vụ");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setBorder(new EmptyBorder(0, 0, 15, 0));
        mainPanel.add(lblTitle, BorderLayout.NORTH);
        
        // Panel nội dung
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);
        
        // Ghi chú (bắt buộc)
        JLabel lblGhiChu = new JLabel("Ghi chú *");
        lblGhiChu.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblGhiChu.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(lblGhiChu);
        contentPanel.add(Box.createVerticalStrut(5));
        
        txtGhiChu = new JTextArea(5, 40);
        txtGhiChu.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtGhiChu.setLineWrap(true);
        txtGhiChu.setWrapStyleWord(true);
        txtGhiChu.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            new EmptyBorder(5, 5, 5, 5)
        ));
        JScrollPane scrollGhiChu = new JScrollPane(txtGhiChu);
        scrollGhiChu.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(scrollGhiChu);
        contentPanel.add(Box.createVerticalStrut(15));
        
        // Upload file
        JLabel lblUpload = new JLabel("Upload kết quả (tối đa 50MB, hỗ trợ ZIP) *");
        lblUpload.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUpload.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(lblUpload);
        contentPanel.add(Box.createVerticalStrut(5));
        
        JPanel filePanel = new JPanel(new BorderLayout(10, 5));
        filePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        filePanel.setBackground(Color.WHITE);
        
        JButton btnChooseFile = new JButton("📁 Chọn file");
        btnChooseFile.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnChooseFile.addActionListener(e -> chooseFile());
        filePanel.add(btnChooseFile, BorderLayout.WEST);
        
        lblFileInfo = new JLabel("Chưa chọn file");
        lblFileInfo.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblFileInfo.setForeground(Color.GRAY);
        filePanel.add(lblFileInfo, BorderLayout.CENTER);
        
        btnXoaFile = new JButton("🗑️ Xóa");
        btnXoaFile.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        btnXoaFile.setEnabled(false);
        btnXoaFile.addActionListener(e -> removeFile());
        filePanel.add(btnXoaFile, BorderLayout.EAST);
        
        contentPanel.add(filePanel);
        
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        
        // Panel nút
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton btnCancel = new JButton("Hủy");
        btnCancel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnCancel.addActionListener(e -> dispose());
        
        JButton btnSubmit = new JButton("✅ Nộp báo cáo");
        btnSubmit.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnSubmit.setBackground(new Color(76, 175, 80));
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.addActionListener(e -> submitReport());
        
        buttonPanel.add(btnCancel);
        buttonPanel.add(btnSubmit);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void chooseFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Chọn file kết quả");
        
        // Lọc file: cho phép tất cả file và ZIP
        fileChooser.setAcceptAllFileFilterUsed(true);
        
        int result = fileChooser.showOpenDialog(this);
        
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            
            // Kiểm tra kích thước (50MB = 50 * 1024 * 1024 bytes)
            long maxSize = 50L * 1024 * 1024;
            if (file.length() > maxSize) {
                JOptionPane.showMessageDialog(this, 
                    "File quá lớn! Kích thước tối đa là 50MB.\nKích thước file: " + 
                    String.format("%.2f MB", file.length() / (1024.0 * 1024.0)), 
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            selectedFile = file;
            String fileName = file.getName();
            String fileSize = String.format("%.2f MB", file.length() / (1024.0 * 1024.0));
            lblFileInfo.setText(fileName + " (" + fileSize + ")");
            lblFileInfo.setForeground(Color.BLACK);
            btnXoaFile.setEnabled(true);
        }
    }
    
    private void removeFile() {
        selectedFile = null;
        lblFileInfo.setText("Chưa chọn file");
        lblFileInfo.setForeground(Color.GRAY);
        btnXoaFile.setEnabled(false);
    }
    
    private void submitReport() {
        // Validation
        String ghiChu = txtGhiChu.getText().trim();
        if (ghiChu.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập ghi chú!", "Lỗi", JOptionPane.WARNING_MESSAGE);
            txtGhiChu.requestFocus();
            return;
        }
        
        if (selectedFile == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn file để upload!", "Lỗi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Xử lý upload file và lưu vào database
        new Thread(() -> {
            try {
                // Tạo thư mục uploads nếu chưa có
                File uploadDir = new File("uploads");
                if (!uploadDir.exists()) {
                    uploadDir.mkdirs();
                }
                
                // Tạo tên file duy nhất
                String originalFileName = selectedFile.getName();
                String fileExtension = "";
                int lastDot = originalFileName.lastIndexOf('.');
                if (lastDot > 0) {
                    fileExtension = originalFileName.substring(lastDot);
                }
                String uniqueFileName = "task_" + maNhiemVu + "_" + System.currentTimeMillis() + fileExtension;
                File destFile = new File(uploadDir, uniqueFileName);
                
                // Copy file vào thư mục uploads
                Files.copy(selectedFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                
                // Lưu vào database
                dbService.submitReport(
                    maNhiemVu,
                    maNguoiNop,
                    ghiChu,
                    destFile.getAbsolutePath(),
                    originalFileName,
                    selectedFile.length()
                );
                
                // Hiển thị toast notification
                SwingUtilities.invokeLater(() -> {
                    ToastNotification.show(parentComponent, "✅ Nộp báo cáo thành công!", "success");
                    dispose();
                });
                
            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, 
                        "Lỗi khi upload file: " + e.getMessage(), 
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
                });
            } catch (SQLException e) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, 
                        "Lỗi khi lưu báo cáo: " + e.getMessage(), 
                        "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();
    }
}

