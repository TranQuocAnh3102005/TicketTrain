package com.trainticket.service;

import com.trainticket.dao.NhanVienDAO;
import com.trainticket.entity.NhanVien;
import java.util.List;
import java.util.Optional;

public class NhanVienService {
    private final NhanVienDAO dao;
    public NhanVienService(NhanVienDAO dao) { this.dao = dao; }
    public List<NhanVien> getAll() { return dao.findAll(); }
    public Optional<NhanVien> getById(String id) { return dao.findById(id); }
    public List<NhanVien> getByChucVu(String chucVu) { return dao.findByChucVu(chucVu); }
    public List<NhanVien> getByTrangThai(String tt) { return dao.findByTrangThai(tt); }
    public List<NhanVien> search(String hoTen) { return dao.findByHoTenContainingIgnoreCase(hoTen); }
    public NhanVien save(NhanVien entity) { return dao.save(entity); }
    public void delete(String id) { dao.deleteById(id); }
}
