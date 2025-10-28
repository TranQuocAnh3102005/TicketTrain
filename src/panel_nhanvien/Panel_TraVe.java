package panel_nhanvien;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * @author Nguyễn Nam Trung Nguyên
 */
public class Panel_TraVe extends JPanel {

    // Components
    private JTable ticketTable;
    private JTable returnedTicketTable;
    private JTextField txtSearch;
    private JTextField txtGiaVe;
    private JTextField txtPhanTramHoan;
    private JTextField txtTienHoanTra;
    private JButton btnTim;
    private JButton btnTraVe;
    private JButton btnHuyVe;
    private DefaultTableModel ticketTableModel;
    private DefaultTableModel returnedTableModel;

    public Panel_TraVe() {
        initComponents();
        btnTim.addActionListener(e -> searchTicket());
        btnTraVe.addActionListener(e -> returnTicket());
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
     * Tạo Panel A - Phần tìm vé và bảng thông tin vé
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

        String[] columns = {"Mã vé", "Tên", "Thời gian khởi hành", "Thời gian đến", "Ga đi", "Ga đến", "Toa - Loại ghế", "Loại", "Giá"};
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

        JScrollPane scrollPane = new JScrollPane(ticketTable);
        scrollPane.setPreferredSize(new Dimension(0, 200));

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Tạo Panel B1 - Thông tin giá và nút chức năng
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
        panel.add(Box.createVerticalStrut(20));

        JPanel pnlGia = createInputRow("Giá vé:");
        txtGiaVe = (JTextField) pnlGia.getComponent(1);
        txtGiaVe.setEditable(false);
        panel.add(pnlGia);
        panel.add(Box.createVerticalStrut(15));

        JPanel pnlPhanTram = createInputRow("Phần trăm hoàn (%):");
        txtPhanTramHoan = (JTextField) pnlPhanTram.getComponent(1);
        txtPhanTramHoan.setEditable(false);
        panel.add(pnlPhanTram);
        panel.add(Box.createVerticalStrut(15));

        JPanel pnlHoanTra = createInputRow("Tiền hoàn trả:");
        txtTienHoanTra = (JTextField) pnlHoanTra.getComponent(1);
        txtTienHoanTra.setEditable(false);
        panel.add(pnlHoanTra);
        panel.add(Box.createVerticalStrut(25));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setBackground(new Color(250, 250, 250));
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnTraVe = new JButton("Trả vé");
        btnTraVe.setFont(new Font("Arial", Font.BOLD, 14));
        btnTraVe.setPreferredSize(new Dimension(120, 40));
        btnTraVe.setBackground(new Color(34, 139, 34));
        btnTraVe.setForeground(Color.black);
        btnTraVe.setFocusPainted(false);
        btnTraVe.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnHuyVe = new JButton("Hủy vé");
        btnHuyVe.setFont(new Font("Arial", Font.BOLD, 14));
        btnHuyVe.setPreferredSize(new Dimension(120, 40));
        btnHuyVe.setBackground(new Color(220, 20, 60));
        btnHuyVe.setForeground(Color.black);
        btnHuyVe.setFocusPainted(false);
        btnHuyVe.setCursor(new Cursor(Cursor.HAND_CURSOR));

        buttonPanel.add(btnTraVe);
        buttonPanel.add(btnHuyVe);

        panel.add(buttonPanel);
        panel.add(Box.createVerticalGlue());

        return panel;
    }

