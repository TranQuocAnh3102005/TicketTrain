package panel_manager;

import java.awt.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import dao.Dao_GaTau;
import dao.Dao_LichTrinh;
import dao.Dao_ChuyenTau;
import entity.ChuyenTau;
import entity.GaTau;
import entity.LichTrinh;
import panel_menu.Panel_MainForm;

public class Panel_DanhSachLichTrinh extends JPanel {

    private final Dao_LichTrinh daoLichTrinh = new Dao_LichTrinh();
    private final Dao_GaTau daoGa = new Dao_GaTau();
    private final Dao_ChuyenTau daoChuyenTau = new Dao_ChuyenTau();

    private JTable table;
    private DefaultTableModel model;
    private JComboBox<String> cboGaDi, cboGaDen;
    private JSpinner spTuNgay, spDenNgay;
    private Panel_MainForm main;
    private boolean enableTrangThaiFilter = false;

    private String trangThaiFilter = "Tất cả"; // Đang chạy / Chưa chạy / Tất cả

    public Panel_DanhSachLichTrinh(Panel_MainForm main) {
        this.main = main;
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        add(createTopPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);

        // ✅ Load ga TRƯỚC KHI gán listener
        loadGaToComboBox();
        
        // ✅ Gán listener SAU KHI đã load xong
        cboGaDi.addActionListener(e -> filterNow());
        cboGaDen.addActionListener(e -> filterNow());
        spTuNgay.addChangeListener(e -> filterNow());
        spDenNgay.addChangeListener(e -> filterNow());
        
        // Load dữ liệu ban đầu
        loadTableData("Tất cả", "Tất cả", null, null);
    }

    // ========================================================================
    // TOP PANEL
    // ========================================================================
    private JPanel createTopPanel() {
        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBackground(Color.WHITE);
        top.setBorder(new EmptyBorder(15, 15, 10, 15));

        // -------------------- HÀNG 1: Ga + Ngày --------------------
        JPanel row1 = new JPanel(new GridLayout(1, 4, 15, 0));
        row1.setBackground(Color.WHITE);

        cboGaDi = new JComboBox<>();
        cboGaDen = new JComboBox<>();

        spTuNgay = new JSpinner(new SpinnerDateModel());
        spTuNgay.setEditor(new JSpinner.DateEditor(spTuNgay, "dd/MM/yyyy"));

        spDenNgay = new JSpinner(new SpinnerDateModel());
        spDenNgay.setEditor(new JSpinner.DateEditor(spDenNgay, "dd/MM/yyyy"));

        // 🟢 Mặc định = hôm nay + 80 ngày
        LocalDate defaultDenNgay = LocalDate.now().plusDays(10);
        Date dateDen = Date.from(defaultDenNgay.atStartOfDay(ZoneId.systemDefault()).toInstant());
        spDenNgay.setValue(dateDen);

        row1.add(createFilterBox("Ga đi:", cboGaDi));
        row1.add(createFilterBox("Ga đến:", cboGaDen));
        row1.add(createFilterBox("Từ ngày:", spTuNgay));
        row1.add(createFilterBox("Đến ngày:", spDenNgay));

        // ❌ ĐÃ XÓA - Listener sẽ được gán trong constructor
        // cboGaDi.addActionListener(e -> filterNow());
        // cboGaDen.addActionListener(e -> filterNow());
        // spTuNgay.addChangeListener(e -> filterNow());
        // spDenNgay.addChangeListener(e -> filterNow());

        // -------------------- HÀNG 2: Nút trạng thái --------------------
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        row2.setBackground(Color.WHITE);

        JButton btnDangChay = new JButton("Đang Chạy");
        JButton btnChuaChay = new JButton("Chưa Chạy");
        JButton btnTaiLai = new JButton("Tải toàn bộ");
        JButton btnThemMoi = new JButton("Thêm lịch trình");
        JButton btnDaChay = new JButton("Đã chạy");
        
        
        styleButton(btnDaChay, new Color(231, 76, 60)); // đỏ
        styleButton(btnDangChay, new Color(46, 204, 113));
        styleButton(btnChuaChay, new Color(52, 152, 219));
        styleButton(btnTaiLai, new Color(127, 140, 141));
        styleButton(btnThemMoi, new Color(241, 196, 15));

        btnDangChay.addActionListener(e -> {
            trangThaiFilter = "Đang chạy";
            enableTrangThaiFilter = true;
            filterNow();
        });

        btnChuaChay.addActionListener(e -> {
            trangThaiFilter = "Chưa chạy";
            enableTrangThaiFilter = true;
            filterNow();
        });

        btnDaChay.addActionListener(e -> {
            trangThaiFilter = "Đã chạy";
            enableTrangThaiFilter = true;
            filterNowDC();
        });


        btnTaiLai.addActionListener(e -> {

            // 1️⃣ Reset trạng thái lọc
            trangThaiFilter = "Tất cả";
            enableTrangThaiFilter = false;

            // 2️⃣ Reset combobox
            cboGaDi.setSelectedIndex(0);   // "Tất cả"
            cboGaDen.setSelectedIndex(0);  // "Tất cả"

            // 3️⃣ Reset ngày
            spTuNgay.setValue(new Date()); // hôm nay

            LocalDate defaultDenNgayDate = LocalDate.now().plusDays(10);
            Date denDate = Date.from(defaultDenNgay
                    .atStartOfDay(ZoneId.systemDefault())
                    .toInstant());
            spDenNgay.setValue(denDate);

            // 4️⃣ Load lại bảng (20 lịch trình mới nhất)
            loadTableData("Tất cả", "Tất cả", null, null);
        });



        btnThemMoi.addActionListener(e -> main.show(new Panel_QuanLyThemLichTrinh(main)));

        row2.add(btnDangChay);
        row2.add(btnChuaChay);
        row2.add(btnDaChay);   
        row2.add(btnTaiLai);
        row2.add(btnThemMoi);

        top.add(row1);
        top.add(Box.createVerticalStrut(10));
        top.add(row2);

        return top;
    }

