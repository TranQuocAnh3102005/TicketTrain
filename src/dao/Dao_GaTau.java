package dao;

import connect_database.DatabaseConnection;
import entity.GaTau;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JOptionPane;

public class Dao_GaTau {
	
	public GaTau getByMa(String maGa) {
	    GaTau ga = null;
	    String sql = "SELECT MaGa, TenGa, DiaChi, TrangThaiGa FROM Ga WHERE MaGa = ?";

	    try (Connection conn = DatabaseConnection.getInstance().getConnection();
	         PreparedStatement ps = conn.prepareStatement(sql)) {

	        ps.setString(1, maGa);
	        try (ResultSet rs = ps.executeQuery()) {
	            if (rs.next()) {
	                ga = new GaTau(
	                    rs.getString("MaGa"),
	                    rs.getString("TenGa"),
	                    rs.getString("DiaChi"),
	                    rs.getBoolean("TrangThaiGa")
	                );
	            }
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return ga;
	}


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

    public boolean isGaHoatDong(String maGa) {
        String sql = "SELECT trangThaiGa FROM Ga WHERE MaGa = ?";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, maGa);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBoolean("trangThaiGa");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        // Nếu không tìm thấy hoặc lỗi, coi như không hoạt động
        return false;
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
    
    // ====================== THÊM MỚI ======================
    public boolean insert(GaTau ga) {
        String sql = "INSERT INTO Ga (MaGa, TenGa, DiaChi, TrangThaiGa) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, ga.getMaGa());
            ps.setString(2, ga.getTenGa());
            ps.setString(3, ga.getDiaChi());
            ps.setBoolean(4, ga.isTrangThaiGa());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // ====================== CẬP NHẬT ======================
    public boolean update(GaTau ga) {
        String sql = "UPDATE Ga SET TenGa = ?, DiaChi = ?, TrangThaiGa = ? WHERE MaGa = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, ga.getTenGa());
            ps.setString(2, ga.getDiaChi());
            ps.setBoolean(3, ga.isTrangThaiGa());
            ps.setString(4, ga.getMaGa());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(String maGa) {
        // Kiểm tra ràng buộc FK trước
        String checkSql = "SELECT COUNT(*) FROM ChuyenTau WHERE gaDi = ? OR gaDen = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement checkPs = conn.prepareStatement(checkSql)) {

            checkPs.setString(1, maGa);
            checkPs.setString(2, maGa);
            ResultSet rs = checkPs.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                JOptionPane.showMessageDialog(null,
                        "Không thể xóa ga này vì đang được sử dụng trong bảng Chuyến Tàu!",
                        "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Nếu không bị ràng buộc, tiến hành xóa
        String sql = "DELETE FROM Ga WHERE MaGa = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maGa);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }


}