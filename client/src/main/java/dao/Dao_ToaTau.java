package dao;

import api.ApiClient;
import com.fasterxml.jackson.databind.JsonNode;
import dto.ToaTau;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Dao_ToaTau {

    public Dao_ToaTau() {}
    public Dao_ToaTau(Object ignored) {}

    private ToaTau map(JsonNode n) {
        ToaTau t = new ToaTau();
        t.setMaToa(n.path("maToa").asText());
        t.setSoToa(n.path("soToa").asInt());
        JsonNode lt = n.path("loaiToa");
        t.setLoaiToa(lt.isMissingNode() || lt.isNull() ? null : lt.path("maLoaiToa").asText(null));
        t.setSoLuongGhe(n.path("soLuongGhe").asInt());
        JsonNode tau = n.path("tau");
        t.setMaTau(tau.isMissingNode() || tau.isNull() ? null : tau.path("maTau").asText(null));
        return t;
    }

    public List<ToaTau> getToaByMaTau(String maTau) {
        List<ToaTau> list = new ArrayList<>();
        for (JsonNode n : ApiClient.get("/api/toa-tau/tau/" + ApiClient.encode(maTau))) list.add(map(n));
        return list;
    }

    public List<ToaTau> getToaByChuyenTau(String maChuyenTau) {
        return getToaByMaTau(maChuyenTau);
    }

    public int getTotalSeatsByMaTau(String maTau) {
        return getToaByMaTau(maTau).stream().mapToInt(ToaTau::getSoLuongGhe).sum();
    }

    public int getTotalSeatsByChuyenTau(String maChuyenTau) {
        return getTotalSeatsByMaTau(maChuyenTau);
    }

    public boolean insertToa(ToaTau toa) {
        return ApiClient.post("/api/toa-tau", buildBody(toa)) != null;
    }

    public boolean updateToa(ToaTau toa) {
        return ApiClient.put("/api/toa-tau/" + ApiClient.encode(toa.getMaToa()), buildBody(toa)) != null;
    }

    public boolean deleteToa(String maToa) {
        return ApiClient.delete("/api/toa-tau/" + ApiClient.encode(maToa));
    }

    public List<ToaTau> getAllToa() {
        List<ToaTau> list = new ArrayList<>();
        for (JsonNode n : ApiClient.get("/api/toa-tau")) list.add(map(n));
        return list;
    }

    public ToaTau getByMa(String maToa) {
        JsonNode n = ApiClient.get("/api/toa-tau/" + ApiClient.encode(maToa));
        return (n == null || n.isMissingNode() || n.isArray()) ? null : map(n);
    }

    private Map<String, Object> buildBody(ToaTau t) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("maToa", t.getMaToa());
        body.put("soToa", t.getSoToa());
        body.put("loaiToa", t.getLoaiToa() != null ? Map.of("maLoaiToa", t.getLoaiToa()) : null);
        body.put("soLuongGhe", t.getSoLuongGhe());
        body.put("tau", t.getMaTau() != null ? Map.of("maTau", t.getMaTau()) : null);
        return body;
    }
}
