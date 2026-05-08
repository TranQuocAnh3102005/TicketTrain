package com.trainticket.service;

import com.trainticket.common.Role;
import com.trainticket.dao.TaiKhoanDAO;
import com.trainticket.entity.TaiKhoan;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class TaiKhoanService {
    private final TaiKhoanDAO dao;
    public TaiKhoanService(TaiKhoanDAO dao) { this.dao = dao; }
    public List<TaiKhoan> getAll() { return dao.findAll(); }
    public Optional<TaiKhoan> getById(int id) { return dao.findById(id); }
    public Optional<TaiKhoan> getByEmail(String email) { return dao.findByEmail(email); }
    public List<TaiKhoan> getByRole(Role role) { return dao.findByRole(role); }
    public List<TaiKhoan> getActive() { return dao.findByStatus(true); }
    public List<TaiKhoan> getByNhanVien(String maNV) { return dao.findByNhanVienMaNhanVien(maNV); }
    public boolean existsByEmail(String email) { return dao.existsByEmail(email); }
    public List<TaiKhoan> getByCreatedDate(LocalDate date) { return dao.findByCreatedDate(date); }
    public List<TaiKhoan> search(String keyword) { return dao.search(keyword); }
    public Optional<TaiKhoan> findByEmailAndPassword(String e, String p) { return dao.findByEmailAndPassword(e, p); }
    public TaiKhoan save(TaiKhoan entity) { return dao.save(entity); }
    public void delete(int id) { dao.deleteById(id); }
}
