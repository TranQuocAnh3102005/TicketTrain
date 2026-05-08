package com.trainticket.servlet;

import com.trainticket.entity.VeTau;
import com.trainticket.factory.ServiceFactory;
import com.trainticket.service.VeTauService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class VeTauServlet extends BaseServlet {
    private final VeTauService service;
    public VeTauServlet(ServiceFactory sf) { this.service = sf.getVeTauService(); }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String seg0 = seg(req, 0), seg1 = seg(req, 1);
        if (seg0 == null) { writeJson(resp, service.getAll()); return; }
        if ("khach-hang".equals(seg0) && seg1 != null) {
            writeJson(resp, service.getByKhachHang(seg1)); return;
        }
        if ("hoa-don".equals(seg0) && seg1 != null) {
            writeJson(resp, service.getByHoaDon(seg1)); return;
        }
        service.getById(seg0)
            .ifPresentOrElse(
                e -> { try { writeJson(resp, e); } catch (IOException ex) { throw new RuntimeException(ex); } },
                () -> { try { writeError(resp, 404, "Not found"); } catch (IOException ex) { throw new RuntimeException(ex); } });
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        VeTau entity = readBody(req, VeTau.class);
        writeJson(resp, 201, service.save(entity));
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String id = seg(req, 0);
        if (id == null) { writeError(resp, 400, "id required"); return; }
        if (service.getById(id).isEmpty()) { writeError(resp, 404, "Not found"); return; }
        VeTau entity = readBody(req, VeTau.class);
        entity.setMaVe(id);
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
