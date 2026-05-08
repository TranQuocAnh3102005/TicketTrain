package com.trainticket.dao;

import com.trainticket.entity.ChiTietTuyenDuong;
import com.trainticket.entity.ChiTietTuyenDuongId;
import org.hibernate.Session;
import java.util.List;

public class ChiTietTuyenDuongDAO extends BaseDAO<ChiTietTuyenDuong, ChiTietTuyenDuongId> {
    public ChiTietTuyenDuongDAO() { super(ChiTietTuyenDuong.class); }

    public List<ChiTietTuyenDuong> findByMaTuyenOrderByThuTu(String maTuyen) {
        try (Session s = openSession()) {
            return s.createQuery(
                    "FROM ChiTietTuyenDuong c WHERE c.id.maTuyen = :id ORDER BY c.id.thuTu",
                    ChiTietTuyenDuong.class).setParameter("id", maTuyen).list();
        }
    }
}
