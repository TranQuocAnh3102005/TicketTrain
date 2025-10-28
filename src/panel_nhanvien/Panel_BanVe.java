/**
 * @author Nguyễn Nam Trung Nguyên
 */
package panel_nhanvien;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.toedter.calendar.JDateChooser;

import connect_database.DatabaseConnection;
import dao.*;
import entity.*;

public class Panel_BanVe extends javax.swing.JPanel {

    private int selectedTrainIndex = -1;
    private int selectedCoachIndex = -1;
    
    // ✅ THAY ĐỔI: Từ int sang List để lưu nhiều ghế
    private List<Integer> selectedSeatIndices = new ArrayList<>();
    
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
    
    private JPanel mainPanel;

    public Panel_BanVe(JPanel mainPanel) {
        this.mainPanel = mainPanel; // BẮT BUỘC
        initDatabase();
        initComponents();
        loadGaData();
        // gọi lấy 
        loadNearestFutureTrainWhenOpen();
        
     // Sau khi combobox có item → mới được phép chọn ga & hiển thị lịch trình gần nhất
        SwingUtilities.invokeLater(() -> {
            loadNearestFutureTrainWhenOpen();
        });
        setupTrainList();
        setupCoachList();
        setupSeatGrid();
        setupRadioButtonListeners();
    }
   

