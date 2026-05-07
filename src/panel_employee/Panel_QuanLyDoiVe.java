/**
 * @author Nguyễn Nam Trung Nguyên
 * Panel Đổi Vé - Cho phép khách hàng đổi vé sang chuyến tàu/ghế khác
 */
package panel_employee;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import connect_database.DatabaseConnection;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.sql.Connection;
import java.sql.DriverManager;

import dao.*;
import entity.*;
import java.util.HashMap;
import java.util.Map;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import dao.Dao_KhoangCachGa;

public class Panel_QuanLyDoiVe extends javax.swing.JPanel {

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
    private Dao_ChuyenTau daoChuyenTau;
    private Dao_ToaTau toaDao;
    private Dao_ChoNgoi choNgoiDao;
    private Dao_KhachHang khachHangDao;
    private Dao_GaTau gaTauDao; // DAO cho GaTau
    private Dao_LoaiVe loaiVeDao; // DAO cho LoaiVe
    private Dao_ChiTietTuyenDuong daoTuyenDuong;
    private Dao_LoaiToa daoLoaiToa;

    private List<VeTau> danhSachVeKhachHang;
    private List<LichTrinh> danhSachLichTrinh;
    private VeTau veCanDoi;

    private JPanel panelSoDoGhe;
   
    // toa giống
    private JPanel panelDanhSachToa;
    private JScrollPane scrollToa;
    private List<ToaTau> danhSachToa;
    private Dao_KhoangCachGa daoKhoangCachGa;

    private JTable tblChuyenTau;
    private DefaultTableModel modelChuyenTau;

 // Tiền
    private double giaVeCu = 0;
    private double giaVeMoi = 0;
    private double phiDoiVe = 0;
    private double tongTienKhachPhaiTra = 0;
    private double tienDu = 0;

    // TextField tiền
    private JTextField txtGiaVeCu;
    private JTextField txtGiaVeMoi;
    private JTextField txtTienPhiDoi;
    private JTextField txtTongTienPhaiTra;
    private JTextField txtTienKhachTra;
    private JTextField txtTienDu;


 // Định dạng giờ & ngày cho bảng chuyến tàu
    private static final java.time.format.DateTimeFormatter TIME_FMT =
            java.time.format.DateTimeFormatter.ofPattern("HH:mm");
    private static final java.time.format.DateTimeFormatter DATE_FMT =
            java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // Logic mới: Lưu sơ đồ ghế riêng cho từng toa (key: toaIndex)
    private Map<Integer, JPanel> mapSoDoGheTheoToa = new HashMap<>();

