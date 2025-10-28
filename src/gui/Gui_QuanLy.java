/**
 * @author Nguyễn Nam Trung Nguyên
 */
package gui;

import entity.TaiKhoan;
import java.awt.BorderLayout;
import java.awt.MediaTracker;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.ImageIcon;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import org.jdesktop.animation.timing.Animator;
import org.jdesktop.animation.timing.TimingTargetAdapter;
import net.miginfocom.swing.MigLayout;
import swing_dashboard.WindowSnapshots;
import panel_menu.Panel_MainForm;
import panel_menu.Panel_MenuLayout;
import panel_quanly.*;

public class Gui_QuanLy extends javax.swing.JFrame {

    private final MigLayout layout;
    private final Panel_MainForm main;
    private final Panel_MenuLayout menu;
    private final Animator animator;
    private final WindowSnapshots windowSnapshots;
    private TaiKhoan loggedInUser;
    private JPanel mainPanel;

    public Gui_QuanLy(TaiKhoan user) {
        setTitle("Hệ Thống Bán Vé Ga Tàu - Quản Lý");
        setSize(1200, 700);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Icon
        ImageIcon icon = new ImageIcon(getClass().getResource("/icon/logo.png"));
        if (icon.getImageLoadStatus() == MediaTracker.COMPLETE) {
            setIconImage(icon.getImage());
        }

        initComponents();

        this.loggedInUser = user;
        layout = new MigLayout("fill", "0[fill]0", "0[fill]0");
        main = new Panel_MainForm();
        menu = new Panel_MenuLayout(true, loggedInUser); // true = Menu Quản Lý
        windowSnapshots = new WindowSnapshots(Gui_QuanLy.this);

        // Di chuyển frame
        menu.getMenu().initMoving(Gui_QuanLy.this);
        main.initMoving(Gui_QuanLy.this);

        // Cấu hình mainPanel
        mainPanel.setLayout(new BorderLayout());
        mainPanel.add(main, BorderLayout.CENTER);

        // Glass pane cho menu trượt
        JPanel glassPanel = new JPanel(layout);
        glassPanel.setOpaque(false);
        glassPanel.add(menu, "pos -215 0 100% 100%");
        setGlassPane(glassPanel);

        // Animation cho menu
        animator = new Animator(350, new TimingTargetAdapter() {
            @Override
            public void timingEvent(float fraction) {
                float x = fraction * 215;
                float alpha;
                if (menu.isShow()) {
                    x = -x;
                    alpha = 0.5f - fraction / 2;
                } else {
                    x -= 215;
                    alpha = fraction / 2;
                }
                layout.setComponentConstraints(menu, "pos " + (int) x + " 0 100% 100%");
                if (alpha < 0) alpha = 0;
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
        });

        animator.setAcceleration(0.5f);
        animator.setDeceleration(0.5f);
        animator.setResolution(1);

        // Click để đóng menu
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
                menu.setVisible(true);
                animator.start();
            }
        });

        // HIỂN THỊ MẶC ĐỊNH: TỔNG QUAN QUẢN LÝ
        main.show(new Panel_TongQuanQuanLy());

        // Chuyển form theo menu
        menu.getMenu().addEventMenuSelected(index -> {
            switch (index) {
                case 0 -> main.show(new Panel_TongQuanQuanLy());
                case 1 -> main.show(new Panel_LichTrinh());
                case 2 -> main.show(new Panel_KhuyenMai());
                case 3 -> main.show(new Panel_NhanVien());
                case 4 -> main.show(new Panel_TaiKhoan());
                case 5 -> main.show(new Panel_ThongKeQuanLy());
                case 6 -> main.show(new Panel_TraCuuQuanLy());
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
