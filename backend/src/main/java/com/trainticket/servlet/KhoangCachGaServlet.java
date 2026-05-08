package com.trainticket.servlet;

import com.trainticket.entity.KhoangCachGa;
import com.trainticket.entity.KhoangCachGaId;
import com.trainticket.factory.ServiceFactory;
import com.trainticket.service.KhoangCachGaService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class KhoangCachGaServlet extends BaseServlet {
    private final KhoangCachGaService service;
    public KhoangCachGaServlet(ServiceFactory sf) { this.service = sf.getKhoangCachGaService(); }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String seg0 = seg(req, 0), seg1 = seg(req, 1);
        if (seg0 == null) { writeJson(resp, service.getAll()); return; }
        if ("search".equals(seg0)) {
            String gaDi = req.getParameter("gaDi"), gaDen = req.getParameter("gaDen");
            service.getByGas(gaDi, gaDen)
                .ifPresentOrElse(
                    e -> { try { writeJson(resp, e); } catch (IOException ex) { throw new RuntimeException(ex); } },
                    () -> { try { writeError(resp, 404, "Not found"); } catch (IOException ex) { throw new RuntimeException(ex); } });
            return;
        }
        if (seg1 != null) {
            service.getById(new KhoangCachGaId(seg0, seg1))
                .ifPresentOrElse(
                    e -> { try { writeJson(resp, e); } catch (IOException ex) { throw new RuntimeException(ex); } },
                    () -> { try { writeError(resp, 404, "Not found"); } catch (IOException ex) { throw new RuntimeException(ex); } });
        } else writeError(resp, 400, "bad request");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        writeJson(resp, 201, service.save(readBody(req, KhoangCachGa.class)));
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String seg0 = seg(req, 0), seg1 = seg(req, 1);
        if (seg0 == null || seg1 == null) { writeError(resp, 400, "id required"); return; }
        KhoangCachGaId id = new KhoangCachGaId(seg0, seg1);
        if (service.getById(id).isEmpty()) { writeError(resp, 404, "Not found"); return; }
        KhoangCachGa entity = readBody(req, KhoangCachGa.class);
        entity.setId(id);
        writeJson(resp, service.save(entity));
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String seg0 = seg(req, 0), seg1 = seg(req, 1);
        if (seg0 == null || seg1 == null) { writeError(resp, 400, "id required"); return; }
        KhoangCachGaId id = new KhoangCachGaId(seg0, seg1);
        if (service.getById(id).isEmpty()) { writeError(resp, 404, "Not found"); return; }
        service.delete(id);
        resp.setStatus(204);
    }
}
