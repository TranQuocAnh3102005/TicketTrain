package gui;

import entity.NhanVien;
import entity.TaiKhoan;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.MediaTracker;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;

import javax.swing.*;

import net.miginfocom.swing.MigLayout;
import panel_employee.*;
import panel_menu.Panel_MainForm;
import panel_menu.Panel_MenuLayout;
import panel_shared.Panel_ThongKe;
import panel_shared.Panel_TongQuan;
import panel_shared.Panel_TraCuu;
import swing_dashboard.WindowSnapshots;
import org.jdesktop.animation.timing.Animator;
import org.jdesktop.animation.timing.TimingTargetAdapter;

import common.Role;
import dao.Dao_ThongKeCa;
import dialog.Dialog_KetCaNhanVien;
import dialog.Dialog_MoCaNhanVien;

public class Gui_NhanVien extends JFrame {

    private final MigLayout layout;
    private final Panel_MainForm main;
    private final Panel_MenuLayout menu;
    private final Animator animator;
    private final WindowSnapshots windowSnapshots;

    private TaiKhoan loggedInUser;
    private JPanel mainPanel;
    private NhanVien nvDangNhap;

    // Lưu lại giờ mở ca (thời điểm NV đăng nhập/mở ca)
    private LocalDateTime gioMoCaHienTai;

    public Gui_NhanVien(TaiKhoan user) {
        this.loggedInUser = user;

        if (user != null && user.getNhanVien() != null) {
            this.nvDangNhap = user.getNhanVien();
            System.out.println(">>> Nhân viên đăng nhập: " + nvDangNhap.getHoTen());
        } else {
            System.out.println("⚠ NV đăng nhập = null !!!");
        }

        setTitle("Hệ Thống Bán Vé Ga Tàu - Nhân Viên");

        // ❌ BỎ setSize(1200, 700) vì sẽ bị pack/layout ép lại
        // setSize(1200, 700);

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        ImageIcon icon = new ImageIcon(getClass().getResource("/icon/logo.png"));
        if (icon.getImageLoadStatus() == MediaTracker.COMPLETE) {
            setIconImage(icon.getImage());
        }

        initComponents();

        // ✅ FULL MÀN HÌNH THẬT (có taskbar)
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);

        layout = new MigLayout("fill", "0[fill]0", "0[fill]0");
        main = new Panel_MainForm();
        menu = new Panel_MenuLayout(false, loggedInUser);
        windowSnapshots = new WindowSnapshots(this);

        // Cho phép kéo frame
        menu.getMenu().initMoving(this);
        main.initMoving(this);

        mainPanel.setLayout(new BorderLayout());
        mainPanel.add(main, BorderLayout.CENTER);

        JPanel glassPanel = new JPanel(layout);
        glassPanel.setOpaque(false);
        glassPanel.add(menu, "pos -215 0 100% 100%");
        setGlassPane(glassPanel);

