package dialog;

import entity.NhanVien;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Dialog kết ca nhân viên
 *  - Mã NV, Họ tên, Ngày sinh
 *  - Giờ mở ca, giờ kết ca, tổng số giờ làm
 *  - Số vé đã bán trong ca
 *  - Doanh thu trong ca, doanh thu hôm nay
 */
public class Dialog_KetCaNhanVien extends JDialog {

    private final NhanVien nv;
    private final LocalDateTime gioMoCa;
    private final int soVeCa;
    private final double doanhThuCa;
    private final double doanhThuHomNay;

    private LocalDateTime gioKetCaThucTe;

    private JTextField txtGioMoCa;
    private JTextField txtGioKetCa;
    private JTextField txtSoGioLam;
    private JTextArea txtGhiChu;

    private JLabel lblMaNV;
    private JLabel lblTenNV;
    private JLabel lblNgaySinh;
    private JLabel lblSoVeCa;
    private JLabel lblDoanhThuCa;
    private JLabel lblDoanhThuHomNay;

    private boolean ketCaThanhCong = false;

    // ===== màu & font giống Dialog_MoCa =====
    private final Color PRIMARY = new Color(30, 144, 255);
    private final Color BG_MAIN = new Color(245, 248, 255);
    private final Color CARD_BORDER = new Color(210, 220, 240);
    private final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private final Font TEXT_FONT  = new Font("Segoe UI", Font.PLAIN, 14);

    // formatter giờ có cả giây
    private static final DateTimeFormatter FMT_DATE_TIME =
            DateTimeFormatter.ofPattern("HH:mm:ss dd/MM/yyyy");

    public Dialog_KetCaNhanVien(Frame owner,
                        NhanVien nv,
                        LocalDateTime gioMoCaHienTai,
                        int soVeCa,
                        double doanhThuCa,
                        double doanhThuHomNay) {

        super(owner, "Kết ca làm việc", true);
        this.nv = nv;
        this.gioMoCa = gioMoCaHienTai;
        this.soVeCa = soVeCa;
        this.doanhThuCa = doanhThuCa;
        this.doanhThuHomNay = doanhThuHomNay;

        // form cố định
        setResizable(false);

        // 🚫 không cho đóng bằng nút X / Alt+F4
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setUndecorated(true);

        initUI();
        loadDefaultValues();
        initKeyBindings();
        setSize(800, 650);
        setLocationRelativeTo(owner);
    }

    private void initUI() {
        getContentPane().setBackground(BG_MAIN);
        setLayout(new BorderLayout(10, 10));

     // ===== HEADER + NÚT ĐÓNG =====
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel lblTitle = new JLabel("KẾT CA LÀM VIỆC", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitle.setForeground(PRIMARY);
        lblTitle.setBorder(BorderFactory.createEmptyBorder(15, 10, 5, 10));

        JButton btnClose = new JButton("X");
        btnClose.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btnClose.setForeground(Color.GRAY);
        btnClose.setBorder(null);
        btnClose.setContentAreaFilled(false);
        btnClose.setFocusPainted(false);
        btnClose.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnClose.setToolTipText("Hủy kết ca");

        btnClose.addActionListener(e -> handleHuyKetCa());

        header.add(lblTitle, BorderLayout.CENTER);
        header.add(btnClose, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);


        // ===== PANEL CHÍNH =====
        JPanel panelCenter = new JPanel(new BorderLayout(15, 15));
        panelCenter.setOpaque(false);
        panelCenter.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        add(panelCenter, BorderLayout.CENTER);

        // ========== 1. THÔNG TIN NHÂN VIÊN & CA ==========
        JPanel panelInfo = createCardPanel("Thông tin nhân viên & ca làm");
        panelInfo.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 10, 4, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        lblMaNV = valueLabel("");
        lblTenNV = valueLabel("");
        lblNgaySinh = valueLabel("");

        txtGioMoCa = createReadOnlyField();
        txtGioKetCa = createReadOnlyField();
        txtSoGioLam = createReadOnlyField();

        int row = 0;
        addRow(panelInfo, gbc, row++, "Mã nhân viên:", lblMaNV);
        addRow(panelInfo, gbc, row++, "Họ tên:", lblTenNV);
        addRow(panelInfo, gbc, row++, "Ngày sinh:", lblNgaySinh);

        addRow(panelInfo, gbc, row++, "Giờ mở ca:", txtGioMoCa);
        addRow(panelInfo, gbc, row++, "Giờ kết ca:", txtGioKetCa);
        addRow(panelInfo, gbc, row++, "Thời gian làm việc:", txtSoGioLam);

        panelCenter.add(panelInfo, BorderLayout.CENTER);

        // ========== 2. TỔNG KẾT DOANH THU & VÉ ==========
        JPanel panelSummary = createCardPanel("Kết quả trong ca & hôm nay");
        panelSummary.setLayout(new GridBagLayout());
        GridBagConstraints gbc2 = new GridBagConstraints();
        gbc2.insets = new Insets(4, 10, 4, 10);
        gbc2.anchor = GridBagConstraints.WEST;
        gbc2.fill = GridBagConstraints.HORIZONTAL;

        lblSoVeCa = valueLabel("");
        lblDoanhThuCa = valueLabel("");
        lblDoanhThuHomNay = valueLabel("");

        int r2 = 0;
        addRow(panelSummary, gbc2, r2++, "Số vé đã bán trong ca:", lblSoVeCa);
        addRow(panelSummary, gbc2, r2++, "Doanh thu ca hiện tại:", lblDoanhThuCa);
        addRow(panelSummary, gbc2, r2++, "Doanh thu hôm nay:", lblDoanhThuHomNay);

        // Ghi chú
        txtGhiChu = new JTextArea(3, 20);
        txtGhiChu.setFont(TEXT_FONT);
        txtGhiChu.setLineWrap(true);
        txtGhiChu.setWrapStyleWord(true);
        JScrollPane scrollNote = new JScrollPane(txtGhiChu);
        scrollNote.setBorder(new LineBorder(CARD_BORDER));

        addRow(panelSummary, gbc2, r2++, "Ghi chú kết ca:", scrollNote);

        panelCenter.add(panelSummary, BorderLayout.SOUTH);

        // ===== NÚT ===== (chỉ còn XÁC NHẬN)
        JButton btnXacNhan = new JButton("Xác nhận");
        stylePrimaryButton(btnXacNhan);
        btnXacNhan.addActionListener(e -> handleXacNhan());

        JPanel footer = new JPanel();
        footer.setOpaque(false);
        footer.add(btnXacNhan);

        add(footer, BorderLayout.SOUTH);
    }

    // ================== HELPER UI ==================

    private JPanel createCardPanel(String title) {
        JPanel panel = new JPanel();
        panel.setOpaque(true);
        panel.setBackground(Color.WHITE);

        TitledBorder titled = new TitledBorder(
                new LineBorder(CARD_BORDER, 1),
                title,
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14),
                PRIMARY
        );
        Border inner = BorderFactory.createEmptyBorder(16, 15, 15, 15);
        panel.setBorder(new CompoundBorder(titled, inner));
        return panel;
    }

