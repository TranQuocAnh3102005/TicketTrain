package entity;

public class GaTau {
    private String maGa;
    private String tenGa;
    private String diaChi;
    private boolean trangThaiGa;
    
    // Constructor
    public GaTau(String maGa, String tenGa, String diaChi, boolean trangThaiGa) {
        this.maGa = maGa;
        this.tenGa = tenGa;
        this.diaChi = diaChi;
        this.trangThaiGa = trangThaiGa;
    }
    
    // Getters
    public String getMaGa() { return maGa; }
    public String getTenGa() { return tenGa; }
    public String getDiaChi() { return diaChi; }
    public boolean isTrangThaiGa() { return trangThaiGa; }
    
    // Setters nếu cần
}