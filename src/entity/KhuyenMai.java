package entity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import connect_database.DatabaseConnection; // ✅ Dùng class của bạn

public class KhuyenMai {

    private String maKM;
    private String moTa;
    private String loaiKM;
    private LocalDate ngayApDung;
    private LocalDate ngayKetThuc;
    private float mucKM;
    private boolean trangThai;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // ===================== CONSTRUCTORS =====================
    public KhuyenMai() {}

    public KhuyenMai(String maKM) {
        setMaKM(maKM);
    }

    public KhuyenMai(String maKM, String moTa, String loaiKM,
                     LocalDate ngayApDung, LocalDate ngayKetThuc,
                     float mucKM, boolean trangThai) {
        setMaKM(maKM);
        setMoTa(moTa);
        setLoaiKM(loaiKM);
        setNgayApDung(ngayApDung);
        setNgayKetThuc(ngayKetThuc);
        setMucKM(mucKM);
        setTrangThai(trangThai);
    }

    // ===================== GETTERS / SETTERS =====================

    public String getMaKM() { return maKM; }

    public void setMaKM(String maKM) {
        if (maKM == null || maKM.trim().isEmpty())
            throw new IllegalArgumentException("❌ Mã khuyến mãi không được để trống!");

        if (!maKM.matches("^KM\\d{3,}$"))
            throw new IllegalArgumentException("❌ Mã khuyến mãi không đúng định dạng (VD: KM001, KM010...)!");

        this.maKM = maKM.trim();
    }

    public String getMoTa() { return moTa; }

    public void setMoTa(String moTa) {
        if (moTa == null || moTa.trim().isEmpty())
            throw new IllegalArgumentException("❌ Mô tả bắt buộc phải có!");
        this.moTa = moTa.trim();
    }

    public String getLoaiKM() { return loaiKM; }

    public void setLoaiKM(String loaiKM) {
        // ✅ Theo DB của bạn: LoaiKM chính là "Người lớn", "Trẻ em", "Sinh viên",...
        // => KHÔNG validate theo "cố định/sự kiện" nữa, giữ đúng dữ liệu DB.

        if (loaiKM == null || loaiKM.trim().isEmpty()) {
            // nếu null thì vẫn fallback
            this.loaiKM = "Khuyến mãi cố định";
            return;
        }

        this.loaiKM = loaiKM.trim();
    }


    public LocalDate getNgayApDung() { return ngayApDung; }

    public void setNgayApDung(LocalDate ngayApDung) {
        if (ngayApDung == null)
            throw new IllegalArgumentException("❌ Ngày bắt đầu không được để trống!");
        if (this.ngayKetThuc != null && ngayApDung.isAfter(this.ngayKetThuc))
            throw new IllegalArgumentException("❌ Ngày bắt đầu không được sau ngày kết thúc!");
        this.ngayApDung = ngayApDung;
    }

    public LocalDate getNgayKetThuc() { return ngayKetThuc; }

    public void setNgayKetThuc(LocalDate ngayKetThuc) {
        if (ngayKetThuc == null)
            throw new IllegalArgumentException("❌ Ngày kết thúc không được để trống!");
        if (this.ngayApDung != null && ngayKetThuc.isBefore(this.ngayApDung))
            throw new IllegalArgumentException("❌ Ngày kết thúc phải sau ngày bắt đầu!");
        this.ngayKetThuc = ngayKetThuc;
    }

    public float getMucKM() { return mucKM; }

    public void setMucKM(float mucKM) {
        if (mucKM < 0 || mucKM > 1)
            throw new IllegalArgumentException("❌ Mức giảm giá phải nằm trong khoảng [0, 1]!");
        this.mucKM = mucKM;
    }

    public boolean isTrangThai() { return trangThai; }

    public void setTrangThai(Boolean trangThai) {
        if (trangThai == null)
            throw new IllegalArgumentException("❌ Trạng thái không hợp lệ!");
        this.trangThai = trangThai;
    }

    // ===================== TIỆN ÍCH =====================
    public String getNgayApDungStr() {
        return ngayApDung != null ? ngayApDung.format(FMT) : "";
    }

    public String getNgayKetThucStr() {
        return ngayKetThuc != null ? ngayKetThuc.format(FMT) : "";
    }

    @Override
    public String toString() {
        return String.format("KM[%s] - %s | %s - %s | %.1f%% | %s | %s",
                maKM, moTa,
                getNgayApDungStr(), getNgayKetThucStr(),
                mucKM * 100,
                loaiKM,
                trangThai ? "Hoạt động" : "Ngừng");
    }

    // ===================== PHÁT SINH MÃ TỰ ĐỘNG =====================
    public static String taoMaTuDong() {
        String maMoi = "KM001"; // Giá trị mặc định

        try {
            Connection con = DatabaseConnection.getInstance().getConnection();
            String sql = "SELECT MAX(MaKM) AS MaMax FROM KhuyenMai";
            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String maMax = rs.getString("MaMax");
                if (maMax != null && maMax.startsWith("KM")) {
                    // Tách số phía sau "KM" → +1
                    int so = Integer.parseInt(maMax.substring(2)) + 1;
                    maMoi = String.format("KM%03d", so);
                }
            }

            rs.close();
            stmt.close();

        } catch (Exception e) {
            System.err.println("⚠ Không thể sinh mã tự động, dùng KM001 mặc định");
            e.printStackTrace();
        }

        return maMoi;
    }
}
