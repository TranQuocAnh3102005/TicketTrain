package com.trainticket.util;

import com.trainticket.entity.*;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.hibernate.SessionFactory;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.AvailableSettings;

public class HibernateUtil {

    private static final SessionFactory SESSION_FACTORY = buildSessionFactory();

    private static SessionFactory buildSessionFactory() {
        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl("jdbc:mariadb://localhost:3306/TrainTicketSystem?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Ho_Chi_Minh");
        hikariConfig.setUsername("trainticket");
        hikariConfig.setPassword("trainticket123");
        hikariConfig.setDriverClassName("org.mariadb.jdbc.Driver");
        hikariConfig.setMinimumIdle(2);
        hikariConfig.setMaximumPoolSize(10);
        hikariConfig.setConnectionTimeout(30000);
        hikariConfig.setIdleTimeout(600000);
        hikariConfig.setMaxLifetime(1800000);

        HikariDataSource dataSource = new HikariDataSource(hikariConfig);

        StandardServiceRegistry registry = new StandardServiceRegistryBuilder()
                .applySetting(AvailableSettings.DATASOURCE, dataSource)
                .applySetting(AvailableSettings.DIALECT, "org.hibernate.dialect.MariaDBDialect")
                .applySetting(AvailableSettings.HBM2DDL_AUTO, "update")
                .applySetting(AvailableSettings.SHOW_SQL, "false")
                .applySetting(AvailableSettings.FORMAT_SQL, "false")
                .applySetting("hibernate.physical_naming_strategy",
                        "org.hibernate.boot.model.naming.PhysicalNamingStrategyStandardImpl")
                .build();

        MetadataSources sources = new MetadataSources(registry);
        // Entities
        sources.addAnnotatedClass(TaiKhoan.class);
        sources.addAnnotatedClass(NhanVien.class);
        sources.addAnnotatedClass(KhachHang.class);
        sources.addAnnotatedClass(LichTrinh.class);
        sources.addAnnotatedClass(VeTau.class);
        sources.addAnnotatedClass(HoaDon.class);
        sources.addAnnotatedClass(ChoNgoi.class);
        sources.addAnnotatedClass(ChuyenTau.class);
        sources.addAnnotatedClass(GaTau.class);
        sources.addAnnotatedClass(Tau.class);
        sources.addAnnotatedClass(ToaTau.class);
        sources.addAnnotatedClass(LoaiTau.class);
        sources.addAnnotatedClass(LoaiToa.class);
        sources.addAnnotatedClass(LoaiVe.class);
        sources.addAnnotatedClass(KhuyenMai.class);
        sources.addAnnotatedClass(ChiTietHoaDon.class);
        sources.addAnnotatedClass(ChiTietHoaDonId.class);
        sources.addAnnotatedClass(ChiTietLichTrinh.class);
        sources.addAnnotatedClass(ChiTietTuyenDuong.class);
        sources.addAnnotatedClass(ChiTietTuyenDuongId.class);
        sources.addAnnotatedClass(KhoangCachGa.class);
        sources.addAnnotatedClass(KhoangCachGaId.class);

        return sources.buildMetadata().buildSessionFactory();
    }

    public static SessionFactory getSessionFactory() {
        return SESSION_FACTORY;
    }

    public static void shutdown() {
        if (SESSION_FACTORY != null && !SESSION_FACTORY.isClosed()) {
            SESSION_FACTORY.close();
        }
    }
}
