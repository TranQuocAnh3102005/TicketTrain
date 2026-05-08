package com.trainticket.service;

import com.trainticket.dao.LoaiToaDAO;
import com.trainticket.entity.LoaiToa;
import java.util.List;
import java.util.Optional;

public class LoaiToaService {
    private final LoaiToaDAO dao;
    public LoaiToaService(LoaiToaDAO dao) { this.dao = dao; }
    public List<LoaiToa> getAll() { return dao.findAll(); }
    public Optional<LoaiToa> getById(String id) { return dao.findById(id); }
    public LoaiToa save(LoaiToa entity) { return dao.save(entity); }
    public void delete(String id) { dao.deleteById(id); }
}
