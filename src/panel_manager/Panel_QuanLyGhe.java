package panel_manager;

import dao.Dao_GiaChoNgoi;
import entity.ChoNgoi;
import panel_menu.Panel_MainForm;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.stream.Collectors;

public class Panel_QuanLyGhe extends JPanel {

    private Panel_MainForm main;

    private JTable tableCho;
    private DefaultTableModel modelCho;

    private JTextField txtSearch, txtGia;
    private JComboBox<String> cbLoaiToa, cbTrangThai;

    private Dao_GiaChoNgoi dao = new Dao_GiaChoNgoi();
    private List<ChoNgoi> danhSachCho;

    public Panel_QuanLyGhe(Panel_MainForm main) {
        this.main = main;

        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // ---------------------------------------------------------
        // GỘP NAV + FORM VÀO 1 PANEL TOP
        // ---------------------------------------------------------
        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBackground(Color.WHITE);

        top.add(createNavigation());
        top.add(createTopPanel());

        add(top, BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);

        loadData();
    }

    // ====================================================================
    // 🔵 THANH ĐIỀU HƯỚNG (Navigation Bar)
    // ====================================================================
 // ==========================================================
 // NAVIGATION - giống Panel_QuanLyTau
 // ==========================================================
 private JPanel createNavigation() {
     JPanel nav = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
     nav.setBackground(Color.WHITE);

     JButton btnTau = navButton("Quản lý Tàu");
     JButton btnToa = navButton("Quản lý Toa");
     JButton btnGhe = navButton("Quản lý Ghế");

     // Navigation chuyển panel
     btnTau.addActionListener(e -> main.show(new Panel_QuanLyTau(main)));
     btnGhe.setBackground(new Color(52, 152, 219));  // đang ở TOA
     btnGhe.setForeground(Color.WHITE);
     btnToa.addActionListener(e -> main.show(new Panel_QuanLyToa(main)));

     nav.add(btnTau);
     nav.add(btnToa);
     nav.add(btnGhe);

     return nav;
 }

 private JButton navButton(String text) {
     JButton b = new JButton(text);
     b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
     b.setBackground(new Color(230, 230, 230));
     b.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
     b.setFocusPainted(false);
     return b;
 }


    // ====================================================================
    // TOP FORM
    // ====================================================================
    private JPanel createTopPanel() {

        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(0, 15, 10, 15));

        // ---------- FORM ROW ----------
        JPanel formRow = new JPanel(new GridLayout(1, 4, 15, 0));
        formRow.setBackground(Color.WHITE);

        txtSearch = new JTextField();
        txtGia = new JTextField();
        cbLoaiToa = new JComboBox<>(new String[]{"Tất cả", "GC", "GM", "GN4", "GN6", "TV"});
        cbTrangThai = new JComboBox<>(new String[]{"Tất cả", "Ghế trống", "Đã bán"});

        formRow.add(createFieldBox("Tìm kiếm:", txtSearch));
        formRow.add(createFieldBox("Loại toa:", cbLoaiToa));
        formRow.add(createFieldBox("Trạng thái:", cbTrangThai));
        formRow.add(createFieldBox("Giá mới:", txtGia));

        // ---------- BUTTON ROW ----------
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        btnRow.setBackground(Color.WHITE);

        JButton btnFilter = createBtn("Lọc", new Color(41, 128, 185));
        JButton btnUpdate = createBtn("Cập nhật giá", new Color(39, 174, 96));
        JButton btnBatch = createBtn("Tăng/Giảm hàng loạt", new Color(230, 126, 34));
        JButton btnReload = createBtn("Tải lại", new Color(127, 140, 141));

        btnRow.add(btnFilter);
        btnRow.add(btnUpdate);
        btnRow.add(btnBatch);
        btnRow.add(btnReload);

        // EVENT
        btnFilter.addActionListener(e -> filterData());
        btnReload.addActionListener(e -> loadData());