    /**
     * Tạo Panel B2 - Danh sách vé đã trả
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

        String[] columns = {"Mã vé", "Thời gian khởi hành", "Ga đi", "Ga đến", "Loại"};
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
     * Tạo hàng input với label và textfield
     */
    private JPanel createInputRow(String labelText) {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setBackground(new Color(250, 250, 250));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Arial", Font.PLAIN, 14));
        label.setPreferredSize(new Dimension(150, 30));

        JTextField textField = new JTextField();
        textField.setFont(new Font("Arial", Font.PLAIN, 14));
        textField.setPreferredSize(new Dimension(200, 30));

        panel.add(label, BorderLayout.WEST);
        panel.add(textField, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Tìm kiếm vé từ cơ sở dữ liệu
     */
    private void searchTicket() {
        String ticketId = txtSearch.getText().trim();
        ticketTableModel.setRowCount(0); // Xóa dữ liệu bảng hiện tại
        txtGiaVe.setText("");
        txtPhanTramHoan.setText("");
        txtTienHoanTra.setText("");

        String url = "jdbc:sqlserver://localhost:1433;databaseName=TrainTicketSystem;encrypt=false";
        String user = "sa";
        String password = "sapassword";
        String query = ticketId.isEmpty() ?
                "SELECT v.MaVe, v.TenHanhKhach, lt.ThoiGianKhoiHanh, lt.ThoiGianDuKienDen, lt.gaDi, lt.gaDen, v.maSoCho, v.MaLoaiVe, v.GiaVe " +
                        "FROM Ve v " +
                        "JOIN LichTrinh lt ON v.maLichTrinh = lt.MaLichTrinh" :
                "SELECT v.MaVe, v.TenHanhKhach, lt.ThoiGianKhoiHanh, lt.ThoiGianDuKienDen, lt.gaDi, lt.gaDen, v.maSoCho, v.MaLoaiVe, v.GiaVe " +
                        "FROM Ve v " +
                        "JOIN LichTrinh lt ON v.maLichTrinh = lt.MaLichTrinh " +
                        "WHERE v.MaVe = ?";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            if (!ticketId.isEmpty()) {
                stmt.setString(1, ticketId);
            }

            ResultSet rs = stmt.executeQuery();
            boolean hasResults = false;
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

            while (rs.next()) {
                hasResults = true;
                ticketTableModel.addRow(new Object[]{
                        rs.getString("MaVe"),
                        rs.getString("TenHanhKhach"),
                        sdf.format(rs.getTimestamp("ThoiGianKhoiHanh")),
                        sdf.format(rs.getTimestamp("ThoiGianDuKienDen")),
                        rs.getString("gaDi"),
                        rs.getString("gaDen"),
                        rs.getString("maSoCho"),
                        rs.getString("MaLoaiVe"),
                        rs.getBigDecimal("GiaVe")
                });

                // Cập nhật thông tin giá vé
                txtGiaVe.setText(rs.getBigDecimal("GiaVe").toString());
            }

            if (!hasResults && !ticketId.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Không tìm thấy vé với mã: " + ticketId, "Thông báo", JOptionPane.WARNING_MESSAGE);
            } else if (!hasResults) {
                JOptionPane.showMessageDialog(this, "Không có vé nào trong cơ sở dữ liệu", "Thông báo", JOptionPane.WARNING_MESSAGE);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi kết nối cơ sở dữ liệu: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Xử lý trả vé
     */
    private void returnTicket() {
        int selectedRow = ticketTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một vé để trả!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String maVe = (String) ticketTableModel.getValueAt(selectedRow, 0);
        String thoiGianKhoiHanhStr = (String) ticketTableModel.getValueAt(selectedRow, 2);
        String gaDi = (String) ticketTableModel.getValueAt(selectedRow, 4);
        String gaDen = (String) ticketTableModel.getValueAt(selectedRow, 5);
        String maLoaiVe = (String) ticketTableModel.getValueAt(selectedRow, 7);
        String giaVeStr = txtGiaVe.getText();

        if (giaVeStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không có thông tin giá vé!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // Parse thời gian khởi hành
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date thoiGianKhoiHanh = sdf.parse(thoiGianKhoiHanhStr);
            Date currentTime = new Date();

            // Tính khoảng thời gian (giờ) từ hiện tại đến thời gian khởi hành
            long diffInMillies = thoiGianKhoiHanh.getTime() - currentTime.getTime();
            long diffInHours = diffInMillies / (1000 * 60 * 60);

            // Tính toán phần trăm hoàn và tiền hoàn trả
            double giaVe = Double.parseDouble(giaVeStr);
            double phanTramHoan;
            double tienHoanTra;

            if (diffInHours >= 24) {
                phanTramHoan = 80.0;
                tienHoanTra = giaVe * (phanTramHoan / 100);
            } else {
                phanTramHoan = 0.0;
                tienHoanTra = 0.0;
            }

            // Hiển thị phần trăm hoàn và tiền hoàn trả
            txtPhanTramHoan.setText(String.format("%.1f", phanTramHoan));
            txtTienHoanTra.setText(String.format("%.2f", tienHoanTra));

            // Nếu trả vé hợp lệ (≥ 24 giờ), thực hiện trả vé
            if (diffInHours >= 24) {
                // Thêm vào bảng vé đã trả
                returnedTableModel.addRow(new Object[]{
                        maVe,
                        thoiGianKhoiHanhStr,
                        gaDi,
                        gaDen,
                        maLoaiVe
                });

                // Xóa vé khỏi bảng vé
                ticketTableModel.removeRow(selectedRow);

                // Xóa vé khỏi cơ sở dữ liệu
                String url = "jdbc:sqlserver://localhost:1433;databaseName=TrainTicketSystem;encrypt=false";
                String user = "sa";
                String password = "sapassword";
                String deleteQuery = "DELETE FROM Ve WHERE MaVe = ?";

                try (Connection conn = DriverManager.getConnection(url, user, password);
                     PreparedStatement stmt = conn.prepareStatement(deleteQuery)) {
                    stmt.setString(1, maVe);
                    stmt.executeUpdate();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Lỗi khi xóa vé khỏi cơ sở dữ liệu: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                JOptionPane.showMessageDialog(this, "Trả vé thành công! Tiền hoàn trả: " + String.format("%.2f", tienHoanTra), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Không thể trả vé dưới 24 giờ trước giờ tàu chạy!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi xử lý trả vé: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Getter methods
     */
    public JTable getTicketTable() { return ticketTable; }
    public JTable getReturnedTicketTable() { return returnedTicketTable; }
    public JTextField getTxtSearch() { return txtSearch; }
    public JTextField getTxtGiaVe() { return txtGiaVe; }
    public JTextField getTxtPhanTramHoan() { return txtPhanTramHoan; }
    public JTextField getTxtTienHoanTra() { return txtTienHoanTra; }
    public JButton getBtnTim() { return btnTim; }
    public JButton getBtnTraVe() { return btnTraVe; }
    public JButton getBtnHuyVe() { return btnHuyVe; }
    public DefaultTableModel getTicketTableModel() { return ticketTableModel; }
    public DefaultTableModel getReturnedTableModel() { return returnedTableModel; }
}