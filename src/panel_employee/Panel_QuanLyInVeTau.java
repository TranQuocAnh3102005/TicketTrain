package panel_employee;

import javax.swing.*;

import dao.Dao_ChuyenTau;
import dao.Dao_LichTrinh;
import dao.Dao_GaTau;        // ✅ THÊM: để lấy tên ga từ mã ga

import java.awt.*;
import java.awt.print.*;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import entity.VeTau;
import entity.ChuyenTau;
import entity.LichTrinh;

public class Panel_QuanLyInVeTau {

    // ==== GỌI TỪ PANEL THANH TOÁN ====
    public static void showTickets(List<VeTau> danhSachVe) {
        JFrame frame = new JFrame("Xem trước vé tàu");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel veContainer = new JPanel();
        veContainer.setLayout(new BoxLayout(veContainer, BoxLayout.Y_AXIS));
        veContainer.setBackground(Color.WHITE);

        // DAO dùng chung
        Dao_LichTrinh daoLichTrinh = new Dao_LichTrinh();
        Dao_ChuyenTau daoChuyenTau = new Dao_ChuyenTau();
        Dao_GaTau    daoGaTau    = new Dao_GaTau();   // ✅ để đổi mã ga → tên ga

        // ---- TẠO DANH SÁCH VÉ ----
        for (VeTau ve : danhSachVe) {

            // 1. Lấy lịch trình từ vé
            LichTrinh lt = daoLichTrinh.getById(ve.getMaLichTrinh());

            // 2. Lấy chuyến tàu từ lịch trình
            ChuyenTau ct = null;
            if (lt != null) {
                ct = daoChuyenTau.getByMa(lt.getMaChuyenTau());
            }

            // 3. LẤY GA ĐI / GA ĐẾN = TÊN GA (không phải mã G001 nữa)
            String maGaDi  = (ct != null ? ct.getGaDi()  : null);
            String maGaDen = (ct != null ? ct.getGaDen() : null);

            String tenGaDi  = "N/A";
            String tenGaDen = "N/A";

            if (maGaDi != null) {
                String tmp = daoGaTau.getTenGaByMa(maGaDi);   // ví dụ: "Sài Gòn"
                tenGaDi = (tmp != null && !tmp.trim().isEmpty()) ? tmp : maGaDi;
            }
            if (maGaDen != null) {
                String tmp = daoGaTau.getTenGaByMa(maGaDen);
                tenGaDen = (tmp != null && !tmp.trim().isEmpty()) ? tmp : maGaDen;
            }

            // 4. TỰ PARSE THÔNG TIN GHẾ TỪ MÃ CHỖ NGỒI (KHÔNG DÙNG DAO_ChoNgoi)
            String maCho = ve.getMaSoCho();
            String toa = "N/A";
            String choStr = "N/A";
            String loaiChoCode = "Ghế ngồi";

            if (maCho != null) {
                // ví dụ mã: T001-01-GC-S01
                String[] parts = maCho.split("-");
                if (parts.length >= 4) {
                    toa = parts[1];          // "01"
                    loaiChoCode = parts[2];  // "GC", "GM", "GN4", "GN6"...

                    // lấy số ghế từ phần cuối (S01 → 01)
                    Matcher m = Pattern.compile("(\\d+)$").matcher(parts[3]);
                    if (m.find()) {
                        choStr = m.group(1);
                    } else {
                        choStr = parts[3];
                    }
                }
            }

            // 👉 ĐỔI mã loại chỗ → mô tả dễ hiểu
            String loaiChoText = convertLoaiCho(loaiChoCode);

            // 5. Ngày – giờ từ lịch trình
            String ngayDi = "N/A";
            String gioDi  = "N/A";

            if (lt != null && lt.getThoiGianKhoiHanh() != null) {
                ngayDi = lt.getThoiGianKhoiHanh()
                        .toLocalDateTime().toLocalDate()
                        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

                gioDi = lt.getThoiGianKhoiHanh()
                        .toLocalDateTime().toLocalTime()
                        .format(DateTimeFormatter.ofPattern("HH:mm"));
            }

            String maTau = (ct != null ? ct.getMaChuyenTau() : "N/A");

            VePanel vp = new VePanel(
                    ve.getMaVe(),
                    tenGaDi,          // ✅ TÊN GA ĐI
                    tenGaDen,         // ✅ TÊN GA ĐẾN
                    maTau,            // mã tàu (SE1, SE2...)
                    ngayDi,
                    gioDi,
                    toa,
                    choStr,
                    loaiChoText,      // ✅ TÊN LOẠI CHỖ
                    ve.getTenHanhKhach(),
                    ve.getSoCCCD(),
                    ve.getGiaVe()
            );

            veContainer.add(vp);
            veContainer.add(Box.createRigidArea(new Dimension(0, 20)));
        }

        JScrollPane scrollPane = new JScrollPane(veContainer);
        scrollPane.setPreferredSize(new Dimension(700, 950));

        // ===== NÚT IN Ở DƯỚI =====
        JButton btnIn = new JButton("🖨 IN VÉ");
        btnIn.setFont(new Font("Arial", Font.BOLD, 18));
        btnIn.setBackground(new Color(0, 102, 204));
        btnIn.setForeground(Color.WHITE);
        btnIn.setFocusPainted(false);
        btnIn.setPreferredSize(new Dimension(200, 45));

        // ===== IN MỖI VÉ 1 TRANG =====
        btnIn.addActionListener(e -> {
            for (Component c : veContainer.getComponents()) {
                if (c instanceof VePanel) {
                    printPanel((VePanel) c); // in từng vé
                }
            }
            JOptionPane.showMessageDialog(null, "Đã gửi lệnh in tất cả vé!");
        });

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        bottomPanel.add(btnIn);

        frame.setLayout(new BorderLayout());
        frame.add(scrollPane, BorderLayout.CENTER);
        frame.add(bottomPanel, BorderLayout.SOUTH);

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // ==== ĐỔI LOẠI CHỖ CODE → TEXT ====
    private static String convertLoaiCho(String code) {
        if (code == null) return "Không rõ";

        switch (code.trim().toUpperCase()) {
            case "GC":
                return "Ghế cứng";
            case "GM":
                return "Ghế mềm";
            case "GN4":
                return "Giường nằm khoang 4";
            case "GN6":
                return "Giường nằm khoang 6";
            case "NC":
                return "Ngồi cứng";
            case "NM":
                return "Ngồi mềm";
            default:
                return code; // fallback: in nguyên code
        }
    }

    // ==== IN THẲNG RA MÁY IN MẶC ĐỊNH ====
    private static void printPanel(JPanel panel) {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setPrintable((g, pf, page) -> {
            if (page > 0) return Printable.NO_SUCH_PAGE;

            Graphics2D g2d = (Graphics2D) g;
            g2d.translate(pf.getImageableX(), pf.getImageableY());

            double scaleX = pf.getImageableWidth() / panel.getWidth();
            double scaleY = pf.getImageableHeight() / panel.getHeight();
            double scale = Math.min(scaleX, scaleY);
            g2d.scale(scale, scale);

            panel.printAll(g2d);
            return Printable.PAGE_EXISTS;
        });

        try {
            job.print(); // 🔥 In trực tiếp, không hiện hộp thoại
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(null, "❌ Lỗi khi in: " + ex.getMessage());
        }
    }

    // ==== PANEL MỘT VÉ ====
    static class VePanel extends JPanel {
        public VePanel(String maVe, String gaDi, String gaDen, String maTau,
                       String ngayDi, String gioDi, String toa, String cho,
                       String loaiCho, String tenKH, String soCCCD, BigDecimal giaVe) {

            setPreferredSize(new Dimension(650, 320));
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));
            setLayout(null);

            addCenterLabel("CÔNG TY CỔ PHẦN VẬN TẢI", 200, 8, 300, 20, true);
            addCenterLabel("ĐƯỜNG SẮT SÀI GÒN", 200, 28, 300, 20, false);
            addCenterLabel("THẺ LÊN TÀU HỎA / BOARDING PASS", 180, 48, 340, 25, true);

            addLabel("Mã vé/TicketID: " + maVe, 40, 80);
            addLabel("Ga đi                             Ga đến", 40, 105);
            addLabel(gaDi + "                            " + gaDen, 40, 125, true);

            addLabel("Tàu/Train: " + maTau, 40, 160);
            addLabel("Ngày đi/Date: " + ngayDi, 250, 160);
            addLabel("Giờ đi/Time: " + gioDi, 470, 160);

            addLabel("Toa/Coach: " + toa, 40, 185);
            addLabel("Chỗ/Seat: " + cho, 250, 185);
            addLabel("Loại chỗ/Class: " + loaiCho, 470, 185); // ✅ đã là text dễ hiểu

            // nếu muốn đúng loại vé trên bảng, có thể truyền thêm từ Panel_ThanhToan
            addLabel("Loại vé/Ticket: Người lớn", 40, 210);
            addLabel("Họ tên/Name: " + tenKH, 40, 235);
            addLabel("Giấy tờ/Passport: " + soCCCD, 40, 260);

            String giaStr = "0";
            if (giaVe != null) {
                giaStr = String.format("%,.0f", giaVe.doubleValue());
            }

            JLabel lblGia = new JLabel("Giá/Price: " + giaStr + " VNĐ");
            lblGia.setBounds(470, 260, 200, 20);
            lblGia.setFont(new Font("Arial", Font.BOLD, 13));
            add(lblGia);
        }

        private void addLabel(String text, int x, int y) {
            addLabel(text, x, y, false);
        }

        private void addLabel(String text, int x, int y, boolean bold) {
            JLabel lb = new JLabel(text);
            lb.setBounds(x, y, 400, 20);
            lb.setFont(new Font("Arial", bold ? Font.BOLD : Font.PLAIN, bold ? 15 : 13));
            add(lb);
        }

        private void addCenterLabel(String text, int x, int y, int w, int h, boolean bold) {
            JLabel lb = new JLabel(text, SwingConstants.CENTER);
            lb.setBounds(x, y, w, h);
            lb.setFont(new Font("Arial", bold ? Font.BOLD : Font.PLAIN, 14));
            add(lb);
        }
    }
}
