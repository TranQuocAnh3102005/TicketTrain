/**
 * @author Nguyễn Nam Trung Nguyên
 * ✅ Fixed: Lưu đầy đủ thông tin ghế vào bộ nhớ tạm
 */
package panel_employee;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.toedter.calendar.JDateChooser;

import connect_database.DatabaseConnection;
import dao.*;
import entity.*;
import panel_menu.Panel_MainForm;

public class Panel_QuanLyBanVe extends javax.swing.JPanel {

    // ✅ CLASS LƯU THÔNG TIN GHẾ ĐẦY ĐỦ
    public static class GheBoNhoTam {
        private String maChoNgoi;
        private String maToa;
        private String maTau;
        private String maLichTrinh;
        private int soGhe;
        private int soToa;
        private String loaiToa;
        private double giaVe;
        private boolean isLuotDi; // true = lượt đi, false = lượt về
        private String tenGaDi;
        private String tenGaDen;
        
       

        public GheBoNhoTam(String maChoNgoi, String maToa, String maTau, String maLichTrinh,
                          int soGhe, int soToa, String loaiToa, double giaVe, 
                          boolean isLuotDi, String tenGaDi, String tenGaDen) {
            this.maChoNgoi = maChoNgoi;
            this.maToa = maToa;
            this.maTau = maTau;
            this.maLichTrinh = maLichTrinh;
            this.soGhe = soGhe;
            this.soToa = soToa;
            this.loaiToa = loaiToa;
            this.giaVe = giaVe;
            this.isLuotDi = isLuotDi;
            this.tenGaDi = tenGaDi;
            this.tenGaDen = tenGaDen;
        }
        
        // Getters
        public String getMaChoNgoi() { return maChoNgoi; }
        public String getMaToa() { return maToa; }
        public String getMaTau() { return maTau; }
        public String getMaLichTrinh() { return maLichTrinh; }
        public int getSoGhe() { return soGhe; }
        public int getSoToa() { return soToa; }
        public String getLoaiToa() { return loaiToa; }
        public double getGiaVe() { return giaVe; }
        public boolean isLuotDi() { return isLuotDi; }
        public String getTenGaDi() { return tenGaDi; }
        public String getTenGaDen() { return tenGaDen; }
        
        @Override
        public String toString() {
            return String.format("[%s] Ghế %d - Toa %d (%s) - Tàu %s - %s→%s - Giá: %.0f - %s",
                maChoNgoi, soGhe, soToa, loaiToa, maTau, tenGaDi, tenGaDen, giaVe,
                isLuotDi ? "LƯỢT ĐI" : "LƯỢT VỀ");
        }
    }

    private ItemListener quickGaListener;

    private JRadioButton rdoQuickOff;
    private JRadioButton rdoQuickOn;
    private ButtonGroup grpQuickMode;
    
    // ✅ THAY ĐỔI: Từ List<Integer> sang List<GheBoNhoTam>
    private List<GheBoNhoTam> danhSachGheDaChonDi = new ArrayList<>();
    private List<GheBoNhoTam> danhSachGheDaChonVe = new ArrayList<>();
    
    // ✅ GIỮ LẠI ĐỂ HIỂN THỊ MÀU GHẾ
    private List<Integer> selectedSeatIndicesDi = new ArrayList<>();
    private List<Integer> selectedSeatIndicesVe = new ArrayList<>();
    
    private int selectedTrainIndexDi = -1;
    private int selectedTrainIndexVe = -1;
    private int selectedCoachIndexDi = -1;
    private int selectedCoachIndexVe = -1;
    
    private boolean isDangXemLuotDi = true;
    
    private Connection connection;
    private Dao_GaTau gaDao;
    private Dao_LichTrinh lichTrinhDao;
    private Dao_ChuyenTau chuyenTauDao;
    private Dao_ToaTau toaDao;
    private Dao_ChoNgoi choNgoiDao;
    private Dao_VeTau veDao;
    private Dao_LoaiToa loaiToaDao;
    private Dao_KhoangCachGa khoangCachGaDao;

    private List<LichTrinh> lichTrinhDi;
    private List<LichTrinh> lichTrinhVe;
    private String selectedMaLichTrinhDi;
    private String selectedMaLichTrinhVe;
 // ===== Toggle Lọc nhanh =====
    private JButton btnToggleLocNhanh;
    private boolean isLocNhanhVisible = false; // mặc định TẮT
    private JButton btnLocNhanh;
    private JComboBox<String> cboLoaiToaLocNhanh;
    private JComboBox<Integer> cboGioKhoiHanh;
    private JComboBox<Integer> cboPhutKhoiHanh;
    private JLabel lblGioKhoiHanh;
    private JRadioButton rdoGioBat;
    private JRadioButton rdoGioTat;
    private ButtonGroup grpGioKhoiHanh;

    private Panel_MainForm main;


    public Panel_QuanLyBanVe(Panel_MainForm main) {
        this.main = main;
        initDatabase();
        initComponents();
        loadGaData();
        setupTrainList();
        setupCoachList();
        setupSeatGrid();
        setupRadioButtonListeners();
        setupQuickModeRadioListeners();

        
        SwingUtilities.invokeLater(() -> {
            loadNearestFutureTrainWhenOpen();
        });
    }

    
 // ✅ thêm field này trong class Panel_BanVe (cùng chỗ khai báo biến)
    private boolean isQuickLoading = false;

    private void setupQuickModeRadioListeners() {

        // listener dùng chung cho 2 combobox khi ở chế độ "Mở"
        quickGaListener = e -> {
            if (e.getStateChange() != ItemEvent.SELECTED) return;
            if (!rdoQuickOn.isSelected()) return;

            loadLichTrinhQuickNext10Days();
        };

        // ========= Khi bấm "Mở tra cứu" =========
        rdoQuickOn.addActionListener(e -> {
            if (!rdoQuickOn.isSelected()) return;

            // ✅ RÀNG BUỘC:
            if (rdoGioBat != null && rdoGioBat.isSelected()) {
                JOptionPane.showMessageDialog(
                    this,
                    "⚠️ Bạn đang bật \"Mở\" ở Lọc nhanh.\n\n" +
                    "➡️ Vui lòng nhấn nút \"Tắt\" ở Lọc nhanh trước,\n" +
                    "sau đó mới được bấm \"Mở tra cứu\".",
                    "Không thể thao tác",
                    JOptionPane.WARNING_MESSAGE
                );

                SwingUtilities.invokeLater(() -> {
                    if (rdoQuickOff != null) rdoQuickOff.setSelected(true);
                });
                return;
            }

            // 1) ép về một chiều
            jRadioButton1.setSelected(true);
            jRadioButton2.setSelected(false);

            // 2) không cho chọn khứ hồi
            jRadioButton2.setEnabled(false);

            // 3) không cho chọn ngày đi / ngày về
            jDateChooser1.setEnabled(false);
            jDateChooser2.setEnabled(false);

            // 4) không cho bấm tra cứu
            jButtonSearch.setEnabled(false);

            // 5) ẩn khu vực lượt về (vì ép 1 chiều)
            jLabel18.setVisible(false);
            jScrollPane3.setVisible(false);

            // 6) gắn listener auto tra cứu khi đổi ga
            jComboBox1.removeItemListener(quickGaListener);
            jComboBox2.removeItemListener(quickGaListener);
            jComboBox1.addItemListener(quickGaListener);
            jComboBox2.addItemListener(quickGaListener);

            // 7) load dữ liệu lần đầu: chỉ từ hôm nay đến 10 ngày tới
            loadLichTrinhQuickNext10Days();

            // 8) reset lựa chọn toa/ghế
            selectedTrainIndexDi = -1;
            selectedTrainIndexVe = -1;
            selectedCoachIndexDi = -1;
            selectedCoachIndexVe = -1;
            selectedSeatIndicesDi.clear();
            selectedSeatIndicesVe.clear();
            danhSachGheDaChonDi.clear();
            danhSachGheDaChonVe.clear();
            selectedMaLichTrinhDi = null;
            selectedMaLichTrinhVe = null;

            setupCoachList();
            setupSeatGrid();
        });

        // ========= Khi bấm "Tắt tra cứu" =========
        rdoQuickOff.addActionListener(e -> {
            if (!rdoQuickOff.isSelected()) return;

            // 1) trả về thao tác bình thường
            jRadioButton2.setEnabled(true);
            jDateChooser1.setEnabled(true);
            jDateChooser2.setEnabled(jRadioButton2.isSelected());
            jButtonSearch.setEnabled(true);

            // 2) gỡ auto tra cứu theo ga
            jComboBox1.removeItemListener(quickGaListener);
            jComboBox2.removeItemListener(quickGaListener);

            // 3) Ẩn/hiện lượt về theo đúng radio hiện tại
            if (jRadioButton2.isSelected()) {
                jLabel18.setVisible(true);
                jScrollPane3.setVisible(true);
                jScrollPane1.setPreferredSize(new Dimension(600, 200));
            } else {
                jLabel18.setVisible(false);
                jScrollPane3.setVisible(false);
                jScrollPane1.setPreferredSize(new Dimension(600, 400));
            }
            jPanel5.revalidate();
            jPanel5.repaint();

            // 4) theo yêu cầu: tắt thì dữ liệu lượt đi ở bảng mất
            clearTrainTables();

            // ✅ 5) RESET GIỜ / PHÚT / TOA (mới bổ sung)
            resetGioPhutToa();

            // 6) reset lựa chọn toa/ghế
            selectedTrainIndexDi = -1;
            selectedTrainIndexVe = -1;
            selectedCoachIndexDi = -1;
            selectedCoachIndexVe = -1;
            selectedSeatIndicesDi.clear();
            selectedSeatIndicesVe.clear();
            danhSachGheDaChonDi.clear();
            danhSachGheDaChonVe.clear();
            selectedMaLichTrinhDi = null;
            selectedMaLichTrinhVe = null;

            setupCoachList();
            setupSeatGrid();
        });
    }

    /**
     * ✅ Reset giờ = 0, phút = 0, toa = không chọn gì
     * Lưu ý: đổi tên combobox cho đúng dự án bạn.
     */
    /**
     * ✅ Reset LỌC NHANH: giờ = 0, phút = 0, loại toa = item đầu tiên (trống)
     */
    private void resetGioPhutToa() {

        // ✅ đúng biến của lọc nhanh trong file bạn
        JComboBox<Integer> cboGio  = this.cboGioKhoiHanh;
        JComboBox<Integer> cboPhut = this.cboPhutKhoiHanh;
        JComboBox<String>  cboToa  = this.cboLoaiToaLocNhanh;

        // giờ về 0
        if (cboGio != null && cboGio.getItemCount() > 0) {
            cboGio.setSelectedItem(0);      // combo đang add Integer 0..23
            if (cboGio.getSelectedItem() == null) cboGio.setSelectedIndex(0);
        }

        // phút về 0
        if (cboPhut != null && cboPhut.getItemCount() > 0) {
            cboPhut.setSelectedItem(0);     // combo đang add Integer 0..59
            if (cboPhut.getSelectedItem() == null) cboPhut.setSelectedIndex(0);
        }

        // toa về item đầu tiên "" (trống)
        if (cboToa != null && cboToa.getItemCount() > 0) {
            cboToa.setSelectedIndex(0);     // ✅ item trống đầu tiên
        }
    }





    /**
     * ✅ Chế độ "Mở": chỉ load lịch trình theo 2 ga đang chọn
     * trong khoảng HÔM NAY -> 10 ngày kế tiếp (tổng 11 ngày tính cả hôm nay).
     */
    private void loadLichTrinhQuickNext10Days() {
        if (isQuickLoading) return; // chặn load lặp do event storm
        isQuickLoading = true;

        try {
            String tenGaDi = (String) jComboBox1.getSelectedItem();
            String tenGaDen = (String) jComboBox2.getSelectedItem();

            if (tenGaDi == null || tenGaDen == null || tenGaDi.equals(tenGaDen)) {
                // nếu chưa hợp lệ thì xóa bảng cho sạch
                jTable1.setModel(new DefaultTableModel(new String[]{
                        "Mã lịch trình", "Mã Tàu", "Giờ Đi", "Giờ Đến", "Ga Đi", "Ga Đến", "Chỗ Còn"
                }, 0));
                return;
            }

            // Lấy mã ga (timKiemChuyenTau() của bạn cũng làm kiểu này)
            String maGaDi = gaDao.getMaGaByTenGa(tenGaDi);
            String maGaDen = gaDao.getMaGaByTenGa(tenGaDen);

            // gom lịch trình từ hôm nay -> +10 ngày
            List<LichTrinh> all = new ArrayList<>();
            LocalDate start = LocalDate.now();
            ZoneId zone = ZoneId.systemDefault();

            for (int i = 0; i <= 10; i++) {
                LocalDate d = start.plusDays(i);
                java.util.Date date = java.util.Date.from(d.atStartOfDay(zone).toInstant());

                List<LichTrinh> oneDay = lichTrinhDao.getLichTrinhByGaAndNgay(maGaDi, maGaDen, date);
                if (oneDay != null && !oneDay.isEmpty()) {
                    all.addAll(oneDay);
                }
            }

            // sort theo giờ khởi hành để nhìn dễ
            try {
                all.sort(java.util.Comparator.comparing(LichTrinh::getThoiGianKhoiHanh));
            } catch (Exception ignore) {}

            // cập nhật list lượt đi + đổ ra bảng
            lichTrinhDi = all;
            populateTrainTable(jTable1, lichTrinhDi, maGaDi, maGaDen);

            // ẩn lượt về chắc chắn (đang quick mode)
            jLabel18.setVisible(false);
            jScrollPane3.setVisible(false);

            // reset trạng thái chọn lịch trình/toa/ghế vì dữ liệu vừa đổi
            selectedTrainIndexDi = -1;
            selectedCoachIndexDi = -1;
            selectedMaLichTrinhDi = null;
            selectedSeatIndicesDi.clear();
            danhSachGheDaChonDi.clear();

            isDangXemLuotDi = true;
            setupCoachList();
            setupSeatGrid();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Lỗi khi tải lịch trình (10 ngày tới): " + ex.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            isQuickLoading = false;
        }
    }


