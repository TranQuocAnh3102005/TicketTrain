package dao;

import api.ApiClient;
import com.fasterxml.jackson.databind.JsonNode;
import dto.HoaDon;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Dao_HoaDon {

    public Dao_HoaDon() {}

    private HoaDon map(JsonNode n) {
        HoaDon h = new HoaDon();
        h.setMaHD(n.path("maHD").asText(null));

        JsonNode nv = n.path("nhanVien");
        h.setMaNV(nv.isMissingNode() || nv.isNull()
                ? n.path("maNV").asText(null) : nv.path("maNhanVien").asText(null));

        JsonNode kh = n.path("khachHang");
        h.setMaKH(kh.isMissingNode() || kh.isNull()
                ? n.path("maKH").asText(null) : kh.path("maKH").asText(null));

        String ngayStr = n.path("ngayLapHoaDon").asText(null);
        if (ngayStr != null && !ngayStr.isBlank()) {
            try { h.setNgayLapHoaDon(LocalDate.parse(ngayStr.substring(0, 10))); }
            catch (Exception ignored) {}
        }

        JsonNode km = n.path("khuyenMai");
        h.setMaKM(km.isMissingNode() || km.isNull()
                ? n.path("maKM").asText(null) : km.path("maKM").asText(null));

        JsonNode tt = n.path("tongTien");
        h.setTongTien(tt.isMissingNode() || tt.isNull() ? BigDecimal.ZERO : tt.decimalValue());

        JsonNode tgg = n.path("tongGiamGia");
        h.setTongGiamGia(tgg.isMissingNode() || tgg.isNull() ? BigDecimal.ZERO : tgg.decimalValue());
        return h;
    }

    public String generateMaHD() {
        JsonNode r = ApiClient.get("/api/swing/hoa-don/generate-ma");
        return r != null && r.isTextual() ? r.asText() : "HD00000001";
    }

    public boolean addHoaDon(HoaDon hoaDon) {
        Map<String, Object> body = toBody(hoaDon);
        JsonNode r = ApiClient.post("/api/hoa-don", body);
        return r != null;
    }

    public List<HoaDon> getAll() {
        List<HoaDon> list = new ArrayList<>();
        JsonNode arr = ApiClient.get("/api/hoa-don");
        if (arr != null && arr.isArray()) arr.forEach(n -> list.add(map(n)));
        return list;
    }

    public List<HoaDon> findByDateRange(LocalDate tuNgay, LocalDate denNgay) {
        List<HoaDon> list = new ArrayList<>();
        JsonNode arr = ApiClient.get("/api/hoa-don?tuNgay=" + tuNgay + "&denNgay=" + denNgay);
        if (arr != null && arr.isArray()) {
            arr.forEach(n -> list.add(map(n)));
        } else {
            // fallback: filter getAll
            getAll().stream()
                    .filter(h -> h.getNgayLapHoaDon() != null
                            && !h.getNgayLapHoaDon().isBefore(tuNgay)
                            && !h.getNgayLapHoaDon().isAfter(denNgay))
                    .forEach(list::add);
        }
        return list;
    }

    public List<HoaDon> search(String keyword) {
        List<HoaDon> list = new ArrayList<>();
        JsonNode arr = ApiClient.get("/api/swing/hoa-don/search?keyword=" + ApiClient.encode(keyword));
        if (arr != null && arr.isArray()) arr.forEach(n -> list.add(map(n)));
        return list;
    }

    public HoaDon getByMa(String maHD) {
        JsonNode n = ApiClient.get("/api/hoa-don/" + ApiClient.encode(maHD));
        if (n == null || n.isMissingNode() || n.isNull()) return null;
        return map(n);
    }

    public HoaDon findByVeTau(String maVe) {
        JsonNode n = ApiClient.get("/api/swing/hoa-don/by-ve/" + ApiClient.encode(maVe));
        if (n == null || n.isMissingNode() || n.isNull()) return null;
        return map(n);
    }

    public int getNextMaHDSequence() {
        String ma = generateMaHD();
        try {
            return Integer.parseInt(ma.replaceAll("[^0-9]", ""));
        } catch (Exception e) {
            return 1;
        }
    }

    private Map<String, Object> toBody(HoaDon h) {
        Map<String, Object> body = new HashMap<>();
        body.put("maHD", h.getMaHD());
        if (h.getMaNV() != null) {
            Map<String, Object> nv = new HashMap<>(); nv.put("maNhanVien", h.getMaNV()); body.put("nhanVien", nv);
        }
        if (h.getMaKH() != null) {
            Map<String, Object> kh = new HashMap<>(); kh.put("maKH", h.getMaKH()); body.put("khachHang", kh);
        }
        body.put("ngayLapHoaDon", h.getNgayLapHoaDon() != null ? h.getNgayLapHoaDon().toString() : null);
        if (h.getMaKM() != null) {
            Map<String, Object> km = new HashMap<>(); km.put("maKM", h.getMaKM()); body.put("khuyenMai", km);
        }
        body.put("tongTien", h.getTongTien());
        body.put("tongGiamGia", h.getTongGiamGia());
        return body;
    }
}
