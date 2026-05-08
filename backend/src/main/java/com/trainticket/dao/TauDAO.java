package com.trainticket.dao;

import com.trainticket.entity.Tau;
import org.hibernate.Session;
import java.util.List;

public class TauDAO extends BaseDAO<Tau, String> {
    public TauDAO() { super(Tau.class); }

    public List<Tau> findByTrangThai(boolean trangThai) {
        try (Session s = openSession()) {
            return s.createQuery("FROM Tau t WHERE t.trangThai = :tt", Tau.class)
                    .setParameter("tt", trangThai).list();
        }
    }

    public List<Tau> findByLoaiTauMaLoaiTau(String maLoaiTau) {
        try (Session s = openSession()) {
            return s.createQuery("FROM Tau t WHERE t.loaiTau.maLoaiTau = :id", Tau.class)
                    .setParameter("id", maLoaiTau).list();
        }
    }
}
