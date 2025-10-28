package entity;

import java.time.LocalDateTime;

public class LichTrinh {
    private String maLichTrinh;
    private String maChuyenTau;
    private String gaDi;
    private String gaDen;
    private LocalDateTime thoiGianKhoiHanh;
    private LocalDateTime thoiGianDuKienDen;
    private boolean trangThai;

    // Constructor không tham số (cần cho DAO)
    public LichTrinh() {
    }

    // Constructor đầy đủ tham số
    public LichTrinh(String maLichTrinh, String maChuyenTau, String gaDi, String gaDen,
                     LocalDateTime thoiGianKhoiHanh, LocalDateTime thoiGianDuKienDen,
                     boolean trangThai) {
        this.maLichTrinh = maLichTrinh;
        this.maChuyenTau = maChuyenTau;
        this.gaDi = gaDi;
        this.gaDen = gaDen;
        this.thoiGianKhoiHanh = thoiGianKhoiHanh;
        this.thoiGianDuKienDen = thoiGianDuKienDen;
        this.trangThai = trangThai;
    }

    public String getMaLichTrinh() {
        return maLichTrinh;
    }

    public void setMaLichTrinh(String maLichTrinh) {
        this.maLichTrinh = maLichTrinh;
    }

    public String getMaChuyenTau() {
        return maChuyenTau;
    }

    public void setMaChuyenTau(String maChuyenTau) {
        this.maChuyenTau = maChuyenTau;
    }

    public String getGaDi() {
        return gaDi;
    }

    public void setGaDi(String gaDi) {
        this.gaDi = gaDi;
    }

    public String getGaDen() {
        return gaDen;
    }

    public void setGaDen(String gaDen) {
        this.gaDen = gaDen;
    }

    public LocalDateTime getThoiGianKhoiHanh() {
        return thoiGianKhoiHanh;
    }

    public void setThoiGianKhoiHanh(LocalDateTime thoiGianKhoiHanh) {
        this.thoiGianKhoiHanh = thoiGianKhoiHanh;
    }

    public LocalDateTime getThoiGianDuKienDen() {
        return thoiGianDuKienDen;
    }

    public void setThoiGianDuKienDen(LocalDateTime thoiGianDuKienDen) {
        this.thoiGianDuKienDen = thoiGianDuKienDen;
    }

    public boolean isTrangThai() {
        return trangThai;
    }

    public void setTrangThai(boolean trangThai) {
        this.trangThai = trangThai;
    }
}
