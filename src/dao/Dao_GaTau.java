package dao;

import connect_database.DatabaseConnection;
import entity.GaTau;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Dao_GaTau {

    public String getTenGaByMa(String maGa) {
        String ten = null;
        String sql = "SELECT TenGa FROM Ga WHERE MaGa = ?"; // SỬA: Ga, KHÔNG PHẢI GaTau hay Ga_Tau

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maGa);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ten = rs.getString("TenGa");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return ten;
    }

    public String getMaGaTheoTen(String tenGa) {
        String sql = "SELECT MaGa FROM Ga WHERE TenGa = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenGa);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("MaGa");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null; // Không tìm thấy
    }

    
    public List<GaTau> getAll() {
        List<GaTau> list = new ArrayList<>();
        String sql = "SELECT MaGa, TenGa, DiaChi, trangThaiGa FROM Ga ORDER BY MaGa";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                GaTau ga = new GaTau(
                    rs.getString("MaGa"),
                    rs.getString("TenGa"),
                    rs.getString("DiaChi"),
                    rs.getBoolean("trangThaiGa")
                );
                list.add(ga);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
    // PHƯƠNG THỨC KHÁC: getMaGaByTenGa
    public String getMaGaByTenGa(String tenGa) {
        String ma = null;
        String sql = "SELECT MaGa FROM Ga WHERE TenGa = ?";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tenGa);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ma = rs.getString("MaGa");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return ma;
    }

    
    // PHƯƠNG THỨC KHÁC: getTenGaList
    public List<String> getTenGaList() {
        List<String> list = new ArrayList<>();
        String sql = "SELECT TenGa FROM Ga WHERE trangThaiGa = 1 ORDER BY TenGa";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(rs.getString("TenGa"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}