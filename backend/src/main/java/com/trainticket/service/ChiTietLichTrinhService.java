package com.trainticket.service;

import com.trainticket.dao.ChiTietLichTrinhDAO;
import com.trainticket.entity.ChiTietLichTrinh;
import java.util.List;
import java.util.Optional;

public class ChiTietLichTrinhService {
    private final ChiTietLichTrinhDAO dao;
    public ChiTietLichTrinhService(ChiTietLichTrinhDAO dao) { this.dao = dao; }
    public List<ChiTietLichTrinh> getAll() { return dao.findAll(); }
    public Optional<ChiTietLichTrinh> getById(String id) { return dao.findById(id); }
    public List<ChiTietLichTrinh> getByLichTrinh(String maLT) { return dao.findByLichTrinhMaLichTrinhOrderByThuTuGa(maLT); }
    public ChiTietLichTrinh save(ChiTietLichTrinh entity) { return dao.save(entity); }
    public void delete(String id) { dao.deleteById(id); }
}
