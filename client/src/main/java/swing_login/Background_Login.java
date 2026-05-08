package swing_login;

import java.awt.*;
import javax.swing.*;
import java.awt.geom.CubicCurve2D;
import java.awt.geom.GeneralPath;

public class Background_Login extends JPanel {

    private ImageIcon gifBackground;
    private float animate;
    private boolean showPaint;
    private int header = 50;

    public Background_Login() {
        setOpaque(false);
        // ✅ Đường dẫn ảnh GIF nền ga tàu
        try {
            var resource = getClass().getResource("/icon/train_login_background.gif");
            if (resource != null) {
                gifBackground = new ImageIcon(resource);
            } else {
                System.out.println("⚠️ train_login_background.gif not found, using gradient background only");
                gifBackground = null;
            }
        } catch (Exception e) {
            System.err.println("⚠️ Error loading train_login_background.gif: " + e.getMessage());
            gifBackground = null;
        }
    }

    public void setAnimate(float animate) {
        this.animate = animate;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        // ✅ 1. Vẽ ảnh GIF nền (ở dưới cùng)
        if (gifBackground != null) {
            // Giảm độ trong suốt → làm lớp phủ mờ
            Composite original = g2.getComposite();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.9f)); // 0.0 → 1.0 (độ trong suốt)
            g2.drawImage(gifBackground.getImage(), 0, 0, getWidth(), getHeight(), this);
            g2.setComposite(original);
        }

        // ✅ 2. Vẽ hiệu ứng sóng (như cũ)
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int height = (int) (getHeight() * (1f - easeOutQuint(animate)));
        g2.setColor(new Color(10,191,255,120)); // sóng có alpha nhẹ
        g2.fill(createShape(height, 50, 70, 50, 100));

        g2.setColor(new Color(30,144,255,100));
        g2.fill(createShape(height, 80, 50, 100, 50, 100, 50));

        g2.setColor(new Color(0,0,205,80));
        g2.fill(createShape(height, 70, 20, 60, 20, 70));

        g2.dispose();
        super.paintComponent(g); // ✅ vẽ các component con (ô nhập, nút...)
    }

    private float easeOutQuint(float x) {
        return (float) (1 - Math.pow(1 - x, 5));
    }

    private Shape createShape(int location, int startInit, int... points) {
        int width = getWidth();
        int height = getHeight();
        int ss = width / points.length;
        int size = location;
        GeneralPath p = new GeneralPath();
        int space = 0;
        int xs = 0;
        int ys = location - startInit;
        for (int point : points) {
            point = size - point;
            int s = space + ss / 2;
            p.append(new CubicCurve2D.Double(xs, ys, s, ys, s, point, xs + ss, point), true);
            space += ss;
            xs += ss;
            ys = point;
        }
        p.lineTo(width, ys);
        p.lineTo(width, height);
        p.lineTo(0, height);
        return p;
    }
}
