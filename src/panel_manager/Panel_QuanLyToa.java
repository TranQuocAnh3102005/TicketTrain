package panel_manager;

import dao.Dao_Tau;
import dao.Dao_ToaTau;
import dao.Dao_LoaiToa;
import entity.ToaTau;
import panel_menu.Panel_MainForm;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import connect_database.DatabaseConnection;

import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;
import java.util.stream.Collectors;

public class Panel_QuanLyToa extends JPanel {

    private Panel_MainForm main;

    private JTable table;
    private DefaultTableModel model;

    private JTextField txtSearch, txtMaToa, txtSoToa, txtSoGhe;
    private JComboBox<String> cbLoaiToa, cbMaTau;

    private Dao_ToaTau daoToa = new Dao_ToaTau();
    private Dao_Tau daoTau = new Dao_Tau();
    private Dao_LoaiToa daoLoai = new Dao_LoaiToa();

    private List<ToaTau> danhSachToa;
    
    

    public Panel_QuanLyToa(Panel_MainForm main) {
        this.main = main;

        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBackground(Color.WHITE);

        top.add(createNavigation());
        top.add(createTopForm());

        add(top, BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        bindTableSelectionToForm();

        loadData();

//        
    }


    // ==========================================================
    // HEADER
    // ==========================================================
 

    // ==========================================================
    // NAVIGATION BAR
    // ==========================================================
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
     btnToa.setBackground(new Color(52, 152, 219));  // đang ở TOA
     btnToa.setForeground(Color.WHITE);
     btnGhe.addActionListener(e -> main.show(new Panel_QuanLyGhe(main)));

     nav.add(btnTau);
     nav.add(btnToa);
     nav.add(btnGhe);

     return nav;
 }

 private boolean daTonTaiSoToaTrongTau(String maTau, int soToa) {
	    try (Connection con = DatabaseConnection.getInstance().getConnection();
	         PreparedStatement ps = con.prepareStatement(
	                 "SELECT 1 FROM Toa WHERE maTau = ? AND SoToa = ?")) {

	        ps.setString(1, maTau);
	        ps.setInt(2, soToa);

	        try (ResultSet rs = ps.executeQuery()) {
	            return rs.next();
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	        return true; // lỗi thì coi như tồn tại để an toàn
	    }
	}

    private JButton navButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        b.setBackground(new Color(230, 230, 230));
        b.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        b.setFocusPainted(false);
        return b;
    }

