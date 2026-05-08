package com.trainticket.service;

import com.trainticket.dao.GaTauDAO;
import com.trainticket.entity.GaTau;
import java.util.List;
import java.util.Optional;

public class GaTauService {
    private final GaTauDAO dao;
    public GaTauService(GaTauDAO dao) { this.dao = dao; }
    public List<GaTau> getAll() { return dao.findAll(); }
    public Optional<GaTau> getById(String id) { return dao.findById(id); }
    public List<GaTau> getActive() { return dao.findByTrangThaiGa(true); }
    public List<GaTau> search(String ten) { return dao.findByTenGaContainingIgnoreCase(ten); }
    public GaTau save(GaTau entity) { return dao.save(entity); }
    public void delete(String id) { dao.deleteById(id); }
}
