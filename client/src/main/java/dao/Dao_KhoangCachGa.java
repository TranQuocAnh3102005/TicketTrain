package dao;

import api.ApiClient;
import com.fasterxml.jackson.databind.JsonNode;
import dto.KhoangCachGa;

public class Dao_KhoangCachGa {

    public Dao_KhoangCachGa() {}
    public Dao_KhoangCachGa(Object ignored) {}

    public double getKhoangCach(String maGaDi, String maGaDen) {
        JsonNode n = ApiClient.get("/api/khoang-cach-ga/" + ApiClient.encode(maGaDi) + "/" + ApiClient.encode(maGaDen));
        if (n == null || n.isMissingNode() || n.isArray()) return 0.0;
        return n.path("khoangCach").asDouble(0.0);
    }
}
