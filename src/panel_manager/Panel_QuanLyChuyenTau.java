package panel_manager;

import dao.Dao_ChuyenTau;
import dao.Dao_GaTau;
import dao.Dao_ChiTietTuyenDuong;
import entity.ChuyenTau;
import entity.ChiTietTuyenDuong;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class Panel_QuanLyChuyenTau extends JPanel {

    // DAO
    private final Dao_ChuyenTau daoChuyenTau = new Dao_ChuyenTau();
    private final Dao_GaTau daoGa = new Dao_GaTau();
    private final Dao_ChiTietTuyenDuong daoTuyen = new Dao_ChiTietTuyenDuong();

    // Component chuyến tàu
    private JTable tableChuyenTau;
    private DefaultTableModel modelChuyenTau;

    // Component tuyến đường
    private JTable tableTuyen;
    private DefaultTableModel modelTuyen;

    // Form
    private JTextField txtMaChuyenTau;
    // ❌ XÓA: private JComboBox<String> cboMaTau;
    private JComboBox<String> cboGaDi;
    private JComboBox<String> cboGaDen;
    private JCheckBox chkTrangThai;

    public Panel_QuanLyChuyenTau() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // === Panel trái: danh sách chuyến tàu ===
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(Color.WHITE);
        leftPanel.add(createChuyenTauTablePanel(), BorderLayout.CENTER);

        // === Panel phải: form + tuyến đường ===
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(Color.WHITE);
        rightPanel.add(createFormPanel(), BorderLayout.NORTH);
        rightPanel.add(createRoutePanel(), BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setDividerLocation(750);
        splitPane.setResizeWeight(0.55);
        splitPane.setOneTouchExpandable(true);

        add(splitPane, BorderLayout.CENTER);

        loadGaToComboBox();
        // ❌ XÓA: loadMaTauToComboBox();
        loadChuyenTauToTable();
        lamMoi();
    }
    
    private void styleButton(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setPreferredSize(new Dimension(130, 35));
    }

    // =============== BẢNG DANH SÁCH CHUYẾN TÀU ==================
    private JScrollPane createChuyenTauTablePanel() {
        // ❌ XÓA CỘT "Mã tàu" - ChuyenTau không còn maTau
        String[] cols = {"Mã chuyến tàu", "Ga đi", "Ga đến", "Trạng thái"};
        modelChuyenTau = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableChuyenTau = new JTable(modelChuyenTau);
        tableChuyenTau.setRowHeight(26);
        tableChuyenTau.getSelectionModel().addListSelectionListener(e -> fillFormFromTable());

        JScrollPane scroll = new JScrollPane(tableChuyenTau);
        scroll.setBorder(BorderFactory.createTitledBorder("Danh sách chuyến tàu"));
        return scroll;
    }

    // =============== FORM BÊN PHẢI (THÊM / SỬA / XÓA) ==================
    private JPanel createFormPanel() {
        // ✅ Giảm xuống 4 hàng vì không có mã tàu
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        formPanel.setBorder(new EmptyBorder(20, 30, 10, 30));
        formPanel.setBackground(Color.WHITE);

        txtMaChuyenTau = new JTextField();
        txtMaChuyenTau.setEnabled(false); // mã tự sinh trong DAO

        // ❌ XÓA: cboMaTau = new JComboBox<>();

        cboGaDi = new JComboBox<>();
        cboGaDen = new JComboBox<>();
        chkTrangThai = new JCheckBox("Đang hoạt động");

        formPanel.add(new JLabel("Mã chuyến tàu:"));
        formPanel.add(txtMaChuyenTau);

        // ❌ XÓA 2 DÒNG NÀY
        // formPanel.add(new JLabel("Mã tàu:"));
        // formPanel.add(cboMaTau);

        formPanel.add(new JLabel("Ga đi:"));
        formPanel.add(cboGaDi);

        formPanel.add(new JLabel("Ga đến:"));
        formPanel.add(cboGaDen);

        formPanel.add(new JLabel("Trạng thái:"));
        formPanel.add(chkTrangThai);

        // Khi đổi ga đi / ga đến -> load lại lộ trình
        cboGaDi.addActionListener(e -> loadRoute());
        cboGaDen.addActionListener(e -> loadRoute());

        // ====== Nút chức năng ======
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        actionPanel.setBackground(Color.WHITE);

        JButton btnThem = new JButton("Thêm mới");
        JButton btnSua = new JButton("Cập nhật");
        JButton btnXoa = new JButton("Xóa");
        JButton btnLamMoi = new JButton("Làm mới");
        JButton btnLoadAll = new JButton("Load tất cả");
        btnLoadAll.addActionListener(e -> loadFullChuyenTauToTable());

        actionPanel.add(btnLoadAll); // thêm vào cuối


        btnThem.addActionListener(e -> themChuyenTau());
        btnSua.addActionListener(e -> suaChuyenTau());
        btnXoa.addActionListener(e -> xoaChuyenTau());
        btnLamMoi.addActionListener(e -> lamMoi());
        
        styleButton(btnThem, new Color(231, 76, 60)); // đỏ
        styleButton(btnSua, new Color(46, 204, 113));
        styleButton(btnXoa, new Color(52, 152, 219));
        styleButton(btnLamMoi, new Color(127, 140, 141));
        styleButton(btnLoadAll, new Color(241, 196, 15));

        actionPanel.add(btnThem);
        actionPanel.add(btnSua);
        actionPanel.add(btnXoa);
        actionPanel.add(btnLoadAll); // nút mới
        actionPanel.add(btnLamMoi);


        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(Color.WHITE);
        container.add(formPanel, BorderLayout.CENTER);
        container.add(actionPanel, BorderLayout.SOUTH);

        return container;
    }

    // =============== BẢNG TUYẾN ĐƯỜNG (GA TRUNG GIAN) ==================
    private JScrollPane createRoutePanel() {
        String[] cols = {"STT", "Mã ga", "Tên ga"};
        modelTuyen = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableTuyen = new JTable(modelTuyen);
        tableTuyen.setRowHeight(26);

        JScrollPane scroll = new JScrollPane(tableTuyen);
        scroll.setBorder(BorderFactory.createTitledBorder("Các ga sẽ đi qua"));
        return scroll;
    }

    // =============== LOAD DỮ LIỆU ================

    private void loadGaToComboBox() {
        cboGaDi.removeAllItems();
        cboGaDen.removeAllItems();

        List<String> dsTenGa = daoGa.getTenGaList();
        for (String tenGa : dsTenGa) {
            cboGaDi.addItem(tenGa);
            cboGaDen.addItem(tenGa);
        }

        cboGaDi.setSelectedIndex(-1);
        cboGaDen.setSelectedIndex(-1);
    }

    // ❌ XÓA METHOD NÀY
    // private void loadMaTauToComboBox() { ... }

    private void loadChuyenTauToTable() {
        modelChuyenTau.setRowCount(0);
        List<ChuyenTau> ds = daoChuyenTau.getTop30();

        for (ChuyenTau ct : ds) {
            String tenGaDi = daoGa.getTenGaByMa(ct.getGaDi());
            String tenGaDen = daoGa.getTenGaByMa(ct.getGaDen());

            // ✅ KHÔNG CÓ maTau
            modelChuyenTau.addRow(new Object[]{
                    ct.getMaChuyenTau(),
                    tenGaDi,
                    tenGaDen,
                    ct.isTrangThai() ? "Đang hoạt động" : "Ngừng hoạt động"
            });
        }
    }
    
    @SuppressWarnings("unused")
	private void loadFullChuyenTauToTable() {
        modelChuyenTau.setRowCount(0);
        List<ChuyenTau> ds = daoChuyenTau.getAll();

        for (ChuyenTau ct : ds) {
            String tenGaDi = daoGa.getTenGaByMa(ct.getGaDi());
            String tenGaDen = daoGa.getTenGaByMa(ct.getGaDen());

            // ✅ KHÔNG CÓ maTau
            modelChuyenTau.addRow(new Object[]{
                    ct.getMaChuyenTau(),
                    tenGaDi,
                    tenGaDen,
                    ct.isTrangThai() ? "Đang hoạt động" : "Ngừng hoạt động"
            });
        }
    }

    // =============== HIỂN THỊ LỘ TRÌNH (GA TRUNG GIAN) ==================
    private void loadRoute() {
        Object tenGaDiObj = cboGaDi.getSelectedItem();
        Object tenGaDenObj = cboGaDen.getSelectedItem();

        if (tenGaDiObj == null || tenGaDenObj == null) {
            modelTuyen.setRowCount(0);
            return;
        }

        String maGaDi = daoGa.getMaGaByTenGa(tenGaDiObj.toString());
        String maGaDen = daoGa.getMaGaByTenGa(tenGaDenObj.toString());

        if (maGaDi == null || maGaDen == null) {
            modelTuyen.setRowCount(0);
            return;
        }

        String maTuyen = daoTuyen.findTuyen(maGaDi, maGaDen);
        if (maTuyen == null) {
            modelTuyen.setRowCount(0);
            return;
        }

        int thuTuDi = daoTuyen.getThuTu(maTuyen, maGaDi);
        int thuTuDen = daoTuyen.getThuTu(maTuyen, maGaDen);
        if (thuTuDi == -1 || thuTuDen == -1) {
            modelTuyen.setRowCount(0);
            return;
        }

        int from = Math.min(thuTuDi, thuTuDen);
        int to   = Math.max(thuTuDi, thuTuDen);

        boolean desc = (thuTuDi > thuTuDen); // ✅ đi ngược thì đảo chiều hiển thị
        List<ChiTietTuyenDuong> listGa = daoTuyen.getListGa(maTuyen, from, to, desc);

        modelTuyen.setRowCount(0);
        int stt = 1;
        for (ChiTietTuyenDuong cttd : listGa) {
            String tenGa = daoGa.getTenGaByMa(cttd.getMaGa());
            modelTuyen.addRow(new Object[]{ stt++, cttd.getMaGa(), tenGa });
        }
    }


    // =============== CRUD CHUYẾN TÀU ==================

    private void themChuyenTau() {
        try {
            // ❌ XÓA: Object maTauObj = cboMaTau.getSelectedItem();
            Object tenGaDiObj = cboGaDi.getSelectedItem();
            Object tenGaDenObj = cboGaDen.getSelectedItem();

            // ✅ SỬA: Không cần kiểm tra maTau
            if (tenGaDiObj == null || tenGaDenObj == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn Ga đi và Ga đến!");
                return;
            }

            // ❌ XÓA: String maTau = maTauObj.toString();
            String tenGaDi = tenGaDiObj.toString();
            String tenGaDen = tenGaDenObj.toString();

            String maGaDi = daoGa.getMaGaByTenGa(tenGaDi);
            String maGaDen = daoGa.getMaGaByTenGa(tenGaDen);

            if (maGaDi == null || maGaDen == null) {
                JOptionPane.showMessageDialog(this, "Không tìm được mã ga tương ứng!");
                return;
            }

            boolean trangThai = chkTrangThai.isSelected();

            // ✅ Constructor KHÔNG CÓ maTau (4 tham số)
            ChuyenTau ct = new ChuyenTau(null, maGaDi, maGaDen, trangThai);

            if (daoChuyenTau.insert(ct)) {
                loadChuyenTauToTable();
                lamMoi();
                JOptionPane.showMessageDialog(this, "Thêm chuyến tàu thành công!");
            } else {
                JOptionPane.showMessageDialog(this, "Thêm thất bại!");
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage());
        }
    }

    private void suaChuyenTau() {
        try {
            String maChuyen = txtMaChuyenTau.getText().trim();
            if (maChuyen.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn chuyến tàu cần cập nhật!");
                return;
            }

            // ❌ XÓA: Object maTauObj = cboMaTau.getSelectedItem();
            Object tenGaDiObj = cboGaDi.getSelectedItem();
            Object tenGaDenObj = cboGaDen.getSelectedItem();

            // ✅ SỬA: Không cần kiểm tra maTau
            if (tenGaDiObj == null || tenGaDenObj == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn đủ Ga đi và Ga đến!");
                return;
            }

            // ❌ XÓA: String maTau = maTauObj.toString();
            String tenGaDi = tenGaDiObj.toString();
            String tenGaDen = tenGaDenObj.toString();

            String maGaDi = daoGa.getMaGaByTenGa(tenGaDi);
            String maGaDen = daoGa.getMaGaByTenGa(tenGaDen);

            if (maGaDi == null || maGaDen == null) {
                JOptionPane.showMessageDialog(this, "Không tìm được mã ga tương ứng!");
                return;
            }

            boolean trangThai = chkTrangThai.isSelected();

            // ✅ Constructor KHÔNG CÓ maTau (4 tham số)
            ChuyenTau ct = new ChuyenTau(maChuyen, maGaDi, maGaDen, trangThai);

            if (daoChuyenTau.update(ct)) {
                loadChuyenTauToTable();
                JOptionPane.showMessageDialog(this, "Cập nhật chuyến tàu thành công!");
            } else {
                JOptionPane.showMessageDialog(this, "Cập nhật thất bại!");
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage());
        }
    }

    private void xoaChuyenTau() {
        int row = tableChuyenTau.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn chuyến tàu cần xóa!");
            return;
        }

        String maChuyen = modelChuyenTau.getValueAt(row, 0).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc muốn xóa chuyến " + maChuyen + " không?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (daoChuyenTau.delete(maChuyen)) {
                loadChuyenTauToTable();
                lamMoi();
                JOptionPane.showMessageDialog(this, "Xóa thành công!");
            } else {
                JOptionPane.showMessageDialog(this, "Xóa thất bại!");
            }
        }
    }

    // =============== FILL FORM TỪ BẢNG ==================
    private void fillFormFromTable() {
        int row = tableChuyenTau.getSelectedRow();
        if (row == -1) return;

        String maChuyen = modelChuyenTau.getValueAt(row, 0).toString();
        // ❌ XÓA: String maTau = modelChuyenTau.getValueAt(row, 1).toString();
        String tenGaDi = modelChuyenTau.getValueAt(row, 1).toString(); // ✅ Index 1 (không còn maTau)
        String tenGaDen = modelChuyenTau.getValueAt(row, 2).toString(); // ✅ Index 2
        String trangThaiStr = modelChuyenTau.getValueAt(row, 3).toString(); // ✅ Index 3

        txtMaChuyenTau.setText(maChuyen);
        // ❌ XÓA: cboMaTau.setSelectedItem(maTau);
        cboGaDi.setSelectedItem(tenGaDi);
        cboGaDen.setSelectedItem(tenGaDen);
        chkTrangThai.setSelected(trangThaiStr.equalsIgnoreCase("Đang chạy"));

        loadRoute();
    }

    // =============== LÀM MỚI FORM ==================
    private void lamMoi() {
//    	loadFullChuyenTauToTable();
        txtMaChuyenTau.setText("");
        // ❌ XÓA: cboMaTau.setSelectedIndex(-1);
        cboGaDi.setSelectedIndex(-1);
        cboGaDen.setSelectedIndex(-1);
        chkTrangThai.setSelected(false);
        modelTuyen.setRowCount(0);
        tableChuyenTau.clearSelection();
    }
}