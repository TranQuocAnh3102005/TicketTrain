package entity;

public class ChuyenTau {
    private String maChuyenTau;
    // ❌ XÓA: private String maTau;
    private String gaDi;
    private String gaDen;
    private boolean trangThai;

    public ChuyenTau() {}

    // ✅ Constructor KHÔNG CÓ maTau
    public ChuyenTau(String maChuyenTau, String gaDi, String gaDen, boolean trangThai) {
        this.maChuyenTau = maChuyenTau;
        this.gaDi = gaDi;
        this.gaDen = gaDen;
        this.trangThai = trangThai;
    }

    public String getMaChuyenTau() {
        return maChuyenTau;
    }

    public void setMaChuyenTau(String maChuyenTau) {
        this.maChuyenTau = maChuyenTau;
    }

    // ❌ XÓA: getMaTau() và setMaTau()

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

    public boolean isTrangThai() {
        return trangThai;
    }

    public void setTrangThai(boolean trangThai) {
        this.trangThai = trangThai;
    }

    @Override
    public String toString() {
        return "ChuyenTau{" +
                "maChuyenTau='" + maChuyenTau + '\'' +
                ", gaDi='" + gaDi + '\'' +
                ", gaDen='" + gaDen + '\'' +
                ", trangThai=" + trangThai +
                '}';
    }
}