    private JLabel valueLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(TEXT_FONT);
        return lbl;
    }

    private JTextField createReadOnlyField() {
        JTextField txt = new JTextField();
        txt.setFont(TEXT_FONT);
        txt.setEditable(false);
        txt.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(CARD_BORDER),
                BorderFactory.createEmptyBorder(3, 6, 3, 6)
        ));
        txt.setPreferredSize(new Dimension(260, 26));
        return txt;
    }

    private void stylePrimaryButton(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setBackground(PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 22, 8, 22));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(150, 40));
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent comp) {
        if (row == 0) {
            gbc.insets = new Insets(10, 10, 4, 10);
        } else {
            gbc.insets = new Insets(4, 10, 4, 10);
        }

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(LABEL_FONT);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(comp, gbc);
    }

    // ================== LOGIC ==================

    private void loadDefaultValues() {
        // giờ kết ca thực tế
        gioKetCaThucTe = LocalDateTime.now();

        lblMaNV.setText(nv.getMaNhanVien());
        lblTenNV.setText(nv.getHoTen());
        lblNgaySinh.setText(String.valueOf(nv.getNgaySinh())); // nếu muốn có thể format dd/MM/yyyy

        txtGioMoCa.setText(gioMoCa.format(FMT_DATE_TIME));
        txtGioKetCa.setText(gioKetCaThucTe.format(FMT_DATE_TIME));

        txtSoGioLam.setText(formatThoiGianLamViec());

        lblSoVeCa.setText(soVeCa + " vé");
        lblDoanhThuCa.setText(String.format("%,.0f VNĐ", doanhThuCa));
        lblDoanhThuHomNay.setText(String.format("%,.0f VNĐ", doanhThuHomNay));
    }

    /** format thời gian làm việc: HH giờ MM phút SS giây */
    private String formatThoiGianLamViec() {
        LocalDateTime end = (gioKetCaThucTe != null) ? gioKetCaThucTe : LocalDateTime.now();
        Duration d = Duration.between(gioMoCa, end);

        long totalSeconds = d.getSeconds();
        if (totalSeconds < 0) totalSeconds = 0;

        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;

        return String.format("%02d giờ %02d phút %02d giây", hours, minutes, seconds);
    }

    private void handleXacNhan() {
        ketCaThanhCong = true;

        String thoiGian = formatThoiGianLamViec();

        JOptionPane.showMessageDialog(
                this,
                "KẾT CA THÀNH CÔNG!\n"
                        + "Nhân viên: " + nv.getHoTen() + "\n"
                        + "Thời gian làm việc: " + thoiGian + "\n"
                        + "Cảm ơn " + nv.getHoTen() + " đã hoàn thành ca làm việc hôm nay!",
                "Thông báo",
                JOptionPane.INFORMATION_MESSAGE
        );

        // TODO: lưu thông tin kết ca vào DB nếu cần

        dispose();
    }
    private void initKeyBindings() {
        JRootPane root = getRootPane();

        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("ENTER"), "CONFIRM_KET_CA");

        root.getActionMap().put("CONFIRM_KET_CA", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                handleXacNhan();
            }
            
        });
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
        .put(KeyStroke.getKeyStroke("ESCAPE"), "HUY_KET_CA");

root.getActionMap().put("HUY_KET_CA", new AbstractAction() {
    @Override
    public void actionPerformed(java.awt.event.ActionEvent e) {
        handleHuyKetCa();
    }
});

    }
    private void handleHuyKetCa() {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn hủy kết ca không?",
                "Xác nhận",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            ketCaThanhCong = false;
            dispose();
        }
    }

    public boolean isKetCaThanhCong() {
        return ketCaThanhCong;
    }
}
