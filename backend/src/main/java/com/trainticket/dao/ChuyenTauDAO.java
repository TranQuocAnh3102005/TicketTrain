package com.trainticket.dao;

import com.trainticket.entity.ChuyenTau;
import org.hibernate.Session;
import java.util.List;

public class ChuyenTauDAO extends BaseDAO<ChuyenTau, String> {
    public ChuyenTauDAO() { super(ChuyenTau.class); }

    public List<ChuyenTau> findByTrangThai(boolean trangThai) {
        try (Session s = openSession()) {
            return s.createQuery("FROM ChuyenTau c WHERE c.trangThai = :tt", ChuyenTau.class)
                    .setParameter("tt", trangThai).list();
        }
    }

    public List<ChuyenTau> findByGaDiMaGa(String maGa) {
        try (Session s = openSession()) {
            return s.createQuery("FROM ChuyenTau c WHERE c.gaDi.maGa = :id", ChuyenTau.class)
                    .setParameter("id", maGa).list();
        }
    }

    public List<ChuyenTau> findByGaDenMaGa(String maGa) {
        try (Session s = openSession()) {
            return s.createQuery("FROM ChuyenTau c WHERE c.gaDen.maGa = :id", ChuyenTau.class)
                    .setParameter("id", maGa).list();
        }
    }
}
