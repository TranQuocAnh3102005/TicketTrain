package panel_employee;

import dao.Dao_HoaDon;
import dao.Dao_VeTau;
import entity.HoaDon;
import entity.VeTau;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import dao.Dao_LichTrinh;

public class Panel_TraCuuHoaDon extends JPanel {

    private Dao_HoaDon daoHD = new Dao_HoaDon();
    private Dao_VeTau daoVe = new Dao_VeTau();

    private JTable tblHD, tblCT;
    private DefaultTableModel modelHD, modelCT;

    private JTextField txtTimKiem;
    private JButton btnLamMoi;
    private Dao_LichTrinh daoLT = new Dao_LichTrinh();

    public Panel_TraCuuHoaDon() {
        setLayout(new BorderLayout());
        initUI();
        loadHoaDon();
    }

    // ==========================
    // UI
    // ==========================
    private void initUI() {

        // ===== Thanh tìm kiếm =====
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        top.setBorder(new TitledBorder("Tìm kiếm hóa đơn"));

        txtTimKiem = new JTextField("Nhập mã HĐ hoặc CCCD...", 25);
        txtTimKiem.setForeground(Color.GRAY);

        // Placeholder
        txtTimKiem.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (txtTimKiem.getText().equals("Nhập mã HĐ hoặc CCCD...")) {
                    txtTimKiem.setText("");
                    txtTimKiem.setForeground(Color.BLACK);
                }
            }

            public void focusLost(FocusEvent e) {
                if (txtTimKiem.getText().trim().isEmpty()) {
                    txtTimKiem.setText("Nhập mã HĐ hoặc CCCD...");
                    txtTimKiem.setForeground(Color.GRAY);
                }
            }
        });

        txtTimKiem.addActionListener(e -> timKiem());

        top.add(new JLabel("Tìm:"));
        top.add(txtTimKiem);

        btnLamMoi = new JButton("Làm mới");
        btnLamMoi.setBackground(new Color(70, 130, 180));
        btnLamMoi.setForeground(Color.WHITE);
        btnLamMoi.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLamMoi.setPreferredSize(new Dimension(120, 35));
        btnLamMoi.addActionListener(e -> lamMoi());

        top.add(btnLamMoi);

        add(top, BorderLayout.NORTH);


        // ===== Bảng hóa đơn =====
        JPanel center = new JPanel(new BorderLayout());
        center.setBorder(new TitledBorder("Danh sách hóa đơn"));

        String[] colsHD = {"Mã HĐ", "Mã NV", "Mã KH", "Ngày lập", "Tổng tiền", "Tổng tiền giảm giá"};

        modelHD = new DefaultTableModel(colsHD, 0);
        tblHD = new JTable(modelHD);
        tblHD.setRowHeight(28);
     // ✅ Khi chọn 1 hóa đơn → load chi tiết vé
        tblHD.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadChiTiet();
            }
        });

        center.add(new JScrollPane(tblHD), BorderLayout.CENTER);


//        // Khi click vào hóa đơn → load chi tiết vé
//        tblHD.addMouseListener(new MouseAdapter() {
//            public void mouseClicked(MouseEvent e) {
//                loadChiTiet();
//            }
//        });

        add(center, BorderLayout.CENTER);


        // ===== Bảng chi tiết hóa đơn =====
        JPanel south = new JPanel(new BorderLayout());
        south.setPreferredSize(new Dimension(0, 250));
        south.setBorder(new TitledBorder("Chi tiết hóa đơn (Danh sách vé)"));

        String[] colsCT = {
        	    "Mã Vé", "Ga đi", "Ga đến", "Ghế", "Hành khách", "Giá vé", "Tổng giá giảm"
        	};


        modelCT = new DefaultTableModel(colsCT, 0);
        tblCT = new JTable(modelCT);
        tblCT.setRowHeight(28);

        south.add(new JScrollPane(tblCT), BorderLayout.CENTER);

        add(south, BorderLayout.SOUTH);
    }

    // ==========================
    // LOAD DATA
    // ==========================
    private void loadHoaDon() {
        modelHD.setRowCount(0);
        List<HoaDon> list = daoHD.getAll();

        for (HoaDon hd : list) {
            modelHD.addRow(new Object[]{
                    hd.getMaHD(),
                    hd.getMaNV(),
                    hd.getMaKH(),
                    hd.getNgayLapHoaDon(),

                    hd.getTongTien(),
                    hd.getTongGiamGia()
            });
        }
    }

    private void loadChiTiet() {
        int row = tblHD.getSelectedRow();
        if (row < 0) return;

        String maHD = modelHD.getValueAt(row, 0).toString();
        modelCT.setRowCount(0);

        List<VeTau> listVe = daoVe.getByHoaDon(maHD);
        if (listVe == null || listVe.isEmpty()) return;

        // ✅ cache để nhiều vé cùng maLichTrinh không query lặp
        java.util.Map<String, String[]> cacheGa = new java.util.HashMap<>();

        for (VeTau v : listVe) {
            String maLT = v.getMaLichTrinh();

            // ✅ mặc định an toàn
            String gaDi = "N/A";
            String gaDen = "N/A";

            if (maLT != null && !maLT.trim().isEmpty()) {
                String key = maLT.trim();

                String[] gaInfo = cacheGa.get(key);
                if (gaInfo == null) {
                    // gọi DAO lịch trình
                    gaInfo = daoLT.getGaDiGaDenByMaLichTrinh(key);

                    // ✅ chỉ cache nếu dữ liệu hợp lệ
                    if (gaInfo != null && gaInfo.length >= 2) {
                        cacheGa.put(key, gaInfo);
                    }
                }

                // ✅ gán nếu hợp lệ (tránh NPE/OutOfBounds)
                if (gaInfo != null && gaInfo.length >= 2) {
                    gaDi = (gaInfo[0] != null) ? gaInfo[0] : "N/A";
                    gaDen = (gaInfo[1] != null) ? gaInfo[1] : "N/A";
                }
            }

            modelCT.addRow(new Object[]{
                    v.getMaVe(),
                    gaDi,
                    gaDen,
                    v.getMaSoCho(),
                    v.getTenHanhKhach(),
                    v.getGiaVe(),
                    v.getGiaGiam()
            });
        }
    }






    // ==========================
    // TÌM KIẾM
    // ==========================
    private void timKiem() {
        String key = txtTimKiem.getText().trim();

        if (key.isEmpty() || key.equals("Nhập mã HĐ hoặc CCCD...")) {
            loadHoaDon();
            return;
        }

        modelHD.setRowCount(0);

        List<HoaDon> list = daoHD.search(key);

        if (list.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy hóa đơn!");
            return;
        }

        for (HoaDon hd : list) {
            modelHD.addRow(new Object[]{
                    hd.getMaHD(),
                    hd.getMaNV(),
                    hd.getMaKH(),
                    hd.getNgayLapHoaDon(),

                    hd.getTongTien(),
                    hd.getTongGiamGia()
            });
        }
    }

    // ==========================
    // LÀM MỚI
    // ==========================
    private void lamMoi() {
        txtTimKiem.setText("Nhập mã HĐ hoặc CCCD...");
        txtTimKiem.setForeground(Color.GRAY);

        tblHD.clearSelection();
        modelCT.setRowCount(0);

        loadHoaDon();
    }
}