    /** Xóa dữ liệu bảng lượt đi + lượt về (đúng yêu cầu tắt thì bảng mất dữ liệu) */
    private void clearTrainTables() {
        DefaultTableModel empty = new DefaultTableModel(new String[]{
                "Mã lịch trình", "Mã Tàu", "Giờ Đi", "Giờ Đến", "Ga Đi", "Ga Đến", "Chỗ Còn"
        }, 0);

        jTable1.setModel(empty);

        // reset luôn lượt về
        DefaultTableModel empty2 = new DefaultTableModel(new String[]{
                "Mã lịch trình", "Mã Tàu", "Giờ Đi", "Giờ Đến", "Ga Đi", "Ga Đến", "Chỗ Còn"
        }, 0);
        jTable2.setModel(empty2);
    }

    private void initDatabase() {
        try {
            connection = DatabaseConnection.getInstance().getConnection();

            if (connection != null) {
                gaDao = new Dao_GaTau();
                lichTrinhDao = new Dao_LichTrinh();
                chuyenTauDao = new Dao_ChuyenTau();
                toaDao = new Dao_ToaTau(connection);
                choNgoiDao = new Dao_ChoNgoi(connection);
                veDao = new Dao_VeTau(connection);
                loaiToaDao = new Dao_LoaiToa(connection);
                khoangCachGaDao = new Dao_KhoangCachGa(connection);

                System.out.println("✅ Khởi tạo DAO thành công!");
            } else {
                JOptionPane.showMessageDialog(this,
                    "Không thể kết nối đến cơ sở dữ liệu!",
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Lỗi khi khởi tạo cơ sở dữ liệu: " + e.getMessage(),
                "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
    /// tạo ghi chú ở đây
  /// tạo ghi chú ở đây
 // =======================
 // ✅ GHI CHÚ + LỌC NHANH
 // =======================
    private void setupLegendPanel() {

        jPanel3.setBackground(Color.WHITE);
        jPanel3.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        // ========================================
        // PHẦN 1: CÁC LABEL GHI CHÚ (BÊN TRÁI)
        // ========================================

        // ■ Đang chọn
        jLabel5.setText("■");
        jLabel5.setForeground(new Color(100, 200, 100));
        jLabel5.setFont(new Font("Arial", Font.BOLD, 18));
        jLabel6.setText("Đang chọn");
        jLabel6.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        // ■ Chỗ trống
        jLabel7.setText("■");
        jLabel7.setOpaque(true);
        jLabel7.setBackground(Color.WHITE);
        jLabel7.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        jLabel7.setFont(new Font("Arial", Font.BOLD, 18));
        jLabel8.setText("Chỗ trống");
        jLabel8.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        // ■ Chỗ đầy
        jLabel9.setText("■");
        jLabel9.setForeground(new Color(255, 100, 100));
        jLabel9.setFont(new Font("Arial", Font.BOLD, 18));
        jLabel10.setText("Chỗ đầy");
        jLabel10.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        // ■ Toa VIP (thay cho "Đang giữ")
        JLabel lblToaVip = new JLabel(" ");
        lblToaVip.setOpaque(true);
        lblToaVip.setBackground(Color.WHITE); // nền trắng
        lblToaVip.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1)); // viền đen
        lblToaVip.setFont(new Font("Arial", Font.BOLD, 18));

        JLabel lblToaVipText = new JLabel("Toa VIP");
        lblToaVipText.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        // ■ Toa giường nằm
        jLabel11.setText("■");
        jLabel11.setForeground(new Color(0, 0, 139));
        jLabel11.setFont(new Font("Arial", Font.BOLD, 18));
        jLabel12.setText("Toa giường nằm");
        jLabel12.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        // ■ Toa ngồi cứng
        jLabel13.setText("■");
        jLabel13.setForeground(new Color(255, 215, 0));
        jLabel13.setFont(new Font("Arial", Font.BOLD, 18));
        jLabel14.setText("Toa ngồi cứng");
        jLabel14.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        // ■ Toa ngồi mềm
        jLabel15.setText("■");
        jLabel15.setForeground(new Color(144, 238, 144));
        jLabel15.setFont(new Font("Arial", Font.BOLD, 18));
        jLabel16.setText("Toa ngồi mềm");
        jLabel16.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        // ========================================
        // PHẦN 2: PANEL LỌC NHANH (BÊN PHẢI)
        // ========================================

        JPanel panelLocNhanh = new JPanel();
        panelLocNhanh.setBackground(new Color(248, 249, 250));
        panelLocNhanh.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(66, 133, 244), 1, true),
                " 🔍 Lọc nhanh ",
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 11),
                new Color(66, 133, 244)
        ));

        // Radio Tắt / Mở
        if (rdoGioTat == null) {
            rdoGioTat = new JRadioButton("Tắt", true);
            rdoGioTat.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            rdoGioTat.setOpaque(false);
            rdoGioTat.setFocusPainted(false);

            rdoGioTat.addActionListener(e -> {
                // ✅ QUAN TRỌNG: đặt return lên đầu
                if (!rdoGioTat.isSelected()) return;

                // ✅ HIỂN THỊ THÔNG BÁO (đã fix)
                JOptionPane.showMessageDialog(
                        this,
                        "⏸ Đã tắt Lọc nhanh!\n\n" +
                                "📋 Hệ thống đã tự động:\n" +
                                "   🔹 Mở khóa chọn Khứ hồi\n" +
                                "   🔹 Mở khóa chọn Ngày về\n" +
                                "   🔹 Mở khóa nút Tra cứu\n\n" +
                                "💡 Bạn đã chuyển về chế độ Tra cứu thông thường.\n" +
                                "   Có thể chọn Một chiều hoặc Khứ hồi tùy ý!",
                        "Lọc nhanh - Đã tắt",
                        JOptionPane.INFORMATION_MESSAGE
                );

                // 🔓 MỞ KHÓA: Cho phép chọn Khứ hồi
                if (jRadioButton2 != null) jRadioButton2.setEnabled(true);

                // 🔓 MỞ KHÓA: Cho phép chọn Ngày về (nếu đang chọn Khứ hồi)
                if (jDateChooser2 != null && jRadioButton2 != null) {
                    jDateChooser2.setEnabled(jRadioButton2.isSelected());
                }

                // 🔓 MỞ KHÓA: Cho phép bấm nút Tra cứu
                if (jButtonSearch != null) jButtonSearch.setEnabled(true);

                // ✅ KHÓA nút Lọc khi TẮT
                if (btnLocNhanh != null) btnLocNhanh.setEnabled(false);
            });
        }

        if (rdoGioBat == null) {
            rdoGioBat = new JRadioButton("Mở");
            rdoGioBat.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            rdoGioBat.setOpaque(false);
            rdoGioBat.setFocusPainted(false);

            rdoGioBat.addActionListener(e -> {
                if (!rdoGioBat.isSelected()) return;

                // ✅ CHẶN: nếu đang bật “Mở” ở gần Tra cứu thì bắt tắt trước
                if (rdoQuickOn != null && rdoQuickOn.isSelected()) {

                    JOptionPane.showMessageDialog(
                            this,
                            "⚠️ Bạn đang bật chế độ \"Mở\" (Tra cứu nhanh) ở thanh Tra cứu.\n\n" +
                                    "➡️ Vui lòng bấm \"Tắt\" (gần nút Tra cứu) trước,\n" +
                                    "sau đó mới được chọn \"Mở\" ở khu vực Lọc nhanh.",
                            "Không thể thao tác",
                            JOptionPane.WARNING_MESSAGE
                    );

                    SwingUtilities.invokeLater(() -> {
                        if (rdoGioTat != null) rdoGioTat.setSelected(true);
                    });
                    return;
                }

                // ✅ HIỂN THỊ THÔNG BÁO (đã fix)
                JOptionPane.showMessageDialog(
                        this,
                        "✅ Đã bật Lọc nhanh!\n\n" +
                                "📋 Hệ thống đã tự động:\n" +
                                "   🔹 Chuyển về chế độ MỘT CHIỀU\n" +
                                "   🔹 Khóa chọn Khứ hồi\n" +
                                "   🔹 Khóa chọn Ngày về\n" +
                                "   🔹 Khóa nút Tra cứu\n\n" +
                                "💡 Cách sử dụng Lọc nhanh:\n" +
                                "   1️⃣  Chọn Ga đi → Ga đến\n" +
                                "   2️⃣  Chọn Giờ khởi hành (giờ : phút)\n" +
                                "   3️⃣  Chọn Loại toa (tùy chọn)\n" +
                                "   4️⃣  Bấm nút \"Lọc\" để tìm kiếm\n\n" +
                                "⚠️ Lưu ý: Lọc nhanh chỉ hỗ trợ VÉ MỘT CHIỀU!",
                        "Lọc nhanh - Đã bật",
                        JOptionPane.INFORMATION_MESSAGE
                );

                // 🔒 BẮT BUỘC: Chuyển về MỘT CHIỀU
                if (jRadioButton2 != null && jRadioButton2.isSelected()) {
                    jRadioButton1.setSelected(true);
                    jRadioButton2.setSelected(false);
                }

                // 🔒 KHÓA: Không cho chọn Khứ hồi + ngày về
                if (jRadioButton2 != null) jRadioButton2.setEnabled(false);
                if (jDateChooser2 != null) jDateChooser2.setEnabled(false);

                // ✅ BẬT nút Lọc
                if (btnLocNhanh != null) btnLocNhanh.setEnabled(true);

                // ✅ QUAN TRỌNG: tự nạp dữ liệu lịch trình để bảng không bị trống
                try {
                    timKiemChuyenTau();
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(
                            this,
                            "Lỗi khi tải dữ liệu để lọc nhanh: " + ex.getMessage(),
                            "Lỗi",
                            JOptionPane.ERROR_MESSAGE
                    );
                }

                // 🔒 KHÓA nút Tra cứu
                if (jButtonSearch != null) jButtonSearch.setEnabled(false);
            });
        }

        if (grpGioKhoiHanh == null) {
            grpGioKhoiHanh = new ButtonGroup();
            grpGioKhoiHanh.add(rdoGioTat);
            grpGioKhoiHanh.add(rdoGioBat);
        }

        JLabel lblGioKhoiHanh = new JLabel("Giờ KH:");
        lblGioKhoiHanh.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        if (cboGioKhoiHanh == null) {
            cboGioKhoiHanh = new JComboBox<>();
            for (int i = 0; i <= 23; i++) cboGioKhoiHanh.addItem(i);
            cboGioKhoiHanh.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            cboGioKhoiHanh.setPreferredSize(new Dimension(50, 26));
            cboGioKhoiHanh.setMaximumSize(new Dimension(50, 26));
            cboGioKhoiHanh.setFocusable(false);
        }

        if (cboPhutKhoiHanh == null) {
            cboPhutKhoiHanh = new JComboBox<>();
            for (int i = 0; i <= 59; i++) cboPhutKhoiHanh.addItem(i);
            cboPhutKhoiHanh.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            cboPhutKhoiHanh.setPreferredSize(new Dimension(50, 26));
            cboPhutKhoiHanh.setMaximumSize(new Dimension(50, 26));
            cboPhutKhoiHanh.setFocusable(false);
        }

        JLabel lblHaiCham = new JLabel(":");
        lblHaiCham.setFont(new Font("Segoe UI", Font.BOLD, 13));

        // ✅ combobox loại toa: GIỐNG y chang TenLoaiToa trong CSDL (không gọi DB)
        if (cboLoaiToaLocNhanh == null) {
            cboLoaiToaLocNhanh = new JComboBox<>(new String[]{
                    "",
                    "Toa Ngồi Cứng",
                    "Toa Ngồi Mềm",
                    "Toa Giường Nằm Khoang 4",
                    "oa Giường Nằm Khoang 6",
                    "Toa VIP"
            });
            cboLoaiToaLocNhanh.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            cboLoaiToaLocNhanh.setPreferredSize(new Dimension(170, 26));
            cboLoaiToaLocNhanh.setMaximumSize(new Dimension(170, 26));
            cboLoaiToaLocNhanh.setFocusable(false);
            cboLoaiToaLocNhanh.setSelectedIndex(0);
        }

        if (btnLocNhanh == null) {
            btnLocNhanh = new JButton("Lọc");
            btnLocNhanh.setFont(new Font("Segoe UI", Font.BOLD, 11));
            btnLocNhanh.setPreferredSize(new Dimension(65, 26));
            btnLocNhanh.setMaximumSize(new Dimension(65, 26));
            btnLocNhanh.setFocusPainted(false);
            btnLocNhanh.setBackground(new Color(66, 133, 244));
            btnLocNhanh.setForeground(Color.WHITE);

            btnLocNhanh.addActionListener(e -> thucHienLocNhanh());
        }

        // ✅ mặc định "Tắt" => khóa nút lọc
        btnLocNhanh.setEnabled(rdoGioBat != null && rdoGioBat.isSelected());

        // layout panelLocNhanh
        GroupLayout layoutLocNhanh = new GroupLayout(panelLocNhanh);
        panelLocNhanh.setLayout(layoutLocNhanh);

        layoutLocNhanh.setHorizontalGroup(
                layoutLocNhanh.createSequentialGroup()
                        .addContainerGap(18, 18)
                        .addComponent(rdoGioTat).addGap(10)
                        .addComponent(rdoGioBat).addGap(25)
                        .addComponent(lblGioKhoiHanh).addGap(8)
                        .addComponent(cboGioKhoiHanh).addGap(5)
                        .addComponent(lblHaiCham).addGap(5)
                        .addComponent(cboPhutKhoiHanh).addGap(20)
                        .addComponent(cboLoaiToaLocNhanh).addGap(20)
                        .addComponent(btnLocNhanh)
                        .addContainerGap(25, 25)
        );

        layoutLocNhanh.setVerticalGroup(
                layoutLocNhanh.createParallelGroup(GroupLayout.Alignment.CENTER)
                        .addComponent(rdoGioTat)
                        .addComponent(rdoGioBat)
                        .addComponent(lblGioKhoiHanh)
                        .addComponent(cboGioKhoiHanh)
                        .addComponent(lblHaiCham)
                        .addComponent(cboPhutKhoiHanh)
                        .addComponent(cboLoaiToaLocNhanh)
                        .addComponent(btnLocNhanh)
        );

        layoutLocNhanh.linkSize(SwingConstants.VERTICAL,
                cboGioKhoiHanh, cboPhutKhoiHanh, cboLoaiToaLocNhanh, btnLocNhanh);

        // ========================================
        // PHẦN 3: LAYOUT TỔNG (GHI CHÚ + LỌC NHANH)
        // ========================================

        GroupLayout layout = new GroupLayout(jPanel3);
        jPanel3.setLayout(layout);

        layout.setHorizontalGroup(
                layout.createSequentialGroup()
                        // ===== GHI CHÚ BÊN TRÁI =====
                        .addComponent(jLabel5).addGap(4).addComponent(jLabel6).addGap(15)
                        .addComponent(jLabel7).addGap(4).addComponent(jLabel8).addGap(15)
                        .addComponent(jLabel9).addGap(4).addComponent(jLabel10).addGap(15)
                        .addComponent(lblToaVip).addGap(4).addComponent(lblToaVipText).addGap(15)

                        .addComponent(jLabel11).addGap(4).addComponent(jLabel12).addGap(15)
                        .addComponent(jLabel13).addGap(4).addComponent(jLabel14).addGap(15)
                        .addComponent(jLabel15).addGap(4).addComponent(jLabel16)

                        .addGap(0, 0, Short.MAX_VALUE)

                        // ===== PANEL LỌC NHANH =====
                        .addComponent(panelLocNhanh)
                        .addGap(20)
        );

        layout.setVerticalGroup(
                layout.createParallelGroup(GroupLayout.Alignment.CENTER)
                        .addComponent(jLabel5).addComponent(jLabel6)
                        .addComponent(jLabel7).addComponent(jLabel8)
                        .addComponent(jLabel9).addComponent(jLabel10)
                        .addComponent(lblToaVip).addComponent(lblToaVipText)
                        .addComponent(jLabel11).addComponent(jLabel12)
                        .addComponent(jLabel13).addComponent(jLabel14)
                        .addComponent(jLabel15).addComponent(jLabel16)
                        .addComponent(panelLocNhanh)
        );
    }

 // =======================
 // ✅ LOGIC LỌC + HIỂN THỊ
 // =======================
 private void thucHienLocNhanh() {
	    try {
	        // 0) chỉ lọc khi đang "Mở"
	        if (rdoGioBat == null || !rdoGioBat.isSelected()) return;

	        // 1) phải có dữ liệu lịch trình đang hiển thị
	        if (lichTrinhDi == null || lichTrinhDi.isEmpty() || jTable1 == null || jTable1.getRowCount() == 0) {
	            JOptionPane.showMessageDialog(
	                this,
	                "⚠️ Hiện chưa có danh sách lịch trình để lọc.\n\n" +
	                "➡️ Vui lòng Tra cứu / hiển thị lịch trình trước rồi mới bấm Lọc.",
	                "Chưa có dữ liệu",
	                JOptionPane.WARNING_MESSAGE
	            );
	            return;
	        }

	        // 2) lấy giờ/phút
	        int gio = (cboGioKhoiHanh != null && cboGioKhoiHanh.getSelectedItem() != null)
	                ? (int) cboGioKhoiHanh.getSelectedItem() : -1;
	        int phut = (cboPhutKhoiHanh != null && cboPhutKhoiHanh.getSelectedItem() != null)
	                ? (int) cboPhutKhoiHanh.getSelectedItem() : -1;

	        // 3) lấy loại toa (tên giống CSDL)
	        String loaiToaUI = "";
	        if (cboLoaiToaLocNhanh != null && cboLoaiToaLocNhanh.getSelectedItem() != null) {
	            loaiToaUI = cboLoaiToaLocNhanh.getSelectedItem().toString().trim();
	        }

	        // map tên -> mã (để match cả trường hợp ToaTau lưu mã GC/GM/GN4/GN6/VIP)
	        java.util.Map<String, String> mapTenToMa = new java.util.HashMap<>();
	        mapTenToMa.put("Toa Ngồi Cứng", "GC");
	        mapTenToMa.put("Toa Ngồi Mềm", "GM");
	        mapTenToMa.put("Toa Giường Nằm Khoang 4", "GN4");
	        mapTenToMa.put("Toa Giường Nằm Khoang 6", "GN6");
	        mapTenToMa.put("Toa VIP", "VIP");
	        String loaiToaMa = mapTenToMa.getOrDefault(loaiToaUI, loaiToaUI);

	        // 4) tìm lịch trình theo giờ/phút trong lichTrinhDi hiện tại
	        int foundTrainIndex = -1;
	        int foundCoachIndex = -1;

	        for (int i = 0; i < lichTrinhDi.size(); i++) {
	            LichTrinh lt = lichTrinhDi.get(i);
	            if (lt == null || lt.getThoiGianKhoiHanh() == null) continue;

	            java.time.LocalDateTime ldt = lt.getThoiGianKhoiHanh().toLocalDateTime();
	            if (ldt.getHour() != gio || ldt.getMinute() != phut) continue;

	            // không chọn loại toa => toa đầu tiên
	            if (loaiToaUI.isEmpty()) {
	                foundTrainIndex = i;
	                foundCoachIndex = 0;
	                break;
	            }

	            // có chọn loại toa => tìm toa đầu tiên đúng loại
	            String maTau = lt.getMaTau();
	            if (maTau == null || maTau.trim().isEmpty()) continue;

	            List<ToaTau> toas = toaDao.getToaByMaTau(maTau);
	            if (toas == null || toas.isEmpty()) continue;

	            int idxToa = -1;
	            for (int t = 0; t < toas.size(); t++) {
	                ToaTau toa = toas.get(t);
	                if (toa == null || toa.getLoaiToa() == null) continue;

	                String loaiTrongToa = toa.getLoaiToa().trim(); // có thể là tên hoặc mã
	                boolean match = loaiTrongToa.equalsIgnoreCase(loaiToaUI)
	                             || loaiTrongToa.equalsIgnoreCase(loaiToaMa);

	                if (match) {
	                    idxToa = t; // toa đầu tiên đúng loại
	                    break;
	                }
	            }

	            if (idxToa >= 0) {
	                foundTrainIndex = i;
	                foundCoachIndex = idxToa;
	                break;
	            }
	        }

	        // 5) không tìm thấy
	        if (foundTrainIndex < 0) {
	            JOptionPane.showMessageDialog(
	                this,
	                "❌ Không tìm thấy lịch trình thích hợp trong danh sách đang hiển thị!\n\n" +
	                "➡️ Vui lòng chọn lại Giờ/Phút hoặc Loại toa khác.",
	                "Không tìm thấy",
	                JOptionPane.WARNING_MESSAGE
	            );
	            return;
	        }

	        // 6) có kết quả => chọn lịch trình + chọn toa + hiển thị ghế
	        isDangXemLuotDi = true;

	        selectedTrainIndexDi = foundTrainIndex;
	        selectedCoachIndexDi = Math.max(foundCoachIndex, 0);

	        LichTrinh ltFound = lichTrinhDi.get(foundTrainIndex);
	        selectedMaLichTrinhDi = (ltFound != null) ? ltFound.getMaLichTrinh() : null;

	        selectedSeatIndicesDi.clear();
	        if (danhSachGheDaChonDi != null) danhSachGheDaChonDi.clear();

	        // highlight dòng trên bảng
	        if (jTable1 != null && foundTrainIndex < jTable1.getRowCount()) {
	            jTable1.setRowSelectionInterval(foundTrainIndex, foundTrainIndex);
	            jTable1.scrollRectToVisible(jTable1.getCellRect(foundTrainIndex, 0, true));
	        }

	        setupCoachList();
	        setupSeatGrid();

	    } catch (Exception ex) {
	        ex.printStackTrace();
	        JOptionPane.showMessageDialog(
	            this,
	            "Lỗi khi lọc nhanh: " + ex.getMessage(),
	            "Lỗi",
	            JOptionPane.ERROR_MESSAGE
	        );
	    }
	}

    private void loadGaData() {
        try {
            if (gaDao != null) {
                List<String> danhSachGa = gaDao.getTenGaList();
                jComboBox1.removeAllItems();
                jComboBox2.removeAllItems();

                for (String tenGa : danhSachGa) {
                    jComboBox1.addItem(tenGa);
                    jComboBox2.addItem(tenGa);
                }

                if (danhSachGa.size() >= 2) {
                	jComboBox1.setSelectedItem("Ga Sài Gòn");

                	jComboBox2.setSelectedItem("Ga Hà Nội");

                }

                if (jComboBox1.getItemCount() > 0 && jComboBox2.getItemCount() > 0) {
                    String gaDi = (String) jComboBox1.getSelectedItem();
                    String gaDen = (String) jComboBox2.getSelectedItem();

                    if (gaDi != null && gaDen != null && !gaDi.equals(gaDen)) {
                        List<LichTrinh> lichTrinhList = lichTrinhDao.getLichTrinhTheoGa(gaDi, gaDen);
                        populateTrainTable(jTable1, lichTrinhList, gaDi, gaDen);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Lỗi khi tải dữ liệu ga: " + e.getMessage(),
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        jComboBox2 = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        jDateChooser1 = new JDateChooser();
        jLabel4 = new javax.swing.JLabel();
        jDateChooser2 = new JDateChooser();
        jButtonSearch = new javax.swing.JButton();

        
     // ✅ Radio tra cứu nhanh (chỉ UI)
        rdoQuickOff = new javax.swing.JRadioButton();
        rdoQuickOn  = new javax.swing.JRadioButton();
        grpQuickMode = new javax.swing.ButtonGroup();

        
        jPanel2 = new javax.swing.JPanel();
        buttonGroup1 = new javax.swing.ButtonGroup();
        jRadioButton1 = new javax.swing.JRadioButton();
        jRadioButton2 = new javax.swing.JRadioButton();

        // ===============================
        // 🟦 KHỞI TẠO PANEL GHI CHÚ (jPanel3)
        // ===============================
        jPanel3 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();

        // 👉 Gọi hàm dựng ghi chú (có “Đang giữ”)
        setupLegendPanel();

        jPanel4 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        jLabel17 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jLabel18 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();

        jPanel6 = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        jLabel19 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jPanel8 = new javax.swing.JPanel();

        jPanel9 = new javax.swing.JPanel();
        jLabel20 = new javax.swing.JLabel();
        jPanel10 = new javax.swing.JPanel();

        jPanel11 = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();

        // ====== CẤU HÌNH CHUNG PANEL CHÍNH ======
        setBackground(new java.awt.Color(250, 250, 250));
        setPreferredSize(new java.awt.Dimension(1200, 700));

        // ====== jPanel1 – Thanh tìm kiếm ======
        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        jLabel1.setText("Ga Đi");
        jLabel1.setFont(new Font("Segoe UI", Font.BOLD, 13));
        jComboBox1.setPreferredSize(new Dimension(180, 35));

        jLabel2.setText("Ga Đến");
        jLabel2.setFont(new Font("Segoe UI", Font.BOLD, 13));
        jComboBox2.setPreferredSize(new Dimension(180, 35));

        jLabel3.setText("Ngày Đi");
        jLabel3.setFont(new Font("Segoe UI", Font.BOLD, 13));
        jDateChooser1.setDateFormatString("dd/MM/yy");
        jDateChooser1.setPreferredSize(new Dimension(140, 35));
        jDateChooser1.setDate(new java.util.Date());

        jLabel4.setText("Ngày Về");
        jLabel4.setFont(new Font("Segoe UI", Font.BOLD, 13));
        jDateChooser2.setDateFormatString("dd/MM/yy");
        jDateChooser2.setPreferredSize(new Dimension(140, 35));
        jDateChooser2.setEnabled(false);

        jButtonSearch.setText("Tra Cứu");
        jButtonSearch.setBackground(new Color(70, 130, 180));
        jButtonSearch.setForeground(Color.WHITE);
        jButtonSearch.setFont(new Font("Segoe UI", Font.BOLD, 13));
        jButtonSearch.setPreferredSize(new Dimension(120, 35));
        jButtonSearch.addActionListener(e -> timKiemChuyenTau());

     // =========================
     // ✅ Radio "Tắt / Mở" – mặc định Tắt
     // =========================
     rdoQuickOff.setText("Tắt tra cứu");
     rdoQuickOn.setText("Mở tra cứu");

     grpQuickMode.add(rdoQuickOff);
     grpQuickMode.add(rdoQuickOn);

     rdoQuickOff.setSelected(true); // mặc định Tắt
     rdoQuickOff.setFont(new Font("Segoe UI", Font.PLAIN, 12));
     rdoQuickOn.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        
        GroupLayout jPanel1Layout = new GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addGroup(jPanel1Layout.createSequentialGroup()
                    .addComponent(jLabel1)
                    .addGap(20)
                    .addComponent(jComboBox1, GroupLayout.PREFERRED_SIZE, 180, GroupLayout.PREFERRED_SIZE)
                    .addGap(40)
                    .addComponent(jLabel2)
                    .addGap(20)
                    .addComponent(jComboBox2, GroupLayout.PREFERRED_SIZE, 180, GroupLayout.PREFERRED_SIZE)
                    .addGap(40)
                    .addComponent(jLabel3)
                    .addGap(20)
                    .addComponent(jDateChooser1, GroupLayout.PREFERRED_SIZE, 140, GroupLayout.PREFERRED_SIZE)
                    .addGap(40)
                    .addComponent(jLabel4)
                    .addGap(20)
                    .addComponent(jDateChooser2, GroupLayout.PREFERRED_SIZE, 140, GroupLayout.PREFERRED_SIZE)
                    .addGap(20)
                    
                    .addComponent(jButtonSearch, GroupLayout.PREFERRED_SIZE, 120, GroupLayout.PREFERRED_SIZE)
                    .addGap(12)
                    .addComponent(rdoQuickOff)
                    .addGap(6)
                    .addComponent(rdoQuickOn)
                    .addContainerGap(GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))

        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(GroupLayout.Alignment.CENTER)
                .addComponent(jLabel1)
                .addComponent(jComboBox1, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                .addComponent(jLabel2)
                .addComponent(jComboBox2, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                .addComponent(jLabel3)
                .addComponent(jDateChooser1, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                .addComponent(jLabel4)
                .addComponent(jDateChooser2, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                .addComponent(jButtonSearch, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                .addComponent(rdoQuickOff)
                .addComponent(rdoQuickOn)

        );

        // ====== jPanel2 – Radio một chiều / khứ hồi ======
        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));

        buttonGroup1.add(jRadioButton1);
        buttonGroup1.add(jRadioButton2);
        jRadioButton1.setText("Một Chiều");
        jRadioButton1.setSelected(true);
        jRadioButton1.setBackground(Color.WHITE);
        jRadioButton2.setText("Khứ Hồi");
        jRadioButton2.setBackground(Color.WHITE);

        GroupLayout jPanel2Layout = new GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createSequentialGroup()
                .addComponent(jRadioButton1)
                .addGap(30)
                .addComponent(jRadioButton2)
                .addContainerGap(GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                .addComponent(jRadioButton1)
                .addComponent(jRadioButton2)
        );

        // ====== jPanel4 – Bảng chuyến tàu + Toa/Ghế ======
        jPanel4.setBackground(new java.awt.Color(250, 250, 250));

        // jPanel5 – Lượt đi / lượt về
        jPanel5.setBackground(Color.WHITE);
        jPanel5.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        jLabel17.setText("Lượt Đi");
        jLabel17.setFont(new Font("Segoe UI", Font.BOLD, 14));

        jTable1.setRowHeight(50);
        jScrollPane1.setViewportView(jTable1);
        jScrollPane1.setPreferredSize(new Dimension(600, 400));

        jLabel18.setText("Lượt Về");
        jLabel18.setFont(new Font("Segoe UI", Font.BOLD, 14));
        jLabel18.setVisible(false);

        jTable2.setRowHeight(50);
        jScrollPane3.setViewportView(jTable2);
        jScrollPane3.setPreferredSize(new Dimension(600, 200));
        jScrollPane3.setVisible(false);

        GroupLayout jPanel5Layout = new GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addComponent(jLabel17)
                .addComponent(jScrollPane1, GroupLayout.DEFAULT_SIZE, 600, Short.MAX_VALUE)
                .addComponent(jLabel18)
                .addComponent(jScrollPane3, GroupLayout.DEFAULT_SIZE, 600, Short.MAX_VALUE)
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createSequentialGroup()
                .addComponent(jLabel17)
                .addGap(10)
                .addComponent(jScrollPane1, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                .addGap(10)
                .addComponent(jLabel18)
                .addGap(10)
                .addComponent(jScrollPane3, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
        );

        // jPanel6 – Toa tàu + Ghế ngồi
        jPanel6.setBackground(new Color(250, 250, 250));

        jPanel7.setBackground(Color.WHITE);
        jPanel7.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        jLabel19.setText("Toa Tàu");
        jLabel19.setFont(new Font("Segoe UI", Font.BOLD, 14));

        jPanel8.setBackground(Color.WHITE);
        jPanel8.setLayout(new BoxLayout(jPanel8, BoxLayout.Y_AXIS));
        jScrollPane2.setViewportView(jPanel8);
        jScrollPane2.setPreferredSize(new Dimension(200, 400));

        GroupLayout jPanel7Layout = new GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addComponent(jLabel19)
                .addComponent(jScrollPane2)
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createSequentialGroup()
                .addComponent(jLabel19)
                .addGap(10)
                .addComponent(jScrollPane2, GroupLayout.DEFAULT_SIZE, 300, Short.MAX_VALUE)
        );

        jPanel9.setBackground(Color.WHITE);
        jPanel9.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        jLabel20.setText("Ghế Ngồi");
        jLabel20.setFont(new Font("Segoe UI", Font.BOLD, 14));

        jPanel10.setBackground(Color.WHITE);

        GroupLayout jPanel9Layout = new GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addComponent(jLabel20)
                .addComponent(jPanel10, GroupLayout.DEFAULT_SIZE, 350, Short.MAX_VALUE)
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createSequentialGroup()
                .addComponent(jLabel20)
                .addGap(10)
                .addComponent(jPanel10, GroupLayout.DEFAULT_SIZE, 300, Short.MAX_VALUE)
        );

        GroupLayout jPanel6Layout = new GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createSequentialGroup()
                .addComponent(jPanel7, GroupLayout.PREFERRED_SIZE, 180, GroupLayout.PREFERRED_SIZE)
                .addGap(10)
                .addComponent(jPanel9, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addComponent(jPanel7, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel9, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        GroupLayout jPanel4Layout = new GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createSequentialGroup()
                .addGap(10)
                .addComponent(jPanel5, GroupLayout.DEFAULT_SIZE, 600, Short.MAX_VALUE)
                .addGap(10)
                .addComponent(jPanel6, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(10)
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addComponent(jPanel5, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel6, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        // ====== jPanel11 – Nút Bán vé / Làm mới ======
        jPanel11.setBackground(new Color(255, 255, 255));
        jPanel11.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        jButton1.setText("Bán Vé");
        jButton1.setBackground(new Color(70, 130, 180));
        jButton1.setForeground(Color.WHITE);
        jButton1.setFont(new Font("Segoe UI", Font.BOLD, 13));
        jButton1.setPreferredSize(new Dimension(120, 35));

        jButton2.setText("Làm Mới");
        jButton2.setBackground(new Color(200, 200, 200));
        jButton2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        jButton2.setPreferredSize(new Dimension(120, 35));
        jButton2.addActionListener(e -> lamMoi());

        jButton1.addActionListener(e -> chuyenSangThanhToan());

        GroupLayout jPanel11Layout = new GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createSequentialGroup()
                .addContainerGap(GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jButton1, GroupLayout.PREFERRED_SIZE, 120, GroupLayout.PREFERRED_SIZE)
                .addGap(15)
                .addComponent(jButton2, GroupLayout.PREFERRED_SIZE, 120, GroupLayout.PREFERRED_SIZE)
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                .addComponent(jButton1, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                .addComponent(jButton2, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
        );

        // ====== Layout tổng cho Panel_BanVe ======
        GroupLayout layout = new GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addComponent(jPanel1, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel2, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel3, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel4, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel11, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createSequentialGroup()
                .addComponent(jPanel1, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                .addGap(0)
                .addComponent(jPanel2, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                .addGap(5)
                .addComponent(jPanel3, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                .addGap(10)
                .addComponent(jPanel4, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(10)
                .addComponent(jPanel11, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
        );
    }


    // ✅ CHUYỂN SANG THANH TOÁN - KIỂM TRA SỐ GHẾ KHỨ HỒI
    private void chuyenSangThanhToan() {
        boolean isKhuHoi = jRadioButton2.isSelected();
        
        System.out.println("\n╔═══════════════════════════════════════════╗");
        System.out.println("║       BẮT ĐẦU THANH TOÁN VÉ TÀU          ║");
        System.out.println("╚═══════════════════════════════════════════╝");
        System.out.println("🎫 Loại vé: " + (isKhuHoi ? "KHỨ HỒI" : "MỘT CHIỀU"));
        System.out.println("🔵 Số ghế lượt ĐI: " + danhSachGheDaChonDi.size());
        System.out.println("🔴 Số ghế lượt VỀ: " + danhSachGheDaChonVe.size());
        
        // ✅ Kiểm tra lượt đi
        if (danhSachGheDaChonDi.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "❌ Chưa chọn ghế cho lượt đi!\n\n" +
                "Vui lòng chọn ít nhất 1 ghế ở lượt đi.",
                "Thiếu thông tin", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // ✅ KIỂM TRA SỐ GHẾ LƯỢT ĐI VÀ VỀ PHẢI BẰNG NHAU
        if (isKhuHoi) {
            int soGheDi = danhSachGheDaChonDi.size();
            int soGheVe = danhSachGheDaChonVe.size();
            
            if (soGheVe == 0) {
                JOptionPane.showMessageDialog(this,
                    "❌ Chưa chọn ghế cho lượt về!\n\n" +
                    "📊 Thống kê:\n" +
                    "  • Lượt ĐI: " + soGheDi + " ghế ✅\n" +
                    "  • Lượt VỀ: " + soGheVe + " ghế ❌\n\n" +
                    "➡️ Vui lòng chọn ghế ở LƯỢT VỀ!",
                    "Thiếu thông tin",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            if (soGheDi != soGheVe) {
                String thongBao;
                if (soGheDi > soGheVe) {
                    thongBao = "❌ Số ghế lượt đi và lượt về không khớp!\n\n" +
                              "📊 Thống kê:\n" +
                              "  • Lượt ĐI: " + soGheDi + " ghế ✅\n" +
                              "  • Lượt VỀ: " + soGheVe + " ghế ❌\n" +
                              "  • Chênh lệch: " + (soGheDi - soGheVe) + " ghế\n\n" +
                              "➡️ Vui lòng chọn thêm " + (soGheDi - soGheVe) + " ghế ở LƯỢT VỀ\n" +
                              "    hoặc bỏ bớt ghế ở LƯỢT ĐI!";
                } else {
                    thongBao = "❌ Số ghế lượt đi và lượt về không khớp!\n\n" +
                              "📊 Thống kê:\n" +
                              "  • Lượt ĐI: " + soGheDi + " ghế ❌\n" +
                              "  • Lượt VỀ: " + soGheVe + " ghế ✅\n" +
                              "  • Chênh lệch: " + (soGheVe - soGheDi) + " ghế\n\n" +
                              "➡️ Vui lòng chọn thêm " + (soGheVe - soGheDi) + " ghế ở LƯỢT ĐI\n" +
                              "    hoặc bỏ bớt ghế ở LƯỢT VỀ!";
                }
                
                JOptionPane.showMessageDialog(this,
                    thongBao,
                    "Số ghế không khớp",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        if (main == null) {
            JOptionPane.showMessageDialog(this,
                "Lỗi hệ thống: mainPanel chưa được khởi tạo!",
                "Lỗi Nghiêm Trọng", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            List<VeTau> danhSachVeTam = new ArrayList<>();
            
            System.out.println("\n┌─────── XỬ LÝ VÉ LƯỢT ĐI ───────┐");
            // ✅ XỬ LÝ VÉ LƯỢT ĐI TỪ BỘ NHỚ TẠM
            for (GheBoNhoTam gheInfo : danhSachGheDaChonDi) {
                VeTau veTam = new VeTau();
                veTam.setMaVe("TEMP_DI_" + System.currentTimeMillis() + "_" + gheInfo.getSoGhe());
                veTam.setMaLichTrinh(gheInfo.getMaLichTrinh());
                veTam.setMaSoCho(gheInfo.getMaChoNgoi());
                veTam.setGiaVe(java.math.BigDecimal.valueOf(gheInfo.getGiaVe()));
                veTam.setGiaGiam(java.math.BigDecimal.ZERO);
                veTam.setTinhTrangVe("Chưa thanh toán");
                veTam.setKhuHoi(false);
                veTam.setTenHanhKhach(gheInfo.getTenGaDi() + " → " + gheInfo.getTenGaDen() + " - " + gheInfo.getMaTau());
                
                danhSachVeTam.add(veTam);
                
                System.out.println("  ✅ Ghế " + gheInfo.getSoGhe() + 
                                 " | Toa " + gheInfo.getSoToa() + 
                                 " | " + gheInfo.getMaChoNgoi() + 
                                 " | " + String.format("%,.0f", gheInfo.getGiaVe()) + "đ");
            }
            System.out.println("└─────────────────────────────────┘");
            
            // ✅ XỬ LÝ VÉ LƯỢT VỀ (NẾU KHỨ HỒI)
            if (isKhuHoi && !danhSachGheDaChonVe.isEmpty()) {
                System.out.println("\n┌─────── XỬ LÝ VÉ LƯỢT VỀ ───────┐");
                for (GheBoNhoTam gheInfo : danhSachGheDaChonVe) {
                    VeTau veTam = new VeTau();
                    veTam.setMaVe("TEMP_VE_" + System.currentTimeMillis() + "_" + gheInfo.getSoGhe());
                    veTam.setMaLichTrinh(gheInfo.getMaLichTrinh());
                    veTam.setMaSoCho(gheInfo.getMaChoNgoi());
                    veTam.setGiaVe(java.math.BigDecimal.valueOf(gheInfo.getGiaVe()));
                    veTam.setGiaGiam(java.math.BigDecimal.ZERO);
                    veTam.setTinhTrangVe("Chưa thanh toán");
                    veTam.setKhuHoi(true);
                    veTam.setTenHanhKhach(gheInfo.getTenGaDi() + " → " + gheInfo.getTenGaDen() + " - " + gheInfo.getMaTau());
                    
                    danhSachVeTam.add(veTam);
                    
                    System.out.println("  ✅ Ghế " + gheInfo.getSoGhe() + 
                                     " | Toa " + gheInfo.getSoToa() + 
                                     " | " + gheInfo.getMaChoNgoi() + 
                                     " | " + String.format("%,.0f", gheInfo.getGiaVe()) + "đ");
                }
                System.out.println("└─────────────────────────────────┘");
            }

            System.out.println("\n📦 TỔNG SỐ VÉ: " + danhSachVeTam.size());
            System.out.println("💰 TỔNG TIỀN: " + String.format("%,.0f", 
                danhSachVeTam.stream().mapToDouble(v -> v.getGiaVe().doubleValue()).sum()) + "đ");
            System.out.println("════════════════════════════════════════════\n");

            // ✅ Lưu thông tin bổ sung (lấy từ ghế đầu tiên của lượt đi)
            GheBoNhoTam gheFirst = danhSachGheDaChonDi.get(0);
            Map<String, Object> thongTinBoSung = new HashMap<>();
            thongTinBoSung.put("tenGaDi", gheFirst.getTenGaDi());
            thongTinBoSung.put("tenGaDen", gheFirst.getTenGaDen());
            thongTinBoSung.put("tenChuyenTau", gheFirst.getMaTau());
            thongTinBoSung.put("soToa", gheFirst.getSoToa());
            thongTinBoSung.put("loaiToa", gheFirst.getLoaiToa());
            thongTinBoSung.put("isKhuHoi", isKhuHoi);
            
            // Lấy thời gian từ lịch trình
            LichTrinh ltDi = lichTrinhDi.get(selectedTrainIndexDi);
            thongTinBoSung.put("thoiGianKhoiHanh", ltDi.getThoiGianKhoiHanh());
            thongTinBoSung.put("thoiGianDen", ltDi.getThoiGianDuKienDen());

            Panel_QuanLyThanhToan thanhToanPanel = new Panel_QuanLyThanhToan(danhSachVeTam, thongTinBoSung, main);

//            mainPanel.removeAll();
            main.show(thanhToanPanel);
            main.revalidate();
            main.repaint();

            System.out.println("✅ Đã chuyển sang màn hình Thanh Toán!\n");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Lỗi khi chuyển sang thanh toán: " + e.getMessage(),
                "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void timKiemChuyenTau() {

        // ✅ CHẶN TRA CỨU KHI ĐANG BẬT "MỞ" (tra cứu nhanh theo ga)
        if (rdoQuickOn != null && rdoQuickOn.isSelected()) {
            return; // đang Mở: không cho tra cứu theo ngày
        }

        String tenGaDi = (String) jComboBox1.getSelectedItem();
        String tenGaDen = (String) jComboBox2.getSelectedItem();

        // ✅ BONUS: reset mã lịch trình mỗi lần tra cứu ngày mới (tránh dính lịch trình cũ)
        selectedMaLichTrinhDi = null;
        selectedMaLichTrinhVe = null;

        if (tenGaDi == null || tenGaDen == null) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng chọn ga đi và ga đến!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (tenGaDi.equals(tenGaDen)) {
            JOptionPane.showMessageDialog(this,
                    "Ga đi và ga đến không thể trùng nhau!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Lấy mã ga
        String maGaDi = gaDao.getMaGaByTenGa(tenGaDi);
        String maGaDen = gaDao.getMaGaByTenGa(tenGaDen);

        // ===== LƯỢT ĐI =====
        java.util.Date ngayDi = jDateChooser1.getDate();
        if (ngayDi == null) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng chọn ngày đi!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        lichTrinhDi = lichTrinhDao.getLichTrinhByGaAndNgay(maGaDi, maGaDen, ngayDi);
        System.out.println("[UI] Tra cứu LƯỢT ĐI: " + maGaDi + " -> " + maGaDen
                + " | ngày " + new SimpleDateFormat("yyyy-MM-dd").format(ngayDi)
                + " | số lịch trình: " + (lichTrinhDi == null ? 0 : lichTrinhDi.size()));

        // ✅ không có lịch trình lượt đi => báo + dừng
        if (lichTrinhDi == null || lichTrinhDi.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Không có lịch trình ngày này",
                    "Thông báo",
                    JOptionPane.INFORMATION_MESSAGE);

            // Xóa bảng lượt đi
            jTable1.setModel(new DefaultTableModel(new String[]{
                    "Mã lịch trình", "Mã Tàu", "Giờ Đi", "Giờ Đến", "Ga Đi", "Ga Đến", "Chỗ Còn"
            }, 0));

            // Ẩn + xóa bảng lượt về
            jLabel18.setVisible(false);
            jScrollPane3.setVisible(false);
            jTable2.setModel(new DefaultTableModel(new String[]{
                    "Mã lịch trình", "Mã Tàu", "Giờ Đi", "Giờ Đến", "Ga Đi", "Ga Đến", "Chỗ Còn"
            }, 0));

            // ✅ BONUS: reset mã lịch trình khi không có dữ liệu (tránh dính)
            selectedMaLichTrinhDi = null;
            selectedMaLichTrinhVe = null;

            // Reset lựa chọn + ghế để tránh lỗi logic chọn toa/ghế
            selectedTrainIndexDi = -1;
            selectedTrainIndexVe = -1;
            selectedCoachIndexDi = -1;
            selectedCoachIndexVe = -1;
            selectedSeatIndicesDi.clear();
            selectedSeatIndicesVe.clear();

            setupCoachList();
            setupSeatGrid();
            return;
        }

        // ===== LƯỢT VỀ (NẾU KHỨ HỒI) =====
        List<LichTrinh> lichTrinhVeLocal = null;
        if (jRadioButton2.isSelected()) {
            java.util.Date ngayVe = jDateChooser2.getDate();
            if (ngayVe != null) {
                lichTrinhVeLocal = lichTrinhDao.getLichTrinhByGaAndNgay(maGaDen, maGaDi, ngayVe);
            } else {
                lichTrinhVeLocal = new ArrayList<>();
            }
        }
        lichTrinhVe = lichTrinhVeLocal;

        // ===== ĐỔ DỮ LIỆU RA BẢNG =====
        populateTrainTable(jTable1, lichTrinhDi, maGaDi, maGaDen);

        if (jRadioButton2.isSelected() && lichTrinhVe != null && !lichTrinhVe.isEmpty()) {
            populateTrainTable(jTable2, lichTrinhVe, maGaDen, maGaDi);
            jLabel18.setVisible(true);
            jScrollPane3.setVisible(true);
        } else {
            jLabel18.setVisible(false);
            jScrollPane3.setVisible(false);
            jTable2.setModel(new DefaultTableModel(new String[]{
                    "Mã lịch trình", "Mã Tàu", "Giờ Đi", "Giờ Đến", "Ga Đi", "Ga Đến", "Chỗ Còn"
            }, 0));
        }

        // ===== RESET LỰA CHỌN + GHẾ =====
        selectedTrainIndexDi = -1;
        selectedTrainIndexVe = -1;
        selectedCoachIndexDi = -1;
        selectedCoachIndexVe = -1;
        selectedSeatIndicesDi.clear();
        selectedSeatIndicesVe.clear();

        // ✅ BONUS: reset mã lịch trình sau khi tra cứu xong (bắt user chọn lại dòng lịch trình)
        selectedMaLichTrinhDi = null;
        selectedMaLichTrinhVe = null;

        setupCoachList();
        setupSeatGrid();
    }


    private void populateTrainTable(JTable table, List<LichTrinh> list, String maGaDi, String maGaDen) {
        if (list == null || list.isEmpty()) {
            table.setModel(new DefaultTableModel(new String[]{
                "Mã lịch trình", "Mã Tàu", "Giờ Đi", "Giờ Đến", "Ga Đi", "Ga Đến", "Chỗ Còn"
            }, 0));
            return;
        }

        DefaultTableModel model = new DefaultTableModel(new String[]{
            "Mã lịch trình", "Mã Tàu", "Giờ Đi", "Giờ Đến", "Ga Đi", "Ga Đến", "Chỗ Còn"
        }, 0);

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM HH:mm");
        String tenGaDi = gaDao.getTenGaByMa(maGaDi);
        String tenGaDen = gaDao.getTenGaByMa(maGaDen);

        for (LichTrinh lt : list) {
            String maTau = lt.getMaTau();
            int totalSeats = toaDao.getTotalSeatsByMaTau(maTau);
            int sold = veDao.getSoldByLichTrinh(lt.getMaLichTrinh());
            int available = totalSeats - sold;

            model.addRow(new Object[]{
                lt.getMaLichTrinh(),
                maTau,
                sdf.format(lt.getThoiGianKhoiHanh()),
                sdf.format(lt.getThoiGianDuKienDen()),
                tenGaDi,
                tenGaDen,
                available + " chỗ"
            });
        }

        table.setModel(model);
    }

    private void lamMoi() {
        try {
            System.out.println("\n==================== [LÀM MỚI - RESET CHUẨN] ====================");

            // ============================================================
            // 1) NHẢ TOÀN BỘ GHẾ "Đang giữ" (bộ nhớ + quét toa đang hiển thị)
            // ============================================================
            java.util.LinkedHashSet<String> maChoNgoiCanNha = new java.util.LinkedHashSet<>();

            // 1A) Gom ghế từ BỘ NHỚ (lượt đi)
            if (danhSachGheDaChonDi != null) {
                for (GheBoNhoTam g : danhSachGheDaChonDi) {
                    if (g != null && g.getMaChoNgoi() != null && !g.getMaChoNgoi().trim().isEmpty()) {
                        maChoNgoiCanNha.add(g.getMaChoNgoi().trim());
                    }
                }
            }

            // 1B) Gom ghế từ BỘ NHỚ (lượt về)
            if (danhSachGheDaChonVe != null) {
                for (GheBoNhoTam g : danhSachGheDaChonVe) {
                    if (g != null && g.getMaChoNgoi() != null && !g.getMaChoNgoi().trim().isEmpty()) {
                        maChoNgoiCanNha.add(g.getMaChoNgoi().trim());
                    }
                }
            }

            // 1C) Gom thêm ghế "Đang giữ" từ CSDL theo TOA đang hiển thị hiện tại
            //      (fix case: mất bộ nhớ nhưng DB vẫn "Đang giữ")
            try {
                int selectedTrainIndex = isDangXemLuotDi ? selectedTrainIndexDi : selectedTrainIndexVe;
                int selectedCoachIndex = isDangXemLuotDi ? selectedCoachIndexDi : selectedCoachIndexVe;
                java.util.List<LichTrinh> selectedLichTrinhList = isDangXemLuotDi ? lichTrinhDi : lichTrinhVe;

                if (selectedLichTrinhList != null && !selectedLichTrinhList.isEmpty()
                        && selectedTrainIndex >= 0 && selectedTrainIndex < selectedLichTrinhList.size()
                        && selectedCoachIndex >= 0
                        && toaDao != null && choNgoiDao != null) {

                    LichTrinh lt = selectedLichTrinhList.get(selectedTrainIndex);
                    String maTau = lt.getMaTau();

                    java.util.List<ToaTau> toas = toaDao.getToaByMaTau(maTau);
                    if (toas != null && !toas.isEmpty() && selectedCoachIndex < toas.size()) {

                        ToaTau toaHienTai = toas.get(selectedCoachIndex);
                        String maToa = toaHienTai.getMaToa();

                        java.util.List<ChoNgoi> chos = choNgoiDao.getByToa(maToa);
                        if (chos != null) {
                            for (ChoNgoi cn : chos) {
                                if (cn == null) continue;
                                String tt = cn.getTrangThaiCho();
                                if (tt != null && tt.trim().equalsIgnoreCase("Đang giữ")) {
                                    String maCho = cn.getMaChoNgoi();
                                    if (maCho != null && !maCho.trim().isEmpty()) {
                                        maChoNgoiCanNha.add(maCho.trim());
                                    }
                                }
                            }
                        }

                        System.out.println("🔎 Quét toa hiện tại từ CSDL để nhả ghế: " + maToa);
                    }
                }
            } catch (Exception exScan) {
                System.out.println("⚠️ Quét toa hiện tại thất bại: " + exScan.getMessage());
            }

            // 1D) Update DB: CHỈ nhả nếu DB đang là "Đang giữ"
            if (maChoNgoiCanNha.isEmpty()) {
                System.out.println("ℹ Không có ghế nào cần nhả.");
            } else {
                System.out.println("🔁 Số ghế cần nhả (Đang giữ -> Ghế trống): " + maChoNgoiCanNha.size());

                int okCount = 0;
                for (String maCho : maChoNgoiCanNha) {
                    try {
                        // ✅ GIỮ NGUYÊN: chỉ check DB bằng getTrangThaiCho(), KHÔNG phát sinh getChoNgoiByMa()
                        String ttDB = choNgoiDao.getTrangThaiCho(maCho);

                        if (ttDB != null && ttDB.trim().equalsIgnoreCase("Đang giữ")) {
                            boolean ok = choNgoiDao.updateTrangThaiCho(maCho, "Ghế trống");
                            if (ok) okCount++;
                            System.out.println("   - " + maCho + " : Đang giữ -> Ghế trống | " + (ok ? "OK" : "FAIL"));
                        } else {
                            System.out.println("   - " + maCho + " : BỎ QUA (DB=" + ttDB + ")");
                        }
                    } catch (Exception exSeat) {
                        System.out.println("   - " + maCho + " : ERROR " + exSeat.getMessage());
                    }
                }

                System.out.println("✅ Nhả ghế xong: " + okCount + "/" + maChoNgoiCanNha.size());
            }

            // ============================================================
            // 2) CLEAR BỘ NHỚ (GHẾ)  + ✅ CLEAR LUÔN "LƯU TẠM" (hoaDonTamMap)
            // ============================================================
            if (selectedSeatIndicesDi != null) selectedSeatIndicesDi.clear();
            if (selectedSeatIndicesVe != null) selectedSeatIndicesVe.clear();
            if (danhSachGheDaChonDi != null) danhSachGheDaChonDi.clear();
            if (danhSachGheDaChonVe != null) danhSachGheDaChonVe.clear();

            // ✅ NEW: xóa luôn dữ liệu bấm "Lưu tạm" trong RAM
            Panel_QuanLyThanhToan.clearAllHoaDonTam();

            // ============================================================
            // 3) SET NGÀY = HÔM NAY
            // ============================================================
            java.util.Date today = java.util.Date.from(
                    java.time.LocalDate.now()
                            .atStartOfDay(java.time.ZoneId.systemDefault())
                            .toInstant()
            );
            if (jDateChooser1 != null) jDateChooser1.setDate(today);
            if (jDateChooser2 != null) jDateChooser2.setDate(today);

            // ============================================================
            // 4) SET LƯỢT = LƯỢT ĐI (tắt khứ hồi)
            // ============================================================
            isDangXemLuotDi = true;
            if (jRadioButton1 != null) jRadioButton1.setSelected(true);
            if (jRadioButton2 != null) jRadioButton2.setSelected(false);
            if (jDateChooser2 != null) jDateChooser2.setEnabled(false);

            // ============================================================
            // 5) LOAD LỊCH TRÌNH GẦN NHẤT + AUTO CHỌN (GIỮ NGUYÊN NHƯ BẠN ĐANG LÀM)
            // ============================================================
            timKiemChuyenTau();

            if (lichTrinhDi != null && !lichTrinhDi.isEmpty()) {
                try {
                    lichTrinhDi.sort(java.util.Comparator.comparing(LichTrinh::getThoiGianKhoiHanh));
                } catch (Exception ignore) {}

                selectedTrainIndexDi = 0;

                try {
                    if (jTable1 != null && jTable1.getRowCount() > 0) {
                        jTable1.setRowSelectionInterval(0, 0);
                    }
                } catch (Exception ignore) {}

                setupCoachList();
                setupSeatGrid();
            } else {
                // không có lịch trình -> vẫn refresh UI ghế/toa
                setupCoachList();
                setupSeatGrid();
            }

            System.out.println("✅ Làm mới xong (đã nhả ghế + clear bộ nhớ + clear lưu tạm).");
            System.out.println("=============================================================\n");

        } catch (Exception e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Lỗi khi làm mới: " + e.getMessage(),
                    "Lỗi",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }



    private void setupRadioButtonListeners() {
        jRadioButton1.addActionListener(e -> {
            jLabel18.setVisible(false);
            jScrollPane3.setVisible(false);
            jDateChooser2.setEnabled(false);
            jScrollPane1.setPreferredSize(new Dimension(600, 400));
            jPanel5.revalidate();
            jPanel5.repaint();
        });

        jRadioButton2.addActionListener(e -> {
            jLabel18.setVisible(true);
            jScrollPane3.setVisible(true);
            jDateChooser2.setEnabled(true);
            jScrollPane1.setPreferredSize(new Dimension(600, 200));
            jPanel5.revalidate();
            jPanel5.repaint();
        });
    }
    private void resetChonTheoLuotHienTai() {
        if (isDangXemLuotDi) {
            selectedCoachIndexDi = 0;
            selectedSeatIndicesDi.clear();
            danhSachGheDaChonDi.clear();
        } else {
            selectedCoachIndexVe = 0;
            selectedSeatIndicesVe.clear();
            danhSachGheDaChonVe.clear();
        }
    }
    private void onChonLichTrinh(boolean luotDi, String maLichTrinh, int rowIndex) {
        isDangXemLuotDi = luotDi;

        if (luotDi) {
            selectedTrainIndexDi = rowIndex;
            selectedMaLichTrinhDi = maLichTrinh;
        } else {
            selectedTrainIndexVe = rowIndex;
            selectedMaLichTrinhVe = maLichTrinh;
        }

        resetChonTheoLuotHienTai();
        setupCoachList();
        setupSeatGrid();
    }

    
    // ✅ SETUP TRAIN LIST - HỖ TRỢ CHỌN/BỎ CHỌN
    private void setupTrainList() {

        // Gỡ listener cũ để tránh bị add nhiều lần
        for (MouseListener ml : jTable1.getMouseListeners()) jTable1.removeMouseListener(ml);
        for (MouseListener ml : jTable2.getMouseListeners()) jTable2.removeMouseListener(ml);

        // Model bảng
        jTable1.setModel(new DefaultTableModel(new String[]{
                "Mã lịch trình", "Mã Tàu", "Giờ Đi", "Giờ Đến", "Ga Đi", "Ga Đến", "Chỗ Còn"
        }, 0));

        jTable2.setModel(new DefaultTableModel(new String[]{
                "Mã lịch trình", "Mã Tàu", "Giờ Đi", "Giờ Đến", "Ga Đi", "Ga Đến", "Chỗ Còn"
        }, 0));

        // =========================
        // LƯỢT ĐI
        // =========================
        jTable1.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = jTable1.rowAtPoint(e.getPoint());
                if (row < 0) return;

                jTable1.setRowSelectionInterval(row, row);

                if (row == selectedTrainIndexDi) {
                    // Bấm lại -> bỏ chọn
                    jTable1.clearSelection();
                    selectedTrainIndexDi = -1;
                    selectedCoachIndexDi = -1;

                    selectedMaLichTrinhDi = null; // ✅ FIX QUAN TRỌNG

                    selectedSeatIndicesDi.clear();
                    danhSachGheDaChonDi.clear();

                    System.out.println("❌ Đã bỏ chọn lượt đi");
                } else {
                    // Chọn mới
                    selectedTrainIndexDi = row;
                    selectedCoachIndexDi = -1;

                    // ✅ FIX: cập nhật mã lịch trình theo dòng đang chọn
                    selectedMaLichTrinhDi = String.valueOf(jTable1.getValueAt(row, 0));

                    selectedSeatIndicesDi.clear();
                    danhSachGheDaChonDi.clear();

                    System.out.println("✅ Đã chọn lượt đi: row=" + row
                            + " | maLT=" + selectedMaLichTrinhDi);
                }

                isDangXemLuotDi = true;
                setupCoachList();
                setupSeatGrid();
            }
        });

        // =========================
        // LƯỢT VỀ
        // =========================
        jTable2.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = jTable2.rowAtPoint(e.getPoint());
                if (row < 0) return;

                jTable2.setRowSelectionInterval(row, row);

                if (row == selectedTrainIndexVe) {
                    // Bấm lại -> bỏ chọn
                    jTable2.clearSelection();
                    selectedTrainIndexVe = -1;
                    selectedCoachIndexVe = -1;

                    selectedMaLichTrinhVe = null; // ✅ FIX QUAN TRỌNG

                    selectedSeatIndicesVe.clear();
                    danhSachGheDaChonVe.clear();

                    System.out.println("❌ Đã bỏ chọn lượt về");
                } else {
                    // Chọn mới
                    selectedTrainIndexVe = row;
                    selectedCoachIndexVe = -1;

                    // ✅ FIX: cập nhật mã lịch trình theo dòng đang chọn
                    selectedMaLichTrinhVe = String.valueOf(jTable2.getValueAt(row, 0));

                    selectedSeatIndicesVe.clear();
                    danhSachGheDaChonVe.clear();

                    System.out.println("✅ Đã chọn lượt về: row=" + row
                            + " | maLT=" + selectedMaLichTrinhVe);
                }

                isDangXemLuotDi = false;
                setupCoachList();
                setupSeatGrid();
            }
        });
    }


    
    // ✅ SETUP COACH LIST - HIỂN THỊ TOA THEO LƯỢT ĐI/VỀ + HIỆU ỨNG CHỌN
 // ✅ SETUP COACH LIST - HIỂN THỊ TOA THEO LƯỢT ĐI/VỀ + HIỆU ỨNG CHỌN (CHẶN ĐỔI TOA KHI ĐÃ CHỌN GHẾ)
 // ✅ SETUP COACH LIST - HIỂN THỊ TOA THEO LƯỢT ĐI/VỀ + HIỆU ỨNG CHỌN (CHẶN ĐỔI TOA KHI ĐÃ CHỌN GHẾ)
    private void setupCoachList() {
        jPanel8.removeAll();
        jPanel8.setLayout(new BoxLayout(jPanel8, BoxLayout.Y_AXIS));

        int selectedTrainIndex = isDangXemLuotDi ? selectedTrainIndexDi : selectedTrainIndexVe;
        int selectedCoachIndex = isDangXemLuotDi ? selectedCoachIndexDi : selectedCoachIndexVe;
        List<LichTrinh> selectedLichTrinhList = isDangXemLuotDi ? lichTrinhDi : lichTrinhVe;

        if (selectedLichTrinhList == null || selectedLichTrinhList.isEmpty() || selectedTrainIndex < 0) {
            JLabel msg = new JLabel("⚠️ Không có toa nào để hiển thị");
            msg.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            msg.setAlignmentX(Component.CENTER_ALIGNMENT);
            jPanel8.add(msg);
            jPanel8.revalidate();
            jPanel8.repaint();
            return;
        }

        LichTrinh lt = selectedLichTrinhList.get(selectedTrainIndex);
        String maTau = lt.getMaTau();
        List<ToaTau> toas = toaDao.getToaByMaTau(maTau);

        // ✅ list ghế bộ nhớ tạm theo lượt
        List<GheBoNhoTam> targetGheList = isDangXemLuotDi ? danhSachGheDaChonDi : danhSachGheDaChonVe;
        final String maLichTrinhHienTai = lt.getMaLichTrinh();

        if (toas != null && !toas.isEmpty()) {
            for (int i = 0; i < toas.size(); i++) {
                ToaTau toa = toas.get(i);

                JButton coachBtn = new JButton("Toa " + toa.getSoToa());
                coachBtn.setMaximumSize(new Dimension(160, 60));
                coachBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

                boolean isSelected = (i == selectedCoachIndex);

                Color bg;
                if (isSelected) {
                    bg = new Color(196, 194, 187);
                    coachBtn.setBackground(bg);
                    coachBtn.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(Color.RED, 3),
                            BorderFactory.createEmptyBorder(5, 10, 5, 10)
                    ));
                } else {
                    bg = getCoachColor(toa.getLoaiToa());
                    coachBtn.setBackground(bg);
                    coachBtn.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(Color.BLACK, 1),
                            BorderFactory.createEmptyBorder(5, 10, 5, 10)
                    ));
                }

                // ✅ SỬA: nếu VIP nền trắng => chữ đen (không còn “mất màu / không thấy”)
                String loaiToa = (toa.getLoaiToa() == null) ? "" : toa.getLoaiToa().trim();
                boolean isVIP = loaiToa.equalsIgnoreCase("VIP") || bg.equals(Color.WHITE);
                coachBtn.setForeground(isVIP ? Color.BLACK : Color.WHITE);

                coachBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));

                final int coachIndex = i;
                final int soToaHienTai = toa.getSoToa();

                coachBtn.addActionListener(e -> {
                    // ✅ TÍNH "TOA KHÓA" NGAY LÚC BẤM (KHÔNG DÙNG GIÁ TRỊ ĐÃ CHỐT TỪ LẦN VẼ UI)
                    Integer soToaKhoaNow = null;
                    if (targetGheList != null && !targetGheList.isEmpty()) {
                        for (GheBoNhoTam g : targetGheList) {
                            if (g != null && maLichTrinhHienTai != null
                                    && maLichTrinhHienTai.equalsIgnoreCase(g.getMaLichTrinh())) {
                                soToaKhoaNow = g.getSoToa();
                                break;
                            }
                        }
                    }

                    // Nếu đang có toa khóa mà bấm toa khác => chặn
                    if (soToaKhoaNow != null && soToaHienTai != soToaKhoaNow) {
                        JOptionPane.showMessageDialog(
                                this,
                                "⚠️ Bạn đã chọn ghế ở Toa " + soToaKhoaNow + " cho lịch trình này.\n\n" +
                                        "➡️ Vui lòng bỏ chọn ghế/toa hiện tại trước khi chọn toa khác.",
                                "Không thể đổi toa",
                                JOptionPane.WARNING_MESSAGE
                        );
                        return;
                    }

                    // cập nhật index theo lượt
                    if (isDangXemLuotDi) {
                        selectedCoachIndexDi = coachIndex;
                    } else {
                        selectedCoachIndexVe = coachIndex;
                    }

                    setupCoachList();
                    setupSeatGrid();
                });

                jPanel8.add(Box.createVerticalStrut(8));
                jPanel8.add(coachBtn);
            }

            jPanel8.add(Box.createVerticalGlue());
        } else {
            JLabel msg = new JLabel("⚠️ Không có toa nào để hiển thị");
            msg.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            msg.setAlignmentX(Component.CENTER_ALIGNMENT);
            jPanel8.add(msg);
        }

        jPanel8.revalidate();
        jPanel8.repaint();
    }




    // ✅ SETUP SEAT GRID - HIỂN THỊ GHẾ THEO LƯỢT ĐI/VỀ (FIXED: Giữ màu ghế đã chọn)
    /**
     * ✅ HIỂN THỊ LƯỚI GHẾ - RELOAD DỮ LIỆU MỖI LẦN GỌI
     */
    private void setupSeatGrid() {
        jPanel10.removeAll();

        int selectedTrainIndex = isDangXemLuotDi ? selectedTrainIndexDi : selectedTrainIndexVe;
        int selectedCoachIndex = isDangXemLuotDi ? selectedCoachIndexDi : selectedCoachIndexVe;
        List<LichTrinh> selectedLichTrinhList = isDangXemLuotDi ? lichTrinhDi : lichTrinhVe;

        int rows = 6;

        if (selectedTrainIndex >= 0 && selectedCoachIndex >= 0
                && selectedLichTrinhList != null && toaDao != null && choNgoiDao != null) {

            LichTrinh lt = selectedLichTrinhList.get(selectedTrainIndex);
            String maTau = lt.getMaTau();
            List<ToaTau> toas = toaDao.getToaByMaTau(maTau);

            if (toas != null && selectedCoachIndex < toas.size()) {
                ToaTau selectedToa = toas.get(selectedCoachIndex);

                // ✅ RELOAD ghế theo toa
                List<ChoNgoi> chos = choNgoiDao.getByToa(selectedToa.getMaToa());

                // ✅ KEY FIX: lấy danh sách ghế đã bán/đổi/đặt THEO MÃ LỊCH TRÌNH
                java.util.Set<String> soldSeats = veDao.getSoldSeatIdsByLichTrinh(lt.getMaLichTrinh());

                // DEBUG
                System.out.println("\n🔍 DEBUG - SeatGrid theo lịch trình:");
                System.out.println("Lịch trình: " + lt.getMaLichTrinh() + " | Tàu: " + maTau + " | Toa: " + selectedToa.getMaToa());
                System.out.println("SoldSeats size = " + (soldSeats != null ? soldSeats.size() : 0));

                Color seatColor = getSeatColor(selectedToa.getLoaiToa());

                int totalSeats = (chos != null) ? chos.size() : 0;
                rows = (int) Math.ceil(totalSeats / 4.0);
                jPanel10.setLayout(new GridLayout(rows, 5, 5, 5));

                for (int row = 0; row < rows; row++) {
                    for (int col = 0; col < 2; col++) {
                        int seatNumber = row * 4 + col;
                        JButton seatBtn = createSeatButton(seatNumber, lt, chos, seatColor, soldSeats);
                        jPanel10.add(seatBtn);
                    }

                    JLabel space = new JLabel();
                    space.setPreferredSize(new Dimension(40, 40));
                    jPanel10.add(space);

                    for (int col = 2; col < 4; col++) {
                        int seatNumber = row * 4 + col;
                        JButton seatBtn = createSeatButton(seatNumber, lt, chos, seatColor, soldSeats);
                        jPanel10.add(seatBtn);
                    }
                }

                if (isDangXemLuotDi) {
                    System.out.println("🔵 Đang hiển thị lượt ĐI - Ghế đã chọn: " + selectedSeatIndicesDi);
                } else {
                    System.out.println("🔴 Đang hiển thị lượt VỀ - Ghế đã chọn: " + selectedSeatIndicesVe);
                }
            }

        } else {
            // UI rỗng
            jPanel10.setLayout(new GridLayout(rows, 5, 5, 5));
            for (int i = 0; i < rows * 5; i++) {
                if (i % 5 == 2) {
                    jPanel10.add(new JLabel());
                } else {
                    JButton emptyBtn = new JButton();
                    emptyBtn.setEnabled(false);
                    emptyBtn.setBackground(Color.LIGHT_GRAY);
                    jPanel10.add(emptyBtn);
                }
            }
        }

        jPanel10.revalidate();
        jPanel10.repaint();
    }


    /**
     * ✅ TẠO NÚT GHẾ VỚI MÀU SẮC VÀ SỰ KIỆN
     */
    /**
     * ✅ TẠO NÚT GHẾ VỚI MÀU SẮC VÀ SỰ KIỆN
     */
 // ✅ TẠO NÚT GHẾ (FIX: màu xanh khi chọn + không dính ghế giữa lịch trình khác)
    private JButton createSeatButton(
            int seatIndex,
            LichTrinh lt,
            List<ChoNgoi> chos,
            Color seatColor,
            java.util.Set<String> soldSeats
    ) {
        boolean isEnabled = (chos != null && seatIndex < chos.size());
        int status = 0;      // 0 = trống, 1 = đã bán, 2 = đang giữ
        String giaText = "";
        ChoNgoi cn = null;

        if (isEnabled) {
            cn = chos.get(seatIndex);

            String maCho = (cn.getMaChoNgoi() != null) ? cn.getMaChoNgoi().trim() : "";
            String trangThaiCho = (cn.getTrangThaiCho() != null) ? cn.getTrangThaiCho().trim() : "";

            // ✅ Ưu tiên: ĐÃ BÁN theo lịch trình (soldSeats)
            if (!maCho.isEmpty() && soldSeats != null && soldSeats.contains(maCho)) {
                status = 1;
            } else if ("Đang giữ".equalsIgnoreCase(trangThaiCho)) {
                status = 2;
            } else {
                status = 0;
            }

            // ✅ Hiển thị giá
            double gia = cn.getGiaChoNgoi();
            if (gia >= 1_000_000) {
                giaText = String.format("%.1ftr", gia / 1_000_000);
            } else if (gia >= 1_000) {
                giaText = String.format("%.0fk", gia / 1_000);
            } else {
                giaText = String.format("%.0f", gia);
            }
        }

        String btnText = "<html><center><b>" + (seatIndex + 1) + "</b><br>"
                + "<small>" + giaText + "</small></center></html>";

        JButton seatBtn = new JButton(btnText);
        seatBtn.setPreferredSize(new Dimension(50, 50));
        seatBtn.setFont(new Font("Segoe UI", Font.PLAIN, 10));

        // Nếu không có ghế (ô trống trong grid)
        if (!isEnabled) {
            seatBtn.setEnabled(false);
            seatBtn.setBackground(Color.LIGHT_GRAY);
            return seatBtn;
        }

        // ✅ Xác định ghế có đang được chọn không (PHẢI đúng lịch trình hiện tại)
        List<Integer> targetIndexList = isDangXemLuotDi ? selectedSeatIndicesDi : selectedSeatIndicesVe;
        List<GheBoNhoTam> targetGheList = isDangXemLuotDi ? danhSachGheDaChonDi : danhSachGheDaChonVe;

        final String currentMaLT = lt.getMaLichTrinh();
        final String currentMaCho = (cn.getMaChoNgoi() != null) ? cn.getMaChoNgoi().trim() : "";

        boolean isSelected = false;
        if (!currentMaCho.isEmpty()) {
            for (GheBoNhoTam g : targetGheList) {
                if (currentMaLT.equals(g.getMaLichTrinh()) && currentMaCho.equals(g.getMaChoNgoi())) {
                    isSelected = true;
                    break;
                }
            }
        }

        // ✅ Tô màu theo trạng thái + lựa chọn (màu xanh)
        setSeatColor(seatBtn, status, isSelected, seatColor);

        // ✅ Ghế đã bán / đang giữ => khóa click
        if (status != 0) {
            seatBtn.setEnabled(false);
            return seatBtn;
        }

        final int index = seatIndex;
        final ChoNgoi finalCn = cn;

        // ✅ Click để chọn/bỏ chọn (tô xanh)
        seatBtn.addActionListener(e -> {
            String maChoNgoi = (finalCn.getMaChoNgoi() != null) ? finalCn.getMaChoNgoi().trim() : "";
            if (maChoNgoi.isEmpty()) return;

            // kiểm tra đang chọn ghế này (đúng lịch trình)
            int foundPos = -1;
            for (int i = 0; i < targetGheList.size(); i++) {
                GheBoNhoTam g = targetGheList.get(i);
                if (currentMaLT.equals(g.getMaLichTrinh()) && maChoNgoi.equals(g.getMaChoNgoi())) {
                    foundPos = i;
                    break;
                }
            }

            if (foundPos >= 0) {
                // ❎ Bỏ chọn
                targetGheList.remove(foundPos);

                // bỏ index khỏi list hiển thị màu
                targetIndexList.remove(Integer.valueOf(index));
            } else {
                // ✅ Chọn: Lưu đầy đủ thông tin ghế vào bộ nhớ tạm
                String maTau = (lt != null && lt.getMaTau() != null) ? lt.getMaTau().trim() : "";
                String maToa = "";
                int soToa = -1;
                String loaiToa = "";
                double giaVe = finalCn.getGiaChoNgoi();

                // ✅ FIX: Lấy toa theo "toa đang chọn" (không lấy từ ChoNgoi)
                try {
                    int coachIdx = isDangXemLuotDi ? selectedCoachIndexDi : selectedCoachIndexVe;

                    if (toaDao != null && !maTau.isEmpty() && coachIdx >= 0) {
                        List<ToaTau> toas = toaDao.getToaByMaTau(maTau);
                        if (toas != null && coachIdx < toas.size()) {
                            ToaTau selectedToa = toas.get(coachIdx);
                            if (selectedToa != null) {
                                maToa = (selectedToa.getMaToa() != null) ? selectedToa.getMaToa().trim() : "";
                                try { soToa = selectedToa.getSoToa(); } catch (Exception ignore) {}
                                try { loaiToa = (selectedToa.getLoaiToa() != null) ? selectedToa.getLoaiToa().trim() : ""; } catch (Exception ignore) {}
                            }
                        }
                    }

                    // fallback nếu chưa lấy được
                    if (soToa == -1) soToa = coachIdx + 1;

                } catch (Exception ex) {
                    // fallback an toàn
                    int coachIdx = isDangXemLuotDi ? selectedCoachIndexDi : selectedCoachIndexVe;
                    if (soToa == -1) soToa = coachIdx + 1;
                }

                // ✅ FIX: Tên ga lấy từ combobox (khỏi phụ thuộc getter trong LichTrinh)
                String tenGaDi = "";
                String tenGaDen = "";
                try {
                    Object o1 = jComboBox1.getSelectedItem();
                    Object o2 = jComboBox2.getSelectedItem();
                    tenGaDi = (o1 != null) ? o1.toString().trim() : "";
                    tenGaDen = (o2 != null) ? o2.toString().trim() : "";
                } catch (Exception ignore) {}

                GheBoNhoTam ghe = new GheBoNhoTam(
                        maChoNgoi,
                        maToa,
                        maTau,
                        currentMaLT,
                        finalCn.getSoGhe(),
                        soToa,
                        loaiToa,
                        giaVe,
                        isDangXemLuotDi,
                        tenGaDi,
                        tenGaDen
                );

                targetGheList.add(ghe);

                if (!targetIndexList.contains(index)) {
                    targetIndexList.add(index);
                }
            }

            // ✅ reload lại grid để cập nhật màu xanh ngay
            setupSeatGrid();
        });

        return seatBtn;
    }




    private Color getCoachColor(String loaiToa) {
        if (loaiToa == null) return new Color(70, 130, 180);

        String lt = loaiToa.trim().toUpperCase();

        // Giường nằm: DB của bạn là GN4 / GN6 (không phải "GN")
        if (lt.startsWith("GN")) return new Color(0, 0, 139);

        switch (lt) {
            case "GC":  return new Color(255, 215, 0);      // Ghế cứng
            case "GM":  return new Color(144, 238, 144);    // Ghế mềm điều hòa
            case "VIP": return Color.WHITE;                 // ✅ Toa VIP nền trắng
            default:    return new Color(70, 130, 180);
        }
    }


    private Color getSeatColor(String loaiToa) {
        switch (loaiToa) {
            case "GM": return new Color(255, 200, 100);
            case "GC": return new Color(0, 100, 0);
            case "GN4": return new Color(100, 150, 255);
            case "GN6": return new Color(150, 150, 150);
            case "TV": return new Color(128, 0, 128);
            default: return new Color(220, 220, 220);
        }
    }
    
    private LichTrinh getNearestFutureTrain(List<LichTrinh> lichTrinhList) {
        if (lichTrinhList == null || lichTrinhList.isEmpty()) return null;

        long now = System.currentTimeMillis();
        long minDiff = Long.MAX_VALUE;
        LichTrinh nearest = null;

        for (LichTrinh lt : lichTrinhList) {
            long depMillis = lt.getThoiGianKhoiHanh().getTime();
            long diff = depMillis - now;
            if (diff >= 0 && diff < minDiff) {
                minDiff = diff;
                nearest = lt;
            }
        }
        return nearest;
    }

    private void loadNearestFutureTrainWhenOpen() {
        // 1) Tính mốc thời gian: now, đầu ngày mai, đầu ngày kia
        ZoneId zone = ZoneId.systemDefault();
        java.util.Date now = new java.util.Date();

        java.sql.Timestamp tsNow = new java.sql.Timestamp(now.getTime());
        java.sql.Timestamp tsTomorrowStart = java.sql.Timestamp.valueOf(
                LocalDate.now(zone).plusDays(1).atStartOfDay()
        );
        java.sql.Timestamp tsDayAfterStart = java.sql.Timestamp.valueOf(
                LocalDate.now(zone).plusDays(2).atStartOfDay()
        );

        // 2) SQL ưu tiên hôm nay, rồi ngày mai, rồi fallback tương lai gần nhất
        final String SQL_TODAY_REMAINING = """
            SELECT TOP 1 *
            FROM LichTrinh
            WHERE TrangThai = 1
              AND ThoiGianKhoiHanh >= ?
              AND ThoiGianKhoiHanh < ?
            ORDER BY ThoiGianKhoiHanh ASC
        """;

        final String SQL_TOMORROW = """
            SELECT TOP 1 *
            FROM LichTrinh
            WHERE TrangThai = 1
              AND ThoiGianKhoiHanh >= ?
              AND ThoiGianKhoiHanh < ?
            ORDER BY ThoiGianKhoiHanh ASC
        """;

        final String SQL_FALLBACK_NEXT = """
            SELECT TOP 1 *
            FROM LichTrinh
            WHERE TrangThai = 1
              AND ThoiGianKhoiHanh > ?
            ORDER BY ThoiGianKhoiHanh ASC
        """;

        try (Connection conn = DatabaseConnection.getInstance().getConnection()) {

            LichTrinh nearest = null;

            // A) Ưu tiên: chuyến còn lại trong hôm nay
            try (PreparedStatement ps = conn.prepareStatement(SQL_TODAY_REMAINING)) {
                ps.setTimestamp(1, tsNow);
                ps.setTimestamp(2, tsTomorrowStart);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) nearest = mapLichTrinh(rs);
                }
            }

            // B) Nếu hôm nay hết chuyến -> lấy chuyến sớm nhất ngày mai
            if (nearest == null) {
                try (PreparedStatement ps = conn.prepareStatement(SQL_TOMORROW)) {
                    ps.setTimestamp(1, tsTomorrowStart);
                    ps.setTimestamp(2, tsDayAfterStart);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) nearest = mapLichTrinh(rs);
                    }
                }
            }

            // C) Fallback: tương lai gần nhất (như logic cũ)
            if (nearest == null) {
                try (PreparedStatement ps = conn.prepareStatement(SQL_FALLBACK_NEXT)) {
                    ps.setTimestamp(1, tsNow);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) nearest = mapLichTrinh(rs);
                    }
                }
            }

            // Không có lịch trình nào
            if (nearest == null) return;

            // 3) Lấy chuyến tàu + ga để set UI
            ChuyenTau ct = chuyenTauDao.getByMa(nearest.getMaChuyenTau());
            if (ct == null) return;

            String tenGaDi = gaDao.getTenGaByMa(ct.getGaDi());
            String tenGaDen = gaDao.getTenGaByMa(ct.getGaDen());

            jComboBox1.setSelectedItem(tenGaDi);
            jComboBox2.setSelectedItem(tenGaDen);

            if (nearest.getThoiGianKhoiHanh() != null) {
                jDateChooser1.setDate(new java.util.Date(nearest.getThoiGianKhoiHanh().getTime()));
            }

            // 4) Đổ dữ liệu ra bảng + set state để toa/ghế load đúng
            lichTrinhDi = new ArrayList<>();
            lichTrinhDi.add(nearest);

            selectedTrainIndexDi = 0;
            selectedCoachIndexDi = 0;
            selectedSeatIndicesDi.clear();

            isDangXemLuotDi = true;

            // QUAN TRỌNG: set mã lịch trình để ghế/toa render đúng theo lịch trình này
            selectedMaLichTrinhDi = nearest.getMaLichTrinh();

            populateTrainTable(jTable1, lichTrinhDi, ct.getGaDi(), ct.getGaDen());
            setupCoachList();
            setupSeatGrid();

            System.out.println("✅ Đã load chuyến tàu gần nhất (ưu tiên hôm nay/ngày mai)!");
        } catch (SQLException e) {
            System.err.println("❌ Lỗi loadNearestFutureTrainWhenOpen: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /** Tách riêng mapper cho sạch + dễ bảo trì */
    private LichTrinh mapLichTrinh(ResultSet rs) throws SQLException {
        LichTrinh lt = new LichTrinh();
        lt.setMaLichTrinh(rs.getString("MaLichTrinh"));
        lt.setMaChuyenTau(rs.getString("MaChuyenTau"));
        lt.setMaTau(rs.getString("maTau"));
        lt.setThoiGianKhoiHanh(rs.getTimestamp("ThoiGianKhoiHanh"));
        lt.setThoiGianDuKienDen(rs.getTimestamp("ThoiGianDuKienDen"));
        lt.setTrangThai(rs.getBoolean("TrangThai"));
        return lt;
    }


    private void populateCoachList(List<ToaTau> toas) {
        jPanel8.removeAll();
        jPanel8.setLayout(new BoxLayout(jPanel8, BoxLayout.Y_AXIS));

        if (toas == null || toas.isEmpty()) {
            JLabel label = new JLabel("⚠️ Không có toa nào để hiển thị");
            label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            label.setAlignmentX(Component.CENTER_ALIGNMENT);
            jPanel8.add(label);
        } else {
            for (ToaTau toa : toas) {
                JButton btn = new JButton("Toa " + toa.getSoToa());
                btn.setBackground(getCoachColor(toa.getLoaiToa()));
                btn.setForeground(Color.WHITE);
                btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
                btn.setMaximumSize(new Dimension(160, 50));
                btn.setAlignmentX(Component.CENTER_ALIGNMENT);

                btn.addActionListener(e -> {
                    List<ChoNgoi> choNgoiList = choNgoiDao.getChoNgoiByToa(toa.getMaToa());

                    String maLT = isDangXemLuotDi ? selectedMaLichTrinhDi : selectedMaLichTrinhVe;
                    populateSeatGrid(choNgoiList, maLT);
                });


                jPanel8.add(btn);
                jPanel8.add(Box.createRigidArea(new Dimension(0, 8)));
            }
        }

        jPanel8.revalidate();
        jPanel8.repaint();
    }

    private void populateSeatGrid(List<ChoNgoi> choNgoiList, String maLichTrinh) {
        jPanel10.removeAll();
        jPanel10.setLayout(new GridLayout(6, 5, 5, 5));

        if (choNgoiList == null || choNgoiList.isEmpty()) {
            JLabel msg = new JLabel("⚠️ Không có ghế trong toa này");
            msg.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            msg.setHorizontalAlignment(SwingConstants.CENTER);
            jPanel10.add(msg);

            jPanel10.revalidate();
            jPanel10.repaint();
            return;
        }

        // ✅ Lấy danh sách ghế đã bán/đổi/đặt theo MÃ LỊCH TRÌNH (đúng nghiệp vụ)
        Set<String> soldSeats = veDao.getSoldSeatIdsByLichTrinh(maLichTrinh);

        for (ChoNgoi cn : choNgoiList) {
            JButton btn = new JButton(String.valueOf(cn.getSoGhe()));
            btn.setFont(new Font("Segoe UI", Font.BOLD, 12));

            String maCho = (cn.getMaChoNgoi() != null) ? cn.getMaChoNgoi().trim() : "";

            // ✅ Ưu tiên theo lịch trình
            if (!maCho.isEmpty() && soldSeats.contains(maCho)) {
                btn.setBackground(Color.RED);
                btn.setEnabled(false);
            } else {
                // (Tùy chọn) chỉ dùng TrangThaiCho cho trạng thái tạm như "Đang giữ"
                if ("Đang giữ".equalsIgnoreCase(String.valueOf(cn.getTrangThaiCho()).trim())) {
                    btn.setBackground(Color.PINK);
                    btn.setEnabled(false);
                } else {
                    btn.setBackground(Color.WHITE);
                    btn.setEnabled(true);
                }
            }

            jPanel10.add(btn);
        }

        jPanel10.revalidate();
        jPanel10.repaint();
    }

    
 // ✅ SET MÀU GHẾ: TRỐNG / ĐÃ BÁN / ĐANG GIỮ / ĐANG CHỌN
    /**
     * ✅ SET MÀU GHẾ THEO TRẠNG THÁI
     * @param seatBtn Nút ghế cần tô màu
     * @param status 0 = trống, 1 = đã bán, 2 = đang giữ
     * @param isSelected Ghế có đang được chọn không
     * @param seatColor Màu mặc định (không dùng)
     */
    private void setSeatColor(JButton seatBtn, int status, boolean isSelected, Color seatColor) {

        if (isSelected) {
            // 🟢 Ghế người dùng đang chọn
            seatBtn.setBackground(new Color(100, 200, 100));
            seatBtn.setBorder(BorderFactory.createLineBorder(Color.BLACK, 3));
            seatBtn.setForeground(Color.BLACK);
            seatBtn.setOpaque(true);
            seatBtn.setContentAreaFilled(true);
            return;
        }

        switch (status) {
            case 2: // 💖 Đang giữ (MÀU HỒNG ĐẬM)
                seatBtn.setBackground(new Color(255, 105, 180));  // 🎀 Hot Pink
                seatBtn.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
                seatBtn.setForeground(Color.WHITE);
                seatBtn.setOpaque(true);
                seatBtn.setContentAreaFilled(true);
                seatBtn.setBorderPainted(true);
                break;

            case 1: // 🔴 Đã bán
                seatBtn.setBackground(new Color(255, 80, 80));
                seatBtn.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
                seatBtn.setForeground(Color.WHITE);
                seatBtn.setOpaque(true);
                seatBtn.setContentAreaFilled(true);
                break;

            case 3: // 🟢 Ghế chọn (nếu bạn muốn hỗ trợ)
                seatBtn.setBackground(new Color(0, 200, 0));
                seatBtn.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
                seatBtn.setForeground(Color.BLACK);
                seatBtn.setOpaque(true);
                seatBtn.setContentAreaFilled(true);
                break;

            default: // ⚪ Ghế trống
                seatBtn.setBackground(Color.WHITE);
                seatBtn.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
                seatBtn.setForeground(Color.BLACK);
                seatBtn.setOpaque(true);
                seatBtn.setContentAreaFilled(true);
                break;
        }
    }



    public List<Integer> getSelectedSeats() {
        return new ArrayList<>(isDangXemLuotDi ? selectedSeatIndicesDi : selectedSeatIndicesVe);
    }
    
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButtonSearch;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JComboBox<String> jComboBox2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JRadioButton jRadioButton1;
    private javax.swing.JRadioButton jRadioButton2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable jTable2;
    private JDateChooser jDateChooser1;
    private JDateChooser jDateChooser2;
    
}
