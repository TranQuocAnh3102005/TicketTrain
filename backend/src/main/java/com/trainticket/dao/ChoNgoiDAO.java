package com.trainticket.dao;

import com.trainticket.entity.ChoNgoi;
import org.hibernate.Session;
import java.util.List;

public class ChoNgoiDAO extends BaseDAO<ChoNgoi, String> {
    public ChoNgoiDAO() { super(ChoNgoi.class); }

    public List<ChoNgoi> findByToaTauMaToa(String maToa) {
        try (Session s = openSession()) {
            return s.createQuery("FROM ChoNgoi c WHERE c.toaTau.maToa = :id", ChoNgoi.class)
                    .setParameter("id", maToa).list();
        }
    }

    public List<ChoNgoi> findByTrangThaiCho(String trangThaiCho) {
        try (Session s = openSession()) {
            return s.createQuery("FROM ChoNgoi c WHERE c.trangThaiCho = :tt", ChoNgoi.class)
                    .setParameter("tt", trangThaiCho).list();
        }
    }
}
