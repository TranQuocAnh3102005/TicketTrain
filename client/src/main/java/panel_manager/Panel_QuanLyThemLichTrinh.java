package panel_manager;

import java.awt.*;
import java.sql.Timestamp;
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
import dao.Dao_ChiTietTuyenDuong;
import dto.ChiTietTuyenDuong;
import dto.ChuyenTau;
import dto.LichTrinh;
import panel_menu.Panel_MainForm;

public class Panel_QuanLyThemLichTrinh extends JPanel {
    private Panel_MainForm main;
    // DAO
    private final Dao_LichTrinh daoLichTrinh = new Dao_LichTrinh();
    private final Dao_GaTau daoGa = new Dao_GaTau();
    private final Dao_ChuyenTau daoChuyenTau = new Dao_ChuyenTau();
    private final Dao_ChiTietTuyenDuong daoTuyen = new Dao_ChiTietTuyenDuong();

    // Components
    private JTable table;                     // bảng lịch trình
    private DefaultTableModel model;

    private JTable tableTuyen;                // bảng tuyến đường
    private DefaultTableModel modelTuyen;

    private JTextField txtMaLichTrinh;
    private JComboBox<String> cboMaChuyenTau, cboGaDi, cboGaDen;
    private JCheckBox chkTrangThai;

    // Thay đổi tên biến
    private JComboBox<String> cboMaTauChuaCoLichTrinh;
    private JLabel lblMaTauChua;
    private JPanel pnlMaTauChua;
    private JButton btnRefreshMaTau;
    
