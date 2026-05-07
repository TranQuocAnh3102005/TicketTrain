/**
 * @author Nguyễn Nam Trung Nguyên
 */
package gui;

import entity.NhanVien;
import entity.TaiKhoan;

import java.awt.BorderLayout;
import java.awt.MediaTracker;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;

import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import net.miginfocom.swing.MigLayout;
import org.jdesktop.animation.timing.Animator;
import org.jdesktop.animation.timing.TimingTargetAdapter;

import panel_manager.Panel_DanhSachLichTrinh;
import panel_manager.Panel_QuanLyChuyenTau;
import panel_manager.Panel_QuanLyKhuyenMai;
import panel_manager.Panel_QuanLyNhanVien;
import panel_manager.Panel_QuanLyGa;
import panel_manager.Panel_QuanLyTau;
import panel_manager.Panel_QuanLyTaiKhoan;

import panel_menu.Panel_MainForm;
import panel_menu.Panel_MenuLayout;
import panel_shared.Panel_HoTro;
import panel_shared.Panel_ThongKe;
import panel_shared.Panel_TongQuan;
import panel_shared.Panel_TraCuu;
import swing_dashboard.WindowSnapshots;
import dao.Dao_ThongKeCa;
import dialog.Dialog_KetCaQuanLy;
import dialog.Dialog_MoCaQuanLy;

public class Gui_QuanLy extends javax.swing.JFrame {

    private final MigLayout layout;
    private final Panel_MainForm main;
    private final Panel_MenuLayout menu;
    private final Animator animator;
    private final WindowSnapshots windowSnapshots;

    private TaiKhoan loggedInUser;
    private JPanel mainPanel;

    // Thông tin quản lý đang đăng nhập + giờ mở ca
    private NhanVien nvDangNhap;
    private LocalDateTime gioMoCaHienTai;

    public Gui_QuanLy(TaiKhoan user) {

        // Lưu tài khoản đăng nhập
        this.loggedInUser = user;

        // Lấy nhân viên từ tài khoản
        if (user != null && user.getNhanVien() != null) {
            this.nvDangNhap = user.getNhanVien();
            System.out.println(">>> QUẢN LÝ đăng nhập: " + nvDangNhap.getHoTen());
        } else {
            System.out.println("⚠ NV quản lý đăng nhập = null !!!");
        }

        // Setup frame
        setTitle("Hệ Thống Bán Vé Ga Tàu - Quản Lý");

        // ❌ BỎ setSize(1200, 700) vì sẽ bị pack/layout ép lại
        // setSize(1200, 700);

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        // Icon
        ImageIcon icon = new ImageIcon(getClass().getResource("/icon/logo.png"));
        if (icon.getImageLoadStatus() == MediaTracker.COMPLETE) {
            setIconImage(icon.getImage());
        }

        initComponents();

        // ✅ FULL MÀN HÌNH THẬT (có taskbar)
        setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);

        // Layout và panel chính
        layout = new MigLayout("fill", "0[fill]0", "0[fill]0");
        main = new Panel_MainForm();
        menu = new Panel_MenuLayout(true, loggedInUser);   // true = menu quản lý
        windowSnapshots = new WindowSnapshots(Gui_QuanLy.this);

        // Cho phép kéo frame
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

        // Animation menu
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

        // Click ra ngoài để đóng menu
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

        // Tự mở menu khi vào giao diện
        SwingUtilities.invokeLater(() -> {
            if (!animator.isRunning() && !menu.isShow()) {
                menu.setVisible(true);
                animator.start();
            }
        });

        // Mặc định hiển thị dashboard tổng quan quản lý
        main.show(new Panel_TongQuan());

        // Xử lý chọn menu
        menu.getMenu().addEventMenuSelected(index -> {
            switch (index) {
                case 0 -> main.show(new Panel_TongQuan());
                case 1 -> main.show(new Panel_DanhSachLichTrinh(main));
                case 2 -> main.show(new Panel_QuanLyChuyenTau());
                case 3 -> main.show(new Panel_QuanLyGa());
                case 4 -> main.show(new Panel_QuanLyTau(main));
                case 5 -> main.show(new Panel_QuanLyKhuyenMai());
                case 6 -> main.show(new Panel_QuanLyNhanVien());
                case 7 -> main.show(new Panel_QuanLyTaiKhoan());
                case 8 -> main.show(new Panel_ThongKe());
                case 9 -> main.show(new Panel_TraCuu());

                // Chuyển sang giao diện nhân viên
                case 10 -> {
                    java.awt.EventQueue.invokeLater(() -> new Gui_NhanVien(user).setVisible(true));
                    dispose();
                }

                case 11 -> main.show(new Panel_HoTro());

                // ĐĂNG XUẤT + KẾT CA QUẢN LÝ
                default -> xuLyKetCaVaDangXuat();
            }
        });

