// Tên file: RoundedPanel.java
import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Dimension;

public class RoundedPanel extends JPanel {
    private int radius;

    public RoundedPanel(int radius) {
        super();
        this.radius = radius;
        setOpaque(false); // Quan trọng để bo góc hoạt động
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Vẽ nền bo góc
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
        
        // Cần gọi super.paintComponent(g) để vẽ các component con (như text)
        // Nhưng vì setOpaque(false), chúng ta cần vẽ lại nền.
        // Cách tốt hơn là:
        super.paintComponent(g);
    }
    
    // Ghi đè paintComponent để vẽ nền bo góc
    @Override
    public void paint(Graphics g) {
         Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
        
        // Vẽ các component con
        super.paintChildren(g);
    }
}