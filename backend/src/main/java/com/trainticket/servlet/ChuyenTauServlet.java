package com.trainticket.servlet;

import com.trainticket.entity.ChuyenTau;
import com.trainticket.factory.ServiceFactory;
import com.trainticket.service.ChuyenTauService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class ChuyenTauServlet extends BaseServlet {
    private final ChuyenTauService service;
    public ChuyenTauServlet(ServiceFactory sf) { this.service = sf.getChuyenTauService(); }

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
        ChuyenTau entity = readBody(req, ChuyenTau.class);
        writeJson(resp, 201, service.save(entity));
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String id = seg(req, 0);
        if (id == null) { writeError(resp, 400, "id required"); return; }
        if (service.getById(id).isEmpty()) { writeError(resp, 404, "Not found"); return; }
        ChuyenTau entity = readBody(req, ChuyenTau.class);
        entity.setMaChuyenTau(id);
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
