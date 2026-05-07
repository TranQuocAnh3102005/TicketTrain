package panel_manager;

import com.toedter.calendar.JDateChooser;
import dao.Dao_NhanVien;
import dao.Dao_TaiKhoan;
import entity.NhanVien;
import entity.TaiKhoan;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

public class Panel_QuanLyTaiKhoan extends JPanel {

    private JTextField txtTenDangNhap, txtTimKiem;
    private JPasswordField txtMatKhau;
    private JComboBox<String> cboMaNhanVien, cboTrangThai;
    private JComboBox<common.Role> cboVaiTro;
    private JTable tableTaiKhoan;
    private DefaultTableModel tableModel;
    private JDateChooser dateChooser;
    private JCheckBox chkLocNgay, chkTimTheoMa;
    private JButton btnTaoTK, btnLamMoi, btnTim, btnLuu, btnXoa;
    private JToggleButton btnTogglePassword;

    private Dao_TaiKhoan taiKhoanDAO = new Dao_TaiKhoan();
    private Dao_NhanVien nhanVienDAO = new Dao_NhanVien();

    public Panel_QuanLyTaiKhoan() {
        initComponents();
        setupLayout();
        addEvents();
        loadMaNhanVien();
        loadAllTaiKhoan();
    }

    /* ================= INIT ================= */

    private void initComponents() {
        txtTenDangNhap = new JTextField(22);
        txtTenDangNhap.setEditable(false);

        txtMatKhau = new JPasswordField(16);

        btnTogglePassword = new JToggleButton("👁");
        btnTogglePassword.setBorderPainted(false);
        btnTogglePassword.setContentAreaFilled(false);

        cboMaNhanVien = new JComboBox<>();

        cboTrangThai = new JComboBox<>(new String[]{"Hoạt động", "Khóa"});
        cboVaiTro = new JComboBox<>(common.Role.values());

        txtTimKiem = new JTextField("Nhập mã hoặc từ khóa...", 18);
        txtTimKiem.setForeground(Color.GRAY);

        dateChooser = new JDateChooser();
        dateChooser.setDateFormatString("dd/MM/yyyy");

        chkLocNgay = new JCheckBox();
        chkTimTheoMa = new JCheckBox("Theo mã NV");

        btnTaoTK = taoNut("Tạo", new Color(52, 152, 219));
        btnLamMoi = taoNut("Làm mới", new Color(52, 152, 219));
        btnTim = taoNut("Tìm", new Color(52, 152, 219));
        btnLuu = taoNut("Lưu", new Color(46, 204, 113));
        btnXoa = taoNut("Xóa", new Color(231, 76, 60));

        String[] columns = {
                "Mã TK", "Mã NV", "Tên đăng nhập", "Email",
                "Trạng thái", "Vai trò", "Ngày tạo"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        tableTaiKhoan = new JTable(tableModel);
        tableTaiKhoan.setRowHeight(25);
        canChinhCot();
    }

    /* ================= LAYOUT ================= */

    private void setupLayout() {
        setLayout(new BorderLayout(8, 8));
        add(panelTaoTK(), BorderLayout.NORTH);
        add(panelDanhSach(), BorderLayout.CENTER);
        add(panelNut(), BorderLayout.SOUTH);
    }

    private JPanel panelTaoTK() {
        JPanel p = new JPanel(new BorderLayout());
        p.add(header("Tạo / Cập nhật tài khoản"), BorderLayout.NORTH);

        JPanel f = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        JPanel pw = new JPanel(new BorderLayout());
        pw.add(txtMatKhau, BorderLayout.CENTER);
        pw.add(btnTogglePassword, BorderLayout.EAST);

        f.add(new JLabel("Tên đăng nhập:")); f.add(txtTenDangNhap);
        f.add(new JLabel("Mật khẩu:")); f.add(pw);
        f.add(new JLabel("Mã NV:")); f.add(cboMaNhanVien);
        f.add(new JLabel("Trạng thái:")); f.add(cboTrangThai);
        f.add(new JLabel("Vai trò:")); f.add(cboVaiTro);
        f.add(btnTaoTK); f.add(btnLamMoi);

        p.add(f, BorderLayout.CENTER);
        return p;
    }

    private JPanel panelDanhSach() {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        p.add(header("Danh sách tài khoản"), BorderLayout.NORTH);

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filter.add(new JLabel("Lọc ngày:")); filter.add(dateChooser);
        filter.add(chkLocNgay);
        filter.add(txtTimKiem);
        filter.add(chkTimTheoMa);
        filter.add(btnTim);

        p.add(filter, BorderLayout.CENTER);
        p.add(new JScrollPane(tableTaiKhoan), BorderLayout.SOUTH);
        return p;
    }

    private JPanel panelNut() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        p.add(btnLuu); p.add(btnXoa);
        return p;
    }

    /* ================= TABLE ================= */

