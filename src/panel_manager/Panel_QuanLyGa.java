package panel_manager;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import dao.Dao_GaTau;
import entity.GaTau;

public class Panel_QuanLyGa extends JPanel {

    private final Dao_GaTau daoGa = new Dao_GaTau();

    private JTextField txtMaGa, txtTenGa, txtDiaChi;
    private JCheckBox chkTrangThai;
    private JTable table;
    private DefaultTableModel model;

    public Panel_QuanLyGa() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        add(createTopPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);

        loadTableData();
        txtMaGa.setText(generateMaGa());
    }

    // =========================================================
    // TOP PANEL (gồm form + nút)
    // =========================================================
    private JPanel createTopPanel() {

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBackground(Color.WHITE);
        top.setBorder(new EmptyBorder(15, 15, 10, 15));

        // ==================== ROW 1: Form nhập ====================
        JPanel row1 = new JPanel(new GridLayout(1, 4, 15, 0));
        row1.setBackground(Color.WHITE);

        txtMaGa = new JTextField();
        txtMaGa.setEnabled(false);
        txtTenGa = new JTextField();
        txtDiaChi = new JTextField();

        chkTrangThai = new JCheckBox("Đang hoạt động");
        chkTrangThai.setBackground(Color.WHITE);

        row1.add(createFormBox("Mã ga:", txtMaGa));
        row1.add(createFormBox("Tên ga:", txtTenGa));
        row1.add(createFormBox("Địa chỉ:", txtDiaChi));
        row1.add(createFormBox("Trạng thái:", chkTrangThai));

        // ==================== ROW 2: Buttons ====================
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        row2.setBackground(Color.WHITE);

        JButton btnThem = createButton("Thêm mới", new Color(40, 167, 69));
        JButton btnSua = createButton("Cập nhật", new Color(23, 162, 184));
        JButton btnXoa = createButton("Xóa", new Color(220, 53, 69));
        JButton btnLamMoi = createButton("Làm mới", new Color(108, 117, 125));

        row2.add(btnThem);
        row2.add(btnSua);
        row2.add(btnXoa);
        row2.add(btnLamMoi);

        btnThem.addActionListener(e -> themGa());
        btnSua.addActionListener(e -> suaGa());
        btnXoa.addActionListener(e -> xoaGa());
        btnLamMoi.addActionListener(e -> lamMoi());

        top.add(row1);
        top.add(Box.createVerticalStrut(10));
        top.add(row2);

        return top;
    }

    private JPanel createFormBox(String label, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        JLabel l = new JLabel(label);
        l.setBorder(new EmptyBorder(0, 0, 5, 0));
        p.add(l, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(130, 35));
        return btn;
    }

    // =========================================================
    // TABLE
    // =========================================================
    private JScrollPane createTablePanel() {

        String[] cols = {"Mã ga", "Tên ga", "Địa chỉ", "Trạng thái"};
        model = new DefaultTableModel(cols, 0);
        table = new JTable(model);

        table.setRowHeight(26);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

        table.getSelectionModel().addListSelectionListener(e -> fillFormFromTable());

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createTitledBorder("Danh sách ga"));

        return sp;
    }

    // =========================================================
    // DATA
    // =========================================================
    private void loadTableData() {
        model.setRowCount(0);
        List<GaTau> list = daoGa.getAll();
        for (GaTau g : list) {
            model.addRow(new Object[]{
                    g.getMaGa(),
                    g.getTenGa(),
                    g.getDiaChi(),
                    g.isTrangThaiGa() ? "Đang hoạt động" : "Ngừng"
            });
        }
    }

    private void fillFormFromTable() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        txtMaGa.setText(model.getValueAt(row, 0).toString());
        txtTenGa.setText(model.getValueAt(row, 1).toString());
        txtDiaChi.setText(model.getValueAt(row, 2).toString());
        chkTrangThai.setSelected("Đang hoạt động".equals(model.getValueAt(row, 3)));
    }

    // =========================================================
    // FUNCTIONS: Thêm / Sửa / Xóa / Làm mới
    // =========================================================
    private void themGa() {
        String ten = txtTenGa.getText().trim();
        String diaChi = txtDiaChi.getText().trim();
        boolean tt = chkTrangThai.isSelected();

        if (ten.isEmpty() || diaChi.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Vui lòng nhập đầy đủ thông tin!");
            return;
        }

        for (GaTau g : daoGa.getAll()) {
            if (g.getTenGa().equalsIgnoreCase(ten)) {
                JOptionPane.showMessageDialog(this, "⚠️ Tên ga đã tồn tại!");
                return;
            }
        }

        GaTau g = new GaTau(generateMaGa(), ten, diaChi, tt);
        daoGa.insert(g);
        loadTableData();
        lamMoi();

        JOptionPane.showMessageDialog(this, "✅ Thêm ga thành công!");
    }

    private void suaGa() {
        String ma = txtMaGa.getText().trim();
        String ten = txtTenGa.getText().trim();
        String diaChi = txtDiaChi.getText().trim();
        boolean tt = chkTrangThai.isSelected();

        if (ma.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Vui lòng chọn ga cần sửa!");
            return;
        }

        GaTau g = new GaTau(ma, ten, diaChi, tt);
        daoGa.update(g);
        loadTableData();
        lamMoi();

        JOptionPane.showMessageDialog(this, "✅ Cập nhật thành công!");
    }

    private void xoaGa() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "⚠️ Vui lòng chọn ga cần xóa!");
            return;
        }

        String ma = model.getValueAt(row, 0).toString();
        daoGa.delete(ma);
        loadTableData();
        lamMoi();

        JOptionPane.showMessageDialog(this, "🗑️ Xóa thành công!");
    }

    private void lamMoi() {
        txtMaGa.setText(generateMaGa());
        txtTenGa.setText("");
        txtDiaChi.setText("");
        chkTrangThai.setSelected(false);
        table.clearSelection();
    }

    private String generateMaGa() {
        int max = 0;
        for (GaTau g : daoGa.getAll()) {
            if (g.getMaGa().startsWith("GA")) {
                try {
                    int num = Integer.parseInt(g.getMaGa().substring(2));
                    if (num > max) max = num;
                } catch (Exception ignored) {}
            }
        }
        return String.format("GA%03d", max + 1);
    }
}
