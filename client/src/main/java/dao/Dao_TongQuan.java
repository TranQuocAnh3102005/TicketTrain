package dao;

import api.ApiClient;
import com.fasterxml.jackson.databind.JsonNode;
import dto.ChuyenTau;
import dto.LichTrinh;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Dao_TongQuan {

    public Dao_TongQuan() {}

    public double getDailyRevenue() {
        JsonNode r = ApiClient.get("/api/swing/tong-quan/daily-revenue");
        return r != null ? r.path("revenue").asDouble(0) : 0;
    }

    public int getPassengerCount() {
        JsonNode r = ApiClient.get("/api/swing/tong-quan/passenger-count");
        return r != null ? (int) r.path("count").asLong(0) : 0;
    }

    public double getMonthlyRevenue() {
        JsonNode r = ApiClient.get("/api/swing/tong-quan/monthly-revenue");
        return r != null ? r.path("revenue").asDouble(0) : 0;
    }

    public List<LichTrinh> getUpcomingSchedules(int limit) {
        List<LichTrinh> list = new ArrayList<>();
        JsonNode arr = ApiClient.get("/api/swing/tong-quan/upcoming-schedules?limit=" + limit);
        if (arr != null && arr.isArray()) {
            arr.forEach(n -> {
                LichTrinh lt = new LichTrinh();
                lt.setMaLichTrinh(n.path("maLichTrinh").asText(null));
                lt.setTrangThai(n.path("trangThai").asBoolean(true));
                lt.setThoiGianKhoiHanh(parseTs(n.path("thoiGianKhoiHanh").asText(null)));
                lt.setThoiGianDuKienDen(parseTs(n.path("thoiGianDuKienDen").asText(null)));

                JsonNode ct = n.path("chuyenTau");
                if (!ct.isMissingNode() && !ct.isNull()) {
                    ChuyenTau chuyenTau = new ChuyenTau();
                    chuyenTau.setMaChuyenTau(ct.path("maChuyenTau").asText(null));
                    JsonNode gaDi = ct.path("gaDi");
                    JsonNode gaDen = ct.path("gaDen");
                    chuyenTau.setGaDi(!gaDi.isMissingNode() && !gaDi.isNull()
                            ? gaDi.path("tenGa").asText(null) : null);
                    chuyenTau.setGaDen(!gaDen.isMissingNode() && !gaDen.isNull()
                            ? gaDen.path("tenGa").asText(null) : null);
                    lt.setChuyenTau(chuyenTau);
                    lt.setMaChuyenTau(chuyenTau.getMaChuyenTau());
                }
                list.add(lt);
            });
        }
        return list;
    }

    public double[] getWeeklyRevenue(int weekOffset) {
        JsonNode r = ApiClient.get("/api/swing/tong-quan/weekly-revenue?weekOffset=" + weekOffset);
        double[] days = new double[7];
        if (r != null && r.has("days")) {
            JsonNode daysNode = r.path("days");
            for (int i = 0; i < 7 && i < daysNode.size(); i++) {
                days[i] = daysNode.get(i).asDouble(0);
            }
        }
        return days;
    }

    private Timestamp parseTs(String s) {
        if (s == null || s.isBlank()) return null;
        try { return Timestamp.valueOf(LocalDateTime.parse(s)); }
        catch (Exception e) { return null; }
    }
}
