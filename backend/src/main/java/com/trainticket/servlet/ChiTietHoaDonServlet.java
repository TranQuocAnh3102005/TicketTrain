package com.trainticket.servlet;

import com.trainticket.dao.HoaDonDAO;
import com.trainticket.dao.VeTauDAO;
import com.trainticket.entity.ChiTietHoaDon;
import com.trainticket.entity.ChiTietHoaDonId;
import com.trainticket.factory.DAOFactory;
import com.trainticket.factory.ServiceFactory;
import com.trainticket.service.ChiTietHoaDonService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Map;

public class ChiTietHoaDonServlet extends BaseServlet {
    private final ChiTietHoaDonService service;
    private final HoaDonDAO hoaDonDAO;
    private final VeTauDAO veTauDAO;

    public ChiTietHoaDonServlet(ServiceFactory sf) {
        this.service = sf.getChiTietHoaDonService();
        DAOFactory df = DAOFactory.getInstance();
        this.hoaDonDAO = df.getHoaDonDAO();
        this.veTauDAO = df.getVeTauDAO();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String seg0 = seg(req, 0), seg1 = seg(req, 1);
        if (seg0 == null) { writeJson(resp, service.getAll()); return; }
        if ("hoa-don".equals(seg0) && seg1 != null) { writeJson(resp, service.getByHoaDon(seg1)); return; }
        if ("ve".equals(seg0) && seg1 != null) { writeJson(resp, service.getByVe(seg1)); return; }
        if (seg1 != null) {
            service.getById(new ChiTietHoaDonId(seg0, seg1))
                .ifPresentOrElse(
                    e -> { try { writeJson(resp, e); } catch (IOException ex) { throw new RuntimeException(ex); } },
                    () -> { try { writeError(resp, 404, "Not found"); } catch (IOException ex) { throw new RuntimeException(ex); } });
        } else writeError(resp, 400, "bad request");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        @SuppressWarnings("unchecked")
        Map<String, Object> map = readBody(req, Map.class);

        String maHD = (String) map.get("maHD");
        String maVe = (String) map.get("maVe");

        ChiTietHoaDon entity = new ChiTietHoaDon();
        entity.setId(new ChiTietHoaDonId(maHD, maVe));

        hoaDonDAO.findById(maHD).ifPresent(entity::setHoaDon);
        veTauDAO.findById(maVe).ifPresent(entity::setVeTau);

        if (map.get("giaVeSauGiam") != null) {
            entity.setGiaVeSauGiam(new BigDecimal(map.get("giaVeSauGiam").toString()));
        }
        if (map.get("soluong") != null) {
            entity.setSoluong(((Number) map.get("soluong")).intValue());
        }

        writeJson(resp, 201, service.save(entity));
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String seg0 = seg(req, 0), seg1 = seg(req, 1);
        if (seg0 == null || seg1 == null) { writeError(resp, 400, "id required"); return; }
        ChiTietHoaDonId id = new ChiTietHoaDonId(seg0, seg1);
        if (service.getById(id).isEmpty()) { writeError(resp, 404, "Not found"); return; }

        @SuppressWarnings("unchecked")
        Map<String, Object> map = readBody(req, Map.class);
        ChiTietHoaDon entity = new ChiTietHoaDon();
        entity.setId(id);

        hoaDonDAO.findById(seg0).ifPresent(entity::setHoaDon);
        veTauDAO.findById(seg1).ifPresent(entity::setVeTau);

        if (map.get("giaVeSauGiam") != null) {
            entity.setGiaVeSauGiam(new BigDecimal(map.get("giaVeSauGiam").toString()));
        }
        if (map.get("soluong") != null) {
            entity.setSoluong(((Number) map.get("soluong")).intValue());
        }

        writeJson(resp, service.save(entity));
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String seg0 = seg(req, 0), seg1 = seg(req, 1);
        if (seg0 == null || seg1 == null) { writeError(resp, 400, "id required"); return; }
        ChiTietHoaDonId id = new ChiTietHoaDonId(seg0, seg1);
        if (service.getById(id).isEmpty()) { writeError(resp, 404, "Not found"); return; }
        service.delete(id);
        resp.setStatus(204);
    }
}
