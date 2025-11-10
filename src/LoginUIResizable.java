import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;

public class LoginUIResizable extends JFrame {

    private JLabel titleLabel, userLabel, passLabel, backLabel, noteLabel;
    private JTextField accountField; 
    private JPasswordField passwordField;
    private JButton loginButton;

    private final int BASE_WIDTH = 400;
    private final int BASE_HEIGHT = 480;
    private MyJDBC dbService; 

    public LoginUIResizable() {
        this.dbService = new MyJDBC();
        
        setTitle("Đăng nhập");
        setSize(BASE_WIDTH, BASE_HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);
        getContentPane().setBackground(new Color(15, 18, 15));

        Font fontTitle = new Font("Segoe UI", Font.BOLD, 34); 
        Font fontLabel = new Font("Segoe UI", Font.BOLD, 13); 
        Font fontSmall = new Font("Segoe UI", Font.PLAIN, 13); 

        titleLabel = new JLabel("CHÀO MỪNG", SwingConstants.CENTER);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(fontTitle);
        titleLabel.setBounds(0, 60, 400, 40);
        add(titleLabel);

        userLabel = new JLabel("TÀI KHOẢN*");
        userLabel.setForeground(Color.WHITE);
        userLabel.setFont(fontLabel);
        userLabel.setBounds(80, 140, 200, 20);
        add(userLabel);

        accountField = new JTextField();
        accountField.setBounds(80, 165, 240, 35);
        accountField.setBackground(Color.LIGHT_GRAY);
        accountField.setBorder(null);
        accountField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        accountField.setToolTipText("Nhập Email (nhân viên) hoặc Username (quản lý)");
        add(accountField);

        passLabel = new JLabel("MẬT KHẨU*");
        passLabel.setForeground(Color.WHITE);
        passLabel.setFont(fontLabel);
        passLabel.setBounds(80, 215, 200, 20);
        add(passLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(80, 240, 240, 35);
        passwordField.setBackground(Color.LIGHT_GRAY);
        passwordField.setBorder(null);
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        add(passwordField);

        loginButton = new JButton("ĐĂNG NHẬP");
        loginButton.setBounds(80, 300, 240, 40);
        loginButton.setBackground(new Color(170, 150, 255));
        loginButton.setForeground(Color.BLACK);
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 18));
        loginButton.setFocusPainted(false);
        loginButton.setBorder(null);
        add(loginButton);

        loginButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                loginButton.setBackground(new Color(190, 170, 255));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                loginButton.setBackground(new Color(170, 150, 255));
            }
        });

        loginButton.addActionListener(e -> xuLyDangNhap());
        getRootPane().setDefaultButton(loginButton);

        backLabel = new JLabel("QUÊN MẬT KHẨU?", SwingConstants.CENTER);
        backLabel.setForeground(Color.WHITE);
        backLabel.setFont(fontLabel.deriveFont(Font.BOLD, 13f));
        backLabel.setBounds(0, 355, 400, 25);
        add(backLabel);

        backLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                backLabel.setForeground(new Color(190, 170, 255));
                backLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                backLabel.setForeground(Color.WHITE);
                backLabel.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            }
        });
        
        noteLabel = new JLabel("Nhân viên: Email | Quản lý: Username", SwingConstants.CENTER);
        noteLabel.setForeground(Color.LIGHT_GRAY);
        noteLabel.setFont(fontSmall); 
        noteLabel.setBounds(0, 400, 400, 25);
        add(noteLabel);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                resizeComponents();
            }
        });

        setVisible(true);
    }

    private void xuLyDangNhap() {
        String account = accountField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (account.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đủ Tài khoản và Mật khẩu.", "Lỗi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Chạy trên thread riêng để không làm đơ UI
        new Thread(() -> {
            String userRole = null;
            String email = null;
            String displayName = null;
            boolean isEmail = account.contains("@");

            // BƯỚC 1: Chỉ xác thực đăng nhập và lấy userRole + email
            if (isEmail) {
                // Đăng nhập bằng Email
                userRole = dbService.kiemTraDangNhapBangEmail(account, password);
                if (userRole != null) {
                    email = account; // Đã biết email
                }
            } else {
                // Đăng nhập bằng Username
                String username = account;
                userRole = dbService.kiemTraDangNhapBangTenDangNhap(username, password);
                if (userRole != null) {
                    try {
                        email = dbService.getEmailByTenDangNhap(username); // Tìm email
                    } catch (SQLException e) {
                        System.err.println("Không tìm thấy email cho username: " + username);
                        email = null; // Đảm bảo email là null nếu tra cứu thất bại
                    }
                }
            }

            // BƯỚC 2: (ĐÃ GỘP) Lấy tên hiển thị (Hết lặp)
            // Logic này chỉ chạy nếu đăng nhập thành công (userRole != null)
            if (userRole != null) {
                // Luôn ưu tiên lấy HoTen qua email nếu có
                if (email != null) {
                    String hoTen = dbService.getHoTenByEmail(email);
                    // Nếu có họ tên thì dùng, nếu không thì dùng tên đăng nhập (email hoặc username)
                    displayName = (hoTen != null && !hoTen.isEmpty()) 
                                  ? hoTen 
                                  : (isEmail ? email.split("@")[0] : account);
                } else {
                    // Fallback: Nếu là username nhưng không tìm thấy email
                    displayName = account;
                }
            }

            // BƯỚC 3: Cập nhật UI
            final String finalUserRole = userRole;
            final String finalEmail = email; // Email này đã được gán ở B1
            final String finalDisplayName = displayName;
            
            SwingUtilities.invokeLater(() -> {
                if (finalUserRole != null) { // Đăng nhập thành công
                    this.dispose();
                    
                    if (finalUserRole.equals("Quản lý")) {
                        // Quản lý cần cả tên và email
                        new EnhancedMainUI(finalDisplayName, finalEmail);
                    } else if (finalUserRole.equals("Nhân viên")) {
                        // Nhân viên cũng cần cả tên và email
                        new EmployeeMainUI(finalDisplayName, finalEmail);
                    } else {
                        JOptionPane.showMessageDialog(this, "Vai trò không hợp lệ: " + finalUserRole, "Lỗi", JOptionPane.ERROR_MESSAGE);
                        new LoginUIResizable().setVisible(true); // Mở lại login
                    }
                } else { // Đăng nhập thất bại
                    JOptionPane.showMessageDialog(this, "Sai Tài khoản hoặc Mật khẩu!", "Lỗi Đăng nhập", JOptionPane.ERROR_MESSAGE);
                }
            });
        }).start();
    }

 
    private void resizeComponents() {
        int w = getWidth();
        int h = getHeight();

        // 1. Tính toán tỉ lệ scale (Giữ nguyên)
        double scaleX = (double) w / BASE_WIDTH;
        double scaleY = (double) h / BASE_HEIGHT;
        // Chỉ dùng tỉ lệ nhỏ nhất để giữ nguyên aspect ratio, không làm méo UI
        double scale = Math.min(scaleX, scaleY); 

        // 2. Tính toán kích thước UI thực tế sau khi đã scale
        int scaledWidth = (int) (BASE_WIDTH * scale);
        int scaledHeight = (int) (BASE_HEIGHT * scale);

        // 3. Tính toán offset (phần lề) để căn giữa giao diện
        // (Đây là kỹ thuật "Pillarbox" hoặc "Letterbox")
        int offsetX = (w - scaledWidth) / 2;
        int offsetY = (h - scaledHeight) / 2;

        // 4. Áp dụng scale và offset cho TẤT CẢ components
        // (Tất cả X, Y, Width, Height đều phải nhân với 'scale')
        // (Tất cả X, Y đều phải cộng thêm offset)

        // Tiêu đề (căn giữa theo chiều rộng đã scale)
        titleLabel.setBounds(
            offsetX, // Bắt đầu từ lề offset
            offsetY + (int) (60 * scale), // Y + offset
            scaledWidth, // Chiều rộng bằng đúng UI đã scale
            (int) (40 * scale)
        );
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, (float) (34 * scale)));

        // Label Tài khoản
        userLabel.setBounds(
            offsetX + (int) (80 * scale), 
            offsetY + (int) (140 * scale), 
            (int) (200 * scale), 
            (int) (20 * scale)
        );
        userLabel.setFont(userLabel.getFont().deriveFont(Font.BOLD, (float) (13 * scale)));

        // Field Tài khoản
        accountField.setBounds(
            offsetX + (int) (80 * scale), 
            offsetY + (int) (165 * scale), 
            (int) (240 * scale), 
            (int) (35 * scale)
        );
        accountField.setFont(accountField.getFont().deriveFont(Font.PLAIN, (float) (14 * scale)));

        // Label Mật khẩu
        passLabel.setBounds(
            offsetX + (int) (80 * scale), 
            offsetY + (int) (215 * scale), 
            (int) (200 * scale), 
            (int) (20 * scale)
        );
        passLabel.setFont(passLabel.getFont().deriveFont(Font.BOLD, (float) (13 * scale)));

        // Field Mật khẩu
        passwordField.setBounds(
            offsetX + (int) (80 * scale), 
            offsetY + (int) (240 * scale), 
            (int) (240 * scale), 
            (int) (35 * scale)
        );
        passwordField.setFont(passwordField.getFont().deriveFont(Font.PLAIN, (float) (14 * scale)));

        // Nút Đăng nhập
        loginButton.setBounds(
            offsetX + (int) (80 * scale), 
            offsetY + (int) (300 * scale), 
            (int) (240 * scale), 
            (int) (40 * scale)
        );
        loginButton.setFont(loginButton.getFont().deriveFont(Font.BOLD, (float) (18 * scale)));

        // Label Quên mật khẩu
        backLabel.setBounds(
            offsetX, // Bắt đầu từ lề offset
            offsetY + (int) (355 * scale), 
            scaledWidth, // Chiều rộng bằng đúng UI đã scale
            (int) (25 * scale)
        );
        backLabel.setFont(backLabel.getFont().deriveFont(Font.BOLD, (float) (13 * scale)));

        // Label Ghi chú
        noteLabel.setBounds(
            offsetX, // Bắt đầu từ lề offset
            offsetY + (int) (400 * scale), 
            scaledWidth, // Chiều rộng bằng đúng UI đã scale
            (int) (25 * scale)
        );
        noteLabel.setFont(noteLabel.getFont().deriveFont(Font.PLAIN, (float) (13 * scale)));
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginUIResizable::new);
    }
}