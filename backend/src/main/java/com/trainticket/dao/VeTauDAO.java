package com.trainticket.dao;

import com.trainticket.entity.VeTau;
import org.hibernate.Session;

import java.util.List;

public class VeTauDAO extends BaseDAO<VeTau, String> {

    public VeTauDAO() { super(VeTau.class); }

    public List<VeTau> findByKhachHangMaKH(String maKH) {
        try (Session s = openSession()) {
            return s.createQuery("FROM VeTau v WHERE v.khachHang.maKH = :id", VeTau.class)
                    .setParameter("id", maKH).list();
        }
    }

    public List<VeTau> findByLichTrinhMaLichTrinh(String maLT) {
        try (Session s = openSession()) {
            return s.createQuery("FROM VeTau v WHERE v.lichTrinh.maLichTrinh = :id", VeTau.class)
                    .setParameter("id", maLT).list();
        }
    }

    public List<VeTau> findByTinhTrangVe(String tinhTrang) {
        try (Session s = openSession()) {
            return s.createQuery("FROM VeTau v WHERE v.tinhTrangVe = :tt", VeTau.class)
                    .setParameter("tt", tinhTrang).list();
        }
    }

    public List<VeTau> findByHoaDonMaHD(String maHD) {
        try (Session s = openSession()) {
            return s.createQuery("FROM VeTau v WHERE v.hoaDon.maHD = :id", VeTau.class)
                    .setParameter("id", maHD).list();
        }
    }

    public List<String> findSoldSeatIds(String maLT) {
        try (Session s = openSession()) {
            return s.createQuery(
                    "SELECT v.choNgoi.maChoNgoi FROM VeTau v WHERE v.lichTrinh.maLichTrinh = :maLT " +
                    "AND v.tinhTrangVe IN ('Đã bán','Đã đặt','Đang giữ')", String.class)
                    .setParameter("maLT", maLT).list();
        }
    }

    public long countSold(String maLT) {
        try (Session s = openSession()) {
            Long r = s.createQuery(
                    "SELECT COUNT(v) FROM VeTau v WHERE v.lichTrinh.maLichTrinh = :maLT " +
                    "AND v.tinhTrangVe IN ('Đã bán','Đã đặt','Đang giữ')", Long.class)
                    .setParameter("maLT", maLT).uniqueResult();
            return r == null ? 0 : r;
        }
    }

    public boolean isChoSold(String maLT, String maCho) {
        try (Session s = openSession()) {
            Long r = s.createQuery(
                    "SELECT COUNT(v) FROM VeTau v WHERE v.lichTrinh.maLichTrinh = :maLT " +
                    "AND v.choNgoi.maChoNgoi = :maCho " +
                    "AND v.tinhTrangVe IN ('Đã bán','Đã đặt','Đang giữ')", Long.class)
                    .setParameter("maLT", maLT).setParameter("maCho", maCho).uniqueResult();
            return r != null && r > 0;
        }
    }

    public List<VeTau> findTop30MoiBan() {
        try (Session s = openSession()) {
            return s.createQuery(
                    "SELECT v FROM VeTau v JOIN v.hoaDon h ORDER BY h.ngayLapHoaDon DESC, h.maHD DESC, v.maVe DESC",
                    VeTau.class).setMaxResults(30).list();
        }
    }

    public Integer findMaxSeq(String prefix) {
        String likePrefix = prefix.replace("%", "") ;
        try (Session s = openSession()) {
            // Use native SQL for SUBSTRING + CAST which varies by HQL version
            Object result = s.createNativeQuery(
                    "SELECT MAX(CAST(SUBSTRING(maVe, 10) AS UNSIGNED)) FROM Ve WHERE maVe LIKE :prefix")
                    .setParameter("prefix", likePrefix + "%").uniqueResult();
            if (result == null) return null;
            return ((Number) result).intValue();
        }
    }
}
