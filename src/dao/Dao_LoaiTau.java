package dao;
import connect_database.DatabaseConnection;
import entity.LoaiTau;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Dao_LoaiTau {
    // Lấy connection an toàn
    private Connection getConnection() throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        if (conn == null || conn.isClosed()) {
            DatabaseConnection.getInstance().connect();
            conn = DatabaseConnection.getInstance().getConnection();
        }
        return conn;
    }
    
    /** 🔹 Lấy tất cả loại tàu */
    public List<LoaiTau> getAll() {
        List<LoaiTau> list = new ArrayList<>();
        String sql = "SELECT MaLoaiTau, TenLoaiTau FROM LoaiTau ORDER BY MaLoaiTau";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new LoaiTau(
                        rs.getString("MaLoaiTau"),
                        rs.getString("TenLoaiTau")
                ));
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi Dao_LoaiTau.getAll: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }
    
    /** 🔹 Lấy loại tàu theo mã */
    public LoaiTau getByMa(String maLoaiTau) {
        String sql = "SELECT MaLoaiTau, TenLoaiTau FROM LoaiTau WHERE MaLoaiTau = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maLoaiTau);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new LoaiTau(
                            rs.getString("MaLoaiTau"),
                            rs.getString("TenLoaiTau")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi Dao_LoaiTau.getByMa: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    /** 🔹 Thêm loại tàu mới (Overload 1 - Entity) */
    public boolean insert(LoaiTau lt) {
        String sql = "INSERT INTO LoaiTau (MaLoaiTau, TenLoaiTau) VALUES (?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, lt.getMaLoaiTau());
            ps.setString(2, lt.getTenLoaiTau());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi Dao_LoaiTau.insert: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    /** 🔹 Thêm loại tàu mới (Overload 2 - Tham số riêng) */
    public boolean insert(String maLoaiTau, String tenLoaiTau) {
        return insert(new LoaiTau(maLoaiTau, tenLoaiTau));
    }
    
    /** 🔹 Cập nhật loại tàu */
    public boolean update(LoaiTau lt) {
        String sql = "UPDATE LoaiTau SET TenLoaiTau = ? WHERE MaLoaiTau = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, lt.getTenLoaiTau());
            ps.setString(2, lt.getMaLoaiTau());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi Dao_LoaiTau.update: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    /** 🔹 Xóa loại tàu */
    public boolean delete(String maLoaiTau) {
        String sql = "DELETE FROM LoaiTau WHERE MaLoaiTau = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maLoaiTau);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi Dao_LoaiTau.delete: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
}