package com.trainticket.dao;

import com.trainticket.entity.KhuyenMai;
import org.hibernate.Session;
import java.util.List;

public class KhuyenMaiDAO extends BaseDAO<KhuyenMai, String> {
    public KhuyenMaiDAO() { super(KhuyenMai.class); }

    public List<KhuyenMai> findByTrangThai(boolean trangThai) {
        try (Session s = openSession()) {
            return s.createQuery("FROM KhuyenMai k WHERE k.trangThai = :tt", KhuyenMai.class)
                    .setParameter("tt", trangThai).list();
        }
    }

    public List<KhuyenMai> findByLoaiKM(String loaiKM) {
        try (Session s = openSession()) {
            return s.createQuery("FROM KhuyenMai k WHERE k.loaiKM = :lkm", KhuyenMai.class)
                    .setParameter("lkm", loaiKM).list();
        }
    }
}
