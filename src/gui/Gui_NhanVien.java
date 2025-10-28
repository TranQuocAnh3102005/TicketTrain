package gui;

import entity.TaiKhoan;
import event.EventMenuSelected;
import java.awt.BorderLayout;
import java.awt.MediaTracker;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.ImageIcon;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import net.miginfocom.swing.MigLayout;
import panel_menu.Panel_MainForm;
import panel_menu.Panel_MenuLayout;
import panel_nhanvien.*;
import swing_dashboard.WindowSnapshots;
import org.jdesktop.animation.timing.Animator;
import org.jdesktop.animation.timing.TimingTargetAdapter;

public class Gui_NhanVien extends javax.swing.JFrame {

    private final MigLayout layout;
    private final Panel_MainForm main;
    private final Panel_MenuLayout menu;
    private final Animator animator;
    private final WindowSnapshots windowSnapshots;
    private TaiKhoan loggedInUser;
    private JPanel mainPanel;

    public Gui_NhanVien(TaiKhoan user) {
        this.loggedInUser = user;
        setTitle("Hệ Thống Bán Vé Ga Tàu - Nhân Viên");
        setSize(1200, 700);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Icon
        ImageIcon icon = new ImageIcon(getClass().getResource("/icon/logo.png"));
        if (icon.getImageLoadStatus() == MediaTracker.COMPLETE) {
            setIconImage(icon.getImage());
        }

        initComponents();

        // Khởi tạo layout và các panel
        layout = new MigLayout("fill", "0[fill]0", "0[fill]0");
        main = new Panel_MainForm();
        menu = new Panel_MenuLayout(false, loggedInUser);
        windowSnapshots = new WindowSnapshots(Gui_NhanVien.this);

        // Di chuyển frame
        menu.getMenu().initMoving(Gui_NhanVien.this);
        main.initMoving(Gui_NhanVien.this);

        // Cấu hình mainPanel (JPanel)
        mainPanel.setLayout(new BorderLayout());
        mainPanel.add(main, BorderLayout.CENTER);

        // Glass pane cho menu trượt
        JPanel glassPanel = new JPanel(layout);
        glassPanel.setOpaque(false);
        glassPanel.add(menu, "pos -215 0 100% 100%");
        setGlassPane(glassPanel);

        // Animation cho menu
        TimingTargetAdapter target = new TimingTargetAdapter() {
            @Override
            public void timingEvent(float fraction) {
                float x = fraction * 215;
                float alpha;
                if (menu.isShow()) {
                    x = -x;
                    alpha = 0.5f - (fraction / 2);
                } else {
                    x -= 215;
                    alpha = fraction / 2;
                }
                layout.setComponentConstraints(menu, "pos " + (int) x + " 0 100% 100%");
                alpha = Math.max(alpha, 0);
                menu.setAlpha(alpha);
                menu.revalidate();
            }

            @Override
            public void begin() {
                getGlassPane().setVisible(true);
                windowSnapshots.createSnapshot();
                getContentPane().setVisible(false);
            }

            @Override
            public void end() {
                menu.setShow(!menu.isShow());
                if (!menu.isShow()) {
                    menu.setVisible(false);
                }
                windowSnapshots.remoVeTauSnapshot();
                getContentPane().setVisible(true);
            }
        };

        animator = new Animator(350, target);
        animator.setAcceleration(0.5f);
        animator.setDeceleration(0.5f);
        animator.setResolution(1);

        // Click để mở menu
        menu.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent me) {
                if (SwingUtilities.isLeftMouseButton(me) && !animator.isRunning() && menu.isShow()) {
                    animator.start();
                }
            }
        });

        // Nút menu trên header
        main.addEventMenu(e -> {
            if (!animator.isRunning() && !menu.isShow()) {
                menu.setVisible(true);
                animator.start();
            }
        });

        // === TỰ ĐỘNG MỞ MENU KHI MỞ GIAO DIỆN ===
        SwingUtilities.invokeLater(() -> {
            if (!animator.isRunning() && !menu.isShow()) {
                menu.setVisible(true);  // phải visible trước khi chạy animation
                animator.start();       // chạy animation mở menu
            }
        });

        // HIỂN THỊ MẶC ĐỊNH: TỔNG QUAN NHÂN VIÊN
        main.show(new Panel_TongQuanNhanVien());

        // CHUYỂN CÁC FORM – TRUYỀN main.body VÀO Panel_BanVe
        menu.getMenu().addEventMenuSelected(index -> {
            switch (index) {
                case 0 -> main.show(new Panel_TongQuanNhanVien());
                case 1 -> {
                    Panel_BanVe banVe = new Panel_BanVe(main.getBody());
                    main.show(banVe);
                }
                case 2 -> main.show(new Panel_DoiVe());
                case 3 -> main.show(new Panel_TraVe());
                case 4 -> main.show(new Panel_HoaDon());
                case 5 -> main.show(new Panel_KhachHang());
                case 6 -> main.show(new Panel_ThongKeNhanVien());
                case 7 -> main.show(new Panel_TraCuuNhanVien());
                default -> {
                    new Gui_DangNhap().setVisible(true);
                    dispose();
                }
            }
        });
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        mainPanel = new JPanel();
        mainPanel.setBackground(new java.awt.Color(250, 250, 250));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(mainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 1200, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(mainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 700, Short.MAX_VALUE)
        );
        pack();
        setLocationRelativeTo(null);
    }
}
