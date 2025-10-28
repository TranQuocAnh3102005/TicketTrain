package panel_quanly;

import java.awt.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import dao.Dao_ChuyenTau;
import dao.Dao_GaTau;
import dao.Dao_LichTrinh;
import entity.ChuyenTau;
import entity.GaTau;
import entity.LichTrinh;

public class Panel_LichTrinh extends JPanel {

    private final Dao_LichTrinh daoLichTrinh = new Dao_LichTrinh();
    private final Dao_GaTau daoGa = new Dao_GaTau();
    private final Dao_ChuyenTau daoChuyenTau = new Dao_ChuyenTau();

    private JTable table;
    private DefaultTableModel model;
    private JTextField txtMaLichTrinh;
    private JComboBox<String> cboGaDi, cboGaDen, cboMaChuyenTau;
    private JCheckBox chkTrangThai;

    private JSpinner spNgayKH, spNgayDen;
    private JComboBox<Integer> cboGioKH, cboPhutKH;
    private JComboBox<Integer> cboGioDen, cboPhutDen;

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public Panel_LichTrinh() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // Panel trái: Form + Bảng
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(Color.WHITE);
        leftPanel.add(createInputPanel(), BorderLayout.CENTER);
        leftPanel.add(createTablePanel(), BorderLayout.SOUTH);

