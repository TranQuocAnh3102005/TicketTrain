package dao;

import api.ApiClient;
import com.fasterxml.jackson.databind.JsonNode;
import dto.ChoNgoi;

import java.util.ArrayList;
import java.util.List;

public class Dao_GiaChoNgoi {

    public Dao_GiaChoNgoi() {}

    private ChoNgoi map(JsonNode n) {
        ChoNgoi c = new ChoNgoi();
        c.setMaChoNgoi(n.path("maChoNgoi").asText(null));
        c.setTang(n.path("tang").asInt());
        c.setKhoang(n.path("khoang").asInt());
        c.setToa(n.path("toa").asText(null));
        c.setSoGhe(n.path("soGhe").asInt());
        JsonNode loai = n.path("loaiChoNgoi");
        c.setLoaiChoNgoi(loai.isMissingNode() || loai.isNull()
                ? null : loai.path("maLoaiToa").asText(null));
        c.setTrangThaiCho(n.path("trangThaiCho").asText(null));
        c.setGiaChoNgoi(n.path("giaChoNgoi").asDouble());
        return c;
    }

    public List<ChoNgoi> getAll() {
        List<ChoNgoi> list = new ArrayList<>();
        JsonNode arr = ApiClient.get("/api/cho-ngoi");
        if (arr != null && arr.isArray()) {
            arr.forEach(n -> list.add(map(n)));
        }
        return list;
    }

    public boolean updateGia(String maChoNgoi, double giaMoi) {
        java.util.Map<String, Object> body = new java.util.HashMap<>();
        body.put("giaChoNgoi", giaMoi);
        JsonNode r = ApiClient.patch("/api/cho-ngoi/" + ApiClient.encode(maChoNgoi), body);
        return r != null;
    }

    public int updateGiaTheoLoai(String loaiToa, double tyLe) {
        JsonNode r = ApiClient.patch(
                "/api/swing/cho-ngoi/gia-by-loai?loaiToa=" + ApiClient.encode(loaiToa)
                        + "&tyLe=" + tyLe,
                null);
        if (r != null && r.has("updated")) return r.path("updated").asInt();
        return 0;
    }
}