        // animation menu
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
                menu.setAlpha(Math.max(alpha, 0));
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
                if (!menu.isShow()) menu.setVisible(false);
                windowSnapshots.remoVeTauSnapshot();
                getContentPane().setVisible(true);
            }
        };

        animator = new Animator(350, target);
        animator.setAcceleration(0.5f);
        animator.setDeceleration(0.5f);

        menu.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent me) {
                if (SwingUtilities.isLeftMouseButton(me) && !animator.isRunning() && menu.isShow()) {
                    animator.start();
                }
            }
        });

        main.addEventMenu(e -> {
            if (!animator.isRunning() && !menu.isShow()) {
                menu.setVisible(true);
                animator.start();
            }
        });

        // Tự mở menu khi load
        SwingUtilities.invokeLater(() -> {
            if (!animator.isRunning() && !menu.isShow()) {
                menu.setVisible(true);
                animator.start();
            }
        });

        // Mặc định: dashboard
        main.show(new Panel_TongQuan());

        // Xử lý click menu
        menu.getMenu().addEventMenuSelected(index -> {
            switch (index) {
                case 0 -> main.show(new Panel_TongQuan());
                case 1 -> main.show(new Panel_QuanLyBanVe(main));
                case 2 -> main.show(new Panel_QuanLyDoiVe());
                case 3 -> main.show(new Panel_QuanLyTraVe());
                case 4 -> main.show(new Panel_TraCuuHoaDon());
                case 5 -> main.show(new Panel_QuanLyKhachHang());
                case 6 -> main.show(new Panel_ThongKe());
                case 7 -> main.show(new Panel_TraCuu());

                // Chuyển sang giao diện quản lý nếu tài khoản có quyền
                case 8 -> {
                    if (user.getRole() == Role.QUANLY) {
                        new Gui_QuanLy(user).setVisible(true);
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(
                                this,
                                "Bạn không có quyền truy cập vào chức năng Quản lý!",
                                "Thông báo",
                                JOptionPane.WARNING_MESSAGE
                        );
                    }
                }

                // Mặc định: Đăng xuất (Kết ca)
                default -> xuLyKetCaVaDangXuat();
            }
        });

        // ⭐⭐ Quan trọng: mở dialog MỞ CA ngay sau khi giao diện NV hiển thị
        SwingUtilities.invokeLater(this::showDialogMoCaBanDau);
    }

    private void initComponents() {
        mainPanel = new JPanel();
        mainPanel.setBackground(new Color(250, 250, 250));

        GroupLayout layoutGL = new GroupLayout(getContentPane());
        getContentPane().setLayout(layoutGL);

        // ✅ KHÔNG cố định 1200/700 nữa để nó fill theo JFrame
        layoutGL.setHorizontalGroup(
                layoutGL.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addComponent(mainPanel, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        layoutGL.setVerticalGroup(
                layoutGL.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addComponent(mainPanel, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        // ❌ TUYỆT ĐỐI KHÔNG pack() (pack sẽ ép size về preferredSize)
        // pack();

        // ❌ không setLocationRelativeTo(null) ở đây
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

    public void showDialogMoCaBanDau() {

        // ✅ Nếu ca đã mở (ví dụ: QL đã mở ca rồi) → KHÔNG mở lần 2
        if (caDaMo()) {
            gioMoCaHienTai = layGioMoCaDaLuu();
            if (gioMoCaHienTai == null) gioMoCaHienTai = LocalDateTime.now();
            System.out.println("✅ Ca đã mở trước đó → bỏ qua mở ca (NV). Giờ mở: " + gioMoCaHienTai);
            return;
        }

        if (nvDangNhap != null) {
            Dialog_MoCaNhanVien dlg = new Dialog_MoCaNhanVien(this, nvDangNhap);

            try {
                Dao_ThongKeCa daoTK = new Dao_ThongKeCa();
                Dao_ThongKeCa.ThongKeNgayNhanVien kq =
                        daoTK.getThongKeHomNay(nvDangNhap.getMaNhanVien(), java.time.LocalDate.now());
                dlg.setThongTinTongQuanNgay(kq.getDoanhThu(), kq.getSoVe(), kq.getTienMat());
            } catch (Exception ex) {
                ex.printStackTrace();
            }

            dlg.setVisible(true);

            // ✅ Lưu giờ mở ca dùng chung
            gioMoCaHienTai = LocalDateTime.now();
            danhDauMoCa(gioMoCaHienTai);

        } else {
            System.out.println("❌ Không tìm thấy NV để mở ca!");
        }
    }

    // ===================== KẾT CA + ĐĂNG XUẤT =====================
    private void xuLyKetCaVaDangXuat() {

        // Nếu vì lý do gì mà không có NV → cho đăng xuất luôn
        if (nvDangNhap == null) {
            new Gui_DangNhap().setVisible(true);
            dispose();
            return;
        }

        if (gioMoCaHienTai == null) {
            // Nếu chưa lưu giờ mở ca thì tạm lấy hiện tại
            gioMoCaHienTai = LocalDateTime.now();
        }

        try {
            Dao_ThongKeCa daoTK = new Dao_ThongKeCa();
            Dao_ThongKeCa.ThongKeNgayNhanVien kq =
                    daoTK.getThongKeHomNay(
                            nvDangNhap.getMaNhanVien(),
                            LocalDate.now()
                    );

            int soVeCa = kq.getSoVe();
            double doanhThuCa = kq.getDoanhThu();
            double doanhThuHomNay = kq.getDoanhThu();

            Dialog_KetCaNhanVien dlg = new Dialog_KetCaNhanVien(
                    this,
                    nvDangNhap,
                    gioMoCaHienTai,
                    soVeCa,
                    doanhThuCa,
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
