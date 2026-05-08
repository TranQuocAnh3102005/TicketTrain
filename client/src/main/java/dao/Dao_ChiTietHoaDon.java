package dao;

import api.ApiClient;
import com.fasterxml.jackson.databind.JsonNode;
import dto.ChiTietHoaDon;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

public class Dao_ChiTietHoaDon {

    public Dao_ChiTietHoaDon() {}

    public boolean addChiTietHoaDon(ChiTietHoaDon chiTiet) {
        Map<String, Object> body = new HashMap<>();
        body.put("maHD", chiTiet.getMaHD());
        body.put("maVe", chiTiet.getMaVe());
        body.put("giaVeSauGiam", chiTiet.getGiaVeSauGiam());
        body.put("soluong", chiTiet.getSoluong());
        JsonNode r = ApiClient.post("/api/chi-tiet-hoa-don", body);
        return r != null;
    }
}
