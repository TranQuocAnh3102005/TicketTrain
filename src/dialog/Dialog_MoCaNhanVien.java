package dialog;

import entity.NhanVien;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;

public class Dialog_MoCaNhanVien extends JDialog {

    private final NhanVien nv;

    private JTextField txtGioMoCa;
    private JTextField txtTienDauCa;
    private JTextArea txtGhiChu;

    private JLabel lblDoanhThuHomNay;
    private JLabel lblSoVeHomNay;
    private JLabel lblTienMatHienCo;

    private final Color PRIMARY = new Color(30, 144, 255);
    private final Color BG_MAIN = new Color(245, 248, 255);
    private final Color CARD_BORDER = new Color(210, 220, 240);
    private final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private final Font TEXT_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    private static final SimpleDateFormat SDF_DATE =
            new SimpleDateFormat("dd/MM/yyyy");

    public Dialog_MoCaNhanVien(Frame owner, NhanVien nv) {
        super(owner, "Mở ca làm việc", true);
        this.nv = nv;

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);

        initUI();
        loadDefaultValues();
        initKeyBindings();

        setSize(950, 700);
        setLocationRelativeTo(owner);

        // ⭐ Focus mặc định
        SwingUtilities.invokeLater(() ->
                txtTienDauCa.requestFocusInWindow()
        );
    }

    // ================= UI =================
    /**
     * Thiết lập thông tin tổng quan trong ngày
     *
     * @param doanhThu  Doanh thu trong ngày
     * @param soVe      Số vé đã bán
     * @param tienMat   Tiền mặt hiện có
     */
    public void setThongTinTongQuanNgay(double doanhThu, int soVe, double tienMat) {
        lblDoanhThuHomNay.setText(String.format("%,.0f VNĐ", doanhThu));
        lblSoVeHomNay.setText(String.valueOf(soVe));
        lblTienMatHienCo.setText(String.format("%,.0f VNĐ", tienMat));
    }

    private void initUI() {
        getContentPane().setBackground(BG_MAIN);
        setLayout(new BorderLayout(10, 10));

        JLabel lblTitle = new JLabel("MỞ CA LÀM VIỆC", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitle.setForeground(PRIMARY);
        lblTitle.setBorder(BorderFactory.createEmptyBorder(15, 10, 5, 10));
        add(lblTitle, BorderLayout.NORTH);

        JPanel panelCenter = new JPanel(new BorderLayout(15, 15));
        panelCenter.setOpaque(false);
        panelCenter.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        add(panelCenter, BorderLayout.CENTER);

        // ===== THÔNG TIN =====
        JPanel panelInfo = createCardPanel("Thông tin nhân viên & ca làm");
        panelInfo.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 10, 4, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        addRow(panelInfo, gbc, row++, "Mã nhân viên:", valueLabel(nv.getMaNhanVien()));
        addRow(panelInfo, gbc, row++, "Họ tên:", valueLabel(nv.getHoTen()));
        addRow(panelInfo, gbc, row++, "Chức vụ:", valueLabel(nv.getChucVu()));

        String ngayVaoLam = "";
        Date d = nv.getNgayVaoLam();
        if (d != null) ngayVaoLam = SDF_DATE.format(d);
        addRow(panelInfo, gbc, row++, "Ngày vào làm:", valueLabel(ngayVaoLam));

        addRow(panelInfo, gbc, row++, "Số CCCD:", valueLabel(nv.getSoCCCD()));
        addRow(panelInfo, gbc, row++, "Số điện thoại:", valueLabel(nv.getSoDienThoai()));
        addRow(panelInfo, gbc, row++, "Email:", valueLabel(nv.getEmail()));

        txtGioMoCa = new JTextField();
        txtGioMoCa.setEditable(false);
        styleTextField(txtGioMoCa);
        addRow(panelInfo, gbc, row++, "Giờ mở ca:", txtGioMoCa);

        txtTienDauCa = new JTextField();
        styleTextField(txtTienDauCa);
        addRow(panelInfo, gbc, row++, "Tiền mặt đầu ca (VNĐ):", txtTienDauCa);

        txtGhiChu = new JTextArea(4, 20);
        txtGhiChu.setFont(TEXT_FONT);
        txtGhiChu.setLineWrap(true);
        txtGhiChu.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(txtGhiChu);
        scroll.setBorder(new LineBorder(CARD_BORDER));
        addRow(panelInfo, gbc, row++, "Ghi chú:", scroll);

        // ===== KEY: Enter ở Tiền → Ghi chú
        txtTienDauCa.getInputMap().put(
                KeyStroke.getKeyStroke("ENTER"),
                "FOCUS_GHICHU"
        );
        txtTienDauCa.getActionMap().put(
                "FOCUS_GHICHU",
                new AbstractAction() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        txtGhiChu.requestFocusInWindow();
                    }
                }
        );

        // ===== KEY: Enter trong ghi chú → xuống dòng
        txtGhiChu.getInputMap().put(
                KeyStroke.getKeyStroke("ENTER"),
                "GHICHU_ENTER"
        );

        txtGhiChu.getActionMap().put(
                "GHICHU_ENTER",
                new AbstractAction() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        String text = txtGhiChu.getText().trim();

                        // ✅ Ghi chú rỗng → xác nhận luôn
                        if (text.isEmpty()) {
                            handleXacNhan();
                        } else {
                            // ✅ Có nội dung → xuống dòng
                            txtGhiChu.append("\n");
                        }
                    }
                }
        );

        panelCenter.add(panelInfo, BorderLayout.CENTER);

        // ===== TỔNG QUAN =====
        JPanel panelSummary = createCardPanel("Tổng quan trong ngày");
        panelSummary.setLayout(new GridBagLayout());

        GridBagConstraints gbc2 = new GridBagConstraints();
        gbc2.insets = new Insets(4, 10, 4, 10);
        gbc2.anchor = GridBagConstraints.WEST;
        gbc2.fill = GridBagConstraints.HORIZONTAL;

        lblDoanhThuHomNay = valueLabel("");
        lblSoVeHomNay = valueLabel("");
        lblTienMatHienCo = valueLabel("");

        int r = 0;
        addRow(panelSummary, gbc2, r++, "Doanh thu đã bán:", lblDoanhThuHomNay);
        addRow(panelSummary, gbc2, r++, "Số vé đã bán:", lblSoVeHomNay);
        addRow(panelSummary, gbc2, r++, "Tiền mặt hiện có:", lblTienMatHienCo);

        panelCenter.add(panelSummary, BorderLayout.SOUTH);

        JButton btnXacNhan = new JButton("Xác nhận");
        stylePrimaryButton(btnXacNhan);
        btnXacNhan.addActionListener(e -> handleXacNhan());

        JPanel footer = new JPanel();
        footer.setOpaque(false);
        footer.add(btnXacNhan);
        add(footer, BorderLayout.SOUTH);
    }

    // ================= KEY GLOBAL =================

    private void initKeyBindings() {
        JRootPane root = getRootPane();

        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("ENTER"), "CONFIRM");

        root.getActionMap().put("CONFIRM", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
            	handleXacNhan();

            }
        });
    }

    // ================= LOGIC =================

    private void loadDefaultValues() {
        txtGioMoCa.setText(
                LocalDateTime.now()
                        .format(DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy"))
        );
    }

    private void handleXacNhan() {
        String str = txtTienDauCa.getText().trim();
        if (str.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng nhập tiền đầu ca!",
                    "Thiếu thông tin",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        double tien;
        try {
            tien = Double.parseDouble(str.replace(",", ""));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Tiền đầu ca không hợp lệ!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this,
                "MỞ CA THÀNH CÔNG!\n"
                        + "Nhân viên: " + nv.getHoTen() + "\n"
                        + "Giờ mở ca: " + txtGioMoCa.getText() + "\n"
                        + String.format("Tiền đầu ca: %,.0f VNĐ", tien),
                "Thông báo",
                JOptionPane.INFORMATION_MESSAGE);

        dispose();
    }

    // ================= HELPER =================

    private JPanel createCardPanel(String title) {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(new CompoundBorder(
                new TitledBorder(new LineBorder(CARD_BORDER), title,
                        TitledBorder.LEFT, TitledBorder.TOP,
                        new Font("Segoe UI", Font.BOLD, 14), PRIMARY),
                BorderFactory.createEmptyBorder(16, 15, 15, 15)
        ));
        return panel;
    }

    private JLabel valueLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(TEXT_FONT);
        return lbl;
    }

    private void styleTextField(JTextField txt) {
        txt.setFont(TEXT_FONT);
        txt.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(CARD_BORDER),
                BorderFactory.createEmptyBorder(3, 6, 3, 6)
        ));
        txt.setPreferredSize(new Dimension(260, 26));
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

    private void addRow(JPanel panel, GridBagConstraints gbc, int row,
                        String label, JComponent comp) {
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
}
