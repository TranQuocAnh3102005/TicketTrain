package dao;

import connect_database.DatabaseConnection;
import entity.ChoNgoi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Dao_ChoNgoi {
    // ❌ XÓA: private Connection connection;
    // ❌ XÓA: Constructor nhận connection

    public Dao_ChoNgoi() {
        // ✅ Constructor rỗng
    }
    private Connection conn;

    public Dao_ChoNgoi(Connection conn) {
        this.conn = conn;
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

    public ChoNgoi getByMaCho(String maCho) {
        String sql = """
            SELECT MaChoNgoi, Tang, Khoang, Toa, SoGhe,
                   MaLoaiToa, TrangThaiCho, GiaChoNgoi
            FROM ChoNgoi
            WHERE MaChoNgoi = ?
            """;

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maCho);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new ChoNgoi(
                    rs.getString("MaChoNgoi"),
                    rs.getInt("Tang"),
                    rs.getInt("Khoang"),
                    rs.getString("Toa"),
                    rs.getInt("SoGhe"),
                    rs.getString("MaLoaiToa"),   // ✔ thay LoaiChoNgoi → MaLoaiToa
                    rs.getString("TrangThaiCho"),  // ✔ đúng DB
                    rs.getDouble("GiaChoNgoi")         // ✔ đúng DB
                );
            }

        } catch (Exception e) {
            System.err.println("Lỗi getByMaCho: " + e.getMessage());
        }
        return null;
    }


    
    public String getTrangThaiCho(String maChoNgoi) {
        String sql = "SELECT TrangThaiCho FROM ChoNgoi WHERE MaChoNgoi = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maChoNgoi);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("TrangThaiCho");
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi lấy trạng thái chỗ ngồi: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    public List<ChoNgoi> getChoNgoiByToa(String maToa) {
        List<ChoNgoi> list = new ArrayList<>();
        String sql = "SELECT * FROM ChoNgoi WHERE Toa = ? ORDER BY Khoang, SoGhe ASC";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maToa);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ChoNgoi cn = new ChoNgoi();
                    cn.setMaChoNgoi(rs.getString("MaChoNgoi"));
                    cn.setTang(rs.getInt("Tang"));
                    cn.setKhoang(rs.getInt("Khoang"));
                    cn.setToa(rs.getString("Toa"));
                    cn.setSoGhe(rs.getInt("SoGhe"));
                    cn.setLoaiChoNgoi(rs.getString("MaLoaiToa"));
                    cn.setTrangThaiCho(rs.getString("TrangThaiCho"));
                    cn.setGiaChoNgoi(rs.getDouble("GiaChoNgoi"));
                    list.add(cn);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi lấy danh sách chỗ ngồi: " + e.getMessage());
        }
        return list;
    }

    
    public boolean updateTrangThaiCho(String maChoNgoi, String trangThai) {
        String sql = "UPDATE ChoNgoi SET TrangThaiCho = ? WHERE MaChoNgoi = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trangThai);
            ps.setString(2, maChoNgoi);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi cập nhật trạng thái chỗ ngồi: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * ✅ Lấy giá chỗ ngồi theo mã chỗ ngồi
     * @param maChoNgoi mã chỗ ngồi cần tra cứu
     * @return giá của chỗ ngồi (double) hoặc -1 nếu lỗi hoặc không tìm thấy
     */
    public double getGiaChoNgoiByMa(String maChoNgoi) {
        String sql = "SELECT Gia AS GiaChoNgoi FROM ChoNgoi WHERE MaChoNgoi = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maChoNgoi);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("GiaChoNgoi");
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi lấy giá chỗ ngồi: " + e.getMessage());
            e.printStackTrace();
        }
        return -1;
    }

    
    public double layGiaChoTheoMa(String maChoNgoi) {
        String sql = "SELECT GiaChoNgoi FROM ChoNgoi WHERE MaChoNgoi = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maChoNgoi);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double gia = rs.getDouble("GiaChoNgoi");
                    System.out.println("✅ Giá ghế " + maChoNgoi + ": " + gia);
                    return gia;
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi truy vấn giá ghế " + maChoNgoi + ": " + e.getMessage());
        }
        return -1;
    }
    /**
     * ✅ Cập nhật trạng thái chỗ ngồi sau khi đổi vé
     * @param maChoNgoi  mã chỗ cần đổi
     * @param trangThai  trạng thái mới ("Đã bán", "Trống", ...)
     */
    public boolean capNhatTrangThaiChoSauDoiVe(String maChoNgoi, String trangThai) {
        // ✅ Chuyển đổi thống nhất với CSDL
        if ("Trống".equalsIgnoreCase(trangThai)) trangThai = "Ghế trống";
        if ("Da ban".equalsIgnoreCase(trangThai) || "Đã bán".equalsIgnoreCase(trangThai)) trangThai = "Đã bán";

        String sql = "UPDATE ChoNgoi SET TrangThaiCho = ? WHERE MaChoNgoi = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trangThai);
            ps.setString(2, maChoNgoi);
            int result = ps.executeUpdate();
            if (result > 0) {
                System.out.println("✅ Đã cập nhật trạng thái ghế " + maChoNgoi + " → " + trangThai);
                return true;
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi cập nhật trạng thái ghế sau đổi vé: " + e.getMessage());
        }
        return false;
    }
    
    public ChoNgoi getByMa(String maChoNgoi) {
        String sql = "SELECT * FROM ChoNgoi WHERE MaChoNgoi = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maChoNgoi);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ChoNgoi cn = new ChoNgoi();
                    cn.setMaChoNgoi(rs.getString("MaChoNgoi"));
                    cn.setTang(rs.getInt("Tang"));
                    cn.setKhoang(rs.getInt("Khoang"));
                    cn.setToa(rs.getString("Toa"));
                    cn.setSoGhe(rs.getInt("SoGhe"));
                    cn.setLoaiChoNgoi(rs.getString("LoaiChoNgoi"));
                    cn.setTrangThaiCho(rs.getString("TrangThaiCho"));
                    cn.setGiaChoNgoi(rs.getDouble("GiaChoNgoi"));
                    return cn;
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi Dao_ChoNgoi.getByMa: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }



    
    
    /**
     * Lấy danh sách chỗ ngồi theo mã toa
     */
    public List<ChoNgoi> getByToa(String maToa) {
        List<ChoNgoi> list = new ArrayList<>();
        String sql = "SELECT * FROM ChoNgoi WHERE Toa = ? ORDER BY Khoang, SoGhe ASC";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maToa);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ChoNgoi cn = new ChoNgoi();
                    cn.setMaChoNgoi(rs.getString("MaChoNgoi"));
                    cn.setTang(rs.getInt("Tang"));
                    cn.setKhoang(rs.getInt("Khoang"));
                    cn.setToa(rs.getString("Toa"));
                    cn.setSoGhe(rs.getInt("SoGhe"));
                    cn.setLoaiChoNgoi(rs.getString("MaLoaiToa"));
                    cn.setTrangThaiCho(rs.getString("TrangThaiCho")); // ✅ THÊM
                    cn.setGiaChoNgoi(rs.getDouble("GiaChoNgoi")); // ✅ THÊM GIÁ

                    list.add(cn);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi lấy danh sách chỗ ngồi: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }
}