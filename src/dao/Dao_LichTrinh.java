package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import connect_database.DatabaseConnection;
import entity.LichTrinh;

public class Dao_LichTrinh {

    private Connection getConnection() throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        if (conn == null || conn.isClosed()) {
            DatabaseConnection.getInstance().connect();
            conn = DatabaseConnection.getInstance().getConnection();
        }
        return conn;
    }

    // =====================
    //  MAP ENTITY
    // =====================
    private LichTrinh map(ResultSet rs) throws SQLException {
        return new LichTrinh(
                rs.getString("MaLichTrinh"),
                rs.getString("maChuyenTau"),
                rs.getString("maTau"),
                rs.getTimestamp("ThoiGianKhoiHanh"),
                rs.getTimestamp("ThoiGianDuKienDen"),
                rs.getBoolean("TrangThai")
        );
    }
    
 // =====================
 // UPDATE: lịch đã kết thúc => đã chạy (TrangThai = 0)
 // =====================
 public void updateTrangThaiDaChay() {

     String sql = """
         UPDATE LichTrinh
         SET TrangThai = 0
         WHERE TrangThai = 1
           AND ThoiGianDuKienDen < GETDATE()
     """;

     try (Connection conn = getConnection();
          PreparedStatement ps = conn.prepareStatement(sql)) {

         ps.executeUpdate();

     } catch (SQLException e) {
         System.err.println("❌ Lỗi updateTrangThaiDaChay: " + e.getMessage());
         e.printStackTrace();
     }
 }


    // =====================
    //  LẤY TẤT CẢ LỊCH TRÌNH
    // =====================
    public List<LichTrinh> getAll() {
        List<LichTrinh> list = new ArrayList<>();
        String sql = "SELECT * FROM LichTrinh ORDER BY ThoiGianKhoiHanh DESC";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(map(rs));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
    
    public List<LichTrinh> get20LT() {
	    List<LichTrinh> list = new ArrayList<>();

	    String sql = """
	        SELECT TOP 20 *
	        FROM LichTrinh
	        WHERE ThoiGianKhoiHanh >= CAST(GETDATE() AS DATE)
	        ORDER BY ThoiGianKhoiHanh ASC
	    """;

	    try (Connection conn = getConnection();
	         PreparedStatement ps = conn.prepareStatement(sql);
	         ResultSet rs = ps.executeQuery()) {

	        while (rs.next()) {
	            list.add(map(rs));
	        }

	    } catch (Exception e) {
	        System.err.println("❌ Lỗi getAll (20 lịch trình mới nhất): " + e.getMessage());
	        e.printStackTrace();
	    }

	    return list;
	}
    
    public List<LichTrinh> getLTToday() {
	    List<LichTrinh> list = new ArrayList<>();

	    String sql = """
	        SELECT *
				FROM LichTrinh
				WHERE CAST(ThoiGianKhoiHanh AS DATE) = CAST(GETDATE() AS DATE)
				ORDER BY ThoiGianKhoiHanh ASC

	    """;

	    try (Connection conn = getConnection();
	         PreparedStatement ps = conn.prepareStatement(sql);
	         ResultSet rs = ps.executeQuery()) {

	        while (rs.next()) {
	            list.add(map(rs));
	        }

	    } catch (Exception e) {
	        System.err.println("❌ Lỗi getAll (20 lịch trình mới nhất): " + e.getMessage());
	        e.printStackTrace();
	    }

	    return list;
	}

    public String[] getGaDiGaDenByMaLichTrinh(String maLichTrinh) {

        String sql = """
            SELECT 
                gdi.TenGa  AS GaDi,
                gden.TenGa AS GaDen
            FROM LichTrinh lt
            JOIN ChuyenTau ct ON lt.maChuyenTau = ct.maChuyenTau
            JOIN Ga gdi  ON ct.gaDi  = gdi.MaGa
            JOIN Ga gden ON ct.gaDen = gden.MaGa
            WHERE lt.MaLichTrinh = ?
        """;

        try (Connection con = connect_database.DatabaseConnection
                                .getInstance()
                                .getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, maLichTrinh);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new String[] {
                        rs.getString("GaDi"),
                        rs.getString("GaDen")
                    };
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        // fallback an toàn
        return new String[] { "", "" };
    }

    
    /**
     * Lấy danh sách TẤT CẢ mã tàu đang hoạt động
     */
    public List<String> getAllMaTauDangHoatDong() {
        List<String> danhSachMaTau = new ArrayList<>();

        String sql = """
            SELECT maTau
            FROM Tau
            WHERE trangThai = 1
            ORDER BY maTau
        """;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                danhSachMaTau.add(rs.getString("maTau"));
            }

        } catch (Exception e) {
            System.err.println("❌ Lỗi getAllMaTauDangHoatDong: " + e.getMessage());
            e.printStackTrace();
        }

        return danhSachMaTau;
    }

    // =====================
    // LẤY LỊCH TRÌNH THEO GA (JOIN CHUYẾN TÀU)
    // =====================
    public List<LichTrinh> getLichTrinhTheoGa(String maGaDi, String maGaDen) {

        List<LichTrinh> list = new ArrayList<>();
        String sql = """
            SELECT lt.*
            FROM LichTrinh lt
            JOIN ChuyenTau ct ON lt.maChuyenTau = ct.maChuyenTau
            WHERE ct.gaDi = ? AND ct.gaDen = ? AND lt.TrangThai = 1
            ORDER BY lt.ThoiGianKhoiHanh ASC
        """;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maGaDi);
            ps.setString(2, maGaDen);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // =====================
    // LẤY LỊCH TRÌNH THEO GA + NGÀY
    // =====================
    public List<LichTrinh> getLichTrinhByGaAndNgay(String maGaDi, String maGaDen, java.util.Date ngay) {
        List<LichTrinh> list = new ArrayList<>();
        String sql = """
            SELECT lt.*
            FROM LichTrinh lt
            JOIN ChuyenTau ct ON lt.maChuyenTau = ct.maChuyenTau
            WHERE ct.gaDi = ? AND ct.gaDen = ? 
              AND CONVERT(DATE, lt.ThoiGianKhoiHanh) = ?
              AND lt.TrangThai = 1
            ORDER BY lt.ThoiGianKhoiHanh
            """;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            java.sql.Date sqlNgay = new java.sql.Date(ngay.getTime());

            ps.setString(1, maGaDi);
            ps.setString(2, maGaDen);
            ps.setDate(3, sqlNgay);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Lỗi getLichTrinhByGaAndNgay: " + e.getMessage());
        }

        return list;
    }

    // =====================
    // LẤY LỊCH TRÌNH CÙNG NGÀY CÙNG TUYẾN
    // =====================
    public List<LichTrinh> getLichTrinhCungNgayCungTuyen(String maLichTrinh) {
        List<LichTrinh> list = new ArrayList<>();

        String sql = """
            SELECT lt2.*
            FROM LichTrinh lt1
            JOIN LichTrinh lt2 ON lt1.maChuyenTau = lt2.maChuyenTau
            WHERE lt1.MaLichTrinh = ?
              AND CAST(lt2.ThoiGianKhoiHanh AS DATE) = CAST(lt1.ThoiGianKhoiHanh AS DATE)
            ORDER BY lt2.ThoiGianKhoiHanh
        """;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maLichTrinh);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // =====================
    // LẤY THEO ID
    // =====================
    public LichTrinh getById(String maLichTrinh) {

        String sql = "SELECT * FROM LichTrinh WHERE MaLichTrinh = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maLichTrinh);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // =====================
    // INSERT
    // =====================
    public boolean insert(LichTrinh lt) {
        String sql = """
            INSERT INTO LichTrinh (MaLichTrinh, maChuyenTau, maTau, ThoiGianKhoiHanh,
                                   ThoiGianDuKienDen, TrangThai)
            VALUES (?,?,?,?,?,?)
        """;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, lt.getMaLichTrinh());
            ps.setString(2, lt.getMaChuyenTau());
            ps.setString(3, lt.getMaTau());
            ps.setTimestamp(4, lt.getThoiGianKhoiHanh());
            ps.setTimestamp(5, lt.getThoiGianDuKienDen());
            ps.setBoolean(6, lt.isTrangThai());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // =====================
    // UPDATE
    // =====================
    public boolean update(LichTrinh lt) {
        String sql = """
            UPDATE LichTrinh
            SET maChuyenTau=?, maTau=?, ThoiGianKhoiHanh=?, ThoiGianDuKienDen=?, TrangThai=?
            WHERE MaLichTrinh=?
        """;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, lt.getMaChuyenTau());
            ps.setString(2, lt.getMaTau());
            ps.setTimestamp(3, lt.getThoiGianKhoiHanh());
            ps.setTimestamp(4, lt.getThoiGianDuKienDen());
            ps.setBoolean(5, lt.isTrangThai());
            ps.setString(6, lt.getMaLichTrinh());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // =====================
    // DELETE
    // =====================
    public boolean delete(String maLichTrinh) {

        String sql = "DELETE FROM LichTrinh WHERE MaLichTrinh=?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maLichTrinh);
            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // =====================
    // LẤY DANH SÁCH MÃ TÀU CHƯA CÓ LỊCH TRÌNH
    // =====================
    public List<String> getMaTauChuaCoLichTrinh() {
        List<String> danhSachMaTau = new ArrayList<>();

        String sql = """
            SELECT t.maTau
            FROM Tau t
            WHERE t.trangThai = 1
              AND t.maTau NOT IN (
                  SELECT DISTINCT maTau 
                  FROM LichTrinh
              )
            ORDER BY t.maTau
        """;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                danhSachMaTau.add(rs.getString("maTau"));
            }

        } catch (Exception e) {
            System.err.println("❌ Lỗi getMaTauChuaCoLichTrinh: " + e.getMessage());
            e.printStackTrace();
        }

        return danhSachMaTau;
    }

    // =====================
    // LẤY TẤT CẢ MÃ CHUYẾN TÀU ĐANG HOẠT ĐỘNG
    // =====================
    public List<String> getAllMaChuyenTauDangHoatDong() {
        List<String> danhSachMaTau = new ArrayList<>();

        String sql = """
            SELECT DISTINCT maChuyenTau
            FROM ChuyenTau
            WHERE trangThai = 1
            ORDER BY maChuyenTau
        """;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                danhSachMaTau.add(rs.getString("maChuyenTau"));
            }

        } catch (Exception e) {
            System.err.println("❌ Lỗi getAllMaChuyenTauDangHoatDong: " + e.getMessage());
            e.printStackTrace();
        }

        return danhSachMaTau;
    }
    
    public boolean isTauBiTrungLich(
            String maTau,
            String maGaDi,
            Timestamp tgKH,
            Timestamp tgDen
    ) {
        String sql = """
            SELECT COUNT(*) 
            FROM LichTrinh lt
            JOIN ChuyenTau ct ON lt.MaChuyenTau = ct.MaChuyenTau
            WHERE lt.MaTau = ?
              AND ct.GaDi = ?
              AND lt.TrangThai = 1
              AND (
                    (? BETWEEN lt.ThoiGianKhoiHanh AND lt.ThoiGianDuKienDen)
                 OR (? BETWEEN lt.ThoiGianKhoiHanh AND lt.ThoiGianDuKienDen)
              )
        """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, maTau);
            ps.setString(2, maGaDi);
            ps.setTimestamp(3, tgKH);
            ps.setTimestamp(4, tgDen);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
    public boolean isTauTrungChuyenTauCungThoiDiem(
            String maTau,
            String maChuyenTau,
            Timestamp thoiGianKhoiHanh
    ) {
        String sql = """
            SELECT COUNT(*)
            FROM LichTrinh
            WHERE MaTau = ?
              AND MaChuyenTau = ?
              AND ThoiGianKhoiHanh = ?
              AND TrangThai = 1
        """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, maTau);
            ps.setString(2, maChuyenTau);
            ps.setTimestamp(3, thoiGianKhoiHanh);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
    
 // ✅ CHECK: 1 tàu KHÔNG được chạy 2 lịch trình cùng thời điểm (bất kể chuyến)
    public boolean isTauBiTrungThoiDiem(String maTau, Timestamp tgKH) {
        String sql = """
            SELECT COUNT(*)
            FROM LichTrinh
            WHERE maTau = ?
            AND thoiGianKhoiHanh = ?
        """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, maTau);
            ps.setTimestamp(2, tgKH);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
    public boolean isTauBiTrungThoiDiemExclude(String maTau, Timestamp tgKH, String maLT) {
        String sql = """
            SELECT COUNT(*)
            FROM LichTrinh
            WHERE maTau = ?
            AND thoiGianKhoiHanh = ?
            AND maLichTrinh <> ?
        """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, maTau);
            ps.setTimestamp(2, tgKH);
            ps.setString(3, maLT);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }


}
