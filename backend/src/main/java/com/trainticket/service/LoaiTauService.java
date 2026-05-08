package com.trainticket.service;

import com.trainticket.dao.LoaiTauDAO;
import com.trainticket.entity.LoaiTau;
import java.util.List;
import java.util.Optional;

public class LoaiTauService {
    private final LoaiTauDAO dao;
    public LoaiTauService(LoaiTauDAO dao) { this.dao = dao; }
    public List<LoaiTau> getAll() { return dao.findAll(); }
    public Optional<LoaiTau> getById(String id) { return dao.findById(id); }
    public LoaiTau save(LoaiTau entity) { return dao.save(entity); }
    public void delete(String id) { dao.deleteById(id); }
}
