package com.trainticket.servlet;

import com.trainticket.entity.HoaDon;
import com.trainticket.factory.ServiceFactory;
import com.trainticket.service.HoaDonService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;

public class HoaDonServlet extends BaseServlet {
    private final HoaDonService service;
    public HoaDonServlet(ServiceFactory sf) { this.service = sf.getHoaDonService(); }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String id = seg(req, 0);
        if (id == null) {
            String tuNgay = req.getParameter("tuNgay"), denNgay = req.getParameter("denNgay");
            String maKH = req.getParameter("maKH"), maNV = req.getParameter("maNV");
            if (tuNgay != null && denNgay != null) {
                writeJson(resp, service.getByDateRange(LocalDate.parse(tuNgay), LocalDate.parse(denNgay)));
            } else if (maKH != null) {
                writeJson(resp, service.getByKhachHang(maKH));
            } else if (maNV != null) {
                writeJson(resp, service.getByNhanVien(maNV));
            } else {
                writeJson(resp, service.getAll());
            }
            return;
        }
        // /khach-hang/{maKH}
        if ("khach-hang".equals(id)) {
            String maKH = seg(req, 1);
            if (maKH == null) { writeError(resp, 400, "maKH required"); return; }
            writeJson(resp, service.getByKhachHang(maKH)); return;
        }
        service.getById(id)
            .ifPresentOrElse(
                e -> { try { writeJson(resp, e); } catch (IOException ex) { throw new RuntimeException(ex); } },
                () -> { try { writeError(resp, 404, "Not found"); } catch (IOException ex) { throw new RuntimeException(ex); } });
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HoaDon entity = readBody(req, HoaDon.class);
        writeJson(resp, 201, service.save(entity));
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String id = seg(req, 0);
        if (id == null) { writeError(resp, 400, "id required"); return; }
        if (service.getById(id).isEmpty()) { writeError(resp, 404, "Not found"); return; }
        HoaDon entity = readBody(req, HoaDon.class);
        entity.setMaHD(id);
        writeJson(resp, service.save(entity));
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String id = seg(req, 0);
        if (id == null) { writeError(resp, 400, "id required"); return; }
        if (service.getById(id).isEmpty()) { writeError(resp, 404, "Not found"); return; }
        service.delete(id);
        resp.setStatus(204);
    }
}
