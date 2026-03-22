import javax.swing.*;
import java.awt.*;

public class Header {
    public static JPanel createHeader() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(25, 55, 109));
        headerPanel.setPreferredSize(new Dimension(800, 80));

        // University logo 
        JLabel logoLabel = new JLabel();
        ImageIcon logo = new ImageIcon("logo.png"); 
        Image scaled = logo.getImage().getScaledInstance(100, 80, Image.SCALE_SMOOTH);
        logoLabel.setIcon(new ImageIcon(scaled));
        logoLabel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        // Title text
        JLabel titleLabel = new JLabel("Smart Campus Management System (SCMS)");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        headerPanel.add(logoLabel, BorderLayout.WEST);
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        return headerPanel;
    }
}
