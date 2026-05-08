package dao;

import api.ApiClient;
import com.fasterxml.jackson.databind.JsonNode;
import common.Role;
import dto.DangNhap;
import dto.NhanVien;
import dto.TaiKhoan;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class Dao_DangNhap {

    public Dao_DangNhap() {}

    public TaiKhoan login(DangNhap login) throws SQLException {
        if (login == null || login.getEmail() == null || login.getPassword() == null) return null;

        Map<String, String> body = new HashMap<>();
        body.put("email", login.getEmail());
        body.put("password", login.getPassword());

        JsonNode r = ApiClient.post("/api/auth/login", body);
        if (r == null || r.isMissingNode() || r.isNull()) return null;

        TaiKhoan tk = new TaiKhoan();
        tk.setUserID(r.path("userID").asInt());
        tk.setUserName(r.path("userName").asText(null));
        tk.setEmail(r.path("email").asText(null));
        tk.setPassword(r.path("password").asText(null));
        tk.setStatus(r.path("status").asBoolean(true));

        String roleStr = r.path("role").asText(null);
        if (roleStr != null) {
            try { tk.setRole(Role.valueOf(roleStr.toUpperCase())); }
            catch (Exception ignored) {}
        }

        String createdStr = r.path("createdDate").asText(null);
        if (createdStr != null && !createdStr.isBlank()) {
            try { tk.setCreatedDate(LocalDate.parse(createdStr.substring(0, 10))); }
            catch (Exception ignored) {}
        }

        JsonNode nvNode = r.path("nhanVien");
        if (!nvNode.isMissingNode() && !nvNode.isNull()) {
            NhanVien nv = mapNhanVien(nvNode);
            tk.setNhanVien(nv);
            tk.setMaNhanVien(nv.getMaNhanVien());
        } else {
            String maNV = r.path("maNhanVien").asText(null);
            tk.setMaNhanVien(maNV);
            if (maNV != null && !maNV.isBlank()) {
                JsonNode nvData = ApiClient.get("/api/nhan-vien/" + ApiClient.encode(maNV));
                if (nvData != null && !nvData.isMissingNode()) {
                    tk.setNhanVien(mapNhanVien(nvData));
                }
            }
        }

        return tk;
    }

    public TaiKhoan getUserInfo(String email) throws SQLException {
        if (email == null) return null;
        JsonNode r = ApiClient.get("/api/tai-khoan/email?email=" + ApiClient.encode(email));
        if (r == null || r.isMissingNode() || r.isNull()) return null;
        return mapTaiKhoan(r);
    }

    public boolean createUser(TaiKhoan user) throws SQLException {
        Map<String, Object> body = new HashMap<>();
        body.put("userName", user.getUserName());
        body.put("email", user.getEmail());
        body.put("password", user.getPassword());
        body.put("role", user.getRole() != null ? user.getRole().name() : "NHANVIEN");
        body.put("status", user.isStatus());
        body.put("maNhanVien", user.getMaNhanVien());
        JsonNode r = ApiClient.post("/api/tai-khoan", body);
        return r != null;
    }

    public boolean checkDuplicateEmail(String email) throws SQLException {
        JsonNode r = ApiClient.get("/api/swing/tai-khoan/check-email?email=" + ApiClient.encode(email));
        return r != null && r.asBoolean(false);
    }

    private TaiKhoan mapTaiKhoan(JsonNode r) {
        TaiKhoan tk = new TaiKhoan();
        tk.setUserID(r.path("userID").asInt());
        tk.setUserName(r.path("userName").asText(null));
        tk.setEmail(r.path("email").asText(null));
        tk.setStatus(r.path("status").asBoolean(true));
        String roleStr = r.path("role").asText(null);
        if (roleStr != null) {
            try { tk.setRole(Role.valueOf(roleStr.toUpperCase())); } catch (Exception ignored) {}
        }
        JsonNode nvNode = r.path("nhanVien");
        if (!nvNode.isMissingNode() && !nvNode.isNull()) {
            tk.setNhanVien(mapNhanVien(nvNode));
            tk.setMaNhanVien(nvNode.path("maNhanVien").asText(null));
        }
        return tk;
    }

    private NhanVien mapNhanVien(JsonNode n) {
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
}
