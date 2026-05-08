package dao;

import api.ApiClient;
import com.fasterxml.jackson.databind.JsonNode;
import dto.VeTau;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

public class Dao_VeTau {

    public Dao_VeTau() {}

    public Dao_VeTau(Object ignored) {}

    private VeTau map(JsonNode n) {
        VeTau v = new VeTau();
        v.setMaVe(n.path("maVe").asText(null));

        JsonNode kh = n.path("khachHang");
        v.setMaKH(kh.isMissingNode() || kh.isNull()
                ? n.path("maKH").asText(null) : kh.path("maKH").asText(null));

        JsonNode lt = n.path("lichTrinh");
        v.setMaLichTrinh(lt.isMissingNode() || lt.isNull()
                ? n.path("maLichTrinh").asText(null) : lt.path("maLichTrinh").asText(null));

        JsonNode lv = n.path("loaiVe");
        v.setMaLoaiVe(lv.isMissingNode() || lv.isNull()
                ? n.path("maLoaiVe").asText(null) : lv.path("maLoaiVe").asText(null));

        JsonNode cn = n.path("choNgoi");
        v.setMaSoCho(cn.isMissingNode() || cn.isNull()
                ? n.path("maSoCho").asText(null) : cn.path("maChoNgoi").asText(null));

        v.setTenHanhKhach(n.path("tenHanhKhach").asText(null));
        v.setSoCCCD(n.path("soCCCD").asText(null));
        v.setTinhTrangVe(n.path("tinhTrangVe").asText(null));
        v.setKhuHoi(n.path("khuHoi").asBoolean(false));

        JsonNode gv = n.path("giaVe");
        v.setGiaVe(gv.isMissingNode() || gv.isNull() ? BigDecimal.ZERO : gv.decimalValue());

        JsonNode gg = n.path("giaGiam");
        v.setGiaGiam(gg.isMissingNode() || gg.isNull() ? BigDecimal.ZERO : gg.decimalValue());

        JsonNode hd = n.path("hoaDon");
        v.setMaHD(hd.isMissingNode() || hd.isNull()
                ? n.path("maHD").asText(null) : hd.path("maHD").asText(null));
        return v;
    }

    public static String generateMaVe(int sequence) {
        String datePart = new SimpleDateFormat("yyyyMMdd").format(new Date());
        return "V" + datePart + String.format("%05d", sequence);
    }

    public boolean insertSimple(VeTau ve) {
        JsonNode r = ApiClient.post("/api/ve-tau", toBody(ve));
        return r != null;
    }

    public int getNextMaVeSequence() {
        JsonNode r = ApiClient.get("/api/swing/ve-tau/generate-seq");
        return r != null ? r.asInt(1) : 1;
    }

    public List<VeTau> getAll() {
        List<VeTau> list = new ArrayList<>();
        JsonNode arr = ApiClient.get("/api/ve-tau");
        if (arr != null && arr.isArray()) arr.forEach(n -> list.add(map(n)));
        return list;
    }

    public List<VeTau> getTop30VeMoiBan() {
        List<VeTau> list = new ArrayList<>();
        JsonNode arr = ApiClient.get("/api/swing/ve-tau/top30");
        if (arr != null && arr.isArray()) arr.forEach(n -> list.add(map(n)));
        return list;
    }

    public VeTau getVeByMaVe(String maVe) {
        JsonNode n = ApiClient.get("/api/ve-tau/" + ApiClient.encode(maVe));
        if (n == null || n.isMissingNode() || n.isNull()) return null;
        return map(n);
    }

    public List<VeTau> getByMaKH(String maKH) {
        List<VeTau> list = new ArrayList<>();
        JsonNode arr = ApiClient.get("/api/ve-tau/khach-hang/" + ApiClient.encode(maKH));
        if (arr != null && arr.isArray()) arr.forEach(n -> list.add(map(n)));
        return list;
    }

    public Set<String> getSoldSeatIdsByLichTrinh(String maLichTrinh) {
        Set<String> sold = new HashSet<>();
        JsonNode arr = ApiClient.get("/api/swing/ve-tau/sold-seats/" + ApiClient.encode(maLichTrinh));
        if (arr != null && arr.isArray()) arr.forEach(n -> sold.add(n.asText()));
        return sold;
    }

    public List<VeTau> getByHoaDon(String maHD) {
        List<VeTau> list = new ArrayList<>();
        JsonNode arr = ApiClient.get("/api/ve-tau/hoa-don/" + ApiClient.encode(maHD));
        if (arr != null && arr.isArray()) arr.forEach(n -> list.add(map(n)));
        return list;
    }

    public boolean upsertHoldSeat(VeTau ve) {
        JsonNode r = ApiClient.post("/api/swing/ve-tau/upsert-hold", toBody(ve));
        return r != null;
    }

    public VeTau getChiTietVeForDoiVe(String maVe) {
        return getVeByMaVe(maVe);
    }

    public boolean updateVeSauKhiDoiVe(VeTau ve) {
        JsonNode r = ApiClient.put("/api/swing/ve-tau/" + ApiClient.encode(ve.getMaVe()) + "/doi-ve", toBody(ve));
        return r != null;
    }

    public int getSoldByLichTrinh(String maLichTrinh) {
        JsonNode r = ApiClient.get("/api/swing/ve-tau/sold-count/" + ApiClient.encode(maLichTrinh));
        return r != null ? r.asInt(0) : 0;
    }

    public boolean isChoSold(String maLichTrinh, String maChoNgoi) {
        JsonNode r = ApiClient.get("/api/swing/ve-tau/check-cho-sold?maLT=" + ApiClient.encode(maLichTrinh)
                + "&maCho=" + ApiClient.encode(maChoNgoi));
        return r != null && r.asBoolean(false);
    }

    public void close() {}

    private Map<String, Object> toBody(VeTau v) {
        Map<String, Object> m = new HashMap<>();
        m.put("maVe", v.getMaVe());
        if (v.getMaKH() != null) {
            Map<String, Object> kh = new HashMap<>(); kh.put("maKH", v.getMaKH()); m.put("khachHang", kh);
        }
        if (v.getMaLichTrinh() != null) {
            Map<String, Object> lt = new HashMap<>(); lt.put("maLichTrinh", v.getMaLichTrinh()); m.put("lichTrinh", lt);
        }
        if (v.getMaLoaiVe() != null) {
            Map<String, Object> lv = new HashMap<>(); lv.put("maLoaiVe", v.getMaLoaiVe()); m.put("loaiVe", lv);
        }
        if (v.getMaSoCho() != null) {
            Map<String, Object> cn = new HashMap<>(); cn.put("maChoNgoi", v.getMaSoCho()); m.put("choNgoi", cn);
        }
        m.put("tenHanhKhach", v.getTenHanhKhach());
        m.put("soCCCD", v.getSoCCCD());
        m.put("tinhTrangVe", v.getTinhTrangVe());
        m.put("khuHoi", v.isKhuHoi());
        m.put("giaVe", v.getGiaVe());
        m.put("giaGiam", v.getGiaGiam());
        if (v.getMaHD() != null) {
            Map<String, Object> hd = new HashMap<>(); hd.put("maHD", v.getMaHD()); m.put("hoaDon", hd);
        }
        return m;
    }
}
