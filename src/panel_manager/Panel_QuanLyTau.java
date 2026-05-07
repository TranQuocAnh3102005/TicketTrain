package panel_manager;

import dao.Dao_Tau;
import dao.Dao_LoaiTau;
import entity.Tau;
import panel_menu.Panel_MainForm;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class Panel_QuanLyTau extends JPanel {

    private Panel_MainForm main;

    private JTable table;
    private DefaultTableModel model;

    private JTextField txtMaTau, txtTenTau, txtMaLoaiTau;
    private JCheckBox chkTrangThai;
    private JLabel lblErrorMaTau, lblErrorTenTau, lblErrorMaLoaiTau;

    private Dao_Tau dao = new Dao_Tau();
    private Dao_LoaiTau daoLoaiTau = new Dao_LoaiTau();
    private List<Tau> danhSachTau;

    // ==========================================================
    // CONSTRUCTOR
    // ==========================================================
    public Panel_QuanLyTau(Panel_MainForm main) {
        this.main = main;

        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // Khởi tạo table TRƯỚC khi tạo form
        String[] cols = {"Mã tàu", "Tên tàu", "Mã loại tàu", "Trạng thái"};
        model = new DefaultTableModel(cols, 0);
        table = new JTable(model);
        table.setRowHeight(26);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        // TOP PANEL gồm header + navigation + form
        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBackground(Color.WHITE);

        top.add(createNavigation());
        top.add(createForm());

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadData();
        setupValidation();
    }

    // ==========================================================
    // NAVIGATION BAR
    // ==========================================================
    private JPanel createNavigation() {
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        nav.setBackground(Color.WHITE);

        JButton btnTau = navButton("Quản lý Tàu");
        JButton btnToa = navButton("Quản lý Toa");
        JButton btnGhe = navButton("Quản lý Ghế");

        // Navigation chuyển panel
        btnToa.addActionListener(e -> main.show(new Panel_QuanLyToa(main)));
        btnTau.setBackground(new Color(52, 152, 219));  // đang ở TÀU
        btnTau.setForeground(Color.WHITE);
        btnGhe.addActionListener(e -> main.show(new Panel_QuanLyGhe(main)));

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

    // ==========================================================
    // FORM
    // ==========================================================
    private JPanel createForm() {
        JPanel f = new JPanel(new GridLayout(2, 4, 15, 5));
        f.setBackground(Color.WHITE);
        f.setBorder(new EmptyBorder(10, 15, 5, 15));

        txtMaTau = new JTextField();                // ✅ bỏ placeholder để khỏi bị focus xoá text
        txtMaTau.setEditable(false);                // ✅ không cho nhập
        txtMaTau.setFocusable(false);               // ✅ không cho focus
        txtMaTau.setBackground(new Color(245,245,245));
        txtMaTau.setForeground(Color.BLACK);
        txtMaTau.setText(taoMaTauTuDong());         // ✅ tự sinh mã ngay khi mở giao diện

        txtTenTau = createPlaceholderTextField("Nhập tên tàu...");
        txtMaLoaiTau = createPlaceholderTextField("Vd: SE, TN, HN...");
        chkTrangThai = new JCheckBox("Sẵn sàng");
        chkTrangThai.setBackground(Color.WHITE);

        // Labels cho error messages
        lblErrorMaTau = new JLabel("");
        lblErrorMaTau.setForeground(Color.RED);
        lblErrorMaTau.setFont(new Font("Segoe UI", Font.ITALIC, 11));

        lblErrorTenTau = new JLabel("");
        lblErrorTenTau.setForeground(Color.RED);
        lblErrorTenTau.setFont(new Font("Segoe UI", Font.ITALIC, 11));

        lblErrorMaLoaiTau = new JLabel("");
        lblErrorMaLoaiTau.setForeground(Color.RED);
        lblErrorMaLoaiTau.setFont(new Font("Segoe UI", Font.ITALIC, 11));

        f.add(fieldBoxWithError("Mã tàu (T + 3 số):", txtMaTau, lblErrorMaTau));
        f.add(fieldBoxWithError("Tên tàu:", txtTenTau, lblErrorTenTau));
        f.add(fieldBoxWithError("Mã loại tàu (VIẾT HOA):", txtMaLoaiTau, lblErrorMaLoaiTau));
        f.add(fieldBox("Trạng thái:", chkTrangThai));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        btnPanel.setBackground(Color.WHITE);

        JButton btnAdd = btn("Thêm", new Color(46, 204, 113));
        JButton btnUpdate = btn("Sửa", new Color(52, 152, 219));
        JButton btnDelete = btn("Xóa", new Color(231, 76, 60));
        JButton btnReload = btn("Tải lại", new Color(127, 140, 141));
        JButton btnReset = btn("Làm mới", new Color(149, 165, 166));

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnReload);
        btnPanel.add(btnReset);

        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BorderLayout());
        wrapper.setBackground(Color.WHITE);
        wrapper.add(f, BorderLayout.CENTER);
        wrapper.add(btnPanel, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> addTau());
        btnUpdate.addActionListener(e -> updateTau());
        btnDelete.addActionListener(e -> deleteTau());
        btnReload.addActionListener(e -> loadData());
        btnReset.addActionListener(e -> resetForm());

        // Thêm listener cho table selection
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromTable();
            }
        });

        return wrapper;
    }

    private JPanel fieldBox(String name, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        JLabel lb = new JLabel(name);
        lb.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lb.setBorder(new EmptyBorder(0, 0, 5, 0));
        p.add(lb, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private JPanel fieldBoxWithError(String name, JComponent comp, JLabel errorLabel) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        
        JLabel lb = new JLabel(name);
        lb.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lb.setBorder(new EmptyBorder(0, 0, 5, 0));
        
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Color.WHITE);
        wrapper.add(comp, BorderLayout.NORTH);
        wrapper.add(errorLabel, BorderLayout.CENTER);
        
        p.add(lb, BorderLayout.NORTH);
        p.add(wrapper, BorderLayout.CENTER);
        return p;
    }

    private JButton btn(String text, Color c) {
        JButton b = new JButton(text);
        b.setBackground(c);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setPreferredSize(new Dimension(110, 32));
        b.setFocusPainted(false);
        return b;
    }

    // ==========================================================
    // CREATE PLACEHOLDER TEXTFIELD
    // ==========================================================
    private JTextField createPlaceholderTextField(String placeholder) {
        JTextField textField = new JTextField();
        textField.setForeground(Color.GRAY);
        textField.setText(placeholder);
        
        textField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (textField.getText().equals(placeholder)) {
                    textField.setText("");
                    textField.setForeground(Color.BLACK);
                }
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                if (textField.getText().isEmpty()) {
                    textField.setForeground(Color.GRAY);
                    textField.setText(placeholder);
                }
            }
        });
        
        return textField;
    }

    
    // them ma td
    private String taoMaTauTuDong() {
        // đảm bảo có danh sách mới nhất
        if (danhSachTau == null) {
            danhSachTau = dao.getAll();
        }

        int max = 0;
        for (Tau t : danhSachTau) {
            String ma = t.getMaTau(); // vd: T001
            if (ma != null && ma.matches("^T\\d{3}$")) {
                int so = Integer.parseInt(ma.substring(1)); // "001" -> 1
                if (so > max) max = so;
            }
        }

        int next = max + 1;
        return String.format("T%03d", next); // T002, T010, T123...
    }

    // ==========================================================
    // VALIDATION SETUP
    // ==========================================================
    private void setupValidation() {
       

        // Validation cho Tên tàu
        txtTenTau.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { validateTenTau(); }
            public void removeUpdate(DocumentEvent e) { validateTenTau(); }
            public void insertUpdate(DocumentEvent e) { validateTenTau(); }
        });

        // Validation cho Mã loại tàu
        txtMaLoaiTau.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { validateMaLoaiTau(); }
            public void removeUpdate(DocumentEvent e) { validateMaLoaiTau(); }
            public void insertUpdate(DocumentEvent e) { validateMaLoaiTau(); }
        });
    }

    private void validateMaTau() {
        String maTau = txtMaTau.getText().trim();
        
        // Bỏ qua placeholder text
        if (maTau.isEmpty() || maTau.startsWith("Vd:")) {
            lblErrorMaTau.setText("⚠ Không được bỏ trống");
            txtMaTau.setBackground(new Color(255, 235, 235));
            return;
        }

        // Kiểm tra format: T + 3 số
        if (!maTau.matches("^T\\d{3}$")) {
            lblErrorMaTau.setText("⚠ Định dạng: T + 3 số (vd: T001)");
            txtMaTau.setBackground(new Color(255, 235, 235));
            return;
        }

        // Kiểm tra trùng mã (chỉ khi đang thêm mới, không phải update)
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) { // Đang thêm mới
            if (dao.getByMa(maTau) != null) {
                lblErrorMaTau.setText("⚠ Mã tàu đã tồn tại");
                txtMaTau.setBackground(new Color(255, 235, 235));
                return;
            }
        } else { // Đang update
            String oldMaTau = table.getValueAt(selectedRow, 0).toString();
            if (!maTau.equals(oldMaTau) && dao.getByMa(maTau) != null) {
                lblErrorMaTau.setText("⚠ Mã tàu đã tồn tại");
                txtMaTau.setBackground(new Color(255, 235, 235));
                return;
            }
        }

        // Hợp lệ
        lblErrorMaTau.setText("");
        txtMaTau.setBackground(Color.WHITE);
    }

    private void validateTenTau() {
        String tenTau = txtTenTau.getText().trim();
        
        // Bỏ qua placeholder text
        if (tenTau.isEmpty() || tenTau.startsWith("Nhập")) {
            lblErrorTenTau.setText("⚠ Không được bỏ trống");
            txtTenTau.setBackground(new Color(255, 235, 235));
            return;
        }

        // Kiểm tra độ dài tối thiểu
        if (tenTau.length() < 3) {
            lblErrorTenTau.setText("⚠ Tên tàu phải có ít nhất 3 ký tự");
            txtTenTau.setBackground(new Color(255, 235, 235));
            return;
        }

        // Hợp lệ
        lblErrorTenTau.setText("");
        txtTenTau.setBackground(Color.WHITE);
    }

    private void validateMaLoaiTau() {
        String maLoaiTau = txtMaLoaiTau.getText().trim();
        
        // Bỏ qua placeholder text
        if (maLoaiTau.isEmpty() || maLoaiTau.startsWith("Vd:")) {
            lblErrorMaLoaiTau.setText("⚠ Không được bỏ trống");
            txtMaLoaiTau.setBackground(new Color(255, 235, 235));
            return;
        }

        // Kiểm tra phải viết hoa
        if (!maLoaiTau.equals(maLoaiTau.toUpperCase())) {
            lblErrorMaLoaiTau.setText("⚠ Mã loại tàu phải viết HOA");
            txtMaLoaiTau.setBackground(new Color(255, 235, 235));
            return;
        }

        // Kiểm tra độ dài hợp lệ (2-10 ký tự)
        if (maLoaiTau.length() < 2 || maLoaiTau.length() > 10) {
            lblErrorMaLoaiTau.setText("⚠ Mã loại tàu phải từ 2-10 ký tự");
            txtMaLoaiTau.setBackground(new Color(255, 235, 235));
            return;
        }

        // Hợp lệ
        lblErrorMaLoaiTau.setText("");
        txtMaLoaiTau.setBackground(Color.WHITE);
    }

    // ==========================================================
    // LOAD DATA
    // ==========================================================
    private void loadData() {
        model.setRowCount(0);
        danhSachTau = dao.getAll();

        for (Tau t : danhSachTau) {
            model.addRow(new Object[]{
                    t.getMaTau(),
                    t.getTenTau(),
                    t.getLoaiTau(),
                    t.isTrangThai() ? "Sẵn sàng" : "Bảo trì"
            });
        }

        // ✅ luôn chuẩn bị mã mới kế tiếp sau khi load
        resetForm();
    }


    // ==========================================================
    // FILL FORM FROM TABLE
    // ==========================================================
    private void fillFormFromTable() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        txtMaTau.setText(table.getValueAt(row, 0).toString());
        txtMaTau.setForeground(Color.BLACK);

        
        txtTenTau.setForeground(Color.BLACK);
        txtTenTau.setText(table.getValueAt(row, 1).toString());
        
        txtMaLoaiTau.setForeground(Color.BLACK);
        txtMaLoaiTau.setText(table.getValueAt(row, 2).toString());
        
        String trangThai = table.getValueAt(row, 3).toString();
        chkTrangThai.setSelected(trangThai.equals("Sẵn sàng"));
    }

    // ==========================================================
    // RESET FORM
    // ==========================================================
    private void resetForm() {
        // ✅ mã tàu auto (max + 1)
        txtMaTau.setText(taoMaTauTuDong());
        txtMaTau.setForeground(Color.BLACK);

        txtTenTau.setForeground(Color.GRAY);
        txtTenTau.setText("Nhập tên tàu...");

        txtMaLoaiTau.setForeground(Color.GRAY);
        txtMaLoaiTau.setText("Vd: SE, TN, HN...");

        chkTrangThai.setSelected(false);

        lblErrorMaTau.setText("");
        lblErrorTenTau.setText("");
        lblErrorMaLoaiTau.setText("");

        txtMaTau.setBackground(new Color(245,245,245));
        txtTenTau.setBackground(Color.WHITE);
        txtMaLoaiTau.setBackground(Color.WHITE);

        // ✅ bỏ chọn để không bị fillFormFromTable đè lại mã cũ
        table.clearSelection();
    }



    // ==========================================================
    // CRUD
    // ==========================================================
    private void addTau() {
        boolean isValid = true;

        // ✅ Mã tàu tự sinh, không validate format từ người dùng nữa
        String maTau = txtMaTau.getText().trim();

        // ===== validate Tên tàu =====
        String tenTau = txtTenTau.getText().trim();
        if (tenTau.isEmpty() || tenTau.equals("Nhập tên tàu...")) {
            lblErrorTenTau.setText("Tên tàu không được để trống!");
            txtTenTau.setBackground(new Color(255, 220, 220));
            isValid = false;
        } else {
            lblErrorTenTau.setText("");
            txtTenTau.setBackground(Color.WHITE);
        }

        // ===== validate Mã loại tàu =====
        String maLoaiTau = txtMaLoaiTau.getText().trim();
        if (maLoaiTau.isEmpty() || maLoaiTau.equals("Vd: SE, TN, HN...")) {
            lblErrorMaLoaiTau.setText("Mã loại tàu không được để trống!");
            txtMaLoaiTau.setBackground(new Color(255, 220, 220));
            isValid = false;
        } else {
            lblErrorMaLoaiTau.setText("");
            txtMaLoaiTau.setBackground(Color.WHITE);
        }

        if (!isValid) return;

        boolean trangThai = chkTrangThai.isSelected();
        Tau tau = new Tau(maTau, tenTau, maLoaiTau, trangThai);

        if (dao.insert(tau)) {
            JOptionPane.showMessageDialog(this, "✔ Thêm tàu thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
            loadData();   // cập nhật danhSachTau
            resetForm();  // sinh mã mới tiếp theo
        } else {
            JOptionPane.showMessageDialog(this, "❌ Lỗi khi thêm tàu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }


    private void updateTau() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn tàu cần cập nhật!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String ma = txtMaTau.getText().trim();
        String ten = txtTenTau.getText().trim();
        String loai = txtMaLoaiTau.getText().trim();
        boolean tt = chkTrangThai.isSelected();

        

        if (ten.isEmpty() || ten.startsWith("Nhập") || ten.length() < 3) {
            JOptionPane.showMessageDialog(this, "Tên tàu không hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (loai.isEmpty() || loai.startsWith("Vd:")) {
            JOptionPane.showMessageDialog(this, "Mã loại tàu không được bỏ trống!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!loai.equals(loai.toUpperCase())) {
            JOptionPane.showMessageDialog(this, "Mã loại tàu phải viết HOA!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (loai.length() < 2 || loai.length() > 10) {
            JOptionPane.showMessageDialog(this, "Mã loại tàu phải từ 2-10 ký tự!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Kiểm tra nếu mã loại tàu chưa tồn tại khi update
        if (daoLoaiTau.getByMa(loai) == null) {
            int confirm = JOptionPane.showConfirmDialog(
                this, 
                "Mã loại tàu '" + loai + "' chưa tồn tại.\nBạn có muốn thêm loại tàu mới này không?",
                "Xác nhận thêm loại tàu",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
            );
            
            if (confirm == JOptionPane.YES_OPTION) {
                // Tự động tạo tên loại tàu từ mã loại tàu
                String tenLoaiTau = "Loại tàu " + loai;
                
                // Thêm loại tàu mới vào database
                if (!daoLoaiTau.insert(loai, tenLoaiTau)) {
                    JOptionPane.showMessageDialog(this, "Không thể thêm loại tàu mới!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } else {
                return; // Người dùng không muốn thêm loại tàu mới
            }
        }

        Tau t = new Tau(ma, ten, loai, tt);

        if (dao.update(t)) {
            JOptionPane.showMessageDialog(this, "✔ Cập nhật thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
            loadData();
            resetForm();
        } else {
            JOptionPane.showMessageDialog(this, "❌ Lỗi khi cập nhật!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteTau() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn tàu cần xóa!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String ma = table.getValueAt(row, 0).toString();
        String ten = table.getValueAt(row, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(
            this, 
            "Bạn có chắc muốn xóa tàu \"" + ten + "\" (Mã: " + ma + ")?",
            "Xác nhận xóa",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            if (dao.delete(ma)) {
                JOptionPane.showMessageDialog(this, "✔ Đã xóa tàu thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                loadData();
                resetForm();
            } else {
                JOptionPane.showMessageDialog(this, "❌ Không thể xóa tàu! Có thể tàu đang được sử dụng.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}