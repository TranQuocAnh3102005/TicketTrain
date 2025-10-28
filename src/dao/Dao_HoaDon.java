package dao;

import java.math.BigDecimal;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import connect_database.DatabaseConnection;
import entity.HoaDon;

public class Dao_HoaDon {

    private Connection con;

    public Dao_HoaDon() {
        con = DatabaseConnection.getInstance().getConnection();
    }

    /**
     * Đảm bảo connection luôn mở.
     */
    private Connection ensureOpen() throws SQLException {
        if (con == null || con.isClosed()) {
            DatabaseConnection.getInstance().connect();
            con = DatabaseConnection.getInstance().getConnection();
            System.out.println("🔁 HoaDonDAO reconnected.");
        }
        return con;
    }

    public boolean addHoaDon(HoaDon hoaDon) {
        String sql = """
                INSERT INTO HoaDon (MaHD, MaNV, MaKH, NgayLapHoaDon, MaKM, TongTien, TongGiamGia)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = ensureOpen().prepareStatement(sql)) {
            ps.setString(1, hoaDon.getMaHD());
            ps.setString(2, hoaDon.getMaNV());
            ps.setString(3, hoaDon.getMaKH());
            ps.setDate(4, Date.valueOf(hoaDon.getNgayLapHoaDon()));
            ps.setString(5, hoaDon.getMaKM());
            ps.setBigDecimal(6, hoaDon.getTongTien());
            ps.setBigDecimal(7, hoaDon.getTongGiamGia());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi thêm hóa đơn: " + e.getMessage());
            return false;
        }
    }
    public int getNextMaHDSequence() {
        String sql = "SELECT COUNT(*) AS count FROM HoaDon WHERE MaHD LIKE ?";
        try (PreparedStatement ps = ensureOpen().prepareStatement(sql)) {
            String prefix = "HD" + new SimpleDateFormat("yyyyMMdd").format(new java.util.Date()) + "%";
            ps.setString(1, prefix);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("count") + 1;
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi lấy số thứ tự tiếp theo cho MaHD: " + e.getMessage());
        }
        return 1; // Mặc định trả về 1 nếu không có bản ghi hoặc có lỗi
    }
    
    /**
     * Lấy toàn bộ hóa đơn.
     */
    public List<HoaDon> getAll() {
        List<HoaDon> list = new ArrayList<>();
        String sql = "SELECT MaHD, MaNV, MaKH, NgayLapHoaDon, MaKM, TongTien, TongGiamGia FROM dbo.HoaDon";
        try {
            Connection c = ensureOpen();
            try (PreparedStatement ps = c.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    Date d = rs.getDate("NgayLapHoaDon");
                    LocalDate ngayLap = (d != null ? d.toLocalDate() : null);

                    HoaDon hd = new HoaDon(
                            rs.getString("MaHD"),
                            rs.getString("MaNV"),
                            rs.getString("MaKH"),
                            ngayLap,
                            rs.getString("MaKM"),
                            rs.getBigDecimal("TongTien"),
                            rs.getBigDecimal("TongGiamGia")
                    );

                    list.add(hd);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi truy vấn HoaDonDAO.getAll(): " + e.getMessage());
        }
        return list;
    }

    /**
     * Lọc hóa đơn theo khoảng ngày.
     */
    public List<HoaDon> findByDateRange(LocalDate tuNgay, LocalDate denNgay) {
        List<HoaDon> list = new ArrayList<>();
        String sql = """
                SELECT MaHD, MaNV, MaKH, NgayLapHoaDon, MaKM, TongTien, TongGiamGia
                FROM dbo.HoaDon
                WHERE NgayLapHoaDon BETWEEN ? AND ?
                ORDER BY NgayLapHoaDon
                """;
        try {
            Connection c = ensureOpen();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setDate(1, Date.valueOf(tuNgay));
                ps.setDate(2, Date.valueOf(denNgay));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Date d = rs.getDate("NgayLapHoaDon");
                        LocalDate ngayLap = (d != null ? d.toLocalDate() : null);

                        HoaDon hd = new HoaDon(
                                rs.getString("MaHD"),
                                rs.getString("MaNV"),
                                rs.getString("MaKH"),
                                ngayLap,
                                rs.getString("MaKM"),
                                rs.getBigDecimal("TongTien"),
                                rs.getBigDecimal("TongGiamGia")
                        );
                        list.add(hd);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi truy vấn HoaDonDAO.findByDateRange(): " + e.getMessage());
        }
        return list;
    }

    /**
     * Tìm hóa đơn theo mã vé tàu.
     */
    public HoaDon findByVeTau(String maVe) {
        String sql = """
                SELECT h.MaHD, h.MaNV, h.MaKH, h.NgayLapHoaDon, h.MaKM, h.TongTien, h.TongGiamGia
                FROM dbo.HoaDon h
                JOIN dbo.ChiTietHoaDon c ON h.MaHD = c.MaHD
                WHERE c.MaVe = ?
                """;
        try {
            Connection c = ensureOpen();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, maVe);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Date d = rs.getDate("NgayLapHoaDon");
                        LocalDate ngayLap = (d != null ? d.toLocalDate() : null);

                        return new HoaDon(
                                rs.getString("MaHD"),
                                rs.getString("MaNV"),
                                rs.getString("MaKH"),
                                ngayLap,
                                rs.getString("MaKM"),
                                rs.getBigDecimal("TongTien"),
                                rs.getBigDecimal("TongGiamGia")
                        );
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi truy vấn HoaDonDAO.findByVeTau(): " + e.getMessage());
        }
        return null;
    }
}