    private JSpinner spNgayKH, spNgayDen;
    private JComboBox<Integer> cboGioKH, cboPhutKH, cboGioDen, cboPhutDen;

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public Panel_QuanLyThemLichTrinh(Panel_MainForm main) {
        this.main = main;
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(Color.WHITE);
        leftPanel.add(createTablePanel(), BorderLayout.CENTER);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(Color.WHITE);
        rightPanel.add(createInputPanel(), BorderLayout.NORTH);
        rightPanel.add(createRoutePanel(), BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setDividerLocation(900);
        splitPane.setResizeWeight(0.65);
        splitPane.setOneTouchExpandable(true);

        add(splitPane, BorderLayout.CENTER);

        loadChuyenTauToComboBox();
        loadGaToComboBox();
        loadMaTauChuaCoLichTrinh();
        loadTableData();
        txtMaLichTrinh.setText(generateMaLichTrinh());
    }

    // ===== PANEL NHẬP LIỆU =====
    private JPanel createInputPanel() {

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new EmptyBorder(15, 20, 10, 20));
        formPanel.setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        txtMaLichTrinh = new JTextField(15);
        txtMaLichTrinh.setEnabled(false);

        cboMaChuyenTau = new JComboBox<>();
        cboMaChuyenTau.setPreferredSize(new Dimension(150, 25));
        
        cboGaDi = new JComboBox<>();
        cboGaDi.setPreferredSize(new Dimension(150, 25));
        
        cboGaDen = new JComboBox<>();
        cboGaDen.setPreferredSize(new Dimension(150, 25));
        
        // ComboBox mã tàu chưa có lịch trình
        cboMaTauChuaCoLichTrinh = new JComboBox<>();
        cboMaTauChuaCoLichTrinh.setPreferredSize(new Dimension(120, 25));

        chkTrangThai = new JCheckBox("Đang hoạt động");

        // Date pickers
        spNgayKH = new JSpinner(new SpinnerDateModel());
        spNgayKH.setEditor(new JSpinner.DateEditor(spNgayKH, "dd/MM/yyyy"));
        spNgayKH.setPreferredSize(new Dimension(150, 25));

        spNgayDen = new JSpinner(new SpinnerDateModel());
        spNgayDen.setEditor(new JSpinner.DateEditor(spNgayDen, "dd/MM/yyyy"));
        spNgayDen.setPreferredSize(new Dimension(150, 25));

        // Time combos
        cboGioKH = new JComboBox<>();
        cboPhutKH = new JComboBox<>();
        cboGioDen = new JComboBox<>();
        cboPhutDen = new JComboBox<>();
        fillTimeCombos(cboGioKH, cboPhutKH);
        fillTimeCombos(cboGioDen, cboPhutDen);

        // ADD COMPONENTS với GridBagLayout
        int row = 0;
        
        // Row 0: Mã lịch trình
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        formPanel.add(new JLabel("Mã lịch trình:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        formPanel.add(txtMaLichTrinh, gbc);
        
        gbc.gridx = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Mã chuyến tàu:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        formPanel.add(cboMaChuyenTau, gbc);
        
        row++;
        
        // Row 1: Mã tàu chưa có lịch trình
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        lblMaTauChua = new JLabel("Mã tàu chưa có LT:");
        lblMaTauChua.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblMaTauChua.setForeground(new Color(231, 76, 60));
        formPanel.add(lblMaTauChua, gbc);
        
        gbc.gridx = 1; gbc.weightx = 1;
        pnlMaTauChua = new JPanel(new FlowLayout(FlowLayout.LEFT, 3, 0));
        pnlMaTauChua.setBackground(Color.WHITE);
        btnRefreshMaTau = new JButton("🔄");
        btnRefreshMaTau.setPreferredSize(new Dimension(35, 25));
        btnRefreshMaTau.setToolTipText("Làm mới danh sách");
        btnRefreshMaTau.addActionListener(e -> loadMaTauChuaCoLichTrinh());
        pnlMaTauChua.add(cboMaTauChuaCoLichTrinh);
        pnlMaTauChua.add(btnRefreshMaTau);
        formPanel.add(pnlMaTauChua, gbc);
        
        gbc.gridx = 2; gbc.gridx = 3; gbc.weightx = 0;
        formPanel.add(new JPanel(), gbc); // Empty panel
        
        row++;
        
        // Row 2: Ga đi và Ga đến
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        formPanel.add(new JLabel("Ga đi:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        formPanel.add(cboGaDi, gbc);
        
        gbc.gridx = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Ga đến:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        formPanel.add(cboGaDen, gbc);
        
        row++;
        
        // Row 3: Ngày khởi hành và Ngày đến
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        formPanel.add(new JLabel("Ngày khởi hành:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        formPanel.add(spNgayKH, gbc);
        
        gbc.gridx = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Ngày dự kiến đến:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        formPanel.add(spNgayDen, gbc);
        
        row++;
        
        // Row 4: Giờ khởi hành và Giờ đến
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        formPanel.add(new JLabel("Giờ khởi hành:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        formPanel.add(createTimePanel(cboGioKH, cboPhutKH), gbc);
        
        gbc.gridx = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Giờ dự kiến đến:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        formPanel.add(createTimePanel(cboGioDen, cboPhutDen), gbc);

        // EVENTS
        cboMaChuyenTau.addActionListener(e -> updateGaTheoChuyenTau());
        cboMaTauChuaCoLichTrinh.addActionListener(e -> chonMaTauChuaCoLichTrinh());
        cboGaDi.addActionListener(e -> loadRoute());
        cboGaDen.addActionListener(e -> loadRoute());

        // Action panel
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        actionPanel.setBackground(Color.WHITE);

        JButton btnThem = new JButton("Thêm mới");
        btnThem.addActionListener(e -> themLichTrinh());

        JButton btnSua = new JButton("Cập nhật");
        btnSua.addActionListener(e -> suaLichTrinh());

        JButton btnXoa = new JButton("Xóa");
        btnXoa.addActionListener(e -> xoaLichTrinh());

        JButton btnLamMoi = new JButton("Làm mới");
        btnLamMoi.addActionListener(e -> lamMoi());
        
        JButton btnQuayLai = new JButton("Quay Lại ←");
        btnQuayLai.addActionListener(e -> main.show(new Panel_DanhSachLichTrinh(main)));

        for (JButton b : Arrays.asList(btnThem, btnSua, btnXoa, btnLamMoi, btnQuayLai)) {
            b.setFont(new Font("Segoe UI", Font.BOLD, 11));
            b.setForeground(Color.WHITE);
            b.setPreferredSize(new Dimension(95, 30));
        }

        btnThem.setBackground(new Color(46, 204, 113));
        btnSua.setBackground(new Color(243, 156, 18));
        btnXoa.setBackground(new Color(231, 76, 60));
        btnLamMoi.setBackground(new Color(127, 140, 141));
        btnQuayLai.setBackground(new Color(241, 196, 15));
        btnQuayLai.setForeground(Color.BLACK);

        actionPanel.add(btnThem);
        actionPanel.add(btnSua);
        actionPanel.add(btnXoa);
        actionPanel.add(btnLamMoi);
        actionPanel.add(chkTrangThai);
        actionPanel.add(btnQuayLai);

        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(Color.WHITE);
        container.add(formPanel, BorderLayout.CENTER);
        container.add(actionPanel, BorderLayout.SOUTH);

        return container;
    }

    // ===== LOAD MÃ TÀU CHƯA CÓ LỊCH TRÌNH =====
    private void loadMaTauChuaCoLichTrinh() {
        cboMaTauChuaCoLichTrinh.removeAllItems();

        String maCT = (String) cboMaChuyenTau.getSelectedItem();
        if (maCT == null) return;

        ChuyenTau ct = daoChuyenTau.getByMa(maCT);
        if (ct == null) return;

        String maGaDi = ct.getGaDi();

        Timestamp tgKH = Timestamp.valueOf(
                getDateTime(spNgayKH, cboGioKH, cboPhutKH)
        );
        Timestamp tgDen = Timestamp.valueOf(
                getDateTime(spNgayDen, cboGioDen, cboPhutDen)
        );

        List<String> dsMaTau = daoLichTrinh.getAllMaTauDangHoatDong();

        cboMaTauChuaCoLichTrinh.addItem("-- Chọn mã tàu --");

        for (String maTau : dsMaTau) {
            boolean biTrung = daoLichTrinh.isTauBiTrungLich(
                    maTau, maGaDi, tgKH, tgDen
            );
            if (!biTrung) {
                cboMaTauChuaCoLichTrinh.addItem(maTau);
            }
        }

        // Ẩn nếu không có tàu hợp lệ
        boolean coTau = cboMaTauChuaCoLichTrinh.getItemCount() > 1;
        lblMaTauChua.setVisible(coTau);
        pnlMaTauChua.setVisible(coTau);
    }

    
    // ===== CHỌN MÃ TÀU CHƯA CÓ LỊCH TRÌNH =====
    private void chonMaTauChuaCoLichTrinh() {
        String maTau = (String) cboMaTauChuaCoLichTrinh.getSelectedItem();
        
        if (maTau == null || maTau.equals("-- Chọn mã tàu --") || 
            maTau.contains("Không có")) {
            return;
        }
        
        // ✅ Tìm chuyến tàu KHÔNG CẦN mã tàu nữa - chỉ cần hiển thị danh sách chuyến tàu
        // Vì ChuyenTau không còn maTau, ta chỉ hiển thị thông báo
        JOptionPane.showMessageDialog(this, 
            "Đã chọn mã tàu: " + maTau + "\n\n" +
            "⚠️ Lưu ý: Bạn cần chọn mã chuyến tàu (CT...) để tạo lịch trình.\n" +
            "Mã tàu này sẽ tự động được gắn vào lịch trình.",
            "Thông báo", 
            JOptionPane.INFORMATION_MESSAGE);
    }

    // ===== PANEL BẢNG LỊCH TRÌNH =====
    private JScrollPane createTablePanel() {

        String[] cols = {"Mã lịch trình", "Mã chuyến tàu", "Mã tàu", "Ga đi", "Ga đến", "Khởi hành", "Dự kiến đến", "Trạng thái"};
        model = new DefaultTableModel(cols, 0);

        table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(52, 152, 219));
        table.getTableHeader().setForeground(Color.WHITE);

        table.getSelectionModel().addListSelectionListener(e -> fillFormFromTable());

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(52, 152, 219), 2), 
            "Danh sách lịch trình",
            javax.swing.border.TitledBorder.LEFT,
            javax.swing.border.TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 14)
        ));

        return scroll;
    }

    // ===== PANEL LỘ TRÌNH TUYẾN =====
    private JScrollPane createRoutePanel() {

        String[] cols = {"STT", "Mã ga", "Tên ga"};
        modelTuyen = new DefaultTableModel(cols, 0);

        tableTuyen = new JTable(modelTuyen);
        tableTuyen.setRowHeight(26);
        tableTuyen.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tableTuyen.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        tableTuyen.getTableHeader().setBackground(new Color(155, 89, 182));
        tableTuyen.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(tableTuyen);
        scroll.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(155, 89, 182), 2),
            "Tuyến đường đi qua",
            javax.swing.border.TitledBorder.LEFT,
            javax.swing.border.TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 13)
        ));
        scroll.setPreferredSize(new Dimension(0, 200));

