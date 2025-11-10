import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Component hiển thị thông báo toast (popup notification)
 */
public class ToastNotification {
    
    /**
     * Hiển thị toast notification
     * @param parentComponent Component cha (để định vị toast)
     * @param message Thông báo
     * @param type Loại: "success" (xanh), "error" (đỏ), "info" (xanh dương)
     * @param duration Thời gian hiển thị (milliseconds)
     */
    public static void show(Component parentComponent, String message, String type, int duration) {
        JDialog toast = new JDialog();
        toast.setUndecorated(true);
        toast.setAlwaysOnTop(true);
        toast.setFocusableWindowState(false);
        
        // Màu sắc theo loại
        Color bgColor;
        Color textColor = Color.WHITE;
        
        switch (type.toLowerCase()) {
            case "success":
                bgColor = new Color(76, 175, 80); // Xanh lá
                break;
            case "error":
                bgColor = new Color(244, 67, 54); // Đỏ
                break;
            case "info":
            default:
                bgColor = new Color(33, 150, 243); // Xanh dương
                break;
        }
        
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(bgColor);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JLabel label = new JLabel(message);
        label.setForeground(textColor);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        panel.add(label, BorderLayout.CENTER);
        
        toast.setContentPane(panel);
        toast.pack();
        
        // Định vị toast ở góc dưới bên phải của parent component
        if (parentComponent != null && parentComponent.isShowing()) {
            Point parentLocation = parentComponent.getLocationOnScreen();
            Dimension parentSize = parentComponent.getSize();
            Dimension toastSize = toast.getSize();
            
            int x = parentLocation.x + parentSize.width - toastSize.width - 20;
            int y = parentLocation.y + parentSize.height - toastSize.height - 20;
            
            toast.setLocation(x, y);
        } else {
            // Nếu không có parent, đặt ở góc dưới bên phải màn hình
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            GraphicsDevice gd = ge.getDefaultScreenDevice();
            Rectangle bounds = gd.getDefaultConfiguration().getBounds();
            
            int x = bounds.x + bounds.width - toast.getWidth() - 20;
            int y = bounds.y + bounds.height - toast.getHeight() - 20;
            
            toast.setLocation(x, y);
        }
        
        toast.setVisible(true);
        
        // Tự động đóng sau duration milliseconds
        Timer timer = new Timer(duration, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                toast.dispose();
            }
        });
        timer.setRepeats(false);
        timer.start();
    }
    
    /**
     * Overload với duration mặc định (3000ms)
     */
    public static void show(Component parentComponent, String message, String type) {
        show(parentComponent, message, type, 3000);
    }
}

