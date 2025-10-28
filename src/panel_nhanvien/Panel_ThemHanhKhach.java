package panel_nhanvien;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import dao.Dao_KhachHang;
import entity.KhachHang;

/**
 * Form thêm hành khách mới
 * @author Nguyễn Nam Trung Nguyên
 */
public class Panel_ThemHanhKhach extends JFrame {
    
    private JTextField txtHoTenDem;
    private JTextField txtTen;
    private JTextField txtSDT;
    private JTextField txtEmail;
    private JTextField txtCCCD;
    private JTextField txtNgaySinh;
    
    private JButton btnLuu;
    private JButton btnTroLai;
    private JButton btnTroLaiTop;
    
    private Dao_KhachHang daoKhachHang;
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    
    public Panel_ThemHanhKhach() {
        setTitle("Tạo mới hành khách");
        setSize(750, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        
        daoKhachHang = new Dao_KhachHang();
        
        initUI();
        setupEvents();
    }
    
    private void initUI() {
        // Panel chính
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 245, 245));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        // === PHẦN HEADER ===
        JPanel headerPanel = createHeaderPanel();
        
        // === PHẦN TIÊU ĐỀ CHÍNH ===
        JPanel titlePanel = createTitlePanel();
        
        // === PHẦN FORM NHẬP LIỆU ===
        JPanel formPanel = createFormPanel();
        
        // === PHẦN NÚT CUỐI ===
        JPanel buttonPanel = createButtonPanel();
        