        // Sau khi giao diện quản lý load xong → hiện dialog MỞ CA QUẢN LÝ
        SwingUtilities.invokeLater(this::showDialogMoCaBanDau);
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        mainPanel = new JPanel();
        mainPanel.setBackground(new java.awt.Color(250, 250, 250));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);

        // ✅ KHÔNG cố định 1200/700 nữa để nó fill theo JFrame
        layout.setHorizontalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(mainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(mainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        // ❌ TUYỆT ĐỐI KHÔNG pack() (pack sẽ ép size về preferredSize)
        // pack();

        // ❌ không setLocationRelativeTo(null) ở đây
        // setLocationRelativeTo(null);
    }

    // ====== SHIFT FLAG (dùng chung toàn app, không cần ShiftSession) ======
    private static final String KEY_CA_DA_MO  = "APP_CA_DA_MO";
    private static final String KEY_GIO_MO_CA = "APP_GIO_MO_CA";

    private static boolean caDaMo() {
        return "1".equals(System.getProperty(KEY_CA_DA_MO, "0"));
    }

    private static void danhDauMoCa(LocalDateTime t) {
        System.setProperty(KEY_CA_DA_MO, "1");
        System.setProperty(KEY_GIO_MO_CA, t.toString()); // LocalDateTime ISO
    }

    private static LocalDateTime layGioMoCaDaLuu() {
        String s = System.getProperty(KEY_GIO_MO_CA);
        if (s == null || s.isBlank()) return null;
        try {
            return LocalDateTime.parse(s);
        } catch (Exception e) {
            return null;
        }
    }

    private static void xoaDanhDauCa() {
        System.clearProperty(KEY_CA_DA_MO);
        System.clearProperty(KEY_GIO_MO_CA);
    }

    private void showDialogMoCaBanDau() {

        // ✅ Nếu ca đã mở rồi (do đang ở GUI khác) → KHÔNG mở lại
        if (caDaMo()) {
            gioMoCaHienTai = layGioMoCaDaLuu();
            if (gioMoCaHienTai == null) gioMoCaHienTai = LocalDateTime.now();
            System.out.println("✅ Ca đã mở trước đó → bỏ qua mở ca (QL). Giờ mở: " + gioMoCaHienTai);
            return;
        }

        if (nvDangNhap != null) {
            Dialog_MoCaQuanLy dlg = new Dialog_MoCaQuanLy(this, nvDangNhap);

            try {
                Dao_ThongKeCa daoTK = new Dao_ThongKeCa();
                Dao_ThongKeCa.ThongKeNgayNhanVien kq =
                        daoTK.getTongDoanhThuHomNay(java.time.LocalDate.now());

                dlg.setThongTinTongQuanNgay(
                        kq.getDoanhThu(),
                        kq.getSoVe(),
                        0
                );
            } catch (Exception ex) {
                ex.printStackTrace();
            }

            dlg.setVisible(true);

            // ✅ Lưu giờ mở ca dùng chung
            gioMoCaHienTai = LocalDateTime.now();
            danhDauMoCa(gioMoCaHienTai);

        } else {
            System.out.println("❌ Không tìm thấy NV quản lý để mở ca!");
        }
    }

    // ========== KẾT CA + ĐĂNG XUẤT QUẢN LÝ ==========
    private void xuLyKetCaVaDangXuat() {

        // Nếu chưa có thông tin NV đang nhập → quay lại đăng nhập
        if (nvDangNhap == null) {
            new Gui_DangNhap().setVisible(true);
            dispose();
            return;
        }

        // Nếu chưa mở ca → tự động ghi nhận giờ mở ca là hiện tại
        if (gioMoCaHienTai == null) {
            gioMoCaHienTai = LocalDateTime.now();
        }

        try {
            // === Lấy thống kê doanh thu toàn hệ thống cho QUẢN LÝ ===
            Dao_ThongKeCa daoTK = new Dao_ThongKeCa();
            Dao_ThongKeCa.ThongKeNgayNhanVien kq =
                    daoTK.getTongDoanhThuHomNay(java.time.LocalDate.now());

            int soVe = kq.getSoVe();
            double doanhThuHomNay = kq.getDoanhThu();

            // === Mở dialog kết ca quản lý ===
            Dialog_KetCaQuanLy dlg = new Dialog_KetCaQuanLy(
                    this,
                    nvDangNhap,
                    gioMoCaHienTai,
                    LocalDateTime.now(),   // giờ kết ca
                    soVe,
                    doanhThuHomNay
            );

            dlg.setVisible(true);

            if (dlg.isKetCaThanhCong()) {
                xoaDanhDauCa();   // ✅ reset để lần đăng nhập sau mở ca lại
                new Gui_DangNhap().setVisible(true);
                dispose();
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Không thể lấy dữ liệu kết ca.\nBạn vẫn sẽ được đăng xuất.",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );

            new Gui_DangNhap().setVisible(true);
            dispose();
        }
    }
}
