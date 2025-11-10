import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;

/**
 * Form đánh giá công việc cho quản lý
 */
public class DanhGiaCongViecForm extends JDialog {
    
    private final MyJDBC dbService;
    private final int maNhiemVu;
    private final int maNguoiDanhGia;
    
    // SỬA: KHÔNG DÙNG FINAL - KHỞI TẠO TRONG CONSTRUCTOR
    private JTextArea txtNhanXet;
    private JLabel[] starLabels;
    private int selectedRating = 0;
    private boolean isApproved = true;
    
    // THÊM 2 NÚT RIÊNG BIỆT
    private JButton btnApprove;
    private JButton btnReject;
    
    private final Component parentComponent;
    
    public DanhGiaCongViecForm(Component parent, int maNhiemVu, int maNguoiDanhGia) {
        // SỬA LỖI 1: SỬ DỤNG CONSTRUCTOR ĐÚNG
        super((Frame) null, "Đánh giá công việc", true); // Dùng Frame null thay vì Window
        
        this.dbService = new MyJDBC();
        this.maNhiemVu = maNhiemVu;
        this.maNguoiDanhGia = maNguoiDanhGia;
        this.parentComponent = parent;
        
        setSize(600, 500);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        
        initUI();
    }
    
    private void initUI() {
        // KHỞI TẠO CÁC BIẾN Ở ĐÂU
        starLabels = new JLabel[5]; // SỬA: KHỞI TẠO MẢNG
        
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(Color.WHITE);
        
        // Tiêu đề
        JLabel lblTitle = new JLabel("⭐ Đánh giá công việc");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setBorder(new EmptyBorder(0, 0, 15, 0));
        mainPanel.add(lblTitle, BorderLayout.NORTH);
        
        // Panel nội dung
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);
        
        // Rating sao (1-5)
        JLabel lblRating = new JLabel("Đánh giá (1-5 sao) *");
        lblRating.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblRating.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(lblRating);
        contentPanel.add(Box.createVerticalStrut(5));
        
        JPanel starPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        starPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        starPanel.setBackground(Color.WHITE);
        
        // SỬA: KHÔNG DÙNG FINAL - KHỞI TẠO TRỰC TIẾP
        for (int i = 0; i < 5; i++) {
            final int rating = i + 1;
            JLabel star = new JLabel("☆");
            star.setFont(new Font("Segoe UI", Font.PLAIN, 30));
            star.setForeground(new Color(255, 193, 7));
            star.setCursor(new Cursor(Cursor.HAND_CURSOR));
            star.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    setRating(rating);
                }
                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    highlightStars(rating);
                }
                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    updateStarDisplay();
                }
            });
            starLabels[i] = star; // SỬA: GÁN VÀO MẢNG ĐÃ KHỞI TẠO
            starPanel.add(star);
        }
        contentPanel.add(starPanel);
        contentPanel.add(Box.createVerticalStrut(15));
        
        // Nhận xét (bắt buộc)
        JLabel lblNhanXet = new JLabel("Nhận xét *");
        lblNhanXet.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblNhanXet.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(lblNhanXet);
        contentPanel.add(Box.createVerticalStrut(5));
        
        // SỬA: KHỞI TẠO txtNhanXet TRỰC TIẾP
        txtNhanXet = new JTextArea(5, 40);
        txtNhanXet.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtNhanXet.setLineWrap(true);
        txtNhanXet.setWrapStyleWord(true);
        txtNhanXet.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            new EmptyBorder(5, 5, 5, 5)
        ));
        JScrollPane scrollNhanXet = new JScrollPane(txtNhanXet);
        scrollNhanXet.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(scrollNhanXet);
        contentPanel.add(Box.createVerticalStrut(15));
        
        // 2 NÚT RIÊNG BIỆT
        JPanel decisionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        decisionPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        decisionPanel.setBackground(Color.WHITE);
        
        JLabel lblDecision = new JLabel("Quyết định:");
        lblDecision.setFont(new Font("Segoe UI", Font.BOLD, 12));
        decisionPanel.add(lblDecision);
        
        // Nút Duyệt
        btnApprove = new JButton("Duyệt");
        btnApprove.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnApprove.addActionListener(e -> setApproval(true));
        
        // Nút Từ chối
        btnReject = new JButton("Từ chối");
        btnReject.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnReject.addActionListener(e -> setApproval(false));
        
        decisionPanel.add(btnApprove);
        decisionPanel.add(btnReject);
        
        contentPanel.add(decisionPanel);
        
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        
        // Panel nút
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton btnCancel = new JButton("Hủy");
        btnCancel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnCancel.addActionListener(e -> dispose());
        
        JButton btnSubmit = new JButton("Lưu đánh giá");
        btnSubmit.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnSubmit.setBackground(new Color(33, 150, 243));
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.addActionListener(e -> submitEvaluation());
        
        buttonPanel.add(btnCancel);
        buttonPanel.add(btnSubmit);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        // Mặc định chọn Duyệt
        setApproval(true);
    }
    
    private void setRating(int rating) {
        selectedRating = rating;
        updateStarDisplay();
    }
    
    private void highlightStars(int rating) {
        for (int i = 0; i < 5; i++) {
            starLabels[i].setText(i < rating ? "★" : "☆");
        }
    }
    
    private void updateStarDisplay() {
        for (int i = 0; i < 5; i++) {
            starLabels[i].setText(i < selectedRating ? "★" : "☆");
        }
    }
    
    private void setApproval(boolean approved) {
        isApproved = approved;
        
        if (isApproved) {
            btnApprove.setBackground(new Color(76, 175, 80)); // Xanh lá
            btnApprove.setForeground(Color.WHITE);
            btnReject.setBackground(new Color(200, 200, 200)); // Xám
            btnReject.setForeground(Color.BLACK);
        } else {
            btnApprove.setBackground(new Color(200, 200, 200)); // Xám
            btnApprove.setForeground(Color.BLACK);
            btnReject.setBackground(new Color(244, 67, 54)); // Đỏ
            btnReject.setForeground(Color.WHITE);
        }
    }
    
    private void submitEvaluation() {
        if (selectedRating == 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn điểm đánh giá (1-5 sao)!", "Lỗi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String nhanXet = txtNhanXet.getText().trim();
        if (nhanXet.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập nhận xét!", "Lỗi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        new Thread(() -> {
            try {
                String trangThaiDanhGia = isApproved ? "approved" : "rejected";
                
                // GỌI HÀM THẬT
                dbService.evaluateWork(maNhiemVu, maNguoiDanhGia, selectedRating, nhanXet, trangThaiDanhGia);
                
                SwingUtilities.invokeLater(() -> {
                    String message = isApproved ? "Đã duyệt công việc thành công!" : " Đã từ chối công việc!";
                    JOptionPane.showMessageDialog(parentComponent, message, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                    dispose();
                });
                
            } catch (SQLException e) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, "Lỗi CSDL: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();
    }
}