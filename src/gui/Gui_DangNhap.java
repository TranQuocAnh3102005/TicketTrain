/**
 *
 * @author 
 *  Nguyễn Nam Trung Nguyên
 */

package gui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import org.jdesktop.animation.timing.Animator;
import org.jdesktop.animation.timing.TimingTarget;
import org.jdesktop.animation.timing.TimingTargetAdapter;
import dao.Dao_DangNhap;
import entity.DangNhap;
import entity.TaiKhoan;
import swing_login.Background_Login;
import swing_login.RoundedPanel;

public class Gui_DangNhap extends javax.swing.JFrame {

    private Animator animatorLogin;
    private boolean signIn;

    private swing_login.Background_Login background1;
    private swing_login.Button cmdSignIn;
    private javax.swing.JLabel jLabel1;
    private swing_login.PasswordField txtPass;
    private swing_login.TextField txtUser;
    private javax.swing.JPanel panelLogin;
    private Dao_DangNhap dao;
    private TaiKhoan loggedInUser;

    public Gui_DangNhap() {
        setTitle("Hệ Thống Bán Vé Ga Tàu");
        setSize(1200, 700);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Icon
        ImageIcon icon = new ImageIcon(getClass().getResource("/icon/logo.png"));
        setIconImage(icon.getImage());

        initComponents();
        initAnimation();
        initEnterKey();
        dao = new Dao_DangNhap();
    }

 // -------------------------------
    // Hiệu ứng chuyển cảnh login
    // -------------------------------
    private void initAnimation() {
        TimingTarget targetLogin = new TimingTargetAdapter() {
            @Override
            public void timingEvent(float fraction) {
                if (signIn) {
                    background1.setAnimate(fraction);
                } else {
                    background1.setAnimate(1f - fraction);
                }
            }

            @Override
            public void end() {
                if (signIn) {
                    // ✅ Sau khi hiệu ứng login xong → mở giao diện bán vé ngay
                    SwingUtilities.invokeLater(() -> {
                        dispose(); // đóng login
                    });
                } else {
                    enableLogin(true);
                    txtUser.grabFocus();
                }
            }
        };

        animatorLogin = new Animator(1500, targetLogin);
        animatorLogin.setResolution(0);
    }

