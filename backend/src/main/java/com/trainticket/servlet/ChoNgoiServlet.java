package com.trainticket.servlet;

import com.trainticket.entity.ChoNgoi;
import com.trainticket.factory.ServiceFactory;
import com.trainticket.service.ChoNgoiService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

public class ChoNgoiServlet extends BaseServlet {
    private final ChoNgoiService service;
    public ChoNgoiServlet(ServiceFactory sf) { this.service = sf.getChoNgoiService(); }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = pathInfo(req);
        if (isRoot(req)) { writeJson(resp, service.getAll()); return; }
        String seg0 = seg(req, 0), seg1 = seg(req, 1);
        if ("toa".equals(seg0) && seg1 != null) {
            writeJson(resp, service.getByToa(seg1));
        } else if ("trang-thai".equals(seg0) && seg1 != null) {
            writeJson(resp, service.getByTrangThai(seg1));
        } else {
            service.getById(path.substring(1))
                .ifPresentOrElse(
                    e -> { try { writeJson(resp, e); } catch (IOException ex) { throw new RuntimeException(ex); } },
                    () -> { try { writeError(resp, 404, "Not found"); } catch (IOException ex) { throw new RuntimeException(ex); } });
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        writeJson(resp, 201, service.save(readBody(req, ChoNgoi.class)));
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String id = seg(req, 0);
        if (id == null) { writeError(resp, 400, "id required"); return; }
        if (service.getById(id).isEmpty()) { writeError(resp, 404, "Not found"); return; }
        ChoNgoi entity = readBody(req, ChoNgoi.class);
        entity.setMaChoNgoi(id);
        writeJson(resp, service.save(entity));
    }

    @Override
    protected void doPatch(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String seg0 = seg(req, 0), seg1 = seg(req, 1);
        if (seg1 != null && "trang-thai".equals(seg1)) {
            // PATCH /api/cho-ngoi/{maCho}/trang-thai?trangThai=...
            String trangThai = req.getParameter("trangThai");
            service.getById(seg0).ifPresentOrElse(c -> {
                c.setTrangThaiCho(trangThai);
                try { writeJson(resp, service.save(c)); } catch (IOException ex) { throw new RuntimeException(ex); }
            }, () -> { try { writeError(resp, 404, "Not found"); } catch (IOException ex) { throw new RuntimeException(ex); } });
        } else if (seg0 != null) {
            @SuppressWarnings("unchecked")
            Map<String, Object> updates = readBody(req, Map.class);
            service.getById(seg0).ifPresentOrElse(cho -> {
                if (updates.containsKey("giaChoNgoi")) cho.setGiaChoNgoi(((Number) updates.get("giaChoNgoi")).doubleValue());
                if (updates.containsKey("trangThaiCho")) cho.setTrangThaiCho(updates.get("trangThaiCho").toString());
                try { writeJson(resp, service.save(cho)); } catch (IOException ex) { throw new RuntimeException(ex); }
            }, () -> { try { writeError(resp, 404, "Not found"); } catch (IOException ex) { throw new RuntimeException(ex); } });
        } else {
            writeError(resp, 400, "invalid path");
        }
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
