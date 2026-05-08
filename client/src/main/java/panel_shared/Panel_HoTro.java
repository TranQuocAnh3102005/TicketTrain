package panel_shared;

import javax.swing.*;
import java.awt.*;
import java.net.URI;

public class Panel_HoTro extends JPanel {

    public Panel_HoTro() {
        setLayout(new BorderLayout());
        setOpaque(false);
        add(new JLabel("Đang mở trang hỗ trợ trong trình duyệt..."),
                BorderLayout.CENTER);
        openSupportWebsite();  // Mở web
    }

    private void openSupportWebsite() {
        String url = "http://127.0.0.1:5500/TrangHoTro/Main.html";  

        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(new URI(url));
            } else {
                JOptionPane.showMessageDialog(this,
                        "Máy không hỗ trợ mở trình duyệt tự động.\n" +
                        "Vui lòng truy cập: " + url,
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Không thể mở trang hỗ trợ.\nVui lòng truy cập: " + url,
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
