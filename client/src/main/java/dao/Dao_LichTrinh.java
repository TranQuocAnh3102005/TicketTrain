package dao;

import api.ApiClient;
import com.fasterxml.jackson.databind.JsonNode;
import dto.ChuyenTau;
import dto.LichTrinh;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Dao_LichTrinh {

    private LichTrinh map(JsonNode n) {
        LichTrinh lt = new LichTrinh();
        lt.setMaLichTrinh(n.path("maLichTrinh").asText(null));

        JsonNode ct = n.path("chuyenTau");
        if (!ct.isMissingNode() && !ct.isNull()) {
            lt.setMaChuyenTau(ct.path("maChuyenTau").asText(null));
        } else {
            lt.setMaChuyenTau(n.path("maChuyenTau").asText(null));
        }

        JsonNode tau = n.path("tau");
        if (!tau.isMissingNode() && !tau.isNull()) {
            lt.setMaTau(tau.path("maTau").asText(null));
        } else {
            lt.setMaTau(n.path("maTau").asText(null));
        }

        lt.setThoiGianKhoiHanh(parseTs(n.path("thoiGianKhoiHanh").asText(null)));
        lt.setThoiGianDuKienDen(parseTs(n.path("thoiGianDuKienDen").asText(null)));
        lt.setTrangThai(n.path("trangThai").asBoolean(true));

        // attach ChuyenTau if present (for getUpcomingSchedules)
        if (!ct.isMissingNode() && !ct.isNull()) {
            ChuyenTau chuyenTau = new ChuyenTau();
            chuyenTau.setMaChuyenTau(ct.path("maChuyenTau").asText(null));
            JsonNode gaDi = ct.path("gaDi");
            JsonNode gaDen = ct.path("gaDen");
            if (!gaDi.isMissingNode() && !gaDi.isNull())
                chuyenTau.setGaDi(gaDi.path("tenGa").asText(null));
            if (!gaDen.isMissingNode() && !gaDen.isNull())
                chuyenTau.setGaDen(gaDen.path("tenGa").asText(null));
            lt.setChuyenTau(chuyenTau);
        }
        return lt;
    }

    private Timestamp parseTs(String s) {
        if (s == null || s.isBlank()) return null;
        try {
            return Timestamp.valueOf(LocalDateTime.parse(s));
        } catch (Exception e) {
            try {
                return Timestamp.valueOf(LocalDateTime.parse(s.replace("T", " ")));
            } catch (Exception ex) {
                return null;
            }
        }
    }

    public void updateTrangThaiDaChay() {
        ApiClient.post("/api/swing/lich-trinh/update-da-chay", null);
    }

    public List<LichTrinh> getAll() {
        List<LichTrinh> list = new ArrayList<>();
        JsonNode arr = ApiClient.get("/api/lich-trinh");
        if (arr != null && arr.isArray()) arr.forEach(n -> list.add(map(n)));
        return list;
    }

    public List<LichTrinh> get20LT() {
        List<LichTrinh> list = new ArrayList<>();
        JsonNode arr = ApiClient.get("/api/swing/lich-trinh/today");
        if (arr != null && arr.isArray()) arr.forEach(n -> list.add(map(n)));
        return list;
    }

    public List<LichTrinh> getLTToday() {
        return get20LT();
    }

    public String[] getGaDiGaDenByMaLichTrinh(String maLichTrinh) {
        JsonNode n = ApiClient.get("/api/swing/lich-trinh/" + ApiClient.encode(maLichTrinh) + "/ga-info");
        if (n != null && !n.isMissingNode()) {
            return new String[]{n.path("gaDi").asText(""), n.path("gaDen").asText("")};
        }
        return new String[]{"", ""};
    }

    public List<String> getAllMaTauDangHoatDong() {
        List<String> list = new ArrayList<>();
        JsonNode arr = ApiClient.get("/api/swing/lich-trinh/tau-active");
        if (arr != null && arr.isArray()) arr.forEach(n -> list.add(n.asText()));
        return list;
    }

    public List<LichTrinh> getLichTrinhTheoGa(String maGaDi, String maGaDen) {
        List<LichTrinh> list = new ArrayList<>();
        JsonNode arr = ApiClient.get("/api/swing/lich-trinh/by-ga?gaA=" + ApiClient.encode(maGaDi)
                + "&gaB=" + ApiClient.encode(maGaDen));
        if (arr != null && arr.isArray()) arr.forEach(n -> list.add(map(n)));
        return list;
    }

    public List<LichTrinh> getLichTrinhByGaAndNgay(String maGaDi, String maGaDen, Date ngay) {
        List<LichTrinh> list = new ArrayList<>();
        String ngayStr = new java.text.SimpleDateFormat("yyyy-MM-dd").format(ngay);
        JsonNode arr = ApiClient.get("/api/swing/lich-trinh/by-ga-ngay?gaA=" + ApiClient.encode(maGaDi)
                + "&gaB=" + ApiClient.encode(maGaDen) + "&ngay=" + ngayStr);
        if (arr != null && arr.isArray()) arr.forEach(n -> list.add(map(n)));
        return list;
    }

    public List<LichTrinh> getLichTrinhCungNgayCungTuyen(String maLichTrinh) {
        List<LichTrinh> list = new ArrayList<>();
        JsonNode arr = ApiClient.get("/api/swing/lich-trinh/" + ApiClient.encode(maLichTrinh) + "/cung-ngay-cung-tuyen");
        if (arr != null && arr.isArray()) arr.forEach(n -> list.add(map(n)));
        return list;
    }

    public LichTrinh getById(String maLichTrinh) {
        JsonNode n = ApiClient.get("/api/lich-trinh/" + ApiClient.encode(maLichTrinh));
        if (n == null || n.isMissingNode() || n.isNull()) return null;
        return map(n);
    }

    public boolean insert(LichTrinh lt) {
        Map<String, Object> body = buildBody(lt);
        JsonNode r = ApiClient.post("/api/lich-trinh", body);
        return r != null;
    }

    public boolean update(LichTrinh lt) {
        Map<String, Object> body = buildBody(lt);
        JsonNode r = ApiClient.put("/api/lich-trinh/" + ApiClient.encode(lt.getMaLichTrinh()), body);
        return r != null;
    }

    public boolean delete(String maLichTrinh) {
        return ApiClient.delete("/api/lich-trinh/" + ApiClient.encode(maLichTrinh));
    }

    public List<String> getMaTauChuaCoLichTrinh() {
        List<String> list = new ArrayList<>();
        JsonNode arr = ApiClient.get("/api/swing/lich-trinh/tau-chua-lich");
        if (arr != null && arr.isArray()) arr.forEach(n -> list.add(n.asText()));
        return list;
    }

    public List<String> getAllMaChuyenTauDangHoatDong() {
        List<String> list = new ArrayList<>();
        JsonNode arr = ApiClient.get("/api/swing/lich-trinh/chuyen-tau-active");
        if (arr != null && arr.isArray()) arr.forEach(n -> list.add(n.asText()));
        return list;
    }

    public boolean isTauBiTrungThoiDiem(String maTau, Timestamp tgKH) {
        String dt = tgKH.toLocalDateTime().toString();
        JsonNode r = ApiClient.get("/api/swing/lich-trinh/check-trung?maTau=" + ApiClient.encode(maTau)
                + "&tgKH=" + ApiClient.encode(dt));
        return r != null && r.asBoolean(false);
    }

    public boolean isTauBiTrungThoiDiemExclude(String maTau, Timestamp tgKH, String maLT) {
        String dt = tgKH.toLocalDateTime().toString();
        JsonNode r = ApiClient.get("/api/swing/lich-trinh/check-trung-exclude?maTau=" + ApiClient.encode(maTau)
                + "&tgKH=" + ApiClient.encode(dt) + "&maLT=" + ApiClient.encode(maLT));
        return r != null && r.asBoolean(false);
    }

    public boolean isTauTrungChuyenTauCungThoiDiem(String maTau, String maChuyenTau, Timestamp thoiGianKhoiHanh) {
        String dt = thoiGianKhoiHanh.toLocalDateTime().toString();
        JsonNode r = ApiClient.get("/api/swing/lich-trinh/check-trung-chuyen?maTau=" + ApiClient.encode(maTau)
                + "&maChuyenTau=" + ApiClient.encode(maChuyenTau) + "&tgKH=" + ApiClient.encode(dt));
        return r != null && r.asBoolean(false);
    }

    public boolean isTauBiTrungLich(String maTau, String maGaDi, Timestamp tgKH, Timestamp tgDen) {
        return isTauBiTrungThoiDiem(maTau, tgKH);
    }

    private Map<String, Object> buildBody(LichTrinh lt) {
        Map<String, Object> body = new HashMap<>();
        body.put("maLichTrinh", lt.getMaLichTrinh());
        if (lt.getMaChuyenTau() != null) {
            Map<String, Object> ct = new HashMap<>(); ct.put("maChuyenTau", lt.getMaChuyenTau()); body.put("chuyenTau", ct);
        }
        if (lt.getMaTau() != null) {
            Map<String, Object> tau = new HashMap<>(); tau.put("maTau", lt.getMaTau()); body.put("tau", tau);
        }
        body.put("thoiGianKhoiHanh", lt.getThoiGianKhoiHanh() != null
                ? lt.getThoiGianKhoiHanh().toLocalDateTime().toString() : null);
        body.put("thoiGianDuKienDen", lt.getThoiGianDuKienDen() != null
                ? lt.getThoiGianDuKienDen().toLocalDateTime().toString() : null);
        body.put("trangThai", lt.isTrangThai());
        return body;
    }
}
