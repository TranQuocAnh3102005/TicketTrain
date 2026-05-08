package com.trainticket.servlet;

import com.trainticket.entity.GaTau;
import com.trainticket.factory.ServiceFactory;
import com.trainticket.service.GaTauService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class GaTauServlet extends BaseServlet {
    private final GaTauService service;
    public GaTauServlet(ServiceFactory sf) { this.service = sf.getGaTauService(); }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String id = seg(req, 0);

        // Handle /api/ga-tau/search?ten=keyword
        if ("search".equals(id)) {
            String keyword = req.getParameter("ten");
            if (keyword == null || keyword.isBlank()) {
                writeJson(resp, service.getAll());
            } else {
                writeJson(resp, service.search(keyword));
            }
            return;
        }

        // Handle /api/ga-tau/{id}
        if (id == null) {
            writeJson(resp, service.getAll());
            return;
        }

        service.getById(id)
            .ifPresentOrElse(
                e -> { try { writeJson(resp, e); } catch (IOException ex) { throw new RuntimeException(ex); } },
                () -> { try { writeError(resp, 404, "Not found"); } catch (IOException ex) { throw new RuntimeException(ex); } });
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        GaTau entity = readBody(req, GaTau.class);
        writeJson(resp, 201, service.save(entity));
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String id = seg(req, 0);
        if (id == null) { writeError(resp, 400, "id required"); return; }
        if (service.getById(id).isEmpty()) { writeError(resp, 404, "Not found"); return; }
        GaTau entity = readBody(req, GaTau.class);
        entity.setMaGa(id);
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
