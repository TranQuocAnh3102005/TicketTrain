package dao;

import api.ApiClient;
import com.fasterxml.jackson.databind.JsonNode;
import dto.ChiTietTuyenDuong;

import java.util.ArrayList;
import java.util.List;

public class Dao_ChiTietTuyenDuong {

    public Dao_ChiTietTuyenDuong() {}

    public String findTuyen(String gaA, String gaB) {
        JsonNode r = ApiClient.get("/api/swing/chi-tiet-tuyen-duong/find-tuyen?gaA="
                + ApiClient.encode(gaA) + "&gaB=" + ApiClient.encode(gaB));
        if (r != null && r.has("maTuyen")) {
            String ma = r.path("maTuyen").asText("");
            return ma.isBlank() ? null : ma;
        }
        return null;
    }

    public int getThuTu(String maTuyen, String maGa) {
        JsonNode r = ApiClient.get("/api/swing/chi-tiet-tuyen-duong/" + ApiClient.encode(maTuyen)
                + "/thu-tu?maGa=" + ApiClient.encode(maGa));
        return r != null ? r.path("thuTu").asInt(-1) : -1;
    }

    public List<ChiTietTuyenDuong> getListGa(String maTuyen, int tu, int den, boolean desc) {
        List<ChiTietTuyenDuong> list = new ArrayList<>();
        JsonNode arr = ApiClient.get("/api/swing/chi-tiet-tuyen-duong/" + ApiClient.encode(maTuyen)
                + "/ga-list?tu=" + tu + "&den=" + den + "&desc=" + desc);
        if (arr != null && arr.isArray()) {
            arr.forEach(n -> {
                ChiTietTuyenDuong c = new ChiTietTuyenDuong();
                c.setMaTuyen(n.path("maTuyen").asText(null));
                c.setThuTu(n.path("thuTu").asInt());
                c.setMaGa(n.path("maGa").asText(null));
                list.add(c);
            });
        }
        return list;
    }

    public List<ChiTietTuyenDuong> getListGa(String maTuyen, int tu, int den) {
        return getListGa(maTuyen, tu, den, false);
    }
}
