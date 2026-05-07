package panel_employee;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.ListSelectionListener;
import javax.swing.event.ListSelectionEvent;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.event.DocumentListener;
import javax.swing.event.DocumentEvent;

/**
 * @author Nguyễn Nam Trung Nguyên
 */
public class Panel_QuanLyTraVe extends JPanel {

    // Components
    private JTable ticketTable;
    private JTable returnedTicketTable;
    private JTextField txtSearch;
    private JTextField txtGiaVe;
    private JTextField txtPhanTramHoan;
    private JTextField txtTienHoanTra;

    // ✅ Các ô thời gian
    private JTextField txtNgayKhoiHanh;
    private JTextField txtGioKhoiHanh;
    private JTextField txtNgayTraVe;
    private JTextField txtGioTraVe;
    private JTextField txtThoiGianConLai; // số giờ còn lại

    // ✅ Tiền khách trả
    private JTextField txtTienKhachTra;
 // ✅ Tiền dư (chỉ hiển thị, không lưu DB)
    private JTextField txtTienDu;
    private JButton btnTienDu;

    
    private JButton btnTim;
    private JButton btnTraVe;
    private JButton btnHuyVe;
    private JButton btnNhanDuTien;

    private DefaultTableModel ticketTableModel;
    private DefaultTableModel returnedTableModel;