    private void initDatabase() {
        try {
            // ✅ Lấy 1 kết nối duy nhất từ DatabaseConnection
            connection = DatabaseConnection.getInstance().getConnection();

            if (connection != null) {
                // ✅ Truyền connection chung vào tất cả DAO
                gaDao = new Dao_GaTau(); // Cái này ít dùng nên để riêng
                lichTrinhDao = new Dao_LichTrinh(connection);
                chuyenTauDao = new Dao_ChuyenTau(connection);
                toaDao = new Dao_ToaTau(connection);
                choNgoiDao = new Dao_ChoNgoi(connection);
               
                veDao = new Dao_VeTau(connection);
                loaiToaDao = new Dao_LoaiToa(connection);
                khoangCachGaDao = new Dao_KhoangCachGa(connection);

                System.out.println("✅ Khởi tạo DAO với cùng Connection thành công!");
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
                    jComboBox1.setSelectedIndex(0);
                    jComboBox2.setSelectedIndex(1);
                }

                if (jComboBox1.getItemCount() > 0 && jComboBox2.getItemCount() > 0) {
                    String gaDi = (String) jComboBox1.getSelectedItem();
                    String gaDen = (String) jComboBox2.getSelectedItem();

                    if (gaDi != null && gaDen != null && !gaDi.equals(gaDen)) {
                        List<LichTrinh> lichTrinhList = lichTrinhDao.getLichTrinhTheoGa(gaDi, gaDen);
                        System.out.println("✅ Tìm thấy " + lichTrinhList.size() + " lịch trình từ " + gaDi + " → " + gaDen);

                        // ✅ Hiển thị dữ liệu ra bảng
                        populateTrainTable(jTable1, lichTrinhList, gaDi, gaDen);
                    } else {
                        System.out.println("⚠️ Hai ga giống nhau hoặc null, không truy vấn.");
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
        
        jPanel2 = new javax.swing.JPanel();
        buttonGroup1 = new javax.swing.ButtonGroup();
        jRadioButton1 = new javax.swing.JRadioButton();
        jRadioButton2 = new javax.swing.JRadioButton();
        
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
        jLabel21 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        jLabel23 = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        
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

        setBackground(new java.awt.Color(250, 250, 250));
        setPreferredSize(new java.awt.Dimension(1200, 700));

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
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yy");
            jDateChooser1.setDate(sdf.parse("10/10/25"));
        } catch (Exception e) {
            e.printStackTrace();
        }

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
        );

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

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        jLabel5.setText("■");
        jLabel5.setForeground(new Color(100, 200, 100));
        jLabel5.setFont(new Font("Arial", Font.BOLD, 20));
        jLabel6.setText("Đang chọn");
        jLabel6.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        jLabel7.setText("■");
        jLabel7.setForeground(Color.WHITE);
        jLabel7.setBackground(Color.WHITE);
        jLabel7.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        jLabel7.setOpaque(true);
        jLabel8.setText("Chỗ trống");
        jLabel8.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        jLabel9.setText("■");
        jLabel9.setForeground(new Color(255, 100, 100));
        jLabel9.setFont(new Font("Arial", Font.BOLD, 20));
        jLabel10.setText("Chỗ đầy");
        jLabel10.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        jLabel11.setText("■");
        jLabel11.setForeground(new Color(0, 0, 139));
        jLabel11.setFont(new Font("Arial", Font.BOLD, 20));
        jLabel12.setText("Toa giường nằm");
        jLabel12.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        jLabel13.setText("■");
        jLabel13.setForeground(new Color(255, 215, 0));
        jLabel13.setFont(new Font("Arial", Font.BOLD, 20));
        jLabel14.setText("Toa ngồi cứng");
        jLabel14.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        jLabel15.setText("■");
        jLabel15.setForeground(new Color(144, 238, 144));
        jLabel15.setFont(new Font("Arial", Font.BOLD, 20));
        jLabel16.setText("Toa ngồi mềm");
        jLabel16.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        GroupLayout jPanel3Layout = new GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createSequentialGroup()
                .addComponent(jLabel5)
                .addGap(5)
                .addComponent(jLabel6)
                .addGap(20)
                .addComponent(jLabel7)
                .addGap(5)
                .addComponent(jLabel8)
                .addGap(20)
                .addComponent(jLabel9)
                .addGap(5)
                .addComponent(jLabel10)
                .addGap(20)
                .addComponent(jLabel11)
                .addGap(5)
                .addComponent(jLabel12)
                .addGap(20)
                .addComponent(jLabel13)
                .addGap(5)
                .addComponent(jLabel14)
                .addGap(20)
                .addComponent(jLabel15)
                .addGap(5)
                .addComponent(jLabel16)
                .addContainerGap(GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(GroupLayout.Alignment.CENTER)
            .addComponent(jLabel5)
            .addComponent(jLabel6)
            .addComponent(jLabel7)
            .addComponent(jLabel8)
            .addComponent(jLabel9)
            .addComponent(jLabel10)
            .addComponent(jLabel11)
            .addComponent(jLabel12)
            .addComponent(jLabel13)
            .addComponent(jLabel14)
            .addComponent(jLabel15)
            .addComponent(jLabel16)
        );

        jPanel4.setBackground(new java.awt.Color(250, 250, 250));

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

    private void chuyenSangThanhToan() {
        if (selectedSeatIndices.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Vui lòng chọn ít nhất một ghế trước khi thanh toán!",
                "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (selectedTrainIndex < 0 || selectedCoachIndex < 0) {
            JOptionPane.showMessageDialog(this,
                "Vui lòng chọn chuyến tàu và toa trước!",
                "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (mainPanel == null) {
            JOptionPane.showMessageDialog(this,
                "Lỗi hệ thống: mainPanel chưa được khởi tạo!",
                "Lỗi Nghiêm Trọng", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            List<LichTrinh> selectedLichTrinhList = jRadioButton1.isSelected() ? lichTrinhDi : lichTrinhVe;
            LichTrinh lt = selectedLichTrinhList.get(selectedTrainIndex);
            List<ToaTau> toas = toaDao.getToaByChuyenTau(lt.getMaChuyenTau());
            ToaTau selectedToa = toas.get(selectedCoachIndex);
            List<ChoNgoi> chos = choNgoiDao.getByToa(selectedToa.getMaToa());

            String tenGaDi = gaDao.getTenGaByMa(lt.getGaDi());
            String tenGaDen = gaDao.getTenGaByMa(lt.getGaDen());
            ChuyenTau ct = chuyenTauDao.getByMa(lt.getMaChuyenTau());

            List<VeTau> danhSachVeTam = new ArrayList<>();
            for (int seatIdx : selectedSeatIndices) {
                if (seatIdx < chos.size()) {
                    ChoNgoi cn = chos.get(seatIdx);
                    VeTau veTam = new VeTau();
                    veTam.setMaVe("TEMP_" + System.currentTimeMillis() + "_" + seatIdx);
                    veTam.setMaLichTrinh(lt.getMaLichTrinh());
                    veTam.setMaSoCho(cn.getMaChoNgoi());
                    veTam.setGiaVe(java.math.BigDecimal.valueOf(cn.getGiaChoNgoi()));
                    veTam.setGiaGiam(java.math.BigDecimal.ZERO);
                    veTam.setTinhTrangVe("Chưa thanh toán");
                    veTam.setKhuHoi(jRadioButton2.isSelected());
                    veTam.setTenHanhKhach(tenGaDi + " → " + tenGaDen + " - " + ct.getTenChuyenTau());
                    danhSachVeTam.add(veTam);
                }
            }

            Map<String, Object> thongTinBoSung = new HashMap<>();
            thongTinBoSung.put("tenGaDi", tenGaDi);
            thongTinBoSung.put("tenGaDen", tenGaDen);
            thongTinBoSung.put("tenChuyenTau", ct.getTenChuyenTau());
            thongTinBoSung.put("thoiGianKhoiHanh", lt.getThoiGianKhoiHanh());
            thongTinBoSung.put("thoiGianDen", lt.getThoiGianDuKienDen());
            thongTinBoSung.put("soToa", selectedToa.getSoToa());
            thongTinBoSung.put("loaiToa", selectedToa.getLoaiToa());

            // TRUYỀN mainPanel QUA
            Panel_ThanhToan thanhToanPanel = new Panel_ThanhToan(danhSachVeTam, thongTinBoSung, mainPanel);

            mainPanel.removeAll();
            mainPanel.add(thanhToanPanel);
            mainPanel.revalidate();
            mainPanel.repaint();

            System.out.println("Đã chuyển sang màn hình Thanh Toán với " + danhSachVeTam.size() + " vé!");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Lỗi khi chuyển sang thanh toán: " + e.getMessage(),
                "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    
    private void timKiemChuyenTau() {
        String tenGaDi = (String) jComboBox1.getSelectedItem();
        String tenGaDen = (String) jComboBox2.getSelectedItem();
        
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
        
        String maGaDi = gaDao.getMaGaByTenGa(tenGaDi);
        String maGaDen = gaDao.getMaGaByTenGa(tenGaDen);
        
        java.util.Date ngayDi = jDateChooser1.getDate();
        lichTrinhDi = lichTrinhDao.getLichTrinhByGaAndNgay(maGaDi, maGaDen, ngayDi);
        
        if (jRadioButton2.isSelected()) {
            java.util.Date ngayVe = jDateChooser2.getDate();
            lichTrinhVe = lichTrinhDao.getLichTrinhByGaAndNgay(maGaDen, maGaDi, ngayVe);
        } else {
            lichTrinhVe = null;
        }
        
        populateTrainTable(jTable1, lichTrinhDi, maGaDi, maGaDen);
        if (jRadioButton2.isSelected()) {
            populateTrainTable(jTable2, lichTrinhVe, maGaDen, maGaDi);
            jLabel18.setVisible(true);
            jScrollPane3.setVisible(true);
        } else {
            jLabel18.setVisible(false);
            jScrollPane3.setVisible(false);
        }
        
        setupCoachList();
        setupSeatGrid();
    }

    private void populateTrainTable(JTable table, List<LichTrinh> list, String maGaDi, String maGaDen) {
        if (list == null || list.isEmpty()) {
            table.setModel(new DefaultTableModel(new String[]{
                "Mã Tàu", "Giờ Đi", "Giờ Đến", "Ga Đi", "Ga Đến", "Chỗ Còn"
            }, 0));
            return;
        }

        DefaultTableModel model = new DefaultTableModel(new String[]{
            "Mã Tàu", "Giờ Đi", "Giờ Đến", "Ga Đi", "Ga Đến", "Chỗ Còn"
        }, 0);

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM HH:mm");

        String tenGaDi = gaDao.getTenGaByMa(maGaDi);
        String tenGaDen = gaDao.getTenGaByMa(maGaDen);

        for (LichTrinh lt : list) {
            ChuyenTau ct = chuyenTauDao.getByMa(lt.getMaChuyenTau());
            if (ct != null) {
                int totalSeats = toaDao.getTotalSeatsByChuyenTau(lt.getMaChuyenTau());
                int sold = veDao.getSoldByLichTrinh(lt.getMaLichTrinh());
                int available = totalSeats - sold;

                model.addRow(new Object[]{
                    ct.getTenChuyenTau(),
                    sdf.format(java.sql.Timestamp.valueOf(lt.getThoiGianKhoiHanh())),
                    sdf.format(java.sql.Timestamp.valueOf(lt.getThoiGianDuKienDen())),
                    tenGaDi,
                    tenGaDen,
                    available + " chỗ"
                });
            }
        }

        table.setModel(model);
    }

    private void lamMoi() {
        selectedTrainIndex = -1;
        selectedCoachIndex = -1;
        selectedSeatIndices.clear(); // ✅ Clear danh sách ghế đã chọn
        
        jRadioButton1.setSelected(true);
        jLabel18.setVisible(false);
        jScrollPane3.setVisible(false);
        jDateChooser2.setEnabled(false);
        jScrollPane1.setPreferredSize(new Dimension(600, 400));
        loadGaData();
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yy");
            jDateChooser1.setDate(sdf.parse("10/10/25"));
        } catch (Exception e) {
            e.printStackTrace();
        }
        lichTrinhDi = null;
        lichTrinhVe = null;
        setupTrainList();
        setupCoachList();
        setupSeatGrid();
        jPanel5.revalidate();
        jPanel5.repaint();
        System.out.println("Đã làm mới form bán vé");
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
    


    private void setupTrainList() {
        jTable1.setModel(new DefaultTableModel(new String[]{"Mã Tàu", "Giờ Đi", "Giờ Đến", "Ga Đi", "Ga Đến", "Chỗ Còn"}, 0));
        jTable2.setModel(new DefaultTableModel(new String[]{"Mã Tàu", "Giờ Đi", "Giờ Đến", "Ga Đi", "Ga Đến", "Chỗ Còn"}, 0));

        jTable1.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selectedTrainIndex = jTable1.getSelectedRow();
                if (selectedTrainIndex >= 0 && lichTrinhDi != null) {
                    selectedMaLichTrinhDi = lichTrinhDi.get(selectedTrainIndex).getMaLichTrinh();
                    selectedCoachIndex = -1;
                    selectedSeatIndices.clear(); // ✅ Reset ghế khi chọn tàu mới
                    setupCoachList();
                    setupSeatGrid();
                }
            }
        });

        jTable2.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selectedTrainIndex = jTable2.getSelectedRow();
                if (selectedTrainIndex >= 0 && lichTrinhVe != null) {
                    selectedMaLichTrinhVe = lichTrinhVe.get(selectedTrainIndex).getMaLichTrinh();
                    selectedCoachIndex = -1;
                    selectedSeatIndices.clear(); // ✅ Reset ghế khi chọn tàu mới
                    setupCoachList();
                    setupSeatGrid();
                }
            }
        });
    }

