package dao;

import api.ApiClient;
import com.fasterxml.jackson.databind.JsonNode;
import dto.Tau;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Dao_Tau {

    private Tau map(JsonNode n) {
        Tau t = new Tau();
        t.setMaTau(n.path("maTau").asText());
        t.setTenTau(n.path("tenTau").asText());
        JsonNode lt = n.path("loaiTau");
        t.setLoaiTau(lt.isMissingNode() || lt.isNull() ? null : lt.path("maLoaiTau").asText(null));
        t.setTrangThai(n.path("trangThai").asBoolean());
        return t;
    }

    public List<Tau> getAll() {
        List<Tau> list = new ArrayList<>();
        for (JsonNode n : ApiClient.get("/api/tau")) list.add(map(n));
        return list;
    }

    public Tau getByMa(String maTau) {
        JsonNode n = ApiClient.get("/api/tau/" + ApiClient.encode(maTau));
        return (n == null || n.isMissingNode() || n.isArray()) ? null : map(n);
    }

    public boolean insert(Tau t) {
        return ApiClient.post("/api/tau", buildBody(t)) != null;
    }

    public boolean update(Tau t) {
        return ApiClient.put("/api/tau/" + ApiClient.encode(t.getMaTau()), buildBody(t)) != null;
    }

    public boolean delete(String maTau) {
        return ApiClient.delete("/api/tau/" + ApiClient.encode(maTau));
    }

    private Map<String, Object> buildBody(Tau t) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("maTau", t.getMaTau());
        body.put("tenTau", t.getTenTau());
        body.put("loaiTau", t.getLoaiTau() != null ? Map.of("maLoaiTau", t.getLoaiTau()) : null);
        body.put("trangThai", t.isTrangThai());
        return body;
    }
}