        // Panel phải: bản đồ
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(Color.WHITE);
        JLabel mapLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                try {
                    ImageIcon icon = new ImageIcon(getClass().getResource("/icon/tuyentau.png"));
                    g.drawImage(icon.getImage(), 0, 0, getWidth(), getHeight(), this);
                } catch (Exception e) {
                    g.setColor(Color.LIGHT_GRAY);
                    g.fillRect(0, 0, getWidth(), getHeight());
                    g.setColor(Color.BLACK);
                    g.drawString("Không tìm thấy ảnh bản đồ!", getWidth() / 2 - 70, getHeight() / 2);
                }
            }
        };
        rightPanel.add(mapLabel, BorderLayout.CENTER);

        // SplitPane chia 2 phần
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setDividerLocation(820);
        splitPane.setResizeWeight(0.65);
        splitPane.setOneTouchExpandable(true);
        add(splitPane, BorderLayout.CENTER);

        // Load dữ liệu
        loadGaToComboBox();
        loadChuyenTauToComboBox();
        loadTableData();
    }

    // ====== FORM NHẬP LIỆU ======
    private JPanel createInputPanel() {
        JPanel formPanel = new JPanel(new GridLayout(5, 4, 10, 10));
        formPanel.setBorder(new EmptyBorder(20, 30, 10, 30));
        formPanel.setBackground(Color.WHITE);

        txtMaLichTrinh = new JTextField();
        cboMaChuyenTau = new JComboBox<>();
        cboGaDi = new JComboBox<>();
        cboGaDen = new JComboBox<>();
        chkTrangThai = new JCheckBox("Đang hoạt động");

        // Spinner ngày
        spNgayKH = new JSpinner(new SpinnerDateModel());
        spNgayKH.setEditor(new JSpinner.DateEditor(spNgayKH, "dd/MM/yyyy"));
        spNgayDen = new JSpinner(new SpinnerDateModel());
        spNgayDen.setEditor(new JSpinner.DateEditor(spNgayDen, "dd/MM/yyyy"));

        // Combo giờ & phút
        cboGioKH = new JComboBox<>();
        cboPhutKH = new JComboBox<>();
        fillTimeCombos(cboGioKH, cboPhutKH);
        cboGioDen = new JComboBox<>();
        cboPhutDen = new JComboBox<>();
        fillTimeCombos(cboGioDen, cboPhutDen);

        // ===== Dòng 1 =====
        formPanel.add(new JLabel("Mã lịch trình:"));
        formPanel.add(txtMaLichTrinh);
        txtMaLichTrinh.setEnabled(false); // Không thể nhập, không thể ấn vào

        formPanel.add(new JLabel("Mã chuyến tàu:"));
        formPanel.add(cboMaChuyenTau);

        // ===== Dòng 2 =====
        formPanel.add(new JLabel("Ga đi:"));
        formPanel.add(cboGaDi);
        formPanel.add(new JLabel("Ga đến:"));
        formPanel.add(cboGaDen);

        // ===== Dòng 3 =====
        formPanel.add(new JLabel("Ngày khởi hành:"));
        formPanel.add(spNgayKH);
        formPanel.add(new JLabel("Ngày dự kiến đến:"));
        formPanel.add(spNgayDen);

        // ===== Dòng 4 =====
        formPanel.add(new JLabel("Giờ khởi hành:"));
        formPanel.add(createTimePanel(cboGioKH, cboPhutKH));
        formPanel.add(new JLabel("Giờ dự kiến đến:"));
        formPanel.add(createTimePanel(cboGioDen, cboPhutDen));

        // ===== Nút thao tác =====
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        actionPanel.setBackground(Color.WHITE);
     // Nút Thêm mới (INSERT)
        JButton btnThem = new JButton("Thêm mới");
        btnThem.setPreferredSize(new Dimension(110, 32));
        btnThem.setBackground(new Color(40, 167, 69)); // Xanh lá
        btnThem.setForeground(Color.WHITE);
        btnThem.setFont(new Font("Segoe UI", Font.BOLD, 12));
    

        // Nút Lưu thay đổi (UPDATE)
        JButton btnSua = new JButton("Cập nhập");
        btnSua.setPreferredSize(new Dimension(120, 32));
        btnSua.setBackground(new Color(23, 162, 184)); // Xanh lam
        btnSua.setForeground(Color.WHITE);
        btnSua.setFont(new Font("Segoe UI", Font.BOLD, 12));
      

        // Nút Xóa (DELETE)
        JButton btnXoa = new JButton("Xóa");
        btnXoa.setPreferredSize(new Dimension(100, 32));
        btnXoa.setBackground(new Color(220, 53, 69)); // Đỏ
        btnXoa.setForeground(Color.WHITE);
        btnXoa.setFont(new Font("Segoe UI", Font.BOLD, 12));

        // Nút Làm trống form
        JButton btnLamMoi = new JButton("Làm trống");
        btnLamMoi.setPreferredSize(new Dimension(110, 32));
        btnLamMoi.setBackground(new Color(108, 117, 125)); // Xám
        btnLamMoi.setForeground(Color.WHITE);
        btnLamMoi.setFont(new Font("Segoe UI", Font.BOLD, 12));

        btnThem.addActionListener(e -> themLichTrinh());
        btnSua.addActionListener(e -> suaLichTrinh());
        btnXoa.addActionListener(e -> xoaLichTrinh());
        btnLamMoi.addActionListener(e -> lamMoi());

        actionPanel.add(btnThem);
        actionPanel.add(btnSua);
        actionPanel.add(btnXoa);
        actionPanel.add(btnLamMoi);
        actionPanel.add(chkTrangThai);

        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(Color.WHITE);
        container.add(formPanel, BorderLayout.CENTER);
        container.add(actionPanel, BorderLayout.SOUTH);
        return container;
    }

    // ====== BẢNG ======
    private JScrollPane createTablePanel() {
        String[] columns = {"Mã lịch trình", "Mã chuyến tàu", "Ga đi", "Ga đến", "Khởi hành", "Dự kiến đến", "Trạng thái"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        table.setRowHeight(26);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

        table.getSelectionModel().addListSelectionListener(e -> fillFormFromTable());

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(0, 270));
        scrollPane.setBorder(BorderFactory.createTitledBorder("Danh sách lịch trình"));
        return scrollPane;
    }

    // ====== COMBO GIỜ/PHÚT ======
    private JPanel createTimePanel(JComboBox<Integer> gio, JComboBox<Integer> phut) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        p.setBackground(Color.WHITE);
        p.add(gio);
        p.add(new JLabel(":"));
        p.add(phut);
        return p;
    }

    private void fillTimeCombos(JComboBox<Integer> cboGio, JComboBox<Integer> cboPhut) {
        for (int h = 0; h < 24; h++) cboGio.addItem(h);
        for (int m = 0; m < 60; m += 5) cboPhut.addItem(m);
        cboGio.setSelectedItem(Calendar.getInstance().get(Calendar.HOUR_OF_DAY));
        cboPhut.setSelectedItem(0);
    }

    // ====== LOAD DỮ LIỆU ======
    private void loadGaToComboBox() {
        cboGaDi.removeAllItems();
        cboGaDen.removeAllItems();
        List<GaTau> list = daoGa.getAll();
        for (GaTau ga : list) {
            if (ga.isTrangThaiGa()) {
                cboGaDi.addItem(ga.getTenGa());
                cboGaDen.addItem(ga.getTenGa());
            }
        }
    }
    
    private String generateMaLichTrinh() {
        List<LichTrinh> list = daoLichTrinh.getAll(); // Lấy tất cả lịch trình
        int max = 0;

        for (LichTrinh lt : list) {
            String ma = lt.getMaLichTrinh();
            if (ma.startsWith("LT")) {
                try {
                    int num = Integer.parseInt(ma.substring(2));
                    if (num > max) max = num;
                } catch (NumberFormatException e) {
                    // Bỏ qua nếu không parse được
                }
            }
        }

        // Tăng số lên 1
        int next = max + 1;
        return String.format("LT%03d", next); // LT001, LT002,...
    }


    private void loadChuyenTauToComboBox() {
        cboMaChuyenTau.removeAllItems();
        List<ChuyenTau> list = daoChuyenTau.getAll();
        for (ChuyenTau ct : list) {
            if (ct.isTrangThai()) {
                cboMaChuyenTau.addItem(ct.getMaChuyenTau());
            }
        }
    }

    private void loadTableData() {
        model.setRowCount(0);
        List<LichTrinh> list = daoLichTrinh.getAll();
        LocalDateTime now = LocalDateTime.now();

        for (LichTrinh lt : list) {
            // Chỉ lấy lịch trình có thời gian khởi hành <= hiện tại
            if (lt.getThoiGianKhoiHanh().isAfter(now)) {
                continue; // bỏ qua những lịch trình tương lai
            }

            // Lấy tên chuyến tàu
            String tenChuyenTau = "";
            if (lt.getMaChuyenTau() != null) {
                ChuyenTau ct = daoChuyenTau.getByMa(lt.getMaChuyenTau());
                if (ct != null) tenChuyenTau = ct.getTenChuyenTau();
            }

            // Lấy tên ga đi và ga đến
            String tenGaDi = "";
            String tenGaDen = "";
            if (lt.getGaDi() != null) {
                tenGaDi = daoGa.getTenGaByMa(lt.getGaDi());
            }
            if (lt.getGaDen() != null) {
                tenGaDen = daoGa.getTenGaByMa(lt.getGaDen());
            }

            model.addRow(new Object[]{
                lt.getMaLichTrinh(),
                tenChuyenTau,
                tenGaDi,
                tenGaDen,
                lt.getThoiGianKhoiHanh().format(formatter),
                lt.getThoiGianDuKienDen().format(formatter),
                lt.isTrangThai() ? "Đang chạy" : "Ngừng"
            });
        }
    }



    // ====== HÀNH ĐỘNG ======
 // ====== HÀNH ĐỘNG ======
    private void themLichTrinh() {
        try {
            // Tự động sinh mã lịch trình
            String maLT = generateMaLichTrinh();

            if (cboMaChuyenTau.getSelectedIndex() == -1) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn mã chuyến tàu!");
                return;
            }
            if (cboGaDi.getSelectedIndex() == -1 || cboGaDen.getSelectedIndex() == -1) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn đầy đủ ga đi và ga đến!");
                return;
            }
            if (cboGaDi.getSelectedItem().equals(cboGaDen.getSelectedItem())) {
                JOptionPane.showMessageDialog(this, "Ga đi và ga đến không được trùng nhau!");
                return;
            }

            LocalDateTime tgKH = getDateTime(spNgayKH, cboGioKH, cboPhutKH);
            LocalDateTime tgDen = getDateTime(spNgayDen, cboGioDen, cboPhutDen);
            if (!tgDen.isAfter(tgKH)) {
                JOptionPane.showMessageDialog(this, "Thời gian dự kiến đến phải sau thời gian khởi hành!");
                return;
            }

            String tenGaDi = cboGaDi.getSelectedItem().toString(); // mã ga
            String tenGaDen = cboGaDen.getSelectedItem().toString();

            // Lấy mã ga từ tên
            String maGaDi = daoGa.getMaGaByTenGa(tenGaDi);
            String maGaDen = daoGa.getMaGaByTenGa(tenGaDen);
            LichTrinh lt = new LichTrinh(
                maLT,
                cboMaChuyenTau.getSelectedItem().toString(),
                maGaDi,
                maGaDen,
                tgKH,
                tgDen,
                chkTrangThai.isSelected()
            );


            daoLichTrinh.insert(lt);
            loadTableData();
            lamMoi();
            JOptionPane.showMessageDialog(this, "Thêm lịch trình thành công với mã: " + maLT);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi khi thêm: " + ex.getMessage());
        }
    }


    private void suaLichTrinh() {
        try {
            String maLT = txtMaLichTrinh.getText().trim();
            if (maLT.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập mã lịch trình cần cập nhật!");
                return;
            }

            // Kiểm tra tồn tại
            if (daoLichTrinh.getById(maLT) == null) {
                JOptionPane.showMessageDialog(this, "Mã lịch trình không tồn tại!");
                return;
            }

            if (cboMaChuyenTau.getSelectedIndex() == -1 ||
                cboGaDi.getSelectedIndex() == -1 ||
                cboGaDen.getSelectedIndex() == -1) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn đủ thông tin chuyến tàu và ga!");
                return;
            }
            if (cboGaDi.getSelectedItem().equals(cboGaDen.getSelectedItem())) {
                JOptionPane.showMessageDialog(this, "Ga đi và ga đến không được trùng!");
                return;
            }

            LocalDateTime tgKH = getDateTime(spNgayKH, cboGioKH, cboPhutKH);
            LocalDateTime tgDen = getDateTime(spNgayDen, cboGioDen, cboPhutDen);
            if (!tgDen.isAfter(tgKH)) {
                JOptionPane.showMessageDialog(this, "Thời gian đến phải sau khởi hành!");
                return;
            }

            LichTrinh lt = new LichTrinh(
                    maLT,
                    cboMaChuyenTau.getSelectedItem().toString(),
                    cboGaDi.getSelectedItem().toString(),
                    cboGaDen.getSelectedItem().toString(),
                    tgKH,
                    tgDen,
                    chkTrangThai.isSelected()
            );

            daoLichTrinh.update(lt);
            loadTableData();
            lamMoi();
            JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi khi cập nhật: " + ex.getMessage());
        }
    }

    private void xoaLichTrinh() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "⚠️ Vui lòng chọn lịch trình cần xóa!");
            return;
        }

        String maLT = model.getValueAt(row, 0).toString();
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc muốn xóa lịch trình " + maLT + " không?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                daoLichTrinh.delete(maLT);
                loadTableData();
                lamMoi();
                JOptionPane.showMessageDialog(this, "🗑️ Xóa thành công!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "❌ Lỗi khi xóa: " + ex.getMessage());
            }
        }
    }


    private void fillFormFromTable() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        Object val0 = model.getValueAt(row, 0);
        Object val1 = model.getValueAt(row, 1);
        Object val2 = model.getValueAt(row, 2);
        Object val3 = model.getValueAt(row, 3);

        txtMaLichTrinh.setText(val0 != null ? val0.toString() : "");
        cboMaChuyenTau.setSelectedItem(val1 != null ? val1.toString() : "");
        cboGaDi.setSelectedItem(val2 != null ? val2.toString() : "");
        cboGaDen.setSelectedItem(val3 != null ? val3.toString() : "");
    }


    private void lamMoi() {
        txtMaLichTrinh.setText(generateMaLichTrinh());
        cboMaChuyenTau.setSelectedIndex(-1);
        cboGaDi.setSelectedIndex(-1);
        cboGaDen.setSelectedIndex(-1);
        chkTrangThai.setSelected(false);
        table.clearSelection();
    }


    private LocalDateTime getDateTime(JSpinner dateSpinner, JComboBox<Integer> gio, JComboBox<Integer> phut) {
        Date date = (Date) dateSpinner.getValue();
        LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        int h = (int) gio.getSelectedItem();
        int m = (int) phut.getSelectedItem();
        return LocalDateTime.of(localDate, LocalTime.of(h, m));
    }
}
