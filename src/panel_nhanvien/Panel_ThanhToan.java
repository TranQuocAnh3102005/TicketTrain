package panel_nhanvien;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import entity.VeTau;
import dao.Dao_KhachHang;
import dao.Dao_KhuyenMai;
import dao.Dao_LoaiVe;
import entity.KhachHang;
import entity.KhuyenMai;
import entity.LoaiVe;
import dao.Dao_VeTau;
import dao.Dao_HoaDon;
import dao.Dao_ChiTietHoaDon;
import dao.Dao_ChoNgoi;
import entity.HoaDon;
import entity.ChiTietHoaDon;
import java.math.BigDecimal;
import panel_nhanvien.Panel_ThemHanhKhach;
/**
 * @author Nguyễn Nam Trung Nguyên
 */
public class Panel_ThanhToan extends javax.swing.JPanel {

    private JTable ticketInfoTable;
    private DefaultTableModel tableModel;
    private JTextField txtMaHoaDon, txtNgayTao, txtTienGiam, txtKhachPhaiTra, txtTienKhachDua;
    private JTextField txtCCCD, txtHoTen, txtEmail, txtNgaySinh; // Added txtNgaySinh
    private JButton btnThemHanhKhach, btnNhanDuTien, btnThanhToan, btnTroLai;
    private NumberFormat currencyFormat;
    private List<VeTau> danhSachVeTam;
    private Map<String, Object> thongTinBoSung;
    private JPanel mainPanel;
    private Dao_KhachHang daoKhachHang;
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public Panel_ThanhToan(List<VeTau> danhSachVeTam, Map<String, Object> thongTinBoSung, JPanel mainPanel) {
        this.danhSachVeTam = danhSachVeTam;
        this.thongTinBoSung = thongTinBoSung;
        this.mainPanel = mainPanel;
        this.daoKhachHang = new Dao_KhachHang();
        currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));
        initComponents();
        loadDataFromBanVe();
    }

    public void setMainPanel(JPanel mainPanel) {
        this.mainPanel = mainPanel;
    }

    
    private void initComponents() {
        setBackground(Color.WHITE);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel panelTable = createTablePanel();
        JPanel bottomPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        bottomPanel.setBackground(Color.WHITE);

        JPanel panelPassenger = createPassengerPanel();
        JPanel panelInvoice = createInvoicePanel();

        bottomPanel.add(panelPassenger);
        bottomPanel.add(panelInvoice);

        JPanel buttonWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonWrapper.setBackground(Color.WHITE);
        btnTroLai = createControlButton("Trở lại", new Color(100, 100, 100));
        btnTroLai.addActionListener(e -> {
            if (mainPanel != null) {
                mainPanel.removeAll();
                Panel_BanVe banVe = new Panel_BanVe(mainPanel);
                mainPanel.add(banVe);
                mainPanel.revalidate();
                mainPanel.repaint();
            }
        });
        buttonWrapper.add(btnTroLai);

        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setBackground(Color.WHITE);
        mainContent.add(panelTable);
        mainContent.add(Box.createVerticalStrut(15));
        mainContent.add(bottomPanel);
        mainContent.add(Box.createVerticalStrut(10));
        mainContent.add(buttonWrapper);

        add(mainContent, BorderLayout.CENTER);
    }

   

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(70, 130, 180), 2),
            "DANH SÁCH VÉ ĐÃ CHỌN",
            0, 0,
            new Font("Arial", Font.BOLD, 15),
            new Color(70, 130, 180)
        ));

        String[] columns = {
            "Hành Trình", "Tên KH", "Loại KH", "Khuyến mãi", "Thông tin ghế", "Thuế", "Thành tiền"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 1 || column == 2 || column == 3;
            }
        };

        ticketInfoTable = new JTable(tableModel);
        ticketInfoTable.setRowHeight(60);
        ticketInfoTable.setFont(new Font("Arial", Font.PLAIN, 13));
        ticketInfoTable.setGridColor(new Color(200, 200, 200));
        ticketInfoTable.setSelectionBackground(new Color(173, 216, 230));

        JTableHeader header = ticketInfoTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(new Color(230, 240, 250)); // nền sáng xanh nhạt
        header.setForeground(Color.BLACK);               // chữ đen rõ
        header.setOpaque(true);
        header.setPreferredSize(new Dimension(0, 38));

        // Thêm viền nhẹ dưới mỗi tiêu đề cho hiện đại hơn
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(180, 200, 220)));

        // Căn giữa chữ trong tiêu đề
        ((DefaultTableCellRenderer) header.getDefaultRenderer())
                .setHorizontalAlignment(JLabel.CENTER);


        TableColumnModel columnModel = ticketInfoTable.getColumnModel();
        columnModel.getColumn(0).setPreferredWidth(250);
        columnModel.getColumn(1).setPreferredWidth(140);
        columnModel.getColumn(2).setPreferredWidth(130);
        columnModel.getColumn(3).setPreferredWidth(120);
        columnModel.getColumn(4).setPreferredWidth(160);
        columnModel.getColumn(5).setPreferredWidth(100);
        columnModel.getColumn(6).setPreferredWidth(120);

        columnModel.getColumn(2).setCellRenderer(new ComboBoxCellRenderer());
        columnModel.getColumn(2).setCellEditor(new ComboBoxCellEditor());
        columnModel.getColumn(3).setCellRenderer(new ComboBoxCellRenderer());
        columnModel.getColumn(3).setCellEditor(new KhuyenMaiCellEditor());
        columnModel.getColumn(6).setCellRenderer(new CurrencyCellRenderer());

        JScrollPane scrollPane = new JScrollPane(ticketInfoTable);
        scrollPane.setPreferredSize(new Dimension(0, 300));
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createPassengerPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(70, 130, 180), 2),
            "THÔNG TIN HÀNH KHÁCH",
            0, 0,
            new Font("Arial", Font.BOLD, 14),
            new Color(70, 130, 180)
        ));

        // Hàng 1: CCCD
        JPanel row1 = new JPanel(new BorderLayout(10, 0));
        row1.setBackground(Color.WHITE);
        row1.setBorder(BorderFactory.createEmptyBorder(8, 12, 5, 12));
        row1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        row1.add(new JLabel("CCCD:"), BorderLayout.WEST);
        txtCCCD = new JTextField();
        txtCCCD.setPreferredSize(new Dimension(200, 32));
        txtCCCD.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    timKiemKhachHang();
                }
            }
        });
        row1.add(txtCCCD, BorderLayout.CENTER);

        // Hàng 2: Họ tên
        JPanel row2 = new JPanel(new BorderLayout(10, 0));
        row2.setBackground(Color.WHITE);
        row2.setBorder(BorderFactory.createEmptyBorder(0, 12, 5, 12));
        row2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        row2.add(new JLabel("Họ tên:"), BorderLayout.WEST);
        txtHoTen = new JTextField();
        txtHoTen.setPreferredSize(new Dimension(200, 32));
        row2.add(txtHoTen, BorderLayout.CENTER);

        // Hàng 3: Ngày sinh
        JPanel row3 = new JPanel(new BorderLayout(10, 0));
        row3.setBackground(Color.WHITE);
        row3.setBorder(BorderFactory.createEmptyBorder(0, 12, 5, 12));
        row3.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        row3.add(new JLabel("Ngày sinh:"), BorderLayout.WEST);
        txtNgaySinh = new JTextField();
        txtNgaySinh.setPreferredSize(new Dimension(200, 32));
        txtNgaySinh.setToolTipText("Nhập ngày sinh (dd/MM/yyyy)");
        row3.add(txtNgaySinh, BorderLayout.CENTER);

        // Hàng 4: Email
        JPanel row4 = new JPanel(new BorderLayout(10, 0));
        row4.setBackground(Color.WHITE);
        row4.setBorder(BorderFactory.createEmptyBorder(0, 12, 8, 12));
        row4.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        row4.add(new JLabel("Email:"), BorderLayout.WEST);
        txtEmail = new JTextField();
        txtEmail.setPreferredSize(new Dimension(200, 32));
        row4.add(txtEmail, BorderLayout.CENTER);

        // Nút Thêm
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonRow.setBackground(Color.WHITE);
        buttonRow.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));
        btnThemHanhKhach = new JButton("Thêm hành khách");
        btnThemHanhKhach.setBackground(new Color(30, 144, 255));
        btnThemHanhKhach.setForeground(Color.WHITE);
        btnThemHanhKhach.setFont(new Font("Arial", Font.BOLD, 12));
        btnThemHanhKhach.setPreferredSize(new Dimension(140, 36));
        btnThemHanhKhach.setFocusPainted(false);
        btnThemHanhKhach.addActionListener(e -> themHanhKhachVaoBang());
        buttonRow.add(btnThemHanhKhach);

        panel.add(row1);
        panel.add(row2);
        panel.add(row3);
        panel.add(row4);
        panel.add(buttonRow);
        return panel;
    }

    private JPanel createInvoicePanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(245, 250, 255));
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(70, 130, 180), 2),
            "THÔNG TIN HÓA ĐƠN",
            0, 0,
            new Font("Arial", Font.BOLD, 14),
            new Color(70, 130, 180)
        ));

        JPanel p1 = createFieldRow("Mã hóa đơn:");
        txtMaHoaDon = (JTextField) ((JPanel) p1.getComponent(0)).getComponent(1);
        txtMaHoaDon.setEditable(false);
        txtMaHoaDon.setText("HD" + System.currentTimeMillis());

        JPanel p2 = createFieldRow("Ngày tạo:");
        txtNgayTao = (JTextField) ((JPanel) p2.getComponent(0)).getComponent(1);
        txtNgayTao.setEditable(false);
        txtNgayTao.setText(new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new java.util.Date()));

        JPanel p3 = createFieldRow("Tiền giảm:");
        txtTienGiam = (JTextField) ((JPanel) p3.getComponent(0)).getComponent(1);
        txtTienGiam.setEditable(false);
        txtTienGiam.setText("0đ");

        JPanel p4 = createFieldRow("Khách phải trả:");
        txtKhachPhaiTra = (JTextField) ((JPanel) p4.getComponent(0)).getComponent(1);
        txtKhachPhaiTra.setEditable(false);
        txtKhachPhaiTra.setForeground(new Color(220, 20, 60));
        txtKhachPhaiTra.setFont(new Font("Arial", Font.BOLD, 16));

        JPanel p5 = createFieldRow("Tiền khách đưa:");
        txtTienKhachDua = (JTextField) ((JPanel) p5.getComponent(0)).getComponent(1);
        txtTienKhachDua.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                tinhTienThua();
            }
        });
        
        

        JPanel buttonRow = new JPanel(new GridLayout(1, 2, 10, 0));
        buttonRow.setBackground(new Color(245, 250, 255));
        buttonRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        buttonRow.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));

        btnNhanDuTien = new JButton("Nhận đủ tiền");
     // 🔹 Nền đỏ tươi (giống màu cảnh báo, nổi bật)
     btnNhanDuTien.setBackground(new Color(220, 20, 60)); 
     btnNhanDuTien.setForeground(Color.WHITE);
     // 🔹 Chữ đậm và bo góc nhẹ
     btnNhanDuTien.setFont(new Font("Arial", Font.BOLD, 13));
     btnNhanDuTien.setFocusPainted(false);
     btnNhanDuTien.setBorder(BorderFactory.createLineBorder(new Color(180, 0, 0), 1, true));

     // 🔹 Hiệu ứng hover (tự chuyển sang màu đỏ đậm hơn)
     btnNhanDuTien.addMouseListener(new java.awt.event.MouseAdapter() {
         @Override
         public void mouseEntered(java.awt.event.MouseEvent evt) {
             btnNhanDuTien.setBackground(new Color(200, 0, 0));
         }

         @Override
         public void mouseExited(java.awt.event.MouseEvent evt) {
             btnNhanDuTien.setBackground(new Color(220, 20, 60));
         }
     });

     // 🔹 Sự kiện click
     btnNhanDuTien.addActionListener(e -> txtTienKhachDua.setText(txtKhachPhaiTra.getText()));


        btnThanhToan = new JButton("Thanh toán");
        btnThanhToan.setBackground(new Color(34, 139, 34));
        btnThanhToan.setForeground(Color.WHITE);
        btnThanhToan.addActionListener(e -> {
            try {
                // 1. Kiểm tra hợp lệ
                if (danhSachVeTam == null || danhSachVeTam.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Danh sách vé trống!", "Lỗi", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (tableModel.getRowCount() == 0) {
                    JOptionPane.showMessageDialog(this, "Không có vé trong bảng!", "Lỗi", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String tienDuaStr = txtTienKhachDua.getText().replaceAll("[^0-9]", "");
                String tienTraStr = txtKhachPhaiTra.getText().replaceAll("[^0-9]", "");
                if (tienDuaStr.isEmpty() || tienTraStr.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Vui lòng nhập số tiền khách đưa!", "Lỗi", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                long tienDua = Long.parseLong(tienDuaStr);
                long tienTra = Long.parseLong(tienTraStr);
                if (tienDua < tienTra) {
                    JOptionPane.showMessageDialog(this, "Số tiền khách đưa không đủ!", "Lỗi", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // Kiểm tra thông tin khách hàng trong bảng và ngày sinh
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    String tenKH = (String) tableModel.getValueAt(i, 1);
                    String loaiKH = (String) tableModel.getValueAt(i, 2);
                    if (tenKH == null || tenKH.trim().isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Vui lòng điền tên khách hàng cho vé thứ " + (i + 1) + "!", "Lỗi", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    if (loaiKH == null || loaiKH.trim().isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Vui lòng chọn loại khách hàng cho vé thứ " + (i + 1) + "!", "Lỗi", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }

                // Kiểm tra ngày sinh
                LocalDate ngaySinh = null;
                String ngaySinhStr = txtNgaySinh.getText().trim();
                if (!ngaySinhStr.isEmpty()) {
                    try {
                        ngaySinh = LocalDate.parse(ngaySinhStr, dateFormatter);
                    } catch (DateTimeParseException ex) {
                        JOptionPane.showMessageDialog(this, "Ngày sinh không đúng định dạng (dd/MM/yyyy)!", "Lỗi", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Vui lòng nhập ngày sinh!", "Lỗi", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // Khởi tạo các DAO
                Dao_VeTau daoVe = new Dao_VeTau();
                Dao_HoaDon daoHoaDon = new Dao_HoaDon();
                Dao_ChiTietHoaDon daoChiTietHoaDon = new Dao_ChiTietHoaDon();
                Dao_ChoNgoi daoChoNgoi = new Dao_ChoNgoi();

                // Kiểm tra trạng thái ghế
                for (VeTau ve : danhSachVeTam) {
                    String trangThai = daoChoNgoi.getTrangThaiCho(ve.getMaSoCho());
                    if (!"Ghế trống".equals(trangThai)) {
                        JOptionPane.showMessageDialog(this, "Ghế " + ve.getMaSoCho() + " đã được đặt hoặc bán!", "Lỗi", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }

                // 2. Xử lý khách hàng
                String cccd = txtCCCD.getText().trim();
                String tenKHInput = txtHoTen.getText().trim();
                String email = txtEmail.getText().trim();
                String maKH;
                if (!cccd.isEmpty()) {
                    KhachHang kh = daoKhachHang.getByCCCD(cccd);
                    if (kh != null) {
                        maKH = kh.getMaKH();
                    } else {
                        // Thêm khách hàng mới
                        maKH = "KH" + String.format("%03d", daoKhachHang.getNextMaKHSequence());
                        KhachHang newKH = new KhachHang(maKH, tenKHInput, cccd, "0900000000", email.isEmpty() ? null : email, ngaySinh);
                        daoKhachHang.addKhachHang(newKH);
                    }
                } else {
                    // Nếu không có CCCD, dùng tên từ bảng
                    maKH = "KH" + String.format("%03d", daoKhachHang.getNextMaKHSequence());
                    KhachHang newKH = new KhachHang(maKH, tenKHInput.isEmpty() ? (String) tableModel.getValueAt(0, 1) : tenKHInput,
                            "000000000000", "0900000000", email.isEmpty() ? null : email, ngaySinh);
                    daoKhachHang.addKhachHang(newKH);
                }

                // 3. Tạo hóa đơn
                String maHD = "HD" + new SimpleDateFormat("yyyyMMdd").format(new java.util.Date()) + String.format("%04d", daoHoaDon.getNextMaHDSequence());
                double tongTien = 0;
                double tongGiamGia = 0;
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    String thanhTienStr = tableModel.getValueAt(i, 6).toString().replaceAll("[^0-9]", "");
                    String khuyenMai = (String) tableModel.getValueAt(i, 3);
                    double thanhTien = Double.parseDouble(thanhTienStr);
                    double giamGia = 0;
                    if (khuyenMai.equals("Giảm 10%")) giamGia = thanhTien * 0.1;
                    else if (khuyenMai.equals("Giảm 15%")) giamGia = thanhTien * 0.15;
                    else if (khuyenMai.equals("Giảm 25%")) giamGia = thanhTien * 0.25;
                    tongTien += thanhTien;
                    tongGiamGia += giamGia;
                }

                String maKM = "KM010"; // Mặc định: Không khuyến mãi
                String khuyenMai = (String) tableModel.getValueAt(0, 3);
                if (khuyenMai.equals("Giảm 10%")) maKM = "KM001";
                else if (khuyenMai.equals("Giảm 15%")) maKM = "KM005";
                else if (khuyenMai.equals("Giảm 25%")) maKM = "KM004";

                HoaDon hoaDon = new HoaDon(maHD, "NV001", maKH, LocalDate.now(), maKM,
                        new BigDecimal(tongTien), new BigDecimal(tongGiamGia));
                boolean hoaDonSuccess = daoHoaDon.addHoaDon(hoaDon);
                if (!hoaDonSuccess) {
                    JOptionPane.showMessageDialog(this, "Lỗi khi lưu hóa đơn!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // 4. Lưu vé và chi tiết hóa đơn
                boolean allSuccess = true;
                for (int i = 0; i < danhSachVeTam.size(); i++) {
                    VeTau ve = danhSachVeTam.get(i);
                    String tenHanhKhach = (String) tableModel.getValueAt(i, 1);
                    String loaiKH = (String) tableModel.getValueAt(i, 2);
                    String khuyenMaiVe = (String) tableModel.getValueAt(i, 3);
                    String thanhTienStr = tableModel.getValueAt(i, 6).toString().replaceAll("[^0-9]", "");
                    double thanhTien = Double.parseDouble(thanhTienStr);
                    double giamGia = 0;
                    if (khuyenMaiVe.equals("Giảm 10%")) giamGia = thanhTien * 0.1;
                    else if (khuyenMaiVe.equals("Giảm 15%")) giamGia = thanhTien * 0.15;
                    else if (khuyenMaiVe.equals("Giảm 25%")) giamGia = thanhTien * 0.25;

                    // Tạo MaVe
                    String maVe = VeTau.generateMaVe(daoVe.getNextMaVeSequence());
                    ve.setMaVe(maVe);
                    ve.setMaKH(maKH);
                    ve.setTenHanhKhach(tenHanhKhach);
                    ve.setSoCCCD(cccd.isEmpty() ? "000000000000" : cccd);
                    ve.setTinhTrangVe("Đã bán");
                    ve.setGiaGiam(new BigDecimal(giamGia));
                    ve.setNgaySinh(ngaySinh); // Set ngaySinh from user input

                    // Ánh xạ LoaiKH sang MaLoaiVe
                    String maLoaiVe;
                    switch (loaiKH) {
                        case "Người lớn":
                            maLoaiVe = "LV01";
                            break;
                        case "Trẻ em dưới 6 tuổi":
                        case "Trẻ em 6-14 tuổi":
                            maLoaiVe = "LV02";
                            break;
                        case "HSSV":
                            maLoaiVe = "LV03";
                            break;
                        default:
                            maLoaiVe = "LV01"; // Mặc định
                    }
                    ve.setMaLoaiVe(maLoaiVe);

                    // Lưu vé
                    boolean veSuccess = daoVe.insertSimple(ve);
                    if (!veSuccess) {
                        allSuccess = false;
                        System.err.println("❌ Lỗi khi lưu vé: " + ve.getMaVe());
                        continue;
                    }

                    // Lưu chi tiết hóa đơn
                    ChiTietHoaDon chiTiet = new ChiTietHoaDon(maHD, maVe, new BigDecimal(thanhTien - giamGia), 1);
                    boolean chiTietSuccess = daoChiTietHoaDon.addChiTietHoaDon(chiTiet);
                    if (!chiTietSuccess) {
                        allSuccess = false;
                        System.err.println("❌ Lỗi khi lưu chi tiết hóa đơn cho vé: " + ve.getMaVe());
                        continue;
                    }

                    // Cập nhật trạng thái ghế
                    boolean choNgoiSuccess = daoChoNgoi.updateTrangThaiCho(ve.getMaSoCho(), "Đã bán");
                    if (!choNgoiSuccess) {
                        allSuccess = false;
                        System.err.println("❌ Lỗi khi cập nhật trạng thái ghế: " + ve.getMaSoCho());
                    }
                }

                // 5. Thông báo kết quả và reset
                if (allSuccess) {
                    JOptionPane.showMessageDialog(this, "Thanh toán và lưu vé thành công! Mã hóa đơn: " + maHD, "Thành công", JOptionPane.INFORMATION_MESSAGE);
                    tableModel.setRowCount(0);
                    txtCCCD.setText("");
                    txtHoTen.setText("");
                    txtEmail.setText("");
                    txtNgaySinh.setText("");
                    txtTienKhachDua.setText("");
                    txtKhachPhaiTra.setText("0đ");
                    txtTienGiam.setText("0đ");
                    txtMaHoaDon.setText("HD" + System.currentTimeMillis());
                    txtNgayTao.setText(new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new java.util.Date()));
                    danhSachVeTam.clear();

                    if (mainPanel != null) {
                        mainPanel.removeAll();
                        Panel_BanVe banVe = new Panel_BanVe(mainPanel);
                        mainPanel.add(banVe);
                        mainPanel.revalidate();
                        mainPanel.repaint();
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Có lỗi khi lưu vé hoặc hóa đơn!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi khi thanh toán: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        buttonRow.add(btnNhanDuTien);
        buttonRow.add(btnThanhToan);

        panel.add(Box.createVerticalStrut(8));
        panel.add(p1);
        panel.add(Box.createVerticalStrut(6));
        panel.add(p2);
        panel.add(Box.createVerticalStrut(6));
        panel.add(p3);
        panel.add(Box.createVerticalStrut(6));
        panel.add(p4);
        panel.add(Box.createVerticalStrut(6));
        panel.add(p5);
        panel.add(Box.createVerticalStrut(10));
        panel.add(buttonRow);
        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private JPanel createFieldRow(String labelText) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setBackground(new Color(245, 250, 255));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Arial", Font.PLAIN, 13));
        label.setPreferredSize(new Dimension(110, 32));

        JTextField field = new JTextField();
        field.setFont(new Font("Arial", Font.PLAIN, 13));

        JPanel fieldPanel = new JPanel(new BorderLayout());
        fieldPanel.setBackground(new Color(245, 250, 255));
        fieldPanel.add(label, BorderLayout.WEST);
        fieldPanel.add(field, BorderLayout.CENTER);

        row.add(fieldPanel, BorderLayout.CENTER);
        return row;
    }

    private JButton createControlButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 13));
        btn.setPreferredSize(new Dimension(120, 38));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        return btn;
    }

    private void timKiemKhachHang() {
        String cccd = txtCCCD.getText().trim();
        if (cccd.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập CCCD!", "Lỗi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // ====== BƯỚC 1: TÌM THÔNG TIN KHÁCH HÀNG ======
        KhachHang kh = daoKhachHang.getByCCCD(cccd);
        
        if (kh != null) {
            // Hiển thị tên và email từ bảng KhachHang
            txtHoTen.setText(kh.getTenKH() != null ? kh.getTenKH() : "");
            txtEmail.setText(kh.getEmail() != null ? kh.getEmail() : "");
            
            // ====== BƯỚC 2: TÌM NGÀY SINH TỪ VÉ ĐÃ MUA ======
            LocalDate ngaySinhFromVe = timNgaySinhTuVe(cccd);
            
            if (ngaySinhFromVe != null) {
                txtNgaySinh.setText(ngaySinhFromVe.format(dateFormatter));
                System.out.println("✅ Tìm thấy ngày sinh từ vé: " + ngaySinhFromVe.format(dateFormatter));
            } else {
                txtNgaySinh.setText("");
                System.out.println("⚠️ Không tìm thấy ngày sinh trong vé của khách hàng này");
            }
            
            // Cập nhật tên vào bảng nếu có dòng
            if (tableModel.getRowCount() > 0) {
                tableModel.setValueAt(kh.getTenKH(), 0, 1);
            }
            
            JOptionPane.showMessageDialog(this, 
                "✅ Tìm thấy khách hàng: " + kh.getTenKH() + 
                (ngaySinhFromVe != null ? "\nNgày sinh: " + ngaySinhFromVe.format(dateFormatter) : ""), 
                "Thông báo", 
                JOptionPane.INFORMATION_MESSAGE);
            
        } else {
            JOptionPane.showMessageDialog(this, 
                "Không tìm thấy khách hàng với CCCD: " + cccd, 
                "Thông báo", 
                JOptionPane.WARNING_MESSAGE);
            txtHoTen.setText("");
            txtEmail.setText("");
            txtNgaySinh.setText("");
        }
    }

    /**
     * Tìm ngày sinh từ vé đã mua của khách hàng (theo CCCD)
     * @param soCCCD Số CCCD của khách hàng
     * @return LocalDate ngày sinh, hoặc null nếu không tìm thấy
     */
    private LocalDate timNgaySinhTuVe(String soCCCD) {
        String sql = "SELECT TOP 1 NgaySinh FROM Ve WHERE SoCCCD = ? ORDER BY MaVe DESC";
        
        try (java.sql.Connection conn = connect_database.DatabaseConnection.getInstance().getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, soCCCD);
            
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    java.sql.Date sqlDate = rs.getDate("NgaySinh");
                    if (sqlDate != null) {
                        return sqlDate.toLocalDate();
                    }
                }
            }
            
        } catch (java.sql.SQLException e) {
            System.err.println("❌ Lỗi khi tìm ngày sinh từ vé: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null; // Không tìm thấy
    }

    private void themHanhKhachVaoBang() {
        Panel_ThemHanhKhach formThem = new Panel_ThemHanhKhach();
        
        formThem.getBtnLuu().addActionListener(e -> {
            String hoTenDem = formThem.getTxtHoTenDem().getText().trim();
            String ten = formThem.getTxtTen().getText().trim();
            String sdt = formThem.getTxtSDT().getText().trim();
            String email = formThem.getTxtEmail().getText().trim();
            String cccd = formThem.getTxtCCCD().getText().trim();
            String ngaySinhStr = formThem.getTxtNgaySinh().getText().trim();
            
            // ====== BƯỚC 1: VALIDATE DỮ LIỆU ======
            if (hoTenDem.isEmpty() || hoTenDem.equals("Nhập họ tên đệm")) {
                JOptionPane.showMessageDialog(formThem, "Vui lòng nhập Họ Tên Đệm!", "Lỗi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (ten.isEmpty() || ten.equals("Nhập tên")) {
                JOptionPane.showMessageDialog(formThem, "Vui lòng nhập Tên!", "Lỗi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (ngaySinhStr.isEmpty() || ngaySinhStr.equals("dd/MM/yyyy (VD: 15/05/2000)")) {
                JOptionPane.showMessageDialog(formThem, "Vui lòng nhập Ngày sinh!", "Lỗi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Parse và validate ngày sinh
            LocalDate ngaySinhLocal;
            try {
                ngaySinhLocal = LocalDate.parse(ngaySinhStr, dateFormatter);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(formThem, 
                    "❌ Ngày sinh không đúng định dạng (dd/MM/yyyy)!", 
                    "Lỗi", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // ====== BƯỚC 2: TẠO TÊN ĐẦY ĐỦ ======
            String hoTenDayDu = hoTenDem + " " + ten;
            
            // ====== BƯỚC 3: XỬ LÝ CCCD ======
            String cccdFinal = cccd.isEmpty() || cccd.equals("Nhập số CCCD (12 số) và nhấn Enter") 
                               ? "000000000000" : cccd;
            
            // ====== BƯỚC 4: KIỂM TRA KHÁCH HÀNG ĐÃ TỒN TẠI ======
            KhachHang khExist = null;
            if (!cccdFinal.equals("000000000000")) {
                khExist = daoKhachHang.getByCCCD(cccdFinal);
            }
            
            String maKH;
            
            if (khExist != null) {
                // ====== TRƯỜNG HỢP 1: KHÁCH HÀNG ĐÃ TỒN TẠI ======
                maKH = khExist.getMaKH();
                hoTenDayDu = khExist.getTenKH(); // Lấy tên từ DB
                
                // Lấy thông tin từ database
                String sdtDB = khExist.getSdt();
                String emailDB = khExist.getEmail();
                
                JOptionPane.showMessageDialog(formThem, 
                    "✅ Khách hàng đã tồn tại trong hệ thống!\n" +
                    "Mã KH: " + maKH + "\n" +
                    "Tên: " + hoTenDayDu + "\n" +
                    "Thông tin sẽ được sử dụng cho vé này.", 
                    "Thông báo", 
                    JOptionPane.INFORMATION_MESSAGE);
                
                // Ưu tiên thông tin từ database
                if (sdtDB != null && !sdtDB.isEmpty() && !sdtDB.equals("0900000000")) {
                    sdt = sdtDB;
                } else if (sdt.isEmpty() || sdt.equals("Nhập số điện thoại (VD: 0912345678)")) {
                    sdt = "0900000000";
                }
                
                if (emailDB != null && !emailDB.isEmpty()) {
                    email = emailDB;
                } else if (email.isEmpty() || email.equals("example@gmail.com")) {
                    email = null;
                }
                
            } else {
                // ====== TRƯỜNG HỢP 2: KHÁCH HÀNG MỚI - LƯU VÀO DATABASE ======
                
                // Tạo mã khách hàng mới
                int sequence = daoKhachHang.getNextMaKHSequence();
                maKH = "KH" + String.format("%03d", sequence);
                
                // Xử lý SDT
                String sdtFinal = (sdt.isEmpty() || sdt.equals("Nhập số điện thoại (VD: 0912345678)")) 
                                  ? "0900000000" : sdt;
                
                // Xử lý Email
                String emailFinal = (email.isEmpty() || email.equals("example@gmail.com")) 
                                    ? null : email;
                
                // 🔥 GỌI PHƯƠNG THỨC: addKhachHangKhongNgaySinh (KHÔNG LƯU NGÀY SINH)
                boolean success = daoKhachHang.addKhachHangKhongNgaySinh(
                    maKH, 
                    hoTenDayDu, 
                    cccdFinal, 
                    sdtFinal, 
                    emailFinal
                );
                
                if (!success) {
                    JOptionPane.showMessageDialog(formThem, 
                        "❌ Lỗi khi lưu khách hàng vào CSDL!", 
                        "Lỗi", 
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                JOptionPane.showMessageDialog(formThem, 
                    "✅ Thêm hành khách mới thành công!\n" +
                    "Mã KH: " + maKH + "\n" +
                    "Tên: " + hoTenDayDu + "\n" +
                    "📌 Ngày sinh sẽ được lưu vào vé khi thanh toán.", 
                    "Thành công", 
                    JOptionPane.INFORMATION_MESSAGE);
                
                // Cập nhật lại giá trị sdt và email cho việc hiển thị
                sdt = sdtFinal;
                email = emailFinal;
            }
            
            // ====== BƯỚC 5: CẬP NHẬT THÔNG TIN VÀO PANEL THANH TOÁN ======
            // Cập nhật thông tin vào bảng (nếu có ít nhất 1 dòng)
            if (tableModel.getRowCount() > 0) {
                tableModel.setValueAt(hoTenDayDu, 0, 1); // Cột "Tên KH"
            }
            
            // Cập nhật vào các TextField
            txtCCCD.setText(cccdFinal.equals("000000000000") ? "" : cccdFinal);
            txtHoTen.setText(hoTenDayDu);
            txtEmail.setText(email != null ? email : "");
            txtNgaySinh.setText(ngaySinhLocal.format(dateFormatter)); // Lưu để dùng cho vé
            
            // Đóng form
            formThem.dispose();
        });
        
        formThem.setVisible(true);
    }

    private void tinhTienThua() {
        try {
            String dua = txtTienKhachDua.getText().replaceAll("[^0-9]", "");
            String tra = txtKhachPhaiTra.getText().replaceAll("[^0-9]", "");
            if (!dua.isEmpty() && !tra.isEmpty()) {
                long thua = Long.parseLong(dua) - Long.parseLong(tra);
                if (thua >= 0) {
                    JOptionPane.showMessageDialog(this, "Tiền thừa: " + currencyFormat.format(thua) + "đ", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        } catch (Exception ignored) {}
    }

    private void loadDataFromBanVe() {
        tableModel.setRowCount(0);
        if (danhSachVeTam == null || danhSachVeTam.isEmpty()) {
            loadSampleData();
            return;
        }

        int soToa = (int) thongTinBoSung.getOrDefault("soToa", 0);
        String hanhTrinh = (String) thongTinBoSung.getOrDefault("tenGaDi", "N/A") + " to " +
                          (String) thongTinBoSung.getOrDefault("tenGaDen", "N/A") + " - " +
                          (String) thongTinBoSung.getOrDefault("tenChuyenTau", "N/A");

        for (VeTau ve : danhSachVeTam) {
            String maCho = ve.getMaSoCho();
            String soGhe = maCho != null && maCho.contains("_S") ? maCho.substring(maCho.indexOf("_S") + 2) : "N/A";
            double giaVe = ve.getGiaVe().doubleValue();
            double thue = giaVe * 0.1;
            double thanhTien = giaVe + thue;

            String infoGhe = "<html><center>Ghế <b>" + soGhe + "</b> - Toa <b>" + soToa + "</b><br>" +
                             currencyFormat.format(giaVe) + "đ</center></html>";

            tableModel.addRow(new Object[]{
                hanhTrinh, "", "Người lớn", "Không", infoGhe,
                currencyFormat.format(thue), currencyFormat.format(thanhTien)
            });
        }
        tinhTongTien();
    }

    private void loadSampleData() {
        tableModel.addRow(new Object[]{
            "Sài Gòn to Hà Nội - SE1", "", "Người lớn", "Không",
            "<html><center>Ghế <b>12</b> - Toa <b>2</b><br>200.000đ</center></html>",
            "20.000", "220.000"
        });
        tinhTongTien();
    }

    private void tinhTongTien() {
        double tong = 0;
        double tongGiam = 0;

        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String val = tableModel.getValueAt(i, 6).toString().replaceAll("[^0-9]", "");
            String kmStr = (String) tableModel.getValueAt(i, 3);

            if (!val.isEmpty()) {
                double thanhTien = Double.parseDouble(val);
                tong += thanhTien;

                // 🔹 Tính mức giảm
                double giam = 0;
                if (kmStr != null && !kmStr.equals("Không")) {
                    try {
                        // Tìm phần trăm giảm trong chuỗi (VD: "Giảm 20% ..." hoặc "...(20%)")
                        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("(\\d+)%").matcher(kmStr);
                        if (matcher.find()) {
                            double phanTram = Double.parseDouble(matcher.group(1));
                            giam = thanhTien * (phanTram / 100.0);
                        }
                    } catch (Exception ignored) {}
                }

                tongGiam += giam;
            }
        }

        double tongPhaiTra = tong - tongGiam;
        if (tongPhaiTra < 0) tongPhaiTra = 0;

        txtTienGiam.setText(currencyFormat.format(tongGiam) + "đ");
        txtKhachPhaiTra.setText(currencyFormat.format(tongPhaiTra) + "đ");
    }


    private class ComboBoxCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            JPanel panel = new JPanel(new BorderLayout());
            panel.setBackground(isSelected ? new Color(173, 216, 230) : Color.WHITE);
            panel.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));

            // Nội dung text chính (ví dụ: "Người lớn", "Giảm 10%")
            JLabel label = new JLabel(value != null ? value.toString() : "");
            label.setFont(new Font("Arial", Font.PLAIN, 12));
            label.setForeground(Color.BLACK);
            panel.add(label, BorderLayout.CENTER);

            // Biểu tượng mũi tên nhỏ ▼
            JLabel arrow = new JLabel("▼");
            arrow.setFont(new Font("Arial", Font.PLAIN, 10));
            arrow.setForeground(new Color(100, 100, 100));
            arrow.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
            panel.add(arrow, BorderLayout.EAST);

            return panel;
        }
    }


    private class ComboBoxCellEditor extends DefaultCellEditor {
        public ComboBoxCellEditor() {
            super(new JComboBox<>());
            JComboBox<String> combo = (JComboBox<String>) getComponent();
            combo.setFont(new Font("Arial", Font.PLAIN, 12));

            // 👉 Lấy dữ liệu loại vé từ CSDL
            try {
                Dao_LoaiVe daoLoaiVe = new Dao_LoaiVe();
                List<LoaiVe> dsLoaiVe = daoLoaiVe.getAllLoaiVe();
                for (LoaiVe lv : dsLoaiVe) {
                    combo.addItem(lv.getTenLoaiVe());
                }
            } catch (Exception e) {
                e.printStackTrace();
                combo.addItem("Người lớn"); // fallback
            }

            combo.addActionListener(e -> SwingUtilities.invokeLater(Panel_ThanhToan.this::tinhTongTien));
        }
    }


    private class KhuyenMaiCellEditor extends DefaultCellEditor {
        public KhuyenMaiCellEditor() {
            super(new JComboBox<>());
            JComboBox<String> combo = (JComboBox<String>) getComponent();
            combo.setFont(new Font("Arial", Font.PLAIN, 12));

            try {
                Dao_KhuyenMai daoKM = new Dao_KhuyenMai();
                List<KhuyenMai> dsKM = daoKM.getKhuyenMaiConHieuLuc();
                combo.addItem("Không"); // luôn có lựa chọn "Không"
                for (KhuyenMai km : dsKM) {
                    combo.addItem(km.getMoTa() + " (" + (int)(km.getMucKM() * 100) + "%)");
                }
            } catch (Exception e) {
                combo.addItem("Không");
                e.printStackTrace();
            }

            combo.addActionListener(e -> SwingUtilities.invokeLater(Panel_ThanhToan.this::tinhTongTien));
        }
    }


    private class CurrencyCellRenderer extends DefaultTableCellRenderer {
        public CurrencyCellRenderer() {
            setHorizontalAlignment(JLabel.RIGHT);
        }
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setFont(new Font("Arial", Font.BOLD, 13));
            setForeground(new Color(220, 20, 60));
            if (value != null) {
                try {
                    String text = value.toString().replaceAll("[^0-9]", "");
                    if (!text.isEmpty()) {
                        long amount = Long.parseLong(text);
                        setText(currencyFormat.format(amount) + "đ");
                    }
                } catch (Exception e) {
                    setText(value.toString());
                }
            }
            return c;
        }
    }
}