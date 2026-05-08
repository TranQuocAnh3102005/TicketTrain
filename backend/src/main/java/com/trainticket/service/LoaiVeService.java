package com.trainticket.service;

import com.trainticket.dao.LoaiVeDAO;
import com.trainticket.entity.LoaiVe;
import java.util.List;
import java.util.Optional;

public class LoaiVeService {
    private final LoaiVeDAO dao;
    public LoaiVeService(LoaiVeDAO dao) { this.dao = dao; }
    public List<LoaiVe> getAll() { return dao.findAll(); }
    public Optional<LoaiVe> getById(String id) { return dao.findById(id); }
    public LoaiVe save(LoaiVe entity) { return dao.save(entity); }
    public void delete(String id) { dao.deleteById(id); }
}
