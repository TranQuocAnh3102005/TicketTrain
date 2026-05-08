package dao;

import api.ApiClient;
import com.fasterxml.jackson.databind.JsonNode;
import common.Role;
import dto.NhanVien;
import dto.TaiKhoan;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Dao_TaiKhoan {

    public Dao_TaiKhoan() {}

    private TaiKhoan map(JsonNode n) {
        TaiKhoan tk = new TaiKhoan();
        tk.setUserID(n.path("userID").asInt());
        tk.setUserName(n.path("userName").asText(null));
        tk.setEmail(n.path("email").asText(null));
        tk.setPassword(n.path("password").asText(null));
        tk.setStatus(n.path("status").asBoolean(true));

        String roleStr = n.path("role").asText(null);
        if (roleStr != null) {
            try { tk.setRole(Role.valueOf(roleStr.toUpperCase())); } catch (Exception ignored) {}
        }

        String cdStr = n.path("createdDate").asText(null);
        if (cdStr != null && !cdStr.isBlank()) {
            try { tk.setCreatedDate(LocalDate.parse(cdStr.substring(0, 10))); } catch (Exception ignored) {}
        }

        JsonNode nvNode = n.path("nhanVien");
        if (!nvNode.isMissingNode() && !nvNode.isNull()) {
            NhanVien nv = new NhanVien();
            nv.setMaNhanVien(nvNode.path("maNhanVien").asText(null));
            nv.setHoTen(nvNode.path("hoTen").asText(null));
            tk.setNhanVien(nv);
            tk.setMaNhanVien(nv.getMaNhanVien());
        } else {
            String maNV = n.path("maNhanVien").asText(null);
            tk.setMaNhanVien(maNV);
            if (maNV != null) {
                NhanVien nv = new NhanVien();
                nv.setMaNhanVien(maNV);
                tk.setNhanVien(nv);
            }
        }
        return tk;
    }

    public String timMaTaiKhoanDauTienConTrong() {
        List<TaiKhoan> all = layDanhSachTaiKhoan();
        java.util.Set<Integer> ids = new java.util.HashSet<>();
        all.forEach(tk -> ids.add(tk.getUserID()));
        int next = 1;
        while (ids.contains(next)) next++;
        return String.format("TK%03d", next);
    }

    public List<TaiKhoan> timTheoMaNhanVien(String maNV) {
        List<TaiKhoan> list = new ArrayList<>();
        JsonNode arr = ApiClient.get("/api/swing/tai-khoan/by-nhan-vien/" + ApiClient.encode(maNV));
        if (arr != null && arr.isArray()) arr.forEach(n -> list.add(map(n)));
        return list;
    }

    public boolean themTaiKhoan(TaiKhoan tk) {
        JsonNode r = ApiClient.post("/api/tai-khoan", toBody(tk));
        return r != null;
    }

    public List<TaiKhoan> timTheoNgayTao(LocalDate ngay) {
        List<TaiKhoan> list = new ArrayList<>();
        JsonNode arr = ApiClient.get("/api/swing/tai-khoan/by-ngay-tao?ngay=" + ngay);
        if (arr != null && arr.isArray()) arr.forEach(n -> list.add(map(n)));
        return list;
    }

    public boolean capNhatTaiKhoan(TaiKhoan tk) {
        JsonNode r = ApiClient.put("/api/tai-khoan/" + tk.getUserID(), toBody(tk));
        return r != null;
    }

    public boolean xoaTaiKhoan(int userID) {
        return ApiClient.delete("/api/tai-khoan/" + userID);
    }

    public TaiKhoan timTheoMa(int userID) {
        JsonNode n = ApiClient.get("/api/tai-khoan/" + userID);
        if (n == null || n.isMissingNode() || n.isNull()) return null;
        return map(n);
    }

    public TaiKhoan timTheoEmail(String email) {
        JsonNode arr = ApiClient.get("/api/swing/tai-khoan/search?keyword=" + ApiClient.encode(email));
        if (arr != null && arr.isArray()) {
            for (JsonNode n : arr) {
                if (email.equalsIgnoreCase(n.path("email").asText(""))) return map(n);
            }
        }
        return null;
    }

    public List<TaiKhoan> layDanhSachTaiKhoan() {
        List<TaiKhoan> list = new ArrayList<>();
        JsonNode arr = ApiClient.get("/api/tai-khoan");
        if (arr != null && arr.isArray()) arr.forEach(n -> list.add(map(n)));
        return list;
    }

    public List<TaiKhoan> timKiem(String tuKhoa) {
        List<TaiKhoan> list = new ArrayList<>();
        JsonNode arr = ApiClient.get("/api/swing/tai-khoan/search?keyword=" + ApiClient.encode(tuKhoa));
        if (arr != null && arr.isArray()) arr.forEach(n -> list.add(map(n)));
        return list;
    }

    public boolean kiemTraTonTai(String email) {
        JsonNode r = ApiClient.get("/api/swing/tai-khoan/check-email?email=" + ApiClient.encode(email));
        return r != null && r.asBoolean(false);
    }

    private Map<String, Object> toBody(TaiKhoan tk) {
        Map<String, Object> body = new HashMap<>();
        body.put("userName", tk.getUserName());
        body.put("email", tk.getEmail());
        body.put("password", tk.getPassword());
        body.put("role", tk.getRole() != null ? tk.getRole().name() : "NHANVIEN");
        body.put("status", tk.isStatus());
        body.put("createdDate", tk.getCreatedDate() != null ? tk.getCreatedDate().toString() : null);
        body.put("maNhanVien", tk.getNhanVien() != null ? tk.getNhanVien().getMaNhanVien()
                : tk.getMaNhanVien());
        return body;
    }
}
