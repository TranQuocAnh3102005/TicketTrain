package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import common.Role;
import connect_database.DatabaseConnection;
import entity.DangNhap;
import entity.NhanVien;
import entity.TaiKhoan;

public class Dao_DangNhap {

    private final Connection con;

    public Dao_DangNhap() {
        con = DatabaseConnection.getInstance().getConnection();
    }

    // =========================
    // ✅ ĐĂNG NHẬP
    // =========================
    public TaiKhoan login(DangNhap login) throws SQLException {

        if (login == null || login.getEmail() == null || login.getPassword() == null) {
            return null;
        }

        String sql = """
            SELECT TOP 1
                UserID,
                UserName,
                Email,
                Password,
                Role,
                Status,
                MaNhanVien
            FROM TaiKhoan
            WHERE Email = ? AND Password = ?
        """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, login.getEmail());
            ps.setString(2, login.getPassword());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    TaiKhoan tk = new TaiKhoan();

                    tk.setUserID(rs.getInt("UserID"));
                    tk.setUserName(rs.getString("UserName"));
                    tk.setEmail(rs.getString("Email"));
                    tk.setPassword(rs.getString("Password"));

                    // ✅ STATUS (CỰC KỲ QUAN TRỌNG)
                    tk.setStatus(rs.getBoolean("Status"));

                    // ✅ ROLE (ENUM)
                    String roleStr = rs.getString("Role");
                    if (roleStr != null) {
                        try {
                            tk.setRole(Role.valueOf(roleStr.toUpperCase()));
                        } catch (IllegalArgumentException e) {
                            tk.setRole(null);
                        }
                    }

                    // ✅ MÃ NHÂN VIÊN
                    String maNV = rs.getString("MaNhanVien");
                    tk.setMaNhanVien(maNV);

                    // ✅ LOAD NHÂN VIÊN (NẾU CÓ)
                    if (maNV != null && !maNV.isBlank()) {
                        Dao_NhanVien daoNV = new Dao_NhanVien();
                        NhanVien nv = daoNV.getById(maNV);
                        tk.setNhanVien(nv);
                    }

                    // DEBUG
                    System.out.println("DEBUG LOGIN:");
                    System.out.println(" - User: " + tk.getUserName());
                    System.out.println(" - Role: " + tk.getRole());
                    System.out.println(" - Status: " + tk.isStatus());
                    System.out.println(" - MaNV: " + tk.getMaNhanVien());

                    return tk;
                }
            }
        }
        return null; // sai email hoặc mật khẩu
    }

    // =========================
    // ✅ LẤY THÔNG TIN USER
    // =========================
    public TaiKhoan getUserInfo(String email) throws SQLException {

        if (email == null) return null;

        String sql = """
            SELECT TOP 1
                UserID,
                UserName,
                Email,
                Role,
                Status,
                MaNhanVien
            FROM TaiKhoan
            WHERE Email = ?
        """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    TaiKhoan tk = new TaiKhoan();

                    tk.setUserID(rs.getInt("UserID"));
                    tk.setUserName(rs.getString("UserName"));
                    tk.setEmail(rs.getString("Email"));
                    tk.setStatus(rs.getBoolean("Status"));

                    String roleStr = rs.getString("Role");
                    if (roleStr != null) {
                        tk.setRole(Role.valueOf(roleStr.toUpperCase()));
                    }

                    String maNV = rs.getString("MaNhanVien");
                    tk.setMaNhanVien(maNV);

                    if (maNV != null && !maNV.isBlank()) {
                        Dao_NhanVien daoNV = new Dao_NhanVien();
                        tk.setNhanVien(daoNV.getById(maNV));
                    }

                    return tk;
                }
            }
        }
        return null;
    }

    // =========================
    // ✅ TẠO TÀI KHOẢN
    // =========================
    public boolean createUser(TaiKhoan user) throws SQLException {

        String sql = """
            INSERT INTO TaiKhoan
                (UserName, Email, Password, Role, Status, MaNhanVien)
            VALUES (?, ?, ?, ?, ?, ?)
        """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user.getUserName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword());
            ps.setString(4, user.getRole() != null ? user.getRole().name() : "NHANVIEN");
            ps.setBoolean(5, user.isStatus()); // true = hoạt động
            ps.setString(6, user.getMaNhanVien());

            return ps.executeUpdate() > 0;
        }
    }

    // =========================
    // ✅ KIỂM TRA TRÙNG EMAIL
    // =========================
    public boolean checkDuplicateEmail(String email) throws SQLException {

        String sql = "SELECT 1 FROM TaiKhoan WHERE Email = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
