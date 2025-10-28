package dao;

import connect_database.DatabaseConnection;
import entity.KhachHang;

import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class Dao_KhachHang {

    private Connection con;

    public Dao_KhachHang() {
        con = DatabaseConnection.getInstance().getConnection();
    }

    private Connection ensureOpen() throws SQLException {
        if (con == null || con.isClosed()) {
            DatabaseConnection.getInstance().connect();
            con = DatabaseConnection.getInstance().getConnection();
            System.out.println("🔁 Dao_KhachHang reconnected.");
        }
        return con;
    }

    public boolean addKhachHang(KhachHang kh) {
        return insert(kh);
    }
    
    public int getNextMaKHSequence() {
        String sql = "SELECT MAX(CAST(SUBSTRING(MaKH, 3, LEN(MaKH)) AS INT)) AS maxSeq FROM KhachHang WHERE MaKH LIKE 'KH%'";
        
        try (PreparedStatement ps = ensureOpen().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            if (rs.next()) {
                Integer maxSeq = rs.getObject("maxSeq", Integer.class);
                int nextSeq = (maxSeq != null ? maxSeq : 0) + 1;
                System.out.println("🔢 Sequence tiếp theo cho MaKH: " + nextSeq);
                return nextSeq;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi lấy số thứ tự tiếp theo cho MaKH: " + e.getMessage());
            e.printStackTrace();
        }
        
        return 1; // Fallback nếu lỗi
    }
    
    public List<KhachHang> getAll() {
        List<KhachHang> list = new ArrayList<>();
        String sql = "SELECT maKH, tenKH, soCCCD, sdt, email FROM KhachHang";

        try (PreparedStatement ps = ensureOpen().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new KhachHang(
                        rs.getString("maKH"),
                        rs.getString("tenKH"),
                        rs.getString("soCCCD"),
                        rs.getString("sdt"),
                        rs.getString("email")
                ));
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi truy vấn Dao_KhachHang.getAll(): " + e.getMessage());
        }
        return list;
    }

    public KhachHang getByCCCD(String soCCCD) {
        String sql = "SELECT maKH, tenKH, soCCCD, sdt, email FROM KhachHang WHERE soCCCD = ?";
        try (PreparedStatement ps = ensureOpen().prepareStatement(sql)) {
            ps.setString(1, soCCCD);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new KhachHang(
                            rs.getString("maKH"),
                            rs.getString("tenKH"),
                            rs.getString("soCCCD"),
                            rs.getString("sdt"),
                            rs.getString("email")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi lấy khách hàng theo CCCD: " + e.getMessage());
        }
        return null;
    }
    
    public boolean insert(KhachHang kh) {
        String sql = "INSERT INTO KhachHang (maKH, tenKH, soCCCD, sdt, email) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = ensureOpen().prepareStatement(sql)) {
            ps.setString(1, kh.getMaKH());
            ps.setString(2, kh.getTenKH());
            ps.setString(3, kh.getSoCCCD());
            ps.setString(4, kh.getSdt());
            ps.setString(5, kh.getEmail());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi thêm khách hàng: " + e.getMessage());
        }
        return false;
    }

    public boolean addKhachHangKhongNgaySinh(String maKH, String tenKH, String soCCCD, String sdt, String email) {
        String sql = "INSERT INTO KhachHang (maKH, tenKH, soCCCD, sdt, email) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = ensureOpen().prepareStatement(sql)) {
            ps.setString(1, maKH);
            ps.setString(2, tenKH);
            ps.setString(3, soCCCD);
            ps.setString(4, sdt);
            ps.setString(5, email);
            
            int rowsAffected = ps.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("✅ Thêm khách hàng thành công: " + maKH + " - " + tenKH);
                return true;
            }
            return false;
            
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi thêm khách hàng (không ngày sinh): " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean kiemTraCCCDTonTai(String soCCCD) {
        String sql = "SELECT COUNT(*) AS total FROM KhachHang WHERE soCCCD = ?";
        try (PreparedStatement ps = ensureOpen().prepareStatement(sql)) {
            ps.setString(1, soCCCD);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total") > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi kiểm tra CCCD tồn tại: " + e.getMessage());
        }
        return false;
    }

    // ✅ CHỈ GIỮ LẠI 1 LẦN DUY NHẤT
    public String[] getThongTinKhachHangTheoCCCD(String soCCCD) {
        String sql = "SELECT maKH, tenKH, sdt, email FROM KhachHang WHERE soCCCD = ?";
        try (PreparedStatement ps = ensureOpen().prepareStatement(sql)) {
            ps.setString(1, soCCCD);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new String[] {
                        rs.getString("maKH"),
                        rs.getString("tenKH"),
                        rs.getString("sdt"),
                        rs.getString("email")
                    };
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi lấy thông tin khách hàng theo CCCD: " + e.getMessage());
        }
        return null;
    }
    
    public boolean update(KhachHang kh) {
        String sql = "UPDATE KhachHang SET tenKH = ?, soCCCD = ?, sdt = ?, email = ? WHERE maKH = ?";
        try (PreparedStatement ps = ensureOpen().prepareStatement(sql)) {
            ps.setString(1, kh.getTenKH());
            ps.setString(2, kh.getSoCCCD());
            ps.setString(3, kh.getSdt());
            ps.setString(4, kh.getEmail());
            ps.setString(5, kh.getMaKH());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi cập nhật khách hàng: " + e.getMessage());
        }
        return false;
    }

    public boolean delete(String maKH) {
        String sql = "DELETE FROM KhachHang WHERE maKH = ?";
        try (PreparedStatement ps = ensureOpen().prepareStatement(sql)) {
            ps.setString(1, maKH);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi xóa khách hàng: " + e.getMessage());
        }
        return false;
    }

    public KhachHang getById(String maKH) {
        String sql = "SELECT maKH, tenKH, soCCCD, sdt, email FROM KhachHang WHERE maKH = ?";
        try (PreparedStatement ps = ensureOpen().prepareStatement(sql)) {
            ps.setString(1, maKH);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new KhachHang(
                            rs.getString("maKH"),
                            rs.getString("tenKH"),
                            rs.getString("soCCCD"),
                            rs.getString("sdt"),
                            rs.getString("email")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi lấy khách hàng theo mã: " + e.getMessage());
        }
        return null;
    }

    public List<KhachHang> search(String keyword) {
        List<KhachHang> list = new ArrayList<>();
        String sql = "SELECT maKH, tenKH, soCCCD, sdt, email FROM KhachHang WHERE tenKH LIKE ? OR sdt LIKE ?";

        try (PreparedStatement ps = ensureOpen().prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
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
            System.err.println("❌ Lỗi khi tìm kiếm khách hàng: " + e.getMessage());
        }

        return list;
    }
}