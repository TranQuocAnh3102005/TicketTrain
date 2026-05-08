package com.trainticket.service;

import com.trainticket.dao.KhuyenMaiDAO;
import com.trainticket.entity.KhuyenMai;
import java.util.List;
import java.util.Optional;

public class KhuyenMaiService {
    private final KhuyenMaiDAO dao;
    public KhuyenMaiService(KhuyenMaiDAO dao) { this.dao = dao; }
    public List<KhuyenMai> getAll() { return dao.findAll(); }
    public Optional<KhuyenMai> getById(String id) { return dao.findById(id); }
    public List<KhuyenMai> getActive() { return dao.findByTrangThai(true); }
    public List<KhuyenMai> getByLoai(String loai) { return dao.findByLoaiKM(loai); }
    public KhuyenMai save(KhuyenMai entity) { return dao.save(entity); }
    public void delete(String id) { dao.deleteById(id); }
}