        // Thêm các panel vào main panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(245, 245, 245));
        topPanel.add(headerPanel, BorderLayout.NORTH);
        topPanel.add(titlePanel, BorderLayout.CENTER);
        
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(245, 245, 245));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        
        JLabel lblBreadcrumb = new JLabel("Bán vé / Thêm hành khách");
        lblBreadcrumb.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        lblBreadcrumb.setForeground(new Color(120, 120, 120));
        
        btnTroLaiTop = new JButton("Trở lại (ESC)");
        btnTroLaiTop.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnTroLaiTop.setBackground(new Color(224, 224, 224));
        btnTroLaiTop.setForeground(Color.BLACK);
        btnTroLaiTop.setPreferredSize(new Dimension(130, 35));
        btnTroLaiTop.setFocusPainted(false);
        btnTroLaiTop.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnTroLaiTop.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(5, 15, 5, 15)
        ));
        
        btnTroLaiTop.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btnTroLaiTop.setBackground(new Color(204, 204, 204));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                btnTroLaiTop.setBackground(new Color(224, 224, 224));
            }
        });
        
        panel.add(lblBreadcrumb, BorderLayout.WEST);
        panel.add(btnTroLaiTop, BorderLayout.EAST);
        
        return panel;
    }
    
    private JPanel createTitlePanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBackground(new Color(245, 245, 245));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        JLabel lblTitle = new JLabel("Tạo mới hành khách");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitle.setForeground(new Color(34, 34, 34));
        
        panel.add(lblTitle);
        
        return panel;
    }
    
    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(245, 245, 245));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 0, 20, 0));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 20);
        
        // Dòng 0: Số CCCD (đặt lên đầu)
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        panel.add(createLabel("Số CCCD:"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtCCCD = createTextField("Nhập số CCCD (12 số) và nhấn Enter");
        panel.add(txtCCCD, gbc);
        
        // Dòng 1: Họ Tên Đệm
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        panel.add(createLabel("Họ Tên Đệm:"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtHoTenDem = createTextField("Nhập họ tên đệm");
        panel.add(txtHoTenDem, gbc);
        
        // Dòng 2: Tên
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        panel.add(createLabel("Tên:"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtTen = createTextField("Nhập tên");
        panel.add(txtTen, gbc);
        
        // Dòng 3: Ngày Sinh
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;
        panel.add(createLabel("Ngày Sinh:"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtNgaySinh = createTextField("dd/MM/yyyy (VD: 15/05/2000)");
        panel.add(txtNgaySinh, gbc);
        
        // Dòng 4: Số Điện Thoại
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.weightx = 0;
        panel.add(createLabel("Số Điện Thoại:"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtSDT = createTextField("Nhập số điện thoại (VD: 0912345678)");
        panel.add(txtSDT, gbc);
        
        // Dòng 5: Địa Chỉ Email
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.weightx = 0;
        panel.add(createLabel("Địa Chỉ Email:"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtEmail = createTextField("example@gmail.com");
        panel.add(txtEmail, gbc);
        
        return panel;
    }
    
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        panel.setBackground(new Color(245, 245, 245));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        // Nút Lưu
        btnLuu = new JButton("✓ Lưu");
        btnLuu.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnLuu.setBackground(new Color(76, 175, 80));
        btnLuu.setForeground(Color.WHITE);
        btnLuu.setPreferredSize(new Dimension(150, 45));
        btnLuu.setFocusPainted(false);
        btnLuu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLuu.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        btnLuu.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btnLuu.setBackground(new Color(67, 160, 71));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                btnLuu.setBackground(new Color(76, 175, 80));
            }
        });
        
        // Nút Trở lại
        btnTroLai = new JButton("↩ Trở lại");
        btnTroLai.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        btnTroLai.setBackground(new Color(224, 224, 224));
        btnTroLai.setForeground(Color.BLACK);
        btnTroLai.setPreferredSize(new Dimension(150, 45));
        btnTroLai.setFocusPainted(false);
        btnTroLai.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnTroLai.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        
        btnTroLai.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btnTroLai.setBackground(new Color(204, 204, 204));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                btnTroLai.setBackground(new Color(224, 224, 224));
            }
        });
        
        panel.add(btnLuu);
        panel.add(btnTroLai);
        
        return panel;
    }
    
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        label.setForeground(new Color(85, 85, 85));
        label.setPreferredSize(new Dimension(140, 30));
        return label;
    }
    
    private JTextField createTextField(String placeholder) {
        JTextField textField = new JTextField();
        textField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        textField.setPreferredSize(new Dimension(0, 38));
        textField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        
        textField.setForeground(Color.GRAY);
        textField.setText(placeholder);
        
        textField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (textField.getText().equals(placeholder)) {
                    textField.setText("");
                    textField.setForeground(Color.BLACK);
                }
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                if (textField.getText().isEmpty()) {
                    textField.setForeground(Color.GRAY);
                    textField.setText(placeholder);
                }
            }
        });
        
        return textField;
    }
    
    /**
     * Tìm kiếm khách hàng theo CCCD
     */
    private void timKiemKhachHang() {
        String cccd = txtCCCD.getText().trim();
        
        if (cccd.isEmpty() || cccd.equals("Nhập số CCCD (12 số) và nhấn Enter")) {
            return;
        }
        
        try {
            KhachHang kh = daoKhachHang.getByCCCD(cccd);
            if (kh != null) {
                String tenDayDu = kh.getTenKH();
                String[] tenParts = tenDayDu.split("\\s+");
                
                if (tenParts.length > 1) {
                    String ten = tenParts[tenParts.length - 1];
                    String hoTenDem = tenDayDu.substring(0, tenDayDu.lastIndexOf(" ")).trim();
                    
                    txtHoTenDem.setForeground(Color.BLACK);
                    txtTen.setForeground(Color.BLACK);
                    txtHoTenDem.setText(hoTenDem);
                    txtTen.setText(ten);
                } else {
                    txtHoTenDem.setForeground(Color.BLACK);
                    txtTen.setForeground(Color.BLACK);
                    txtHoTenDem.setText("");
                    txtTen.setText(tenDayDu);
                }
                
                txtSDT.setForeground(Color.BLACK);
                txtSDT.setText(kh.getSdt() != null ? kh.getSdt() : "");
                
                txtEmail.setForeground(Color.BLACK);
                txtEmail.setText(kh.getEmail() != null ? kh.getEmail() : "");
                
                if (kh.getNgaySinh() != null) {
                    txtNgaySinh.setForeground(Color.BLACK);
                    txtNgaySinh.setText(kh.getNgaySinh().format(dateFormatter));
                }
                
                JOptionPane.showMessageDialog(this, 
                    "Đã tìm thấy khách hàng: " + kh.getTenKH(), 
                    "Thông báo", 
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Không tìm thấy khách hàng với CCCD: " + cccd + "\nVui lòng nhập thông tin mới!", 
                    "Thông báo", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Lỗi khi tìm kiếm: " + ex.getMessage(), 
                "Lỗi", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void setupEvents() {
        ActionListener troLaiAction = e -> dispose();
        btnTroLai.addActionListener(troLaiAction);
        btnTroLaiTop.addActionListener(troLaiAction);
        
        KeyStroke escapeKeyStroke = KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0);
        getRootPane().registerKeyboardAction(troLaiAction, escapeKeyStroke, JComponent.WHEN_IN_FOCUSED_WINDOW);
        
        // Sự kiện Enter cho ô CCCD
        txtCCCD.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    timKiemKhachHang();
                }
            }
        });
    }
    
    // ========== GETTER METHODS ==========
    
    public JTextField getTxtHoTenDem() {
        return txtHoTenDem;
    }
    
    public JTextField getTxtTen() {
        return txtTen;
    }
    
    public JTextField getTxtSDT() {
        return txtSDT;
    }
    
    public JTextField getTxtEmail() {
        return txtEmail;
    }
    
    public JTextField getTxtCCCD() {
        return txtCCCD;
    }
    
    public JTextField getTxtNgaySinh() {
        return txtNgaySinh;
    }
    
    public JButton getBtnLuu() {
        return btnLuu;
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            Panel_ThemHanhKhach form = new Panel_ThemHanhKhach();
            form.setVisible(true);
        });
    }
}