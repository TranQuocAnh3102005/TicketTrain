package dao;

import api.ApiClient;
import com.fasterxml.jackson.databind.JsonNode;

import java.sql.Date;
import java.util.LinkedHashMap;
import java.util.Map;

public class Dao_ThongKe {

    public Dao_ThongKe() {}

    public double getTongDoanhThuThang(int month, int year) {
        JsonNode r = ApiClient.get("/api/swing/thong-ke/tong-doanh-thu-thang?month=" + month + "&year=" + year);
        return r != null ? r.path("doanhThu").asDouble(0) : 0;
    }

    public int getTongSoVeThang(int month, int year) {
        JsonNode r = ApiClient.get("/api/swing/thong-ke/tong-doanh-thu-thang?month=" + month + "&year=" + year);
        return r != null ? r.path("soVe").asInt(0) : 0;
    }

    public int getTongSoHoaDonThang(int month, int year) {
        JsonNode r = ApiClient.get("/api/swing/thong-ke/tong-doanh-thu-thang?month=" + month + "&year=" + year);
        return r != null ? r.path("soHoaDon").asInt(0) : 0;
    }

    public int getTongSoHanhKhachThang(int month, int year) {
        return getTongSoVeThang(month, year);
    }

    public Map<Integer, Double> getDoanhThuTheoNgayTrongThang(int month, int year) {
        Map<Integer, Double> result = new LinkedHashMap<>();
        JsonNode arr = ApiClient.get("/api/swing/thong-ke/doanh-thu-ngay?month=" + month + "&year=" + year);
        if (arr != null && arr.isArray()) {
            arr.forEach(n -> result.put(n.path("ngay").asInt(), n.path("doanhThu").asDouble()));
        }
        return result;
    }

    public Map<Integer, Integer> getSoVeTheoNgayTrongThang(int month, int year) {
        Map<Integer, Integer> result = new LinkedHashMap<>();
        JsonNode arr = ApiClient.get("/api/swing/thong-ke/so-ve-ngay?month=" + month + "&year=" + year);
        if (arr != null && arr.isArray()) {
            arr.forEach(n -> result.put(n.path("ngay").asInt(), n.path("soVe").asInt()));
        }
        return result;
    }

    public Map<String, Integer> getSoVeTheoLoaiGhe(int month, int year) {
        Map<String, Integer> result = new LinkedHashMap<>();
        JsonNode arr = ApiClient.get("/api/swing/thong-ke/so-ve-loai-ghe?month=" + month + "&year=" + year);
        if (arr != null && arr.isArray()) {
            arr.forEach(n -> result.put(n.path("loai").asText(), n.path("soVe").asInt()));
        }
        return result;
    }

    public Map<String, Integer> getSoVeTheoTuyen(int month, int year) {
        Map<String, Integer> result = new LinkedHashMap<>();
        JsonNode arr = ApiClient.get("/api/swing/thong-ke/so-ve-tuyen?month=" + month + "&year=" + year);
        if (arr != null && arr.isArray()) {
            arr.forEach(n -> result.put(n.path("tuyen").asText(), n.path("soVe").asInt()));
        }
        return result;
    }

    // Range-based variants — fall back to monthly data when server doesn't expose range endpoints
    public double getTongDoanhThuKhoang(Date fromDate, Date toDate) {
        java.time.LocalDate f = fromDate.toLocalDate();
        return getTongDoanhThuThang(f.getMonthValue(), f.getYear());
    }

    public int getTongSoVeKhoang(Date fromDate, Date toDate) {
        java.time.LocalDate f = fromDate.toLocalDate();
        return getTongSoVeThang(f.getMonthValue(), f.getYear());
    }

    public int getTongSoHoaDonKhoang(Date fromDate, Date toDate) {
        java.time.LocalDate f = fromDate.toLocalDate();
        return getTongSoHoaDonThang(f.getMonthValue(), f.getYear());
    }

    public int getTongSoHanhKhachKhoang(Date fromDate, Date toDate) {
        return getTongSoVeKhoang(fromDate, toDate);
    }

    public Map<Date, Double> getDoanhThuTheoNgayTrongKhoang(Date fromDate, Date toDate) {
        return new LinkedHashMap<>();
    }

    public Map<Date, Integer> getSoVeTheoNgayTrongKhoang(Date fromDate, Date toDate) {
        return new LinkedHashMap<>();
    }

    public Map<String, Integer> getSoVeTheoLoaiGheKhoang(Date fromDate, Date toDate) {
        return new LinkedHashMap<>();
    }

    public Map<String, Integer> getSoVeTheoTuyenKhoang(Date fromDate, Date toDate) {
        return new LinkedHashMap<>();
    }
}
