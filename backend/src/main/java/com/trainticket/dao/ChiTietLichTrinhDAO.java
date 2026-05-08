package com.trainticket.dao;

import com.trainticket.entity.ChiTietLichTrinh;
import org.hibernate.Session;
import java.util.List;

public class ChiTietLichTrinhDAO extends BaseDAO<ChiTietLichTrinh, String> {
    public ChiTietLichTrinhDAO() { super(ChiTietLichTrinh.class); }

    public List<ChiTietLichTrinh> findByLichTrinhMaLichTrinhOrderByThuTuGa(String maLT) {
        try (Session s = openSession()) {
            return s.createQuery(
                    "FROM ChiTietLichTrinh c WHERE c.lichTrinh.maLichTrinh = :id ORDER BY c.thuTuGa",
                    ChiTietLichTrinh.class).setParameter("id", maLT).list();
        }
    }
}
