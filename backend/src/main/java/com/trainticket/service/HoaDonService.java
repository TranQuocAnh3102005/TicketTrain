package com.trainticket.service;

import com.trainticket.dao.HoaDonDAO;
import com.trainticket.entity.HoaDon;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class HoaDonService {
    private final HoaDonDAO dao;
    public HoaDonService(HoaDonDAO dao) { this.dao = dao; }
    public List<HoaDon> getAll() { return dao.findAll(); }
    public Optional<HoaDon> getById(String id) { return dao.findById(id); }
    public List<HoaDon> getByKhachHang(String maKH) { return dao.findByKhachHangMaKH(maKH); }
    public List<HoaDon> getByNhanVien(String maNV) { return dao.findByNhanVienMaNhanVien(maNV); }
    public List<HoaDon> getByNgay(LocalDate ngay) { return dao.findByNgayLapHoaDon(ngay); }
    public List<HoaDon> getByDateRange(LocalDate from, LocalDate to) { return dao.findByNgayLapHoaDonBetween(from, to); }
    public HoaDon save(HoaDon entity) { return dao.save(entity); }
    public void delete(String id) { dao.deleteById(id); }
}
