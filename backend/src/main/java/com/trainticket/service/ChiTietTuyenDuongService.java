package com.trainticket.service;

import com.trainticket.dao.ChiTietTuyenDuongDAO;
import com.trainticket.entity.ChiTietTuyenDuong;
import com.trainticket.entity.ChiTietTuyenDuongId;
import java.util.List;
import java.util.Optional;

public class ChiTietTuyenDuongService {
    private final ChiTietTuyenDuongDAO dao;
    public ChiTietTuyenDuongService(ChiTietTuyenDuongDAO dao) { this.dao = dao; }
    public List<ChiTietTuyenDuong> getAll() { return dao.findAll(); }
    public Optional<ChiTietTuyenDuong> getById(ChiTietTuyenDuongId id) { return dao.findById(id); }
    public List<ChiTietTuyenDuong> getByTuyen(String maTuyen) { return dao.findByMaTuyenOrderByThuTu(maTuyen); }
    public ChiTietTuyenDuong save(ChiTietTuyenDuong entity) { return dao.save(entity); }
    public void delete(ChiTietTuyenDuongId id) { dao.deleteById(id); }
}
