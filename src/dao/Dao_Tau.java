package dao;

import connect_database.DatabaseConnection;
import entity.Tau;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Dao_Tau {

    // ⭐ KHÔNG dùng try-with-resources cho Connection
    private Connection getConnection() {
        return DatabaseConnection.getInstance().getConnection();
    }

    // ==========================================================
    // LẤY TẤT CẢ TÀU
    // ==========================================================
    public List<Tau> getAll() {
        List<Tau> list = new ArrayList<>();

        String sql = "SELECT MaTau, TenTau, MaLoaiTau, TrangThai FROM Tau ORDER BY MaTau";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new Tau(
                        rs.getString("MaTau"),
                        rs.getString("TenTau"),
                        rs.getString("MaLoaiTau"),
                        rs.getBoolean("TrangThai")
                ));
            }

        } catch (SQLException e) {
            System.err.println("❌ Lỗi getAll Tau: " + e.getMessage());
        } finally {
            try { if (rs != null) rs.close(); } catch (Exception ignored) {}
            try { if (ps != null) ps.close(); } catch (Exception ignored) {}
        }

        return list;
    }

    // ==========================================================
    // LẤY TÀU THEO MÃ
    // ==========================================================
    public Tau getByMa(String maTau) {
        String sql = "SELECT MaTau, TenTau, MaLoaiTau, TrangThai FROM Tau WHERE MaTau = ?";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, maTau);
            rs = ps.executeQuery();

            if (rs.next()) {
                return new Tau(
                        rs.getString("MaTau"),
                        rs.getString("TenTau"),
                        rs.getString("MaLoaiTau"),
                        rs.getBoolean("TrangThai")
                );
            }

        } catch (SQLException e) {
            System.err.println("❌ Lỗi getByMa Tau: " + e.getMessage());
        } finally {
            try { if (rs != null) rs.close(); } catch (Exception ignored) {}
            try { if (ps != null) ps.close(); } catch (Exception ignored) {}
        }

        return null;
    }

    // ==========================================================
    // THÊM TÀU
    // ==========================================================
    public boolean insert(Tau t) {
        String sql = "INSERT INTO Tau (MaTau, TenTau, MaLoaiTau, TrangThai) VALUES (?, ?, ?, ?)";

        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);

            ps.setString(1, t.getMaTau());
            ps.setString(2, t.getTenTau());
            ps.setString(3, t.getLoaiTau());
            ps.setBoolean(4, t.isTrangThai());

            int rows = ps.executeUpdate();
            ps.close();

            if (rows > 0) {
                // Gọi stored procedure tạo toa + ghế
                CallableStatement cs = conn.prepareCall("{ CALL TaoToaVaGheChoTau(?) }");
                cs.setString(1, t.getMaTau());
                cs.execute();
                cs.close();
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Lỗi insert Tau: " + e.getMessage());
        }

        return false;
    }


    // ==========================================================
    // CẬP NHẬT TÀU
    // ==========================================================
    public boolean update(Tau t) {
        String sql = "UPDATE Tau SET TenTau=?, MaLoaiTau=?, TrangThai=? WHERE MaTau=?";

        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);

            ps.setString(1, t.getTenTau());
            ps.setString(2, t.getLoaiTau());
            ps.setBoolean(3, t.isTrangThai());
            ps.setString(4, t.getMaTau());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("❌ Lỗi update Tau: " + e.getMessage());
        } finally {
            try { if (ps != null) ps.close(); } catch (Exception ignored) {}
        }

        return false;
    }

    // ==========================================================
    // XÓA TÀU
    // ==========================================================
    public boolean delete(String maTau) {
        String sql = "DELETE FROM Tau WHERE MaTau = ?";

        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, maTau);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("❌ Lỗi delete Tau: " + e.getMessage());
        } finally {
            try { if (ps != null) ps.close(); } catch (Exception ignored) {}
        }

        return false;
    }
}