    public Panel_QuanLyTraVe() {
        initComponents();
        // 🔹 Load danh sách vé đã trả ngay khi mở panel
        loadReturnedTicketsFromDB();

        btnTim.addActionListener(e -> searchTicket());
        btnTraVe.addActionListener(e -> returnTicket());
        btnNhanDuTien.addActionListener(e -> nhanDuTien());
        btnHuyVe.addActionListener(e -> clearPriceInfo());

        // Khi chọn 1 vé → xem trước thông tin hoàn
        ticketTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    tinhTienHoanXemTruoc();
                }
            }
        });

        // ✅ Khi người dùng nhập tay "Tiền khách trả" → tự tính lại "Tiền dư"
        txtTienKhachTra.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                tinhTienDu();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                tinhTienDu();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                tinhTienDu();
            }
        });
    }


    private void initComponents() {
        setBackground(new Color(250, 250, 250));
        setLayout(new BorderLayout(0, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel panelA = createPanelA();
        JPanel panelBottom = new JPanel(new GridLayout(1, 2, 20, 0));
        panelBottom.setBackground(new Color(250, 250, 250));

        JPanel panelB1 = createPanelB1();
        JPanel panelB2 = createPanelB2();

        panelBottom.add(panelB1);
        panelBottom.add(panelB2);

        add(panelA, BorderLayout.NORTH);
        add(panelBottom, BorderLayout.CENTER);
    }

    /**
     * Panel A - Bảng vé
     */
    private JPanel createPanelA() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(new Color(250, 250, 250));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(250, 250, 250));

        JLabel lblTitle = new JLabel("Thông tin vé");
        lblTitle.setFont(new Font("Arial", Font.ITALIC | Font.BOLD, 16));
        lblTitle.setForeground(new Color(59, 59, 59));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        searchPanel.setBackground(new Color(250, 250, 250));

        txtSearch = new JTextField(20);
        txtSearch.setFont(new Font("Arial", Font.PLAIN, 14));
        txtSearch.setPreferredSize(new Dimension(200, 30));

        btnTim = new JButton("Tìm");
        btnTim.setFont(new Font("Arial", Font.BOLD, 14));
        btnTim.setPreferredSize(new Dimension(80, 30));
        btnTim.setBackground(new Color(70, 130, 180));
        btnTim.setForeground(Color.black);
        btnTim.setFocusPainted(false);
        btnTim.setCursor(new Cursor(Cursor.HAND_CURSOR));

        searchPanel.add(new JLabel("Mã vé:"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnTim);

        topPanel.add(lblTitle, BorderLayout.WEST);
        topPanel.add(searchPanel, BorderLayout.EAST);

        String[] columns = {
                "Mã vé",
                "Tên",
                "Ngày khởi hành ",
                "Ngày kết thúc ",
                "Ga đi",
                "Ga đến",
                "Toa - Loại ghế", // đang dùng để hiển thị maSoCho
                "Loại",
                "Giá"
        };
        ticketTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        ticketTable = new JTable(ticketTableModel);

        ticketTable.setFont(new Font("Arial", Font.PLAIN, 13));
        ticketTable.setRowHeight(30);
        ticketTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        ticketTable.getTableHeader().setBackground(new Color(70, 130, 180));
        ticketTable.getTableHeader().setForeground(Color.black);
        ticketTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ticketTable.setSelectionBackground(new Color(173, 216, 230));

        // Renderer ngày
        DefaultTableCellRenderer dateRenderer = new DefaultTableCellRenderer() {
            private final java.text.SimpleDateFormat src = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            private final java.text.SimpleDateFormat dest = new java.text.SimpleDateFormat("dd/MM/yyyy");

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Object display = value;
                if (value != null) {
                    try {
                        Date d = src.parse(value.toString());
                        display = dest.format(d);
                    } catch (Exception ignored) {}
                }
                return super.getTableCellRendererComponent(table, display, isSelected, hasFocus, row, column);
            }
        };
        ticketTable.getColumnModel().getColumn(2).setCellRenderer(dateRenderer);
        ticketTable.getColumnModel().getColumn(3).setCellRenderer(dateRenderer);

        // ✅ Renderer giá: hiển thị 154.000 / 175.234 thay vì 154000
        DefaultTableCellRenderer priceRenderer = new DefaultTableCellRenderer() {
            private final NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Object display = value;
                if (value != null) {
                    try {
                        long v = Long.parseLong(value.toString()); // model vẫn lưu 154000
                        display = nf.format(v);                    // hiển thị 154.000
                    } catch (Exception ignored) {}
                }
                return super.getTableCellRendererComponent(table, display, isSelected, hasFocus, row, column);
            }
        };
        // cột "Giá" là index 8
        ticketTable.getColumnModel().getColumn(8).setCellRenderer(priceRenderer);

        JScrollPane scrollPane = new JScrollPane(ticketTable);
        scrollPane.setPreferredSize(new Dimension(0, 200));

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Panel B1 - Thông tin giá (8 dòng như bạn yêu cầu)
     */
    /**
     * Panel B1 - Thông tin giá (8 dòng như bạn yêu cầu)
     */
    /**
     * Panel B1 - Thông tin giá
     */
    private JPanel createPanelB1() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(250, 250, 250));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel lblTitle = new JLabel("Thông tin giá");
        lblTitle.setFont(new Font("Arial", Font.ITALIC | Font.BOLD, 16));
        lblTitle.setForeground(new Color(59, 59, 59));
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(lblTitle);
        panel.add(Box.createVerticalStrut(15));

        // DÒNG 1: Giá vé
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row1.setBackground(new Color(250, 250, 250));
        JLabel lblGiaVe = new JLabel("Giá vé:");
        lblGiaVe.setPreferredSize(new Dimension(130, 25));
        txtGiaVe = new JTextField();
        txtGiaVe.setPreferredSize(new Dimension(200, 25));
        txtGiaVe.setEditable(false);
        row1.add(lblGiaVe);
        row1.add(txtGiaVe);
        panel.add(row1);
        panel.add(Box.createVerticalStrut(8));

        // DÒNG 2: Ngày khởi hành + Giờ khởi hành
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row2.setBackground(new Color(250, 250, 250));
        JLabel lblNgayKH = new JLabel("Ngày khởi hành:");
        lblNgayKH.setPreferredSize(new Dimension(130, 25));
        txtNgayKhoiHanh = new JTextField();
        txtNgayKhoiHanh.setPreferredSize(new Dimension(110, 25));
        txtNgayKhoiHanh.setEditable(false);

        JLabel lblGioKH = new JLabel("Giờ khởi hành:");
        lblGioKH.setPreferredSize(new Dimension(100, 25));
        txtGioKhoiHanh = new JTextField();
        txtGioKhoiHanh.setPreferredSize(new Dimension(80, 25));
        txtGioKhoiHanh.setEditable(false);

        row2.add(lblNgayKH);
        row2.add(txtNgayKhoiHanh);
        row2.add(lblGioKH);
        row2.add(txtGioKhoiHanh);
        panel.add(row2);
        panel.add(Box.createVerticalStrut(8));

        // DÒNG 3: Ngày trả vé + Giờ trả vé
        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row3.setBackground(new Color(250, 250, 250));
        JLabel lblNgayTra = new JLabel("Ngày trả vé:");
        lblNgayTra.setPreferredSize(new Dimension(130, 25));
        txtNgayTraVe = new JTextField();
        txtNgayTraVe.setPreferredSize(new Dimension(110, 25));
        txtNgayTraVe.setEditable(false);

        JLabel lblGioTra = new JLabel("Giờ trả vé:");
        lblGioTra.setPreferredSize(new Dimension(100, 25));
        txtGioTraVe = new JTextField();
        txtGioTraVe.setPreferredSize(new Dimension(80, 25));
        txtGioTraVe.setEditable(false);

        row3.add(lblNgayTra);
        row3.add(txtNgayTraVe);
        row3.add(lblGioTra);
        row3.add(txtGioTraVe);
        panel.add(row3);
        panel.add(Box.createVerticalStrut(8));

        // DÒNG 4: Thời gian còn lại (giờ)
        JPanel row4 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row4.setBackground(new Color(250, 250, 250));
        JLabel lblThoiGianConLai = new JLabel("Thời gian còn lại (giờ):");
        lblThoiGianConLai.setPreferredSize(new Dimension(130, 25));
        txtThoiGianConLai = new JTextField();
        txtThoiGianConLai.setPreferredSize(new Dimension(200, 25));
        txtThoiGianConLai.setEditable(false);
        row4.add(lblThoiGianConLai);
        row4.add(txtThoiGianConLai);
        panel.add(row4);
        panel.add(Box.createVerticalStrut(8));

        // DÒNG 5: Phần trăm hoàn
        JPanel row5 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row5.setBackground(new Color(250, 250, 250));
        JLabel lblPhanTram = new JLabel("Phần trăm hoàn (%):");
        lblPhanTram.setPreferredSize(new Dimension(130, 25));
        txtPhanTramHoan = new JTextField();
        txtPhanTramHoan.setPreferredSize(new Dimension(200, 25));
        txtPhanTramHoan.setEditable(false);
        row5.add(lblPhanTram);
        row5.add(txtPhanTramHoan);
        panel.add(row5);
        panel.add(Box.createVerticalStrut(8));

        // DÒNG 6: Tiền hoàn trả
        JPanel row6 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row6.setBackground(new Color(250, 250, 250));
        JLabel lblTienHoan = new JLabel("Tiền hoàn trả:");
        lblTienHoan.setPreferredSize(new Dimension(130, 25));
        txtTienHoanTra = new JTextField();
        txtTienHoanTra.setPreferredSize(new Dimension(200, 25));
        txtTienHoanTra.setEditable(false);
        row6.add(lblTienHoan);
        row6.add(txtTienHoanTra);
        panel.add(row6);
        panel.add(Box.createVerticalStrut(8));

     // DÒNG 7: Tiền khách trả
        JPanel row7 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row7.setBackground(new Color(250, 250, 250));
        JLabel lblTienKhach = new JLabel("Tiền ga trả khách:");
        lblTienKhach.setPreferredSize(new Dimension(130, 25));
        txtTienKhachTra = new JTextField();
        txtTienKhachTra.setPreferredSize(new Dimension(200, 25));
        // ❌ Cũ: txtTienKhachTra.setEditable(false);
        // ✅ Mới: cho nhập tay
        txtTienKhachTra.setEditable(true);
        row7.add(lblTienKhach);
        row7.add(txtTienKhachTra);
        panel.add(row7);
        panel.add(Box.createVerticalStrut(8));


        // DÒNG 8: Tiền dư (tự động, không có nút)
        JPanel row8 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row8.setBackground(new Color(250, 250, 250));
        JLabel lblTienDu = new JLabel("Tiền dư:");
        lblTienDu.setPreferredSize(new Dimension(130, 25));
        txtTienDu = new JTextField();
        txtTienDu.setPreferredSize(new Dimension(200, 25));
        txtTienDu.setEditable(false);
        row8.add(lblTienDu);
        row8.add(txtTienDu);
        panel.add(row8);
        panel.add(Box.createVerticalStrut(12));

        // DÒNG 9: 3 nút button: Nhận đủ tiền – Trả vé – Hủy
        JPanel row9 = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        row9.setBackground(new Color(250, 250, 250));

        btnNhanDuTien = new JButton("Nhận đủ tiền");
        btnNhanDuTien.setFont(new Font("Arial", Font.BOLD, 13));
        btnNhanDuTien.setPreferredSize(new Dimension(120, 35));

        btnTraVe = new JButton("Trả vé");
        btnTraVe.setFont(new Font("Arial", Font.BOLD, 13));
        btnTraVe.setPreferredSize(new Dimension(100, 35));
        btnTraVe.setBackground(new Color(34, 139, 34));
        btnTraVe.setForeground(Color.black);

        btnHuyVe = new JButton("Hủy");
        btnHuyVe.setFont(new Font("Arial", Font.BOLD, 13));
        btnHuyVe.setPreferredSize(new Dimension(80, 35));
        btnHuyVe.setBackground(new Color(220, 20, 60));
        btnHuyVe.setForeground(Color.black);

        row9.add(btnNhanDuTien);
        row9.add(btnTraVe);
        row9.add(btnHuyVe);

        panel.add(row9);
        panel.add(Box.createVerticalGlue());

        return panel;
    }



    /**
     * Panel B2 - Danh sách vé đã trả
     */
    private JPanel createPanelB2() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(new Color(250, 250, 250));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel lblTitle = new JLabel("Danh sách đã trả vé");
        lblTitle.setFont(new Font("Arial", Font.ITALIC | Font.BOLD, 16));
        lblTitle.setForeground(new Color(59, 59, 59));

        String[] columns = {"Mã vé", "Tên", "Ga đi", "Ga đến", "Loại"};
        returnedTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        returnedTicketTable = new JTable(returnedTableModel);
        returnedTicketTable.setFont(new Font("Arial", Font.PLAIN, 13));
        returnedTicketTable.setRowHeight(30);
        returnedTicketTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        returnedTicketTable.getTableHeader().setBackground(new Color(70, 130, 180));
        returnedTicketTable.getTableHeader().setForeground(Color.black);
        returnedTicketTable.setSelectionBackground(new Color(173, 216, 230));

        JScrollPane scrollPane = new JScrollPane(returnedTicketTable);

        panel.add(lblTitle, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Tìm vé
     */
    /**
     * Tìm vé
     */
    private void searchTicket() {
        String ticketId = txtSearch.getText().trim();
        ticketTableModel.setRowCount(0);
        clearPriceInfo();

        String url = "jdbc:sqlserver://localhost:1433;databaseName=TrainTicketSystem;encrypt=false";
        String user = "sa";
        String password = "sapassword.1";

        // ✅ Thêm v.TinhTrangVe để kiểm tra vé đã đổi
        String query = ticketId.isEmpty() ?
                "SELECT v.MaVe, v.TenHanhKhach, lt.ThoiGianKhoiHanh, lt.ThoiGianDuKienDen, " +
                "       gDi.TenGa AS gaDi, gDen.TenGa AS gaDen, " +
                "       v.maSoCho, v.MaLoaiVe, v.GiaVe, v.TinhTrangVe " +
                "FROM Ve v " +
                "JOIN LichTrinh lt ON v.maLichTrinh = lt.MaLichTrinh " +
                "JOIN ChuyenTau ct ON lt.maChuyenTau = ct.maChuyenTau " +
                "JOIN Ga gDi ON ct.gaDi = gDi.MaGa " +
                "JOIN Ga gDen ON ct.gaDen = gDen.MaGa " +
                "WHERE v.TinhTrangVe = N'Đã bán'"   // ✅ chỉ load vé còn hiệu lực để trả
                :
                "SELECT v.MaVe, v.TenHanhKhach, lt.ThoiGianKhoiHanh, lt.ThoiGianDuKienDen, " +
                "       gDi.TenGa AS gaDi, gDen.TenGa AS gaDen, " +
                "       v.maSoCho, v.MaLoaiVe, v.GiaVe, v.TinhTrangVe " +
                "FROM Ve v " +
                "JOIN LichTrinh lt ON v.maLichTrinh = lt.MaLichTrinh " +
                "JOIN ChuyenTau ct ON lt.maChuyenTau = ct.maChuyenTau " +
                "JOIN Ga gDi ON ct.gaDi = gDi.MaGa " +
                "JOIN Ga gDen ON ct.gaDen = gDen.MaGa " +
                "WHERE v.MaVe = ? AND v.TinhTrangVe IN (N'Đã bán', N'Đã đổi')";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            if (!ticketId.isEmpty()) {
                stmt.setString(1, ticketId);
            }

            ResultSet rs = stmt.executeQuery();
            boolean hasResults = false;
            SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

            while (rs.next()) {
                String tinhTrang = rs.getString("TinhTrangVe");

                // ✅ Nếu tìm theo MÃ VÉ và vé = Đã đổi -> chặn, không cho đổ lên bảng
                if (!ticketId.isEmpty() && tinhTrang != null && tinhTrang.trim().equalsIgnoreCase("Đã đổi")) {
                    JOptionPane.showMessageDialog(
                            this,
                            "❌ Vé đã được đổi nên đã kết thúc hiệu lực.\n"
                          + "Không thể trả vé/huỷ vé trên mã vé này.",
                            "Vé không còn hiệu lực",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return; // dừng luôn
                }

                hasResults = true;

                ticketTableModel.addRow(new Object[]{
                        rs.getString("MaVe"),
                        rs.getString("TenHanhKhach"),
                        sdf1.format(rs.getTimestamp("ThoiGianKhoiHanh")),
                        sdf1.format(rs.getTimestamp("ThoiGianDuKienDen")),
                        rs.getString("gaDi"),
                        rs.getString("gaDen"),
                        rs.getString("maSoCho"),              // index 6 → dùng làm maSoCho
                        rs.getString("MaLoaiVe"),
                        rs.getBigDecimal("GiaVe").intValue()
                });
            }

            if (!hasResults && !ticketId.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Không tìm thấy vé với mã: " + ticketId,
                        "Thông báo",
                        JOptionPane.WARNING_MESSAGE
                );
            } else if (!hasResults) {
                JOptionPane.showMessageDialog(
                        this,
                        "Không có vé nào trong cơ sở dữ liệu",
                        "Thông báo",
                        JOptionPane.WARNING_MESSAGE
                );
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi kết nối cơ sở dữ liệu: " + ex.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

 
    /**
     * Trả vé (cập nhật trạng thái vé & ghế)
     */
    /**
     * Trả vé (cập nhật trạng thái vé & ghế)
     */
    private void returnTicket() {
        int selectedRow = ticketTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một vé để trả!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String maVe = (String) ticketTableModel.getValueAt(selectedRow, 0);
        String tenKhach = (String) ticketTableModel.getValueAt(selectedRow, 1);
        String thoiGianKhoiHanhStr = (String) ticketTableModel.getValueAt(selectedRow, 2);
        String gaDi = (String) ticketTableModel.getValueAt(selectedRow, 4);
        String gaDen = (String) ticketTableModel.getValueAt(selectedRow, 5);
        String maLoaiVe = (String) ticketTableModel.getValueAt(selectedRow, 7);
        String maSoCho = (String) ticketTableModel.getValueAt(selectedRow, 6); // ✅ lấy mã chỗ ngồi

        Object giaObj = ticketTableModel.getValueAt(selectedRow, 8);
        if (giaObj == null) {
            JOptionPane.showMessageDialog(this, "Không có thông tin giá vé!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        double giaVe = Double.parseDouble(giaObj.toString());
        NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
        txtGiaVe.setText(nf.format(giaVe));

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date thoiGianKhoiHanh = sdf.parse(thoiGianKhoiHanhStr);
            Date currentTime = new Date();

            SimpleDateFormat dateFmt = new SimpleDateFormat("dd/MM/yyyy");
            SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm");

            txtNgayKhoiHanh.setText(dateFmt.format(thoiGianKhoiHanh));
            txtGioKhoiHanh.setText(timeFmt.format(thoiGianKhoiHanh));
            txtNgayTraVe.setText(dateFmt.format(currentTime));
            txtGioTraVe.setText(timeFmt.format(currentTime));

            long diffInMillies = thoiGianKhoiHanh.getTime() - currentTime.getTime();
            long diffInHours = diffInMillies / (1000 * 60 * 60);
            txtThoiGianConLai.setText(String.valueOf(diffInHours));

            double phanTramHoan;
            if (diffInHours >= 72) {
                phanTramHoan = 90.0;
            } else if (diffInHours >= 24) {
                phanTramHoan = 70.0;
            } else if (diffInHours >= 4) {
                phanTramHoan = 50.0;
            } else {
                phanTramHoan = 0.0;
            }

            long giaVeLong = (long) giaVe; // vì giá vé của bạn đang là số nguyên trong bảng
            long tienHoanTra = tinhTienHoanTra(giaVeLong, phanTramHoan);

            txtPhanTramHoan.setText(String.format("%.0f", phanTramHoan));
            txtTienHoanTra.setText(nf.format(tienHoanTra));

            txtTienKhachTra.setText("");

            if (diffInHours < 4) {
                JOptionPane.showMessageDialog(this,
                        "Không thể trả vé dưới 4 giờ trước giờ tàu chạy!\nPhần trăm hoàn: 0%",
                        "Thông báo",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            // ✅ CẬP NHẬT TRẠNG THÁI VÉ + GHẾ TRONG DB
            String url = "jdbc:sqlserver://localhost:1433;databaseName=TrainTicketSystem;encrypt=false";
            String user = "sa";
            String password = "sapassword.1";

            String sqlUpdateVe  = "UPDATE Ve SET TinhTrangVe = N'Đã trả' WHERE MaVe = ?";
            String sqlUpdateCho = "UPDATE ChoNgoi SET TrangThaiCho = N'Ghế trống' WHERE MaChoNgoi = ?";

            try (Connection conn = DriverManager.getConnection(url, user, password);
                 PreparedStatement stmtVe = conn.prepareStatement(sqlUpdateVe);
                 PreparedStatement stmtCho = conn.prepareStatement(sqlUpdateCho)) {

                // cập nhật vé
                stmtVe.setString(1, maVe);
                stmtVe.executeUpdate();

                // mở lại ghế
                stmtCho.setString(1, maSoCho);
                stmtCho.executeUpdate();

            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this,
                        "Lỗi khi cập nhật trạng thái vé / ghế: " + ex.getMessage(),
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // ✅ Sau khi DB cập nhật thành công:
            // 1. Xóa vé khỏi bảng vé đang bán (bên trái)
            ticketTableModel.removeRow(selectedRow);

            // 2. Load lại toàn bộ danh sách vé đã trả từ CSDL lên bảng bên phải
            loadReturnedTicketsFromDB();

            // 3. Thông báo
            JOptionPane.showMessageDialog(this,
                    "Trả vé thành công! Tiền hoàn trả: " + nf.format(tienHoanTra),
                    "Thành công",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi xử lý trả vé: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }


    /**
     * Load 10 vé ĐÃ TRẢ mới nhất (theo thứ tự MaVe giảm dần)
     * và hiển thị lên bảng bên phải (returnedTicketTable).
     * Bảng dùng 5 cột: Mã vé, Tên, Ga đi, Ga đến, Loại.
     */
    private void loadReturnedTicketsFromDB() {
        // Xóa sạch dữ liệu cũ trên bảng
        returnedTableModel.setRowCount(0);

        String url = "jdbc:sqlserver://localhost:1433;databaseName=TrainTicketSystem;encrypt=false";
        String user = "sa";
        String password = "sapassword.1";

        String query =
            "SELECT TOP 10 v.MaVe, v.TenHanhKhach, " +
            "       gDi.TenGa AS gaDi, gDen.TenGa AS gaDen, " +
            "       lv.TenLoaiVe AS tenLoaiVe " +
            "FROM Ve v " +
            "JOIN LichTrinh lt ON v.maLichTrinh = lt.MaLichTrinh " +
            "JOIN ChuyenTau ct ON lt.maChuyenTau = ct.maChuyenTau " +
            "JOIN Ga gDi ON ct.gaDi = gDi.MaGa " +
            "JOIN Ga gDen ON ct.gaDen = gDen.MaGa " +
            "JOIN LoaiVe lv ON v.MaLoaiVe = lv.MaLoaiVe " +
            "WHERE v.TinhTrangVe = N'Đã trả' " +
            "ORDER BY v.MaVe DESC"; // Mã vé lớn hơn nằm trên → xem như mới hơn

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            // Đổ từng dòng vào returnedTableModel
            while (rs.next()) {
                returnedTableModel.addRow(new Object[] {
                    rs.getString("MaVe"),          // cột 0: Mã vé
                    rs.getString("TenHanhKhach"),  // cột 1: Tên khách
                    rs.getString("gaDi"),          // cột 2: Ga đi
                    rs.getString("gaDen"),         // cột 3: Ga đến
                    rs.getString("tenLoaiVe")      // cột 4: Loại vé
                });
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi khi tải danh sách vé đã trả: " + ex.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }



 // ✅ Tính tiền hoàn trả = Giá vé * % hoàn, làm tròn về số nguyên (đồng)
    private long tinhTienHoanTra(long giaVe, double phanTramHoan) {
        java.math.BigDecimal gia = java.math.BigDecimal.valueOf(giaVe);
        java.math.BigDecimal pt  = java.math.BigDecimal.valueOf(phanTramHoan).divide(java.math.BigDecimal.valueOf(100));
        java.math.BigDecimal hoan = gia.multiply(pt);

        // Làm tròn HALF_UP: 167062.5 -> 167063
        return hoan.setScale(0, java.math.RoundingMode.HALF_UP).longValue();
    }

    
    /**
     * Xem trước khi CHỈ chọn vé
     */
    private void tinhTienHoanXemTruoc() {
        int row = ticketTable.getSelectedRow();
        if (row == -1) return;
        try {
            String thoiGianKhoiHanhStr = (String) ticketTableModel.getValueAt(row, 2);
            Object giaObj = ticketTableModel.getValueAt(row, 8);
            if (giaObj == null) return;

            double giaVe = Double.parseDouble(giaObj.toString());
            NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
            txtGiaVe.setText(nf.format(giaVe));

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date thoiGianKhoiHanh = sdf.parse(thoiGianKhoiHanhStr);
            Date currentTime = new Date();

            SimpleDateFormat dateFmt = new SimpleDateFormat("dd/MM/yyyy");
            SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm");

            txtNgayKhoiHanh.setText(dateFmt.format(thoiGianKhoiHanh));
            txtGioKhoiHanh.setText(timeFmt.format(thoiGianKhoiHanh));
            txtNgayTraVe.setText(dateFmt.format(currentTime));
            txtGioTraVe.setText(timeFmt.format(currentTime));

            long diffInMillies = thoiGianKhoiHanh.getTime() - currentTime.getTime();
            long diffInHours = diffInMillies / (1000 * 60 * 60);
            txtThoiGianConLai.setText(String.valueOf(diffInHours));

            double phanTramHoan;
            if (diffInHours >= 72) {
                phanTramHoan = 90.0;
            } else if (diffInHours >= 24) {
                phanTramHoan = 70.0;
            } else if (diffInHours >= 4) {
                phanTramHoan = 50.0;
            } else {
                phanTramHoan = 0.0;
            }

            long giaVeLong = (long) giaVe; // vì giá vé của bạn đang là số nguyên trong bảng
            long tienHoanTra = tinhTienHoanTra(giaVeLong, phanTramHoan);

            txtPhanTramHoan.setText(String.format("%.0f", phanTramHoan));
            txtTienHoanTra.setText(nf.format(tienHoanTra));

            txtTienKhachTra.setText("");

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    /**
     * Nhận đủ tiền → copy Tiền hoàn trả sang Tiền khách trả
     */
    /**
     * Nhận đủ tiền → copy Tiền hoàn trả sang Tiền khách trả
     * và tự động tính Tiền dư
     */
    /**
     * Nhận đủ tiền → copy Tiền hoàn trả sang Tiền khách trả
     * và tự động tính Tiền dư, đồng thời đưa con trỏ vào ô Tiền khách trả
     */
    private void nhanDuTien() {
        String tienHoan = txtTienHoanTra.getText().trim();
        if (tienHoan.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Chưa có thông tin tiền hoàn trả để nhận!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Copy tiền hoàn sang tiền khách trả
        txtTienKhachTra.setText(tienHoan);

        // ✅ Đưa focus vào ô Tiền khách trả và chọn toàn bộ text
        txtTienKhachTra.requestFocusInWindow();
        txtTienKhachTra.selectAll();
        // Nếu bạn không muốn selectAll mà chỉ muốn đặt con trỏ cuối dòng thì dùng:
        // txtTienKhachTra.setCaretPosition(txtTienKhachTra.getText().length());

        // Tự động tính tiền dư
        tinhTienDu();
    }



// thêm tính tự động
 // ✅ Hàm parse tiền có định dạng 154.000 hoặc 154,000 → long
 // ✅ Hàm parse tiền có định dạng 154.000 hoặc 154,000 → long
    private long parseCurrencyToLong(String s) {
        if (s == null) return 0L;
        String cleaned = s.replaceAll("[^0-9]", ""); // bỏ hết ký tự không phải số
        if (cleaned.isEmpty()) return 0L;
        return Long.parseLong(cleaned);
    }

    /**
     * Tính tiền dư = Tiền khách trả - Tiền hoàn trả
     * Kết quả hiển thị ở txtTienDu, không lưu DB
     */
    private void tinhTienDu() {
        String hoanStr = txtTienHoanTra.getText().trim();
        String khachStr = txtTienKhachTra.getText().trim();

        if (hoanStr.isEmpty() || khachStr.isEmpty()) {
            // Nếu 1 trong 2 trống thì không tính, clear ô tiền dư
            txtTienDu.setText("");
            return;
        }

        long tienHoan = parseCurrencyToLong(hoanStr);
        long tienKhach = parseCurrencyToLong(khachStr);
        long tienDu = tienKhach - tienHoan; // có thể âm nếu khách trả thiếu

        NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
        txtTienDu.setText(nf.format(tienDu));
    }


    
    /**
     * Xóa thông tin phần Thông tin giá
     */
    /**
     * Xóa thông tin phần Thông tin giá
     */
    private void clearPriceInfo() {
        if (txtGiaVe != null) txtGiaVe.setText("");
        if (txtNgayKhoiHanh != null) txtNgayKhoiHanh.setText("");
        if (txtGioKhoiHanh != null) txtGioKhoiHanh.setText("");
        if (txtNgayTraVe != null) txtNgayTraVe.setText("");
        if (txtGioTraVe != null) txtGioTraVe.setText("");
        if (txtThoiGianConLai != null) txtThoiGianConLai.setText("");
        if (txtPhanTramHoan != null) txtPhanTramHoan.setText("");
        if (txtTienHoanTra != null) txtTienHoanTra.setText("");
        if (txtTienKhachTra != null) txtTienKhachTra.setText("");
        if (txtTienDu != null) txtTienDu.setText("");
        if (ticketTable != null) ticketTable.clearSelection();
    }


    // Getter nếu cần
    public JTable getTicketTable() { return ticketTable; }
    public JTable getReturnedTicketTable() { return returnedTicketTable; }
    public JTextField getTxtSearch() { return txtSearch; }
    public JTextField getTxtGiaVe() { return txtGiaVe; }
    public JTextField getTxtPhanTramHoan() { return txtPhanTramHoan; }
    public JTextField getTxtTienHoanTra() { return txtTienHoanTra; }
    public JTextField getTxtTienKhachTra() { return txtTienKhachTra; }
    public JButton getBtnTim() { return btnTim; }
    public JButton getBtnTraVe() { return btnTraVe; }
    public JButton getBtnHuyVe() { return btnHuyVe; }
    public JButton getBtnNhanDuTien() { return btnNhanDuTien; }
    public DefaultTableModel getTicketTableModel() { return ticketTableModel; }
    public DefaultTableModel getReturnedTableModel() { return returnedTableModel; }
}
