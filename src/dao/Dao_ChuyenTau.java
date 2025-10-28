package dao;

import connect_database.DatabaseConnection;
import entity.ChuyenTau;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Dao_ChuyenTau {
    // ❌ XÓA: private final Connection con;
    // ✅ KHÔNG lưu connection cố định

    public Dao_ChuyenTau() {
        // ❌ XÓA: con = DatabaseConnection.getInstance().getConnection();
    }
    private Connection connection;

    public Dao_ChuyenTau(Connection connection) {
        this.connection = connection;
    }

    
    /**
     * ✅ HÀM HỖ TRỢ: Lấy connection mới mỗi lần gọi
     */
    private Connection getConnection() throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        if (conn == null || conn.isClosed()) {
            DatabaseConnection.getInstance().connect();
            conn = DatabaseConnection.getInstance().getConnection();
        }
        return conn;
    }

    // ============================
    // 🔹 LẤY TẤT CẢ CHUYẾN TÀU
    // ============================
    public List<ChuyenTau> getAll() {
        List<ChuyenTau> list = new ArrayList<>();
        String sql = "SELECT maChuyenTau, maLoaiTau, tenChuyenTau, trangThai FROM ChuyenTau ORDER BY maChuyenTau";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ChuyenTau ct = new ChuyenTau(
                        rs.getString("maChuyenTau"),
                        rs.getString("maLoaiTau"),
                        rs.getString("tenChuyenTau"),
                        rs.getBoolean("trangThai")
                );
                list.add(ct);
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi lấy danh sách chuyến tàu: " + e.getMessage());
            e.printStackTrace();
        }

        return list;
    }

    // ============================
    // 🔹 LẤY CHUYẾN TÀU THEO MÃ
    // ============================
    public ChuyenTau getByMa(String maChuyenTau) {
        ChuyenTau ct = null;
        String sql = "SELECT maChuyenTau, maLoaiTau, tenChuyenTau, trangThai FROM ChuyenTau WHERE maChuyenTau = ? AND trangThai = 1";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, maChuyenTau);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ct = new ChuyenTau(
                            rs.getString("maChuyenTau"),
                            rs.getString("maLoaiTau"),
                            rs.getString("tenChuyenTau"),
                            rs.getBoolean("trangThai")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi lấy chuyến tàu theo mã: " + e.getMessage());
            e.printStackTrace();
        }

        return ct;
    }

    // ============================
    // 🔹 THÊM CHUYẾN TÀU MỚI
    // ============================
    public boolean insert(ChuyenTau ct) {
        String sql = "INSERT INTO ChuyenTau (maChuyenTau, maLoaiTau, tenChuyenTau, trangThai) VALUES (?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, ct.getMaChuyenTau());
            ps.setString(2, ct.getMaLoaiTau());
            ps.setString(3, ct.getTenChuyenTau());
            ps.setBoolean(4, ct.isTrangThai());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi thêm chuyến tàu: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    // ============================
    // 🔹 CẬP NHẬT THÔNG TIN CHUYẾN TÀU
    // ============================
    public boolean update(ChuyenTau ct) {
        String sql = "UPDATE ChuyenTau SET maLoaiTau=?, tenChuyenTau=?, trangThai=? WHERE maChuyenTau=?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, ct.getMaLoaiTau());
            ps.setString(2, ct.getTenChuyenTau());
            ps.setBoolean(3, ct.isTrangThai());
            ps.setString(4, ct.getMaChuyenTau());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi cập nhật chuyến tàu: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    // ============================
    // 🔹 XÓA CHUYẾN TÀU THEO MÃ
    // ============================
    public boolean delete(String maChuyenTau) {
        String sql = "DELETE FROM ChuyenTau WHERE maChuyenTau=?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, maChuyenTau);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi xóa chuyến tàu: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }
}