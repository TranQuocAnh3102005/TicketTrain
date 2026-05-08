package dao;

import api.ApiClient;
import com.fasterxml.jackson.databind.JsonNode;
import dto.KhachHang;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Dao_KhachHang {

    private KhachHang map(JsonNode n) {
        KhachHang kh = new KhachHang();
        kh.setMaKH(n.path("maKH").asText());
        kh.setTenKH(n.path("tenKH").asText());
        kh.setSoCCCD(n.path("soCCCD").asText(null));
        kh.setSdt(n.path("sdt").asText(null));
        kh.setEmail(n.path("email").asText(null));
        return kh;
    }

    public List<KhachHang> getAll() {
        List<KhachHang> list = new ArrayList<>();
        for (JsonNode n : ApiClient.get("/api/khach-hang")) list.add(map(n));
        return list;
    }

    public boolean insert(KhachHang kh) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("maKH", kh.getMaKH());
        body.put("tenKH", kh.getTenKH());
        body.put("soCCCD", kh.getSoCCCD());
        body.put("sdt", kh.getSdt());
        body.put("email", kh.getEmail());
        return ApiClient.post("/api/khach-hang", body) != null;
    }

    public boolean update(KhachHang kh) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("maKH", kh.getMaKH());
        body.put("tenKH", kh.getTenKH());
        body.put("soCCCD", kh.getSoCCCD());
        body.put("sdt", kh.getSdt());
        body.put("email", kh.getEmail());
        return ApiClient.put("/api/khach-hang/" + ApiClient.encode(kh.getMaKH()), body) != null;
    }

    public boolean delete(String maKH) {
        return ApiClient.delete("/api/khach-hang/" + ApiClient.encode(maKH));
    }

    public int getNextMaKHSequence() {
        String ma = generateMaKH();
        try { return Integer.parseInt(ma.replaceAll("[^0-9]", "")); } catch (Exception e) { return 1; }
    }

    public String generateMaKH() {
        JsonNode n = ApiClient.get("/api/swing/khach-hang/generate-ma");
        return (n == null || n.isMissingNode()) ? "KH00001" : n.asText();
    }

    public boolean addKhachHangKhongNgaySinh(String maKH, String tenKH, String soCCCD, String sdt, String email) {
        KhachHang kh = new KhachHang(maKH, tenKH, soCCCD, sdt, email);
        return insert(kh);
    }

    public List<KhachHang> findByCCCD(String cccd) {
        List<KhachHang> list = new ArrayList<>();
        for (JsonNode n : ApiClient.get("/api/swing/khach-hang/search?keyword=" + ApiClient.encode(cccd))) list.add(map(n));
        return list;
    }

    public KhachHang getByCCCD(String cccd) {
        JsonNode n = ApiClient.get("/api/khach-hang/cccd/" + ApiClient.encode(cccd));
        return (n == null || n.isMissingNode() || n.isArray()) ? null : map(n);
    }
}