    // ==========================================================
    // FORM NHẬP LIỆU
    // ==========================================================
    private JPanel createTopForm() {

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBackground(Color.WHITE);
        top.setBorder(new EmptyBorder(5, 15, 10, 15));

        JPanel form = new JPanel(new GridLayout(1, 5, 15, 0));
        form.setBackground(Color.WHITE);

        txtSearch = new JTextField();
        txtMaToa = new JTextField();
        
        txtMaToa.setEditable(true);
        txtMaToa.setFocusable(true);
        txtMaToa.setBackground(Color.WHITE);


        txtSoToa = new JTextField();
        txtSoGhe = new JTextField();

        cbLoaiToa = new JComboBox<>();
        cbMaTau = new JComboBox<>();

        loadLoaiToaCombo();
        loadMaTauCombo();

        form.add(fieldBox("Tìm kiếm theo mã tàu", txtSearch));
        form.add(fieldBox("Mã toa:", txtMaToa));
        form.add(fieldBox("Số toa:", txtSoToa));
        form.add(fieldBox("Loại toa:", cbLoaiToa));
        form.add(fieldBox("Số ghế:", txtSoGhe));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        btnRow.setBackground(Color.WHITE);

        JButton btnAdd = btn("Thêm", new Color(46, 204, 113));
        JButton btnUpdate = btn("Sửa", new Color(52, 152, 219));
        JButton btnDelete = btn("Xóa", new Color(231, 76, 60));
        JButton btnReload = btn("Tải lại", new Color(127, 140, 141));

        btnRow.add(btnAdd);
        btnRow.add(btnUpdate);
        btnRow.add(btnDelete);
        btnRow.add(btnReload);

        txtSearch.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                filterData();
            }
        });

        btnAdd.addActionListener(e -> addToa());
        btnUpdate.addActionListener(e -> updateToa());
        btnDelete.addActionListener(e -> deleteToa());
        btnReload.addActionListener(e -> loadData());

        top.add(form);
        top.add(Box.createVerticalStrut(10));
        top.add(btnRow);

        return top;
    }

    private void loadLoaiToaCombo() {
        cbLoaiToa.removeAllItems();

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT MaLoaiToa FROM LoaiToa");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                cbLoaiToa.addItem(rs.getString("MaLoaiToa"));
            }

        } catch (Exception e) {
            System.err.println("❌ Lỗi load LoaiToa: " + e.getMessage());
        }
    }

    private void loadMaTauCombo() {
        cbMaTau.removeAllItems();
        daoTau.getAll().forEach(t -> cbMaTau.addItem(t.getMaTau()));
    }

    private JPanel fieldBox(String title, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);

        JLabel lb = new JLabel(title);
        lb.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lb.setBorder(new EmptyBorder(0, 0, 5, 0));

        comp.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        p.add(lb, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private JButton btn(String text, Color c) {
        JButton b = new JButton(text);
        b.setBackground(c);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setPreferredSize(new Dimension(140, 35));
        b.setFocusPainted(false);
        return b;
    }

    // ==========================================================
    // TABLE
    // ==========================================================
    private JScrollPane createTablePanel() {

        String[] cols = {"Mã Toa", "Số toa", "Loại toa", "Số ghế", "Mã tàu"};
        model = new DefaultTableModel(cols, 0);
        table = new JTable(model);

        table.setRowHeight(26);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

        return new JScrollPane(table);
    }

    // ==========================================================
    // LOAD DATA
    // ==========================================================
    private void loadData() {
        model.setRowCount(0);

        // ✅ Load tất cả toa thay vì lọc maTau = ""
        danhSachToa = daoToa.getAllToa();
        if (danhSachToa == null) return;

        for (ToaTau t : danhSachToa) {
            model.addRow(new Object[]{
                    t.getMaToa(),
                    t.getSoToa(),
                    t.getLoaiToa(),
                    t.getSoLuongGhe(),
                    t.getMaTau()
            });
        }
    }


    private String taoMaToaTuDong(String maTau, int soToa, String loaiToa) {
        return maTau + "-" + soToa + "-" + loaiToa;  // VD: T011-10-VIP
    }

    private boolean daTonTaiMaToa(String maToa) {
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT 1 FROM Toa WHERE MaToa = ?")) {
            ps.setString(1, maToa);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return true; // lỗi thì coi như tồn tại để khỏi insert bừa
        }
    }

    private void filterData() {
        String maTau = txtSearch.getText().trim();

        // Nếu không nhập gì → load lại toàn bộ
        if (maTau.isEmpty()) {
            loadData();
            return;
        }

        // Lấy toa theo mã tàu
        List<ToaTau> filtered = daoToa.getToaByChuyenTau(maTau);

        model.setRowCount(0);

        for (ToaTau t : filtered) {
            model.addRow(new Object[]{
                    t.getMaToa(),
                    t.getSoToa(),
                    t.getLoaiToa(),
                    t.getSoLuongGhe(),
                    t.getMaTau()
            });
        }
    }


    // ==========================================================
    // CRUD
    // ==========================================================
    private void addToa() {

        String maToa = txtMaToa.getText().trim();                 // ✅ nhập tay
        String maTau = cbMaTau.getSelectedItem().toString();      // ✅ chọn mã tàu
        String so = txtSoToa.getText().trim();                    // ✅ nhập tay
        String loai = cbLoaiToa.getSelectedItem().toString();     // ✅ chọn loại
        String soGheStr = txtSoGhe.getText().trim();              // ✅ nhập tay

        // ✅ kiểm tra rỗng
        if (maToa.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠ Vui lòng nhập Mã toa!");
            txtMaToa.requestFocus();
            return;
        }
        if (so.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠ Vui lòng nhập Số toa!");
            txtSoToa.requestFocus();
            return;
        }
        if (soGheStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠ Vui lòng nhập Số ghế!");
            txtSoGhe.requestFocus();
            return;
        }

        try {
            int soToa = Integer.parseInt(so);
            int slGhe = Integer.parseInt(soGheStr);

            // ✅ Rule: số ghế cố định 24
            if (slGhe != 24) {
                JOptionPane.showMessageDialog(this,
                        "⚠ Số ghế của 1 toa bắt buộc = 24.\nVui lòng nhập lại!");
                txtSoGhe.setText("24");
                txtSoGhe.requestFocus();
                return;
            }

            // ===============================
            // 🚫 CHẶN TRÙNG MÃ TOA (PRIMARY KEY)
            // ===============================
            if (daTonTaiMaToa(maToa)) {
                JOptionPane.showMessageDialog(this,
                        "⚠ Mã toa đã tồn tại: " + maToa + "\n👉 Vui lòng nhập mã khác!");
                txtMaToa.requestFocus();
                txtMaToa.selectAll();
                return;
            }

            // ===============================
            // 🚫 CHẶN TRÙNG SỐ TOA TRONG CÙNG 1 TÀU
            // ===============================
            if (daTonTaiSoToaTrongTau(maTau, soToa)) {
                JOptionPane.showMessageDialog(this,
                        "⚠ Tàu " + maTau + " đã có toa số " + soToa + " rồi.\n👉 Vui lòng nhập số toa khác!");
                txtSoToa.requestFocus();
                txtSoToa.selectAll();
                return;
            }

            // ✅ OK thêm
            ToaTau t = new ToaTau(maToa, soToa, loai, slGhe, maTau);

            if (daoToa.insertToa(t)) {
                JOptionPane.showMessageDialog(this, "✔ Thêm toa thành công!");

                // ✅ tránh bị lọc ngầm
                txtSearch.setText("");
                loadData();

                txtMaToa.setText("");
                txtSoToa.setText("");
                txtSoGhe.setText("24");
            } else {
                JOptionPane.showMessageDialog(this, "❌ Thêm toa thất bại!");
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "⚠ Số toa / Số ghế phải là số!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "⚠ Dữ liệu không hợp lệ!");
            e.printStackTrace();
        }
    }


    private void bindTableSelectionToForm() {
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;

            int row = table.getSelectedRow();
            if (row == -1) return;

            String maToa = model.getValueAt(row, 0).toString();
            String soToa = model.getValueAt(row, 1).toString();
            String loaiToa = model.getValueAt(row, 2).toString();
            String soGhe = model.getValueAt(row, 3).toString();
            String maTau = model.getValueAt(row, 4).toString();

            txtMaToa.setText(maToa);
            txtSoToa.setText(soToa);
            txtSoGhe.setText(soGhe);

            cbLoaiToa.setSelectedItem(loaiToa);
            cbMaTau.setSelectedItem(maTau);
        });
    }




    private void updateToa() {

        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "⚠ Chọn 1 dòng để sửa!");
            return;
        }

        String ma = txtMaToa.getText().trim();
        String so = txtSoToa.getText().trim();
        String loai = cbLoaiToa.getSelectedItem().toString();
        String soGheStr = txtSoGhe.getText().trim();
        String maTau = cbMaTau.getSelectedItem().toString();

        // ✅ mặc định 24 nếu để trống
        if (soGheStr.isEmpty()) {
            soGheStr = "24";
            txtSoGhe.setText("24");
        }

        try {
            int soToa = Integer.parseInt(so);
            int slGhe = Integer.parseInt(soGheStr);

            // ✅ Rule: không được khác 24 và không vượt quá 24
            if (slGhe != 24) {
                JOptionPane.showMessageDialog(this, "⚠ Số ghế của 1 toa mặc định là 24. Không được nhập số khác 24!");
                txtSoGhe.setText("24");
                txtSoGhe.requestFocus();
                return;
            }

            ToaTau t = new ToaTau(ma, soToa, loai, slGhe, maTau);

            if (daoToa.updateToa(t)) {
                JOptionPane.showMessageDialog(this, "✔ Cập nhật thành công!");
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, "❌ Lỗi cập nhật!");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "⚠ Dữ liệu không hợp lệ!");
        }
    }


    private void deleteToa() {

        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "⚠ Chọn 1 dòng để xóa!");
            return;
        }

        String ma = table.getValueAt(row, 0).toString();

        if (daoToa.deleteToa(ma)) {
            JOptionPane.showMessageDialog(this, "✔ Đã xóa!");
            loadData();
        } else {
            JOptionPane.showMessageDialog(this, "❌ Không thể xóa!");
        }
    }
}
