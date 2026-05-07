package panel_employee;

import dao.Dao_KhachHang;
import entity.KhachHang;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class Panel_QuanLyKhachHang extends JPanel {

    private JTable table;
    private DefaultTableModel model;
    private Dao_KhachHang dao = new Dao_KhachHang();

    private JTextField txtMa, txtTen, txtCCCD, txtSDT, txtEmail;
    private JTextField txtTimCCCD;

    private JButton btnThem, btnSua, btnXoa, btnMoi;
    private JButton btnHienTatCa;

    public Panel_QuanLyKhachHang() {
        setLayout(new BorderLayout());
        initUI();
        loadData();
        txtMa.setText(dao.generateMaKH()); // sinh mã KH đầu tiên
    }

    // ============================
    //        UI
    // ============================
    private void initUI() {

        // ======= TOP SEARCH PANEL =======
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchPanel.setBorder(new TitledBorder("Tìm kiếm khách hàng"));

        txtTimCCCD = new JTextField("Nhập CCCD để tìm...", 20);
        txtTimCCCD.setForeground(Color.GRAY);

        txtTimCCCD.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (txtTimCCCD.getText().equals("Nhập CCCD để tìm...")) {
                    txtTimCCCD.setText("");
                    txtTimCCCD.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (txtTimCCCD.getText().isEmpty()) {
                    txtTimCCCD.setText("Nhập CCCD để tìm...");
                    txtTimCCCD.setForeground(Color.GRAY);
                }
            }
        });

        txtTimCCCD.addActionListener(e -> timKiemTheoCCCD());

        btnHienTatCa = new JButton("Làm mới");
        styleTopButton(btnHienTatCa, new Color(70, 130, 180));
        btnHienTatCa.addActionListener(e -> {
            loadData();
            txtTimCCCD.setText("Nhập CCCD để tìm...");
            txtTimCCCD.setForeground(Color.GRAY);
        });

        searchPanel.add(new JLabel("CCCD:"));
        searchPanel.add(txtTimCCCD);
        searchPanel.add(btnHienTatCa);

        add(searchPanel, BorderLayout.NORTH);

        // ======= LEFT: TABLE =======
        JPanel left = new JPanel(new BorderLayout());
        left.setBorder(new TitledBorder("Danh sách khách hàng"));

        String[] cols = {"Mã KH", "Tên KH", "CCCD", "SĐT", "Email"};
        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // khóa edit trực tiếp trên table
            }
        };
        table = new JTable(model);
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane spTable = new JScrollPane(table);
        left.add(spTable, BorderLayout.CENTER);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                loadFromTable();
            }
        });

        // ======= RIGHT: FORM + BUTTONS =======
        JPanel right = new JPanel(new GridBagLayout());
        right.setBorder(new TitledBorder("Chức năng"));
        right.setMinimumSize(new Dimension(380, 0)); // để splitpane không ép nhỏ quá

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        txtMa = new JTextField(20);
        txtTen = new JTextField(20);
        txtCCCD = new JTextField(20);
        txtSDT = new JTextField(20);
        txtEmail = new JTextField(20);

        // Mã KH readonly
        txtMa.setEditable(false);
        txtMa.setFocusable(false);
        txtMa.setBackground(new Color(245, 245, 245));
        txtMa.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        addField(right, gbc, 0, "Mã KH:", txtMa);
        addField(right, gbc, 1, "Tên KH:", txtTen);
        addField(right, gbc, 2, "Số CCCD:", txtCCCD);
        addField(right, gbc, 3, "Số điện thoại:", txtSDT);
        addField(right, gbc, 4, "Email:", txtEmail);

        // ENTER chuyển focus
        txtTen.addActionListener(e -> txtCCCD.requestFocus());
        txtCCCD.addActionListener(e -> txtSDT.requestFocus());
        txtSDT.addActionListener(e -> txtEmail.requestFocus());
        txtEmail.addActionListener(e -> btnThem.doClick());

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        btnThem = new JButton("Thêm");
        btnSua  = new JButton("Sửa");
        btnXoa  = new JButton("Xóa");
        btnMoi  = new JButton("Làm mới");

        styleActionButton(btnThem, new Color(46, 139, 87));
        styleActionButton(btnSua,  new Color(255, 140, 0));
        styleActionButton(btnXoa,  new Color(220, 53, 69));
        styleActionButton(btnMoi,  new Color(0, 123, 255));

        btnPanel.add(btnThem);
        btnPanel.add(btnSua);
        btnPanel.add(btnXoa);
        btnPanel.add(btnMoi);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.weighty = 1.0;
        gbc.anchor = GridBagConstraints.NORTH;
        right.add(btnPanel, gbc);

        // ======= SPLITPANE: LEFT TABLE | RIGHT FUNCTIONS =======
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        splitPane.setResizeWeight(0.70);      // 70% cho table
        splitPane.setDividerLocation(800);    // vị trí ban đầu (tùy màn hình)
        splitPane.setOneTouchExpandable(true);

        add(splitPane, BorderLayout.CENTER);

        // EVENTS
        btnThem.addActionListener(e -> themKH());
        btnSua.addActionListener(e -> suaKH());
        btnXoa.addActionListener(e -> xoaKH());
        btnMoi.addActionListener(e -> clearForm());
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int y, String label, JComponent comp) {
        gbc.gridx = 0;
        gbc.gridy = y;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(comp, gbc);
    }

    private void styleTopButton(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setPreferredSize(new Dimension(120, 38));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void styleActionButton(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setPreferredSize(new Dimension(110, 42));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    // ============================
    //       LOAD DATA
    // ============================
    private void loadData() {
        model.setRowCount(0);
        List<KhachHang> ds = dao.getAll();
        for (KhachHang kh : ds) {
            model.addRow(new Object[]{
                    kh.getMaKH(), kh.getTenKH(), kh.getSoCCCD(), kh.getSdt(), kh.getEmail()
            });
        }
    }

    // ============================
    //       LOAD FORM
    // ============================
    private void loadFromTable() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            txtMa.setText(String.valueOf(model.getValueAt(row, 0)));
            txtTen.setText(String.valueOf(model.getValueAt(row, 1)));
            txtCCCD.setText(String.valueOf(model.getValueAt(row, 2)));
            txtSDT.setText(String.valueOf(model.getValueAt(row, 3)));
            txtEmail.setText(String.valueOf(model.getValueAt(row, 4)));
        }
    }

    // ============================
    //       CLEAR FORM
    // ============================
    private void clearForm() {
        txtMa.setText(dao.generateMaKH());
        txtTen.setText("");
        txtCCCD.setText("");
        txtSDT.setText("");
        txtEmail.setText("");
        table.clearSelection();
        txtTen.requestFocus();
    }

    // ============================
    //     THÊM KHÁCH HÀNG
    // ============================
    private void themKH() {
        String ma = dao.generateMaKH();
        String ten = txtTen.getText().trim();
        String cccd = txtCCCD.getText().trim();
        String sdt = txtSDT.getText().trim();
        String email = txtEmail.getText().trim();

        if (ten.isEmpty() || cccd.isEmpty() || sdt.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không được để trống!");
            return;
        }

        KhachHang kh = new KhachHang(ma, ten, cccd, sdt, email);

        if (dao.insert(kh)) {
            JOptionPane.showMessageDialog(this, "Thêm khách hàng thành công!");
            loadData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Thêm thất bại!");
        }
    }

    // ============================
    //       SỬA KHÁCH HÀNG
    // ============================
    private void suaKH() {
        String ma = txtMa.getText().trim();
        if (ma.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Chọn khách hàng cần sửa!");
            return;
        }

        KhachHang kh = new KhachHang(
                ma,
                txtTen.getText().trim(),
                txtCCCD.getText().trim(),
                txtSDT.getText().trim(),
                txtEmail.getText().trim()
        );

        if (dao.update(kh)) {
            JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
            loadData();
        } else {
            JOptionPane.showMessageDialog(this, "Cập nhật thất bại!");
        }
    }

    // ============================
    //       XÓA KHÁCH HÀNG
    // ============================
    private void xoaKH() {
        String ma = txtMa.getText().trim();
        if (ma.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Chọn khách hàng để xóa!");
            return;
        }

        int op = JOptionPane.showConfirmDialog(this, "Xóa khách hàng này?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (op == JOptionPane.YES_OPTION) {
            if (dao.delete(ma)) {
                JOptionPane.showMessageDialog(this, "Xóa thành công!");
                loadData();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Không thể xóa!");
            }
        }
    }

    // ============================
    //    TÌM KIẾM THEO CCCD
    // ============================
    private void timKiemTheoCCCD() {
        String cccd = txtTimCCCD.getText().trim();

        if (cccd.isEmpty() || cccd.equals("Nhập CCCD để tìm...")) {
            loadData();
            return;
        }

        List<KhachHang> list = dao.findByCCCD(cccd);
        model.setRowCount(0);

        if (list.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy khách hàng!");
            return;
        }

        for (KhachHang kh : list) {
            model.addRow(new Object[]{
                    kh.getMaKH(), kh.getTenKH(), kh.getSoCCCD(), kh.getSdt(), kh.getEmail()
            });
        }
    }
}
