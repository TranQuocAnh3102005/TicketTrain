package com.trainticket.dao;

import com.trainticket.entity.HoaDon;
import org.hibernate.Session;

import java.time.LocalDate;
import java.util.List;

public class HoaDonDAO extends BaseDAO<HoaDon, String> {

    public HoaDonDAO() { super(HoaDon.class); }

    public List<HoaDon> findByKhachHangMaKH(String maKH) {
        try (Session s = openSession()) {
            return s.createQuery("FROM HoaDon h WHERE h.khachHang.maKH = :id", HoaDon.class)
                    .setParameter("id", maKH).list();
        }
    }

    public List<HoaDon> findByNhanVienMaNhanVien(String maNV) {
        try (Session s = openSession()) {
            return s.createQuery("FROM HoaDon h WHERE h.nhanVien.maNhanVien = :id", HoaDon.class)
                    .setParameter("id", maNV).list();
        }
    }

    public List<HoaDon> findByNgayLapHoaDon(LocalDate ngay) {
        try (Session s = openSession()) {
            return s.createQuery("FROM HoaDon h WHERE h.ngayLapHoaDon = :ngay", HoaDon.class)
                    .setParameter("ngay", ngay).list();
        }
    }

    public List<HoaDon> findByNgayLapHoaDonBetween(LocalDate from, LocalDate to) {
        try (Session s = openSession()) {
            return s.createQuery(
                    "FROM HoaDon h WHERE h.ngayLapHoaDon >= :from AND h.ngayLapHoaDon <= :to",
                    HoaDon.class).setParameter("from", from).setParameter("to", to).list();
        }
    }
}
