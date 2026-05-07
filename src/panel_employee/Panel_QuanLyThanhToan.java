package panel_employee;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import entity.VeTau;
import panel_manager.Panel_DanhSachLichTrinh;
import panel_menu.Panel_MainForm;
import dao.Dao_KhachHang;
import dao.Dao_KhoangCachGa;
import dao.Dao_KhuyenMai;
import dao.Dao_LichTrinh;
import dao.Dao_LoaiVe;
import dao.Dao_ToaTau;
import dao.Dao_GaTau;
import dao.Dao_ChuyenTau;
import entity.KhachHang;
import entity.KhuyenMai;
import entity.LichTrinh;
import entity.LoaiVe;
import entity.ToaTau;
import dao.Dao_VeTau;
import dao.Dao_HoaDon;
import dao.Dao_ChiTietHoaDon;
import dao.Dao_ChoNgoi;
import entity.HoaDon;
import entity.ChiTietHoaDon;
import entity.ChoNgoi;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Panel_QuanLyThanhToan extends javax.swing.JPanel {

    private JTable ticketInfoTable;
    private DefaultTableModel tableModel;
    private JTextField txtMaHoaDon, txtNgayTao, txtTienGiam, txtKhachPhaiTra, txtTienKhachDua, txtTienDu;

    private JTextField txtCCCD, txtHoTen, txtSDT, txtEmail;

    private JLabel lblHintCCCD, lblHintHoTen, lblHintSDT, lblHintEmail;

    private JButton btnThemHanhKhach, btnNhanDuTien, btnThanhToan, btnTroLai, btnXoa, btnXoaHet;
    private NumberFormat currencyFormat;
    private List<VeTau> danhSachVeTam;
    private Map<String, Object> thongTinBoSung;
    private Panel_MainForm main;
    private Dao_KhachHang daoKhachHang;
    private Dao_ChoNgoi daoChoNgoi;
    private Dao_KhoangCachGa daoKhoangCachGa;
    private Dao_LichTrinh daoLichTrinh;
    private Dao_ChuyenTau daoChuyenTau;
    private Dao_GaTau daoGaTau;
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private JLabel lblErrCCCD, lblErrHoTen, lblErrSDT, lblErrEmail;

    // tính tiền dự đoán
    private JButton[] quickMoneyButtons = new JButton[6];
    private long[] quickMoneyValues = new long[6];

    public Panel_QuanLyThanhToan(List<VeTau> danhSachVeTam, Map<String, Object> thongTinBoSung, Panel_MainForm main) {
        this.danhSachVeTam = danhSachVeTam;
        this.thongTinBoSung = thongTinBoSung;
        this.main = main;
        this.daoKhachHang = new Dao_KhachHang();
        this.daoChoNgoi = new Dao_ChoNgoi();
        this.daoKhoangCachGa = new Dao_KhoangCachGa();
        this.daoLichTrinh = new Dao_LichTrinh();
        this.daoChuyenTau = new Dao_ChuyenTau();
        this.daoGaTau = new Dao_GaTau();

        currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));
        currencyFormat.setGroupingUsed(true);
        currencyFormat.setMaximumFractionDigits(0);
        currencyFormat.setMinimumFractionDigits(0);

        initComponents();
        loadDataFromBanVe();
    }

    /**
     * ✅ HÀM TÍNH HỆ SỐ KHOẢNG CÁCH
     */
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

    /**
     * ✅ HÀM TÍNH HỆ SỐ LOẠI TOA
     */
    private double getHesoLoaiToa(String loaiToa) {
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
     * ✅ HÀM TÍNH GIÁ VÉ THEO CÔNG THỨC
     * Giá vé = giá chỗ gốc × hệ số khoảng cách × hệ số loại toa
     */
    /**
     * ✅ HÀM TÍNH GIÁ VÉ THEO CÔNG THỨC
     * Giá vé = giá chỗ gốc × hệ số khoảng cách × hệ số loại toa
     */
    /**
     * ✅ HÀM TÍNH GIÁ VÉ THEO CÔNG THỨC
     * Giá vé = giá chỗ gốc × hệ số khoảng cách × hệ số loại toa
     * - Khoảng cách: thử tìm (gaĐi, gaĐến), nếu không có thì thử (gaĐến, gaĐi)
     */
    private double tinhGiaVe(String maLichTrinh, String maChoNgoi, double giaChoGoc) {
        try {
            // 1. Lấy thông tin lịch trình
            LichTrinh lichTrinh = daoLichTrinh.getById(maLichTrinh);
            if (lichTrinh == null) {
                System.err.println("❌ Không tìm thấy lịch trình: " + maLichTrinh);
                return giaChoGoc;
            }

            // 2. Lấy thông tin chuyến tàu (để lấy ga đi, ga đến)
            entity.ChuyenTau chuyenTau = daoChuyenTau.getByMa(lichTrinh.getMaChuyenTau());
            if (chuyenTau == null) {
                System.err.println("❌ Không tìm thấy chuyến tàu: " + lichTrinh.getMaChuyenTau());
                return giaChoGoc;
            }

            String maGaDi = chuyenTau.getGaDi();
            String maGaDen = chuyenTau.getGaDen();

            // 3. Lấy khoảng cách: thử (gaDi, gaDen) trước
            double khoangCach = daoKhoangCachGa.getKhoangCach(maGaDi, maGaDen);

            // Nếu không có → thử chiều ngược lại (gaDen, gaDi)
            if (khoangCach <= 0) {
                System.out.println("⚠️ Không tìm thấy KC " + maGaDi + " → " + maGaDen
                        + ", thử lại chiều ngược " + maGaDen + " → " + maGaDi);
                khoangCach = daoKhoangCachGa.getKhoangCach(maGaDen, maGaDi);
            }

            // 🔴 ĐIỂM QUYẾT ĐỊNH HỆ SỐ KC
            double hesoKhoangCach;
            if (khoangCach <= 0) {
                // Không tìm thấy ở cả 2 chiều → dùng hệ số 1.0 cho an toàn
                System.err.println("⚠️ Không tìm thấy khoảng cách ở cả 2 chiều → dùng hệ số KC = 1.0");
                khoangCach = 0;
                hesoKhoangCach = 1.0;
            } else {
                hesoKhoangCach = getHesoKhoangCach(khoangCach);
            }

            // 4. Lấy loại toa từ mã chỗ ngồi (VD: T001-01-GC-S01 → GC)
            String loaiToa = "GC";
            if (maChoNgoi != null && maChoNgoi.contains("-")) {
                String[] parts = maChoNgoi.split("-");
                if (parts.length >= 3) {
                    loaiToa = parts[2];
                }
            }

            // 5. Hệ số loại toa
            double hesoLoaiToa = getHesoLoaiToa(loaiToa);

            // 6. Tính giá vé cuối cùng
            double giaVe = giaChoGoc * hesoKhoangCach * hesoLoaiToa;

            System.out.println("┌──────────────────────────────────────┐");
            System.out.println("│ ✅ TÍNH GIÁ VÉ                       │");
            System.out.println("├──────────────────────────────────────┤");
            System.out.println("│ Mã lịch trình: " + maLichTrinh);
            System.out.println("│ Ga đi → Ga đến: " + maGaDi + " → " + maGaDen);
            System.out.println("│ Khoảng cách sử dụng: " + khoangCach + " km");
            System.out.println("│ Hệ số khoảng cách: " + hesoKhoangCach);
            System.out.println("│ Loại toa: " + loaiToa);
            System.out.println("│ Giá chỗ gốc: " + String.format("%,.0f", giaChoGoc) + "đ");
            System.out.println("│ Hệ số loại toa: " + hesoLoaiToa);
            System.out.println("│ → Giá vé: " + String.format("%,.0f", giaVe) + "đ");
            System.out.println("└──────────────────────────────────────┘\n");

            return giaVe;

        } catch (Exception e) {
            System.err.println("❌ Lỗi khi tính giá vé: " + e.getMessage());
            e.printStackTrace();
            return giaChoGoc;
        }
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

        JPanel buttonWrapper = new JPanel(new BorderLayout());
        buttonWrapper.setBackground(Color.WHITE);
        
        JPanel leftButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftButtonPanel.setBackground(Color.WHITE);
        
        btnXoa = createControlButton("Xóa", new Color(255, 140, 0));
        btnXoaHet = createControlButton("Xóa hết", new Color(220, 20, 60));
        
        leftButtonPanel.add(btnXoa);
        leftButtonPanel.add(btnXoaHet);
        
        JPanel rightButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightButtonPanel.setBackground(Color.WHITE);
        
        btnTroLai = createControlButton("Trở lại", new Color(100, 100, 100));
        
        btnTroLai.addActionListener(e -> {
            try {
                // 🔁 Xử lý danh sách vé tạm hiện tại
                if (danhSachVeTam != null && !danhSachVeTam.isEmpty()) {
                    for (VeTau ve : danhSachVeTam) {
                        String maChoNgoi = ve.getMaSoCho();

                        // Đọc trạng thái ghế hiện tại trong CSDL
                        String trangThaiHienTai = daoChoNgoi.getTrangThaiCho(maChoNgoi);

                        // Nếu KHÔNG phải "Đang giữ" thì trả về "Ghế trống"
                        if (trangThaiHienTai == null 
                                || !trangThaiHienTai.equalsIgnoreCase("Đang giữ")) {

                            boolean success = daoChoNgoi.updateTrangThaiCho(maChoNgoi, "Ghế trống");

                            if (success) {
                                System.out.println("✅ Trở lại: đã trả ghế về 'Ghế trống' → " + maChoNgoi);
                            } else {
                                System.err.println("❌ Trở lại: KHÔNG thể trả ghế → " + maChoNgoi);
                            }
                        } else {
                            System.out.println("💖 Trở lại: giữ nguyên ghế 'Đang giữ' → " + maChoNgoi);
                        }
                    }

                    // Sau khi xử lý xong thì clear danh sách vé tạm trong panel
                    danhSachVeTam.clear();
                }

                // 🔙 Quay lại Panel_BanVe
                if (main != null) {
                    main.show(new Panel_QuanLyBanVe(main));
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this,
                        "Lỗi khi trở về: " + ex.getMessage(),
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        
        btnXoa.addActionListener(e -> {
            int selectedRow = ticketInfoTable.getSelectedRow();
            if (selectedRow != -1) {
                try {
                    if (selectedRow < danhSachVeTam.size()) {
                        VeTau ve = danhSachVeTam.get(selectedRow);
                        String maChoNgoi = ve.getMaSoCho();
                        
                        boolean success = daoChoNgoi.updateTrangThaiCho(maChoNgoi, "Ghế trống");
                        
                        if (success) {
                            System.out.println("✅ Đã cập nhật ghế " + maChoNgoi + " về trạng thái 'Ghế trống'");
                            
                            danhSachVeTam.remove(selectedRow);
                            tableModel.removeRow(selectedRow);
                            tinhTongTien();
                            
                            JOptionPane.showMessageDialog(this, 
                                "Đã xóa vé và cập nhật trạng thái ghế!", 
                                "Thành công", 
                                JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(this, 
                                "Lỗi khi cập nhật trạng thái ghế!", 
                                "Lỗi", 
                                JOptionPane.ERROR_MESSAGE);
                        }
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, 
                        "Lỗi: " + ex.getMessage(), 
                        "Lỗi", 
                        JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Vui lòng chọn vé cần xóa!", 
                    "Thông báo", 
                    JOptionPane.WARNING_MESSAGE);
            }
        });

        btnXoaHet.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Bạn có chắc muốn xóa tất cả vé?", 
                "Xác nhận", 
                JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    boolean allSuccess = true;
                    
                    for (VeTau ve : danhSachVeTam) {
                        String maChoNgoi = ve.getMaSoCho();
                        boolean success = daoChoNgoi.updateTrangThaiCho(maChoNgoi, "Ghế trống");
                        
                        if (success) {
                            System.out.println("✅ Đã cập nhật ghế " + maChoNgoi + " về 'Ghế trống'");
                        } else {
                            allSuccess = false;
                            System.err.println("❌ Lỗi khi cập nhật ghế " + maChoNgoi);
                        }
                    }
                    
                    tableModel.setRowCount(0);
                    danhSachVeTam.clear();
                    tinhTongTien();
                    
                    if (allSuccess) {
                        JOptionPane.showMessageDialog(this, 
                            "Đã xóa tất cả vé và cập nhật trạng thái ghế!", 
                            "Thành công", 
                            JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this, 
                            "Một số ghế không được cập nhật!", 
                            "Cảnh báo", 
                            JOptionPane.WARNING_MESSAGE);
                    }
                    
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, 
                        "Lỗi: " + ex.getMessage(), 
                        "Lỗi", 
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        rightButtonPanel.add(btnTroLai);
        
        buttonWrapper.add(leftButtonPanel, BorderLayout.WEST);
        buttonWrapper.add(rightButtonPanel, BorderLayout.EAST);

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

        // ✅ THÊM CỘT "Tiền giảm" Ở CUỐI
        String[] columns = {
                "Hành Trình", "Tên Hành Khách", "Loại Khách Hàng", "Khuyến mãi",
                "Thông tin ghế", "Thuế", "Giá vé", "Giá vé sau giảm", "Tiền giảm"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                // giữ nguyên: chỉ cho sửa tên + loại KH
                return column == 1 || column == 2;
            }
        };

        ticketInfoTable = new JTable(tableModel) {
            @Override
            public String getToolTipText(java.awt.event.MouseEvent e) {
                java.awt.Point p = e.getPoint();
                int row = rowAtPoint(p);
                int col = columnAtPoint(p);

                if (row < 0 || col < 0) return null;

                // chỉ tooltip cho cột Khuyến mãi
                if (col != 3) return null;

                Object val = getValueAt(row, col);
                if (val == null) return null;

                String text = val.toString().trim();
                if (text.isEmpty()) return null;

                text = stripHtml(text);
                return text;
            }
        };

        javax.swing.ToolTipManager.sharedInstance().setInitialDelay(150);
        javax.swing.ToolTipManager.sharedInstance().setDismissDelay(8000);
        javax.swing.ToolTipManager.sharedInstance().setReshowDelay(0);

        ticketInfoTable.setRowHeight(60);
        ticketInfoTable.setFont(new Font("Arial", Font.PLAIN, 13));
        ticketInfoTable.setGridColor(new Color(200, 200, 200));
        ticketInfoTable.setSelectionBackground(new Color(173, 216, 230));

        JTableHeader header = ticketInfoTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(new Color(230, 240, 250));
        header.setForeground(Color.BLACK);
        header.setOpaque(true);
        header.setPreferredSize(new Dimension(0, 38));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(180, 200, 220)));
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(JLabel.CENTER);

        TableColumnModel columnModel = ticketInfoTable.getColumnModel();
        columnModel.getColumn(0).setPreferredWidth(230);
        columnModel.getColumn(1).setPreferredWidth(130);
        columnModel.getColumn(2).setPreferredWidth(120);
        columnModel.getColumn(3).setPreferredWidth(160);
        columnModel.getColumn(4).setPreferredWidth(150);
        columnModel.getColumn(5).setPreferredWidth(90);
        columnModel.getColumn(6).setPreferredWidth(110);
        columnModel.getColumn(7).setPreferredWidth(130);
        columnModel.getColumn(8).setPreferredWidth(110); // ✅ tiền giảm

        columnModel.getColumn(2).setCellRenderer(new ComboBoxCellRenderer());
        columnModel.getColumn(2).setCellEditor(new ComboBoxCellEditor());

        columnModel.getColumn(6).setCellRenderer(new CurrencyCellRenderer());
        columnModel.getColumn(7).setCellRenderer(new CurrencyCellRenderer());
        columnModel.getColumn(8).setCellRenderer(new CurrencyCellRenderer()); // ✅ tiền giảm

        tableModel.addTableModelListener(e -> {
            if (e.getType() == javax.swing.event.TableModelEvent.UPDATE && e.getColumn() == 2) {
                int row = e.getFirstRow();
                applyKhuyenMaiTheoLoaiKhachHang(row);
            }
        });

        JScrollPane scrollPane = new JScrollPane(ticketInfoTable);
        scrollPane.setPreferredSize(new Dimension(0, 300));
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;")
                .replace("\n", "<br/>");
    }
    private String stripHtml(String s) {
        if (s == null) return "";
        // bỏ tag html
        String out = s.replaceAll("(?i)<br\\s*/?>", "\n")
                      .replaceAll("(?s)<[^>]*>", "");
        // gọn khoảng trắng
        return out.trim();
    }




    private JPanel createPassengerPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(70, 130, 180), 2),
                "THÔNG TIN NGƯỜI THANH TOÁN",
                0, 0,
                new Font("Arial", Font.BOLD, 14),
                new Color(70, 130, 180)
        ));

        // ===== style =====
        Color helperColor = new Color(138, 138, 138);      // xám dịu
        Font helperFont = new Font("Arial", Font.ITALIC, 11);

        // =========================
        // 1) CCCD
        // =========================
        JPanel cccdWrapper = new JPanel();
        cccdWrapper.setLayout(new BoxLayout(cccdWrapper, BoxLayout.Y_AXIS));
        cccdWrapper.setBackground(Color.WHITE);
        cccdWrapper.setBorder(BorderFactory.createEmptyBorder(8, 12, 10, 12));

        JPanel row1 = new JPanel(new BorderLayout(10, 0));
        row1.setBackground(Color.WHITE);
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

        lblHintCCCD = new JLabel("Nhập CCCD để tìm kiếm khách hàng (nhấn Enter)");
        lblHintCCCD.setFont(helperFont);
        lblHintCCCD.setForeground(helperColor);
        lblHintCCCD.setAlignmentX(Component.LEFT_ALIGNMENT);

        cccdWrapper.add(row1);
        cccdWrapper.add(Box.createVerticalStrut(6));
        cccdWrapper.add(lblHintCCCD);

        // =========================
        // 2) Họ tên
        // =========================
        JPanel hoTenWrapper = new JPanel();
        hoTenWrapper.setLayout(new BoxLayout(hoTenWrapper, BoxLayout.Y_AXIS));
        hoTenWrapper.setBackground(Color.WHITE);
        hoTenWrapper.setBorder(BorderFactory.createEmptyBorder(0, 12, 10, 12));

        JPanel row2 = new JPanel(new BorderLayout(10, 0));
        row2.setBackground(Color.WHITE);
        row2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        row2.add(new JLabel("Họ tên:"), BorderLayout.WEST);

        txtHoTen = new JTextField();
        txtHoTen.setPreferredSize(new Dimension(200, 32));
        row2.add(txtHoTen, BorderLayout.CENTER);

        lblHintHoTen = new JLabel("Nhập họ tên người thanh toán");
        lblHintHoTen.setFont(helperFont);
        lblHintHoTen.setForeground(helperColor);
        lblHintHoTen.setAlignmentX(Component.LEFT_ALIGNMENT);

        hoTenWrapper.add(row2);
        hoTenWrapper.add(Box.createVerticalStrut(6));
        hoTenWrapper.add(lblHintHoTen);

        // =========================
        // 3) SĐT
        // =========================
        JPanel sdtWrapper = new JPanel();
        sdtWrapper.setLayout(new BoxLayout(sdtWrapper, BoxLayout.Y_AXIS));
        sdtWrapper.setBackground(Color.WHITE);
        sdtWrapper.setBorder(BorderFactory.createEmptyBorder(0, 12, 10, 12));

        JPanel row3 = new JPanel(new BorderLayout(10, 0));
        row3.setBackground(Color.WHITE);
        row3.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        row3.add(new JLabel("SĐT:"), BorderLayout.WEST);

        txtSDT = new JTextField();
        txtSDT.setPreferredSize(new Dimension(200, 32));
        row3.add(txtSDT, BorderLayout.CENTER);

        lblHintSDT = new JLabel("Nhập số điện thoại (10 số)");
        lblHintSDT.setFont(helperFont);
        lblHintSDT.setForeground(helperColor);
        lblHintSDT.setAlignmentX(Component.LEFT_ALIGNMENT);

        sdtWrapper.add(row3);
        sdtWrapper.add(Box.createVerticalStrut(6));
        sdtWrapper.add(lblHintSDT);

        // =========================
        // 4) Email
        // =========================
        JPanel emailWrapper = new JPanel();
        emailWrapper.setLayout(new BoxLayout(emailWrapper, BoxLayout.Y_AXIS));
        emailWrapper.setBackground(Color.WHITE);
        emailWrapper.setBorder(BorderFactory.createEmptyBorder(0, 12, 14, 12));

        JPanel row4 = new JPanel(new BorderLayout(10, 0));
        row4.setBackground(Color.WHITE);
        row4.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        row4.add(new JLabel("Email:"), BorderLayout.WEST);

        txtEmail = new JTextField();
        txtEmail.setPreferredSize(new Dimension(200, 32));
        row4.add(txtEmail, BorderLayout.CENTER);

        lblHintEmail = new JLabel("Email có thể bỏ trống");
        lblHintEmail.setFont(helperFont);
        lblHintEmail.setForeground(helperColor);
        lblHintEmail.setAlignmentX(Component.LEFT_ALIGNMENT);

        emailWrapper.add(row4);
        emailWrapper.add(Box.createVerticalStrut(6));
        emailWrapper.add(lblHintEmail);

        // =========================
        // Button
        // =========================
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonRow.setBackground(Color.WHITE);
        buttonRow.setBorder(BorderFactory.createEmptyBorder(6, 12, 12, 12));

        btnThemHanhKhach = new JButton("Lưu dữ liệu hành khách");
        btnThemHanhKhach.setBackground(new Color(30, 144, 255));
        btnThemHanhKhach.setForeground(Color.WHITE);
        btnThemHanhKhach.setFont(new Font("Arial", Font.BOLD, 12));
        btnThemHanhKhach.setPreferredSize(new Dimension(180, 36));
        btnThemHanhKhach.setFocusPainted(false);
        btnThemHanhKhach.addActionListener(e -> LuuDuLieuHanhKhachThanhToan());

        buttonRow.add(btnThemHanhKhach);

        panel.add(cccdWrapper);
        panel.add(hoTenWrapper);
        panel.add(sdtWrapper);
        panel.add(emailWrapper);
        panel.add(buttonRow);

        return panel;
    }




    private void LuuDuLieuHanhKhachThanhToan() {
        try {
            String cccd  = txtCCCD.getText().trim();
            String hoTen = txtHoTen.getText().trim();
            String sdt   = txtSDT.getText().trim();
            String email = txtEmail.getText().trim();

            // =========================
            // TRƯỜNG HỢP 1: TRỐNG HẾT -> CHỈ 1 POPUP
            // =========================
            if (cccd.isEmpty() && hoTen.isEmpty() && sdt.isEmpty() && email.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Vui lòng nhập thông tin người thanh toán",
                        "Thiếu thông tin",
                        JOptionPane.WARNING_MESSAGE);
                txtCCCD.requestFocus();
                return;
            }

            // =========================
            // TRƯỜNG HỢP 2: có nhập -> reset helper text về mặc định trước khi validate
            // =========================
            clearFieldErrorsToDefaultHints();

            // ===== VALIDATE: CCCD =====
            if (cccd.isEmpty()) {
                setFieldErrorOnHint(txtCCCD, lblHintCCCD, "CCCD không được để trống.");
                txtCCCD.requestFocus();
                return;
            }
            if (!cccd.matches("\\d{12}")) {
                setFieldErrorOnHint(txtCCCD, lblHintCCCD, "CCCD phải đúng 12 chữ số (0-9).");
                txtCCCD.requestFocus();
                return;
            }

            // ===== VALIDATE: Họ tên =====
            if (hoTen.isEmpty()) {
                setFieldErrorOnHint(txtHoTen, lblHintHoTen, "Họ tên không được để trống.");
                txtHoTen.requestFocus();
                return;
            }
            if (!hoTen.matches("[\\p{L} \\-]+")) { // hỗ trợ tiếng Việt + khoảng trắng + dấu -
                setFieldErrorOnHint(txtHoTen, lblHintHoTen, "Họ tên chỉ gồm chữ cái, khoảng trắng và dấu '-'.");
                txtHoTen.requestFocus();
                return;
            }

            // ===== VALIDATE: SĐT =====
            if (sdt.isEmpty()) {
                setFieldErrorOnHint(txtSDT, lblHintSDT, "SĐT không được để trống.");
                txtSDT.requestFocus();
                return;
            }
            if (!sdt.matches("\\d{10}")) {
                setFieldErrorOnHint(txtSDT, lblHintSDT, "SĐT phải đúng 10 chữ số (0-9).");
                txtSDT.requestFocus();
                return;
            }

            // ===== VALIDATE: Email (được rỗng) =====
            if (!email.isEmpty()) {
                String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
                if (!email.matches(emailRegex)) {
                    setFieldErrorOnHint(txtEmail, lblHintEmail, "Email không hợp lệ (VD: abc@gmail.com).");
                    txtEmail.requestFocus();
                    return;
                }
            }

            // =========================
            // LƯU DB (Insert/Update theo CCCD)
            // =========================
            KhachHang khExist = daoKhachHang.getByCCCD(cccd);
            boolean ok;

            if (khExist != null) {
                KhachHang khUpdate = new KhachHang(
                        khExist.getMaKH(),
                        hoTen,
                        cccd,
                        sdt,
                        email.isEmpty() ? null : email
                );
                ok = daoKhachHang.update(khUpdate);
            } else {
                String maKH = daoKhachHang.generateMaKH();
                ok = daoKhachHang.addKhachHangKhongNgaySinh(
                        maKH,
                        hoTen,
                        cccd,
                        sdt,
                        email.isEmpty() ? null : email
                );
            }

            if (!ok) {
                JOptionPane.showMessageDialog(this,
                        "❌ Không thể lưu dữ liệu hành khách!",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // =========================
            // ✅ NEW: SAU KHI LƯU THÀNH CÔNG -> DÁN TÊN LÊN DÒNG ĐẦU TIÊN (GIỐNG TÌM CCCD)
            // =========================
            if (tableModel != null && tableModel.getRowCount() > 0) {
                tableModel.setValueAt(hoTen, 0, 1); // cột "Tên Hành Khách"
            }

            // Thông báo thành công
            JOptionPane.showMessageDialog(this,
                    "✅ Lưu dữ liệu hành khách thành công!",
                    "Thành công",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Lỗi khi lưu dữ liệu hành khách: " + ex.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }



    private void clearFieldErrorsToDefaultHints() {
        // ✅ KHÔNG reset border nữa để tránh "mất ô" (mất viền)
        // ✅ Chỉ reset lại nội dung + màu của hint

        Color helperColor = new Color(138, 138, 138);

        if (lblHintCCCD != null) {
            lblHintCCCD.setText("Nhập CCCD để tìm kiếm khách hàng (nhấn Enter)");
            lblHintCCCD.setForeground(helperColor);
        }
        if (lblHintHoTen != null) {
            lblHintHoTen.setText("Nhập họ tên người thanh toán");
            lblHintHoTen.setForeground(helperColor);
        }
        if (lblHintSDT != null) {
            lblHintSDT.setText("Nhập số điện thoại (10 số)");
            lblHintSDT.setForeground(helperColor);
        }
        if (lblHintEmail != null) {
            lblHintEmail.setText("Email có thể bỏ trống");
            lblHintEmail.setForeground(helperColor);
        }
    }


    private void setFieldErrorOnHint(JTextField field, JLabel hintLabel, String msg) {
        // ✅ Không đổi border, không đổi background, không effect gì hết
        if (hintLabel != null) {
            hintLabel.setText(msg);
            hintLabel.setForeground(new Color(220, 53, 69)); // đỏ
        }
    }



    

    private void clearFieldErrors() {
        if (lblErrCCCD != null) lblErrCCCD.setText(" ");
        if (lblErrHoTen != null) lblErrHoTen.setText(" ");
        if (lblErrSDT != null) lblErrSDT.setText(" ");
        if (lblErrEmail != null) lblErrEmail.setText(" ");

        resetFieldBorder(txtCCCD);
        resetFieldBorder(txtHoTen);
        resetFieldBorder(txtSDT);
        resetFieldBorder(txtEmail);
    }

    private void setFieldError(JTextField field, JLabel errLabel, String msg) {
        if (errLabel != null) errLabel.setText(msg);
        if (field != null) {
            field.setBorder(BorderFactory.createLineBorder(new Color(220, 53, 69), 2)); // viền đỏ
        }
    }

    private void resetFieldBorder(JTextField field) {
        if (field != null) {
            field.setBorder(UIManager.getLookAndFeelDefaults().getBorder("TextField.border"));
        }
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

        // ====== CÁC Ô THÔNG TIN CƠ BẢN ======
        JPanel p1 = createFieldRow("Mã hóa đơn:");
        txtMaHoaDon = (JTextField) ((JPanel) p1.getComponent(0)).getComponent(1);
        txtMaHoaDon.setEditable(false);

        JPanel p2 = createFieldRow("Ngày tạo:");
        txtNgayTao = (JTextField) ((JPanel) p2.getComponent(0)).getComponent(1);
        txtNgayTao.setEditable(false);

        JPanel p3 = createFieldRow("Tiền giảm:");
        txtTienGiam = (JTextField) ((JPanel) p3.getComponent(0)).getComponent(1);
        txtTienGiam.setEditable(false);
        txtTienGiam.setText("0đ");

        JPanel p4 = createFieldRow("Khách phải trả:");
        txtKhachPhaiTra = (JTextField) ((JPanel) p4.getComponent(0)).getComponent(1);
        txtKhachPhaiTra.setEditable(false);
        txtKhachPhaiTra.setForeground(new Color(220, 20, 60));
        txtKhachPhaiTra.setFont(new Font("Arial", Font.BOLD, 16));

        // Ô tiền khách đưa
        JPanel p5 = createFieldRow("Tiền khách đưa:");
        txtTienKhachDua = (JTextField) ((JPanel) p5.getComponent(0)).getComponent(1);
        txtTienKhachDua.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                tinhTienThua();   // gõ tay cũng update Tiền dư
            }
        });

        // ====== 6 NÚT GỢI Ý 2x3 NGAY DƯỚI TIỀN KHÁCH ĐƯA ======
        JPanel quickMoneyPanel = new JPanel(new GridLayout(2, 3, 8, 8));
        quickMoneyPanel.setBackground(new Color(245, 250, 255));
        quickMoneyPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        quickMoneyPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        for (int i = 0; i < 6; i++) {
            JButton btn = new JButton("--");
            btn.setFont(new Font("Arial", Font.PLAIN, 13));   // nhỏ như các ô thông tin
            btn.setFocusPainted(false);
            btn.setBackground(new Color(230, 240, 250));
            btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(180, 200, 220)),
                    BorderFactory.createEmptyBorder(3, 8, 3, 8)   // padding nhẹ
            ));
            btn.setPreferredSize(new Dimension(90, 30));       // chiều cao ~ như text field

            final int idx = i;
            btn.addActionListener(ev -> {
                long val = quickMoneyValues[idx];
                if (val > 0) {
                    // Bấm nút -> set thẳng vào ô Tiền khách đưa
                    txtTienKhachDua.setText(currencyFormat.format(val) + "đ");
                    tinhTienThua();
                }
            });

            quickMoneyButtons[i] = btn;
            quickMoneyPanel.add(btn);
        }

        // Ô TIỀN DƯ
        JPanel p6 = createFieldRow("Tiền dư:");
        txtTienDu = (JTextField) ((JPanel) p6.getComponent(0)).getComponent(1);
        txtTienDu.setEditable(false);
        txtTienDu.setForeground(new Color(0, 128, 0));
        txtTienDu.setFont(new Font("Arial", Font.BOLD, 14));
        txtTienDu.setText("0đ");

        // Set mã HĐ & ngày tạo
        txtMaHoaDon.setText("HD" + System.currentTimeMillis());
        txtNgayTao.setText(new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new java.util.Date()));

        // ====== HÀNG NÚT DƯỚI CÙNG (THÊM "LƯU TẠM") ======
        JPanel buttonRow = new JPanel(new GridLayout(1, 3, 10, 0)); // 3 nút
        buttonRow.setBackground(new Color(245, 250, 255));
        buttonRow.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));

        // Nút 1: Nhận đủ tiền
        btnNhanDuTien = new JButton("Nhận đủ tiền");
        btnNhanDuTien.setBackground(new Color(220, 20, 60));
        btnNhanDuTien.setForeground(Color.WHITE);
        btnNhanDuTien.setFont(new Font("Arial", Font.BOLD, 13));
        btnNhanDuTien.addActionListener(e -> {
            txtTienKhachDua.setText(txtKhachPhaiTra.getText());
            tinhTienThua();   // set đủ tiền → tiền dư = 0
        });
        buttonRow.add(btnNhanDuTien);

        // Nút 2: Lưu tạm
        JButton btnLuuTam = new JButton("Lưu tạm");
        btnLuuTam.setBackground(new Color(70, 130, 180));
        btnLuuTam.setForeground(Color.WHITE);
        btnLuuTam.setFont(new Font("Arial", Font.BOLD, 13));
        btnLuuTam.addActionListener(e -> luuTamHoaDon());  // GỌI HÀM LƯU TẠM
        buttonRow.add(btnLuuTam);btnLuuTam.setVisible(false); // ✅ ẨN nút Lưu tạm


        // Nút 3: Thanh toán
        btnThanhToan = new JButton("Thanh toán");
        btnThanhToan.setBackground(new Color(34, 139, 34));
        btnThanhToan.setForeground(Color.WHITE);
        btnThanhToan.setFont(new Font("Arial", Font.BOLD, 13));
        buttonRow.add(btnThanhToan);

        // ====== LOGIC THANH TOÁN (như cũ của bạn) ======
        btnThanhToan.addActionListener(e -> {
            try {
                if (danhSachVeTam == null || danhSachVeTam.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Chưa chọn vé!", "Lỗi", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    if (((String) tableModel.getValueAt(i, 1)).trim().isEmpty()) {
                        JOptionPane.showMessageDialog(this,
                                "Vé thứ " + (i + 1) + " chưa có tên hành khách!",
                                "Lỗi",
                                JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }

                String duaStr = txtTienKhachDua.getText().replaceAll("[^0-9]", "");
                String traStr = txtKhachPhaiTra.getText().replaceAll("[^0-9]", "");

                if (duaStr.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Vui lòng nhập tiền khách đưa!", "Lỗi", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                long dua = Long.parseLong(duaStr);
                long tra = Long.parseLong(traStr);

                if (dua < tra) {
                    JOptionPane.showMessageDialog(this, "Tiền khách đưa không đủ!", "Lỗi", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                String cccd = txtCCCD.getText().trim();
                String tenKH = txtHoTen.getText().trim();
                String email = txtEmail.getText().trim();
                String maKH;

                KhachHang kh = null;
                if (!cccd.isEmpty()) {
                    kh = daoKhachHang.getByCCCD(cccd);
                }

                if (kh != null) {
                    maKH = kh.getMaKH();
                } else {
                    maKH = daoKhachHang.generateMaKH();
                    KhachHang newKH = new KhachHang(
                            maKH,
                            tenKH.isEmpty() ? "Khách lẻ" : tenKH,
                            cccd.isEmpty() ? "000000000000" : cccd,
                            "0900000000",
                            email.isEmpty() ? null : email
                    );
                    daoKhachHang.insert(newKH);
                }

                Dao_HoaDon daoHD = new Dao_HoaDon();
                Dao_ChiTietHoaDon daoCTHD = new Dao_ChiTietHoaDon();
                Dao_VeTau daoVe = new Dao_VeTau();

                String maHD = daoHD.generateMaHD();
                double tongTien = 0;
                double tongGiam = 0;

                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    String goc = tableModel.getValueAt(i, 6).toString().replaceAll("[^0-9]", "");
                    String sau = tableModel.getValueAt(i, 7).toString().replaceAll("[^0-9]", "");

                    double gGia = Double.parseDouble(goc);
                    double sGia = Double.parseDouble(sau);

                    tongTien += gGia;
                    tongGiam += (gGia - sGia);
                }

                HoaDon hd = new HoaDon(maHD, "NV001", maKH, LocalDate.now(),
                        null, new BigDecimal(tongTien), new BigDecimal(tongGiam));

                if (!daoHD.addHoaDon(hd)) {
                    JOptionPane.showMessageDialog(this, "Không thể lưu hóa đơn!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                for (int i = 0; i < danhSachVeTam.size(); i++) {
                    VeTau ve = danhSachVeTam.get(i);

                    String maVe = Dao_VeTau.generateMaVe(daoVe.getNextMaVeSequence());
                    ve.setMaVe(maVe);
                    ve.setMaKH(maKH);
                    ve.setTinhTrangVe("Đã bán");
                    ve.setMaHD(maHD);

                    String cccdVe = txtCCCD.getText().trim();
                    if (cccdVe.isEmpty()) {
                        cccdVe = "000000000000";
                    }
                    ve.setSoCCCD(cccdVe);

                    String loaiKH = (String) tableModel.getValueAt(i, 2);
                    String maLoaiVe;

                    if ("Trẻ em".equalsIgnoreCase(loaiKH)) {
                        maLoaiVe = "LV02";
                    } else if ("Sinh viên".equalsIgnoreCase(loaiKH)) {
                        maLoaiVe = "LV03";
                    } else if ("Người cao tuổi".equalsIgnoreCase(loaiKH)) {
                        maLoaiVe = "LV04";
                    } else if ("Người khuyết tật".equalsIgnoreCase(loaiKH)) {
                        maLoaiVe = "LV05";
                    } else {
                        maLoaiVe = "LV01";
                    }
                    ve.setMaLoaiVe(maLoaiVe);

                    String tenHanhKhach = (String) tableModel.getValueAt(i, 1);
                    if (tenHanhKhach == null || tenHanhKhach.trim().isEmpty()) {
                        String tenNguoiTT = txtHoTen.getText().trim();
                        ve.setTenHanhKhach(tenNguoiTT.isEmpty() ? "Khách lẻ" : tenNguoiTT);
                    } else {
                        ve.setTenHanhKhach(tenHanhKhach.trim());
                    }

                    double gGia = Double.parseDouble(
                            tableModel.getValueAt(i, 6).toString().replaceAll("[^0-9]", "")
                    );
                    double sGia = Double.parseDouble(
                            tableModel.getValueAt(i, 7).toString().replaceAll("[^0-9]", "")
                    );

                    ve.setGiaVe(new BigDecimal(sGia));
                    ve.setGiaGiam(new BigDecimal(gGia - sGia));

                    boolean okVe = daoVe.insertSimple(ve);
                    if (!okVe) {
                        JOptionPane.showMessageDialog(this,
                                "Không thể lưu vé " + ve.getMaVe() + ". Thanh toán bị hủy.",
                                "Lỗi",
                                JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    ChiTietHoaDon ct = new ChiTietHoaDon(
                            maHD,
                            ve.getMaVe(),
                            new BigDecimal(sGia),
                            1
                    );
                    boolean okCT = daoCTHD.addChiTietHoaDon(ct);
                    if (!okCT) {
                        JOptionPane.showMessageDialog(this,
                                "Không thể lưu chi tiết hóa đơn cho vé " + ve.getMaVe(),
                                "Lỗi",
                                JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    daoChoNgoi.updateTrangThaiCho(ve.getMaSoCho(), "Đã bán");

                    // In vé
                    List<VeTau> dsVeIn = new ArrayList<>(danhSachVeTam);
                    Panel_QuanLyInVeTau.showTickets(dsVeIn);
                }

                JOptionPane.showMessageDialog(this,
                        "Thanh toán thành công!\nMã HĐ: " + maHD,
                        "Thành công",
                        JOptionPane.INFORMATION_MESSAGE);

                danhSachVeTam.clear();
                tableModel.setRowCount(0);
                txtTienKhachDua.setText("");
                txtTienDu.setText("0đ");
                txtKhachPhaiTra.setText("0đ");
                txtTienGiam.setText("0đ");

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this,
                        "Lỗi: " + ex.getMessage(),
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        // ====== THÊM CÁC THÀNH PHẦN VÀO PANEL ======
        panel.add(Box.createVerticalStrut(8));
        panel.add(p1);
        panel.add(p2);
        panel.add(p3);
        panel.add(p4);
        panel.add(p5);              // Tiền khách đưa
        panel.add(quickMoneyPanel); // 6 nút gợi ý 2x3
        panel.add(p6);              // Tiền dư
        panel.add(Box.createVerticalStrut(10));
        panel.add(buttonRow);
        panel.add(Box.createVerticalGlue());

        return panel;
    }



 // ================== LƯU TẠM TRONG BỘ NHỚ ==================

    /**
     * Hóa đơn tạm lưu trong bộ nhớ (RAM)
     */
 // ================== LƯU TẠM TRONG BỘ NHỚ ==================

    /**
     * Map lưu các hóa đơn tạm trong RAM, key = CCCD khách
     */
    private static java.util.Map<String, DraftHoaDon> hoaDonTamMap = new java.util.HashMap<>();


    /**
     * Class lưu thông tin 1 vé tạm
     */
    private static class VeTamDraft {
        String maChoNgoi;
        String maLichTrinh;
        boolean khuHoi;

        String hanhTrinh;    // cột 0
        String thongTinGhe;  // cột 4 (HTML ghế)

        String tenHanhKhach; // cột 1
        String loaiKhachHang;// cột 2
        String khuyenMai;    // cột 3

        double giaGoc;       // cột 6
        double giaSauGiam;   // cột 7
        double thue;         // cột 5
    }


    /**
     * Class lưu thông tin 1 hóa đơn tạm
     */
    private static class DraftHoaDon {
        String maHoaDon;
        String ngayTao;

        String tenNguoiTT;
        String cccd;
        String sdt;     // ✅ NEW
        String email;

        double tongTien;
        double giamGia;

        java.util.List<VeTamDraft> danhSachVe = new java.util.ArrayList<>();
        java.util.List<VeTau> danhSachVeGoc = new java.util.ArrayList<>(); // giữ luôn VeTau gốc
    }

 // ✅ XÓA TOÀN BỘ HÓA ĐƠN LƯU TẠM TRONG RAM (MAP)
    public static void clearAllHoaDonTam() {
        try {
            if (hoaDonTamMap != null) {
                int n = hoaDonTamMap.size();
                hoaDonTamMap.clear();
                System.out.println("🧹 Đã xóa " + n + " hóa đơn lưu tạm (hoaDonTamMap) trong RAM.");
            } else {
                System.out.println("ℹ hoaDonTamMap=null (không có gì để xóa).");
            }
        } catch (Exception ex) {
            System.out.println("⚠️ Lỗi khi clearAllHoaDonTam(): " + ex.getMessage());
        }
    }

    
    /**
     * Chuyển chuỗi tiền dạng "120.000đ" → 120000.0
     */
    private double parseMoney(Object value) {
        if (value == null) return 0;
        String s = value.toString().replaceAll("[^0-9]", "");
        if (s.isEmpty()) return 0;
        return Double.parseDouble(s);
    }
    /**
     * ============================================
     *  ⭐ LƯU TẠM HÓA ĐƠN TRONG BỘ NHỚ (KHÔNG LƯU DB)
     *  - Không xóa vé
     *  - Không giải phóng ghế
     *  - Chỉ gom mọi thứ vào biến hoaDonTam
     * ============================================
     */
    /**
     * ============================================
     *  ⭐ LƯU TẠM HÓA ĐƠN TRONG BỘ NHỚ THEO CCCD
     *  - Không lưu DB
     *  - Không giải phóng ghế
     *  - Dùng Map<CCCD, DraftHoaDon>
     * ============================================
     */
    /**
     * ============================================
     *  ⭐ LƯU TẠM HÓA ĐƠN TRONG BỘ NHỚ THEO CCCD
     *  - Không lưu DB
     *  - Không giải phóng ghế
     *  - Dùng Map<CCCD, DraftHoaDon>
     *  - ĐẶC BIỆT: set trạng thái ghế → "Đang giữ"
     * ============================================
     */
    private void luuTamHoaDon() {
        try {
            // 1) Kiểm tra có vé không
            if (danhSachVeTam == null || danhSachVeTam.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Không có vé nào để lưu tạm!",
                        "Thông báo",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            // 2) Lấy dữ liệu người thanh toán
            String cccd  = txtCCCD.getText().trim();
            String hoTen = txtHoTen.getText().trim();
            String sdt   = txtSDT.getText().trim();
            String email = txtEmail.getText().trim();

            // 3) Validate người thanh toán (KHÔNG TÁCH HÀM)
            if (cccd.isEmpty() && hoTen.isEmpty() && sdt.isEmpty() && email.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Vui lòng nhập thông tin người thanh toán trước khi lưu tạm!",
                        "Thiếu thông tin",
                        JOptionPane.WARNING_MESSAGE
                );
                txtCCCD.requestFocus();
                return;
            }

            if (cccd.isEmpty()) {
                JOptionPane.showMessageDialog(this, "CCCD không được để trống!", "Sai dữ liệu", JOptionPane.WARNING_MESSAGE);
                txtCCCD.requestFocus();
                return;
            }
            if (!cccd.matches("\\d{12}")) {
                JOptionPane.showMessageDialog(this, "CCCD phải đúng 12 chữ số (0-9)!", "Sai dữ liệu", JOptionPane.WARNING_MESSAGE);
                txtCCCD.requestFocus();
                return;
            }

            if (hoTen.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Họ tên không được để trống!", "Sai dữ liệu", JOptionPane.WARNING_MESSAGE);
                txtHoTen.requestFocus();
                return;
            }
            if (!hoTen.matches("[\\p{L} \\-]+")) {
                JOptionPane.showMessageDialog(this, "Họ tên chỉ gồm chữ cái, khoảng trắng và dấu '-'!", "Sai dữ liệu", JOptionPane.WARNING_MESSAGE);
                txtHoTen.requestFocus();
                return;
            }

            if (sdt.isEmpty()) {
                JOptionPane.showMessageDialog(this, "SĐT không được để trống!", "Sai dữ liệu", JOptionPane.WARNING_MESSAGE);
                txtSDT.requestFocus();
                return;
            }
            if (!sdt.matches("\\d{10}")) {
                JOptionPane.showMessageDialog(this, "SĐT phải đúng 10 chữ số (0-9)!", "Sai dữ liệu", JOptionPane.WARNING_MESSAGE);
                txtSDT.requestFocus();
                return;
            }

            if (!email.isEmpty()) {
                String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
                if (!email.matches(emailRegex)) {
                    JOptionPane.showMessageDialog(this, "Email không hợp lệ (VD: abc@gmail.com)!", "Sai dữ liệu", JOptionPane.WARNING_MESSAGE);
                    txtEmail.requestFocus();
                    return;
                }
            }

            // 4) Tạo Draft hóa đơn
            DraftHoaDon draft = new DraftHoaDon();
            draft.maHoaDon   = txtMaHoaDon.getText().trim();
            draft.ngayTao    = txtNgayTao.getText().trim();
            draft.tenNguoiTT = hoTen;
            draft.cccd       = cccd;
            draft.sdt        = sdt;
            draft.email      = email;

            draft.tongTien   = parseMoney(txtKhachPhaiTra.getText());
            draft.giamGia    = parseMoney(txtTienGiam.getText());
            draft.danhSachVe.clear();
            draft.danhSachVeGoc.clear();

            // 5) Gom vé từ bảng + danhSachVeTam + PRINT LOG
            System.out.println("\n══════════════ LƯU TẠM HÓA ĐƠN ══════════════");
            System.out.println("🧾 Mã HĐ       : " + draft.maHoaDon);
            System.out.println("📅 Ngày tạo    : " + draft.ngayTao);
            System.out.println("👤 Người TT    : " + draft.tenNguoiTT);
            System.out.println("🆔 CCCD        : " + draft.cccd);
            System.out.println("📱 SĐT         : " + draft.sdt);
            System.out.println("📧 Email       : " + draft.email);
            System.out.println("💰 Tổng tiền   : " + draft.tongTien);
            System.out.println("🔻 Giảm giá    : " + draft.giamGia);
            System.out.println("────────────────────────────────────────────");

            for (int i = 0; i < tableModel.getRowCount(); i++) {
                VeTamDraft v = new VeTamDraft();

                if (i < danhSachVeTam.size()) {
                    VeTau ve = danhSachVeTam.get(i);
                    v.maChoNgoi   = ve.getMaSoCho();
                    v.maLichTrinh = ve.getMaLichTrinh();
                    try { v.khuHoi = ve.isKhuHoi(); } catch (Exception ex) { v.khuHoi = false; }
                    draft.danhSachVeGoc.add(ve);
                }

                Object hanhTrinhObj   = tableModel.getValueAt(i, 0);
                Object tenHKObj       = tableModel.getValueAt(i, 1);
                Object loaiKHObj      = tableModel.getValueAt(i, 2);
                Object kmObj          = tableModel.getValueAt(i, 3);
                Object thongTinGheObj = tableModel.getValueAt(i, 4);
                Object thueObj        = tableModel.getValueAt(i, 5);
                Object giaGocObj      = tableModel.getValueAt(i, 6);
                Object giaSauObj      = tableModel.getValueAt(i, 7);

                v.hanhTrinh     = hanhTrinhObj   != null ? hanhTrinhObj.toString() : "";
                v.tenHanhKhach  = tenHKObj       != null ? tenHKObj.toString().trim() : "";
                v.loaiKhachHang = loaiKHObj      != null ? loaiKHObj.toString().trim() : "";
                v.khuyenMai     = kmObj          != null ? kmObj.toString().trim() : "";
                v.thongTinGhe   = thongTinGheObj != null ? thongTinGheObj.toString() : "";
                v.thue          = thueObj        != null ? parseMoney(thueObj) : 0;
                v.giaGoc        = giaGocObj      != null ? parseMoney(giaGocObj) : 0;
                v.giaSauGiam    = giaSauObj      != null ? parseMoney(giaSauObj) : 0;

                draft.danhSachVe.add(v);

                System.out.println("🎟 Vé #" + (i + 1));
                System.out.println("   Hành trình  : " + v.hanhTrinh);
                System.out.println("   Hành khách  : " + v.tenHanhKhach);
                System.out.println("   Loại KH     : " + v.loaiKhachHang);
                System.out.println("   Khuyến mãi  : " + v.khuyenMai);
                System.out.println("   Ghế         : " + v.maChoNgoi);
                System.out.println("   Thuế        : " + v.thue);
                System.out.println("   Giá gốc     : " + v.giaGoc);
                System.out.println("   Giá sau KM  : " + v.giaSauGiam);
                System.out.println("   Khứ hồi     : " + v.khuHoi);
                System.out.println("────────────────────────────────────────────");
            }

            // 6) ✅ FIX: Giữ ghế THEO ĐÚNG MÃ LỊCH TRÌNH (KHÔNG update ChoNgoi theo maChoNgoi nữa)
            Dao_VeTau daoVe = new Dao_VeTau();
            for (int i = 0; i < danhSachVeTam.size(); i++) {
                VeTau ve = danhSachVeTam.get(i);

                // Đồng bộ lại các field tối thiểu để upsert giữ ghế chuẩn theo lịch trình
                if (ve.getSoCCCD() == null || ve.getSoCCCD().trim().isEmpty()) {
                    ve.setSoCCCD(cccd);
                }
                if (ve.getTenHanhKhach() == null || ve.getTenHanhKhach().trim().isEmpty()) {
                    // lấy tên ở bảng nếu có, fallback tên người thanh toán
                    String tenHK = "";
                    if (i < tableModel.getRowCount() && tableModel.getValueAt(i, 1) != null) {
                        tenHK = tableModel.getValueAt(i, 1).toString().trim();
                    }
                    ve.setTenHanhKhach(!tenHK.isEmpty() ? tenHK : hoTen);
                }
                // Giá/giảm (nếu VeTau đang trống) thì lấy từ bảng
                if (ve.getGiaVe() == null) {
                    double giaSau = 0;
                    if (i < tableModel.getRowCount()) {
                        giaSau = parseMoney(tableModel.getValueAt(i, 7));
                    }
                    ve.setGiaVe(new java.math.BigDecimal(giaSau));
                }
                if (ve.getGiaGiam() == null) {
                    double goc = 0, sau = 0;
                    if (i < tableModel.getRowCount()) {
                        goc = parseMoney(tableModel.getValueAt(i, 6));
                        sau = parseMoney(tableModel.getValueAt(i, 7));
                    }
                    ve.setGiaGiam(new java.math.BigDecimal(Math.max(0, goc - sau)));
                }

                boolean okHold = daoVe.upsertHoldSeat(ve); // giữ theo (MaLichTrinh, MaSoCho)
                System.out.println("🪑 HOLD ghế (theo lịch trình) " + ve.getMaLichTrinh() + " - " + ve.getMaSoCho() + " => " + okHold);
            }

            // 7) Lưu vào Map theo CCCD
            hoaDonTamMap.put(cccd, draft);

            System.out.println("✅ LƯU TẠM HOÀN TẤT | Tổng vé: " + draft.danhSachVe.size());
            System.out.println("════════════════════════════════════════════\n");

            JOptionPane.showMessageDialog(
                    this,
                    "Đã lưu tạm hóa đơn cho khách CCCD: " + cccd
                            + "\nSố vé: " + draft.danhSachVe.size(),
                    "Lưu tạm thành công",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi khi lưu tạm hóa đơn: " + ex.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
        }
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

        KhachHang kh = daoKhachHang.getByCCCD(cccd);
        
        if (kh != null) {
            txtHoTen.setText(kh.getTenKH() != null ? kh.getTenKH() : "");
            txtSDT.setText(kh.getSdt() != null ? kh.getSdt() : "");     // ✅ NEW
            txtEmail.setText(kh.getEmail() != null ? kh.getEmail() : "");

            if (tableModel.getRowCount() > 0) {
                tableModel.setValueAt(kh.getTenKH(), 0, 1);
            }

            JOptionPane.showMessageDialog(this,
                "✅ Tìm thấy khách hàng: " + kh.getTenKH(),
                "Thông báo",
                JOptionPane.INFORMATION_MESSAGE);
        }
 else {
            JOptionPane.showMessageDialog(this, 
                "Không tìm thấy khách hàng với CCCD: " + cccd, 
                "Thông báo", 
                JOptionPane.WARNING_MESSAGE);
            txtHoTen.setText("");
            txtEmail.setText("");
        }

        // 🔁 SAU KHI XỬ LÝ KHÁCH → THỬ KHÔI PHỤC HÓA ĐƠN TẠM (NẾU CÓ)
        khoiPhucHoaDonTamTheoCCCD(cccd);
    }


    private void themHanhKhachVaoBang() {
        // ✅ Không mở form Panel_ThemHanhKhach nữa
        // ✅ Chỉ lưu dữ liệu hành khách ngay tại các ô nhập của Panel_ThanhToan
        LuuDuLieuHanhKhachThanhToan();

        // (Tuỳ chọn) Nếu muốn tự gán tên hành khách vào dòng đầu tiên trong bảng vé:
        String hoTen = txtHoTen.getText().trim();
        if (tableModel != null && tableModel.getRowCount() > 0 && !hoTen.isEmpty()) {
            tableModel.setValueAt(hoTen, 0, 1); // cột "Tên Hành Khách"
        }
    }

    /**
     * Khôi phục hóa đơn tạm theo CCCD (nếu có)
     */
    private void khoiPhucHoaDonTamTheoCCCD(String cccd) {
        DraftHoaDon draft = hoaDonTamMap.get(cccd);
        if (draft == null) {
            System.out.println("⚠ Không có hóa đơn tạm cho CCCD: " + cccd);
            return;
        }

        int opt = JOptionPane.showConfirmDialog(
                this,
                "Khách hàng CCCD " + cccd + " đang có hóa đơn lưu tạm.\n" +
                "Bạn có muốn khôi phục để tiếp tục thanh toán không?",
                "Khôi phục hóa đơn tạm",
                JOptionPane.YES_NO_OPTION
        );

        if (opt != JOptionPane.YES_OPTION) return;

        // ====== ĐỔ LẠI THÔNG TIN HÓA ĐƠN ======
        txtMaHoaDon.setText(draft.maHoaDon != null ? draft.maHoaDon : "");
        txtNgayTao.setText(draft.ngayTao != null ? draft.ngayTao : "");
        txtHoTen.setText(draft.tenNguoiTT != null ? draft.tenNguoiTT : "");
        txtCCCD.setText(draft.cccd != null ? draft.cccd : "");
        txtSDT.setText(draft.sdt != null ? draft.sdt : "");          // ✅ NEW
        txtEmail.setText(draft.email != null ? draft.email : "");

        txtTienGiam.setText(currencyFormat.format(draft.giamGia) + "đ");
        txtKhachPhaiTra.setText(currencyFormat.format(draft.tongTien) + "đ");

        // ====== ĐỔ LẠI DANH SÁCH VÉ ======
        tableModel.setRowCount(0);
        danhSachVeTam.clear();

        if (draft.danhSachVeGoc != null) {
            danhSachVeTam.addAll(draft.danhSachVeGoc);
        }

        for (VeTamDraft v : draft.danhSachVe) {
            tableModel.addRow(new Object[] {
                    v.hanhTrinh,
                    v.tenHanhKhach,
                    v.loaiKhachHang,
                    v.khuyenMai,
                    v.thongTinGhe,
                    currencyFormat.format(v.thue),
                    currencyFormat.format(v.giaGoc),
                    currencyFormat.format(v.giaSauGiam)
            });
        }

        tinhTongTien();

        JOptionPane.showMessageDialog(
                this,
                "Đã khôi phục hóa đơn tạm cho CCCD: " + cccd,
                "Thành công",
                JOptionPane.INFORMATION_MESSAGE
        );
    }



    private void tinhTienThua() {
        try {
            String dua = txtTienKhachDua.getText().replaceAll("[^0-9]", "");
            String tra = txtKhachPhaiTra.getText().replaceAll("[^0-9]", "");

            if (!dua.isEmpty() && !tra.isEmpty()) {
                long soDua = Long.parseLong(dua);
                long soTra = Long.parseLong(tra);
                long thua = soDua - soTra;

                if (thua >= 0) {
                    txtTienDu.setText(currencyFormat.format(thua) + "đ");
                } else {
                    // đang gõ mà chưa đủ tiền thì để trống / 0đ để khỏi gây hiểu lầm
                    txtTienDu.setText("0đ");
                }
            } else {
                txtTienDu.setText("0đ");
            }
        } catch (Exception ignored) {
            txtTienDu.setText("0đ");
        }
    }


    /**
     * ✅ LOAD DATA TỪ BÁN VÉ - ÁP DỤNG CÔNG THỨC TÍNH GIÁ
     */
    /**
     * ✅ LOAD DATA TỪ BÁN VÉ - ÁP DỤNG CÔNG THỨC TÍNH GIÁ
     * ✅ FIX: làm tròn tiền VND, tránh sinh số lẻ kiểu 164.999,999 -> hiển thị thành 164.999.999đ
     */
    private void loadDataFromBanVe() {
        if (danhSachVeTam == null || danhSachVeTam.isEmpty()) {
            return;
        }

        tableModel.setRowCount(0);

        for (VeTau ve : danhSachVeTam) {
            String hanhTrinh = "";
            try {
                LichTrinh lt = daoLichTrinh.getById(ve.getMaLichTrinh());
                if (lt != null) {
                    entity.ChuyenTau ct = daoChuyenTau.getByMa(lt.getMaChuyenTau());
                    if (ct != null) {

                        // ✅ CHỈ SỬA HIỂN THỊ: lấy Tên ga thay cho Mã ga
                        String tenGaDi  = daoGaTau.getTenGaByMa(ct.getGaDi());
                        String tenGaDen = daoGaTau.getTenGaByMa(ct.getGaDen());

                        // fallback an toàn nếu null
                        if (tenGaDi == null || tenGaDi.trim().isEmpty()) tenGaDi = ct.getGaDi();
                        if (tenGaDen == null || tenGaDen.trim().isEmpty()) tenGaDen = ct.getGaDen();

                        // ✅ Format: "Ga Sài Gòn → Ga Hà Nội (Lượt đi)"  (không kèm mã lịch trình nữa)
                        hanhTrinh = tenGaDi + " → " + tenGaDen
                                + (ve.isKhuHoi() ? " (Lượt về)" : " (Lượt đi)");
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }

            String maCho = ve.getMaSoCho();
            String soGhe = "?";
            String soToa = "?";
            if (maCho != null) {
                Matcher mGhe = Pattern.compile("(\\d+)$").matcher(maCho);
                if (mGhe.find()) soGhe = mGhe.group(1);

                Matcher mToa = Pattern.compile("^[^-]+-(\\d+)-").matcher(maCho);
                if (mToa.find()) soToa = mToa.group(1);
            }

            long giaChoGoc = 0L;
            try { giaChoGoc = Math.round(ve.getGiaVe().doubleValue()); } catch (Exception ignore) {}

            long giaVe = Math.round(tinhGiaVe(ve.getMaLichTrinh(), maCho, (double) giaChoGoc));
            long thue = Math.round(giaVe * 0.10);
            long thanhTien = giaVe + thue;

            String infoGhe = "<html><center>"
                    + "<b>" + (maCho != null ? maCho : "Mã ghế?") + "</b><br>"
                    + "Ghế <b>" + soGhe + "</b> - Toa <b>" + soToa + "</b><br>"
                    + currencyFormat.format(giaChoGoc) + "đ (gốc)"
                    + "</center></html>";

            String defaultLoaiKH = "Người lớn";

            // ✅ THÊM CỘT TIỀN GIẢM (tạm thời = 0, sẽ được applyKhuyenMai. tính lại)
            tableModel.addRow(new Object[]{
                    hanhTrinh,
                    "",
                    defaultLoaiKH,
                    "Không khuyến mãi",
                    infoGhe,
                    currencyFormat.format(thue),
                    currencyFormat.format(thanhTien),
                    currencyFormat.format(thanhTien),
                    currencyFormat.format(0) // ✅ tiền giảm
            });

            int rowIndex = tableModel.getRowCount() - 1;
            applyKhuyenMaiTheoLoaiKhachHang(rowIndex);
        }

        tinhTongTien();
    }

    private void loadSampleData() {
        tableModel.addRow(new Object[]{
            "Sài Gòn to Hà Nội - SE1", "", "Người lớn", "Không",
            "<html><center>Ghế <b>12</b> - Toa <b>2</b><br>200.000đ</center></html>",
            "20.000", "220.000", "220.000"
        });
        tinhTongTien();
    }

    private void tinhTongTien() {
        double tongGiam = 0;
        double tongPhaiTra = 0;

        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String giaVeStr = tableModel.getValueAt(i, 6).toString().replaceAll("[^0-9]", "");
            String giaSauGiamStr = tableModel.getValueAt(i, 7).toString().replaceAll("[^0-9]", "");

            if (!giaVeStr.isEmpty() && !giaSauGiamStr.isEmpty()) {
                double giaVe = Double.parseDouble(giaVeStr);
                double giaSauGiam = Double.parseDouble(giaSauGiamStr);

                double giamGia = giaVe - giaSauGiam;
                if (giamGia < 0) giamGia = 0;

                // ✅ đảm bảo cột "Tiền giảm" luôn đúng
                tableModel.setValueAt(currencyFormat.format(giamGia), i, 8);

                tongGiam += giamGia;
                tongPhaiTra += giaSauGiam;
            }
        }

        txtTienGiam.setText(currencyFormat.format(tongGiam) + "đ");
        txtKhachPhaiTra.setText(currencyFormat.format(tongPhaiTra) + "đ");

        updateQuickMoneyButtons(tongPhaiTra);
        tinhTienThua();
    }

    
 // ✅ Lấy % khuyến mãi theo LoaiKM (khớp tên: "Trẻ em", "Sinh viên", ...)
 // ✅ LẤY KHUYẾN MÃI THEO LoaiKM (Người lớn, Trẻ em, Sinh viên...)
    private KhuyenMai getKhuyenMaiByLoaiKM(String loaiKM) {
        try {
            if (loaiKM == null || loaiKM.trim().isEmpty()) return null;

            Dao_KhuyenMai daoKM = new Dao_KhuyenMai();

            // ⚠️ đổi đúng tên hàm DAO bạn đang có
            List<KhuyenMai> ds = daoKM.getKhuyenMaiConHieuLuc();

            if (ds == null) return null;

            for (KhuyenMai km : ds) {
                if (km.getLoaiKM() != null &&
                    km.getLoaiKM().trim().equalsIgnoreCase(loaiKM.trim())) {
                    return km;
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }


 // ✅ Lấy mô tả KM theo LoaiKM (đọc bảng KhuyenMai)
    private String getMoTaKMByLoaiKM(String loaiKM) {
        try {
            if (loaiKM == null || loaiKM.trim().isEmpty()) return "Không khuyến mãi";

            Dao_KhuyenMai daoKM = new Dao_KhuyenMai();
            List<KhuyenMai> ds = daoKM.getKhuyenMaiConHieuLuc();

            if (ds != null) {
                for (KhuyenMai km : ds) {
                    String loai = km.getLoaiKM();
                    if (loai != null && loai.trim().equalsIgnoreCase(loaiKM.trim())) {
                        String moTa = km.getMoTa();
                        return (moTa != null && !moTa.trim().isEmpty()) ? moTa : "Ưu đãi " + loaiKM;
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return "Không khuyến mãi";
    }
 // ✅ Ép kiểu an toàn: BigDecimal / Double / Number
    private double toDoubleMucKM(Object v) {
        if (v == null) return 0.0;
        if (v instanceof BigDecimal) return ((BigDecimal) v).doubleValue();
        if (v instanceof Number) return ((Number) v).doubleValue();
        try {
            return Double.parseDouble(v.toString());
        } catch (Exception ex) {
            return 0.0;
        }
    }

    // ✅ ÁP KHUYẾN MÃI THEO LOẠI KHÁCH HÀNG (KHÔNG CHO CHỌN KM)
 // ✅ ÁP KHUYẾN MÃI THEO LOẠI KHÁCH HÀNG
    private void applyKhuyenMaiTheoLoaiKhachHang(int row) {
        try {
            if (row < 0 || row >= tableModel.getRowCount()) return;

            String loaiKH = String.valueOf(tableModel.getValueAt(row, 2)).trim();

            KhuyenMai km = getKhuyenMaiByLoaiKM(loaiKH);

            double mucKM = 0.0;
            String moTaKM = "Không khuyến mãi";

            if (km != null) {
                mucKM = (double) km.getMucKM();
                String moTa = km.getMoTa();
                if (moTa != null && !moTa.trim().isEmpty()) moTaKM = moTa.trim();
            }

            // ✅ Giá trước giảm = cột 6
            String giaStr = String.valueOf(tableModel.getValueAt(row, 6)).replaceAll("[^0-9]", "");
            if (giaStr.isEmpty()) return;

            double giaTruocGiam = Double.parseDouble(giaStr);

            // ✅ tính giá sau giảm
            double giaSauGiam = giaTruocGiam * (1 - mucKM);
            if (giaSauGiam < 0) giaSauGiam = 0;

            // ✅ tiền giảm
            double tienGiam = giaTruocGiam - giaSauGiam;
            if (tienGiam < 0) tienGiam = 0;

            // set mô tả KM + giá sau giảm + tiền giảm
            tableModel.setValueAt(moTaKM, row, 3);
            tableModel.setValueAt(currencyFormat.format(giaSauGiam), row, 7);
            tableModel.setValueAt(currencyFormat.format(tienGiam), row, 8); // ✅ NEW

            tinhTongTien();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }




    
    private void updateQuickMoneyButtons(double tongPhaiTra) {
        if (quickMoneyButtons[0] == null) return;  // panel hóa đơn chưa khởi tạo

        long due = Math.round(tongPhaiTra);
        if (due <= 0) {
            for (int i = 0; i < 6; i++) {
                quickMoneyValues[i] = 0;
                quickMoneyButtons[i].setText("--");
                quickMoneyButtons[i].setEnabled(false);
            }
            return;
        }

        long dueRounded = (due / 1000) * 1000;  // làm tròn xuống 1.000

        // Dùng LinkedHashSet để giữ thứ tự + loại trùng
        java.util.LinkedHashSet<Long> values = new java.util.LinkedHashSet<>();

        // +2k, +3k
        long cand1 = dueRounded + 2000;
        long cand2 = dueRounded + 3000;

        // trung gian 5k ở giữa khoảng chục nghìn
        long floor10 = (dueRounded / 10000) * 10000;
        long cand3 = floor10 + 5000;  // ví dụ: 130k -> 135k

        // làm tròn lên chục nghìn tiếp theo
        long cand4 = ((dueRounded + 9999) / 10000) * 10000; // ví dụ: 132k -> 140k

        // cao hơn nữa
        long cand5 = cand4 + 10000;
        long cand6 = cand4 + 20000;
        long cand7 = cand4 + 50000;

        long[] cands = {cand1, cand2, cand3, cand4, cand5, cand6, cand7};

        for (long v : cands) {
            if (v > dueRounded) {   // luôn > tiền phải trả
                values.add(v);
            }
            if (values.size() == 6) break;
        }

        int idx = 0;
        for (Long val : values) {
            quickMoneyValues[idx] = val;
            quickMoneyButtons[idx].setText(currencyFormat.format(val) + "đ");
            quickMoneyButtons[idx].setEnabled(true);
            idx++;
        }

        // Nếu chưa đủ 6 giá trị thì disable các nút còn lại
        for (; idx < 6; idx++) {
            quickMoneyValues[idx] = 0;
            quickMoneyButtons[idx].setText("--");
            quickMoneyButtons[idx].setEnabled(false);
        }
    }



    private double tinhGiaSauGiam(double giaGoc, String khuyenMai) {
        if (khuyenMai == null || khuyenMai.trim().isEmpty() || khuyenMai.equals("Không")) {
            return giaGoc;
        }
        
        try {
            String regex = "\\((\\d+)%\\)";
            java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(regex);
            java.util.regex.Matcher matcher = pattern.matcher(khuyenMai);
            
            if (matcher.find()) {
                int percent = Integer.parseInt(matcher.group(1));
                double mucGiam = percent / 100.0;
                double giaSauGiam = giaGoc * (1 - mucGiam);
                
                System.out.println("✅ Tính giá sau giảm: " + giaGoc + " - " + percent + "% = " + giaSauGiam);
                return giaSauGiam;
            }
        } catch (Exception e) {
            System.err.println("❌ Lỗi khi tính giá sau giảm: " + e.getMessage());
        }
        
        return giaGoc;
    }

    private class ComboBoxCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            JPanel panel = new JPanel(new BorderLayout());
            panel.setBackground(isSelected ? new Color(173, 216, 230) : Color.WHITE);
            panel.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));

            JLabel label = new JLabel(value != null ? value.toString() : "");
            label.setFont(new Font("Arial", Font.PLAIN, 12));
            label.setForeground(Color.BLACK);
            panel.add(label, BorderLayout.CENTER);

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

            try {
                Dao_LoaiVe daoLoaiVe = new Dao_LoaiVe();
                List<LoaiVe> dsLoaiVe = daoLoaiVe.getAllLoaiVe();
                for (LoaiVe lv : dsLoaiVe) {
                    combo.addItem(lv.getTenLoaiVe());
                }
            } catch (Exception e) {
                e.printStackTrace();
                combo.addItem("Người lớn");
            }

            combo.addActionListener(e -> SwingUtilities.invokeLater(Panel_QuanLyThanhToan.this::tinhTongTien));
        }
    }

    private class KhuyenMaiCellEditor extends DefaultCellEditor {

        private List<KhuyenMai> dsKM;

        public KhuyenMaiCellEditor() {
            super(new JComboBox<>());
            JComboBox<String> combo = (JComboBox<String>) getComponent();
            combo.setFont(new Font("Arial", Font.PLAIN, 12));

            try {
                Dao_KhuyenMai daoKM = new Dao_KhuyenMai();
                dsKM = daoKM.getKhuyenMaiConHieuLuc();

                int indexMax = -1;
                double maxMucKM = -1;

                for (int i = 0; i < dsKM.size(); i++) {
                    KhuyenMai km = dsKM.get(i);
                    combo.addItem(km.getMoTa());

                    if (km.getMucKM() > maxMucKM) {
                        maxMucKM = km.getMucKM();
                        indexMax = i;
                    }
                }

                // 🔴 Đề xuất sẵn mức KM cao nhất trong combo
                if (indexMax >= 0) {
                    combo.setSelectedIndex(indexMax);
                }

            } catch (Exception e) {
                e.printStackTrace();
                dsKM = new ArrayList<>();
                combo.addItem("Không khuyến mãi");
            }

            combo.addActionListener(e -> SwingUtilities.invokeLater(() -> {
                int rowTable = ticketInfoTable.getSelectedRow();
                int indexKM = combo.getSelectedIndex();

                if (rowTable >= 0 && indexKM >= 0 && indexKM < dsKM.size()) {

                    String giaVeStr = tableModel.getValueAt(rowTable, 6)
                            .toString()
                            .replaceAll("[^0-9]", "");

                    if (giaVeStr.isEmpty()) return;

                    double giaVe = Double.parseDouble(giaVeStr);
                    double mucKM = dsKM.get(indexKM).getMucKM();
                    double giaSauGiam = giaVe * (1 - mucKM);

                    System.out.println("✅ KM: " + dsKM.get(indexKM).getMoTa()
                            + " | Mức: " + mucKM
                            + " → Giá sau giảm: " + giaSauGiam);

                    tableModel.setValueAt(currencyFormat.format(giaSauGiam), rowTable, 7);
                    tinhTongTien();
                }
            }));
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