package dialog;

import dao.Dao_ThongKeCa;
import dao.Dao_ThongKeCa.ThongKeNgayNhanVien;
import entity.NhanVien;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Dialog_MoCaQuanLy extends JDialog {

    private final NhanVien nv; // quản lý thực chất cũng là nhân viên
    private JTextField txtGioMoCa;

    // Tổng quan
    private JLabel lblDoanhThuHomNay;
    private JLabel lblSoVeHomNay;
    private JLabel lblTienMatHienCo;

    // Style
    private final Color PRIMARY = new Color(30, 144, 255);
    private final Color BG_MAIN = new Color(245, 248, 255);
    private final Color CARD_BORDER = new Color(210, 220, 240);
    private final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private final Font TEXT_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    private static final SimpleDateFormat SDF_DATE = new SimpleDateFormat("dd/MM/yyyy");

    public Dialog_MoCaQuanLy(Frame owner, NhanVien nv) {
        super(owner, "Mở ca quản lý", true);
        this.nv = nv;

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);

        initUI();
        loadDefaultValues();
        loadThongKe();
        initKeyBindings();
        setSize(950, 650);
        setLocationRelativeTo(owner);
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

        // ==============================
        // 1. THÔNG TIN QUẢN LÝ
        // ==============================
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

        String ngayVL = nv.getNgayVaoLam() != null ? SDF_DATE.format(nv.getNgayVaoLam()) : "";
        addRow(panelInfo, gbc, row++, "Ngày vào làm:", valueLabel(ngayVL));

        addRow(panelInfo, gbc, row++, "Số CCCD:", valueLabel(nv.getSoCCCD()));
        addRow(panelInfo, gbc, row++, "Số điện thoại:", valueLabel(nv.getSoDienThoai()));
        addRow(panelInfo, gbc, row++, "Email:", valueLabel(nv.getEmail()));

        txtGioMoCa = new JTextField();
        txtGioMoCa.setEditable(false);
        styleTextField(txtGioMoCa);
        addRow(panelInfo, gbc, row++, "Giờ mở ca:", txtGioMoCa);

        panelCenter.add(panelInfo, BorderLayout.CENTER);

        // ==============================
        // 2. TỔNG QUAN HÔM NAY
        // ==============================
        JPanel panelSummary = createCardPanel("Tổng quan trong ngày (hôm nay)");
        panelSummary.setLayout(new GridBagLayout());
        GridBagConstraints gbc2 = new GridBagConstraints();
        gbc2.insets = new Insets(4, 10, 4, 10);
        gbc2.anchor = GridBagConstraints.WEST;

        lblDoanhThuHomNay = valueLabel("");
        lblSoVeHomNay = valueLabel("");
        lblTienMatHienCo = valueLabel("");

        int r2 = 0;
        addRow(panelSummary, gbc2, r2++, "Doanh thu đã bán:", lblDoanhThuHomNay);
        addRow(panelSummary, gbc2, r2++, "Số vé đã bán:", lblSoVeHomNay);
        addRow(panelSummary, gbc2, r2++, "Tiền mặt hiện có:", lblTienMatHienCo);

        panelCenter.add(panelSummary, BorderLayout.SOUTH);

        // ==============================
        // BUTTON XÁC NHẬN
        // ==============================
        JPanel panelButtons = new JPanel();
        panelButtons.setOpaque(false);

        JButton btnXacNhan = new JButton("Xác nhận");
        stylePrimaryButton(btnXacNhan);

        btnXacNhan.addActionListener(e -> handleXacNhan());

        panelButtons.add(btnXacNhan);
        add(panelButtons, BorderLayout.SOUTH);
    }

    private JPanel createCardPanel(String title) {
        JPanel panel = new JPanel();
        panel.setOpaque(true);
        panel.setBackground(Color.WHITE);

        TitledBorder titled = new TitledBorder(
                new LineBorder(CARD_BORDER, 1), title, TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14), PRIMARY
        );

        panel.setBorder(new CompoundBorder(titled,
                BorderFactory.createEmptyBorder(16, 15, 15, 15)));

        return panel;
    }

    private JLabel valueLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(TEXT_FONT);
        return lbl;
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent comp) {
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

    private void styleTextField(JTextField txt) {
        txt.setFont(TEXT_FONT);
        txt.setBorder(new LineBorder(CARD_BORDER));
        txt.setPreferredSize(new Dimension(260, 26));
    }

    private void stylePrimaryButton(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setBackground(PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 22, 8, 22));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void loadDefaultValues() {
        txtGioMoCa.setText(LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy")));
    }

    private void loadThongKe() {
        Dao_ThongKeCa dao = new Dao_ThongKeCa();
        ThongKeNgayNhanVien kq = dao.getTongDoanhThuHomNay(LocalDate.now());

        lblDoanhThuHomNay.setText(String.format("%,.0f VNĐ", kq.getDoanhThu()));
        lblSoVeHomNay.setText(kq.getSoVe() + " vé");
        lblTienMatHienCo.setText(String.format("%,.0f VNĐ", kq.getDoanhThu()));
    }
    public void setThongTinTongQuanNgay(double doanhThu, int soVe, double tienMat) {
        lblDoanhThuHomNay.setText(String.format("%,.0f VNĐ", doanhThu));
        lblSoVeHomNay.setText(soVe + " vé");
        lblTienMatHienCo.setText(String.format("%,.0f VNĐ", doanhThu));
    }
    private void initKeyBindings() {
        JRootPane root = getRootPane();

        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("ENTER"), "CONFIRM_MO_CA");

        root.getActionMap().put("CONFIRM_MO_CA", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                handleXacNhan();
            }
        });
    }

    private void handleXacNhan() {
        JOptionPane.showMessageDialog(
                this,
                "MỞ CA THÀNH CÔNG!\n"
                + "Quản lý: " + nv.getHoTen() + "\n"
                + "Giờ mở ca: " + txtGioMoCa.getText() + "\n"
                + "Chúc " + nv.getHoTen() + " một ngày làm việc vui vẻ!",
                "Thông báo",
                JOptionPane.INFORMATION_MESSAGE
        );

        dispose();
    }
}
