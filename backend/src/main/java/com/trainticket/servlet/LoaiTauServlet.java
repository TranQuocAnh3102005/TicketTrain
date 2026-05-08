package com.trainticket.servlet;

import com.trainticket.entity.LoaiTau;
import com.trainticket.factory.ServiceFactory;
import com.trainticket.service.LoaiTauService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class LoaiTauServlet extends BaseServlet {
    private final LoaiTauService service;
    public LoaiTauServlet(ServiceFactory sf) { this.service = sf.getLoaiTauService(); }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String id = seg(req, 0);
        if (id == null) { writeJson(resp, service.getAll()); return; }
        service.getById(id)
            .ifPresentOrElse(
                e -> { try { writeJson(resp, e); } catch (IOException ex) { throw new RuntimeException(ex); } },
                () -> { try { writeError(resp, 404, "Not found"); } catch (IOException ex) { throw new RuntimeException(ex); } });
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        LoaiTau entity = readBody(req, LoaiTau.class);
        writeJson(resp, 201, service.save(entity));
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String id = seg(req, 0);
        if (id == null) { writeError(resp, 400, "id required"); return; }
        if (service.getById(id).isEmpty()) { writeError(resp, 404, "Not found"); return; }
        LoaiTau entity = readBody(req, LoaiTau.class);
        entity.setMaLoaiTau(id);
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
