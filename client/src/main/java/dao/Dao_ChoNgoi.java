package dao;

import api.ApiClient;
import com.fasterxml.jackson.databind.JsonNode;
import dto.ChoNgoi;

import java.util.ArrayList;
import java.util.List;

public class Dao_ChoNgoi {

    public Dao_ChoNgoi() {}
    public Dao_ChoNgoi(Object ignored) {}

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

    public ChoNgoi getByMaCho(String maCho) {
        JsonNode n = ApiClient.get("/api/cho-ngoi/" + ApiClient.encode(maCho));
        if (n == null || n.isMissingNode() || n.isNull()) return null;
        return map(n);
    }

    public ChoNgoi getByMa(String maCho) {
        return getByMaCho(maCho);
    }

    public String getTrangThaiCho(String maChoNgoi) {
        JsonNode n = ApiClient.get("/api/swing/cho-ngoi/" + ApiClient.encode(maChoNgoi) + "/trang-thai");
        if (n == null) return null;
        return n.isTextual() ? n.asText() : n.path("trangThaiCho").asText(null);
    }

    public List<ChoNgoi> getChoNgoiByToa(String maToa) {
        return getByToa(maToa);
    }

    public List<ChoNgoi> getByToa(String maToa) {
        List<ChoNgoi> list = new ArrayList<>();
        JsonNode arr = ApiClient.get("/api/cho-ngoi/toa/" + ApiClient.encode(maToa));
        if (arr != null && arr.isArray()) {
            arr.forEach(n -> list.add(map(n)));
        }
        return list;
    }

    public boolean updateTrangThaiCho(String maChoNgoi, String trangThai) {
        JsonNode r = ApiClient.patch(
                "/api/swing/cho-ngoi/" + ApiClient.encode(maChoNgoi) + "/trang-thai?trangThai=" + ApiClient.encode(trangThai),
                null);
        return r != null;
    }

    public boolean capNhatTrangThaiChoSauDoiVe(String maChoNgoi, String trangThai) {
        return updateTrangThaiCho(maChoNgoi, trangThai);
    }

    public double getGiaChoNgoiByMa(String maChoNgoi) {
        ChoNgoi c = getByMaCho(maChoNgoi);
        return c != null ? c.getGiaChoNgoi() : -1;
    }

    public double layGiaChoTheoMa(String maChoNgoi) {
        return getGiaChoNgoiByMa(maChoNgoi);
    }
}
