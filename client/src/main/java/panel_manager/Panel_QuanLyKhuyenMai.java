package panel_manager;

import dao.Dao_KhuyenMai;
import dto.KhuyenMai;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import com.toedter.calendar.JDateChooser;

import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.stream.Collectors;

public class Panel_QuanLyKhuyenMai extends JPanel {

    // ===================== THEME =====================
    private static final Color PRIMARY = new Color(30, 144, 255);
    private static final Color PRIMARY_DARK = new Color(24, 120, 210);
    private static final Color PRIMARY_LIGHT = new Color(230, 245, 255);

    private static final Color BG = new Color(245, 247, 250);
    private static final Color CARD = Color.WHITE;
    private static final Color BORDER = new Color(220, 230, 245);
    private static final Color GRID = new Color(220, 230, 245);
    private static final Color TEXT = new Color(40, 40, 40);
    private static final Color MUTED = new Color(108, 117, 125);

    private static final Color SUCCESS = new Color(46, 204, 113);
    private static final Color WARNING = new Color(241, 196, 15);
    private static final Color DANGER  = new Color(231, 76, 60);

    // ===================== FIELDS =====================
    private JTable tableKM;
    private DefaultTableModel modelKM;

    private JComboBox<String> cbTrangThai;
    private JLabel lblSoBanGhi;
    private JTextField txtSearch;

    private final Dao_KhuyenMai dao = new Dao_KhuyenMai();
    private List<KhuyenMai> danhSachKM;

    // ===================== CONSTRUCTOR =====================
    public Panel_QuanLyKhuyenMai() {
        initComponents();
        loadData();
    }

