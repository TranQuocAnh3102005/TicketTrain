package com.trainticket.service;

import com.trainticket.dao.LichTrinhDAO;
import com.trainticket.entity.LichTrinh;
import java.util.List;
import java.util.Optional;

public class LichTrinhService {
    private final LichTrinhDAO dao;
    public LichTrinhService(LichTrinhDAO dao) { this.dao = dao; }
    public List<LichTrinh> getAll() { return dao.findAll(); }
    public Optional<LichTrinh> getById(String id) { return dao.findById(id); }
    public List<LichTrinh> getActive() { return dao.findByTrangThai(true); }
    public List<LichTrinh> getByChuyenTau(String maChuyenTau) { return dao.findByChuyenTauMaChuyenTau(maChuyenTau); }
    public List<LichTrinh> getByTau(String maTau) { return dao.findByTauMaTau(maTau); }
    public LichTrinh save(LichTrinh entity) { return dao.save(entity); }
    public void delete(String id) { dao.deleteById(id); }
}
