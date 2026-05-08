package dao;

import api.ApiClient;
import com.fasterxml.jackson.databind.JsonNode;
import dto.ChuyenTau;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Dao_ChuyenTau {

    private ChuyenTau map(JsonNode n) {
        ChuyenTau ct = new ChuyenTau();
        ct.setMaChuyenTau(n.path("maChuyenTau").asText());
        JsonNode gaDi = n.path("gaDi");
        ct.setGaDi(gaDi.isMissingNode() || gaDi.isNull() ? null : gaDi.path("maGa").asText(null));
        JsonNode gaDen = n.path("gaDen");
        ct.setGaDen(gaDen.isMissingNode() || gaDen.isNull() ? null : gaDen.path("maGa").asText(null));
        ct.setTrangThai(n.path("trangThai").asBoolean());
        return ct;
    }

    public List<ChuyenTau> getAll() {
        List<ChuyenTau> list = new ArrayList<>();
        for (JsonNode n : ApiClient.get("/api/chuyen-tau")) list.add(map(n));
        return list;
    }

    public List<ChuyenTau> getTop30() {
        List<ChuyenTau> all = getAll();
        return all.size() > 30 ? all.subList(0, 30) : all;
    }

    public List<String> getAllMaTau() {
        List<String> list = new ArrayList<>();
        for (JsonNode n : ApiClient.get("/api/chuyen-tau")) list.add(n.path("maChuyenTau").asText());
        return list;
    }

    public boolean exists(String maChuyenTau) {
        JsonNode n = ApiClient.get("/api/chuyen-tau/" + ApiClient.encode(maChuyenTau));
        return n != null && !n.isMissingNode() && !n.isArray();
    }

    public String generateMaChuyenTau() {
        JsonNode n = ApiClient.get("/api/swing/chuyen-tau/generate-ma");
        return (n == null || n.isMissingNode()) ? "CT001" : n.asText();
    }

    public ChuyenTau getByMa(String maChuyenTau) {
        if (maChuyenTau == null || maChuyenTau.isBlank()) return null;
        JsonNode n = ApiClient.get("/api/chuyen-tau/" + ApiClient.encode(maChuyenTau));
        return (n == null || n.isMissingNode() || n.isArray()) ? null : map(n);
    }

    public boolean insert(ChuyenTau ct) {
        return ApiClient.post("/api/chuyen-tau", buildBody(ct)) != null;
    }

    public boolean update(ChuyenTau ct) {
        return ApiClient.put("/api/chuyen-tau/" + ApiClient.encode(ct.getMaChuyenTau()), buildBody(ct)) != null;
    }

    public boolean delete(String maChuyenTau) {
        return ApiClient.delete("/api/chuyen-tau/" + ApiClient.encode(maChuyenTau));
    }

    private Map<String, Object> buildBody(ChuyenTau ct) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("maChuyenTau", ct.getMaChuyenTau());
        body.put("gaDi", ct.getGaDi() != null ? Map.of("maGa", ct.getGaDi()) : null);
        body.put("gaDen", ct.getGaDen() != null ? Map.of("maGa", ct.getGaDen()) : null);
        body.put("trangThai", ct.isTrangThai());
        return body;
    }
}
