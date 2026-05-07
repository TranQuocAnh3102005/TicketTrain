package dao;

import entity.KhachHang;
import connect_database.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Dao_KhachHang {

    private Connection getCon() {
        return DatabaseConnection.getInstance().getConnection();
    }

    
    // ==============================
    //   LẤY TẤT CẢ KHÁCH HÀNG
    // ==============================
    public List<KhachHang> getAll() {
        List<KhachHang> ds = new ArrayList<>();
        String sql = "SELECT * FROM KhachHang ORDER BY maKH";

        try (Statement st = getCon().createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                ds.add(new KhachHang(
                        rs.getString("maKH"),
                        rs.getString("tenKH"),
                        rs.getString("soCCCD"),
                        rs.getString("sdt"),
                        rs.getString("email")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return ds;
    }

    // ==============================
    //   THÊM KHÁCH HÀNG
    // ==============================
    public boolean insert(KhachHang kh) {
        String sql = """
                INSERT INTO KhachHang(maKH, tenKH, soCCCD, sdt, email)
                VALUES(?,?,?,?,?)
                """;

        try (PreparedStatement ps = getCon().prepareStatement(sql)) {

            ps.setString(1, kh.getMaKH());
            ps.setString(2, kh.getTenKH());
            ps.setString(3, kh.getSoCCCD());
            ps.setString(4, kh.getSdt());
            ps.setString(5, kh.getEmail());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // ==============================
    //   CẬP NHẬT KHÁCH HÀNG
    // ==============================
    public boolean update(KhachHang kh) {
        String sql = """
                UPDATE KhachHang
                SET tenKH=?, soCCCD=?, sdt=?, email=?
                WHERE maKH=?
                """;

        try (PreparedStatement ps = getCon().prepareStatement(sql)) {

            ps.setString(1, kh.getTenKH());
            ps.setString(2, kh.getSoCCCD());
            ps.setString(3, kh.getSdt());
            ps.setString(4, kh.getEmail());
            ps.setString(5, kh.getMaKH());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // ==============================
    //   XÓA KHÁCH HÀNG
    // ==============================
    public boolean delete(String maKH) {
        String sql = "DELETE FROM KhachHang WHERE maKH=?";

        try (PreparedStatement ps = getCon().prepareStatement(sql)) {
            ps.setString(1, maKH);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
    
 // Lấy số thứ tự tiếp theo cho mã khách hàng dạng KH001, KH002, ...
    public int getNextMaKHSequence() {
        String sql = "SELECT MAX(CAST(SUBSTRING(maKH, 3, LEN(maKH)) AS INT)) AS maxSeq FROM KhachHang";
        try (PreparedStatement ps = getCon().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                int max = rs.getInt("maxSeq");
                if (max == 0) {
                    return 1;          // Chưa có KH nào → bắt đầu từ 1
                }
                return max + 1;        // Tăng thêm 1
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 1; // Lỗi gì đó thì cứ trả về 1 cho an toàn
    }

    // Thêm khách hàng không có ngày sinh
    public boolean addKhachHangKhongNgaySinh(String maKH, String tenKH, String soCCCD,
                                             String sdt, String email) {
        String sql = "INSERT INTO KhachHang(maKH, tenKH, soCCCD, sdt, email) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = getCon().prepareStatement(sql)) {
            ps.setString(1, maKH);
            ps.setString(2, tenKH);
            ps.setString(3, soCCCD);
            ps.setString(4, sdt);
            if (email != null) {
                ps.setString(5, email);
            } else {
                ps.setNull(5, java.sql.Types.VARCHAR);
            }
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public String generateMaKH() {
        String sql = "SELECT MAX(maKH) FROM KhachHang";
        try (Statement st = getCon().createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) {
                String last = rs.getString(1);  // VD: KH012

                if (last == null) return "KH001";

                int number = Integer.parseInt(last.substring(2)); // 012 -> 12
                number++;

                return String.format("KH%03d", number);  // KH013
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return "KH001";
    }

    public List<KhachHang> findByCCCD(String cccd) {
        List<KhachHang> list = new ArrayList<>();
        String sql = "SELECT * FROM KhachHang WHERE soCCCD = ?";

        try (PreparedStatement ps = getCon().prepareStatement(sql)) {
            ps.setString(1, cccd);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new KhachHang(
                            rs.getString("maKH"),
                            rs.getString("tenKH"),
                            rs.getString("soCCCD"),
                            rs.getString("sdt"),
                            rs.getString("email")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }


    // ==============================
    //   TÌM THEO CCCD
    // ==============================
    public KhachHang getByCCCD(String cccd) {
        String sql = "SELECT * FROM KhachHang WHERE soCCCD = ?";

        try (PreparedStatement ps = getCon().prepareStatement(sql)) {
            ps.setString(1, cccd);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new KhachHang(
                        rs.getString("maKH"),
                        rs.getString("tenKH"),
                        rs.getString("soCCCD"),
                        rs.getString("sdt"),
                        rs.getString("email")
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }
}
