package com.trainticket.service;

import com.trainticket.dao.KhoangCachGaDAO;
import com.trainticket.entity.KhoangCachGa;
import com.trainticket.entity.KhoangCachGaId;
import java.util.List;
import java.util.Optional;

public class KhoangCachGaService {
    private final KhoangCachGaDAO dao;
    public KhoangCachGaService(KhoangCachGaDAO dao) { this.dao = dao; }
    public List<KhoangCachGa> getAll() { return dao.findAll(); }
    public Optional<KhoangCachGa> getById(KhoangCachGaId id) { return dao.findById(id); }
    public Optional<KhoangCachGa> getByGas(String gaDi, String gaDen) { return dao.findByGas(gaDi, gaDen); }
    public KhoangCachGa save(KhoangCachGa entity) { return dao.save(entity); }
    public void delete(KhoangCachGaId id) { dao.deleteById(id); }
}
