package dao;

import api.ApiClient;
import com.fasterxml.jackson.databind.JsonNode;
import dto.LoaiTau;
import java.util.ArrayList;
import java.util.List;

public class Dao_LoaiTau {

    private LoaiTau map(JsonNode n) {
        return new LoaiTau(n.path("maLoaiTau").asText(), n.path("tenLoaiTau").asText());
    }

    public List<LoaiTau> getAll() {
        List<LoaiTau> list = new ArrayList<>();
        for (JsonNode n : ApiClient.get("/api/loai-tau")) list.add(map(n));
        return list;
    }

    public LoaiTau getByMa(String maLoaiTau) {
        JsonNode n = ApiClient.get("/api/loai-tau/" + ApiClient.encode(maLoaiTau));
        return (n == null || n.isMissingNode() || n.isArray()) ? null : map(n);
    }

    public boolean insert(LoaiTau lt) {
        return ApiClient.post("/api/loai-tau",
                new java.util.LinkedHashMap<String, String>() {{
                    put("maLoaiTau", lt.getMaLoaiTau());
                    put("tenLoaiTau", lt.getTenLoaiTau());
                }}) != null;
    }

    public boolean insert(String maLoaiTau, String tenLoaiTau) {
        return insert(new LoaiTau(maLoaiTau, tenLoaiTau));
    }

    public boolean update(LoaiTau lt) {
        return ApiClient.put("/api/loai-tau/" + ApiClient.encode(lt.getMaLoaiTau()),
                new java.util.LinkedHashMap<String, String>() {{
                    put("maLoaiTau", lt.getMaLoaiTau());
                    put("tenLoaiTau", lt.getTenLoaiTau());
                }}) != null;
    }

    public boolean delete(String maLoaiTau) {
        return ApiClient.delete("/api/loai-tau/" + ApiClient.encode(maLoaiTau));
    }
}