    private void setupCoachList() {
        jPanel8.removeAll();
        jPanel8.setLayout(new BoxLayout(jPanel8, BoxLayout.Y_AXIS));

        // ✅ Thêm kiểm tra an toàn
        List<LichTrinh> selectedLichTrinhList = jRadioButton1.isSelected() ? lichTrinhDi : lichTrinhVe;
        if (selectedLichTrinhList == null || selectedLichTrinhList.isEmpty() || selectedTrainIndex < 0) {
            JLabel msg = new JLabel("⚠️ Không có toa nào để hiển thị");
            msg.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            msg.setAlignmentX(Component.CENTER_ALIGNMENT);
            jPanel8.add(msg);
            jPanel8.revalidate();
            jPanel8.repaint();
            return;
        }

        // ✅ Sau khi qua được kiểm tra -> xử lý như cũ
        LichTrinh lt = selectedLichTrinhList.get(selectedTrainIndex);
        List<ToaTau> toas = toaDao.getToaByChuyenTau(lt.getMaChuyenTau());

        if (toas != null && !toas.isEmpty()) {
            for (int i = 0; i < toas.size(); i++) {
                ToaTau toa = toas.get(i);
                JButton coachBtn = new JButton("Toa " + toa.getSoToa());
                coachBtn.setMaximumSize(new Dimension(160, 60));
                coachBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
                coachBtn.setBackground(getCoachColor(toa.getLoaiToa()));
                coachBtn.setForeground(Color.WHITE);
                coachBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
                coachBtn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Color.BLACK, 1),
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)
                ));

                final int coachIndex = i;
                coachBtn.addActionListener(e -> {
                    selectedCoachIndex = coachIndex;
                    selectedSeatIndices.clear();
                    setupSeatGrid();
                });

                jPanel8.add(coachBtn);
                jPanel8.add(Box.createRigidArea(new Dimension(0, 10)));
            }
        } else {
            JLabel noCoach = new JLabel("⚠️ Chưa có toa cho chuyến tàu này");
            noCoach.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            noCoach.setAlignmentX(Component.CENTER_ALIGNMENT);
            jPanel8.add(noCoach);
        }

        jPanel8.revalidate();
        jPanel8.repaint();
    }


    private void setupSeatGrid() {
        jPanel10.removeAll();

        List<LichTrinh> selectedLichTrinhList = jRadioButton1.isSelected() ? lichTrinhDi : lichTrinhVe;

        int rows = 6;
        if (selectedTrainIndex >= 0 && selectedCoachIndex >= 0 
                && selectedLichTrinhList != null && toaDao != null && choNgoiDao != null) {
            LichTrinh lt = selectedLichTrinhList.get(selectedTrainIndex);
            List<ToaTau> toas = toaDao.getToaByChuyenTau(lt.getMaChuyenTau());
            if (toas != null && selectedCoachIndex < toas.size()) {
                ToaTau selectedToa = toas.get(selectedCoachIndex);
                List<ChoNgoi> chos = choNgoiDao.getByToa(selectedToa.getMaToa());

                Color seatColor = getSeatColor(selectedToa.getLoaiToa());

                int totalSeats = chos != null ? chos.size() : 0;
                rows = (int) Math.ceil(totalSeats / 4.0);

                jPanel10.setLayout(new GridLayout(rows, 5, 5, 5));

                for (int row = 0; row < rows; row++) {
                    for (int col = 0; col < 2; col++) {
                        int seatNumber = row * 4 + col;
                        JButton seatBtn = createSeatButton(seatNumber, lt, chos, seatColor);
                        jPanel10.add(seatBtn);
                    }

                    JLabel space = new JLabel();
                    space.setPreferredSize(new Dimension(40, 40));
                    jPanel10.add(space);

                    for (int col = 2; col < 4; col++) {
                        int seatNumber = row * 4 + col;
                        JButton seatBtn = createSeatButton(seatNumber, lt, chos, seatColor);
                        jPanel10.add(seatBtn);
                    }
                }
            }
        } else {
            jPanel10.setLayout(new GridLayout(rows, 5, 5, 5));
            for (int i = 0; i < rows * 4; i++) {
                JButton seatBtn = new JButton(String.valueOf(i + 1));
                seatBtn.setPreferredSize(new Dimension(40, 40));
                seatBtn.setEnabled(false);
                seatBtn.setBackground(Color.LIGHT_GRAY);
                seatBtn.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
                seatBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
                jPanel10.add(seatBtn);

                if ((i + 1) % 2 == 0 && (i + 1) % 4 != 0) {
                    JLabel space = new JLabel();
                    space.setPreferredSize(new Dimension(40, 40));
                    jPanel10.add(space);
                }
            }
        }

        jPanel10.revalidate();
        jPanel10.repaint();
    }

    // ✅ HÀM TẠO NÚT GHẾ - CẬP NHẬT ĐỂ HỖ TRỢ CHỌN NHIỀU GHẾ
    private JButton createSeatButton(int seatIndex, LichTrinh lt, List<ChoNgoi> chos, Color seatColor) {
        boolean isEnabled = seatIndex < chos.size();
        int status = 0;
        String giaText = "";
        
        if (isEnabled) {
            ChoNgoi cn = chos.get(seatIndex);
            status = veDao.isChoSold(lt.getMaLichTrinh(), cn.getMaChoNgoi()) ? 1 : 0;
            
            // ✅ LẤY GIÁ TỪ DATABASE VÀ ĐỊNH DẠNG
            double gia = cn.getGiaChoNgoi();
            if (gia >= 1000000) {
                giaText = String.format("%.1ftr", gia / 1000000); // VD: 1.2tr
            } else if (gia >= 1000) {
                giaText = String.format("%.0fk", gia / 1000); // VD: 150k
            } else {
                giaText = String.format("%.0f", gia);
            }
        }
        
        // ✅ TẠO HTML ĐỂ HIỂN THỊ 2 DÒNG: SỐ GHẾ + GIÁ
        String btnText = "<html><center><b>" + (seatIndex + 1) + "</b><br>" 
                        + "<small>" + giaText + "</small></center></html>";
        
        JButton seatBtn = new JButton(btnText);
        seatBtn.setPreferredSize(new Dimension(50, 50)); // Tăng size để chứa 2 dòng
        seatBtn.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        
        final int index = seatIndex;
        
        // ✅ SỰ KIỆN CLICK: CHỌN/BỎ CHỌN GHẾ
        seatBtn.addActionListener(e -> {
            if (selectedSeatIndices.contains(index)) {
                // ✅ NẾU ĐÃ CHỌN RỒI -> BỎ CHỌN (NHẤN LẦN 2)
                selectedSeatIndices.remove(Integer.valueOf(index));
                System.out.println("❌ Bỏ chọn ghế: " + (index + 1));
            } else {
                // ✅ CHƯA CHỌN -> THÊM VÀO DANH SÁCH
                selectedSeatIndices.add(index);
                System.out.println("✅ Chọn ghế: " + (index + 1));
            }
            setupSeatGrid(); // Refresh lại để cập nhật màu
        });
        
        // ✅ SET MÀU THEO TRẠNG THÁI
        boolean isSelected = selectedSeatIndices.contains(index);
        setSeatColor(seatBtn, status, isSelected, seatColor);
        seatBtn.setEnabled(isEnabled && status != 1);
        
        return seatBtn;
    }

    private Color getCoachColor(String loaiToa) {
        switch (loaiToa) {
            case "GN": return new Color(0, 0, 139);
            case "GC": return new Color(255, 215, 0);
            case "GM": return new Color(144, 238, 144);
            default: return new Color(70, 130, 180);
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
    
 // ✅ Hàm tìm lịch trình gần nhất trong tương lai
    private LichTrinh getNearestFutureTrain(List<LichTrinh> lichTrinhList) {
        if (lichTrinhList == null || lichTrinhList.isEmpty()) return null;

        long now = System.currentTimeMillis();
        long minDiff = Long.MAX_VALUE;
        LichTrinh nearest = null;

        for (LichTrinh lt : lichTrinhList) {
            long depMillis = java.sql.Timestamp.valueOf(lt.getThoiGianKhoiHanh()).getTime();
            long diff = depMillis - now;
            if (diff >= 0 && diff < minDiff) {
                minDiff = diff;
                nearest = lt;
            }
        }
        return nearest;
    }


    // hàm tìm kiếm lịch trình gần nhất 
 // ✅ Tự động tải lịch trình gần nhất khi mở giao diện
 // ✅ Tự động tải lịch trình gần nhất khi mở giao diện
    private void loadNearestFutureTrainWhenOpen() {
        String sql = """
            SELECT TOP 1 * 
            FROM LichTrinh
            WHERE TrangThai = 1 AND ThoiGianKhoiHanh > GETDATE()
            ORDER BY ThoiGianKhoiHanh ASC
        """;

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                LichTrinh nearest = new LichTrinh();
                nearest.setMaLichTrinh(rs.getString("MaLichTrinh"));
                nearest.setMaChuyenTau(rs.getString("MaChuyenTau"));
                nearest.setGaDi(rs.getString("GaDi"));
                nearest.setGaDen(rs.getString("GaDen"));
                nearest.setThoiGianKhoiHanh(rs.getTimestamp("ThoiGianKhoiHanh").toLocalDateTime());
                nearest.setThoiGianDuKienDen(rs.getTimestamp("ThoiGianDuKienDen").toLocalDateTime());
                nearest.setTrangThai(rs.getBoolean("TrangThai"));

                System.out.println("🎯 Chuyến tàu gần nhất: " + nearest.getMaLichTrinh());

                String tenGaDi = gaDao.getTenGaByMa(nearest.getGaDi());
                String tenGaDen = gaDao.getTenGaByMa(nearest.getGaDen());
                jComboBox1.setSelectedItem(tenGaDi);
                jComboBox2.setSelectedItem(tenGaDen);
                jDateChooser1.setDate(java.sql.Timestamp.valueOf(nearest.getThoiGianKhoiHanh()));

                // ✅ Cập nhật dữ liệu và hiển thị như khi bấm "Tra cứu"
                lichTrinhDi = new ArrayList<>();
                lichTrinhDi.add(nearest);
                selectedTrainIndex = 0;
                selectedCoachIndex = -1;

                populateTrainTable(jTable1, lichTrinhDi, nearest.getGaDi(), nearest.getGaDen());
                setupCoachList();
                setupSeatGrid();

                System.out.println("✅ Hiển thị đầy đủ toa – ghế cho chuyến tàu gần nhất!");
            } else {
                System.out.println("⚠️ Không tìm thấy lịch trình nào sắp tới!");
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Lỗi khi tải lịch trình gần nhất: " + e.getMessage(),
                "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }




 // ✅ Hiển thị danh sách toa trong bảng hoặc danh sách
    private void populateCoachList(List<ToaTau> toas) {
        jPanel8.removeAll(); // hoặc nếu bạn có bảng, có thể dùng DefaultTableModel như hướng dẫn trước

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
                    populateSeatGrid(choNgoiList);
                });

                jPanel8.add(btn);
                jPanel8.add(Box.createRigidArea(new Dimension(0, 8)));
            }
        }

        jPanel8.revalidate();
        jPanel8.repaint();
    }


    // ✅ Hiển thị ghế ngồi trong panel
    private void populateSeatGrid(List<ChoNgoi> choNgoiList) {
        jPanel10.removeAll();
        jPanel10.setLayout(new GridLayout(6, 5, 5, 5));

        if (choNgoiList == null || choNgoiList.isEmpty()) {
            JLabel msg = new JLabel("⚠️ Không có ghế trong toa này");
            msg.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            msg.setHorizontalAlignment(SwingConstants.CENTER);
            jPanel10.add(msg);
        } else {
            for (ChoNgoi cn : choNgoiList) {
                JButton btn = new JButton(String.valueOf(cn.getSoGhe()));
                btn.setFont(new Font("Segoe UI", Font.BOLD, 12));

                // ✅ Đặt màu ghế theo trạng thái
                switch (cn.getTrangThaiCho()) {
                    case "Đã bán":
                    case "Đã đặt":
                        btn.setBackground(Color.RED);
                        btn.setEnabled(false);
                        break;
                    default:
                        btn.setBackground(Color.WHITE);
                        break;
                }

                jPanel10.add(btn);
            }
        }

        jPanel10.revalidate();
        jPanel10.repaint();
    }

    
    
    private void setSeatColor(JButton seatBtn, int status, boolean isSelected, Color seatColor) {
        if (isSelected) {
            // ✅ GHẾ ĐANG CHỌN: MÀU XANH LÁ
            seatBtn.setBackground(new Color(100, 200, 100));
            seatBtn.setBorder(BorderFactory.createLineBorder(Color.BLACK, 3));
        } else if (status == 1) {
            // ✅ GHẾ ĐÃ BÁN: MÀU ĐỎ
            seatBtn.setBackground(new Color(255, 100, 100));
            seatBtn.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        } else {
            // ✅ GHẾ TRỐNG: MÀU TRẮNG
            seatBtn.setBackground(Color.WHITE);
            seatBtn.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        }
        seatBtn.setForeground(Color.BLACK);
    }

//    public void setMainPanel(JPanel mainPanel) {
//        this.mainPanel = mainPanel;
//    }
    
    // ✅ THÊM: Phương thức lấy danh sách ghế đã chọn để truyền sang Panel_ThanhToan
    public List<Integer> getSelectedSeats() {
        return new ArrayList<>(selectedSeatIndices);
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
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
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