    private void canChinhCot() {
        TableColumnModel c = tableTaiKhoan.getColumnModel();
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < c.getColumnCount(); i++)
            c.getColumn(i).setCellRenderer(center);
    }

    /* ================= DATA ================= */

    private void loadAllTaiKhoan() {
        tableModel.setRowCount(0);
        for (TaiKhoan tk : taiKhoanDAO.layDanhSachTaiKhoan()) {
            tableModel.addRow(new Object[]{
                    tk.getUserID(),
                    tk.getNhanVien() != null ? tk.getNhanVien().getMaNhanVien() : "",
                    tk.getUserName(),
                    tk.getEmail(),
                    tk.isStatus() ? "Hoạt động" : "Khóa",
                    tk.getRole(),
                    tk.getCreatedDate()
            });
        }
    }

    private void loadMaNhanVien() {
        cboMaNhanVien.removeAllItems();
        for (String ma : nhanVienDAO.layDanhSachMaNhanVien())
            cboMaNhanVien.addItem(ma);
        cboMaNhanVien.setSelectedIndex(-1);
    }

    /* ================= EVENTS ================= */

    private void addEvents() {
        cboMaNhanVien.addActionListener(e -> {
            String ma = (String) cboMaNhanVien.getSelectedItem();
            txtTenDangNhap.setText(ma == null ? "" : nhanVienDAO.getEmailByMaNV(ma));
        });

        btnTogglePassword.addActionListener(e ->
                txtMatKhau.setEchoChar(btnTogglePassword.isSelected() ? (char) 0 : '•'));

        btnTim.addActionListener(e -> tim());
        btnLamMoi.addActionListener(e -> loadAllTaiKhoan());
        btnTaoTK.addActionListener(e -> them());
        btnLuu.addActionListener(e -> capNhat());
        btnXoa.addActionListener(e -> xoa());

        tableTaiKhoan.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int r = tableTaiKhoan.getSelectedRow();
                if (r != -1) {
                    txtTenDangNhap.setText(tableModel.getValueAt(r, 2).toString());
                    cboMaNhanVien.setSelectedItem(tableModel.getValueAt(r, 1));
                    cboTrangThai.setSelectedItem(tableModel.getValueAt(r, 4));
                    cboVaiTro.setSelectedItem((common.Role) tableModel.getValueAt(r, 5));
                    txtMatKhau.setText("");
                }
            }
        });
    }

    /* ================= ACTION ================= */

    private void them() {
        if (cboMaNhanVien.getSelectedItem() == null || txtMatKhau.getPassword().length == 0) {
            JOptionPane.showMessageDialog(this, "Thiếu thông tin");
            return;
        }

        TaiKhoan tk = new TaiKhoan();
        tk.setUserName(txtTenDangNhap.getText());
        tk.setEmail(txtTenDangNhap.getText());
        tk.setPassword(new String(txtMatKhau.getPassword()));
        tk.setStatus(cboTrangThai.getSelectedItem().equals("Hoạt động"));
        tk.setRole((common.Role) cboVaiTro.getSelectedItem());

        NhanVien nv = new NhanVien();
        nv.setMaNhanVien((String) cboMaNhanVien.getSelectedItem());
        tk.setNhanVien(nv);

        taiKhoanDAO.themTaiKhoan(tk);
        loadAllTaiKhoan();
    }

    private void capNhat() {
        int r = tableTaiKhoan.getSelectedRow();
        if (r == -1) return;

        int id = (int) tableModel.getValueAt(r, 0);
        TaiKhoan tk = taiKhoanDAO.timTheoMa(id);
        if (tk == null) return;

        String pass = new String(txtMatKhau.getPassword());
        if (!pass.isEmpty()) tk.setPassword(pass);

        tk.setStatus(cboTrangThai.getSelectedItem().equals("Hoạt động"));
        tk.setRole((common.Role) cboVaiTro.getSelectedItem());

        taiKhoanDAO.capNhatTaiKhoan(tk);
        loadAllTaiKhoan();
    }

    private void xoa() {
        int r = tableTaiKhoan.getSelectedRow();
        if (r != -1) {
            taiKhoanDAO.xoaTaiKhoan((int) tableModel.getValueAt(r, 0));
            loadAllTaiKhoan();
        }
    }

    private void tim() {
        List<TaiKhoan> ds;
        if (chkLocNgay.isSelected() && dateChooser.getDate() != null) {
            LocalDate d = dateChooser.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            ds = taiKhoanDAO.timTheoNgayTao(d);
        } else if (chkTimTheoMa.isSelected()) {
            ds = taiKhoanDAO.timTheoMaNhanVien(txtTimKiem.getText());
        } else {
            ds = taiKhoanDAO.timKiem(txtTimKiem.getText());
        }

        tableModel.setRowCount(0);
        for (TaiKhoan tk : ds) {
            tableModel.addRow(new Object[]{
                    tk.getUserID(), tk.getNhanVien().getMaNhanVien(), tk.getUserName(),
                    tk.getEmail(), tk.isStatus() ? "Hoạt động" : "Khóa",
                    tk.getRole(), tk.getCreatedDate()
            });
        }
    }

    /* ================= UI ================= */

    private JPanel header(String t) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.setPreferredSize(new Dimension(0, 35));
        p.setBackground(new Color(180, 200, 230));
        JLabel l = new JLabel(t.toUpperCase());
        l.setFont(new Font("Arial", Font.BOLD, 14));
        p.add(l);
        return p;
    }

    private JButton taoNut(String t, Color c) {
        JButton b = new JButton(t);
        b.setBackground(c);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        return b;
    }
}
