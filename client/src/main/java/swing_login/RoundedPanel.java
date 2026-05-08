package swing_login;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class RoundedPanel extends JPanel {
    private int cornerRadius = 30; // độ bo góc

    public RoundedPanel() {
        setOpaque(false);
        setBorder(new EmptyBorder(20, 20, 20, 20)); // khoảng cách bên trong
    }

    public RoundedPanel(int radius, Color bgColor) {
        this.cornerRadius = radius;
        setOpaque(false);
        setBackground(bgColor);
        setBorder(new EmptyBorder(20, 20, 20, 20));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Dimension arcs = new Dimension(cornerRadius, cornerRadius);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Vẽ nền mờ
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), arcs.width, arcs.height);
        g2.dispose();
    }
}
