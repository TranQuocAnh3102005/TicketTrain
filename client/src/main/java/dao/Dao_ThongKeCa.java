package dao;

import api.ApiClient;
import com.fasterxml.jackson.databind.JsonNode;

import java.time.LocalDate;

public class Dao_ThongKeCa {

    public Dao_ThongKeCa() {}

    public ThongKeNgayNhanVien getThongKeHomNay(String maNV, LocalDate ngay) {
        StringBuilder url = new StringBuilder("/api/swing/thong-ke/today?");
        if (maNV != null && !maNV.isBlank())
            url.append("maNV=").append(ApiClient.encode(maNV));
        JsonNode r = ApiClient.get(url.toString());
        if (r == null) return new ThongKeNgayNhanVien();
        return new ThongKeNgayNhanVien(
                r.path("doanhThu").asDouble(0),
                (int) r.path("soVe").asLong(0),
                r.path("doanhThu").asDouble(0));
    }

    public ThongKeNgayNhanVien getTongDoanhThuHomNay(LocalDate ngay) {
        JsonNode r = ApiClient.get("/api/swing/thong-ke/today");
        if (r == null) return new ThongKeNgayNhanVien();
        return new ThongKeNgayNhanVien(
                r.path("doanhThu").asDouble(0),
                (int) r.path("soVe").asLong(0),
                r.path("doanhThu").asDouble(0));
    }

    public static class ThongKeNgayNhanVien {

        private double doanhThu;
        private int soVe;
        private double tienMat;

        public ThongKeNgayNhanVien() { this(0, 0, 0); }

        public ThongKeNgayNhanVien(double doanhThu, int soVe, double tienMat) {
            this.doanhThu = doanhThu;
            this.soVe = soVe;
            this.tienMat = tienMat;
        }

        public double getDoanhThu() { return doanhThu; }
        public void setDoanhThu(double doanhThu) { this.doanhThu = doanhThu; }
        public int getSoVe() { return soVe; }
        public void setSoVe(int soVe) { this.soVe = soVe; }
        public double getTienMat() { return tienMat; }
        public void setTienMat(double tienMat) { this.tienMat = tienMat; }
    }
}
