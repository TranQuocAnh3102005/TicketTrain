package dao;

import connect_database.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;

public class Dao_ThongKeCa {

    // ================================
    // 1) THỐNG KÊ THEO MÃ NHÂN VIÊN
    // ================================
    public ThongKeNgayNhanVien getThongKeHomNay(String maNV, LocalDate ngay) {

        String sql = """
            SELECT 
                COUNT(v.MaVe) AS soVe,
                COALESCE(SUM(hd.TongTien - hd.TongGiamGia), 0) AS doanhThu
            FROM HoaDon hd
            JOIN Ve v ON v.MaHD = hd.MaHD
            WHERE hd.MaNV = ?
              AND CAST(hd.NgayLapHoaDon AS DATE) = ?
        """;

        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, maNV);
            ps.setDate(2, java.sql.Date.valueOf(ngay));

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new ThongKeNgayNhanVien(
                        rs.getDouble("doanhThu"),
                        rs.getInt("soVe"),
                        rs.getDouble("doanhThu")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return new ThongKeNgayNhanVien();
    }


    // ================================
    // 2) THỐNG KÊ TỔNG DOANH THU & VÉ (CHO QUẢN LÝ)
    // ================================
    public ThongKeNgayNhanVien getTongDoanhThuHomNay(LocalDate ngay) {

        String sql = """
                SELECT 
                    COALESCE(SUM(TongTien - TongGiamGia), 0) AS DoanhThu,
                    COUNT(*) AS SoVe
                FROM HoaDon
                WHERE CAST(NgayLapHoaDon AS DATE) = ?
                """;

        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, java.sql.Date.valueOf(ngay));

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new ThongKeNgayNhanVien(
                        rs.getDouble("DoanhThu"),
                        rs.getInt("SoVe"),
                        rs.getDouble("DoanhThu")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return new ThongKeNgayNhanVien();
    }


    // ========================================
    // DTO THỐNG KÊ
    // ========================================
    public static class ThongKeNgayNhanVien {

        private double doanhThu;
        private int soVe;
        private double tienMat;

        public ThongKeNgayNhanVien() {
            this(0, 0, 0);
        }

        public ThongKeNgayNhanVien(double doanhThu, int soVe, double tienMat) {
            this.doanhThu = doanhThu;
            this.soVe = soVe;
            this.tienMat = tienMat;
        }

        public double getDoanhThu() { return doanhThu; }
        public void setDoanhThu(double doanhThu) { this.doanhThu = doanhThu; }

        public int getSoVe() { return soVe; }
        public void setSoVe(int soVe) { this.soVe = soVe; }

        public double getTienMat() { return tienMat; }
        public void setTienMat(double tienMat) { this.tienMat = tienMat; }
    }
}
