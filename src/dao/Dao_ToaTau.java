package dao;

import entity.ToaTau;
import connect_database.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Dao_ToaTau {
    private Connection conn;

    public Dao_ToaTau() {}

    public Dao_ToaTau(Connection conn) {
        this.conn = conn;
    }

    // ✅ Ưu tiên dùng connection truyền vào, nếu null thì tự lấy
    private Connection getConnection() throws SQLException {
        if (conn != null && !conn.isClosed()) {
            return conn;
        }

        conn = DatabaseConnection.getInstance().getConnection();
        if (conn == null || conn.isClosed()) {
            DatabaseConnection.getInstance().connect();
            conn = DatabaseConnection.getInstance().getConnection();
        }
        return conn;
    }

    // ============================
    // ✅ LẤY TOA THEO MÃ TÀU
    // ============================
    public List<ToaTau> getToaByMaTau(String maTau) {
        List<ToaTau> list = new ArrayList<>();
        String sql = """
            SELECT MaToa, SoToa, LoaiToa, SoLuongGhe, maTau 
            FROM Toa 
            WHERE maTau = ? 
            ORDER BY SoToa ASC
        """;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maTau);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ToaTau toa = new ToaTau();
                    toa.setMaToa(rs.getString("MaToa"));
                    toa.setSoToa(rs.getInt("SoToa"));
                    toa.setLoaiToa(rs.getString("LoaiToa"));
                    toa.setSoLuongGhe(rs.getInt("SoLuongGhe"));
                    toa.setMaTau(rs.getString("maTau"));
                    list.add(toa);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi getToaByMaTau: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    // Giữ hàm cũ cho tương thích, thực chất vẫn lấy theo maTau
    /** @deprecated: dùng getToaByMaTau thay thế */
    public List<ToaTau> getToaByChuyenTau(String maChuyenTau) {
        return getToaByMaTau(maChuyenTau);
    }

    // ============================
    // ✅ TỔNG SỐ GHẾ THEO MÃ TÀU
    // ============================
    public int getTotalSeatsByMaTau(String maTau) {
        int total = 0;
        String sql = """
            SELECT SUM(SoLuongGhe) AS Total 
            FROM Toa 
            WHERE maTau = ?
        """;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maTau);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    total = rs.getInt("Total");
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi getTotalSeatsByMaTau: " + e.getMessage());
            e.printStackTrace();
        }
        return total;
    }

    /** @deprecated: dùng getTotalSeatsByMaTau thay thế */
    public int getTotalSeatsByChuyenTau(String maChuyenTau) {
        return getTotalSeatsByMaTau(maChuyenTau);
    }

    // ============================
    // CRUD TOA
    // ============================
    public boolean insertToa(ToaTau toa) {
        String sql = "INSERT INTO Toa (MaToa, SoToa, LoaiToa, SoLuongGhe, maTau) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, toa.getMaToa());
            ps.setInt(2, toa.getSoToa());
            ps.setString(3, toa.getLoaiToa());
            ps.setInt(4, toa.getSoLuongGhe());
            ps.setString(5, toa.getMaTau());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi insertToa: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateToa(ToaTau toa) {
        String sql = "UPDATE Toa SET SoToa=?, LoaiToa=?, SoLuongGhe=?, maTau=? WHERE MaToa=?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, toa.getSoToa());
            ps.setString(2, toa.getLoaiToa());
            ps.setInt(3, toa.getSoLuongGhe());
            ps.setString(4, toa.getMaTau());
            ps.setString(5, toa.getMaToa());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi updateToa: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteToa(String maToa) {
        String sql = "DELETE FROM Toa WHERE MaToa = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maToa);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi deleteToa: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

 // ============================
 // ✅ LẤY TẤT CẢ TOA (KHÔNG LỌC)
 // ============================
 public List<ToaTau> getAllToa() {
     List<ToaTau> list = new ArrayList<>();

     String sql = """
         SELECT MaToa, SoToa, LoaiToa, SoLuongGhe, maTau
         FROM Toa
         ORDER BY maTau ASC, SoToa ASC
     """;

     try (Connection conn = getConnection();
          PreparedStatement ps = conn.prepareStatement(sql);
          ResultSet rs = ps.executeQuery()) {

         while (rs.next()) {
             ToaTau toa = new ToaTau();
             toa.setMaToa(rs.getString("MaToa"));
             toa.setSoToa(rs.getInt("SoToa"));
             toa.setLoaiToa(rs.getString("LoaiToa"));
             toa.setSoLuongGhe(rs.getInt("SoLuongGhe"));
             toa.setMaTau(rs.getString("maTau"));
             list.add(toa);
         }

     } catch (SQLException e) {
         System.err.println("❌ Lỗi getAllToa: " + e.getMessage());
         e.printStackTrace();
     }

     return list;
 }

    public ToaTau getByMa(String maToa) {
        String sql = "SELECT * FROM Toa WHERE MaToa = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maToa);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new ToaTau(
                        rs.getString("MaToa"),
                        rs.getInt("SoToa"),
                        rs.getString("LoaiToa"),
                        rs.getInt("SoLuongGhe"),
                        rs.getString("maTau")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi getByMa: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
}
