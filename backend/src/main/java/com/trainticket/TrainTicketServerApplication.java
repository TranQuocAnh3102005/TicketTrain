package com.trainticket;

import com.trainticket.factory.ServiceFactory;
import com.trainticket.servlet.*;
import com.trainticket.util.HibernateUtil;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TrainTicketServerApplication {

    private static final Logger log = LoggerFactory.getLogger(TrainTicketServerApplication.class);

    public static void main(String[] args) throws Exception {
        log.info("Khoi tao Hibernate SessionFactory...");
        HibernateUtil.getSessionFactory();
        log.info("Hibernate SessionFactory san sang.");

        ServiceFactory sf = ServiceFactory.getInstance();

        Server server = new Server(8080);
        ServletContextHandler context = new ServletContextHandler(ServletContextHandler.NO_SESSIONS);
        context.setContextPath("/");

        context.addServlet(new ServletHolder(new AuthServlet(sf)), "/api/auth/*");
        context.addServlet(new ServletHolder(new SwingApiServlet(sf)), "/api/swing/*");
        context.addServlet(new ServletHolder(new LichTrinhServlet(sf)), "/api/lich-trinh/*");
        context.addServlet(new ServletHolder(new VeTauServlet(sf)), "/api/ve-tau/*");
        context.addServlet(new ServletHolder(new HoaDonServlet(sf)), "/api/hoa-don/*");
        context.addServlet(new ServletHolder(new KhachHangServlet(sf)), "/api/khach-hang/*");
        context.addServlet(new ServletHolder(new NhanVienServlet(sf)), "/api/nhan-vien/*");
        context.addServlet(new ServletHolder(new TaiKhoanServlet(sf)), "/api/tai-khoan/*");
        context.addServlet(new ServletHolder(new ChoNgoiServlet(sf)), "/api/cho-ngoi/*");
        context.addServlet(new ServletHolder(new KhuyenMaiServlet(sf)), "/api/khuyen-mai/*");
        context.addServlet(new ServletHolder(new ChuyenTauServlet(sf)), "/api/chuyen-tau/*");
        context.addServlet(new ServletHolder(new GaTauServlet(sf)), "/api/ga-tau/*");
        context.addServlet(new ServletHolder(new TauServlet(sf)), "/api/tau/*");
        context.addServlet(new ServletHolder(new ToaTauServlet(sf)), "/api/toa-tau/*");
        context.addServlet(new ServletHolder(new LoaiTauServlet(sf)), "/api/loai-tau/*");
        context.addServlet(new ServletHolder(new LoaiToaServlet(sf)), "/api/loai-toa/*");
        context.addServlet(new ServletHolder(new LoaiVeServlet(sf)), "/api/loai-ve/*");
        context.addServlet(new ServletHolder(new ChiTietHoaDonServlet(sf)), "/api/chi-tiet-hoa-don/*");
        context.addServlet(new ServletHolder(new ChiTietLichTrinhServlet(sf)), "/api/chi-tiet-lich-trinh/*");
        context.addServlet(new ServletHolder(new ChiTietTuyenDuongServlet(sf)), "/api/chi-tiet-tuyen-duong/*");
        context.addServlet(new ServletHolder(new KhoangCachGaServlet(sf)), "/api/khoang-cach-ga/*");

        server.setHandler(context);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            log.info("Tat server...");
            try { server.stop(); } catch (Exception e) { log.error("Loi khi tat server", e); }
            HibernateUtil.shutdown();
        }));

        server.start();
        log.info("Train Ticket Server dang chay tai http://localhost:8080");
        server.join();
    }
}
