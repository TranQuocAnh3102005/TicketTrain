package com.trainticket.dao;

import com.trainticket.entity.KhoangCachGa;
import com.trainticket.entity.KhoangCachGaId;
import org.hibernate.Session;
import java.util.Optional;

public class KhoangCachGaDAO extends BaseDAO<KhoangCachGa, KhoangCachGaId> {
    public KhoangCachGaDAO() { super(KhoangCachGa.class); }

    public Optional<KhoangCachGa> findByGas(String gaDi, String gaDen) {
        try (Session s = openSession()) {
            return s.createQuery(
                    "FROM KhoangCachGa k WHERE k.gaDi.maGa = :gaDi AND k.gaDen.maGa = :gaDen",
                    KhoangCachGa.class)
                    .setParameter("gaDi", gaDi).setParameter("gaDen", gaDen).uniqueResultOptional();
        }
    }
}
