package entity;

public class ChiTietTuyenDuong {
    private String maTuyen;
    private int thuTu;
    private String maGa;

    public ChiTietTuyenDuong() {}

    public ChiTietTuyenDuong(String maTuyen, int thuTu, String maGa) {
        this.maTuyen = maTuyen;
        this.thuTu = thuTu;
        this.maGa = maGa;
    }

    public String getMaTuyen() {
        return maTuyen;
    }

    public void setMaTuyen(String maTuyen) {
        this.maTuyen = maTuyen;
    }

    public int getThuTu() {
        return thuTu;
    }

    public void setThuTu(int thuTu) {
        this.thuTu = thuTu;
    }

    public String getMaGa() {
        return maGa;
    }

    public void setMaGa(String maGa) {
        this.maGa = maGa;
    }
}
