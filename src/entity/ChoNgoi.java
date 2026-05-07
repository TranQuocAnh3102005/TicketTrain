package entity;

import java.math.BigDecimal;

public class ChoNgoi {
    private String maChoNgoi;
    private int tang;
    private int khoang;
    private String toa;
    private int soGhe;
    private String loaiChoNgoi; // Tương ứng MaLoaiToa
    private String trangThaiCho; // "Ghế trống", "Ghế chọn", "Đã bán"
    private double giaChoNgoi; // ✅ THÊM THUỘC TÍNH GIÁ

    // Constructors
    public ChoNgoi() {}

    public ChoNgoi(String maChoNgoi, int tang, int khoang, String toa, 
                   int soGhe, String loaiChoNgoi, String trangThaiCho, double giaChoNgoi) {
        this.maChoNgoi = maChoNgoi;
        this.tang = tang;
        this.khoang = khoang;
        this.toa = toa;
        this.soGhe = soGhe;
        this.loaiChoNgoi = loaiChoNgoi;
        this.trangThaiCho = trangThaiCho;
        this.giaChoNgoi = giaChoNgoi;
    }

    // Getters and Setters
    public String getMaChoNgoi() { return maChoNgoi; }
    public void setMaChoNgoi(String maChoNgoi) { this.maChoNgoi = maChoNgoi; }

    public int getTang() { return tang; }
    public void setTang(int tang) { this.tang = tang; }

    public int getKhoang() { return khoang; }
    public void setKhoang(int khoang) { this.khoang = khoang; }

    public String getToa() { return toa; }
    public void setToa(String toa) { this.toa = toa; }

    public int getSoGhe() { return soGhe; }
    public void setSoGhe(int soGhe) { this.soGhe = soGhe; }

    public String getLoaiChoNgoi() { return loaiChoNgoi; }
    public void setLoaiChoNgoi(String loaiChoNgoi) { this.loaiChoNgoi = loaiChoNgoi; }

    public String getTrangThaiCho() { return trangThaiCho; }
    public void setTrangThaiCho(String trangThaiCho) { this.trangThaiCho = trangThaiCho; }

    public double getGiaChoNgoi() { return giaChoNgoi; }
    public void setGiaChoNgoi(double giaChoNgoi) { this.giaChoNgoi = giaChoNgoi; }
}