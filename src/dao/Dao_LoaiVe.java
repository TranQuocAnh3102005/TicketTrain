package dao;

import connect_database.DatabaseConnection;
import entity.LoaiVe;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Dao_LoaiVe {

    /**
     * Lấy connection mới từ DatabaseConnection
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
     * Lấy toàn bộ danh sách loại vé từ CSDL
     * @return Danh sách các đối tượng LoaiVe
     */
    public List<LoaiVe> getAllLoaiVe() {
        List<LoaiVe> dsLoaiVe = new ArrayList<>();
        String sql = "SELECT * FROM LoaiVe";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                LoaiVe loaiVe = new LoaiVe();
                loaiVe.setMaLoaiVe(rs.getString("maLoaiVe"));
                loaiVe.setTenLoaiVe(rs.getString("tenLoaiVe"));
                loaiVe.setMucGiamGia(rs.getBigDecimal("mucGiamGia")); // Nếu cột có trong DB
                dsLoaiVe.add(loaiVe);
            }

        } catch (SQLException e) {
            System.err.println("❌ Lỗi getAllLoaiVe: " + e.getMessage());
            e.printStackTrace();
        }

        return dsLoaiVe;
    }


    /**
     * Lấy thông tin loại vé theo mã loại vé
     * @param maLoaiVe Mã loại vé cần tìm
     * @return Đối tượng LoaiVe hoặc null nếu không tìm thấy
     */
    public LoaiVe getLoaiVeByMaLoaiVe(String maLoaiVe) {
        String sql = "SELECT * FROM LoaiVe WHERE maLoaiVe = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maLoaiVe);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    LoaiVe loaiVe = new LoaiVe();
                    loaiVe.setMaLoaiVe(rs.getString("maLoaiVe"));
                    loaiVe.setTenLoaiVe(rs.getString("tenLoaiVe"));
                    return loaiVe;
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi getLoaiVeByMaLoaiVe: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
}