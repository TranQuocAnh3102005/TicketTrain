package com.trainticket.service;

import com.trainticket.dao.ChoNgoiDAO;
import com.trainticket.entity.ChoNgoi;
import java.util.List;
import java.util.Optional;

public class ChoNgoiService {
    private final ChoNgoiDAO dao;
    public ChoNgoiService(ChoNgoiDAO dao) { this.dao = dao; }
    public List<ChoNgoi> getAll() { return dao.findAll(); }
    public Optional<ChoNgoi> getById(String id) { return dao.findById(id); }
    public List<ChoNgoi> getByToa(String maToa) { return dao.findByToaTauMaToa(maToa); }
    public List<ChoNgoi> getByTrangThai(String tt) { return dao.findByTrangThaiCho(tt); }
    public ChoNgoi save(ChoNgoi entity) { return dao.save(entity); }
    public List<ChoNgoi> saveAll(List<ChoNgoi> list) { return dao.saveAll(list); }
    public void delete(String id) { dao.deleteById(id); }
}
