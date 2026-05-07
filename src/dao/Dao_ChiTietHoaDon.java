package dao;

import connect_database.DatabaseConnection;
import entity.ChiTietHoaDon;
import java.math.BigDecimal;
import java.sql.*;

public class Dao_ChiTietHoaDon {

    private Connection ensureOpen() throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        if (conn == null || conn.isClosed()) {
            DatabaseConnection.getInstance().connect();
            conn = DatabaseConnection.getInstance().getConnection();
        }
        return conn;
    }

    public boolean addChiTietHoaDon(ChiTietHoaDon chiTiet) {
        String sql = "INSERT INTO ChiTietHoaDon (MaHD, MaVe, GiaVeSauGiam, soluong) VALUES (?, ?, ?, ?)";
        try (Connection conn = ensureOpen();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, chiTiet.getMaHD());
            ps.setString(2, chiTiet.getMaVe());
            ps.setBigDecimal(3, chiTiet.getGiaVeSauGiam());
            ps.setInt(4, chiTiet.getSoluong());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("SQL Error in Dao_ChiTietHoaDon.addChiTietHoaDon: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}