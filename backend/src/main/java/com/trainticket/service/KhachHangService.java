package com.trainticket.service;

import com.trainticket.dao.KhachHangDAO;
import com.trainticket.entity.KhachHang;
import java.util.List;
import java.util.Optional;

public class KhachHangService {
    private final KhachHangDAO dao;
    public KhachHangService(KhachHangDAO dao) { this.dao = dao; }
    public List<KhachHang> getAll() { return dao.findAll(); }
    public Optional<KhachHang> getById(String id) { return dao.findById(id); }
    public Optional<KhachHang> getByCCCD(String soCCCD) { return dao.findBySoCCCD(soCCCD); }
    public Optional<KhachHang> getByEmail(String email) { return dao.findByEmail(email); }
    public KhachHang save(KhachHang entity) { return dao.save(entity); }
    public void delete(String id) { dao.deleteById(id); }
}
