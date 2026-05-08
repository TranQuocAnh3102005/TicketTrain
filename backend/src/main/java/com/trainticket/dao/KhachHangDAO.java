package com.trainticket.dao;

import com.trainticket.entity.KhachHang;
import org.hibernate.Session;
import java.util.Optional;

public class KhachHangDAO extends BaseDAO<KhachHang, String> {
    public KhachHangDAO() { super(KhachHang.class); }

    public Optional<KhachHang> findBySoCCCD(String soCCCD) {
        try (Session s = openSession()) {
            return s.createQuery("FROM KhachHang k WHERE k.soCCCD = :cc", KhachHang.class)
                    .setParameter("cc", soCCCD).uniqueResultOptional();
        }
    }

    public Optional<KhachHang> findByEmail(String email) {
        try (Session s = openSession()) {
            return s.createQuery("FROM KhachHang k WHERE k.email = :e", KhachHang.class)
                    .setParameter("e", email).uniqueResultOptional();
        }
    }
}
