package com.trainticket.servlet;

import com.trainticket.entity.KhachHang;
import com.trainticket.factory.ServiceFactory;
import com.trainticket.service.KhachHangService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class KhachHangServlet extends BaseServlet {
    private final KhachHangService service;
    public KhachHangServlet(ServiceFactory sf) { this.service = sf.getKhachHangService(); }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String id = seg(req, 0);
        String seg1 = seg(req, 1);

        // Handle /api/khach-hang/cccd/{soCCCD}
        if ("cccd".equals(id) && seg1 != null) {
            service.getByCCCD(seg1)
                .ifPresentOrElse(
                    e -> { try { writeJson(resp, e); } catch (IOException ex) { throw new RuntimeException(ex); } },
                    () -> { try { writeError(resp, 404, "Not found"); } catch (IOException ex) { throw new RuntimeException(ex); } });
            return;
        }

        if (id == null) { writeJson(resp, service.getAll()); return; }
        service.getById(id)
            .ifPresentOrElse(
                e -> { try { writeJson(resp, e); } catch (IOException ex) { throw new RuntimeException(ex); } },
                () -> { try { writeError(resp, 404, "Not found"); } catch (IOException ex) { throw new RuntimeException(ex); } });
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        KhachHang entity = readBody(req, KhachHang.class);
        writeJson(resp, 201, service.save(entity));
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String id = seg(req, 0);
        if (id == null) { writeError(resp, 400, "id required"); return; }
        if (service.getById(id).isEmpty()) { writeError(resp, 404, "Not found"); return; }
        KhachHang entity = readBody(req, KhachHang.class);
        entity.setMaKH(id);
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
