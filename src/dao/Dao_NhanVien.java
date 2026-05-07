package dao;

import entity.NhanVien;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import connect_database.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import connect_database.DatabaseConnection;
import entity.NhanVien;

public class Dao_NhanVien {
    private final Connection con;

    public Dao_NhanVien() {
        con = DatabaseConnection.getInstance().getConnection();
    }

   
    public List<NhanVien> getAllNhanVien() {
        List<NhanVien> danhSachNhanVien = new ArrayList<>();
        String sql = "SELECT maNhanVien, hoTen, NgaySinh, NgayVaoLam, SoCCCD, GioiTinh, SoDienThoai, Email, ChucVu, TrangThai FROM NhanVien ORDER BY maNhanVien DESC";

        try (Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) { 
             
            while (rs.next()) {
                danhSachNhanVien.add(new NhanVien(
                    rs.getString("maNhanVien"),
                    rs.getString("hoTen"),
                    rs.getDate("NgaySinh"),
                    rs.getDate("NgayVaoLam"),
                    rs.getString("SoCCCD"),
                    rs.getBoolean("GioiTinh"),
                    rs.getString("SoDienThoai"),
                    rs.getString("Email"),
                    rs.getString("ChucVu"),
                    rs.getString("TrangThai")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return danhSachNhanVien;
    }



    public boolean themNhanVien(NhanVien nv) throws SQLException { // <--- THÊM throws SQLException
        String sql = "INSERT INTO NhanVien (maNhanVien, hoTen, NgaySinh, NgayVaoLam, SoCCCD, GioiTinh, SoDienThoai, Email, ChucVu, TrangThai) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, nv.getMaNhanVien());
            pstmt.setString(2, nv.getHoTen());
            pstmt.setDate(3, new java.sql.Date(nv.getNgaySinh().getTime()));
            pstmt.setDate(4, new java.sql.Date(nv.getNgayVaoLam().getTime()));
            pstmt.setString(5, nv.getSoCCCD());
            pstmt.setBoolean(6, nv.isGioiTinh());
            pstmt.setString(7, nv.getSoDienThoai());
            pstmt.setString(8, nv.getEmail());
            pstmt.setString(9, nv.getChucVu());
            pstmt.setString(10, nv.getTrangThai());
            return pstmt.executeUpdate() > 0;
        } 
    }


    public boolean suaNhanVien(NhanVien nv) throws SQLException { // <--- THÊM throws SQLException
        String sql = "UPDATE NhanVien SET hoTen = ?, NgaySinh = ?, NgayVaoLam = ?, SoCCCD = ?, GioiTinh = ?, SoDienThoai = ?, Email = ?, ChucVu = ?, TrangThai = ? WHERE maNhanVien = ?";
        try (PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, nv.getHoTen());
            pstmt.setDate(2, new java.sql.Date(nv.getNgaySinh().getTime()));
            pstmt.setDate(3, new java.sql.Date(nv.getNgayVaoLam().getTime()));
            pstmt.setString(4, nv.getSoCCCD());
            pstmt.setBoolean(5, nv.isGioiTinh());
            pstmt.setString(6, nv.getSoDienThoai());
            pstmt.setString(7, nv.getEmail());
            pstmt.setString(8, nv.getChucVu());
            pstmt.setString(9, nv.getTrangThai());
            pstmt.setString(10, nv.getMaNhanVien());
            return pstmt.executeUpdate() > 0;
        } 
        
    }
    
    public boolean xoaNhanVien(String maNV) {
        String sqlDeleteTaiKhoan = "DELETE FROM TaiKhoan WHERE maNhanVien = ?";
        String sqlDeleteHoaDon = "DELETE FROM HoaDon WHERE MaNV = ?"; // Nếu có khóa ngoại
        String sqlDeleteNhanVien = "DELETE FROM NhanVien WHERE maNhanVien = ?";

        try {
            con.setAutoCommit(false);

            try (PreparedStatement pstmtTK = con.prepareStatement(sqlDeleteTaiKhoan);
                 PreparedStatement pstmtHD = con.prepareStatement(sqlDeleteHoaDon);
                 PreparedStatement pstmtNV = con.prepareStatement(sqlDeleteNhanVien)) {

           
                pstmtTK.setString(1, maNV);
                pstmtTK.executeUpdate();

                pstmtHD.setString(1, maNV);
                pstmtHD.executeUpdate();

                pstmtNV.setString(1, maNV);
                int rows = pstmtNV.executeUpdate();

                if (rows > 0) {
                    con.commit();
                    return true;
                } else {
                    con.rollback();
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            try {
                con.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        } finally {
            try {
                con.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return false;
    }

   
    public List<NhanVien> locNhanVien(String maNV, String gioiTinh, String chucVu, String trangThai) {
        List<NhanVien> danhSachNhanVien = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT maNhanVien, hoTen, NgaySinh, NgayVaoLam, SoCCCD, GioiTinh, SoDienThoai, Email, ChucVu, TrangThai FROM NhanVien WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (maNV != null && !maNV.trim().isEmpty()) {
            sql.append(" AND maNhanVien LIKE ?");
            params.add("%" + maNV + "%");
        }
        if (gioiTinh != null && !"Tất cả".equals(gioiTinh)) {
            sql.append(" AND GioiTinh = ?");
            params.add(gioiTinh.equals("Nam") ? 1 : 0);
        }
        if (chucVu != null && !"Tất cả".equals(chucVu)) {
            sql.append(" AND ChucVu = ?");
            params.add(chucVu);
        }
        if (trangThai != null && !"Tất cả".equals(trangThai)) {
            sql.append(" AND TrangThai = ?");
            params.add(trangThai);
        }

        sql.append(" ORDER BY maNhanVien DESC");

        try (PreparedStatement pstmt = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    danhSachNhanVien.add(new NhanVien(
                                rs.getString("maNhanVien"),
                                rs.getString("hoTen"),
                                rs.getDate("NgaySinh"),
                                rs.getDate("NgayVaoLam"),
                                rs.getString("SoCCCD"),
                                rs.getBoolean("GioiTinh"),
                                rs.getString("SoDienThoai"),
                                rs.getString("Email"),
                                rs.getString("ChucVu"),
                                rs.getString("TrangThai")
                            ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return danhSachNhanVien;
    }

    
    public String taoMaNhanVienMoi() {
        String maNVMoi = "NV001";
        String sql = "SELECT TOP 1 maNhanVien FROM NhanVien ORDER BY maNhanVien DESC";
        try (Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                String maNVCuoi = rs.getString("maNhanVien");
                int soHienTai = Integer.parseInt(maNVCuoi.substring(2));
                maNVMoi = String.format("NV%03d", soHienTai + 1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return maNVMoi;
    }
    
   
    public boolean kiemTraSoDienThoaiTonTai(String sdt, String maNVDangSua) throws SQLException {
        String sql = "SELECT COUNT(*) FROM NhanVien WHERE SoDienThoai = ? AND maNhanVien <> ?";
        try (PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, sdt);
            pstmt.setString(2, maNVDangSua == null ? "" : maNVDangSua); // Loại trừ mã đang sửa
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } 
        return false;
    }
    
   
    public boolean kiemTraCccdTonTai(String cccd, String maNVDangSua) throws SQLException {
        String sql = "SELECT COUNT(*) FROM NhanVien WHERE SoCCCD = ? AND maNhanVien <> ?";
        try (PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, cccd);
            pstmt.setString(2, maNVDangSua == null ? "" : maNVDangSua); // Loại trừ mã đang sửa
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } 
        return false;
    }
    
    /**
     * Kiểm tra sự tồn tại của Email (ngoại trừ nhân viên đang sửa)
     */
    public boolean kiemTraEmailTonTai(String email, String maNVDangSua) throws SQLException {
        String sql = "SELECT COUNT(*) FROM NhanVien WHERE Email = ? AND maNhanVien <> ?";
        try (PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, email);
            pstmt.setString(2, maNVDangSua == null ? "" : maNVDangSua); // Loại trừ mã đang sửa
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } 
        return false;
    }

 
    public List<String> layDanhSachMaNhanVien() {
        List<String> danhSach = new ArrayList<>();
        String sql = "SELECT maNhanVien FROM NhanVien ORDER BY maNhanVien";

        try (Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                danhSach.add(rs.getString("maNhanVien"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Lỗi khi lấy danh sách mã nhân viên: " + e.getMessage());
        }

        return danhSach;
    }

  
    public boolean kiemTraMaNhanVienTonTai(String maNhanVien) {
        String sql = "SELECT COUNT(*) FROM NhanVien WHERE maNhanVien = ?";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, maNhanVien);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }


    public String getEmailByMaNV(String maNV) {
        String email = null;
        String sql = "SELECT Email FROM NhanVien WHERE maNhanVien = ?";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, maNV);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    email = rs.getString("Email");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return email;
    }

    // Lấy nhân viên theo mã (maNhanVien)
    public NhanVien getById(String maNV) {
        if (maNV == null || maNV.isBlank()) {
            return null;
        }

        String sql = """
            SELECT maNhanVien, hoTen, ngaySinh, NgayVaoLam,
                   SoCCCD, GioiTinh, SoDienThoai, Email,
                   ChucVu, TrangThai
            FROM NhanVien
            WHERE maNhanVien = ?
        """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maNV);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    NhanVien nv = new NhanVien();
                    nv.setMaNhanVien(rs.getString("maNhanVien"));
                    nv.setHoTen(rs.getString("hoTen"));
                    nv.setNgaySinh(rs.getDate("ngaySinh"));
                    nv.setNgayVaoLam(rs.getDate("NgayVaoLam"));
                    nv.setSoCCCD(rs.getString("SoCCCD"));
                    nv.setGioiTinh(rs.getBoolean("GioiTinh"));
                    nv.setSoDienThoai(rs.getString("SoDienThoai"));
                    nv.setEmail(rs.getString("Email"));
                    nv.setChucVu(rs.getString("ChucVu"));
                    nv.setTrangThai(rs.getString("TrangThai"));
                    return nv;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null; // không tìm thấy
    }



}