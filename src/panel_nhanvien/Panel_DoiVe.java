/**
 * @author Nguyễn Nam Trung Nguyên
 * Panel Đổi Vé - Cho phép khách hàng đổi vé sang chuyến tàu/ghế khác
 */
package panel_nhanvien;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import connect_database.DatabaseConnection;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.sql.Connection;
import dao.*;
import entity.*;
import java.util.HashMap;
import java.util.Map;

public class Panel_DoiVe extends javax.swing.JPanel {

    private JTable tblDanhSachVe;
    private DefaultTableModel modelVe;
    private JPanel panelCardsGhe;
    private CardLayout cardLayoutGhe;

    private int selectedTicketIndex = -1;
    private int selectedTrainIndex = -1;
    private int selectedCoachIndex = -1;
    private int selectedSeatIndex = -1;

    private Connection connection;
    private Dao_VeTau veDao;
    private Dao_LichTrinh lichTrinhDao;
    private Dao_ToaTau toaDao;
    private Dao_ChoNgoi choNgoiDao;
    private Dao_KhachHang khachHangDao;
    private Dao_GaTau gaTauDao; // DAO cho GaTau
    private Dao_LoaiVe loaiVeDao; // DAO cho LoaiVe

    private List<VeTau> danhSachVeKhachHang;
    private List<LichTrinh> danhSachLichTrinh;
    private VeTau veCanDoi;

    private JPanel panelSoDoGhe;
   
    // toa giống
    private JPanel panelDanhSachToa;
    private JScrollPane scrollToa;
    private List<ToaTau> danhSachToa;

    private JTable tblChuyenTau;
    private DefaultTableModel modelChuyenTau;

    private double giaVeCu = 0;
    private double giaVeMoi = 0;
    private double phiDoiVe = 0;
    private double tienBuThem = 0;
    private double tienHoanTra = 0;

    private JTextField txtGiaVeCu;
    private JTextField txtGiaVeMoi;
    private JTextField txtTienBuThem;
    private JTextField txtTienPhiDoi;
    private JTextField txtTienHoanTra;

    // Logic mới: Lưu sơ đồ ghế riêng cho từng toa (key: toaIndex)
    private Map<Integer, JPanel> mapSoDoGheTheoToa = new HashMap<>();

    public Panel_DoiVe() {
        initDatabase();
        initComponents();
    }

    
   

    private void initDatabase() {
        try {
            connection = DatabaseConnection.getInstance().getConnection();
            if (connection != null) {
                veDao = new Dao_VeTau();
                lichTrinhDao = new Dao_LichTrinh();
                toaDao = new Dao_ToaTau();
                choNgoiDao = new Dao_ChoNgoi();
                khachHangDao = new Dao_KhachHang();
                gaTauDao = new Dao_GaTau();
                loaiVeDao = new Dao_LoaiVe();
                System.out.println("✅ Khởi tạo các DAO thành công!");
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Không thể kết nối đến database!", 
                    "Lỗi", 
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Lỗi khi khởi tạo database: " + e.getMessage(), 
                "Lỗi", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        setBackground(new Color(250, 250, 250));
        setPreferredSize(new Dimension(1200, 700));

        // ========== PANEL 1: Tìm kiếm vé ==========
        JPanel panelTimKiem = new JPanel();
        panelTimKiem.setBackground(Color.WHITE);
        panelTimKiem.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel lblTieuDe = new JLabel("Nhập thông tin để tìm vé");
        lblTieuDe.setFont(new Font("Segoe UI", Font.BOLD, 16));

        JLabel lblMaVe = new JLabel("Mã Vé:");
        lblMaVe.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JTextField txtMaVe = new JTextField();
        txtMaVe.setPreferredSize(new Dimension(200, 35));
        txtMaVe.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JButton btnTimKiem = new JButton("Tìm Kiếm");
        btnTimKiem.setBackground(new Color(70, 130, 180));
        btnTimKiem.setForeground(Color.WHITE);
        btnTimKiem.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnTimKiem.setPreferredSize(new Dimension(120, 35));
        btnTimKiem.addActionListener(e -> timKiemVe(txtMaVe.getText()));

        // Bảng danh sách vé
        String[] columnNames = {"Mã Vé", "Tên Khách Hàng", "Ga Đi", "Ga Đến", "Loại Vé"};
        modelVe = new DefaultTableModel(columnNames, 0);
        tblDanhSachVe = new JTable(modelVe);
        tblDanhSachVe.setRowHeight(40);
        tblDanhSachVe.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblDanhSachVe.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblDanhSachVe.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selectedTicketIndex = tblDanhSachVe.getSelectedRow();
                if (selectedTicketIndex >= 0) {
                    chonVeCanDoi();
                }
            }
        });

        JScrollPane scrollVe = new JScrollPane(tblDanhSachVe);
        scrollVe.setPreferredSize(new Dimension(700, 150));