    // ✅ Sửa lỗi cú pháp phần xử lý phím Enter
    private void initEnterKey() {
        txtUser.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    txtPass.requestFocus(); // chuyển xuống ô mật khẩu
                }
            }
        });

        txtPass.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    cmdSignIn.doClick(); // tự động đăng nhập
                }
            }
        });
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        background1 = new swing_login.Background_Login();
        panelLogin = new javax.swing.JPanel();

        // ✅ Dùng RoundedPanel để chứa form login
        RoundedPanel formPanel = new RoundedPanel(40, new Color(230, 230, 230, 100));

        jLabel1 = new javax.swing.JLabel();
        cmdSignIn = new swing_login.Button();
        txtUser = new swing_login.TextField();
        txtPass = new swing_login.PasswordField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        background1.setLayout(new java.awt.CardLayout());
        panelLogin.setOpaque(false);

        // Logo
        jLabel1.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel1.setIcon(new ImageIcon(getClass().getResource("/icon/logo.png")));

        // Nút đăng nhập
        cmdSignIn.setBackground(new Color(0, 0, 255));
        cmdSignIn.setForeground(Color.WHITE);
        cmdSignIn.setText("Đăng nhập");
        cmdSignIn.setEffectColor(new Color(199, 196, 255));
        cmdSignIn.addActionListener(this::cmdSignInActionPerformed);

     // Làm nền trong suốt
        txtUser.setOpaque(false);
        txtUser.setForeground(Color.BLACK); // 👉 Màu chữ đen
        txtUser.setLabelText("Email");
        txtUser.setLineColor(new Color(0, 0, 255));
        txtUser.setSelectionColor(Color.black);

        txtPass.setOpaque(false);
        txtPass.setForeground(Color.BLACK); // 👉 Màu chữ đen
        txtPass.setLabelText("Mật khẩu");
        txtPass.setLineColor(new Color(0, 0, 255));
        txtPass.setSelectionColor(Color.black);



        // Bố trí bên trong RoundedPanel
        GroupLayout formLayout = new GroupLayout(formPanel);
        formPanel.setLayout(formLayout);
        formLayout.setHorizontalGroup(
            formLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addGroup(formLayout.createSequentialGroup()
                    .addGap(20)
                    .addGroup(formLayout.createParallelGroup(GroupLayout.Alignment.TRAILING)
                        .addComponent(jLabel1, GroupLayout.DEFAULT_SIZE, 300, Short.MAX_VALUE)
                        .addComponent(txtUser, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(txtPass, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(cmdSignIn, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGap(20))
        );
        formLayout.setVerticalGroup(
            formLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addGroup(formLayout.createSequentialGroup()
                    .addComponent(jLabel1)
                    .addGap(20)
                    .addComponent(txtUser, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                    .addGap(10)
                    .addComponent(txtPass, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                    .addGap(20)
                    .addComponent(cmdSignIn, GroupLayout.PREFERRED_SIZE, 40, GroupLayout.PREFERRED_SIZE)
                    .addContainerGap(20, Short.MAX_VALUE))
        );

        // Đặt RoundedPanel vào giữa màn hình
        GroupLayout panelLoginLayout = new GroupLayout(panelLogin);
        panelLogin.setLayout(panelLoginLayout);
        panelLoginLayout.setHorizontalGroup(
            panelLoginLayout.createParallelGroup(GroupLayout.Alignment.CENTER)
                .addGroup(panelLoginLayout.createSequentialGroup()
                    .addGap(430)
                    .addComponent(formPanel, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                    .addGap(430))
        );
        panelLoginLayout.setVerticalGroup(
            panelLoginLayout.createParallelGroup(GroupLayout.Alignment.CENTER)
                .addGroup(panelLoginLayout.createSequentialGroup()
                    .addGap(120)
                    .addComponent(formPanel, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                    .addGap(120))
        );

        background1.add(panelLogin, "card2");

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(background1, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);
    }

    private void cmdSignInActionPerformed(ActionEvent evt) {
        if (!animatorLogin.isRunning()) {
            signIn = true;
            String user = txtUser.getText().trim();
            String pass = String.valueOf(txtPass.getPassword());
            boolean action = true;

            if (user.isEmpty()) {
                txtUser.setHelperText("Vui lòng nhập email đã đăng ký!");
                txtUser.grabFocus();
                action = false;
            }

            if (pass.isEmpty()) {
                txtPass.setHelperText("Vui lòng nhập mật khẩu!");
                if (action) txtPass.grabFocus();
                action = false;
            }

            if (action) {
                try {
                    // ✅ Gọi DAO để kiểm tra đăng nhập
                    DangNhap loginData = new DangNhap(user, pass);
                    TaiKhoan account = dao.login(loginData);

                    if (account != null) {
                        enableLogin(false);
                        animatorLogin.start(); // hiệu ứng login
                        System.out.println("✅ Đăng nhập thành công! Xin chào " + account.getUserName());

                        SwingUtilities.invokeLater(() -> {
                            if (account.getRole() != null) {
                                switch (account.getRole()) {
                                    case QUANLY -> {
                                        java.awt.EventQueue.invokeLater(() -> new Gui_QuanLy(account).setVisible(true));
                                        dispose();
                                    }
                                    case NHANVIEN -> {
                                        java.awt.EventQueue.invokeLater(() -> new Gui_NhanVien(account).setVisible(true));
                                        dispose();
                                    }
                                    default -> {
                                        javax.swing.JOptionPane.showMessageDialog(this,
                                                "Tài khoản không có quyền hợp lệ!",
                                                "Thông báo",
                                                javax.swing.JOptionPane.WARNING_MESSAGE);
                                    }
                                }
                            } else {
                                javax.swing.JOptionPane.showMessageDialog(this,
                                        "Không xác định được vai trò người dùng!",
                                        "Lỗi",
                                        javax.swing.JOptionPane.ERROR_MESSAGE);
                            }
                        });
                    } else {
                        txtUser.setHelperText("Sai email hoặc mật khẩu!");
                        txtPass.setHelperText("Vui lòng thử lại.");
                    }

                } catch (Exception ex) {
                    ex.printStackTrace();
                    txtUser.setHelperText("Lỗi kết nối cơ sở dữ liệu!");
                    txtPass.setHelperText(ex.getMessage());
                }
            }
        }
    } 

    private void enableLogin(boolean action) {
        txtUser.setEditable(action);
        txtPass.setEditable(action);
        cmdSignIn.setEnabled(action);
    }

}