    // ===================== INIT UI =====================
    private void initComponents() {
        setLayout(new BorderLayout(12, 12));
        setBackground(BG);
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // ===== LEFT FILTER PANEL =====
        JPanel pLeft = new JPanel(new GridBagLayout());
        pLeft.setPreferredSize(new Dimension(320, 0));
        pLeft.setBackground(new Color(250, 253, 255));
        pLeft.setBorder(new CompoundBorder(
                new LineBorder(new Color(210, 225, 245), 2, true),
                new EmptyBorder(16, 16, 16, 16)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 6, 8, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        JLabel lblSearch = new JLabel("Tìm kiếm khuyến mãi");
        lblSearch.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 15));
        lblSearch.setForeground(TEXT);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 3;
        pLeft.add(lblSearch, gbc);

        txtSearch = new RoundedTextField(20);
        txtSearch.setToolTipText("Nhập mã hoặc tên chương trình (vd: KM001 / Giảm 10%)");
        gbc.gridy = 1; gbc.gridwidth = 1; gbc.gridx = 0; gbc.weightx = 0.7;
        pLeft.add(txtSearch, gbc);

        JButton btnSearch = createButton("Tìm", PRIMARY);
        gbc.gridx = 1; gbc.weightx = 0.15;
        pLeft.add(btnSearch, gbc);

        JButton btnRefresh = createButton("Làm mới", MUTED);
        gbc.gridx = 2; gbc.weightx = 0.15;
        pLeft.add(btnRefresh, gbc);

        JLabel lblTrangThai = new JLabel("Trạng thái");
        lblTrangThai.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTrangThai.setForeground(TEXT);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 3;
        pLeft.add(lblTrangThai, gbc);

        cbTrangThai = new JComboBox<>(new String[]{"Tất cả", "Kích hoạt", "Ngừng kích hoạt"});
        cbTrangThai.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        gbc.gridy = 3;
        pLeft.add(cbTrangThai, gbc);

        lblSoBanGhi = new JLabel("Số bản ghi: 0");
        lblSoBanGhi.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblSoBanGhi.setForeground(new Color(120, 120, 120));
        gbc.gridy = 4;
        pLeft.add(lblSoBanGhi, gbc);

        // EVENTS FILTER
        cbTrangThai.addActionListener(e -> filterData());
        btnSearch.addActionListener(e -> filterData());
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            cbTrangThai.setSelectedIndex(0);
            loadData();
        });
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { filterData(); }
        });

        // ===== CENTER PANEL =====
        JPanel pCenter = new JPanel(new BorderLayout(10, 10));
        pCenter.setBackground(CARD);
        pCenter.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(12, 12, 12, 12)
        ));

        JPanel pTop = new JPanel(new BorderLayout());
        pTop.setOpaque(false);

        JLabel lblTitle = new JLabel("Danh Sách Khuyến Mãi");
        lblTitle.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 18));
        lblTitle.setForeground(PRIMARY);

        JButton btnAdd = createButton("Thêm mới", PRIMARY);
        btnAdd.setPreferredSize(new Dimension(160, 40));

        pTop.add(lblTitle, BorderLayout.WEST);
        pTop.add(btnAdd, BorderLayout.EAST);

        // ===== TABLE (BỎ LOẠI KM) =====
        String[] cols = {"Mã KM", "Tên chương trình", "Ngày bắt đầu", "Ngày kết thúc", "Mức KM", "Trạng thái"};
        modelKM = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        tableKM = new JTable(modelKM);
        tableKM.setRowHeight(32);
        tableKM.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tableKM.setForeground(TEXT);

        styleTable(tableKM);

        JScrollPane scroll = new JScrollPane(tableKM);
        scroll.setBorder(new LineBorder(BORDER, 1, true));
        scroll.getViewport().setBackground(Color.WHITE);

        // Double click to open detail
        tableKM.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = tableKM.getSelectedRow();
                    if (row >= 0) showDetailFormByMaKM(row);
                }
            }
        });

        pCenter.add(pTop, BorderLayout.NORTH);
        pCenter.add(scroll, BorderLayout.CENTER);

        add(pLeft, BorderLayout.WEST);
        add(pCenter, BorderLayout.CENTER);

        btnAdd.addActionListener(e -> openAddForm());
    }

    // ===================== LOAD DATA (6 CỘT) =====================
    private void loadData() {
        modelKM.setRowCount(0);
        danhSachKM = dao.getAll();

        if (danhSachKM == null) {
            lblSoBanGhi.setText("Số bản ghi: 0");
            return;
        }

        for (KhuyenMai km : danhSachKM) {
            modelKM.addRow(new Object[]{
                    km.getMaKM(),
                    km.getMoTa(),                 // "Tên chương trình" đang dùng MoTa của bạn
                    km.getNgayApDungStr(),
                    km.getNgayKetThucStr(),
                    String.format("%.1f%%", km.getMucKM() * 100),
                    km.isTrangThai() ? "Kích hoạt" : "Ngừng kích hoạt"
            });
        }

        lblSoBanGhi.setText("Số bản ghi: " + danhSachKM.size());
    }

    // ===================== FILTER (BỎ LOẠI KM) =====================
    private void filterData() {
        if (danhSachKM == null) return;

        String keyword = txtSearch.getText().toLowerCase().trim();
        String tt = cbTrangThai.getSelectedItem().toString();

        List<KhuyenMai> filtered = danhSachKM.stream()
                .filter(km -> (km.getMoTa() != null && km.getMoTa().toLowerCase().contains(keyword))
                        || (km.getMaKM() != null && km.getMaKM().toLowerCase().contains(keyword)))
                .filter(km -> tt.equals("Tất cả")
                        || (tt.equals("Kích hoạt") && km.isTrangThai())
                        || (tt.equals("Ngừng kích hoạt") && !km.isTrangThai()))
                .collect(Collectors.toList());

        modelKM.setRowCount(0);
        for (KhuyenMai km : filtered) {
            modelKM.addRow(new Object[]{
                    km.getMaKM(),
                    km.getMoTa(),
                    km.getNgayApDungStr(),
                    km.getNgayKetThucStr(),
                    String.format("%.1f%%", km.getMucKM() * 100),
                    km.isTrangThai() ? "Kích hoạt" : "Ngừng kích hoạt"
            });
        }
        lblSoBanGhi.setText("Số bản ghi: " + filtered.size());
    }

    // ===================== ADD FORM (BỎ LOẠI KM) =====================
    private void openAddForm() {
        JDialog d = createFormDialog("Thêm khuyến mãi mới");

        PlaceholderTextField txtMa = new PlaceholderTextField(22, "Tự sinh (vd: KM001)");
        txtMa.setText(taoMaKhuyenMaiTuDong());
        txtMa.setEditable(false);

        PlaceholderTextField txtTen = new PlaceholderTextField(22, "Ví dụ: Giảm 10% cuối tuần");

        JDateChooser dateNgayBD = new JDateChooser();
        dateNgayBD.setDateFormatString("dd/MM/yyyy");

        JDateChooser dateNgayKT = new JDateChooser();
        dateNgayKT.setDateFormatString("dd/MM/yyyy");

        PlaceholderTextField txtMuc = new PlaceholderTextField(22, "0–1 (vd: 0.1 hoặc 0,1)");
        txtMuc.setText("0.1");

        JCheckBox chkTrangThai = new JCheckBox("Kích hoạt", true);
        chkTrangThai.setBackground(Color.WHITE);

        JLabel errTen = errorLabel();
        JLabel errBD = errorLabel();
        JLabel errKT = errorLabel();
        JLabel errMuc = errorLabel();

        JPanel pFields = new JPanel();
        pFields.setLayout(new BoxLayout(pFields, BoxLayout.Y_AXIS));
        pFields.setBackground(Color.WHITE);

        addFormField(pFields, "Mã khuyến mãi:", txtMa, null);
        addFormField(pFields, "Tên chương trình:", txtTen, errTen);
        addFormField(pFields, "Ngày bắt đầu:", dateNgayBD, errBD);
        addFormField(pFields, "Ngày kết thúc:", dateNgayKT, errKT);

        JPanel mucPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        mucPanel.setOpaque(false);
        mucPanel.add(txtMuc);
        JButton btnDec10 = smallButton("-10%");
        JButton btnInc10 = smallButton("+10%");
        mucPanel.add(btnDec10);
        mucPanel.add(btnInc10);
        addFormField(pFields, "Mức KM (0-1):", mucPanel, errMuc);

        addFormField(pFields, "Trạng thái:", chkTrangThai, null);

        JButton btnSave = createButton("Lưu", SUCCESS);
        JButton btnCancel = createButton("Hủy", MUTED);

        JPanel pBtn = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        pBtn.setBackground(Color.WHITE);
        pBtn.add(btnSave);
        pBtn.add(btnCancel);

        d.add(pFields, BorderLayout.CENTER);
        d.add(pBtn, BorderLayout.SOUTH);

        btnCancel.addActionListener(e -> d.dispose());
        btnDec10.addActionListener(e -> adjustMucKM(txtMuc, -0.1f, errMuc));
        btnInc10.addActionListener(e -> adjustMucKM(txtMuc, 0.1f, errMuc));

        btnSave.addActionListener(e -> {
            try {
                String ten = txtTen.getText().trim();
                if (ten.isEmpty()) { errTen.setText("Tên chương trình không được để trống"); return; }
                else errTen.setText(" ");

                if (dateNgayBD.getDate() == null) { errBD.setText("Vui lòng chọn ngày bắt đầu"); return; }
                else errBD.setText(" ");

                if (dateNgayKT.getDate() == null) { errKT.setText("Vui lòng chọn ngày kết thúc"); return; }
                else errKT.setText(" ");

                LocalDate ngayBD = dateNgayBD.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                LocalDate ngayKT = dateNgayKT.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                if (ngayKT.isBefore(ngayBD)) { errKT.setText("Ngày kết thúc phải sau hoặc bằng ngày bắt đầu"); return; }

                float muc = parseMucKM(txtMuc.getText(), errMuc);
                if (Float.isNaN(muc)) return;

                // BỎ LOẠI KM -> truyền null / "" tùy constructor của bạn
                KhuyenMai km = new KhuyenMai(
                        txtMa.getText(),
                        ten,         // MoTa bạn đang dùng như tên chương trình
                        null,        // LoaiKM bỏ (nếu constructor bắt buộc, đổi thành "")
                        ngayBD,
                        ngayKT,
                        muc,
                        chkTrangThai.isSelected()
                );

                if (dao.insert(km)) {
                    JOptionPane.showMessageDialog(d, "Thêm khuyến mãi thành công!");
                    loadData();
                    d.dispose();
                } else {
                    JOptionPane.showMessageDialog(d, "Lỗi khi thêm khuyến mãi!");
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(d, "Vui lòng nhập thông tin hợp lệ!");
            }
        });

        d.setVisible(true);
    }

    // ===================== DETAIL FORM (BỎ LOẠI KM) =====================
    private void showDetailFormByMaKM(int rowInTable) {
        // vì filter làm thay đổi thứ tự, lấy theo MaKM cho chắc
        String maKM = String.valueOf(modelKM.getValueAt(rowInTable, 0));
        KhuyenMai km = (danhSachKM == null) ? null :
                danhSachKM.stream().filter(x -> x.getMaKM().equalsIgnoreCase(maKM)).findFirst().orElse(null);

        if (km == null) return;

        JDialog d = createFormDialog("Chi tiết khuyến mãi");

        PlaceholderTextField txtMa = new PlaceholderTextField(22, "");
        txtMa.setText(km.getMaKM());
        txtMa.setEditable(false);

        PlaceholderTextField txtTen = new PlaceholderTextField(22, "");
        txtTen.setText(km.getMoTa());
        txtTen.setEditable(false);

        JDateChooser dateBD = new JDateChooser(java.sql.Date.valueOf(km.getNgayApDung()));
        dateBD.setDateFormatString("dd/MM/yyyy");
        dateBD.setEnabled(false);

        JDateChooser dateKT = new JDateChooser(java.sql.Date.valueOf(km.getNgayKetThuc()));
        dateKT.setDateFormatString("dd/MM/yyyy");
        dateKT.setEnabled(false);

        PlaceholderTextField txtMuc = new PlaceholderTextField(22, "0–1");
        txtMuc.setText(String.valueOf(km.getMucKM()));
        txtMuc.setEditable(false);

        JCheckBox chkTrangThai = new JCheckBox("Kích hoạt", km.isTrangThai());
        chkTrangThai.setBackground(Color.WHITE);
        chkTrangThai.setEnabled(false);

        JLabel errMuc = errorLabel();

        JPanel pFields = new JPanel();
        pFields.setLayout(new BoxLayout(pFields, BoxLayout.Y_AXIS));
        pFields.setBackground(Color.WHITE);

        addFormField(pFields, "Mã khuyến mãi:", txtMa, null);
        addFormField(pFields, "Tên chương trình:", txtTen, null);
        addFormField(pFields, "Ngày bắt đầu:", dateBD, null);
        addFormField(pFields, "Ngày kết thúc:", dateKT, null);

        JPanel mucPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        mucPanel.setOpaque(false);
        mucPanel.add(txtMuc);
        JButton btnDec10 = smallButton("-10%");
        JButton btnInc10 = smallButton("+10%");
        mucPanel.add(btnDec10);
        mucPanel.add(btnInc10);
        addFormField(pFields, "Mức KM:", mucPanel, errMuc);

        addFormField(pFields, "Trạng thái:", chkTrangThai, null);

        JButton btnUpdateOrSave = createButton("Cập nhật", WARNING);
        JButton btnDelete = createButton("Xóa", DANGER);
        JButton btnClose = createButton("Đóng", MUTED);

        JPanel pBtn = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        pBtn.setBackground(Color.WHITE);
        pBtn.add(btnUpdateOrSave);
        pBtn.add(btnDelete);
        pBtn.add(btnClose);

        d.add(pFields, BorderLayout.CENTER);
        d.add(pBtn, BorderLayout.SOUTH);

        btnDec10.setEnabled(false);
        btnInc10.setEnabled(false);

        btnDec10.addActionListener(e -> adjustMucKM(txtMuc, -0.1f, errMuc));
        btnInc10.addActionListener(e -> adjustMucKM(txtMuc, 0.1f, errMuc));

        btnUpdateOrSave.addActionListener(e -> {
            if ("Cập nhật".equals(btnUpdateOrSave.getText())) {
                txtTen.setEditable(true);
                txtMuc.setEditable(true);
                chkTrangThai.setEnabled(true);
                dateBD.setEnabled(true);
                dateKT.setEnabled(true);
                btnDec10.setEnabled(true);
                btnInc10.setEnabled(true);
                btnUpdateOrSave.setText("Lưu");
            } else {
                try {
                    String ten = txtTen.getText().trim();
                    if (ten.isEmpty()) {
                        JOptionPane.showMessageDialog(d, "Tên chương trình không được để trống!");
                        return;
                    }
                    if (dateBD.getDate() == null || dateKT.getDate() == null) {
                        JOptionPane.showMessageDialog(d, "Vui lòng chọn đầy đủ ngày!");
                        return;
                    }

                    LocalDate ngayBD = dateBD.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                    LocalDate ngayKT = dateKT.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                    if (ngayKT.isBefore(ngayBD)) {
                        JOptionPane.showMessageDialog(d, "Ngày kết thúc phải sau hoặc bằng ngày bắt đầu!");
                        return;
                    }

                    float muc = parseMucKM(txtMuc.getText(), errMuc);
                    if (Float.isNaN(muc)) return;

                    km.setMoTa(ten);
                    km.setNgayApDung(ngayBD);
                    km.setNgayKetThuc(ngayKT);
                    km.setMucKM(muc);
                    km.setTrangThai(chkTrangThai.isSelected());

                    // BỎ LoạiKM: nếu entity có setLoaiKM thì KHÔNG gọi nữa

                    if (dao.update(km)) {
                        JOptionPane.showMessageDialog(d, "Cập nhật thành công!");
                        loadData();
                        d.dispose();
                    } else {
                        JOptionPane.showMessageDialog(d, "Lỗi khi cập nhật!");
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(d, "Vui lòng nhập thông tin hợp lệ!");
                }
            }
        });

        btnClose.addActionListener(e -> d.dispose());

        btnDelete.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                    d,
                    "Bạn có chắc chắn muốn xóa khuyến mãi này không?",
                    "Xác nhận",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );
            if (confirm == JOptionPane.YES_OPTION && dao.delete(km.getMaKM())) {
                JOptionPane.showMessageDialog(d, "Đã xóa khuyến mãi!");
                loadData();
                d.dispose();
            }
        });

        d.setVisible(true);
    }

    // ===================== TABLE STYLE =====================
    private void styleTable(JTable table) {
        // header
        JTableHeader header = table.getTableHeader();
        header.setOpaque(true);
        header.setBackground(new Color(30, 144, 255)); // 💙 XANH NƯỚC
        header.setForeground(Color.black);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 32));

        // grid + spacing
        table.setShowGrid(true);
        table.setGridColor(GRID);
        table.setIntercellSpacing(new Dimension(10, 6));
        table.getColumnModel().setColumnMargin(12);

        // selection
        table.setSelectionBackground(PRIMARY_LIGHT);
        table.setSelectionForeground(TEXT);

        // zebra + padding renderer
        DefaultTableCellRenderer zebra = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                c.setBorder(new EmptyBorder(0, 10, 0, 10)); // padding
                c.setForeground(TEXT);

                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(245, 248, 255));
                } else {
                    c.setBackground(PRIMARY_LIGHT);
                }

                // căn giữa 1 số cột cho dễ nhìn
                if (col == 0 || col == 2 || col == 3 || col == 4 || col == 5) {
                    c.setHorizontalAlignment(SwingConstants.CENTER);
                } else {
                    c.setHorizontalAlignment(SwingConstants.LEFT);
                }
                return c;
            }
        };
        table.setDefaultRenderer(Object.class, zebra);

        // set width gợi ý
        table.getColumnModel().getColumn(0).setPreferredWidth(90);   // Mã KM
        table.getColumnModel().getColumn(1).setPreferredWidth(420);  // Tên chương trình
        table.getColumnModel().getColumn(2).setPreferredWidth(120);  // Ngày bắt đầu
        table.getColumnModel().getColumn(3).setPreferredWidth(120);  // Ngày kết thúc
        table.getColumnModel().getColumn(4).setPreferredWidth(90);   // Mức KM
        table.getColumnModel().getColumn(5).setPreferredWidth(130);  // Trạng thái
    }

    // ===================== HELPERS =====================

    private String taoMaKhuyenMaiTuDong() {
        try {
            List<KhuyenMai> list = dao.getAll();
            String maMax = list.stream()
                .map(KhuyenMai::getMaKM)
                .filter(m -> m != null && m.startsWith("KM"))
                .max(java.util.Comparator.naturalOrder())
                .orElse(null);
            if (maMax != null) {
                int so = Integer.parseInt(maMax.substring(2)) + 1;
                return String.format("KM%03d", so);
            }
        } catch (Exception e) {
            System.err.println("Không thể sinh mã KM tự động: " + e.getMessage());
        }
        return "KM001";
    }

    private void adjustMucKM(JTextField tf, float delta, JLabel err) {
        try {
            String raw = tf.getText().trim().replace(",", ".");
            float v = Float.parseFloat(raw);
            v = Math.max(0f, Math.min(1f, v + delta));
            tf.setText(String.format("%.1f", v));
            err.setText(" ");
        } catch (Exception ex) {
            tf.setText("0.0");
            err.setText("Mức KM phải là số (vd: 0.1 hoặc 0,1)");
        }
    }

    private float parseMucKM(String raw, JLabel err) {
        try {
            String cleaned = raw.trim().replace(",", ".");
            float v = Float.parseFloat(cleaned);
            if (v < 0f || v > 1f) {
                err.setText("Mức KM phải trong khoảng 0–1");
                return Float.NaN;
            }
            err.setText(" ");
            return v;
        } catch (Exception ex) {
            err.setText("Mức KM phải là số (vd: 0.1 hoặc 0,1)");
            return Float.NaN;
        }
    }

    private JButton createButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBorder(new LineBorder(bg.darker(), 1, true));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(120, 34));
        b.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { b.setBackground(bg == MUTED ? new Color(90, 98, 105) : bg.darker()); }
            @Override public void mouseExited(MouseEvent e) { b.setBackground(bg); }
        });
        return b;
    }

    private JButton smallButton(String text) {
        JButton b = new JButton(text);
        b.setMargin(new Insets(4, 8, 4, 8));
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setBackground(new Color(245, 245, 245));
        b.setBorder(new LineBorder(new Color(210, 210, 210), 1, true));
        return b;
    }

    private JLabel errorLabel() {
        JLabel lbl = new JLabel(" ");
        lbl.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lbl.setForeground(new Color(200, 0, 0));
        return lbl;
    }

    private void addFormField(JPanel parent, String label, JComponent field, JLabel err) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(new CompoundBorder(
                new EmptyBorder(10, 18, 8, 18),
                new MatteBorder(0, 0, 1, 0, new Color(235, 235, 235))
        ));

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(TEXT);

        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        p.add(lbl);
        p.add(Box.createVerticalStrut(4));
        p.add(field);

        if (err != null) {
            p.add(Box.createVerticalStrut(3));
            p.add(err);
        }

        parent.add(p);
    }

    private JDialog createFormDialog(String title) {
        JDialog d = new JDialog((Frame) null, title, true);
        d.getContentPane().setLayout(new BorderLayout());
        d.setSize(540, 640);
        d.setLocationRelativeTo(null);
        d.getContentPane().setBackground(Color.WHITE);
        d.getRootPane().setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 2));
        return d;
    }

    // ===================== INNER CLASSES =====================
    static class RoundedTextField extends JTextField {
        public RoundedTextField(int columns) {
            super(columns);
            setBorder(new CompoundBorder(
                    new LineBorder(new Color(200, 200, 200), 1, true),
                    new EmptyBorder(8, 12, 8, 12)
            ));
            setBackground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.PLAIN, 13));
        }
    }

    static class PlaceholderTextField extends JTextField {
        private final String placeholder;

        public PlaceholderTextField(int columns, String placeholder) {
            super(columns);
            this.placeholder = placeholder;
            setFont(new Font("Segoe UI", Font.PLAIN, 13));
            setBorder(new CompoundBorder(
                    new LineBorder(new Color(200, 200, 200), 1, true),
                    new EmptyBorder(8, 12, 8, 12)
            ));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty() && !isFocusOwner()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(150, 150, 150));
                g2.drawString(placeholder,
                        getInsets().left + 2,
                        g.getFontMetrics().getMaxAscent() + getInsets().top + 2);
                g2.dispose();
            }
        }
    }
}
