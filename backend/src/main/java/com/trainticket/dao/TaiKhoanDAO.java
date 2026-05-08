package com.trainticket.dao;

import com.trainticket.common.Role;
import com.trainticket.entity.TaiKhoan;
import org.hibernate.Session;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class TaiKhoanDAO extends BaseDAO<TaiKhoan, Integer> {

    public TaiKhoanDAO() { super(TaiKhoan.class); }

    public Optional<TaiKhoan> findByEmail(String email) {
        try (Session s = openSession()) {
            return s.createQuery("FROM TaiKhoan t WHERE t.email = :e", TaiKhoan.class)
                    .setParameter("e", email).uniqueResultOptional();
        }
    }

    public Optional<TaiKhoan> findByEmailAndPassword(String email, String password) {
        try (Session s = openSession()) {
            return s.createQuery("FROM TaiKhoan t WHERE t.email = :e AND t.password = :p", TaiKhoan.class)
                    .setParameter("e", email).setParameter("p", password).uniqueResultOptional();
        }
    }

    public List<TaiKhoan> findByRole(Role role) {
        try (Session s = openSession()) {
            return s.createQuery("FROM TaiKhoan t WHERE t.role = :r", TaiKhoan.class)
                    .setParameter("r", role).list();
        }
    }

    public List<TaiKhoan> findByStatus(boolean status) {
        try (Session s = openSession()) {
            return s.createQuery("FROM TaiKhoan t WHERE t.status = :st", TaiKhoan.class)
                    .setParameter("st", status).list();
        }
    }

    public List<TaiKhoan> findByNhanVienMaNhanVien(String maNV) {
        try (Session s = openSession()) {
            return s.createQuery("FROM TaiKhoan t WHERE t.nhanVien.maNhanVien = :maNV", TaiKhoan.class)
                    .setParameter("maNV", maNV).list();
        }
    }

    public boolean existsByEmail(String email) {
        try (Session s = openSession()) {
            Long count = s.createQuery("SELECT COUNT(t) FROM TaiKhoan t WHERE t.email = :e", Long.class)
                    .setParameter("e", email).uniqueResult();
            return count != null && count > 0;
        }
    }

    public List<TaiKhoan> findByCreatedDate(LocalDate date) {
        try (Session s = openSession()) {
            return s.createQuery("FROM TaiKhoan t WHERE t.createdDate = :d", TaiKhoan.class)
                    .setParameter("d", date).list();
        }
    }

    public List<TaiKhoan> search(String keyword) {
        String kw = "%" + keyword.toLowerCase() + "%";
        try (Session s = openSession()) {
            return s.createQuery(
                    "FROM TaiKhoan t WHERE LOWER(t.userName) LIKE :kw OR LOWER(t.email) LIKE :kw",
                    TaiKhoan.class).setParameter("kw", kw).list();
        }
    }
}
