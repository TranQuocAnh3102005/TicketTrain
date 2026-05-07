package dao;

import entity.ChuyenTau;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import connect_database.DatabaseConnection;

public class Dao_ChuyenTau {

    private Connection getCon() {
        return DatabaseConnection.getInstance().getConnection();
    }

    // ✅ Lấy toàn bộ danh sách chuyến tàu
    public List<ChuyenTau> getAll() {
        List<ChuyenTau> ds = new ArrayList<>();
        String sql = "SELECT * FROM ChuyenTau";

        try (Statement st = getCon().createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                ChuyenTau ct = new ChuyenTau(
                        rs.getString("maChuyenTau"),
                        rs.getString("gaDi"),
                        rs.getString("gaDen"),
                        rs.getBoolean("trangThai")
                );
                ds.add(ct);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ds;
    }
    
    public List<ChuyenTau> getTop30() {
        List<ChuyenTau> ds = new ArrayList<>();

        String sql = """
            SELECT TOP 30 *
            FROM ChuyenTau
            ORDER BY maChuyenTau
        """;

        try (Statement st = getCon().createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                ChuyenTau ct = new ChuyenTau(
                        rs.getString("maChuyenTau"),
                        rs.getString("gaDi"),
                        rs.getString("gaDen"),
                        rs.getBoolean("trangThai")
                );
                ds.add(ct);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ds;
    }


    // ✅ Lấy danh sách tất cả mã tàu từ bảng Tau
    public List<String> getAllMaTau() {
        List<String> ds = new ArrayList<>();
        String sql = "SELECT maTau FROM Tau WHERE trangThai = 1";

        try (Statement st = getCon().createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                ds.add(rs.getString("maTau"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return ds;
    }

    public boolean exists(String maChuyenTau) {
        String sql = "SELECT 1 FROM ChuyenTau WHERE maChuyenTau = ?";

        try (PreparedStatement ps = getCon().prepareStatement(sql)) {
            ps.setString(1, maChuyenTau);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // ✅ Tự sinh mã chuyến tàu
    public String generateMaChuyenTau() {
        String sql = "SELECT maChuyenTau FROM ChuyenTau WHERE maChuyenTau LIKE 'CT%' ORDER BY maChuyenTau DESC";

        try (PreparedStatement ps = getCon().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                String lastCode = rs.getString(1);
                int number = Integer.parseInt(lastCode.substring(2));
                number++;
                return "CT" + String.format("%03d", number);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return "CT001";
    }

    // ✅ Lấy 1 chuyến tàu theo mã - ĐÃ XÓA maTau
    public ChuyenTau getByMa(String maChuyenTau) {
        String sql = "SELECT * FROM ChuyenTau WHERE maChuyenTau = ?";

        try (PreparedStatement ps = getCon().prepareStatement(sql)) {
            ps.setString(1, maChuyenTau);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new ChuyenTau(
                            rs.getString("maChuyenTau"),
                            rs.getString("gaDi"),
                            rs.getString("gaDen"),
                            rs.getBoolean("trangThai")
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // ✅ Thêm chuyến tàu - KHÔNG CÓ maTau
    public boolean insert(ChuyenTau ct) {
        String maMoi = generateMaChuyenTau();
        ct.setMaChuyenTau(maMoi);

        String sql = "INSERT INTO ChuyenTau (maChuyenTau, gaDi, gaDen, trangThai) VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = getCon().prepareStatement(sql)) {
            ps.setString(1, ct.getMaChuyenTau());
            ps.setString(2, ct.getGaDi());
            ps.setString(3, ct.getGaDen());
            ps.setBoolean(4, ct.isTrangThai());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // ✅ Cập nhật chuyến tàu - KHÔNG CÓ maTau
    public boolean update(ChuyenTau ct) {
        String sql = "UPDATE ChuyenTau SET gaDi=?, gaDen=?, trangThai=? WHERE maChuyenTau=?";

        try (PreparedStatement ps = getCon().prepareStatement(sql)) {
            ps.setString(1, ct.getGaDi());
            ps.setString(2, ct.getGaDen());
            ps.setBoolean(3, ct.isTrangThai());
            ps.setString(4, ct.getMaChuyenTau());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // ✅ Xóa chuyến tàu
    public boolean delete(String maChuyenTau) {
        String sql = "DELETE FROM ChuyenTau WHERE maChuyenTau=?";

        try (PreparedStatement ps = getCon().prepareStatement(sql)) {
            ps.setString(1, maChuyenTau);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
}