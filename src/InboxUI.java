import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Inbox/Messages UI - Dark mode
 */
public class InboxUI extends JPanel {
    
    private final MyJDBC dbService;
    private final int maNguoiDung;
    private JPanel messageListPanel;
    private JTextArea messageDetailArea;
    
    public InboxUI(int maNguoiDung) {
        this.dbService = new MyJDBC();
        this.maNguoiDung = maNguoiDung;
        setLayout(new BorderLayout());
        setBackground(new Color(18, 22, 32));
        
        // Header
        JPanel header = createHeader();
        add(header, BorderLayout.NORTH);
        
        // Split pane: Message list + Detail
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(350);
        splitPane.setBackground(new Color(18, 22, 32));
        
        // Message list
        messageListPanel = new JPanel();
        messageListPanel.setLayout(new BoxLayout(messageListPanel, BoxLayout.Y_AXIS));
        messageListPanel.setBackground(new Color(24, 28, 40));
        JScrollPane listScroll = new JScrollPane(messageListPanel);
        listScroll.setBorder(BorderFactory.createEmptyBorder());
        
        // Message detail
        JPanel detailPanel = createDetailPanel();
        
        splitPane.setLeftComponent(listScroll);
        splitPane.setRightComponent(detailPanel);
        add(splitPane, BorderLayout.CENTER);
        
        loadMessages();
    }
    
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(15, 10));
        header.setBackground(new Color(24, 28, 40));
        header.setBorder(new EmptyBorder(15, 20, 15, 20));
        
        JLabel title = new JLabel(" Hộp thư");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        
        JButton btnRefresh = new JButton(" Làm mới");
        btnRefresh.setBackground(new Color(33, 150, 243));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.addActionListener(e -> loadMessages());
        header.add(btnRefresh, BorderLayout.EAST);
        
        return header;
    }
    
    private JPanel createDetailPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(18, 22, 32));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        messageDetailArea = new JTextArea();
        messageDetailArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        messageDetailArea.setForeground(Color.WHITE);
        messageDetailArea.setBackground(new Color(30, 34, 46));
        messageDetailArea.setEditable(false);
        messageDetailArea.setLineWrap(true);
        messageDetailArea.setWrapStyleWord(true);
        
        JScrollPane scroll = new JScrollPane(messageDetailArea);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(50, 54, 66)));
        panel.add(scroll, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void loadMessages() {
        messageListPanel.removeAll();
        
        try {
            // TODO: Implement getMessages() in MyJDBC
            // List<Message> messages = dbService.getMessages(maNguoiDung);
            
            // Placeholder
            JLabel placeholder = new JLabel("Chưa có tin nhắn nào");
            placeholder.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            placeholder.setForeground(new Color(150, 150, 150));
            placeholder.setAlignmentX(Component.CENTER_ALIGNMENT);
            messageListPanel.add(Box.createVerticalGlue());
            messageListPanel.add(placeholder);
            messageListPanel.add(Box.createVerticalGlue());
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
        
        messageListPanel.revalidate();
        messageListPanel.repaint();
    }
}

