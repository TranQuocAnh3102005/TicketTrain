package entity;

import java.io.Serializable;

public class ToaTau implements Serializable {
    private String maToa;     // VARCHAR(10), PK
    private int soToa;        // INT
    private String loaiToa;   // VARCHAR(5)
    private int soLuongGhe;   // INT
    private String maTau;     // VARCHAR(10), FK đến bảng Tau

    public ToaTau() {}

    public ToaTau(String maToa, int soToa, String loaiToa, int soLuongGhe, String maTau) {
        this.maToa = maToa;
        this.soToa = soToa;
        this.loaiToa = loaiToa;
        this.soLuongGhe = soLuongGhe;
        this.maTau = maTau;
    }

    public String getMaToa() {
        return maToa;
    }

    public void setMaToa(String maToa) {
        this.maToa = maToa;
    }

    public int getSoToa() {
        return soToa;
    }

    public void setSoToa(int soToa) {
        this.soToa = soToa;
    }

    public String getLoaiToa() {
        return loaiToa;
    }

    public void setLoaiToa(String loaiToa) {
        this.loaiToa = loaiToa;
    }

    public int getSoLuongGhe() {
        return soLuongGhe;
    }

    public void setSoLuongGhe(int soLuongGhe) {
        this.soLuongGhe = soLuongGhe;
    }

    public String getMaTau() {
        return maTau;
    }

    public void setMaTau(String maTau) {
        this.maTau = maTau;
    }

    @Override
    public String toString() {
        return "ToaTau{" +
                "maToa='" + maToa + '\'' +
                ", soToa=" + soToa +
                ", loaiToa='" + loaiToa + '\'' +
                ", soLuongGhe=" + soLuongGhe +
                ", maTau='" + maTau + '\'' +
                '}';
    }
}
