package com.trainticket.dao;

import com.trainticket.entity.GaTau;
import org.hibernate.Session;
import java.util.List;

public class GaTauDAO extends BaseDAO<GaTau, String> {
    public GaTauDAO() { super(GaTau.class); }

    public List<GaTau> findByTrangThaiGa(boolean trangThaiGa) {
        try (Session s = openSession()) {
            return s.createQuery("FROM GaTau g WHERE g.trangThaiGa = :tt", GaTau.class)
                    .setParameter("tt", trangThaiGa).list();
        }
    }

    public List<GaTau> findByTenGaContainingIgnoreCase(String tenGa) {
        try (Session s = openSession()) {
            return s.createQuery("FROM GaTau g WHERE LOWER(g.tenGa) LIKE LOWER(:tn)", GaTau.class)
                    .setParameter("tn", "%" + tenGa + "%").list();
        }
    }
}
