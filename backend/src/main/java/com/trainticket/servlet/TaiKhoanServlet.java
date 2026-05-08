package com.trainticket.servlet;

import com.trainticket.entity.TaiKhoan;
import com.trainticket.factory.ServiceFactory;
import com.trainticket.service.TaiKhoanService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class TaiKhoanServlet extends BaseServlet {
    private final TaiKhoanService service;
    public TaiKhoanServlet(ServiceFactory sf) { this.service = sf.getTaiKhoanService(); }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String id = seg(req, 0);
        if (id == null) { writeJson(resp, service.getAll()); return; }
        service.getById(Integer.parseInt(id))
            .ifPresentOrElse(
                e -> { try { writeJson(resp, e); } catch (IOException ex) { throw new RuntimeException(ex); } },
                () -> { try { writeError(resp, 404, "Not found"); } catch (IOException ex) { throw new RuntimeException(ex); } });
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        TaiKhoan entity = readBody(req, TaiKhoan.class);
        writeJson(resp, 201, service.save(entity));
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String id = seg(req, 0);
        if (id == null) { writeError(resp, 400, "id required"); return; }
        if (service.getById(Integer.parseInt(id)).isEmpty()) { writeError(resp, 404, "Not found"); return; }
        TaiKhoan entity = readBody(req, TaiKhoan.class);
        entity.setUserID(Integer.parseInt(id));
        writeJson(resp, service.save(entity));
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String id = seg(req, 0);
        if (id == null) { writeError(resp, 400, "id required"); return; }
        if (service.getById(Integer.parseInt(id)).isEmpty()) { writeError(resp, 404, "Not found"); return; }
        service.delete(Integer.parseInt(id));
        resp.setStatus(204);
    }
}
