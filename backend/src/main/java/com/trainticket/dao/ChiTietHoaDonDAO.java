package com.trainticket.dao;

import com.trainticket.entity.ChiTietHoaDon;
import com.trainticket.entity.ChiTietHoaDonId;
import org.hibernate.Session;
import java.util.List;

public class ChiTietHoaDonDAO extends BaseDAO<ChiTietHoaDon, ChiTietHoaDonId> {
    public ChiTietHoaDonDAO() { super(ChiTietHoaDon.class); }

    public List<ChiTietHoaDon> findByHoaDonMaHD(String maHD) {
        try (Session s = openSession()) {
            return s.createQuery("FROM ChiTietHoaDon c WHERE c.hoaDon.maHD = :id", ChiTietHoaDon.class)
                    .setParameter("id", maHD).list();
        }
    }

    public List<ChiTietHoaDon> findByVeTauMaVe(String maVe) {
        try (Session s = openSession()) {
            return s.createQuery("FROM ChiTietHoaDon c WHERE c.veTau.maVe = :id", ChiTietHoaDon.class)
                    .setParameter("id", maVe).list();
        }
    }
}
