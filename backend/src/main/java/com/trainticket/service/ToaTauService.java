package com.trainticket.service;

import com.trainticket.dao.ToaTauDAO;
import com.trainticket.entity.ToaTau;
import java.util.List;
import java.util.Optional;

public class ToaTauService {
    private final ToaTauDAO dao;
    public ToaTauService(ToaTauDAO dao) { this.dao = dao; }
    public List<ToaTau> getAll() { return dao.findAll(); }
    public Optional<ToaTau> getById(String id) { return dao.findById(id); }
    public List<ToaTau> getByTau(String maTau) { return dao.findByTauMaTau(maTau); }
    public ToaTau save(ToaTau entity) { return dao.save(entity); }
    public void delete(String id) { dao.deleteById(id); }
}
