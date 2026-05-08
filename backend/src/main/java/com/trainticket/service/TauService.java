package com.trainticket.service;

import com.trainticket.dao.TauDAO;
import com.trainticket.entity.Tau;
import java.util.List;
import java.util.Optional;

public class TauService {
    private final TauDAO dao;
    public TauService(TauDAO dao) { this.dao = dao; }
    public List<Tau> getAll() { return dao.findAll(); }
    public Optional<Tau> getById(String id) { return dao.findById(id); }
    public List<Tau> getActive() { return dao.findByTrangThai(true); }
    public List<Tau> getByLoaiTau(String maLoaiTau) { return dao.findByLoaiTauMaLoaiTau(maLoaiTau); }
    public Tau save(Tau entity) { return dao.save(entity); }
    public void delete(String id) { dao.deleteById(id); }
}
