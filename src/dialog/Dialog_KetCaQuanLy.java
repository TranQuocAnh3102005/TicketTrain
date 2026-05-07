package dialog;

import entity.NhanVien;
import javax.swing.*;
import java.awt.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Dialog_KetCaQuanLy extends JDialog {

    private NhanVien quanLy;
    private LocalDateTime gioMoCa;
    private LocalDateTime gioKetCa;
    private int soVe;
    private double doanhThu;

    private JLabel lblTenQL, lblGioMoCa, lblGioKetCa, lblThoiGian, lblDoanhThu, lblSoVe;
    private boolean ketCaThanhCong = false;

    public Dialog_KetCaQuanLy(Frame owner,
                          NhanVien quanLy,
                          LocalDateTime gioMoCa,
                          LocalDateTime gioKetCa,
                          int soVe,
                          double doanhThu) {

        super(owner, "Kết Ca Quản Lý", true);

        this.quanLy = quanLy;
        this.gioMoCa = gioMoCa;
        this.gioKetCa = gioKetCa;
        this.soVe = soVe;
        this.doanhThu = doanhThu;

        setSize(500, 430);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());
        initUI();
        loadThongTin();
        initKeyBindings();
    }

    /** ===================== GIAO DIỆN ======================= */
    private void initUI() {

        JPanel main = new JPanel(new BorderLayout());
        main.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("KẾT CA LÀM VIỆC", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(new Color(0, 102, 204));
        main.add(title, BorderLayout.NORTH);

        // ===== Thông tin =====
        JPanel info = new JPanel(new GridLayout(6, 1, 5, 5));
        info.setBorder(BorderFactory.createTitledBorder("Thông tin quản lý & ca làm"));

        lblTenQL     = new JLabel();
        lblGioMoCa   = new JLabel();
        lblGioKetCa  = new JLabel();
        lblThoiGian  = new JLabel();
        lblDoanhThu  = new JLabel();
        lblSoVe      = new JLabel();

        info.add(lblTenQL);
        info.add(lblGioMoCa);
        info.add(lblGioKetCa);
        info.add(lblThoiGian);
        info.add(lblDoanhThu);
        info.add(lblSoVe);

        main.add(info, BorderLayout.CENTER);

        // ===== Nút xác nhận =====
        JButton btnXacNhan = new JButton("Xác nhận kết ca");
        btnXacNhan.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnXacNhan.setBackground(new Color(0, 102, 204));
        btnXacNhan.setForeground(Color.WHITE);
        btnXacNhan.setFocusPainted(false);

        btnXacNhan.addActionListener(e -> {
            ketCaThanhCong = true;
            JOptionPane.showMessageDialog(
                    this,
                    "Kết ca thành công!\nChúc " + quanLy.getHoTen() + " một ngày làm việc tốt lành!",
                    "Thông báo",
                    JOptionPane.INFORMATION_MESSAGE
            );
            dispose();
        });

        main.add(btnXacNhan, BorderLayout.SOUTH);

        add(main);
    }
    private void initKeyBindings() {
        JRootPane root = getRootPane();

        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("ENTER"), "CONFIRM_KET_CA");

        root.getActionMap().put("CONFIRM_KET_CA", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                ketCaThanhCong = true;
                JOptionPane.showMessageDialog(
                        Dialog_KetCaQuanLy.this,
                        "Kết ca thành công!\nChúc " + quanLy.getHoTen() + " một ngày làm việc tốt lành!",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE
                );
                dispose();
            }
        });
    }

    /** ===================== LOAD DỮ LIỆU ======================= */
    private void loadThongTin() {

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");

        lblTenQL.setText("Quản lý: " + quanLy.getHoTen());
        lblGioMoCa.setText("Giờ mở ca: " + gioMoCa.format(fmt));
        lblGioKetCa.setText("Giờ kết ca: " + gioKetCa.format(fmt));

        // Tính thời gian làm việc
        Duration d = Duration.between(gioMoCa, gioKetCa);
        long h = d.toHours();
        long m = d.toMinutesPart();
        long s = d.toSecondsPart();

        lblThoiGian.setText(String.format("Thời gian làm việc: %02d giờ %02d phút %02d giây", h, m, s));

        lblDoanhThu.setText("Doanh thu hôm nay: " + String.format("%,.0f VND", doanhThu));
        lblSoVe.setText("Tổng số vé bán hôm nay: " + soVe + " vé");
    }

    /** ===================== GETTER KIỂM TRA ======================= */
    public boolean isKetCaThanhCong() {
        return ketCaThanhCong;
    }
}
