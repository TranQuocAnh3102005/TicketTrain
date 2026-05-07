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

public class Gui_DangNhap extends JFrame {

    private Animator animatorLogin;
    private boolean signIn;

    private Background_Login background1;
    private swing_login.Button cmdSignIn;
    private JLabel jLabel1;
    private swing_login.PasswordField txtPass;
    private swing_login.TextField txtUser;
    private JPanel panelLogin;

    private Dao_DangNhap dao;

    public Gui_DangNhap() {
        setTitle("Hệ Thống Bán Vé Ga Tàu");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        // Icon
        ImageIcon icon = new ImageIcon(getClass().getResource("/icon/logo.png"));
        setIconImage(icon.getImage());

        initComponents();
        initAnimation();
        initEnterKey();

        dao = new Dao_DangNhap();

        // ✅ FULL MÀN HÌNH (có taskbar)
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        setLocationRelativeTo(null);
    }

    // Hiệu ứng nền khi login (background trượt)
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
                // Không dispose ở đây nữa, việc mở màn hình mới + dispose
                // đã xử lý trong cmdSignInActionPerformed
                if (!signIn) {
                    enableLogin(true);
                    txtUser.grabFocus();
                }
            }
        };

        animatorLogin = new Animator(1500, targetLogin);
        animatorLogin.setResolution(0);
    }

    private void initEnterKey() {
        txtUser.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    txtPass.requestFocus();
                }
            }
        });

        txtPass.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    cmdSignIn.doClick();
                }
            }
        });
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        background1 = new Background_Login();
        panelLogin = new JPanel();

        RoundedPanel formPanel = new RoundedPanel(40, new Color(230, 230, 230, 100));
        jLabel1 = new JLabel();
        cmdSignIn = new swing_login.Button();
        txtUser = new swing_login.TextField();
        txtPass = new swing_login.PasswordField();

        // background
        background1.setLayout(new CardLayout());

        // panelLogin trong suốt để thấy background
        panelLogin.setOpaque(false);

        // ✅ CHÌA KHÓA: dùng GridBagLayout để formPanel LUÔN Ở GIỮA khi fullscreen/resize
        panelLogin.setLayout(new GridBagLayout());
        GridBagConstraints gbcCenter = new GridBagConstraints();
        gbcCenter.gridx = 0;
        gbcCenter.gridy = 0;
        gbcCenter.anchor = GridBagConstraints.CENTER;
        gbcCenter.insets = new Insets(0, 0, 0, 0);

        jLabel1.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel1.setIcon(new ImageIcon(getClass().getResource("/icon/logo.png")));

        cmdSignIn.setBackground(new Color(0, 0, 255));
        cmdSignIn.setForeground(Color.WHITE);
        cmdSignIn.setText("Đăng nhập");
        cmdSignIn.setEffectColor(new Color(199, 196, 255));
        cmdSignIn.addActionListener(this::cmdSignInActionPerformed);

        txtUser.setOpaque(false);
        txtUser.setForeground(Color.BLACK);
        txtUser.setLabelText("Email");
        txtUser.setLineColor(new Color(0, 0, 255));
        txtUser.setSelectionColor(Color.BLACK);

        txtPass.setOpaque(false);
        txtPass.setForeground(Color.BLACK);
        txtPass.setLabelText("Mật khẩu");
        txtPass.setLineColor(new Color(0, 0, 255));
        txtPass.setSelectionColor(Color.BLACK);

        // Form layout (giữ GroupLayout cho formPanel như bạn)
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

        // ✅ add formPanel vào CENTER của panelLogin
        panelLogin.add(formPanel, gbcCenter);

        background1.add(panelLogin, "card2");

        // frame content
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(background1, BorderLayout.CENTER);

        // ❌ BỎ pack() vì pack sẽ ép size theo preferredSize -> làm không full
        // pack();

        // ❌ BỎ setLocationRelativeTo(null) ở đây (để constructor quyết định)
        // setLocationRelativeTo(null);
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

            if (!action) return;

            try {
                DangNhap loginData = new DangNhap(user, pass);
                TaiKhoan account = dao.login(loginData);

                if (account != null) {
                    if (account.isStatus() == true) {

                        SwingUtilities.invokeLater(() -> {
                            if (account.getRole() != null) {
                                switch (account.getRole()) {
                                    case QUANLY -> {
                                        enableLogin(false);
                                        animatorLogin.start();
                                        System.out.println("✅ Đăng nhập thành công! Xin chào " + account.getUserName());
                                        new Gui_QuanLy(account).setVisible(true);
                                        dispose();
                                    }
                                    case NHANVIEN -> {
                                        enableLogin(false);
                                        animatorLogin.start();
                                        System.out.println("✅ Đăng nhập thành công! Xin chào " + account.getUserName());
                                        new Gui_NhanVien(account).setVisible(true);
                                        dispose();
                                    }
                                    default -> JOptionPane.showMessageDialog(
                                            this,
                                            "Tài khoản không có quyền hợp lệ!",
                                            "Thông báo",
                                            JOptionPane.WARNING_MESSAGE
                                    );
                                }
                            } else {
                                JOptionPane.showMessageDialog(
                                        this,
                                        "Không xác định được vai trò người dùng!",
                                        "Lỗi",
                                        JOptionPane.ERROR_MESSAGE
                                );
                            }
                        });

                    } else {
                        JOptionPane.showMessageDialog(
                                this,
                                "Tài khoản đã bị khóa. Vui lòng liên hệ Quản Lý!",
                                "Thông báo",
                                JOptionPane.WARNING_MESSAGE
                        );
                    }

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

    private void enableLogin(boolean action) {
        txtUser.setEditable(action);
        txtPass.setEditable(action);
        cmdSignIn.setEnabled(action);
    }
}
