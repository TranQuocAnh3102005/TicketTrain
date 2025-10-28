package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import common.LoaiTau;
import common.LoaiToa;
import connect_database.DatabaseConnection;
import entity.LichTrinh;

public class Dao_LichTrinh {
	private Dao_GaTau gaDAO = new Dao_GaTau();

	private Connection connection;

	public Dao_LichTrinh(Connection connection) {
	    this.connection = connection;
	}

    public Dao_LichTrinh() {
        // Không giữ kết nối cố định
    }

    // Lấy connection mỗi lần dùng
    private Connection getConnection() throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        if (conn == null || conn.isClosed()) {
            DatabaseConnection.getInstance().connect();
            conn = DatabaseConnection.getInstance().getConnection();
        }
        return conn;
    }
    // lấy hiển thị lịch trình gần nhất của hào
    public List<LichTrinh> getAllLichTrinh() {
        List<LichTrinh> list = new ArrayList<>();
        try {
            String sql = "SELECT * FROM LichTrinh";
            Connection con = DatabaseConnection.getInstance().getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                LichTrinh lt = new LichTrinh();
                lt.setMaLichTrinh(rs.getString("MaLichTrinh"));
                lt.setMaChuyenTau(rs.getString("MaChuyenTau"));
                lt.setGaDi(rs.getString("GaDi"));
                lt.setGaDen(rs.getString("GaDen"));
                lt.setThoiGianKhoiHanh(rs.getTimestamp("ThoiGianKhoiHanh").toLocalDateTime());
                lt.setThoiGianDuKienDen(rs.getTimestamp("ThoiGianDuKienDen").toLocalDateTime());

                // ✅ BỔ SUNG DÒNG NÀY
                lt.setTrangThai(rs.getBoolean("TrangThai"));

                list.add(lt);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }


    // ============================
    // 🔹 LẤY TẤT CẢ LỊCH TRÌNH
    // ============================
    public List<LichTrinh> getAll() {
        List<LichTrinh> list = new ArrayList<>();
        String sql = "SELECT * FROM LichTrinh";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                LichTrinh lt = new LichTrinh(
                        rs.getString("MaLichTrinh"),
                        rs.getString("maChuyenTau"),   // ✅ đúng chữ thường
                        rs.getString("gaDi"),
                        rs.getString("gaDen"),
                        rs.getTimestamp("ThoiGianKhoiHanh").toLocalDateTime(),
                        rs.getTimestamp("ThoiGianDuKienDen").toLocalDateTime(),
                        rs.getBoolean("TrangThai")
                );
                list.add(lt);
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi getAll: " + e.getMessage());
            e.printStackTrace();
        }

        return list;
    }
    
    public List<LichTrinh> getLichTrinhTheoGa(String tenGaDi, String tenGaDen) {
        String maGaDi = gaDAO.getMaGaTheoTen(tenGaDi);
        String maGaDen = gaDAO.getMaGaTheoTen(tenGaDen);

        String sql = """
            SELECT * FROM LichTrinh
            WHERE gaDi = ? AND gaDen = ? AND TrangThai = 1
            ORDER BY ThoiGianKhoiHanh ASC
        """;

        List<LichTrinh> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getInstance().getConnection(); // ✅ sửa chỗ này
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maGaDi);
            ps.setString(2, maGaDen);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultToLichTrinh(rs)); // ✅ sẽ tạo hàm mapResultToLichTrinh ở dưới
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    
    /**
     * ✅ Lấy danh sách các chuyến tàu cùng ngày và cùng tuyến (Ga đi / Ga đến)
     * @param maLichTrinh hiện tại
     * @return List<LichTrinh> khác nhưng cùng ngày
     */
    public List<LichTrinh> getLichTrinhCungNgayCungTuyen(String maLichTrinh) {
        List<LichTrinh> list = new ArrayList<>();
        String sql = """
            SELECT lt2.*
            FROM LichTrinh lt1
            JOIN LichTrinh lt2 
                ON lt1.GaDi = lt2.GaDi AND lt1.GaDen = lt2.GaDen
            WHERE lt1.MaLichTrinh = ?
              AND CAST(lt2.ThoiGianKhoiHanh AS DATE) = CAST(lt1.ThoiGianKhoiHanh AS DATE)
            ORDER BY lt2.ThoiGianKhoiHanh
        """;

        try {
            Connection c = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, maLichTrinh);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        list.add(new LichTrinh(
                            rs.getString("MaLichTrinh"),
                            rs.getString("MaChuyenTau"),
                            rs.getString("GaDi"),
                            rs.getString("GaDen"),
                            rs.getTimestamp("ThoiGianKhoiHanh").toLocalDateTime(),
                            rs.getTimestamp("ThoiGianDuKienDen").toLocalDateTime(),
                            rs.getBoolean("TrangThai")
                        ));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi Dao_LichTrinh.getLichTrinhCungNgayCungTuyen: " + e.getMessage());
        }
        return list;
    }

    
    private LichTrinh mapResultToLichTrinh(ResultSet rs) throws SQLException {
        LichTrinh lt = new LichTrinh();
        lt.setMaLichTrinh(rs.getString("MaLichTrinh"));
        lt.setMaChuyenTau(rs.getString("maChuyenTau"));
        lt.setGaDi(rs.getString("gaDi"));
        lt.setGaDen(rs.getString("gaDen"));
        lt.setThoiGianKhoiHanh(rs.getTimestamp("ThoiGianKhoiHanh").toLocalDateTime());
        lt.setThoiGianDuKienDen(rs.getTimestamp("ThoiGianDuKienDen").toLocalDateTime());
        lt.setTrangThai(rs.getBoolean("TrangThai"));
        return lt;
    }




    // ============================
    // 🔹 LẤY LỊCH TRÌNH THEO MÃ
    // ============================
    public LichTrinh getById(String maLichTrinh) {
        String sql = "SELECT * FROM LichTrinh WHERE MaLichTrinh = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maLichTrinh);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                	return new LichTrinh(
                		    rs.getString("MaLichTrinh"),
                		    rs.getString("maChuyenTau"),
                		    rs.getString("gaDi"),
                		    rs.getString("gaDen"),
                		    rs.getTimestamp("ThoiGianKhoiHanh").toLocalDateTime(),
                		    rs.getTimestamp("ThoiGianDuKienDen").toLocalDateTime(),
                		    rs.getBoolean("TrangThai")
                		);

                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi getById: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    // ============================
    // 🔹 THÊM MỚI LỊCH TRÌNH
    // ============================
    public boolean insert(LichTrinh lt) {
        String sql = "INSERT INTO LichTrinh (MaLichTrinh, maChuyenTau, gaDi, gaDen, ThoiGianKhoiHanh, ThoiGianDuKienDen, TrangThai) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, lt.getMaLichTrinh());
            ps.setString(2, lt.getMaChuyenTau());
            ps.setString(3, lt.getGaDi());
            ps.setString(4, lt.getGaDen());
            ps.setTimestamp(5, Timestamp.valueOf(lt.getThoiGianKhoiHanh()));
            ps.setTimestamp(6, Timestamp.valueOf(lt.getThoiGianDuKienDen()));
            ps.setBoolean(7, lt.isTrangThai());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi insert: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // ============================
    // 🔹 CẬP NHẬT LỊCH TRÌNH
    // ============================
    public boolean update(LichTrinh lt) {
        String sql = "UPDATE LichTrinh SET maChuyenTau=?, gaDi=?, gaDen=?, ThoiGianKhoiHanh=?, ThoiGianDuKienDen=?, TrangThai=? WHERE MaLichTrinh=?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, lt.getMaChuyenTau());
            ps.setString(2, lt.getGaDi());
            ps.setString(3, lt.getGaDen());
            ps.setTimestamp(4, Timestamp.valueOf(lt.getThoiGianKhoiHanh()));
            ps.setTimestamp(5, Timestamp.valueOf(lt.getThoiGianDuKienDen()));
            ps.setBoolean(6, lt.isTrangThai());
            ps.setString(7, lt.getMaLichTrinh());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi update: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // ============================
    // 🔹 XÓA LỊCH TRÌNH
    // ============================
    public boolean delete(String maLichTrinh) {
        String sql = "DELETE FROM LichTrinh WHERE MaLichTrinh=?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maLichTrinh);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi delete: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // ============================
    // 🔹 TÌM THEO GA & NGÀY
    // ============================
    public List<LichTrinh> getLichTrinhByGaAndNgay(String maGaDi, String maGaDen, java.util.Date ngay) {
        List<LichTrinh> list = new ArrayList<>();
        String sql = "SELECT * FROM LichTrinh WHERE gaDi = ? AND gaDen = ? AND CONVERT(DATE, ThoiGianKhoiHanh) = ? AND TrangThai = 1";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            java.sql.Date sqlNgay = new java.sql.Date(ngay.getTime());
            ps.setString(1, maGaDi);
            ps.setString(2, maGaDen);
            ps.setDate(3, sqlNgay);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LichTrinh lt = new LichTrinh();
                    lt.setMaLichTrinh(rs.getString("MaLichTrinh"));
                    lt.setMaChuyenTau(rs.getString("maChuyenTau"));
                    lt.setGaDi(rs.getString("gaDi"));
                    lt.setGaDen(rs.getString("gaDen"));
                    lt.setThoiGianKhoiHanh(rs.getTimestamp("ThoiGianKhoiHanh").toLocalDateTime());
                    lt.setThoiGianDuKienDen(rs.getTimestamp("ThoiGianDuKienDen").toLocalDateTime());
                    lt.setTrangThai(rs.getBoolean("TrangThai"));
                    list.add(lt);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi getLichTrinhByGaAndNgay: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    // ============================
    // 🔹 HÀM PHỤ ENUM (NẾU CẦN)
    // ============================
    private LoaiTau parseLoaiTau(String value) {
        if (value == null) return null;
        try {
            return LoaiTau.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private LoaiToa parseLoaiToa(String value) {
        if (value == null) return null;
        try {
            return LoaiToa.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