        GroupLayout layoutTimKiem = new GroupLayout(panelTimKiem);
        panelTimKiem.setLayout(layoutTimKiem);
        layoutTimKiem.setHorizontalGroup(
            layoutTimKiem.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addComponent(lblTieuDe)
            .addGroup(layoutTimKiem.createSequentialGroup()
                .addComponent(lblMaVe)
                .addGap(10)
                .addComponent(txtMaVe, GroupLayout.PREFERRED_SIZE, 200, GroupLayout.PREFERRED_SIZE)
                .addGap(15)
                .addComponent(btnTimKiem, GroupLayout.PREFERRED_SIZE, 120, GroupLayout.PREFERRED_SIZE))
            .addComponent(scrollVe, GroupLayout.DEFAULT_SIZE, 700, Short.MAX_VALUE)
        );
        layoutTimKiem.setVerticalGroup(
            layoutTimKiem.createSequentialGroup()
            .addComponent(lblTieuDe)
            .addGap(15)
            .addGroup(layoutTimKiem.createParallelGroup(GroupLayout.Alignment.BASELINE)
                .addComponent(lblMaVe)
                .addComponent(txtMaVe, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                .addComponent(btnTimKiem, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
            .addGap(15)
            .addComponent(scrollVe, GroupLayout.PREFERRED_SIZE, 150, GroupLayout.PREFERRED_SIZE)
        );

        // ========== PANEL 2: Danh sách chuyến tàu ==========
        JPanel panelChuyenTau = new JPanel();
        panelChuyenTau.setBackground(Color.WHITE);
        panelChuyenTau.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel lblChuyenTau = new JLabel("Danh Sách Chuyến Tàu");
        lblChuyenTau.setFont(new Font("Segoe UI", Font.BOLD, 14));

        String[] columnTrain = {"Tàu", "Giờ Đi", "Giờ Đến", "Ngày Đi", "Ngày Đến"};
        modelChuyenTau = new DefaultTableModel(columnTrain, 0);
        tblChuyenTau = new JTable(modelChuyenTau);

        tblChuyenTau.setRowHeight(40);
        tblChuyenTau.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblChuyenTau.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblChuyenTau.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selectedTrainIndex = tblChuyenTau.getSelectedRow();

                if (selectedTrainIndex >= 0 && veCanDoi != null) {
                    String maLichTrinhChon = (String) modelChuyenTau.getValueAt(selectedTrainIndex, 0);

                    if (maLichTrinhChon.equals(veCanDoi.getMaLichTrinh())) {
                        JOptionPane.showMessageDialog(null, 
                            "Đây là chuyến tàu hiện tại của vé, vui lòng chọn chuyến khác!",
                            "Thông báo", JOptionPane.WARNING_MESSAGE);
                        tblChuyenTau.clearSelection();
                        return;
                    }

                    // ✅ Nếu là chuyến khác, load danh sách toa như bình thường
                    loadDanhSachToa();
                }
            }
        });

        
     // ✅ Renderer để tô màu dòng là chuyến hiện tại
        tblChuyenTau.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if (modelChuyenTau != null && veCanDoi != null) {
                    String maLichTrinhHienTai = veCanDoi.getMaLichTrinh();
                    String maLichTrinhTrongBang = (String) modelChuyenTau.getValueAt(row, 0);

                    if (maLichTrinhTrongBang.equals(maLichTrinhHienTai)) {
                        c.setBackground(new Color(255, 100, 100)); // đỏ nhạt
                        c.setForeground(Color.WHITE);
                    } else if (isSelected) {
                        c.setBackground(new Color(100, 149, 237)); // xanh khi chọn
                        c.setForeground(Color.WHITE);
                    } else {
                        c.setBackground(Color.WHITE);
                        c.setForeground(Color.BLACK);
                    }
                }
                return c;
            }
        });


        JScrollPane scrollTrain = new JScrollPane(tblChuyenTau);
        scrollTrain.setPreferredSize(new Dimension(700, 200));

        GroupLayout layoutTau = new GroupLayout(panelChuyenTau);
        panelChuyenTau.setLayout(layoutTau);
        layoutTau.setHorizontalGroup(
            layoutTau.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addComponent(lblChuyenTau)
            .addComponent(scrollTrain, GroupLayout.DEFAULT_SIZE, 700, Short.MAX_VALUE)
        );
        layoutTau.setVerticalGroup(
            layoutTau.createSequentialGroup()
            .addComponent(lblChuyenTau)
            .addGap(10)
            .addComponent(scrollTrain, GroupLayout.PREFERRED_SIZE, 200, GroupLayout.PREFERRED_SIZE)
        );

        // ========== PANEL DANH SÁCH TOA ==========
     // ========== PANEL TOA & GHẾ ==========
        JPanel jPanelToaGheWrapper = new JPanel();
        jPanelToaGheWrapper.setBackground(Color.WHITE);
        jPanelToaGheWrapper.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel lblToa = new JLabel("Danh Sách Toa");
        lblToa.setFont(new Font("Segoe UI", Font.BOLD, 14));

        panelDanhSachToa = new JPanel();
        panelDanhSachToa.setBackground(Color.WHITE);
        panelDanhSachToa.setLayout(new BoxLayout(panelDanhSachToa, BoxLayout.Y_AXIS));
        scrollToa = new JScrollPane(panelDanhSachToa);
        scrollToa.setPreferredSize(new Dimension(180, 400));

        JLabel lblGhe = new JLabel("Sơ Đồ Ghế");
        lblGhe.setFont(new Font("Segoe UI", Font.BOLD, 14));

        panelSoDoGhe = new JPanel();
        panelSoDoGhe.setBackground(Color.WHITE);
        panelSoDoGhe.setLayout(new GridLayout(6, 5, 5, 5));

        
     // ✅ Khởi tạo sơ đồ ghế mặc định để hiển thị khung ngay từ đầu
        JPanel soDoMacDinh = taoSoDoGheRieng(0);
        mapSoDoGheTheoToa.put(0, soDoMacDinh);

        // Xóa các component cũ (nếu có) và thêm sơ đồ mới vào panelSoDoGhe
        panelSoDoGhe.removeAll();
        panelSoDoGhe.setLayout(new BorderLayout());
        panelSoDoGhe.add(soDoMacDinh, BorderLayout.CENTER);
        panelSoDoGhe.revalidate();
        panelSoDoGhe.repaint();

        
        GroupLayout toaGheLayout = new GroupLayout(jPanelToaGheWrapper);
        jPanelToaGheWrapper.setLayout(toaGheLayout);
        toaGheLayout.setHorizontalGroup(
            toaGheLayout.createSequentialGroup()
            .addGroup(toaGheLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addComponent(lblToa)
                .addComponent(scrollToa, GroupLayout.PREFERRED_SIZE, 180, GroupLayout.PREFERRED_SIZE))
            .addGap(15)
            .addGroup(toaGheLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addComponent(lblGhe)
                .addComponent(panelSoDoGhe, GroupLayout.DEFAULT_SIZE, 400, Short.MAX_VALUE))
        );
        toaGheLayout.setVerticalGroup(
            toaGheLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(toaGheLayout.createSequentialGroup()
                .addComponent(lblToa)
                .addGap(10)
                .addComponent(scrollToa, GroupLayout.DEFAULT_SIZE, 400, Short.MAX_VALUE))
            .addGroup(toaGheLayout.createSequentialGroup()
                .addComponent(lblGhe)
                .addGap(10)
                .addComponent(panelSoDoGhe, GroupLayout.DEFAULT_SIZE, 400, Short.MAX_VALUE))
        );


        // ========== PANEL 4: Tính tiền và thao tác ==========
        JPanel panelThanhToan = new JPanel();
        panelThanhToan.setBackground(Color.WHITE);
        panelThanhToan.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel lblGiaVeCu = new JLabel("Giá Vé Cũ:");
        JLabel lblGiaVeMoi = new JLabel("Giá Vé Mới:");
        JLabel lblTienBuThem = new JLabel("Tiền Bù Thêm:");
        JLabel lblTienPhiDoi = new JLabel("Tiền Phí Đổi:");
        JLabel lblTienHoanTra = new JLabel("Tiền Hoàn Trả:");

        Font labelFont = new Font("Segoe UI", Font.PLAIN, 13);
        lblGiaVeCu.setFont(labelFont);
        lblGiaVeMoi.setFont(labelFont);
        lblTienBuThem.setFont(labelFont);
        lblTienPhiDoi.setFont(labelFont);
        lblTienHoanTra.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTienHoanTra.setForeground(new Color(0, 128, 0));

        txtGiaVeCu = new JTextField("0");
        txtGiaVeMoi = new JTextField("0");
        txtTienBuThem = new JTextField("0");
        txtTienPhiDoi = new JTextField("0");
        txtTienHoanTra = new JTextField("0");


        Font textFont = new Font("Segoe UI", Font.PLAIN, 13);
        txtGiaVeCu.setFont(textFont);
        txtGiaVeMoi.setFont(textFont);
        txtTienBuThem.setFont(textFont);
        txtTienPhiDoi.setFont(textFont);
        txtTienHoanTra.setFont(new Font("Segoe UI", Font.BOLD, 14));
        txtTienHoanTra.setForeground(new Color(0, 128, 0));

        Dimension textFieldSize = new Dimension(150, 35);
        txtGiaVeCu.setPreferredSize(textFieldSize);
        txtGiaVeMoi.setPreferredSize(textFieldSize);
        txtTienBuThem.setPreferredSize(textFieldSize);
        txtTienPhiDoi.setPreferredSize(textFieldSize);
        txtTienHoanTra.setPreferredSize(textFieldSize);

        txtGiaVeCu.setEditable(false);
        txtGiaVeMoi.setEditable(false);
        txtTienBuThem.setEditable(false);
        txtTienPhiDoi.setEditable(false);
        txtTienHoanTra.setEditable(false);

        JButton btnDoiVe = new JButton("Đổi Vé");
        btnDoiVe.setBackground(new Color(34, 139, 34));
        btnDoiVe.setForeground(Color.WHITE);
        btnDoiVe.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnDoiVe.setPreferredSize(new Dimension(120, 40));
        btnDoiVe.addActionListener(e -> xuLyDoiVe());

        JButton btnHuyDoi = new JButton("Hủy Đổi");
        btnHuyDoi.setBackground(new Color(220, 53, 69));
        btnHuyDoi.setForeground(Color.WHITE);
        btnHuyDoi.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnHuyDoi.setPreferredSize(new Dimension(120, 40));
        btnHuyDoi.addActionListener(e -> xuLyHuyDoi());

        GroupLayout layoutThanhToan = new GroupLayout(panelThanhToan);
        panelThanhToan.setLayout(layoutThanhToan);
        layoutThanhToan.setHorizontalGroup(
            layoutThanhToan.createSequentialGroup()
            .addGroup(layoutThanhToan.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addComponent(lblGiaVeCu)
                .addComponent(lblGiaVeMoi)
                .addComponent(lblTienBuThem)
                .addComponent(lblTienPhiDoi)
                .addComponent(lblTienHoanTra))
            .addGap(20)
            .addGroup(layoutThanhToan.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addComponent(txtGiaVeCu, GroupLayout.PREFERRED_SIZE, 150, GroupLayout.PREFERRED_SIZE)
                .addComponent(txtGiaVeMoi, GroupLayout.PREFERRED_SIZE, 150, GroupLayout.PREFERRED_SIZE)
                .addComponent(txtTienBuThem, GroupLayout.PREFERRED_SIZE, 150, GroupLayout.PREFERRED_SIZE)
                .addComponent(txtTienPhiDoi, GroupLayout.PREFERRED_SIZE, 150, GroupLayout.PREFERRED_SIZE)
                .addComponent(txtTienHoanTra, GroupLayout.PREFERRED_SIZE, 150, GroupLayout.PREFERRED_SIZE))
            .addGap(30)
            .addGroup(layoutThanhToan.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addComponent(btnDoiVe, GroupLayout.PREFERRED_SIZE, 120, GroupLayout.PREFERRED_SIZE)
                .addComponent(btnHuyDoi, GroupLayout.PREFERRED_SIZE, 120, GroupLayout.PREFERRED_SIZE))
            .addContainerGap(GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layoutThanhToan.setVerticalGroup(
            layoutThanhToan.createSequentialGroup()
            .addGroup(layoutThanhToan.createParallelGroup(GroupLayout.Alignment.BASELINE)
                .addComponent(lblGiaVeCu)
                .addComponent(txtGiaVeCu, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                .addComponent(btnDoiVe, GroupLayout.PREFERRED_SIZE, 40, GroupLayout.PREFERRED_SIZE))
            .addGap(10)
            .addGroup(layoutThanhToan.createParallelGroup(GroupLayout.Alignment.BASELINE)
                .addComponent(lblGiaVeMoi)
                .addComponent(txtGiaVeMoi, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                .addComponent(btnHuyDoi, GroupLayout.PREFERRED_SIZE, 40, GroupLayout.PREFERRED_SIZE))
            .addGap(10)
            .addGroup(layoutThanhToan.createParallelGroup(GroupLayout.Alignment.BASELINE)
                .addComponent(lblTienBuThem)
                .addComponent(txtTienBuThem, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
            .addGap(10)
            .addGroup(layoutThanhToan.createParallelGroup(GroupLayout.Alignment.BASELINE)
                .addComponent(lblTienPhiDoi)
                .addComponent(txtTienPhiDoi, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
            .addGap(10)
            .addGroup(layoutThanhToan.createParallelGroup(GroupLayout.Alignment.BASELINE)
                .addComponent(lblTienHoanTra)
                .addComponent(txtTienHoanTra, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
        );

        // ========== LAYOUT CHÍNH ==========
        GroupLayout mainLayout = new GroupLayout(this);
        this.setLayout(mainLayout);
        mainLayout.setHorizontalGroup(
            mainLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(mainLayout.createSequentialGroup()
                .addGap(10)
                .addGroup(mainLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addComponent(panelTimKiem, GroupLayout.PREFERRED_SIZE, 700, GroupLayout.PREFERRED_SIZE)
                    .addComponent(panelChuyenTau, GroupLayout.PREFERRED_SIZE, 700, GroupLayout.PREFERRED_SIZE))
                .addGap(10)
                .addGroup(mainLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addComponent(jPanelToaGheWrapper, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelThanhToan, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(10))
        );
        mainLayout.setVerticalGroup(
            mainLayout.createSequentialGroup()
            .addGap(10)
            .addGroup(mainLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addGroup(mainLayout.createSequentialGroup()
                    .addComponent(panelTimKiem, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                    .addGap(10)
                    .addComponent(panelChuyenTau, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
                .addGroup(mainLayout.createSequentialGroup()
                    .addComponent(jPanelToaGheWrapper, GroupLayout.DEFAULT_SIZE, 350, Short.MAX_VALUE)
                    .addGap(10)
                    .addComponent(panelThanhToan, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)))
            .addGap(10)
        );
    }


    // Tạo sơ đồ ghế riêng cho từng toa (24 ghế, trạng thái riêng - thực tế load từ DB)
    private JPanel taoSoDoGheRieng(int toaIndex) {
        JPanel panelSoDoGhe = new JPanel();
        panelSoDoGhe.setBackground(Color.WHITE);
        panelSoDoGhe.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 12, 8, 12); // khoảng cách giữa các ghế

        int seatNumber = 1;

        // ===== Hàng 1: Ghế 1-6 =====
        for (int col = 0; col < 6; col++) {
            gbc.gridx = col;
            gbc.gridy = 0;
            JButton seat = createSeatButton(seatNumber++, toaIndex);
            panelSoDoGhe.add(seat, gbc);
        }

        // ===== Hàng 2: Ghế 7-12 =====
        for (int col = 0; col < 6; col++) {
            gbc.gridx = col;
            gbc.gridy = 1;
            JButton seat = createSeatButton(seatNumber++, toaIndex);
            panelSoDoGhe.add(seat, gbc);
        }

        // ===== Hàng 3: Lối đi =====
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 6;
        gbc.ipady = 20;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JLabel loiDi = new JLabel("← Lối đi →", SwingConstants.CENTER);
        loiDi.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        loiDi.setForeground(new Color(100, 100, 100));
        panelSoDoGhe.add(loiDi, gbc);

        // Reset lại constraints
        gbc.gridwidth = 1;
        gbc.ipady = 0;
        gbc.fill = GridBagConstraints.NONE;

        // ===== Hàng 4: Ghế 13-18 =====
        for (int col = 0; col < 6; col++) {
            gbc.gridx = col;
            gbc.gridy = 3;
            JButton seat = createSeatButton(seatNumber++, toaIndex);
            panelSoDoGhe.add(seat, gbc);
        }

        // ===== Hàng 5: Ghế 19-24 =====
        for (int col = 0; col < 6; col++) {
            gbc.gridx = col;
            gbc.gridy = 4;
            JButton seat = createSeatButton(seatNumber++, toaIndex);
            panelSoDoGhe.add(seat, gbc);
        }

        return panelSoDoGhe;
    }


    // Create seat button với toaIndex để phân biệt khi chọn (logic lấy dữ liệu riêng)
    private JButton createSeatButton(int seatNumber, int toaIndex) {
        JButton btn = new JButton();
        btn.setPreferredSize(new Dimension(60, 55));
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        btn.setFocusPainted(false);

        // ✅ Lấy danh sách toa và ghế thực tế
        if (danhSachToa != null && toaIndex < danhSachToa.size()) {
            ToaTau toa = danhSachToa.get(toaIndex);
            List<ChoNgoi> dsCho = choNgoiDao.getByToa(toa.getMaToa());
            if (seatNumber - 1 < dsCho.size()) {
                ChoNgoi cn = dsCho.get(seatNumber - 1);

             // ✅ Lấy giá ghế từ DAO (truy vấn trực tiếp DB)
                double gia = choNgoiDao.getGiaChoNgoiByMa(cn.getMaChoNgoi());
                String giaText;
                if (gia < 0) {
                    giaText = "N/A";
                } else if (gia >= 1_000_000) {
                    giaText = String.format("%.1ftr", gia / 1_000_000);
                } else if (gia >= 1_000) {
                    giaText = String.format("%.0fk", gia / 1_000);
                } else {
                    giaText = String.format("%.0f", gia);
                }

                // ✅ Text hiển thị 2 dòng: số ghế + giá
                btn.setText("<html><center><b>" + seatNumber + "</b><br><small>" + giaText + "</small></center></html>");

                // ✅ Màu ghế theo trạng thái
                boolean daBan = veDao.isChoSold(veCanDoi.getMaLichTrinh(), cn.getMaChoNgoi());
                if (daBan) {
                    btn.setBackground(new Color(255, 100, 100)); // đỏ: đã bán
                    btn.setEnabled(false);
                } else {
                    btn.setBackground(Color.WHITE); // trắng: trống
                    btn.setEnabled(true);
                }

                // ✅ Click chọn ghế
                btn.addActionListener(e -> {
                    selectedSeatIndex = seatNumber;
                    resetMauGheTrongToa(toaIndex);
                    btn.setBackground(new Color(100, 200, 100)); // xanh lá khi chọn
                    btn.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
                    System.out.println("Đã chọn ghế " + seatNumber + " ở toa " + toaIndex + " (" + giaText + ")");
                });
            } else {
                btn.setText("<html><center><b>" + seatNumber + "</b><br><small>---</small></center></html>");
                btn.setEnabled(false);
                btn.setBackground(Color.LIGHT_GRAY);
            }
        }

        return btn;
    }

    // ✅ Hàm phụ: reset màu ghế khi chọn ghế mới trong cùng toa
    private void resetMauGheTrongToa(int toaIndex) {
        JPanel currentPanel = mapSoDoGheTheoToa.get(toaIndex);
        if (currentPanel == null) return;
        for (Component c : currentPanel.getComponents()) {
            if (c instanceof JButton btn && btn.getBackground().equals(new Color(100, 200, 100))) {
                btn.setBackground(Color.WHITE);
                btn.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
            }
        }
    }


    private void timKiemVe(String maVe) {
        try {
            // Xóa dữ liệu cũ trong bảng
            modelVe.setRowCount(0);

            if (maVe == null || maVe.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Vui lòng nhập mã vé!", 
                    "Thông báo", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Lấy thông tin vé từ database qua DAO
            VeTau ve = veDao.getVeByMaVe(maVe.trim());
            if (ve == null) {
                JOptionPane.showMessageDialog(this, 
                    "Không tìm thấy vé với mã: " + maVe, 
                    "Thông báo", 
                    JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            // Lấy thông tin khách hàng
            String tenHanhKhach = ve.getTenHanhKhach() != null ? ve.getTenHanhKhach() : "Không rõ";

            // Lấy lịch trình
            LichTrinh lichTrinh = lichTrinhDao.getById(ve.getMaLichTrinh());
            String gaDi = "N/A";
            String gaDen = "N/A";
            if (lichTrinh != null) {
                gaDi = gaTauDao.getTenGaByMa(lichTrinh.getGaDi());
                gaDen = gaTauDao.getTenGaByMa(lichTrinh.getGaDen());
            }

            // Lấy loại vé
            LoaiVe loaiVe = loaiVeDao.getLoaiVeByMaLoaiVe(ve.getMaLoaiVe());
            String tenLoaiVe = (loaiVe != null && loaiVe.getTenLoaiVe() != null) 
                ? loaiVe.getTenLoaiVe() : "Không rõ";

            // ✅ Thêm dòng dữ liệu vào bảng
            modelVe.addRow(new Object[]{
                ve.getMaVe(),
                tenHanhKhach,
                gaDi,
                gaDen,
                tenLoaiVe
            });

            // ✅ Lưu lại vé cần đổi
            veCanDoi = ve;
            System.out.println("Tìm thấy vé: " + ve.getMaVe());
            
         // ✅ Lấy giá vé cũ
         // ✅ Lấy giá vé cũ
            giaVeCu = ve.getGiaVe().doubleValue(); 
            txtGiaVeCu.setText(String.format("%,.0f", giaVeCu));



            // ✅ >>>> THÊM ĐOẠN NÀY <<<< ✅
            if (ve != null) {
                // Lấy danh sách các chuyến khác cùng ngày và cùng tuyến
                danhSachLichTrinh = lichTrinhDao.getLichTrinhCungNgayCungTuyen(ve.getMaLichTrinh());
                hienThiDanhSachChuyenTau(danhSachLichTrinh);
                
                if (ve != null) {
                    // Lấy danh sách các chuyến khác cùng ngày và cùng tuyến
                    danhSachLichTrinh = lichTrinhDao.getLichTrinhCungNgayCungTuyen(ve.getMaLichTrinh());
                    hienThiDanhSachChuyenTau(danhSachLichTrinh);

                    // ✅ Sau khi load danh sách, refresh lại để cập nhật màu đỏ cho chuyến hiện tại
                    tblChuyenTau.repaint();
                }

            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Lỗi khi tìm kiếm vé: " + e.getMessage(), 
                "Lỗi", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Hiển thị danh sách chuyến tàu của ngày đó vào bảng bên dưới
     */
    private void hienThiDanhSachChuyenTau(List<LichTrinh> list) {
        try {
            modelChuyenTau.setRowCount(0);

            for (LichTrinh lt : list) {
                String gaDi = gaTauDao.getTenGaByMa(lt.getGaDi());
                String gaDen = gaTauDao.getTenGaByMa(lt.getGaDen());

                String gioDi = lt.getThoiGianKhoiHanh().toLocalTime().toString();
                String gioDen = lt.getThoiGianDuKienDen().toLocalTime().toString();
                String ngayDi = lt.getThoiGianKhoiHanh().toLocalDate().toString();
                String ngayDen = lt.getThoiGianDuKienDen().toLocalDate().toString();

                modelChuyenTau.addRow(new Object[]{
                    lt.getMaLichTrinh(), gioDi, gioDen, ngayDi, ngayDen
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Lỗi khi hiển thị danh sách chuyến tàu: " + e.getMessage(),
                "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }



    private void chonVeCanDoi() {
        System.out.println("Chọn vé cần đổi tại index: " + selectedTicketIndex);
        // TODO: Implement chọn vé cần đổi
    }

    private void loadDanhSachToa() {
        try {
            if (selectedTrainIndex < 0 || danhSachLichTrinh == null || danhSachLichTrinh.isEmpty()) {
                return;
            }

            // ✅ Lấy lịch trình được chọn
            LichTrinh lt = danhSachLichTrinh.get(selectedTrainIndex);
            String maChuyenTau = lt.getMaChuyenTau();

            // ✅ Lấy danh sách toa của chuyến tàu
            danhSachToa = toaDao.getToaByChuyenTau(maChuyenTau);
            panelDanhSachToa.removeAll();

            if (danhSachToa == null || danhSachToa.isEmpty()) {
                JLabel lbl = new JLabel("⚠️ Không có toa nào cho chuyến này");
                lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
                panelDanhSachToa.add(lbl);
            } else {
                for (int i = 0; i < danhSachToa.size(); i++) {
                    ToaTau toa = danhSachToa.get(i);
                    JButton btnToa = new JButton("Toa " + toa.getSoToa());
                    btnToa.setAlignmentX(Component.CENTER_ALIGNMENT);
                    btnToa.setMaximumSize(new Dimension(160, 60));
                    btnToa.setFont(new Font("Segoe UI", Font.BOLD, 14));
                    btnToa.setForeground(Color.WHITE);
                    btnToa.setBackground(getCoachColor(toa.getLoaiToa())); // dùng màu phân loại toa
                    btnToa.setFocusPainted(false);

                    int toaIndex = i;
                    btnToa.addActionListener(e -> {
                        selectedCoachIndex = toaIndex;
                        loadDanhSachGhe(toaIndex);
                    });

                    panelDanhSachToa.add(btnToa);
                    panelDanhSachToa.add(Box.createRigidArea(new Dimension(0, 10)));
                }
            }

            panelDanhSachToa.revalidate();
            panelDanhSachToa.repaint();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Lỗi khi tải danh sách toa: " + e.getMessage(), 
                "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Color getCoachColor(String loaiToa) {
        switch (loaiToa) {
            case "GN": return new Color(0, 0, 139);       // Giường nằm
            case "GC": return new Color(255, 215, 0);     // Ngồi cứng
            case "GM": return new Color(144, 238, 144);   // Ngồi mềm
            default: return new Color(100, 149, 237);     // Màu mặc định
        }
    }

    

    private void loadDanhSachGhe(int toaIndex) {
        try {
            panelSoDoGhe.removeAll();
            panelSoDoGhe.setLayout(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(6, 10, 6, 10);

            if (toaIndex < 0 || danhSachToa == null || danhSachToa.isEmpty()) return;

            ToaTau toa = danhSachToa.get(toaIndex);
            List<ChoNgoi> danhSachGhe = choNgoiDao.getByToa(toa.getMaToa());

            if (danhSachGhe == null || danhSachGhe.isEmpty()) {
                JLabel msg = new JLabel("⚠️ Không có ghế trong toa này", SwingConstants.CENTER);
                panelSoDoGhe.add(msg);
            } else {
                int seatNumber = 0;

                // ===== Hàng 1: Ghế 1–6 =====
                for (int col = 0; col < 6 && seatNumber < danhSachGhe.size(); col++) {
                    gbc.gridx = col;
                    gbc.gridy = 0;
                    ChoNgoi cn = danhSachGhe.get(seatNumber++);
                    panelSoDoGhe.add(createSeatButtonFromChoNgoi(cn), gbc);
                }

                // ===== Hàng 2: Ghế 7–12 =====
                for (int col = 0; col < 6 && seatNumber < danhSachGhe.size(); col++) {
                    gbc.gridx = col;
                    gbc.gridy = 1;
                    ChoNgoi cn = danhSachGhe.get(seatNumber++);
                    panelSoDoGhe.add(createSeatButtonFromChoNgoi(cn), gbc);
                }

                // ===== Lối đi =====
                gbc.gridx = 0;
                gbc.gridy = 2;
                gbc.gridwidth = 6;
                gbc.ipady = 20;
                gbc.fill = GridBagConstraints.HORIZONTAL;
                JLabel loiDi = new JLabel("← Lối đi →", SwingConstants.CENTER);
                loiDi.setFont(new Font("Segoe UI", Font.ITALIC, 12));
                loiDi.setForeground(new Color(100, 100, 100));
                panelSoDoGhe.add(loiDi, gbc);

                gbc.gridwidth = 1;
                gbc.ipady = 0;
                gbc.fill = GridBagConstraints.NONE;

                // ===== Hàng 3: Ghế 13–18 =====
                for (int col = 0; col < 6 && seatNumber < danhSachGhe.size(); col++) {
                    gbc.gridx = col;
                    gbc.gridy = 3;
                    ChoNgoi cn = danhSachGhe.get(seatNumber++);
                    panelSoDoGhe.add(createSeatButtonFromChoNgoi(cn), gbc);
                }

                // ===== Hàng 4: Ghế 19–24 =====
                for (int col = 0; col < 6 && seatNumber < danhSachGhe.size(); col++) {
                    gbc.gridx = col;
                    gbc.gridy = 4;
                    ChoNgoi cn = danhSachGhe.get(seatNumber++);
                    panelSoDoGhe.add(createSeatButtonFromChoNgoi(cn), gbc);
                }
            }

            panelSoDoGhe.revalidate();
            panelSoDoGhe.repaint();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Lỗi khi tải danh sách ghế: " + e.getMessage(),
                "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JButton createSeatButtonFromChoNgoi(ChoNgoi cn) {
        // ✅ Lấy giá từ DAO mới
        double gia = choNgoiDao.layGiaChoTheoMa(cn.getMaChoNgoi());
        String giaText;
        if (gia < 0) {
            giaText = "N/A";
        } else if (gia >= 1_000_000) {
            giaText = String.format("%.1ftr", gia / 1_000_000);
        } else if (gia >= 1_000) {
            giaText = String.format("%.0fk", gia / 1_000);
        } else {
            giaText = String.format("%.0f", gia);
        }

        // ✅ Tạo nút có 2 dòng: số ghế + giá
        JButton btn = new JButton("<html><center><b>" + cn.getSoGhe() +
                                  "</b><br><small>" + giaText + "</small></center></html>");
        btn.setPreferredSize(new Dimension(60, 55));
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        btn.setBackground(Color.WHITE);

        // ✅ Kiểm tra ghế đã bán hay chưa
        boolean daBan = veDao.isChoSold(
            danhSachLichTrinh.get(selectedTrainIndex).getMaLichTrinh(),
            cn.getMaChoNgoi()
        );

        if (daBan) {
            btn.setBackground(new Color(255, 100, 100)); // đỏ: đã bán
            btn.setEnabled(false);
        } else {
        	btn.addActionListener(e -> {
        	    selectedSeatIndex = cn.getSoGhe();
        	    highlightSelectedSeat(btn);

        	    // ✅ Gán giá mới khi chọn ghế
        	    giaVeMoi = gia;
        	    txtGiaVeMoi.setText(String.format("%,.0f", giaVeMoi));

        	    // ✅ Tính phí đổi vé (ví dụ 10% giá vé cũ)
        	    phiDoiVe = giaVeCu * 0.1;
        	    txtTienPhiDoi.setText(String.format("%,.0f", phiDoiVe));

        	    // ✅ Tính tiền bù hoặc hoàn
        	    double chenhlech = giaVeMoi - giaVeCu;
        	    if (chenhlech > 0) {
        	        tienBuThem = chenhlech + phiDoiVe;
        	        tienHoanTra = 0;
        	    } else {
        	        tienBuThem = 0;
        	        tienHoanTra = Math.abs(chenhlech) - phiDoiVe;
        	        if (tienHoanTra < 0) tienHoanTra = 0;
        	    }

        	    // ✅ Hiển thị ra giao diện
        	    txtTienBuThem.setText(String.format("%,.0f", tienBuThem));
        	    txtTienHoanTra.setText(String.format("%,.0f", tienHoanTra));

        	    System.out.println("🟢 Tính tiền: Cũ=" + giaVeCu + ", Mới=" + giaVeMoi +
        	                       ", Phí=" + phiDoiVe + ", Bù=" + tienBuThem +
        	                       ", Hoàn=" + tienHoanTra);
        	});

        }

        return btn;
    }

    
    
    private void highlightSelectedSeat(JButton selectedBtn) {
        for (Component c : panelSoDoGhe.getComponents()) {
            if (c instanceof JButton) {
                JButton b = (JButton) c;
                if (b.isEnabled()) b.setBackground(Color.WHITE);
            }
        }
        selectedBtn.setBackground(new Color(100, 200, 100)); // xanh lá cho ghế đang chọn
    }

    

    private void xuLyDoiVe() {
        if (selectedTicketIndex < 0 || selectedTrainIndex < 0 || selectedCoachIndex < 0 || selectedSeatIndex < 0) {
            JOptionPane.showMessageDialog(this,
                "Vui lòng chọn đầy đủ thông tin trước khi đổi vé!",
                "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Xác nhận đổi vé sang toa " + (selectedCoachIndex + 1) + ", ghế " + selectedSeatIndex + "?",
            "Xác nhận đổi vé", JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            // ✅ Lấy chuyến tàu và toa mới
            LichTrinh ltMoi = danhSachLichTrinh.get(selectedTrainIndex);
            ToaTau toaMoi = danhSachToa.get(selectedCoachIndex);
            List<ChoNgoi> dsCho = choNgoiDao.getByToa(toaMoi.getMaToa());

            if (selectedSeatIndex - 1 >= dsCho.size()) {
                JOptionPane.showMessageDialog(this, "Ghế không hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            ChoNgoi choMoi = dsCho.get(selectedSeatIndex - 1);
            String maChoCu = veCanDoi.getMaSoCho(); // lưu ghế cũ trước khi đổi

            // ✅ Cập nhật vé trong bảng Ve
            veCanDoi.setMaLichTrinh(ltMoi.getMaLichTrinh());
            veCanDoi.setMaSoCho(choMoi.getMaChoNgoi());
            veCanDoi.setGiaVe(java.math.BigDecimal.valueOf(giaVeMoi));
            veCanDoi.setTinhTrangVe("Đã đổi");

            boolean updated = veDao.updateVeSauKhiDoiVe(veCanDoi);

            // ✅ Cập nhật trạng thái ghế
            boolean capNhatGheMoi = choNgoiDao.capNhatTrangThaiChoSauDoiVe(choMoi.getMaChoNgoi(), "Đã bán");
            boolean capNhatGheCu = choNgoiDao.capNhatTrangThaiChoSauDoiVe(maChoCu, "Ghế trống");


            if (updated && capNhatGheMoi && capNhatGheCu) {
                // ✅ Tính toán và hiển thị kết quả
                String thongTin = String.format(
                    """
                    🎉 Đổi vé thành công!
                    -------------------------
                    Giá vé cũ: %,.0fđ
                    Giá vé mới: %,.0fđ
                    Phí đổi: %,.0fđ
                    Bù thêm: %,.0fđ
                    Hoàn trả: %,.0fđ
                    """,
                    giaVeCu, giaVeMoi, phiDoiVe, tienBuThem, tienHoanTra
                );
                JOptionPane.showMessageDialog(this, thongTin, "Thành công", JOptionPane.INFORMATION_MESSAGE);

                // ✅ Làm mới lại sơ đồ ghế để cập nhật ghế đã đổi
                loadDanhSachGhe(selectedCoachIndex);

                // ❌ KHÔNG GỌI xuLyHuyDoi() Ở ĐÂY NỮA
                // xuLyHuyDoi(); ← bỏ dòng này
            } else {
                JOptionPane.showMessageDialog(this,
                    "❌ Cập nhật vé hoặc trạng thái ghế thất bại!\nVui lòng thử lại.",
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
            }


        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Lỗi khi đổi vé: " + e.getMessage(),
                "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }



    private void xuLyHuyDoi() {
        // Hỏi xác nhận trước khi hủy
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Bạn có chắc chắn muốn hủy đổi vé và đặt lại toàn bộ dữ liệu không?",
            "Xác nhận hủy đổi",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        // 🧹 Reset biến logic
        selectedTicketIndex = -1;
        selectedTrainIndex = -1;
        selectedCoachIndex = -1;
        selectedSeatIndex = -1;
        veCanDoi = null;
        danhSachLichTrinh = null;
        danhSachToa = null;
        mapSoDoGheTheoToa.clear();

        // 🧹 Xóa dữ liệu bảng vé và chuyến tàu
        if (modelVe != null) modelVe.setRowCount(0);
        if (modelChuyenTau != null) modelChuyenTau.setRowCount(0);

        // 🧹 Xóa danh sách toa
        if (panelDanhSachToa != null) {
            panelDanhSachToa.removeAll();
            panelDanhSachToa.revalidate();
            panelDanhSachToa.repaint();
        }

        // 🧹 Xóa sơ đồ ghế (trống hoàn toàn)
        if (panelSoDoGhe != null) {
            panelSoDoGhe.removeAll();
            panelSoDoGhe.revalidate();
            panelSoDoGhe.repaint();
        }

        // 🧹 Reset các ô nhập tiền về mặc định
        giaVeCu = 0;
        giaVeMoi = 0;
        phiDoiVe = 0;
        tienBuThem = 0;
        tienHoanTra = 0;

        if (txtGiaVeCu != null) txtGiaVeCu.setText("0");
        if (txtGiaVeMoi != null) txtGiaVeMoi.setText("0");
        if (txtTienPhiDoi != null) txtTienPhiDoi.setText("0");
        if (txtTienBuThem != null) txtTienBuThem.setText("0");
        if (txtTienHoanTra != null) txtTienHoanTra.setText("0");

        // 🧹 Reset ô nhập mã vé về trống
        for (Component comp : getComponents()) {
            if (comp instanceof JPanel panel) {
                for (Component child : panel.getComponents()) {
                    if (child instanceof JTextField tf && tf.getPreferredSize().width == 200) {
                        tf.setText("");
                    }
                }
            }
        }

        // ✅ Thông báo thành công
        JOptionPane.showMessageDialog(
            this,
            "Đã hủy đổi vé, giao diện đã được đặt lại mặc định!",
            "Hoàn tất",
            JOptionPane.INFORMATION_MESSAGE
        );

        System.out.println("🧽 Toàn bộ dữ liệu đã được reset về trạng thái ban đầu.");
    }



}