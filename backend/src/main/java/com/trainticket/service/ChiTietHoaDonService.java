package com.trainticket.service;

import com.trainticket.dao.ChiTietHoaDonDAO;
import com.trainticket.entity.ChiTietHoaDon;
import com.trainticket.entity.ChiTietHoaDonId;
import java.util.List;
import java.util.Optional;

public class ChiTietHoaDonService {
    private final ChiTietHoaDonDAO dao;
    public ChiTietHoaDonService(ChiTietHoaDonDAO dao) { this.dao = dao; }
    public List<ChiTietHoaDon> getAll() { return dao.findAll(); }
    public Optional<ChiTietHoaDon> getById(ChiTietHoaDonId id) { return dao.findById(id); }
    public List<ChiTietHoaDon> getByHoaDon(String maHD) { return dao.findByHoaDonMaHD(maHD); }
    public List<ChiTietHoaDon> getByVe(String maVe) { return dao.findByVeTauMaVe(maVe); }
    public ChiTietHoaDon save(ChiTietHoaDon entity) { return dao.save(entity); }
    public void delete(ChiTietHoaDonId id) { dao.deleteById(id); }
}
