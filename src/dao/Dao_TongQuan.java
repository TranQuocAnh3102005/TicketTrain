package dao;

import entity.ChuyenTau;
import entity.LichTrinh;
import connect_database.DatabaseConnection;

import java.sql.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.*;

public class Dao_TongQuan {

    /** LẤY DOANH THU HÔM NAY */
    public double getDailyRevenue() {
        String sql = "SELECT SUM(TongTien) as total FROM HoaDon WHERE NgayLapHoaDon = CAST(GETDATE() AS DATE)";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getBigDecimal("total") != null ? rs.getBigDecimal("total").doubleValue() : 0.0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    /** LẤY SỐ HÀNH KHÁCH HÔM NAY */
    public int getPassengerCount() {
        String sql = "SELECT COUNT(cthd.MaVe) as count " +
                     "FROM ChiTietHoaDon cthd " +
                     "JOIN HoaDon hd ON cthd.MaHD = hd.MaHD " +
                     "WHERE hd.NgayLapHoaDon = CAST(GETDATE() AS DATE)";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("count");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /** LẤY DOANH THU THÁNG HIỆN TẠI */
    public double getMonthlyRevenue() {
        String sql = "SELECT SUM(TongTien) as total FROM HoaDon " +
                     "WHERE MONTH(NgayLapHoaDon) = MONTH(GETDATE()) " +
                     "AND YEAR(NgayLapHoaDon) = YEAR(GETDATE())";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getBigDecimal("total") != null ? rs.getBigDecimal("total").doubleValue() : 0.0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }


    public List<LichTrinh> getUpcomingSchedules(int limit) {
        List<LichTrinh> schedules = new ArrayList<>();
        
        // SQL join 3 bảng: LichTrinh, ChuyenTau, Ga (2 lần)
        String sql = """
            SELECT TOP (?) 
                lt.MaLichTrinh, lt.ThoiGianKhoiHanh, lt.ThoiGianDuKienDen, lt.TrangThai,
                ct.MaChuyenTau,
                gaDi.TenGa AS TenGaDi,
                gaDen.TenGa AS TenGaDen
            FROM LichTrinh lt
            JOIN ChuyenTau ct ON lt.MaChuyenTau = ct.MaChuyenTau
            JOIN Ga gaDi ON ct.GaDi = gaDi.MaGa
            JOIN Ga gaDen ON ct.GaDen = gaDen.MaGa
            WHERE CAST(lt.ThoiGianKhoiHanh AS DATE) >= CAST(GETDATE() AS DATE)
            ORDER BY lt.ThoiGianKhoiHanh ASC
        """;

        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, limit);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LichTrinh lt = new LichTrinh();
                    lt.setMaLichTrinh(rs.getString("MaLichTrinh"));
                    lt.setThoiGianKhoiHanh(rs.getTimestamp("ThoiGianKhoiHanh"));
                    lt.setThoiGianDuKienDen(rs.getTimestamp("ThoiGianDuKienDen"));
                    lt.setTrangThai(rs.getBoolean("TrangThai"));

                    ChuyenTau ct = new ChuyenTau();
                    ct.setMaChuyenTau(rs.getString("MaChuyenTau"));
                    
                    // Gán tên ga lấy từ SQL vào ChuyenTau (giả sử setter nhận String)
                    ct.setGaDi(rs.getString("TenGaDi")); 
                    ct.setGaDen(rs.getString("TenGaDen"));

                    // Gán ChuyenTau vào LichTrinh
                    lt.setChuyenTau(ct); 
                    // ------------------------------------------

                    schedules.add(lt);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return schedules;
    }

    /** LẤY DOANH THU THEO TUẦN */
    public double[] getWeeklyRevenue(int weekOffset) {
        double[] weeklyRevenue = new double[7];
        WeekFields weekFields = WeekFields.of(DayOfWeek.MONDAY, 1);

        LocalDate targetDate = LocalDate.now().plusWeeks(weekOffset);
        LocalDate startOfWeek = targetDate.with(weekFields.dayOfWeek(), 1);
        LocalDate endOfWeek = targetDate.with(weekFields.dayOfWeek(), 7);

        String sql = "SELECT DATEPART(weekday, NgayLapHoaDon) as day_num, SUM(TongTien) as total " +
                     "FROM HoaDon " +
                     "WHERE NgayLapHoaDon BETWEEN ? AND ? " +
                     "GROUP BY DATEPART(weekday, NgayLapHoaDon)";

        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setDate(1, java.sql.Date.valueOf(startOfWeek));
            stmt.setDate(2, java.sql.Date.valueOf(endOfWeek));

            try (ResultSet rs = stmt.executeQuery()) {
                Arrays.fill(weeklyRevenue, 0);
                while (rs.next()) {
                    int dayNum = rs.getInt("day_num");
                    double total = rs.getBigDecimal("total") != null ? rs.getBigDecimal("total").doubleValue() : 0.0;

                    int index = (dayNum == 1) ? 6 : dayNum - 2; // Mapping: Sunday -> 6, Monday->0

                    if (index >= 0 && index < 7) {
                        weeklyRevenue[index] = total;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return weeklyRevenue;
    }
}