        return scroll;
    }

    // ===== HIỆN GA THEO MÃ CHUYẾN TÀU =====
 // ===== HIỆN GA THEO MÃ CHUYẾN TÀU =====
    private void updateGaTheoChuyenTau() {

        String maCT = (String) cboMaChuyenTau.getSelectedItem();
        if (maCT == null) return;

        ChuyenTau ct = daoChuyenTau.getByMa(maCT);
        if (ct == null) return;

        String maGaDi  = ct.getGaDi();
        String maGaDen = ct.getGaDen();

        String tenGaDi  = daoGa.getTenGaByMa(maGaDi);
        String tenGaDen = daoGa.getTenGaByMa(maGaDen);

        boolean gaDiHoatDong  = daoGa.isGaHoatDong(maGaDi);
        boolean gaDenHoatDong = daoGa.isGaHoatDong(maGaDen);

        // Nếu có ga không hoạt động -> hiện cảnh báo + không hiển thị lịch trình
        if (!gaDiHoatDong || !gaDenHoatDong) {
            StringBuilder sb = new StringBuilder();
            sb.append("Không thể hiển thị lịch trình cho chuyến ").append(maCT).append(" vì:\n\n");
            if (!gaDiHoatDong) {
                sb.append("- Ga đi: ").append(tenGaDi)
                  .append(" (").append(maGaDi).append(") đang NGỪNG hoạt động.\n");
            }
            if (!gaDenHoatDong) {
                sb.append("- Ga đến: ").append(tenGaDen)
                  .append(" (").append(maGaDen).append(") đang NGỪNG hoạt động.\n");
            }
            sb.append("\nVui lòng chọn chuyến tàu khác hoặc kích hoạt lại ga trong hệ thống.");

            JOptionPane.showMessageDialog(
                    this,
                    sb.toString(),
                    "Ga không hoạt động",
                    JOptionPane.WARNING_MESSAGE
            );

            // Xoá chọn và xoá tuyến đường
            cboGaDi.setSelectedIndex(-1);
            cboGaDen.setSelectedIndex(-1);
            modelTuyen.setRowCount(0);
            return;
        }

        // Nếu cả 2 ga đều đang hoạt động -> set bình thường
        ensureComboContains(cboGaDi, tenGaDi);
        ensureComboContains(cboGaDen, tenGaDen);

        cboGaDi.setSelectedItem(tenGaDi);
        cboGaDen.setSelectedItem(tenGaDen);

        // Load tuyến luôn nếu muốn
        loadRoute();
    }
    private void ensureComboContains(JComboBox<String> combo, String value) {
        if (value == null) return;
        ComboBoxModel<String> model = combo.getModel();
        boolean found = false;
        for (int i = 0; i < model.getSize(); i++) {
            if (value.equals(model.getElementAt(i))) {
                found = true;
                break;
            }
        }
        if (!found) {
            combo.addItem(value);
        }
    }


    // ===== LOAD LỘ TRÌNH =====
    private void loadRoute() {

        String gaDi = daoGa.getMaGaByTenGa((String) cboGaDi.getSelectedItem());
        String gaDen = daoGa.getMaGaByTenGa((String) cboGaDen.getSelectedItem());

        if (gaDi == null || gaDen == null) return;

        String maTuyen = daoTuyen.findTuyen(gaDi, gaDen);
        if (maTuyen == null) {
            modelTuyen.setRowCount(0);
            return;
        }

        int thuTuDi = daoTuyen.getThuTu(maTuyen, gaDi);
        int thuTuDen = daoTuyen.getThuTu(maTuyen, gaDen);

        if (thuTuDi == -1 || thuTuDen == -1) return;

        List<ChiTietTuyenDuong> listGa = daoTuyen.getListGa(maTuyen, thuTuDi, thuTuDen);

        modelTuyen.setRowCount(0);

        int stt = 1;
        for (ChiTietTuyenDuong cttd : listGa) {
            modelTuyen.addRow(new Object[]{
                    stt++,
                    cttd.getMaGa(),
                    daoGa.getTenGaByMa(cttd.getMaGa())
            });
        }
    }

    // ===== CRUD =====
 // ================= CRUD =================
    private void themLichTrinh() {
        try {
            String maLT = generateMaLichTrinh();
            String maCT = (String) cboMaChuyenTau.getSelectedItem();

            String maTau = (String) cboMaTauChuaCoLichTrinh.getSelectedItem();
            if (maTau == null || maTau.equals("-- Chọn mã tàu --")) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn mã tàu!");
                return;
            }

            Timestamp tgKH = Timestamp.valueOf(
                    getDateTime(spNgayKH, cboGioKH, cboPhutKH)
            );
            Timestamp tgDen = Timestamp.valueOf(
                    getDateTime(spNgayDen, cboGioDen, cboPhutDen)
            );

            // ===== Rule 1: KH sau hiện tại 80 ngày =====
            LocalDateTime nowPlus80 = LocalDateTime.now().plusDays(80);
            if (tgKH.toLocalDateTime().isBefore(nowPlus80)) {
                JOptionPane.showMessageDialog(
                    this,
                    "🚫 Ngày khởi hành phải sau ngày hiện tại ít nhất 80 ngày!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            // ===== Rule 2: Ngày đến > ngày KH =====
            if (!tgDen.toLocalDateTime().isAfter(tgKH.toLocalDateTime())) {
                JOptionPane.showMessageDialog(
                    this,
                    "🚫 Ngày dự kiến đến phải sau ngày khởi hành!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            ChuyenTau ct = daoChuyenTau.getByMa(maCT);
            if (ct == null) {
                JOptionPane.showMessageDialog(
                    this,
                    "🚫 Chuyến tàu không tồn tại!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
                );
                return;
            }
            String gaDi = ct.getGaDi();
            String gaDen = ct.getGaDen();

            // ===== Rule 3: Ga đi ≠ Ga đến =====
            if (gaDi.equalsIgnoreCase(gaDen)) {
                JOptionPane.showMessageDialog(
                    this,
                    "🚫 Ga đến không được trùng ga đi!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            // ===== Rule 4: Không trùng tàu =====
            boolean trungTau = daoLichTrinh.isTauTrungChuyenTauCungThoiDiem(
                    maTau, maCT, tgKH
            );

            if (trungTau) {
                JOptionPane.showMessageDialog(
                    this,
                    "🚫 Tàu này đang chạy lịch trình khác tại cùng thời điểm!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            // ===== INSERT (mặc định TRUE = chưa chạy) =====
            LichTrinh lt = new LichTrinh(
                    maLT,
                    maCT,
                    maTau,
                    tgKH,
                    tgDen,
                    true
            );

            daoLichTrinh.insert(lt);

            loadTableData();
            loadMaTauChuaCoLichTrinh();
            lamMoi();

            JOptionPane.showMessageDialog(this, "✅ Thêm lịch trình thành công!");

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi thêm lịch trình!");
        }
    }


    private void suaLichTrinh() {
        try {
            String maLT = txtMaLichTrinh.getText();
            String maCT = (String) cboMaChuyenTau.getSelectedItem();

            LichTrinh ltCu = daoLichTrinh.getById(maLT);
            if (ltCu == null) {
                JOptionPane.showMessageDialog(this, "Không tìm thấy lịch trình!");
                return;
            }

            String maTau = ltCu.getMaTau();

            Timestamp tgKH = Timestamp.valueOf(getDateTime(spNgayKH, cboGioKH, cboPhutKH));
            Timestamp tgDen = Timestamp.valueOf(getDateTime(spNgayDen, cboGioDen, cboPhutDen));

            // ===== Rule 80 ngày =====
            if (tgKH.toLocalDateTime().isBefore(LocalDateTime.now().plusDays(80))) {
                JOptionPane.showMessageDialog(this,
                    "🚫 Ngày khởi hành phải sau hiện tại 80 ngày!",
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // ===== Rule ngày đến =====
            if (!tgDen.toLocalDateTime().isAfter(tgKH.toLocalDateTime())) {
                JOptionPane.showMessageDialog(this,
                    "🚫 Ngày đến phải sau ngày khởi hành!",
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // ===== Rule trùng tàu (trừ chính nó) =====
            boolean trungTau = daoLichTrinh.isTauBiTrungThoiDiemExclude(
                maTau, tgKH, maLT
            );

            if (trungTau) {
                JOptionPane.showMessageDialog(this,
                    "🚫 Tàu đang được dùng cho lịch trình khác!",
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            LichTrinh lt = new LichTrinh(
                    maLT,
                    maCT,
                    maTau,
                    tgKH,
                    tgDen,
                    chkTrangThai.isSelected()
            );

            daoLichTrinh.update(lt);

            loadTableData();
            lamMoi();
            JOptionPane.showMessageDialog(this, "✅ Cập nhật thành công!");

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi cập nhật!");
        }
    }


    private void xoaLichTrinh() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Chọn lịch trình cần xóa!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Bạn có chắc muốn xóa?",
            "Xác nhận",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            String maLT = model.getValueAt(row, 0).toString();
            daoLichTrinh.delete(maLT);
            loadTableData();
            loadMaTauChuaCoLichTrinh();
            lamMoi();
        }
    }


    // ===== FILL FORM =====
    private void fillFormFromTable() {

        int row = table.getSelectedRow();
        if (row == -1) return;

        txtMaLichTrinh.setText(model.getValueAt(row, 0).toString());
        cboMaChuyenTau.setSelectedItem(model.getValueAt(row, 1).toString());

        cboGaDi.setSelectedItem(model.getValueAt(row, 3).toString());
        cboGaDen.setSelectedItem(model.getValueAt(row, 4).toString());
    }

    // ===== UTILS =====
    private void loadTableData() {
        model.setRowCount(0);

        List<LichTrinh> list = daoLichTrinh.getLTToday();
        LocalDate today = LocalDate.now();

        for (LichTrinh lt : list) {

            ChuyenTau ct = daoChuyenTau.getByMa(lt.getMaChuyenTau());
            if (ct == null) continue;

            String tenGaDi = daoGa.getTenGaByMa(ct.getGaDi());
            String tenGaDen = daoGa.getTenGaByMa(ct.getGaDen());

            LocalDate ngayKH = lt.getThoiGianKhoiHanh()
                    .toLocalDateTime()
                    .toLocalDate();

            // ✅ LẤY maTau TỪ LichTrinh
            String maTau = lt.getMaTau();

            // ✅ LOGIC TRẠNG THÁI CHUẨN
            String trangThai;
            if (!lt.isTrangThai()) {
                trangThai = "Đã chạy";
            } else if (ngayKH.isAfter(today)) {
                trangThai = "Chưa chạy";
            } else {
                trangThai = "Đang chạy";
            }

            // ✅ ADD ĐÚNG CHUỖI TRẠNG THÁI
            model.addRow(new Object[]{
                    lt.getMaLichTrinh(),
                    lt.getMaChuyenTau(),
                    maTau,
                    tenGaDi,
                    tenGaDen,
                    lt.getThoiGianKhoiHanh().toLocalDateTime().format(formatter),
                    lt.getThoiGianDuKienDen().toLocalDateTime().format(formatter),
                    trangThai   // 🔥 SỬA Ở ĐÂY
            });
        }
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

    private void loadGaToComboBox() {
        cboGaDi.removeAllItems();
        cboGaDen.removeAllItems();

        List<String> dsGa = daoGa.getTenGaList();
        for (String ga : dsGa) {
            cboGaDi.addItem(ga);
            cboGaDen.addItem(ga);
        }

        cboGaDi.setSelectedIndex(-1);
        cboGaDen.setSelectedIndex(-1);
    }

    private String generateMaLichTrinh() {
        List<LichTrinh> list = daoLichTrinh.getAll();
        int max = 0;
        for (LichTrinh lt : list) {
            if (lt.getMaLichTrinh().startsWith("LT")) {
                try {
                    int num = Integer.parseInt(lt.getMaLichTrinh().substring(2));
                    if (num > max) max = num;
                } catch (Exception ignored) {}
            }
        }
        return String.format("LT%03d", max + 1);
    }

    private LocalDateTime getDateTime(JSpinner dateSpinner, JComboBox<Integer> gio, JComboBox<Integer> phut) {
        Date date = (Date) dateSpinner.getValue();
        LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        int h = (int) gio.getSelectedItem();
        int m = (int) phut.getSelectedItem();
        return LocalDateTime.of(localDate, LocalTime.of(h, m));
    }

    private JPanel createTimePanel(JComboBox<Integer> gio, JComboBox<Integer> phut) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 3, 0));
        p.setBackground(Color.WHITE);
        gio.setPreferredSize(new Dimension(55, 25));
        phut.setPreferredSize(new Dimension(55, 25));
        p.add(gio);
        p.add(new JLabel(":"));
        p.add(phut);
        return p;
    }

    private void fillTimeCombos(JComboBox<Integer> cboGio, JComboBox<Integer> cboPhut) {
        // Xóa dữ liệu cũ (phòng trường hợp gọi lại hàm nhiều lần)
        cboGio.removeAllItems();
        cboPhut.removeAllItems();

        // Thêm giờ từ 0 -> 23
        for (int h = 0; h < 24; h++) {
            cboGio.addItem(h);
        }

        // Thêm phút: 0, 5, 10, ..., 55
        for (int m = 0; m < 60; m += 5) {
            cboPhut.addItem(m);
        }

        // Chọn mặc định 00:00
        if (cboGio.getItemCount() > 0) cboGio.setSelectedIndex(0);
        if (cboPhut.getItemCount() > 0) cboPhut.setSelectedIndex(0);
    }


    private void lamMoi() {
        txtMaLichTrinh.setText(generateMaLichTrinh());
        cboMaChuyenTau.setSelectedIndex(-1);
        if (cboMaTauChuaCoLichTrinh.getItemCount() > 0) {
            cboMaTauChuaCoLichTrinh.setSelectedIndex(0);
        }
        cboGaDi.setSelectedIndex(-1);
        cboGaDen.setSelectedIndex(-1);
        chkTrangThai.setSelected(false);
        modelTuyen.setRowCount(0);
        table.clearSelection();
    }
}