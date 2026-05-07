package entity;

import java.sql.Timestamp;
import java.time.LocalDateTime;

public class LichTrinh {
    private String maLichTrinh;
    private String maChuyenTau;
    private Timestamp thoiGianKhoiHanh;
    private Timestamp thoiGianDuKienDen;
    private boolean trangThai;
    private String maTau;

    private ChuyenTau chuyenTau; 

    public LichTrinh() {}

    public LichTrinh(String maLichTrinh, String maChuyenTau, String maTau,
            Timestamp thoiGianKhoiHanh, Timestamp thoiGianDuKienDen, boolean trangThai) {
        this.maLichTrinh = maLichTrinh;
        this.maChuyenTau = maChuyenTau;
        this.maTau = maTau;  
        this.thoiGianKhoiHanh = thoiGianKhoiHanh;
        this.thoiGianDuKienDen = thoiGianDuKienDen;
        this.trangThai = trangThai;
        // Biến this.chuyenTau sẽ tự động là null, an toàn cho code cũ
    }
    public String getTrangThaiText() {
        LocalDateTime now = LocalDateTime.now();

        // ĐÃ CHẠY
        if (!trangThai) {
            return "Đã chạy";
        }

        // CHƯA CHẠY
        if (thoiGianKhoiHanh.toLocalDateTime().isAfter(now)) {
            return "Chưa chạy";
        }

        // ĐANG CHẠY
        return "Đang chạy";
    }
    // --- Getter & Setter Cũ (Giữ nguyên) ---
    public String getMaLichTrinh() { return maLichTrinh; }
    public void setMaLichTrinh(String maLichTrinh) { this.maLichTrinh = maLichTrinh; }

    public String getMaChuyenTau() { return maChuyenTau; }
    public void setMaChuyenTau(String maChuyenTau) { this.maChuyenTau = maChuyenTau; }

    public Timestamp getThoiGianKhoiHanh() { return thoiGianKhoiHanh; }
    public void setThoiGianKhoiHanh(Timestamp thoiGianKhoiHanh) { this.thoiGianKhoiHanh = thoiGianKhoiHanh; }

    public Timestamp getThoiGianDuKienDen() { return thoiGianDuKienDen; }
    public void setThoiGianDuKienDen(Timestamp thoiGianDuKienDen) { this.thoiGianDuKienDen = thoiGianDuKienDen; }

    public boolean isTrangThai() { return trangThai; }
    public void setTrangThai(boolean trangThai) { this.trangThai = trangThai; }

    public String getMaTau() { return maTau; }
    public void setMaTau(String maTau) { this.maTau = maTau; }
    
    

    public ChuyenTau getChuyenTau() {
        return chuyenTau;
    }

    public void setChuyenTau(ChuyenTau chuyenTau) {
        this.chuyenTau = chuyenTau;
    }
    
    public boolean isDaChayXong() {
        if (thoiGianDuKienDen == null) return false;
        return thoiGianDuKienDen.toLocalDateTime()
                .isBefore(LocalDateTime.now());
    }

    @Override
    public String toString() {
        return "LichTrinh{" +
                "maLichTrinh='" + maLichTrinh + '\'' +
                ", maChuyenTau='" + maChuyenTau + '\'' +
                ", maTau='" + maTau + '\'' +
                ", thoiGianKhoiHanh=" + thoiGianKhoiHanh +
                ", thoiGianDuKienDen=" + thoiGianDuKienDen +
                ", trangThai=" + trangThai +
                ", chuyenTau=" + (chuyenTau != null ? chuyenTau.toString() : "null") + // In ra để debug cho dễ
                '}';
    }
}