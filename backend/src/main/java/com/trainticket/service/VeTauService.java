package com.trainticket.service;

import com.trainticket.dao.VeTauDAO;
import com.trainticket.entity.VeTau;
import java.util.List;
import java.util.Optional;

public class VeTauService {
    private final VeTauDAO dao;
    public VeTauService(VeTauDAO dao) { this.dao = dao; }
    public List<VeTau> getAll() { return dao.findAll(); }
    public Optional<VeTau> getById(String id) { return dao.findById(id); }
    public List<VeTau> getByKhachHang(String maKH) { return dao.findByKhachHangMaKH(maKH); }
    public List<VeTau> getByLichTrinh(String maLT) { return dao.findByLichTrinhMaLichTrinh(maLT); }
    public List<VeTau> getByTinhTrang(String tt) { return dao.findByTinhTrangVe(tt); }
    public List<VeTau> getByHoaDon(String maHD) { return dao.findByHoaDonMaHD(maHD); }
    public VeTau save(VeTau entity) { return dao.save(entity); }
    public void delete(String id) { dao.deleteById(id); }
}
