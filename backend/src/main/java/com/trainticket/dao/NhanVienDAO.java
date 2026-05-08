package com.trainticket.dao;

import com.trainticket.entity.NhanVien;
import org.hibernate.Session;

import java.util.List;

public class NhanVienDAO extends BaseDAO<NhanVien, String> {

    public NhanVienDAO() { super(NhanVien.class); }

    public List<NhanVien> findByChucVu(String chucVu) {
        try (Session s = openSession()) {
            return s.createQuery("FROM NhanVien n WHERE n.chucVu = :cv", NhanVien.class)
                    .setParameter("cv", chucVu).list();
        }
    }

    public List<NhanVien> findByTrangThai(String trangThai) {
        try (Session s = openSession()) {
            return s.createQuery("FROM NhanVien n WHERE n.trangThai = :tt", NhanVien.class)
                    .setParameter("tt", trangThai).list();
        }
    }

    public List<NhanVien> findByHoTenContainingIgnoreCase(String hoTen) {
        try (Session s = openSession()) {
            return s.createQuery("FROM NhanVien n WHERE LOWER(n.hoTen) LIKE LOWER(:ht)", NhanVien.class)
                    .setParameter("ht", "%" + hoTen + "%").list();
        }
    }

    public boolean existsBySoDienThoai(String sdt) {
        try (Session s = openSession()) {
            Long c = s.createQuery("SELECT COUNT(n) FROM NhanVien n WHERE n.soDienThoai = :sdt", Long.class)
                    .setParameter("sdt", sdt).uniqueResult();
            return c != null && c > 0;
        }
    }

    public boolean existsBySoCCCD(String soCCCD) {
        try (Session s = openSession()) {
            Long c = s.createQuery("SELECT COUNT(n) FROM NhanVien n WHERE n.soCCCD = :cccd", Long.class)
                    .setParameter("cccd", soCCCD).uniqueResult();
            return c != null && c > 0;
        }
    }

    public boolean existsByEmail(String email) {
        try (Session s = openSession()) {
            Long c = s.createQuery("SELECT COUNT(n) FROM NhanVien n WHERE n.email = :e", Long.class)
                    .setParameter("e", email).uniqueResult();
            return c != null && c > 0;
        }
    }

    public boolean existsBySoDienThoaiAndMaNhanVienNot(String sdt, String maNV) {
        try (Session s = openSession()) {
            Long c = s.createQuery(
                    "SELECT COUNT(n) FROM NhanVien n WHERE n.soDienThoai = :sdt AND n.maNhanVien <> :maNV",
                    Long.class).setParameter("sdt", sdt).setParameter("maNV", maNV).uniqueResult();
            return c != null && c > 0;
        }
    }

    public boolean existsBySoCCCDAndMaNhanVienNot(String soCCCD, String maNV) {
        try (Session s = openSession()) {
            Long c = s.createQuery(
                    "SELECT COUNT(n) FROM NhanVien n WHERE n.soCCCD = :cccd AND n.maNhanVien <> :maNV",
                    Long.class).setParameter("cccd", soCCCD).setParameter("maNV", maNV).uniqueResult();
            return c != null && c > 0;
        }
    }

    public boolean existsByEmailAndMaNhanVienNot(String email, String maNV) {
        try (Session s = openSession()) {
            Long c = s.createQuery(
                    "SELECT COUNT(n) FROM NhanVien n WHERE n.email = :e AND n.maNhanVien <> :maNV",
                    Long.class).setParameter("e", email).setParameter("maNV", maNV).uniqueResult();
            return c != null && c > 0;
        }
    }

    public List<NhanVien> loc(String maNV, String gioiTinh, boolean gioiTinhBool,
                               String chucVu, String trangThai) {
        try (Session s = openSession()) {
            StringBuilder hql = new StringBuilder("FROM NhanVien n WHERE 1=1");
            if (maNV != null && !maNV.isEmpty())       hql.append(" AND n.maNhanVien = :maNV");
            if (gioiTinh != null && !gioiTinh.isEmpty()) hql.append(" AND n.gioiTinh = :gt");
            if (chucVu != null && !chucVu.isEmpty())   hql.append(" AND n.chucVu = :chucVu");
            if (trangThai != null && !trangThai.isEmpty()) hql.append(" AND n.trangThai = :trangThai");

            var q = s.createQuery(hql.toString(), NhanVien.class);
            if (maNV != null && !maNV.isEmpty())       q.setParameter("maNV", maNV);
            if (gioiTinh != null && !gioiTinh.isEmpty()) q.setParameter("gt", gioiTinhBool);
            if (chucVu != null && !chucVu.isEmpty())   q.setParameter("chucVu", chucVu);
            if (trangThai != null && !trangThai.isEmpty()) q.setParameter("trangThai", trangThai);
            return q.list();
        }
    }
}
