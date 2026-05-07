package dao;

import connect_database.DatabaseConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
public class Dao_ThongKe {

    private Connection getConnection() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    // =========================================================
    //  KPI THEO THÁNG
    // =========================================================

    /** Tổng doanh thu của 1 tháng (VNĐ) */
    public double getTongDoanhThuThang(int month, int year) {
        String sql =
                "SELECT SUM(ct.GiaVeSauGiam * ct.soluong) AS DoanhThu " +
                "FROM HoaDon h " +
                "JOIN ChiTietHoaDon ct ON h.MaHD = ct.MaHD " +
                "WHERE MONTH(h.NgayLapHoaDon) = ? AND YEAR(h.NgayLapHoaDon) = ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, month);
            ps.setInt(2, year);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("DoanhThu");
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return 0.0;
    }

    public int getTongSoVeThang(int month, int year) {
        String sql =
            "SELECT COUNT(v.MaVe) " +
            "FROM Ve v JOIN HoaDon h ON v.MaHD = h.MaHD " +
            "WHERE MONTH(h.NgayLapHoaDon)=? AND YEAR(h.NgayLapHoaDon)=? " +
            "  AND v.MaHD IS NOT NULL " +
            "  AND LTRIM(RTRIM(v.TinhTrangVe)) LIKE N'%bán%'";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, month);
            ps.setInt(2, year);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }


    /** Tổng số hóa đơn lập trong 1 tháng */
    public int getTongSoHoaDonThang(int month, int year) {
        String sql =
                "SELECT COUNT(*) AS SoHD " +
                "FROM HoaDon " +
                "WHERE MONTH(NgayLapHoaDon) = ? AND YEAR(NgayLapHoaDon) = ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, month);
            ps.setInt(2, year);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("SoHD");
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return 0;
    }

    /**
     * Tổng số hành khách trong 1 tháng.
     */
    public int getTongSoHanhKhachThang(int month, int year) {
        String sql =
            "SELECT COUNT(v.MaVe) AS SoHanhKhach " +
            "FROM Ve v " +
            "JOIN HoaDon h ON v.MaHD = h.MaHD " +
            "WHERE MONTH(h.NgayLapHoaDon) = ? AND YEAR(h.NgayLapHoaDon) = ? " +
            "  AND v.MaHD IS NOT NULL " +
            "  AND (LTRIM(RTRIM(v.TinhTrangVe)) = N'Đã bán' " +
            "       OR LTRIM(RTRIM(v.TinhTrangVe)) = N'DaBan')";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, month);
            ps.setInt(2, year);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("SoHanhKhach");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return 0;
    }


    // =========================================================
    //  DOANH THU / SỐ VÉ THEO NGÀY TRONG THÁNG
    // =========================================================

    /**
     * Doanh thu theo từng ngày trong tháng.
     * @return Map<Ngày, DoanhThu>
     */
    public Map<Integer, Double> getDoanhThuTheoNgayTrongThang(int month, int year) {
        Map<Integer, Double> result = new LinkedHashMap<>();

        String sql =
                "SELECT DAY(h.NgayLapHoaDon) AS Ngay, " +
                "       SUM(ct.GiaVeSauGiam * ct.soluong) AS DoanhThu " +
                "FROM HoaDon h " +
                "JOIN ChiTietHoaDon ct ON h.MaHD = ct.MaHD " +
                "WHERE MONTH(h.NgayLapHoaDon) = ? AND YEAR(h.NgayLapHoaDon) = ? " +
                "GROUP BY DAY(h.NgayLapHoaDon) " +
                "ORDER BY Ngay";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, month);
            ps.setInt(2, year);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int day = rs.getInt("Ngay");
                    double value = rs.getDouble("DoanhThu");
                    result.put(day, value);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        return result;
    }

    /**
     * Số vé bán theo từng ngày trong tháng.
     * @return Map<Ngày, SốVé>
     */
    public Map<Integer, Integer> getSoVeTheoNgayTrongThang(int month, int year) {
        Map<Integer, Integer> result = new LinkedHashMap<>();

        String sql =
                "SELECT DAY(h.NgayLapHoaDon) AS Ngay, " +
                "       SUM(ct.soluong) AS SoVe " +
                "FROM HoaDon h " +
                "JOIN ChiTietHoaDon ct ON h.MaHD = ct.MaHD " +
                "WHERE MONTH(h.NgayLapHoaDon) = ? AND YEAR(h.NgayLapHoaDon) = ? " +
                "GROUP BY DAY(h.NgayLapHoaDon) " +
                "ORDER BY Ngay";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, month);
            ps.setInt(2, year);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int day = rs.getInt("Ngay");
                    int soVe = rs.getInt("SoVe");
                    result.put(day, soVe);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        return result;
    }

    // =========================================================
    //  TỈ LỆ VÉ THEO LOẠI GHẾ (5 LOẠI)
    // =========================================================
    
    public Map<String, Integer> getSoVeTheoLoaiGhe(int month, int year) {
        Map<String, Integer> result = new LinkedHashMap<>();

        String sql =
                "SELECT lt.TenLoaiToa AS LoaiGhe, COUNT(v.MaVe) AS SoVe " +
                "FROM Ve v " +
                "JOIN HoaDon h ON v.MaHD = h.MaHD " +
                "JOIN ChoNgoi cn ON v.maSoCho = cn.MaChoNgoi " +
                "JOIN LoaiToa lt ON cn.MaLoaiToa = lt.MaLoaiToa " +
                "WHERE MONTH(h.NgayLapHoaDon) = ? AND YEAR(h.NgayLapHoaDon) = ? " +
                "GROUP BY lt.TenLoaiToa " +
                "ORDER BY lt.TenLoaiToa";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, month);
            ps.setInt(2, year);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String loai = rs.getString("LoaiGhe");
                    int soVe = rs.getInt("SoVe");
                    result.put(loai, soVe);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        return result;
    }

    // =========================================================
    //  SỐ VÉ THEO TUYẾN (BAR CHART)
    // =========================================================

   
    public Map<String, Integer> getSoVeTheoTuyen(int month, int year) {
        Map<String, Integer> result = new LinkedHashMap<>();

        String sql =
                "SELECT CONCAT(gaDi.TenGa, ' - ', gaDen.TenGa) AS Tuyen, " +
                "       COUNT(v.MaVe) AS SoVe " +
                "FROM Ve v " +
                "JOIN HoaDon h ON v.MaHD = h.MaHD " +
                "JOIN LichTrinh lt ON v.maLichTrinh = lt.MaLichTrinh " +
                "JOIN ChuyenTau ct ON lt.maChuyenTau = ct.maChuyenTau " +
                "JOIN Ga gaDi ON ct.gaDi = gaDi.MaGa " +
                "JOIN Ga gaDen ON ct.gaDen = gaDen.MaGa " +
                "WHERE MONTH(h.NgayLapHoaDon) = ? AND YEAR(h.NgayLapHoaDon) = ? " +
                "GROUP BY CONCAT(gaDi.TenGa, ' - ', gaDen.TenGa) " +
                "ORDER BY Tuyen";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, month);
            ps.setInt(2, year);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String tuyen = rs.getString("Tuyen");
                    int soVe = rs.getInt("SoVe");
                    result.put(tuyen, soVe);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        return result;
    }

    // =========================================================
    //  PHIÊN BẢN THEO KHOẢNG NGÀY (NẾU SAU NÀY CẦN)
    // =========================================================

    /** Doanh thu theo ngày trong khoảng [fromDate, toDate] */
    public Map<Date, Double> getDoanhThuTheoNgayTrongKhoang(Date fromDate, Date toDate) {
        Map<Date, Double> result = new LinkedHashMap<>();

        String sql =
                "SELECT h.NgayLapHoaDon AS Ngay, " +
                "       SUM(ct.GiaVeSauGiam * ct.soluong) AS DoanhThu " +
                "FROM HoaDon h " +
                "JOIN ChiTietHoaDon ct ON h.MaHD = ct.MaHD " +
                "WHERE h.NgayLapHoaDon BETWEEN ? AND ? " +
                "GROUP BY h.NgayLapHoaDon " +
                "ORDER BY h.NgayLapHoaDon";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, fromDate);
            ps.setDate(2, toDate);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date d = rs.getDate("Ngay");
                    double value = rs.getDouble("DoanhThu");
                    result.put(d, value);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return result;
    }

    /** Số vé theo ngày trong khoảng [fromDate, toDate] */
    public Map<Date, Integer> getSoVeTheoNgayTrongKhoang(Date fromDate, Date toDate) {
        Map<Date, Integer> result = new LinkedHashMap<>();

        String sql =
                "SELECT h.NgayLapHoaDon AS Ngay, " +
                "       SUM(ct.soluong) AS SoVe " +
                "FROM HoaDon h " +
                "JOIN ChiTietHoaDon ct ON h.MaHD = ct.MaHD " +
                "WHERE h.NgayLapHoaDon BETWEEN ? AND ? " +
                "GROUP BY h.NgayLapHoaDon " +
                "ORDER BY h.NgayLapHoaDon";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, fromDate);
            ps.setDate(2, toDate);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date d = rs.getDate("Ngay");
                    int value = rs.getInt("SoVe");
                    result.put(d, value);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return result;
    }
    
    // =========================================================
    //  KPI THEO KHOẢNG NGÀY
    // =========================================================
    // KPI tổng doanh thu
    public double getTongDoanhThuKhoang(Date fromDate, Date toDate) {
        String sql =
                "SELECT SUM(ct.GiaVeSauGiam * ct.soluong) AS DoanhThu " +
                "FROM HoaDon h " +
                "JOIN ChiTietHoaDon ct ON h.MaHD = ct.MaHD " +
                "WHERE h.NgayLapHoaDon BETWEEN ? AND ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, fromDate);
            ps.setDate(2, toDate);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("DoanhThu");
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return 0.0;
    }
    
    
    
    // KPI tổng số vé
    public int getTongSoVeKhoang(Date fromDate, Date toDate) {
        String sql =
                "SELECT SUM(ct.soluong) AS SoVe " +
                "FROM HoaDon h " +
                "JOIN ChiTietHoaDon ct ON h.MaHD = ct.MaHD " +
                "WHERE h.NgayLapHoaDon BETWEEN ? AND ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, fromDate);
            ps.setDate(2, toDate);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("SoVe");
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return 0;
    }
    
    // KPI Tổng số hóa đơn
    public int getTongSoHoaDonKhoang(Date fromDate, Date toDate) {
        String sql =
                "SELECT COUNT(*) AS SoHD " +
                "FROM HoaDon " +
                "WHERE NgayLapHoaDon BETWEEN ? AND ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, fromDate);
            ps.setDate(2, toDate);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("SoHD");
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return 0;
    }

    
    
    // KPI Tổng số khách
    public int getTongSoHanhKhachKhoang(Date fromDate, Date toDate) {
        String sql =
                "SELECT COUNT(v.MaVe) AS SoHK " +
                "FROM Ve v " +
                "JOIN HoaDon h ON v.MaHD = h.MaHD " +
                "WHERE h.NgayLapHoaDon BETWEEN ? AND ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, fromDate);
            ps.setDate(2, toDate);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("SoHK");
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return 0;
    }

    // =========================================================
    //  LOẠI GHẾ & TUYẾN THEO KHOẢNG NGÀY
    // =========================================================

    public Map<String, Integer> getSoVeTheoLoaiGheKhoang(Date fromDate, Date toDate) {
        Map<String, Integer> result = new LinkedHashMap<>();

        String sql =
                "SELECT lt.TenLoaiToa AS LoaiGhe, COUNT(v.MaVe) AS SoVe " +
                "FROM Ve v " +
                "JOIN HoaDon h ON v.MaHD = h.MaHD " +
                "JOIN ChoNgoi cn ON v.maSoCho = cn.MaChoNgoi " +
                "JOIN LoaiToa lt ON cn.MaLoaiToa = lt.MaLoaiToa " +
                "WHERE h.NgayLapHoaDon BETWEEN ? AND ? " +
                "GROUP BY lt.TenLoaiToa " +
                "ORDER BY lt.TenLoaiToa";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, fromDate);
            ps.setDate(2, toDate);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String loai = rs.getString("LoaiGhe");
                    int soVe = rs.getInt("SoVe");
                    result.put(loai, soVe);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        return result;
    }

    public Map<String, Integer> getSoVeTheoTuyenKhoang(Date fromDate, Date toDate) {
        Map<String, Integer> result = new LinkedHashMap<>();

        String sql =
                "SELECT CONCAT(gaDi.TenGa, ' - ', gaDen.TenGa) AS Tuyen, " +
                "       COUNT(v.MaVe) AS SoVe " +
                "FROM Ve v " +
                "JOIN HoaDon h ON v.MaHD = h.MaHD " +
                "JOIN LichTrinh lt ON v.maLichTrinh = lt.MaLichTrinh " +
                "JOIN ChuyenTau ct ON lt.maChuyenTau = ct.maChuyenTau " +
                "JOIN Ga gaDi ON ct.gaDi = gaDi.MaGa " +
                "JOIN Ga gaDen ON ct.gaDen = gaDen.MaGa " +
                "WHERE h.NgayLapHoaDon BETWEEN ? AND ? " +
                "GROUP BY CONCAT(gaDi.TenGa, ' - ', gaDen.TenGa) " +
                "ORDER BY Tuyen";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, fromDate);
            ps.setDate(2, toDate);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String tuyen = rs.getString("Tuyen");
                    int soVe = rs.getInt("SoVe");
                    result.put(tuyen, soVe);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        return result;
    }

}
