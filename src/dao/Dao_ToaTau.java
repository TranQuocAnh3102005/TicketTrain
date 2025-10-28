package dao;

import entity.ToaTau;
import connect_database.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Dao_ToaTau {
    // ❌ XÓA: private final Connection connection;

    public Dao_ToaTau() {
        // ❌ XÓA constructor cũ
    }
    private Connection conn;
    public Dao_ToaTau(Connection conn) {
        this.conn = conn;
    }
    /**
     * ✅ Lấy connection mới
     */
    private Connection getConnection() throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        if (conn == null || conn.isClosed()) {
            DatabaseConnection.getInstance().connect();
            conn = DatabaseConnection.getInstance().getConnection();
        }
        return conn;
    }

    /**
     * Lấy danh sách toa theo mã chuyến tàu
     */
    public List<ToaTau> getToaByChuyenTau(String maChuyenTau) {
        List<ToaTau> list = new ArrayList<>();
        String sql = "SELECT MaToa, SoToa, LoaiToa, SoLuongGhe, ChuyenTau FROM Toa WHERE ChuyenTau = ? ORDER BY SoToa ASC";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, maChuyenTau);
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ToaTau toa = new ToaTau();
                    toa.setMaToa(rs.getString("MaToa"));
                    toa.setSoToa(rs.getInt("SoToa"));
                    toa.setLoaiToa(rs.getString("LoaiToa"));
                    toa.setSoLuongGhe(rs.getInt("SoLuongGhe"));
                    toa.setChuyenTau(rs.getString("ChuyenTau"));
                    list.add(toa);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi lấy danh sách toa theo chuyến tàu: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Lấy tổng số ghế theo mã chuyến tàu
     */
    public int getTotalSeatsByChuyenTau(String maChuyenTau) {
        int total = 0;
        String sql = "SELECT SUM(SoLuongGhe) AS Total FROM Toa WHERE ChuyenTau = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, maChuyenTau);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    total = rs.getInt("Total");
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi tính tổng ghế theo chuyến tàu: " + e.getMessage());
            e.printStackTrace();
        }
        return total;
    }

    /**
     * Thêm toa mới
     */
    public boolean insertToa(ToaTau toa) {
        String sql = "INSERT INTO Toa (MaToa, SoToa, LoaiToa, SoLuongGhe, ChuyenTau) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, toa.getMaToa());
            ps.setInt(2, toa.getSoToa());
            ps.setString(3, toa.getLoaiToa());
            ps.setInt(4, toa.getSoLuongGhe());
            ps.setString(5, toa.getChuyenTau());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi thêm toa: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Cập nhật toa
     */
    public boolean updateToa(ToaTau toa) {
        String sql = "UPDATE Toa SET SoToa=?, LoaiToa=?, SoLuongGhe=?, ChuyenTau=? WHERE MaToa=?";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, toa.getSoToa());
            ps.setString(2, toa.getLoaiToa());
            ps.setInt(3, toa.getSoLuongGhe());
            ps.setString(4, toa.getChuyenTau());
            ps.setString(5, toa.getMaToa());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi cập nhật toa: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Xóa toa theo mã
     */
    public boolean deleteToa(String maToa) {
        String sql = "DELETE FROM Toa WHERE MaToa = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, maToa);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi xóa toa: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
}