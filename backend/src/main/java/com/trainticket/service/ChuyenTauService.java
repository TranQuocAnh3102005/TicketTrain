package com.trainticket.service;

import com.trainticket.dao.ChuyenTauDAO;
import com.trainticket.entity.ChuyenTau;
import java.util.List;
import java.util.Optional;

public class ChuyenTauService {
    private final ChuyenTauDAO dao;
    public ChuyenTauService(ChuyenTauDAO dao) { this.dao = dao; }
    public List<ChuyenTau> getAll() { return dao.findAll(); }
    public Optional<ChuyenTau> getById(String id) { return dao.findById(id); }
    public List<ChuyenTau> getActive() { return dao.findByTrangThai(true); }
    public List<ChuyenTau> getByGaDi(String maGa) { return dao.findByGaDiMaGa(maGa); }
    public List<ChuyenTau> getByGaDen(String maGa) { return dao.findByGaDenMaGa(maGa); }
    public ChuyenTau save(ChuyenTau entity) { return dao.save(entity); }
    public void delete(String id) { dao.deleteById(id); }
}
