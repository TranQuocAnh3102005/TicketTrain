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

    // ============================================
    //     TỰ SINH MÃ HÓA ĐƠN THEO NGÀY
    // ============================================

    public String generateMaHD() {
        String prefix = "HD" + new SimpleDateFormat("yyyyMMdd").format(new java.util.Date());
        String sql = "SELECT TOP 1 maHD FROM HoaDon WHERE maHD LIKE ? ORDER BY maHD DESC";

        try {
            Connection c = ensureOpen();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, prefix + "%");
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    String lastMa = rs.getString("maHD");
                    int lastNumber = Integer.parseInt(lastMa.substring(prefix.length()));
                    lastNumber++;
                    return prefix + String.format("%04d", lastNumber);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return prefix + "0001";
    }

    // ============================================
    //                THÊM HÓA ĐƠN
    // ============================================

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

    // ============================================
    //        LẤY SỐ THỨ TỰ TRONG NGÀY
    // ============================================

    public int getNextMaHDSequence() {
        String sql = "SELECT COUNT(*) AS count FROM HoaDon WHERE MaHD LIKE ?";

        try (PreparedStatement ps = ensureOpen().prepareStatement(sql)) {
            String prefix = "HD" + new SimpleDateFormat("yyyyMMdd").format(new java.util.Date()) + "%";
            ps.setString(1, prefix);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("count") + 1;
            }

        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi lấy số thứ tự tiếp theo cho MaHD: " + e.getMessage());
        }

        return 1;
    }

    // ============================================
    //             LẤY TẤT CẢ HÓA ĐƠN
    // ============================================

    public List<HoaDon> getAll() {
        List<HoaDon> list = new ArrayList<>();
        String sql = "SELECT MaHD, MaNV, MaKH, NgayLapHoaDon, MaKM, TongTien, TongGiamGia FROM dbo.HoaDon";

        try {
            Connection c = ensureOpen();
            try (PreparedStatement ps = c.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    LocalDate ngayLap = rs.getDate("NgayLapHoaDon").toLocalDate();

                    list.add(new HoaDon(
                            rs.getString("MaHD"),
                            rs.getString("MaNV"),
                            rs.getString("MaKH"),
                            ngayLap,
                            rs.getString("MaKM"),
                            rs.getBigDecimal("TongTien"),
                            rs.getBigDecimal("TongGiamGia")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi Dao_HoaDon.getAll(): " + e.getMessage());
        }

        return list;
    }

    // ============================================
    //       LỌC HÓA ĐƠN THEO NGÀY
    // ============================================

    public List<HoaDon> findByDateRange(LocalDate tuNgay, LocalDate denNgay) {
        List<HoaDon> list = new ArrayList<>();
        String sql = """
                SELECT MaHD, MaNV, MaKH, NgayLapHoaDon, MaKM, TongTien, TongGiamGia
                FROM HoaDon WHERE NgayLapHoaDon BETWEEN ? AND ? 
                ORDER BY NgayLapHoaDon
                """;

        try {
            Connection c = ensureOpen();
            try (PreparedStatement ps = c.prepareStatement(sql)) {

                ps.setDate(1, Date.valueOf(tuNgay));
                ps.setDate(2, Date.valueOf(denNgay));

                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    LocalDate ngayLap = rs.getDate("NgayLapHoaDon").toLocalDate();

                    list.add(new HoaDon(
                            rs.getString("MaHD"),
                            rs.getString("MaNV"),
                            rs.getString("MaKH"),
                            ngayLap,
                            rs.getString("MaKM"),
                            rs.getBigDecimal("TongTien"),
                            rs.getBigDecimal("TongGiamGia")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi Dao_HoaDon.findByDateRange(): " + e.getMessage());
        }

        return list;
    }

    // ============================================
    //       TÌM HÓA ĐƠN THEO MÃ VÉ
    // ============================================
 // ============================================
//  TÌM KIẾM THEO MÃ HÓA ĐƠN HOẶC CCCD
//============================================

public List<HoaDon> search(String keyword) {
List<HoaDon> list = new ArrayList<>();

String sql = """
      SELECT h.MaHD, h.MaNV, h.MaKH, h.NgayLapHoaDon, h.MaKM,
             h.TongTien, h.TongGiamGia
      FROM HoaDon h
      JOIN KhachHang k ON h.MaKH = k.MaKH
      WHERE h.MaHD LIKE ? OR k.SoCCCD LIKE ?
      ORDER BY h.NgayLapHoaDon DESC
      """;

try (PreparedStatement ps = ensureOpen().prepareStatement(sql)) {

  ps.setString(1, "%" + keyword + "%");
  ps.setString(2, "%" + keyword + "%");

  ResultSet rs = ps.executeQuery();

  while (rs.next()) {
      list.add(new HoaDon(
              rs.getString("MaHD"),
              rs.getString("MaNV"),
              rs.getString("MaKH"),
              rs.getDate("NgayLapHoaDon").toLocalDate(),
              rs.getString("MaKM"),
              rs.getBigDecimal("TongTien"),
              rs.getBigDecimal("TongGiamGia")
      ));
  }

} catch (Exception e) {
  System.err.println("❌ Lỗi Dao_HoaDon.search(): " + e.getMessage());
}

return list;
}
//============================================
//LẤY 1 HÓA ĐƠN THEO MÃ
//============================================

public HoaDon getByMa(String maHD) {

String sql = """
 SELECT MaHD, MaNV, MaKH, NgayLapHoaDon, MaKM, TongTien, TongGiamGia
 FROM HoaDon
 WHERE MaHD = ?
 """;

try (PreparedStatement ps = ensureOpen().prepareStatement(sql)) {

ps.setString(1, maHD);
ResultSet rs = ps.executeQuery();

if (rs.next()) {
 return new HoaDon(
         rs.getString("MaHD"),
         rs.getString("MaNV"),
         rs.getString("MaKH"),
         rs.getDate("NgayLapHoaDon").toLocalDate(),
         rs.getString("MaKM"),
         rs.getBigDecimal("TongTien"),
         rs.getBigDecimal("TongGiamGia")
 );
}

} catch (Exception e) {
System.err.println("❌ Lỗi Dao_HoaDon.getByMa(): " + e.getMessage());
}

return null;
}

    public HoaDon findByVeTau(String maVe) {
        String sql = """
                SELECT h.MaHD, h.MaNV, h.MaKH, h.NgayLapHoaDon, h.MaKM, h.TongTien, h.TongGiamGia
                FROM HoaDon h JOIN ChiTietHoaDon c ON h.MaHD = c.MaHD
                WHERE c.MaVe = ?
                """;

        try {
            Connection c = ensureOpen();
            try (PreparedStatement ps = c.prepareStatement(sql)) {

                ps.setString(1, maVe);
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    LocalDate ngayLap = rs.getDate("NgayLapHoaDon").toLocalDate();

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
        } catch (SQLException e) {
            System.err.println("❌ Lỗi Dao_HoaDon.findByVeTau(): " + e.getMessage());
        }

        return null;
    }
}
