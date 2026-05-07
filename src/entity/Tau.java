package entity;

public class Tau {
    private String maTau;
    private String tenTau;
    private String loaiTau;
    private boolean trangThai; // true = sẵn sàng, false = bảo trì/ngừng

    public Tau() {}

    public Tau(String maTau, String tenTau, String loaiTau, boolean trangThai) {
        this.maTau = maTau;
        this.tenTau = tenTau;
        this.loaiTau = loaiTau;
        this.trangThai = trangThai;
    }

    public String getMaTau() { return maTau; }
    public void setMaTau(String maTau) { this.maTau = maTau; }

    public String getTenTau() { return tenTau; }
    public void setTenTau(String tenTau) { this.tenTau = tenTau; }

    public String getLoaiTau() { return loaiTau; }
    public void setLoaiTau(String loaiTau) { this.loaiTau = loaiTau; }

    public boolean isTrangThai() { return trangThai; }
    public void setTrangThai(boolean trangThai) { this.trangThai = trangThai; }

    @Override
    public String toString() {
        return tenTau + " (" + maTau + ")";
    }
}
