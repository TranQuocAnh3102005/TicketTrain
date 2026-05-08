package com.trainticket.dao;

import com.trainticket.entity.ToaTau;
import org.hibernate.Session;
import java.util.List;

public class ToaTauDAO extends BaseDAO<ToaTau, String> {
    public ToaTauDAO() { super(ToaTau.class); }

    public List<ToaTau> findByTauMaTau(String maTau) {
        try (Session s = openSession()) {
            return s.createQuery("FROM ToaTau t WHERE t.tau.maTau = :id", ToaTau.class)
                    .setParameter("id", maTau).list();
        }
    }
}
