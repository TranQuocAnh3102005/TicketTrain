package dao;

import api.ApiClient;
import com.fasterxml.jackson.databind.JsonNode;
import dto.GaTau;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

public class Dao_GaTau {

    private GaTau map(JsonNode n) {
        return new GaTau(
                n.path("maGa").asText(),
                n.path("tenGa").asText(),
                n.path("diaChi").asText(null),
                n.path("trangThaiGa").asBoolean());
    }

    public GaTau getByMa(String maGa) {
        JsonNode n = ApiClient.get("/api/ga-tau/" + ApiClient.encode(maGa));
        return (n == null || n.isMissingNode() || n.isArray()) ? null : map(n);
    }

    public String getTenGaByMa(String maGa) {
        GaTau g = getByMa(maGa);
        return g == null ? "" : g.getTenGa();
    }

    public String getMaGaTheoTen(String tenGa) {
        if (tenGa == null || tenGa.isBlank()) return null;
        for (JsonNode n : ApiClient.get("/api/ga-tau/search?ten=" + ApiClient.encode(tenGa))) {
            if (tenGa.equalsIgnoreCase(n.path("tenGa").asText())) return n.path("maGa").asText();
        }
        return null;
    }

    public String getMaGaByTenGa(String tenGa) {
        return getMaGaTheoTen(tenGa);
    }

    public List<GaTau> getAll() {
        List<GaTau> list = new ArrayList<>();
        for (JsonNode n : ApiClient.get("/api/ga-tau")) list.add(map(n));
        return list;
    }

    public boolean isGaHoatDong(String maGa) {
        GaTau g = getByMa(maGa);
        return g != null && g.isTrangThaiGa();
    }

    public List<String> getTenGaList() {
        List<String> list = new ArrayList<>();
        for (JsonNode n : ApiClient.get("/api/ga-tau")) list.add(n.path("tenGa").asText());
        return list;
    }

    public boolean insert(GaTau ga) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("maGa", ga.getMaGa());
        body.put("tenGa", ga.getTenGa());
        body.put("diaChi", ga.getDiaChi());
        body.put("trangThaiGa", ga.isTrangThaiGa());
        return ApiClient.post("/api/ga-tau", body) != null;
    }

    public boolean update(GaTau ga) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("maGa", ga.getMaGa());
        body.put("tenGa", ga.getTenGa());
        body.put("diaChi", ga.getDiaChi());
        body.put("trangThaiGa", ga.isTrangThaiGa());
        return ApiClient.put("/api/ga-tau/" + ApiClient.encode(ga.getMaGa()), body) != null;
    }

    public boolean delete(String maGa) {
        return ApiClient.delete("/api/ga-tau/" + ApiClient.encode(maGa));
    }
}
