package dao;

import api.ApiClient;
import com.fasterxml.jackson.databind.JsonNode;
import dto.KhuyenMai;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Dao_KhuyenMai {

    private KhuyenMai map(JsonNode n) {
        KhuyenMai km = new KhuyenMai();
        km.setMaKM(n.path("maKM").asText());
        km.setMoTa(n.path("moTa").asText(null));
        km.setLoaiKM(n.path("loaiKM").asText(null));
        String ad = n.path("ngayApDung").asText(null);
        String kt = n.path("ngayKetThuc").asText(null);
        if (ad != null && !ad.isBlank()) km.setNgayApDung(LocalDate.parse(ad));
        if (kt != null && !kt.isBlank()) km.setNgayKetThuc(LocalDate.parse(kt));
        km.setMucKM(n.path("mucKM").floatValue());
        km.setTrangThai(n.path("trangThai").asBoolean());
        return km;
    }

    public List<KhuyenMai> getAll() {
        List<KhuyenMai> list = new ArrayList<>();
        for (JsonNode n : ApiClient.get("/api/khuyen-mai")) list.add(map(n));
        return list;
    }

    public boolean insert(KhuyenMai km) {
        Map<String, Object> body = buildBody(km);
        return ApiClient.post("/api/khuyen-mai", body) != null;
    }

    public boolean update(KhuyenMai km) {
        Map<String, Object> body = buildBody(km);
        return ApiClient.put("/api/khuyen-mai/" + ApiClient.encode(km.getMaKM()), body) != null;
    }

    public List<KhuyenMai> getKhuyenMaiConHieuLuc() {
        List<KhuyenMai> list = new ArrayList<>();
        for (JsonNode n : ApiClient.get("/api/swing/khuyen-mai/hieu-luc")) list.add(map(n));
        return list;
    }

    public KhuyenMai getKhuyenMaiByMa(String maKM) {
        JsonNode n = ApiClient.get("/api/khuyen-mai/" + ApiClient.encode(maKM));
        return (n == null || n.isMissingNode() || n.isArray()) ? null : map(n);
    }

    public boolean delete(String maKM) {
        return ApiClient.delete("/api/khuyen-mai/" + ApiClient.encode(maKM));
    }

    private Map<String, Object> buildBody(KhuyenMai km) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("maKM", km.getMaKM());
        body.put("moTa", km.getMoTa());
        body.put("loaiKM", km.getLoaiKM());
        body.put("ngayApDung", km.getNgayApDung() != null ? km.getNgayApDung().toString() : null);
        body.put("ngayKetThuc", km.getNgayKetThuc() != null ? km.getNgayKetThuc().toString() : null);
        body.put("mucKM", km.getMucKM());
        body.put("trangThai", km.isTrangThai());
        return body;
    }
}