    public Panel_QuanLyDoiVe() {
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
                daoChuyenTau = new Dao_ChuyenTau(); // ✅ THÊM DÒNG NÀY
                daoKhoangCachGa = new Dao_KhoangCachGa();   // ✅ THÊM DÒNG NÀY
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
        daoTuyenDuong = new Dao_ChiTietTuyenDuong();
        daoLoaiToa = new Dao_LoaiToa();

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

     // 🔁 THAY đoạn này trong initComponents()
        String[] columnTrain = {
            "Mã lịch trình",       // 0
            "Mã chuyến tàu",       // 1
            "Ga đi",               // 2
            "Ga đến",              // 3
            "Giờ đi",              // 4
            "Giờ đến",             // 5
            "Ngày đi",             // 6
            "Ngày đến"             // 7
        };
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

                    // Không cho chọn lại đúng chuyến tàu hiện tại
                    if (maLichTrinhChon.equals(veCanDoi.getMaLichTrinh())) {
                        JOptionPane.showMessageDialog(null, 
                            "Đây là chuyến tàu hiện tại của vé, vui lòng chọn chuyến khác!",
                            "Thông báo", JOptionPane.WARNING_MESSAGE);
                        tblChuyenTau.clearSelection();
                        return;
                    }

                    // ✅ Reset toa + ghế đã chọn
                    selectedCoachIndex = -1;
                    selectedSeatIndex = -1;

                    // ✅ Load lại danh sách toa + auto load ghế (toa đầu tiên)
                    loadDanhSachToa();
                }
            }
        });


        
     // ✅ Renderer để tô màu dòng là chuyến hiện tại
     // ✅ Renderer: vừa tô màu lịch trình cũ, vừa canh giữa các cột giờ/ngày
        tblChuyenTau.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {

                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                // 🔹 Canh giữa tất cả các cột (hoặc tùy cột)
                if (c instanceof JLabel label) {
                    // nếu muốn ga đi/ga đến canh trái thì chỉnh lại ở đây
                    label.setHorizontalAlignment(SwingConstants.CENTER);
                }

                // 🔹 Tô màu dòng là lịch trình hiện tại của vé
                if (modelChuyenTau != null && veCanDoi != null && row < modelChuyenTau.getRowCount()) {
                    String maLichTrinhHienTai = veCanDoi.getMaLichTrinh();
                    String maLichTrinhTrongBang = (String) modelChuyenTau.getValueAt(row, 0);

                    if (maLichTrinhTrongBang != null && maLichTrinhTrongBang.equals(maLichTrinhHienTai)) {
                        // Dòng là lịch trình hiện tại -> đỏ
                        c.setBackground(new Color(255, 100, 100));
                        c.setForeground(Color.WHITE);
                    } else if (isSelected) {
                        // Dòng đang được chọn -> xanh
                        c.setBackground(new Color(100, 149, 237));
                        c.setForeground(Color.WHITE);
                    } else {
                        // Dòng bình thường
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
     // ✅ Bọc trong JScrollPane + set policy cuộn
        scrollToa = new JScrollPane(
                panelDanhSachToa,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        scrollToa = new JScrollPane(panelDanhSachToa);
        scrollToa.setPreferredSize(new Dimension(180, 400));
     // ✅ Cho cuộn mượt hơn (mỗi lần lăn chuột nhảy 16px)
        scrollToa.getVerticalScrollBar().setUnitIncrement(16);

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
     // ========== PANEL 4: Tính tiền và thao tác ==========
        JPanel panelThanhToan = new JPanel();
        panelThanhToan.setBackground(Color.WHITE);
        panelThanhToan.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel lblGiaVeCu = new JLabel("Giá Vé Cũ:");
        JLabel lblGiaVeMoi = new JLabel("Giá Vé Mới:");
        JLabel lblTienPhiDoi = new JLabel("Tiền Phí Đổi:");
        JLabel lblTongTienPhaiTra = new JLabel("Tổng tiền KH phải trả:");
        JLabel lblTienKhachTra = new JLabel("Tiền khách trả:");
        JLabel lblTienDu = new JLabel("Tiền dư / Còn thiếu:");

        Font labelFont = new Font("Segoe UI", Font.PLAIN, 13);
        lblGiaVeCu.setFont(labelFont);
        lblGiaVeMoi.setFont(labelFont);
        lblTienPhiDoi.setFont(labelFont);
        lblTongTienPhaiTra.setFont(labelFont);
        lblTienKhachTra.setFont(labelFont);
        lblTienDu.setFont(labelFont);

        txtGiaVeCu = new JTextField("0");
        txtGiaVeMoi = new JTextField("0");
        txtTienPhiDoi = new JTextField("0");
        txtTongTienPhaiTra = new JTextField("0");
        txtTienKhachTra = new JTextField("0");
        txtTienDu = new JTextField("0");
        // thêm để tính tiền trả
     // chỉ cho nhập ô “Tiền khách trả”
        txtGiaVeCu.setEditable(false);
        txtGiaVeMoi.setEditable(false);
        txtTienPhiDoi.setEditable(false);
        txtTongTienPhaiTra.setEditable(false);
        txtTienDu.setEditable(false);
        txtTienKhachTra.setEditable(true);

        // ⭐ Khi gõ vào ô Tiền khách trả → tự cập nhật ô Tiền dư / Thiếu
        txtTienKhachTra.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                capNhatTienDu();
            }
        });


        Font textFont = new Font("Segoe UI", Font.PLAIN, 13);
        txtGiaVeCu.setFont(textFont);
        txtGiaVeMoi.setFont(textFont);
        txtTienPhiDoi.setFont(textFont);
        txtTongTienPhaiTra.setFont(textFont);
        txtTienKhachTra.setFont(textFont);
        txtTienDu.setFont(textFont);

        Dimension textFieldSize = new Dimension(150, 35);
        txtGiaVeCu.setPreferredSize(textFieldSize);
        txtGiaVeMoi.setPreferredSize(textFieldSize);
        txtTienPhiDoi.setPreferredSize(textFieldSize);
        txtTongTienPhaiTra.setPreferredSize(textFieldSize);
        txtTienKhachTra.setPreferredSize(textFieldSize);
        txtTienDu.setPreferredSize(textFieldSize);

        // chỉ cho nhập ô “Tiền khách trả”
        txtGiaVeCu.setEditable(false);
        txtGiaVeMoi.setEditable(false);
        txtTienPhiDoi.setEditable(false);
        txtTongTienPhaiTra.setEditable(false);
        txtTienDu.setEditable(false);
        txtTienKhachTra.setEditable(true);

        // 🔘 Nút Nhận đủ tiền
        JButton btnNhanDuTien = new JButton("Nhận đủ tiền");
        btnNhanDuTien.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnNhanDuTien.setPreferredSize(new Dimension(110, 35));
        btnNhanDuTien.addActionListener(e -> nhanDuTienDoiVe());

        // Nút Đổi / Hủy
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
        layoutThanhToan.setAutoCreateGaps(true);
        layoutThanhToan.setAutoCreateContainerGaps(true);

        // 🔹 HORIZONTAL
        layoutThanhToan.setHorizontalGroup(
            layoutThanhToan.createSequentialGroup()
                .addGroup(layoutThanhToan.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addComponent(lblGiaVeCu)
                    .addComponent(lblGiaVeMoi)
                    .addComponent(lblTienPhiDoi)
                    .addComponent(lblTongTienPhaiTra)
                    .addComponent(lblTienKhachTra)
                    .addComponent(lblTienDu))
                .addGap(20)
                .addGroup(layoutThanhToan.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addComponent(txtGiaVeCu, GroupLayout.PREFERRED_SIZE, 150, GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtGiaVeMoi, GroupLayout.PREFERRED_SIZE, 150, GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTienPhiDoi, GroupLayout.PREFERRED_SIZE, 150, GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTongTienPhaiTra, GroupLayout.PREFERRED_SIZE, 150, GroupLayout.PREFERRED_SIZE)
                    // ô Tiền khách trả + nút Nhận đủ tiền nằm cùng hàng
                    .addGroup(layoutThanhToan.createSequentialGroup()
                        .addComponent(txtTienKhachTra, GroupLayout.PREFERRED_SIZE, 150, GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnNhanDuTien))
                    .addComponent(txtTienDu, GroupLayout.PREFERRED_SIZE, 150, GroupLayout.PREFERRED_SIZE))
                .addGap(30)
                .addGroup(layoutThanhToan.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addComponent(btnDoiVe, GroupLayout.PREFERRED_SIZE, 120, GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnHuyDoi, GroupLayout.PREFERRED_SIZE, 120, GroupLayout.PREFERRED_SIZE))
        );

        // 🔹 VERTICAL
        layoutThanhToan.setVerticalGroup(
            layoutThanhToan.createSequentialGroup()
                .addGroup(layoutThanhToan.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(lblGiaVeCu)
                    .addComponent(txtGiaVeCu, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnDoiVe, GroupLayout.PREFERRED_SIZE, 40, GroupLayout.PREFERRED_SIZE))
                .addGroup(layoutThanhToan.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(lblGiaVeMoi)
                    .addComponent(txtGiaVeMoi, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnHuyDoi, GroupLayout.PREFERRED_SIZE, 40, GroupLayout.PREFERRED_SIZE))
                .addGroup(layoutThanhToan.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTienPhiDoi)
                    .addComponent(txtTienPhiDoi, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
                .addGroup(layoutThanhToan.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTongTienPhaiTra)
                    .addComponent(txtTongTienPhaiTra, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
                .addGroup(layoutThanhToan.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTienKhachTra)
                    .addComponent(txtTienKhachTra, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnNhanDuTien, GroupLayout.PREFERRED_SIZE, 35, GroupLayout.PREFERRED_SIZE))
                .addGroup(layoutThanhToan.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTienDu)
                    .addComponent(txtTienDu, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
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

                // ✅ Hiển thị dạng: 120,000 (không số lẻ)
                String giaText;
                if (gia < 0) {
                    giaText = "N/A";
                } else {
                    giaText = String.format("%,.0f", gia);
                }

                // ✅ Text hiển thị 2 dòng: số ghế + giá
                btn.setText("<html><center><b>" + seatNumber + "</b><br><small>" + giaText + "</small></center></html>");

                // ✅ Màu ghế theo trạng thái
                boolean daBan = false;
                if (veCanDoi != null) { // tránh lỗi null khi vừa mở panel chưa chọn vé
                    daBan = veDao.isChoSold(veCanDoi.getMaLichTrinh(), cn.getMaChoNgoi());
                }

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
        if (modelVe != null) modelVe.setRowCount(0);

        if (maVe == null || maVe.trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng nhập mã vé!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        maVe = maVe.trim();

        String sql =
                "SELECT v.MaVe, v.TenHanhKhach, v.TinhTrangVe, v.GiaVe, v.MaLichTrinh, v.MaSoCho, " +
                "       gDi.TenGa AS gaDi, gDen.TenGa AS gaDen, " +
                "       ISNULL(lv.TenLoaiVe, v.MaLoaiVe) AS LoaiVe " +
                "FROM Ve v " +
                "JOIN LichTrinh lt ON v.MaLichTrinh = lt.MaLichTrinh " +
                "JOIN ChuyenTau ct ON lt.MaChuyenTau = ct.MaChuyenTau " +
                "JOIN Ga gDi ON ct.GaDi = gDi.MaGa " +
                "JOIN Ga gDen ON ct.GaDen = gDen.MaGa " +
                "LEFT JOIN LoaiVe lv ON v.MaLoaiVe = lv.MaLoaiVe " +
                "WHERE v.MaVe = ?";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maVe);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Không tìm thấy vé với mã: " + maVe,
                            "Thông báo",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    return;
                }

                String tinhTrangVe = rs.getString("TinhTrangVe");

                // ✅ CHẶN VÉ ĐÃ ĐỔI
                if (tinhTrangVe != null && tinhTrangVe.trim().equalsIgnoreCase("Đã đổi")) {
                    JOptionPane.showMessageDialog(
                            this,
                            "⚠️ Vé này đã được đổi.\n"
                          + "Vé không còn hiệu lực và không thể thực hiện thêm thao tác nào.",
                            "Vé không còn hiệu lực",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }

                // ✅ Đổ lên bảng
                if (modelVe != null) {
                    modelVe.addRow(new Object[]{
                            rs.getString("MaVe"),
                            rs.getString("TenHanhKhach"),
                            rs.getString("gaDi"),
                            rs.getString("gaDen"),
                            rs.getString("LoaiVe")
                    });
                }

                // ✅ Lấy đối tượng vé để đổi
                VeTau ve = veDao.getVeByMaVe(maVe);
                if (ve == null) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Không tìm thấy dữ liệu chi tiết của vé!",
                            "Lỗi",
                            JOptionPane.ERROR_MESSAGE
                    );
                    return;
                }

                veCanDoi = ve;

                // ✅ NEW: auto chọn dòng vé vừa tìm thấy để user khỏi phải click lại
                if (tblDanhSachVe != null && tblDanhSachVe.getRowCount() > 0) {
                    tblDanhSachVe.setRowSelectionInterval(0, 0);
                    selectedTicketIndex = 0;
                }

                // ✅ NEW: THÔNG BÁO "vé đã tìm thấy" + nhắc thao tác tiếp theo
                JOptionPane.showMessageDialog(
                        this,
                        "✅ Vé đã tìm thấy!\n\n"
                      + "👉 Vui lòng nhấn vào vé ở bảng bên dưới (nếu chưa được chọn),\n"
                      + "sau đó hãy chọn 1 lịch trình ở bảng \"Danh Sách Chuyến Tàu\" để đổi vé.",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE
                );

                // Update UI giá vé cũ
                try {
                    giaVeCu = ve.getGiaVe().doubleValue();
                    if (txtGiaVeCu != null) {
                        txtGiaVeCu.setText(String.format("%,.0f", giaVeCu));
                    }
                } catch (Exception ignore) {}

                // Load danh sách lịch trình để đổi
                try {
                    danhSachLichTrinh = lichTrinhDao.getLichTrinhCungNgayCungTuyen(ve.getMaLichTrinh());
                    hienThiDanhSachChuyenTau(danhSachLichTrinh);
                    if (tblChuyenTau != null) tblChuyenTau.repaint();
                } catch (Exception ignore) {}

                System.out.println("✅ Tìm vé OK: " + ve.getMaVe() + " | Trạng thái: " + ve.getTinhTrangVe());
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi khi tìm vé: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }



    
    /**
     * Hiển thị danh sách chuyến tàu của ngày đó vào bảng bên dưới
     */
    private void hienThiDanhSachChuyenTau(List<LichTrinh> list) {
        try {
            modelChuyenTau.setRowCount(0);

            if (list == null || list.isEmpty()) {
                return;
            }

            for (LichTrinh lt : list) {
                // 🔹 Lấy thông tin chuyến tàu
                ChuyenTau ct = daoChuyenTau.getByMa(lt.getMaChuyenTau());

                String gaDi = "N/A";
                String gaDen = "N/A";
                if (ct != null) {
                    gaDi = gaTauDao.getTenGaByMa(ct.getGaDi());
                    gaDen = gaTauDao.getTenGaByMa(ct.getGaDen());
                }

                // 🔹 Lấy & format thời gian đi
                String gioDi = "";
                String ngayDi = "";
                if (lt.getThoiGianKhoiHanh() != null) {
                    LocalDateTime kh = lt.getThoiGianKhoiHanh().toLocalDateTime();
                    gioDi  = kh.toLocalTime().format(TIME_FMT);      // HH:mm
                    ngayDi = kh.toLocalDate().format(DATE_FMT);      // dd/MM/yyyy
                }

                // 🔹 Lấy & format thời gian đến
                String gioDen = "";
                String ngayDen = "";
                if (lt.getThoiGianDuKienDen() != null) {
                    LocalDateTime den = lt.getThoiGianDuKienDen().toLocalDateTime();
                    gioDen  = den.toLocalTime().format(TIME_FMT);
                    ngayDen = den.toLocalDate().format(DATE_FMT);
                }

                // 🔹 Thêm dòng vào bảng (đúng với 8 cột đã khai báo)
                modelChuyenTau.addRow(new Object[]{
                    lt.getMaLichTrinh(),                     // 0 - Mã lịch trình
                    (ct != null ? ct.getMaChuyenTau() : ""), // 1 - Mã chuyến tàu
                    gaDi,                                    // 2 - Ga đi
                    gaDen,                                   // 3 - Ga đến
                    gioDi,                                   // 4 - Giờ đi (HH:mm)
                    gioDen,                                  // 5 - Giờ đến (HH:mm)
                    ngayDi,                                  // 6 - Ngày đi (dd/MM/yyyy)
                    ngayDen                                  // 7 - Ngày đến (dd/MM/yyyy)
                });
            }

         

            // 🔹 Set width nhẹ cho dễ nhìn (tùy bạn chỉnh thêm)
            tblChuyenTau.getColumnModel().getColumn(0).setPreferredWidth(90);  // mã lịch trình
            tblChuyenTau.getColumnModel().getColumn(1).setPreferredWidth(90);  // mã chuyến
            tblChuyenTau.getColumnModel().getColumn(2).setPreferredWidth(120); // ga đi
            tblChuyenTau.getColumnModel().getColumn(3).setPreferredWidth(120); // ga đến
            tblChuyenTau.getColumnModel().getColumn(4).setPreferredWidth(70);  // giờ đi
            tblChuyenTau.getColumnModel().getColumn(5).setPreferredWidth(70);  // giờ đến
            tblChuyenTau.getColumnModel().getColumn(6).setPreferredWidth(90);  // ngày đi
            tblChuyenTau.getColumnModel().getColumn(7).setPreferredWidth(90);  // ngày đến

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

 // ✅ Load toa + set màu đúng (VIP trắng + viền đen)
    private void loadDanhSachToa() {
        try {
            if (selectedTrainIndex < 0 || danhSachLichTrinh == null || danhSachLichTrinh.isEmpty()) {
                panelDanhSachToa.removeAll();
                panelDanhSachToa.revalidate();
                panelDanhSachToa.repaint();

                panelSoDoGhe.removeAll();
                panelSoDoGhe.revalidate();
                panelSoDoGhe.repaint();
                return;
            }

            LichTrinh lt = danhSachLichTrinh.get(selectedTrainIndex);
            String maTau = (lt.getMaTau() != null) ? lt.getMaTau().trim() : "";

            danhSachToa = toaDao.getToaByMaTau(maTau);

            panelDanhSachToa.removeAll();

            if (danhSachToa == null || danhSachToa.isEmpty()) {
                JLabel lbl = new JLabel("⚠️ Không có toa nào cho tàu " + maTau);
                lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
                panelDanhSachToa.add(lbl);

                panelSoDoGhe.removeAll();
                panelSoDoGhe.revalidate();
                panelSoDoGhe.repaint();
                return;
            }

            if (selectedCoachIndex < 0 || selectedCoachIndex >= danhSachToa.size()) {
                selectedCoachIndex = 0;
            }

            for (int i = 0; i < danhSachToa.size(); i++) {
                ToaTau toa = danhSachToa.get(i);

                String loaiToa = "";
                try {
                    loaiToa = (toa.getLoaiToa() != null) ? toa.getLoaiToa().trim() : "";
                } catch (Exception ignore) {}

                JButton btnToa = new JButton("Toa " + toa.getSoToa());
                btnToa.setAlignmentX(Component.CENTER_ALIGNMENT);
                btnToa.setMaximumSize(new Dimension(160, 60));
                btnToa.setFont(new Font("Segoe UI", Font.BOLD, 14));
                btnToa.setFocusPainted(false);

                // ✅ quan trọng để màu nền hiện đúng
                btnToa.setOpaque(true);
                btnToa.setContentAreaFilled(true);

                Color bg = getCoachColor(loaiToa);
                btnToa.setBackground(bg);

                // ✅ chữ tự đổi cho dễ nhìn
                // VIP trắng / vàng / xanh nhạt -> chữ đen, còn lại -> chữ trắng
                if (bg.equals(Color.WHITE) || bg.equals(new Color(255, 215, 0)) || bg.equals(new Color(144, 238, 144))) {
                    btnToa.setForeground(Color.BLACK);
                } else {
                    btnToa.setForeground(Color.WHITE);
                }

                // ✅ viền: VIP luôn viền đen, toa đang chọn viền đen đậm hơn
                boolean isVip = bg.equals(Color.WHITE); // VIP = trắng theo mapping
                if (i == selectedCoachIndex) {
                    btnToa.setBorder(BorderFactory.createLineBorder(Color.BLACK, 3));
                } else {
                    btnToa.setBorder(
                            isVip
                                    ? BorderFactory.createLineBorder(Color.BLACK, 2) // VIP viền đen cho rõ
                                    : BorderFactory.createLineBorder(new Color(200, 200, 200), 1)
                    );
                }

                final int idx = i;
                btnToa.addActionListener(e -> {
                    selectedCoachIndex = idx;
                    selectedSeatIndex = -1;

                    // refresh highlight
                    for (Component c : panelDanhSachToa.getComponents()) {
                        if (c instanceof JButton b) {
                            // trả về viền mặc định theo VIP hay không
                            Color bBg = b.getBackground();
                            boolean bVip = bBg != null && bBg.equals(Color.WHITE);
                            b.setBorder(bVip
                                    ? BorderFactory.createLineBorder(Color.BLACK, 2)
                                    : BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
                        }
                    }
                    btnToa.setBorder(BorderFactory.createLineBorder(Color.BLACK, 3));

                    try {
                        loadDanhSachGhe(selectedCoachIndex);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                });

                panelDanhSachToa.add(btnToa);
                panelDanhSachToa.add(Box.createVerticalStrut(8));
            }

            panelDanhSachToa.revalidate();
            panelDanhSachToa.repaint();

            loadDanhSachGhe(selectedCoachIndex);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Lỗi khi load danh sách toa: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }


 // ✅ MÀU TOA (theo bạn yêu cầu): VIP = trắng
    private Color getCoachColor(String loaiToa) {
        if (loaiToa == null) return new Color(70, 130, 180);

        String lt = loaiToa.trim().toUpperCase();

        // Giường nằm: GN4/GN6...
        if (lt.startsWith("GN")) return new Color(0, 0, 139);

        switch (lt) {
            case "GC":
                return new Color(255, 215, 0);      // Ghế cứng: vàng
            case "GM":
                return new Color(144, 238, 144);    // Ghế mềm: xanh nhạt
            case "VIP":
            case "TV": // ✅ nếu hệ bạn đang lưu VIP dưới mã "TV"
                return Color.WHITE;                // ✅ VIP = trắng
            default:
                return new Color(70, 130, 180);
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

                // Hàng 1: 1–6
                for (int col = 0; col < 6 && seatNumber < danhSachGhe.size(); col++) {
                    gbc.gridx = col;
                    gbc.gridy = 0;
                    ChoNgoi cn = danhSachGhe.get(seatNumber++);
                    panelSoDoGhe.add(createSeatButtonFromChoNgoi(cn, toaIndex), gbc);
                }

                // Hàng 2: 7–12
                for (int col = 0; col < 6 && seatNumber < danhSachGhe.size(); col++) {
                    gbc.gridx = col;
                    gbc.gridy = 1;
                    ChoNgoi cn = danhSachGhe.get(seatNumber++);
                    panelSoDoGhe.add(createSeatButtonFromChoNgoi(cn, toaIndex), gbc);
                }

                // Lối đi
                // ... giữ nguyên ...

                // Hàng 3: 13–18
                for (int col = 0; col < 6 && seatNumber < danhSachGhe.size(); col++) {
                    gbc.gridx = col;
                    gbc.gridy = 3;
                    ChoNgoi cn = danhSachGhe.get(seatNumber++);
                    panelSoDoGhe.add(createSeatButtonFromChoNgoi(cn, toaIndex), gbc);
                }

                // Hàng 4: 19–24
                for (int col = 0; col < 6 && seatNumber < danhSachGhe.size(); col++) {
                    gbc.gridx = col;
                    gbc.gridy = 4;
                    ChoNgoi cn = danhSachGhe.get(seatNumber++);
                    panelSoDoGhe.add(createSeatButtonFromChoNgoi(cn, toaIndex), gbc);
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


    private JButton createSeatButtonFromChoNgoi(ChoNgoi cn, int toaIndex) {
        // Lấy lịch trình & toa tương ứng
        LichTrinh ltHienTai = danhSachLichTrinh.get(selectedTrainIndex);
        ToaTau toa = danhSachToa.get(toaIndex);

        // ✅ TÍNH GIÁ SAU KHOẢNG CÁCH & HỆ SỐ TOA
        double gia = tinhGiaChoSauHeSo(cn, toa, ltHienTai);

        // ✅ Hiển thị dạng: 120,000 (không số lẻ)
        String giaText = String.format("%,.0f", gia);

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
            btn.setBackground(new Color(255, 100, 100)); // đỏ
            btn.setEnabled(false);
        } else {
        	btn.addActionListener(e -> {
        	    selectedSeatIndex = cn.getSoGhe();
        	    highlightSelectedSeat(btn);

        	    // 👉 GIÁ VÉ MỚI = giá đã nhân hệ số
        	    giaVeMoi = gia;
        	    txtGiaVeMoi.setText(String.format("%,.0f", giaVeMoi));

        	    // Phí đổi = 10% giá vé cũ
        	    phiDoiVe = giaVeCu * 0.1;
        	    txtTienPhiDoi.setText(String.format("%,.0f", phiDoiVe));

        	    // chênh lệch = giá mới - giá cũ
        	    double chenhlech = giaVeMoi - giaVeCu;

        	    // tổng khách phải trả thêm = chênh lệch + phí đổi (nếu > 0), nếu <= 0 thì KH không phải trả thêm
        	    double tongRaw = chenhlech + phiDoiVe;
        	    if (tongRaw > 0) {
        	        tongTienKhachPhaiTra = tongRaw;
        	    } else {
        	        tongTienKhachPhaiTra = 0;
        	    }

        	    txtTongTienPhaiTra.setText(String.format("%,.0f", tongTienKhachPhaiTra));

        	    // mỗi lần chọn ghế mới → reset tiền khách trả & tiền dư
        	    txtTienKhachTra.setText("0");
        	    tienDu = 0;
        	    txtTienDu.setText("0");

        	    System.out.println("🟢 Tính tiền đổi vé:");
        	    System.out.println("   Giá cũ   = " + giaVeCu);
        	    System.out.println("   Giá mới  = " + giaVeMoi);
        	    System.out.println("   Phí đổi  = " + phiDoiVe);
        	    System.out.println("   Tổng KH trả thêm = " + tongTienKhachPhaiTra);
        	});

        }

        return btn;
    }


    /** Parse số tiền có dấu . hoặc , ngăn cách */
    private double parseMoney(String text) {
        if (text == null) return 0;
        try {
            String clean = text.replace(".", "").replace(",", "").trim();
            if (clean.isEmpty()) return 0;
            return Double.parseDouble(clean);
        } catch (Exception e) {
            return 0;
        }
    }

    /** Cập nhật tiền dư / còn thiếu dựa trên Tổng phải trả + Tiền khách trả */
    /** Cập nhật tiền dư / còn thiếu dựa trên Tổng phải trả + Tiền khách trả */
    private void capNhatTienDu() {
        double tong = parseMoney(txtTongTienPhaiTra.getText());
        double khachTra = parseMoney(txtTienKhachTra.getText());

        tongTienKhachPhaiTra = tong;
        tienDu = khachTra - tongTienKhachPhaiTra;

        // Nếu chưa có gì hoặc cả 2 đều 0 → để "0"
        if (tong == 0 && khachTra == 0) {
            txtTienDu.setText("0");
            return;
        }

        if (tienDu >= 0) {
            // Khách trả dư
            txtTienDu.setText("Dư " + String.format("%,.0f", tienDu) + " đ");
        } else {
            // Khách còn thiếu
            txtTienDu.setText("Thiếu " + String.format("%,.0f", -tienDu) + " đ");
        }
    }


    /** Nút “Nhận đủ tiền” → copy Tổng KH phải trả xuống Tiền khách trả, rồi tính tiền dư */
    private void nhanDuTienDoiVe() {
        txtTienKhachTra.setText(txtTongTienPhaiTra.getText());
        capNhatTienDu();
    }


    /** ✅ HỆ SỐ KHOẢNG CÁCH – giống Panel_ThanhToan */
    private double getHesoKhoangCach(double khoangCach) {
        if (khoangCach <= 100) {
            return 1.1;
        } else if (khoangCach <= 300) {
            return 1.25;
        } else if (khoangCach <= 800) {
            return 1.5;
        } else {
            return 2.0;
        }
    }

    /** ✅ HỆ SỐ LOẠI TOA – giống Panel_ThanhToan */
    private double getHesoLoaiToa(String loaiToa) {
        if (loaiToa == null) return 1.0;

        switch (loaiToa.toUpperCase()) {
            case "GC":
                return 1.0;
            case "GM":
                return 1.2;
            case "GN4":
                return 1.4;
            case "GN6":
                return 1.6;
            case "VIP":
                return 2.0;
            default:
                return 1.0;
        }
    }


    /**
     * Tính giá cuối cùng cho 1 chỗ:
     *  - giáChỗCơBản: lấy từ bảng ChoNgoi (giá chỗ)
     *  - hệ số khoảng cách: theo ga đi / ga đến của LịchTrinh (KhoangCachGa)
     *  - hệ số toa: theo mã loại toa (GC / GM / GN4 / GN6 / VIP) giống Panel_ThanhToan
     */
    private double tinhGiaChoSauHeSo(ChoNgoi cn, ToaTau toa, LichTrinh lt) {
        // 1. Giá chỗ cơ bản (giá gốc của ghế)
        double giaCoBan = choNgoiDao.layGiaChoTheoMa(cn.getMaChoNgoi());

        // 2. Lấy ga đi / ga đến từ ChuyenTau
        ChuyenTau ct = daoChuyenTau.getByMa(lt.getMaChuyenTau());
        String maGaDi  = (ct != null) ? ct.getGaDi()  : null;
        String maGaDen = (ct != null) ? ct.getGaDen() : null;

        // 3. Lấy khoảng cách từ bảng KhoangCachGa – thử cả 2 chiều
        double khoangCach = 0;
        if (maGaDi != null && maGaDen != null) {
            khoangCach = daoKhoangCachGa.getKhoangCach(maGaDi, maGaDen);

            if (khoangCach <= 0) {
                System.out.println("⚠️ Không tìm thấy KC " + maGaDi + " → " + maGaDen
                        + ", thử lại " + maGaDen + " → " + maGaDi);
                khoangCach = daoKhoangCachGa.getKhoangCach(maGaDen, maGaDi);
            }
        }

        // 4. Hệ số khoảng cách – giống Panel_ThanhToan
        double heSoKhoangCach;
        if (khoangCach <= 0) {
            heSoKhoangCach = 1.0;
            System.err.println("⚠️ Không tìm thấy khoảng cách ở cả 2 chiều → dùng hệ số KC = 1.0");
            khoangCach = 0;
        } else {
            heSoKhoangCach = getHesoKhoangCach(khoangCach);
        }

        // 5. Hệ số loại toa – giống Panel_ThanhToan
        String loaiToa = (toa != null) ? toa.getLoaiToa() : null;   // VD: GC / GM / GN4 / GN6 / VIP
        double heSoToa = getHesoLoaiToa(loaiToa != null ? loaiToa : "");

        // 6. Tính giá vé cuối cùng
        double giaVe = giaCoBan * heSoKhoangCach * heSoToa;

        // 7. Log cho dễ debug
        System.out.println("┌──────── GIÁ GHẾ ĐỔI VÉ ────────┐");
        System.out.println("│ Ga đi → Ga đến: " + maGaDi + " → " + maGaDen);
        System.out.println("│ Khoảng cách sử dụng: " + khoangCach + " km");
        System.out.println("│ Hệ số KC: " + heSoKhoangCach);
        System.out.println("│ Loại toa: " + (loaiToa != null ? loaiToa : "null"));
        System.out.println("│ Hệ số toa: " + heSoToa);
        System.out.println("│ Giá cơ bản (ghế): " + giaCoBan);
        System.out.println("│ → Giá vé mới: " + giaVe);
        System.out.println("└───────────────────────────────┘");

        return giaVe;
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

    

    /**
     * Xử lý đổi vé:
     * - Kiểm tra đã chọn vé, chuyến, toa, ghế
     * - Kiểm tra tiền khách trả có đủ không
     * - Cập nhật vé + trạng thái ghế trong CSDL (transaction)
     * - Cập nhật đối tượng veCanDoi trong bộ nhớ
     * - Hiển thị 1 hộp thoại: thông báo đổi vé thành công + hỏi có in vé không
     */
    private void xuLyDoiVe() {
        // 1. Kiểm tra đã chọn đủ thông tin chưa
        if (selectedTicketIndex < 0 || selectedTrainIndex < 0
                || selectedCoachIndex < 0 || selectedSeatIndex < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng chọn đầy đủ vé, chuyến tàu, toa và ghế trước khi đổi vé!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // 2. Cập nhật lại tiền dư / thiếu theo tổng phải trả + tiền khách trả hiện tại
        capNhatTienDu();

        // Nếu tổng phải trả > 0 mà khách trả chưa đủ → không cho đổi
        if (tongTienKhachPhaiTra > 0 && tienDu < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Khách trả chưa đủ tiền.\nCòn thiếu: " + String.format("%,.0f", -tienDu) + " đ",
                    "Thiếu tiền",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // 3. Xác nhận lần cuối trước khi đổi vé (POPUP 1)
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Xác nhận đổi vé sang toa " + (selectedCoachIndex + 1)
                        + ", ghế " + selectedSeatIndex + "?",
                "Xác nhận đổi vé",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            // 4. Lấy lịch trình & toa mới
            LichTrinh ltMoi = danhSachLichTrinh.get(selectedTrainIndex);
            ToaTau toaMoi = danhSachToa.get(selectedCoachIndex);
            List<ChoNgoi> dsCho = choNgoiDao.getByToa(toaMoi.getMaToa());

            // selectedSeatIndex đang là SỐ GHẾ (1-based) → trừ 1 để lấy index trong list
            int gheIndex = selectedSeatIndex - 1;
            if (gheIndex < 0 || gheIndex >= dsCho.size()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Ghế không hợp lệ!",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            ChoNgoi choMoi = dsCho.get(gheIndex);

            // 5. Mã ghế cũ & mới
            String maChoCu = veCanDoi.getMaSoCho();     // ghế cũ
            String maChoMoi = choMoi.getMaChoNgoi();    // ghế mới

            // 6. Thực hiện cập nhật xuống DB bằng transaction
            Connection conn = null;
            String maVeCu = veCanDoi.getMaVe();
            String maVeMoi = null;

            try {
                conn = DatabaseConnection.getInstance().getConnection();
                conn.setAutoCommit(false); // bắt đầu transaction

                // ✅ Dùng DAO để sinh mã vé mới theo chuẩn VyyyyMMddxxxxx
                Dao_VeTau daoVe = new Dao_VeTau(conn);
                int seq = daoVe.getNextMaVeSequence();
                maVeMoi = Dao_VeTau.generateMaVe(seq);

                // (A) Update vé cũ -> Đã đổi (KHÔNG đổi ghế/lịch trình của vé cũ)
                String sqlUpdateVeCu =
                        "UPDATE Ve SET TinhTrangVe = N'Đã đổi' WHERE MaVe = ?";

                // (B) Insert vé mới (vé hợp lệ) -> Đã bán + ghế mới + lịch trình mới
                // Dùng đúng hàm insertSimple đang có của Dao_VeTau
                java.math.BigDecimal giaVeMoiBD = java.math.BigDecimal.valueOf(giaVeMoi);
                VeTau veMoi = new VeTau(
                        maVeMoi,
                        veCanDoi.getMaKH(),
                        ltMoi.getMaLichTrinh(),
                        veCanDoi.getMaLoaiVe(),
                        maChoMoi,
                        veCanDoi.getTenHanhKhach(),
                        veCanDoi.getSoCCCD(),
                        "Đã bán",
                        veCanDoi.isKhuHoi(),
                        giaVeMoiBD,
                        veCanDoi.getGiaGiam()
                );
                // nếu entity VeTau của bạn có MaHD thì giữ nguyên (để khỏi vỡ FK/chức năng khác)
                try {
                    veMoi.setMaHD(veCanDoi.getMaHD());
                } catch (Exception ignore) {
                    // Nếu project bạn không có MaHD trong VeTau thì bỏ qua
                }

                String sqlUpdateChoCu =
                        "UPDATE ChoNgoi SET TrangThaiCho = N'Ghế trống' WHERE MaChoNgoi = ?";

                String sqlUpdateChoMoi =
                        "UPDATE ChoNgoi SET TrangThaiCho = N'Đã bán' WHERE MaChoNgoi = ?";

                // 6.1 Update vé cũ
                try (PreparedStatement stmt = conn.prepareStatement(sqlUpdateVeCu)) {
                    stmt.setString(1, maVeCu);
                    stmt.executeUpdate();
                }

                // 6.2 Insert vé mới
                boolean okInsert = daoVe.insertSimple(veMoi);
                if (!okInsert) {
                    throw new SQLException("Insert vé mới thất bại (MaVeMoi=" + maVeMoi + ")");
                }

                // 6.3 Ghế cũ → Ghế trống
                try (PreparedStatement stmt = conn.prepareStatement(sqlUpdateChoCu)) {
                    stmt.setString(1, maChoCu);
                    stmt.executeUpdate();
                }

                // 6.4 Ghế mới → Đã bán
                try (PreparedStatement stmt = conn.prepareStatement(sqlUpdateChoMoi)) {
                    stmt.setString(1, maChoMoi);
                    stmt.executeUpdate();
                }

                conn.commit();
            } catch (SQLException ex) {
                ex.printStackTrace();
                if (conn != null) {
                    try { conn.rollback(); } catch (SQLException rollEx) { rollEx.printStackTrace(); }
                }
                JOptionPane.showMessageDialog(
                        this,
                        "Lỗi khi đổi vé (tạo vé mới / cập nhật ghế): " + ex.getMessage(),
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            } finally {
                if (conn != null) {
                    try { conn.setAutoCommit(true); } catch (SQLException ex) { ex.printStackTrace(); }
                }
            }

            // 7. Cập nhật lại đối tượng veCanDoi trong bộ nhớ -> giờ đại diện cho VÉ MỚI để in
            veCanDoi.setMaVe(maVeMoi);
            veCanDoi.setMaLichTrinh(ltMoi.getMaLichTrinh());
            veCanDoi.setMaSoCho(maChoMoi);
            veCanDoi.setGiaVe(java.math.BigDecimal.valueOf(giaVeMoi));
            veCanDoi.setTinhTrangVe("Đã bán");

            // 8. Popup hỏi in vé (POPUP 2)
            String msg = "Đổi vé thành công.\n"
                    + "Mã vé mới: " + maVeMoi + "\n"
                    + "Sang toa " + (selectedCoachIndex + 1) + ", ghế " + selectedSeatIndex + ".\n"
                    + "Bạn có muốn in vé mới ngay bây giờ không?";

            int inVe = JOptionPane.showConfirmDialog(
                    this,
                    msg,
                    "Đổi vé thành công",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.INFORMATION_MESSAGE
            );

            if (inVe == JOptionPane.YES_OPTION) {
                java.util.List<VeTau> dsIn = new java.util.ArrayList<>();
                dsIn.add(veCanDoi); // in vé mới
                Panel_QuanLyInVeTau.showTickets(dsIn);
            }

            // 9. Vẽ lại sơ đồ ghế để cập nhật màu ghế cũ/mới
            loadDanhSachGhe(selectedCoachIndex);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi khi xử lý đổi vé: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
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
     // 🧹 Reset các ô nhập tiền về mặc định
        giaVeCu = 0;
        giaVeMoi = 0;
        phiDoiVe = 0;
        tongTienKhachPhaiTra = 0;
        tienDu = 0;

        if (txtGiaVeCu != null) txtGiaVeCu.setText("0");
        if (txtGiaVeMoi != null) txtGiaVeMoi.setText("0");
        if (txtTienPhiDoi != null) txtTienPhiDoi.setText("0");
        if (txtTongTienPhaiTra != null) txtTongTienPhaiTra.setText("0");
        if (txtTienKhachTra != null) txtTienKhachTra.setText("0");
        if (txtTienDu != null) txtTienDu.setText("0");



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