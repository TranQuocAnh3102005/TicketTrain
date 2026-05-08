package dao;

import api.ApiClient;
import com.fasterxml.jackson.databind.JsonNode;
import dto.LoaiToa;
import java.util.ArrayList;
import java.util.List;

public class Dao_LoaiToa {

    public Dao_LoaiToa() {}
    public Dao_LoaiToa(Object ignored) {}

    private LoaiToa map(JsonNode n) {
        return new LoaiToa(n.path("maLoaiToa").asText(), n.path("tenLoaiToa").asText());
    }

    public String getTenLoaiToaByMa(String maLoaiToa) {
        JsonNode n = ApiClient.get("/api/loai-toa/" + ApiClient.encode(maLoaiToa));
        return (n == null || n.isMissingNode() || n.isArray()) ? "" : n.path("tenLoaiToa").asText("");
    }

    public List<String> getAllMaLoaiToa() {
        List<String> list = new ArrayList<>();
        for (JsonNode n : ApiClient.get("/api/loai-toa")) list.add(n.path("maLoaiToa").asText());
        return list;
    }

    public List<LoaiToa> getAll() {
        List<LoaiToa> list = new ArrayList<>();
        for (JsonNode n : ApiClient.get("/api/loai-toa")) list.add(map(n));
        return list;
    }
}
