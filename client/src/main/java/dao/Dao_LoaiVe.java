package dao;

import api.ApiClient;
import com.fasterxml.jackson.databind.JsonNode;
import dto.LoaiVe;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Dao_LoaiVe {

    private LoaiVe map(JsonNode n) {
        LoaiVe lv = new LoaiVe();
        lv.setMaLoaiVe(n.path("maLoaiVe").asText());
        lv.setTenLoaiVe(n.path("tenLoaiVe").asText());
        JsonNode mg = n.path("mucGiamGia");
        lv.setMucGiamGia(mg.isNull() || mg.isMissingNode() ? BigDecimal.ZERO : mg.decimalValue());
        return lv;
    }

    public List<LoaiVe> getAllLoaiVe() {
        List<LoaiVe> list = new ArrayList<>();
        for (JsonNode n : ApiClient.get("/api/loai-ve")) list.add(map(n));
        return list;
    }

    public LoaiVe getLoaiVeByMaLoaiVe(String maLoaiVe) {
        JsonNode n = ApiClient.get("/api/loai-ve/" + ApiClient.encode(maLoaiVe));
        return (n == null || n.isMissingNode() || n.isArray()) ? null : map(n);
    }
}