        txtSearch.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) { filterData(); }
        });

        cbLoaiToa.addActionListener(e -> filterData());
        cbTrangThai.addActionListener(e -> filterData());

        btnUpdate.addActionListener(e -> updateSingle());
        btnBatch.addActionListener(e -> batchUpdate());

        p.add(formRow);
        p.add(Box.createVerticalStrut(8));
        p.add(btnRow);

        return p;
    }

    private JPanel createFieldBox(String label, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);

        JLabel lb = new JLabel(label);
        lb.setBorder(new EmptyBorder(0, 0, 5, 0));
        lb.setFont(new Font("Segoe UI", Font.BOLD, 13));

        comp.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        p.add(lb, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private JButton createBtn(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(160, 35));
        return btn;
    }

    // ====================================================================
    // TABLE
    // ====================================================================
    private JScrollPane createTablePanel() {

        String[] cols = {
                "Mã chỗ", "Tầng", "Khoang", "Toa",
                "Số ghế", "Loại toa", "Trạng thái", "Giá hiện tại"
        };

        modelCho = new DefaultTableModel(cols, 0);
        tableCho = new JTable(modelCho);

        tableCho.setRowHeight(26);
        tableCho.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tableCho.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

        return new JScrollPane(tableCho);
    }

    // ====================================================================
    // LOAD DATA
    // ====================================================================
    private void loadData() {
        modelCho.setRowCount(0);
        danhSachCho = dao.getAll();
        if (danhSachCho == null) return;

        for (ChoNgoi c : danhSachCho) {
            modelCho.addRow(new Object[]{
                    c.getMaChoNgoi(), c.getTang(), c.getKhoang(), c.getToa(),
                    c.getSoGhe(), c.getLoaiChoNgoi(), c.getTrangThaiCho(),
                    String.format("%,.0f VNĐ", c.getGiaChoNgoi())
            });
        }
    }

    // ====================================================================
    // FILTER
    // ====================================================================
    private void filterData() {
        if (danhSachCho == null) return;

        String kw = txtSearch.getText().trim().toLowerCase();
        String loai = cbLoaiToa.getSelectedItem().toString();
        String tt = cbTrangThai.getSelectedItem().toString();

        List<ChoNgoi> filtered = danhSachCho.stream()

                .filter(c -> kw.isEmpty()
                        || c.getMaChoNgoi().toLowerCase().contains(kw)
                        || c.getToa().toLowerCase().contains(kw))

                .filter(c -> loai.equals("Tất cả")
                        || c.getLoaiChoNgoi().equalsIgnoreCase(loai))

                .filter(c -> tt.equals("Tất cả")
                        || c.getTrangThaiCho().equalsIgnoreCase(tt))

                .collect(Collectors.toList());

        modelCho.setRowCount(0);

        for (ChoNgoi c : filtered) {
            modelCho.addRow(new Object[]{
                    c.getMaChoNgoi(), c.getTang(), c.getKhoang(), c.getToa(),
                    c.getSoGhe(), c.getLoaiChoNgoi(), c.getTrangThaiCho(),
                    String.format("%,.0f VNĐ", c.getGiaChoNgoi())
            });
        }
    }

    // ====================================================================
    // UPDATE 1 GHẾ
    // ====================================================================
    private void updateSingle() {

        int row = tableCho.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "⚠ Vui lòng chọn 1 dòng!");
            return;
        }

        String maCho = tableCho.getValueAt(row, 0).toString();
        String giaStr = txtGia.getText().trim();

        if (giaStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠ Nhập giá!");
            return;
        }
        try {
            double giaMoi = Double.parseDouble(giaStr.replace(",", ""));

            if (dao.updateGia(maCho, giaMoi)) {
                JOptionPane.showMessageDialog(this, "✔ Cập nhật thành công!");
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, "❌ Lỗi cập nhật!");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "⚠ Giá không hợp lệ!");
        }
    }

    // ====================================================================
    // UPDATE HÀNG LOẠT
    // ====================================================================
    private void batchUpdate() {

        String loai = cbLoaiToa.getSelectedItem().toString();

        if (loai.equals("Tất cả")) {
            JOptionPane.showMessageDialog(this, "⚠ Chọn loại toa để cập nhật!");
            return;
        }

        String input = JOptionPane.showInputDialog(this,
                "Nhập tỉ lệ thay đổi (VD: 1.1 = tăng 10%, 0.9 = giảm 10%):");

        if (input == null) return;

        try {
            double tyLe = Double.parseDouble(input);

            int affected = dao.updateGiaTheoLoai(loai, tyLe);

            JOptionPane.showMessageDialog(this,
                    "✔ Đã cập nhật " + affected + " chỗ!");

            loadData();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "⚠ Giá trị không hợp lệ!");
        }
    }
}
