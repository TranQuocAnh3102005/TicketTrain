package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import connect_database.DatabaseConnection;
import entity.ChiTietTuyenDuong;

public class Dao_ChiTietTuyenDuong {

    // đảm bảo kết nối luôn mở
    private Connection ensureOpen() throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        if (conn == null || conn.isClosed()) {
            DatabaseConnection.getInstance().connect();
            conn = DatabaseConnection.getInstance().getConnection();
        }
        return conn;
    }

    /**
     * ✅ FIX: Tìm mã tuyến chỉ cần "có cả 2 ga" (không phân biệt chiều, không cần thuTu <)
     * -> Giải quyết: đi ngược chiều + đi từ ga giữa tới ga giữa vẫn tìm được tuyến.
     */
    public String findTuyen(String gaA, String gaB) {
        String sql = """
            SELECT TOP 1 maTuyen
            FROM ChiTietTuyenDuong
            WHERE maGa IN (?, ?)
            GROUP BY maTuyen
            HAVING COUNT(DISTINCT maGa) = 2
        """;

        try (Connection con = ensureOpen();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, gaA);
            ps.setString(2, gaB);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("maTuyen");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Lấy thứ tự của 1 ga trong tuyến
     */
    public int getThuTu(String maTuyen, String maGa) {
        String sql = "SELECT thuTu FROM ChiTietTuyenDuong WHERE maTuyen=? AND maGa=?";

        try (Connection con = ensureOpen();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, maTuyen);
            ps.setString(2, maGa);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("thuTu");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return -1;
    }

    /**
     * ✅ FIX: Lấy danh sách ga trong khoảng thứ tự, có hỗ trợ đảo chiều hiển thị
     * @param desc = true nếu đi ngược chiều (thuTu giảm dần)
     */
    public List<ChiTietTuyenDuong> getListGa(String maTuyen, int tu, int den, boolean desc) {
        List<ChiTietTuyenDuong> list = new ArrayList<>();

        String sql = """
            SELECT maTuyen, thuTu, maGa
            FROM ChiTietTuyenDuong
            WHERE maTuyen=? AND thuTu BETWEEN ? AND ?
            ORDER BY thuTu
        """;
        if (desc) {
            sql = sql.replace("ORDER BY thuTu", "ORDER BY thuTu DESC");
        } else {
            sql = sql.replace("ORDER BY thuTu", "ORDER BY thuTu ASC");
        }

        try (Connection con = ensureOpen();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, maTuyen);
            ps.setInt(2, tu);
            ps.setInt(3, den);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new ChiTietTuyenDuong(
                            rs.getString("maTuyen"),
                            rs.getInt("thuTu"),
                            rs.getString("maGa")
                    ));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    /**
     * Giữ lại hàm cũ để không vỡ code cũ (mặc định ASC)
     */
    public List<ChiTietTuyenDuong> getListGa(String maTuyen, int tu, int den) {
        return getListGa(maTuyen, tu, den, false);
    }
}
