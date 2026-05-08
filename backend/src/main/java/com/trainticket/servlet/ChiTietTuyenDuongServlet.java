package com.trainticket.servlet;

import com.trainticket.entity.ChiTietTuyenDuong;
import com.trainticket.entity.ChiTietTuyenDuongId;
import com.trainticket.factory.ServiceFactory;
import com.trainticket.service.ChiTietTuyenDuongService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class ChiTietTuyenDuongServlet extends BaseServlet {
    private final ChiTietTuyenDuongService service;
    public ChiTietTuyenDuongServlet(ServiceFactory sf) { this.service = sf.getChiTietTuyenDuongService(); }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String seg0 = seg(req, 0), seg1 = seg(req, 1);
        if (seg0 == null) { writeJson(resp, service.getAll()); return; }
        if ("tuyen".equals(seg0) && seg1 != null) { writeJson(resp, service.getByTuyen(seg1)); return; }
        if (seg1 != null) {
            try {
                service.getById(new ChiTietTuyenDuongId(seg0, Integer.parseInt(seg1)))
                    .ifPresentOrElse(
                        e -> { try { writeJson(resp, e); } catch (IOException ex) { throw new RuntimeException(ex); } },
                        () -> { try { writeError(resp, 404, "Not found"); } catch (IOException ex) { throw new RuntimeException(ex); } });
            } catch (NumberFormatException e) { writeError(resp, 400, "invalid thuTu"); }
        } else writeError(resp, 400, "bad request");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        writeJson(resp, 201, service.save(readBody(req, ChiTietTuyenDuong.class)));
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String seg0 = seg(req, 0), seg1 = seg(req, 1);
        if (seg0 == null || seg1 == null) { writeError(resp, 400, "id required"); return; }
        ChiTietTuyenDuongId id = new ChiTietTuyenDuongId(seg0, Integer.parseInt(seg1));
        if (service.getById(id).isEmpty()) { writeError(resp, 404, "Not found"); return; }
        ChiTietTuyenDuong entity = readBody(req, ChiTietTuyenDuong.class);
        entity.setId(id);
        writeJson(resp, service.save(entity));
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String seg0 = seg(req, 0), seg1 = seg(req, 1);
        if (seg0 == null || seg1 == null) { writeError(resp, 400, "id required"); return; }
        ChiTietTuyenDuongId id = new ChiTietTuyenDuongId(seg0, Integer.parseInt(seg1));
        if (service.getById(id).isEmpty()) { writeError(resp, 404, "Not found"); return; }
        service.delete(id);
        resp.setStatus(204);
    }
}
