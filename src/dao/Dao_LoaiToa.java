package dao;

import connect_database.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Dao_LoaiToa {
    // ❌ XÓA: private Connection connection;
    // ❌ XÓA: Constructor nhận connection

    public Dao_LoaiToa() {
        // ✅ Constructor rỗng
    }
    private Connection connection;

    public Dao_LoaiToa(Connection connection) {
        this.connection = connection;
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
     * Lấy tên loại toa theo mã
     */
    public String getTenLoaiToaByMa(String maLoaiToa) {
        String ten = null;
        String sql = "SELECT TenLoaiToa FROM LoaiToa WHERE MaLoaiToa = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, maLoaiToa);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ten = rs.getString("TenLoaiToa");
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi lấy tên loại toa: " + e.getMessage());
            e.printStackTrace();
        }
        return ten;
    }
    
    public List<String> getAllMaLoaiToa() {
        List<String> list = new ArrayList();
        String sql = "SELECT MaLoaiToa FROM LoaiToa";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(rs.getString("MaLoaiToa"));
            }

        } catch (SQLException e) {
            System.err.println("❌ Lỗi getAllMaLoaiToa: " + e.getMessage());
            e.printStackTrace();
        }

        return list;
    }

}