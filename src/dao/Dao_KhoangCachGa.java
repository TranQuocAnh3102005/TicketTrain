package dao;

import connect_database.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Dao_KhoangCachGa {
    // ❌ XÓA: private Connection connection;
    // ❌ XÓA: Constructor nhận connection

    public Dao_KhoangCachGa() {
        // ✅ Constructor rỗng
    }
    private Connection connection;

    public Dao_KhoangCachGa(Connection connection) {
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
     * Lấy khoảng cách giữa 2 ga
     */
    public double getKhoangCach(String maGaDi, String maGaDen) {
        double kc = 0;
        String sql = "SELECT KhoangCach FROM KhoangCachGa WHERE maGaDi = ? AND maGaDen = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, maGaDi);
            ps.setString(2, maGaDen);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    kc = rs.getDouble("KhoangCach");
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi lấy khoảng cách ga: " + e.getMessage());
            e.printStackTrace();
        }
        return kc;
    }
}