package dao;

import api.ApiClient;
import com.fasterxml.jackson.databind.JsonNode;
import dto.NhanVien;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Dao_NhanVien {

    public Dao_NhanVien() {}

    private NhanVien map(JsonNode n) {
        NhanVien nv = new NhanVien();
        nv.setMaNhanVien(n.path("maNhanVien").asText(null));
        nv.setHoTen(n.path("hoTen").asText(null));
        String nsStr = n.path("ngaySinh").asText(null);
        if (nsStr != null && !nsStr.isBlank()) {
            try { nv.setNgaySinh(java.sql.Date.valueOf(nsStr.substring(0, 10))); } catch (Exception ignored) {}
        }
        String nvlStr = n.path("ngayVaoLam").asText(null);
        if (nvlStr != null && !nvlStr.isBlank()) {
            try { nv.setNgayVaoLam(java.sql.Date.valueOf(nvlStr.substring(0, 10))); } catch (Exception ignored) {}
        }
        nv.setSoCCCD(n.path("soCCCD").asText(null));
        nv.setGioiTinh(n.path("gioiTinh").asBoolean(true));
        nv.setSoDienThoai(n.path("soDienThoai").asText(null));
        nv.setEmail(n.path("email").asText(null));
        nv.setChucVu(n.path("chucVu").asText(null));
        nv.setTrangThai(n.path("trangThai").asText(null));
        return nv;
    }

    public List<NhanVien> getAllNhanVien() {
        List<NhanVien> list = new ArrayList<>();
        JsonNode arr = ApiClient.get("/api/nhan-vien");
        if (arr != null && arr.isArray()) arr.forEach(n -> list.add(map(n)));
        return list;
    }

    public boolean themNhanVien(NhanVien nv) throws SQLException {
        JsonNode r = ApiClient.post("/api/nhan-vien", toBody(nv));
        return r != null;
    }

    public boolean suaNhanVien(NhanVien nv) throws SQLException {
        JsonNode r = ApiClient.put("/api/nhan-vien/" + ApiClient.encode(nv.getMaNhanVien()), toBody(nv));
        return r != null;
    }

    public boolean xoaNhanVien(String maNV) {
        return ApiClient.delete("/api/nhan-vien/" + ApiClient.encode(maNV));
    }

    public List<NhanVien> locNhanVien(String maNV, String gioiTinh, String chucVu, String trangThai) {
        List<NhanVien> list = new ArrayList<>();
        StringBuilder url = new StringBuilder("/api/swing/nhan-vien/loc?");
        if (maNV != null && !maNV.isBlank())
            url.append("maNV=").append(ApiClient.encode(maNV)).append("&");
        if (gioiTinh != null && !gioiTinh.isBlank() && !"Tất cả".equals(gioiTinh))
            url.append("gioiTinh=").append(ApiClient.encode(gioiTinh)).append("&");
        if (chucVu != null && !chucVu.isBlank() && !"Tất cả".equals(chucVu))
            url.append("chucVu=").append(ApiClient.encode(chucVu)).append("&");
        if (trangThai != null && !trangThai.isBlank() && !"Tất cả".equals(trangThai))
            url.append("trangThai=").append(ApiClient.encode(trangThai)).append("&");
        JsonNode arr = ApiClient.get(url.toString());
        if (arr != null && arr.isArray()) arr.forEach(n -> list.add(map(n)));
        return list;
    }

    public String taoMaNhanVienMoi() {
        JsonNode r = ApiClient.get("/api/swing/nhan-vien/generate-ma");
        return r != null && r.isTextual() ? r.asText() : "NV0001";
    }

    public boolean kiemTraSoDienThoaiTonTai(String sdt, String maNVDangSua) throws SQLException {
        StringBuilder url = new StringBuilder("/api/swing/nhan-vien/check-sdt?sdt=" + ApiClient.encode(sdt));
        if (maNVDangSua != null && !maNVDangSua.isBlank())
            url.append("&maNVExclude=").append(ApiClient.encode(maNVDangSua));
        JsonNode r = ApiClient.get(url.toString());
        return r != null && r.asBoolean(false);
    }

    public boolean kiemTraCccdTonTai(String cccd, String maNVDangSua) throws SQLException {
        StringBuilder url = new StringBuilder("/api/swing/nhan-vien/check-cccd?cccd=" + ApiClient.encode(cccd));
        if (maNVDangSua != null && !maNVDangSua.isBlank())
            url.append("&maNVExclude=").append(ApiClient.encode(maNVDangSua));
        JsonNode r = ApiClient.get(url.toString());
        return r != null && r.asBoolean(false);
    }

    public boolean kiemTraEmailTonTai(String email, String maNVDangSua) throws SQLException {
        StringBuilder url = new StringBuilder("/api/swing/nhan-vien/check-email?email=" + ApiClient.encode(email));
        if (maNVDangSua != null && !maNVDangSua.isBlank())
            url.append("&maNVExclude=").append(ApiClient.encode(maNVDangSua));
        JsonNode r = ApiClient.get(url.toString());
        return r != null && r.asBoolean(false);
    }

    public List<String> layDanhSachMaNhanVien() {
        List<String> list = new ArrayList<>();
        getAllNhanVien().forEach(nv -> list.add(nv.getMaNhanVien()));
        return list;
    }

    public boolean kiemTraMaNhanVienTonTai(String maNhanVien) {
        JsonNode r = ApiClient.get("/api/nhan-vien/" + ApiClient.encode(maNhanVien));
        return r != null && !r.isMissingNode() && !r.isNull();
    }

    public String getEmailByMaNV(String maNV) {
        NhanVien nv = getById(maNV);
        return nv != null ? nv.getEmail() : null;
    }

    public NhanVien getById(String maNV) {
        if (maNV == null || maNV.isBlank()) return null;
        JsonNode n = ApiClient.get("/api/nhan-vien/" + ApiClient.encode(maNV));
        if (n == null || n.isMissingNode() || n.isNull()) return null;
        return map(n);
    }

    private Map<String, Object> toBody(NhanVien nv) {
        Map<String, Object> body = new HashMap<>();
        body.put("maNhanVien", nv.getMaNhanVien());
        body.put("hoTen", nv.getHoTen());
        body.put("ngaySinh", nv.getNgaySinh() != null
                ? new java.text.SimpleDateFormat("yyyy-MM-dd").format(nv.getNgaySinh()) : null);
        body.put("ngayVaoLam", nv.getNgayVaoLam() != null
                ? new java.text.SimpleDateFormat("yyyy-MM-dd").format(nv.getNgayVaoLam()) : null);
        body.put("soCCCD", nv.getSoCCCD());
        body.put("gioiTinh", nv.isGioiTinh());
        body.put("soDienThoai", nv.getSoDienThoai());
        body.put("email", nv.getEmail());
        body.put("chucVu", nv.getChucVu());
        body.put("trangThai", nv.getTrangThai());
        return body;
    }
}
