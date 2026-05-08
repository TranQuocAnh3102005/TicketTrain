package com.trainticket.dao;

import com.trainticket.entity.LichTrinh;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class LichTrinhDAO extends BaseDAO<LichTrinh, String> {

    public LichTrinhDAO() { super(LichTrinh.class); }

    public List<LichTrinh> findByTrangThai(boolean trangThai) {
        try (Session s = openSession()) {
            return s.createQuery("FROM LichTrinh l WHERE l.trangThai = :tt", LichTrinh.class)
                    .setParameter("tt", trangThai).list();
        }
    }

    public List<LichTrinh> findByChuyenTauMaChuyenTau(String maChuyenTau) {
        try (Session s = openSession()) {
            return s.createQuery("FROM LichTrinh l WHERE l.chuyenTau.maChuyenTau = :id", LichTrinh.class)
                    .setParameter("id", maChuyenTau).list();
        }
    }

    public List<LichTrinh> findByTauMaTau(String maTau) {
        try (Session s = openSession()) {
            return s.createQuery("FROM LichTrinh l WHERE l.tau.maTau = :id", LichTrinh.class)
                    .setParameter("id", maTau).list();
        }
    }

    public List<LichTrinh> findToday() {
        try (Session s = openSession()) {
            // Return next 20 future schedules (for ticket buying UI)
            return s.createQuery(
                    "FROM LichTrinh l WHERE l.thoiGianKhoiHanh >= current_timestamp ORDER BY l.thoiGianKhoiHanh",
                    LichTrinh.class)
                    .setMaxResults(20).list();
        }
    }

    public List<LichTrinh> findByGa(String gaA, String gaB) {
        try (Session s = openSession()) {
            return s.createQuery(
                    "FROM LichTrinh l WHERE l.chuyenTau.gaDi.maGa = :gaA AND l.chuyenTau.gaDen.maGa = :gaB " +
                    "AND l.trangThai = true ORDER BY l.thoiGianKhoiHanh", LichTrinh.class)
                    .setParameter("gaA", gaA).setParameter("gaB", gaB).list();
        }
    }

    public List<LichTrinh> findByGaAndNgay(String gaA, String gaB, LocalDate ngay) {
        try (Session s = openSession()) {
            return s.createQuery(
                    "FROM LichTrinh l WHERE l.chuyenTau.gaDi.maGa = :gaA AND l.chuyenTau.gaDen.maGa = :gaB " +
                    "AND cast(l.thoiGianKhoiHanh as date) = :ngay AND l.trangThai = true ORDER BY l.thoiGianKhoiHanh",
                    LichTrinh.class)
                    .setParameter("gaA", gaA).setParameter("gaB", gaB).setParameter("ngay", ngay).list();
        }
    }

    public List<LichTrinh> findCungNgayCungTuyen(String maLT) {
        try (Session s = openSession()) {
            return s.createQuery(
                    "SELECT l2 FROM LichTrinh l1, LichTrinh l2 WHERE l1.maLichTrinh = :maLT " +
                    "AND l1.chuyenTau = l2.chuyenTau " +
                    "AND cast(l2.thoiGianKhoiHanh as date) = cast(l1.thoiGianKhoiHanh as date) " +
                    "ORDER BY l2.thoiGianKhoiHanh", LichTrinh.class)
                    .setParameter("maLT", maLT).list();
        }
    }

    public List<String> findMaTauActive() {
        try (Session s = openSession()) {
            return s.createQuery("SELECT DISTINCT l.tau.maTau FROM LichTrinh l WHERE l.tau.trangThai = true",
                    String.class).list();
        }
    }

    public List<String> findTauChuaCoLich() {
        try (Session s = openSession()) {
            return s.createQuery(
                    "SELECT t.maTau FROM com.trainticket.entity.Tau t WHERE t.trangThai = true " +
                    "AND t.maTau NOT IN (SELECT DISTINCT l.tau.maTau FROM LichTrinh l)",
                    String.class).list();
        }
    }

    public List<String> findMaChuyenTauActive() {
        try (Session s = openSession()) {
            return s.createQuery(
                    "SELECT DISTINCT l.chuyenTau.maChuyenTau FROM LichTrinh l WHERE l.chuyenTau.trangThai = true",
                    String.class).list();
        }
    }

    public int updateDaChay(LocalDateTime now) {
        Session s = openSession();
        Transaction tx = null;
        try {
            tx = s.beginTransaction();
            int count = s.createMutationQuery(
                    "UPDATE LichTrinh l SET l.trangThai = false WHERE l.trangThai = true AND l.thoiGianDuKienDen < :now")
                    .setParameter("now", now).executeUpdate();
            tx.commit();
            return count;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new RuntimeException(e);
        } finally {
            s.close();
        }
    }

    public boolean isTrungThoiDiem(String maTau, LocalDateTime tgKH) {
        try (Session s = openSession()) {
            Long c = s.createQuery(
                    "SELECT COUNT(l) FROM LichTrinh l WHERE l.tau.maTau = :maTau AND l.thoiGianKhoiHanh = :tg",
                    Long.class).setParameter("maTau", maTau).setParameter("tg", tgKH).uniqueResult();
            return c != null && c > 0;
        }
    }

    public boolean isTrungThoiDiemExclude(String maTau, LocalDateTime tgKH, String maLT) {
        try (Session s = openSession()) {
            Long c = s.createQuery(
                    "SELECT COUNT(l) FROM LichTrinh l WHERE l.tau.maTau = :maTau AND l.thoiGianKhoiHanh = :tg " +
                    "AND l.maLichTrinh <> :maLT", Long.class)
                    .setParameter("maTau", maTau).setParameter("tg", tgKH).setParameter("maLT", maLT).uniqueResult();
            return c != null && c > 0;
        }
    }

    public boolean isTrungChuyenTau(String maTau, String maChuyenTau, LocalDateTime tgKH) {
        try (Session s = openSession()) {
            Long c = s.createQuery(
                    "SELECT COUNT(l) FROM LichTrinh l WHERE l.tau.maTau = :maTau " +
                    "AND l.chuyenTau.maChuyenTau = :maChuyenTau AND l.thoiGianKhoiHanh = :tg AND l.trangThai = true",
                    Long.class).setParameter("maTau", maTau).setParameter("maChuyenTau", maChuyenTau)
                    .setParameter("tg", tgKH).uniqueResult();
            return c != null && c > 0;
        }
    }
}