    private JPanel createFilterBox(String label, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        JLabel l = new JLabel(label);
        l.setBorder(new EmptyBorder(0, 0, 5, 0));
        p.add(l, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private void styleButton(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setPreferredSize(new Dimension(130, 35));
    }

    // ========================================================================
    // TABLE
    // ========================================================================
    private JScrollPane createTablePanel() {
        // ✅ THÊM CỘT "Mã tàu"
        String[] columns = {"Mã lịch trình", "Mã chuyến tàu", "Mã tàu", "Ga đi", "Ga đến",
                "Thời gian KH", "Thời gian đến", "Trạng thái"};

        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        table.setRowHeight(26);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createTitledBorder("Danh sách lịch trình"));

        return sp;
    }

    // ========================================================================
    // DỮ LIỆU
    // ========================================================================
    private void loadGaToComboBox() {
        cboGaDi.removeAllItems();
        cboGaDen.removeAllItems();
        cboGaDi.addItem("Tất cả");
        cboGaDen.addItem("Tất cả");

        for (GaTau g : daoGa.getAll()) {
            if (g.isTrangThaiGa()) {
                cboGaDi.addItem(g.getTenGa());
                cboGaDen.addItem(g.getTenGa());
            }
        }
    }

    private void loadTableData(String gaDi, String gaDen, LocalDate tuNgay, LocalDate denNgay) {
        model.setRowCount(0);

        List<LichTrinh> list = daoLichTrinh.get20LT();
        LocalDate today = LocalDate.now();

        for (LichTrinh lt : list) {
            ChuyenTau ct = daoChuyenTau.getByMa(lt.getMaChuyenTau());
            if (ct == null) continue;

            String tenGaDi = daoGa.getTenGaByMa(ct.getGaDi());
            String tenGaDen = daoGa.getTenGaByMa(ct.getGaDen());
            String maTau = lt.getMaTau();

            LocalDate ngayKH = lt.getThoiGianKhoiHanh()
                                 .toLocalDateTime()
                                 .toLocalDate();

            // ===== XÁC ĐỊNH TRẠNG THÁI =====
            String trangThai;
            if (!lt.isTrangThai()) {
                trangThai = "Đã chạy";
            } else if (ngayKH.isAfter(today)) {
                trangThai = "Chưa chạy";
            } else {
                trangThai = "Đang chạy";
            }

            // ===== LỌC GA =====
            if (gaDi != null && !"Tất cả".equals(gaDi) && !gaDi.equalsIgnoreCase(tenGaDi)) continue;
            if (gaDen != null && !"Tất cả".equals(gaDen) && !gaDen.equalsIgnoreCase(tenGaDen)) continue;

            // ===== LỌC NGÀY =====
            if (tuNgay != null && ngayKH.isBefore(tuNgay)) continue;
            if (denNgay != null && ngayKH.isAfter(denNgay)) continue;

            // ===== LỌC TRẠNG THÁI (CHỈ KHI BẤM NÚT) =====
            if (enableTrangThaiFilter && !trangThai.equals(trangThaiFilter)) {
                continue;
            }

            model.addRow(new Object[]{
                    lt.getMaLichTrinh(),
                    lt.getMaChuyenTau(),
                    maTau,
                    tenGaDi,
                    tenGaDen,
                    lt.getThoiGianKhoiHanh(),
                    lt.getThoiGianDuKienDen(),
                    trangThai
            });
        }
    }

    private void loadSerch(String gaDi, String gaDen, LocalDate tuNgay, LocalDate denNgay) {
    	model.setRowCount(0);

        List<LichTrinh> list = daoLichTrinh.getAll();
        LocalDate today = LocalDate.now();

        for (LichTrinh lt : list) {
            ChuyenTau ct = daoChuyenTau.getByMa(lt.getMaChuyenTau());
            if (ct == null) continue;

            String tenGaDi = daoGa.getTenGaByMa(ct.getGaDi());
            String tenGaDen = daoGa.getTenGaByMa(ct.getGaDen());
            String maTau = lt.getMaTau();

            LocalDate ngayKH = lt.getThoiGianKhoiHanh()
                                 .toLocalDateTime()
                                 .toLocalDate();

            // ===== XÁC ĐỊNH TRẠNG THÁI =====
            String trangThai;
            if (!lt.isTrangThai()) {
                trangThai = "Đã chạy";
            } else if (ngayKH.isAfter(today)) {
                trangThai = "Chưa chạy";
            } else {
                trangThai = "Đang chạy";
            }

            // ===== LỌC GA =====
            if (gaDi != null && !"Tất cả".equals(gaDi) && !gaDi.equalsIgnoreCase(tenGaDi)) continue;
            if (gaDen != null && !"Tất cả".equals(gaDen) && !gaDen.equalsIgnoreCase(tenGaDen)) continue;

            // ===== LỌC NGÀY =====
            if (tuNgay != null && ngayKH.isBefore(tuNgay)) continue;
            if (denNgay != null && ngayKH.isAfter(denNgay)) continue;

            // ===== LỌC TRẠNG THÁI (CHỈ KHI BẤM NÚT) =====
            if (enableTrangThaiFilter && !trangThai.equals(trangThaiFilter)) {
                continue;
            }

            model.addRow(new Object[]{
                    lt.getMaLichTrinh(),
                    lt.getMaChuyenTau(),
                    maTau,
                    tenGaDi,
                    tenGaDen,
                    lt.getThoiGianKhoiHanh(),
                    lt.getThoiGianDuKienDen(),
                    trangThai
            });
        }
    }


    private void filterNow() {
        String gaDi = (String) cboGaDi.getSelectedItem();
        String gaDen = (String) cboGaDen.getSelectedItem();

        Date tu = (Date) spTuNgay.getValue();
        Date den = (Date) spDenNgay.getValue();

        LocalDate tuNgay = tu != null ? toLocal(tu) : null;
        LocalDate denNgay = den != null ? toLocal(den) : null;

        loadTableData(gaDi, gaDen, tuNgay, denNgay);
    }
    
    private void filterNowDC() {
        String gaDi = (String) cboGaDi.getSelectedItem();
        String gaDen = (String) cboGaDen.getSelectedItem();

        loadSerch(gaDi, gaDen, null, null);
    }

    private LocalDate toLocal(Date d) {
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}