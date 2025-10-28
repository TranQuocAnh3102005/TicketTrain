package dao;

import connect_database.DatabaseConnection;
import entity.VeTau;

import java.sql.*;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Dao_VeTau {

    private Connection con;

    public Dao_VeTau() {
        con = DatabaseConnection.getInstance().getConnection();
    }
// này để hiển thị ve tàu vào chổ giao diện bán vé
    public Dao_VeTau(Connection conn) {
        this.con = conn;
    }

    
    /**
     * Đảm bảo connection luôn mở.
     */
    private Connection ensureOpen() throws SQLException {
        if (con == null || con.isClosed()) {
            DatabaseConnection.getInstance().connect();
            con = DatabaseConnection.getInstance().getConnection();
            System.out.println("🔁 VeTauDAO reconnected.");
        }
        return con;
    }

    /**
     * ✅ SỬA: Thêm cột NgaySinh vào INSERT
     */
    public boolean insertSimple(VeTau ve) {
        String sql = """
                INSERT INTO Ve (MaVe, MaKH, MaLichTrinh, MaLoaiVe, MaSoCho,
                                TenHanhKhach, SoCCCD, NgaySinh, TinhTrangVe, 
                                KhuHoi, GiaVe, GiaGiam)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try {
            Connection c = ensureOpen();
            System.out.println("💡 Đang ghi vé vào database: " + c.getCatalog());
            
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, ve.getMaVe());
                ps.setString(2, ve.getMaKH());
                ps.setString(3, ve.getMaLichTrinh());
                ps.setString(4, ve.getMaLoaiVe());
                ps.setString(5, ve.getMaSoCho());
                ps.setString(6, ve.getTenHanhKhach());
                ps.setString(7, ve.getSoCCCD());
                
                // ✅ Thêm NgaySinh (nếu null thì dùng ngày mặc định)
                if (ve.getNgaySinh() != null) {
                    ps.setDate(8, Date.valueOf(ve.getNgaySinh()));
                } else {
                    // Nếu không có ngày sinh, dùng ngày mặc định (01/01/2000)
                    ps.setDate(8, Date.valueOf(LocalDate.of(2000, 1, 1)));
                }
                
                ps.setString(9, ve.getTinhTrangVe() != null ? ve.getTinhTrangVe() : "Đã bán");
                ps.setBoolean(10, ve.isKhuHoi());
                ps.setBigDecimal(11, ve.getGiaVe());
                ps.setBigDecimal(12, ve.getGiaGiam());
                
                int result = ps.executeUpdate();
                if (result > 0) {
                    System.out.println("✅ Đã insert vé: " + ve.getMaVe() + " với ngày sinh: " + ve.getNgaySinh());
                }
                return result > 0;
            }
        } catch (SQLException e) {
            handleSqlError("VeTauDAO.insertSimple", e);
            return false;
        }
    }

    /**
     * Lấy số thứ tự tiếp theo cho MaVe theo định dạng VyyyyMMddXXXX.
     * @return Số thứ tự tiếp theo (ví dụ: 1 cho V202511280001)
     */
    public int getNextMaVeSequence() {
        String sql = "SELECT MAX(CAST(SUBSTRING(MaVe, 10, LEN(MaVe)) AS INT)) AS maxSeq FROM Ve WHERE MaVe LIKE ?";
        try {
            Connection c = ensureOpen();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                String prefix = "V" + new SimpleDateFormat("yyyyMMdd").format(new java.util.Date()) + "%";
                ps.setString(1, prefix);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt("maxSeq") + 1;
                    }
                }
            }
        } catch (SQLException e) {
            handleSqlError("VeTauDAO.getNextMaVeSequence", e);
        }
        return 1;
    }

    
    /**
     * Lấy toàn bộ vé tàu.
     */
    public List<VeTau> getAll() {
        List<VeTau> list = new ArrayList<>();
        String sql = """
                SELECT MaVe, MaKH, MaLichTrinh, MaLoaiVe, MaSoCho,
                       TenHanhKhach, SoCCCD, NgaySinh, TinhTrangVe,
                       KhuHoi, GiaVe, GiaGiam
                FROM Ve
                """;

        try {
            Connection c = ensureOpen();
            try (PreparedStatement ps = c.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            handleSqlError("VeTauDAO.getAll", e);
        }
        return list;
    }

    public VeTau getVeByMaVe(String maVe) {
        String sql = """
                SELECT MaVe, MaKH, MaLichTrinh, MaLoaiVe, MaSoCho,
                       TenHanhKhach, SoCCCD, NgaySinh, TinhTrangVe,
                       KhuHoi, GiaVe, GiaGiam
                FROM Ve
                WHERE MaVe = ?
                """;
        try {
            Connection c = ensureOpen();
            try (PreparedStatement pstmt = c.prepareStatement(sql)) {
                pstmt.setString(1, maVe);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        return mapRow(rs);
                    }
                }
            } catch (SQLException e) {
                handleSqlError("VeTauDAO.getVeByMaVe", e);
            }
        } catch (SQLException e) {
            handleSqlError("VeTauDAO.getVeByMaVe", e);
        }
        return null;
    }
    
    /**
     * Lấy danh sách vé theo mã khách hàng.
     */
    public List<VeTau> getByMaKH(String maKH) {
        List<VeTau> list = new ArrayList<>();
        String sql = """
                SELECT MaVe, MaKH, MaLichTrinh, MaLoaiVe, MaSoCho,
                       TenHanhKhach, SoCCCD, NgaySinh, TinhTrangVe,
                       KhuHoi, GiaVe, GiaGiam
                FROM Ve
                WHERE MaKH = ?
                """;

        try {
            Connection c = ensureOpen();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, maKH);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        list.add(mapRow(rs));
                    }
                }
            }
        } catch (SQLException e) {
            handleSqlError("VeTauDAO.getByMaKH", e);
        }
        return list;
    }

    /**
     * Lấy danh sách vé theo mã hóa đơn.
     */
    public List<VeTau> getByHoaDon(String maHD) {
        List<VeTau> list = new ArrayList<>();
        String sql = """
                SELECT v.MaVe, v.MaKH, v.MaLichTrinh, v.MaLoaiVe, v.MaSoCho,
                       v.TenHanhKhach, v.SoCCCD, v.NgaySinh, v.TinhTrangVe,
                       v.KhuHoi, v.GiaVe, v.GiaGiam
                FROM Ve v
                JOIN ChiTietHoaDon c ON v.MaVe = c.MaVe
                WHERE c.MaHD = ?
                """;

        try {
            Connection c = ensureOpen();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, maHD);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        list.add(mapRow(rs));
                    }
                }
            }
        } catch (SQLException e) {
            handleSqlError("VeTauDAO.getByHoaDon", e);
        }
        return list;
    }

    
    /**
     * ✅ Lấy thông tin chi tiết vé (kèm lịch trình, ga, loại vé) để phục vụ đổi vé.
     */
    /**
     * ✅ Phương thức chuyên dùng cho phần "Đổi Vé"
     * Trả về đối tượng VeTau (đầy đủ thông tin hiển thị trên giao diện Đổi Vé)
     */
    public VeTau getChiTietVeForDoiVe(String maVe) {
        String sql = """
            SELECT v.MaVe, v.MaKH, v.MaLichTrinh, v.MaLoaiVe, v.MaSoCho,
                   v.TenHanhKhach, v.SoCCCD, v.NgaySinh, v.TinhTrangVe,
                   v.KhuHoi, v.GiaVe, v.GiaGiam,
                   gd.TenGa AS TenGaDi, gden.TenGa AS TenGaDen,
                   lt.ThoiGianKhoiHanh, lt.ThoiGianDuKienDen,
                   lv.TenLoaiVe
            FROM Ve v
            JOIN LichTrinh lt ON v.MaLichTrinh = lt.MaLichTrinh
            JOIN GaTau gd ON lt.GaDi = gd.MaGa
            JOIN GaTau gden ON lt.GaDen = gden.MaGa
            JOIN LoaiVe lv ON v.MaLoaiVe = lv.MaLoaiVe
            WHERE v.MaVe = ?
        """;

        try {
            Connection c = ensureOpen();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, maVe);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        VeTau ve = mapRow(rs); // tái sử dụng mapper gốc

                        // 💡 Thêm thông tin phụ qua Map (nếu cần hiển thị ở giao diện)
                        // Bạn có thể in ra để kiểm tra
                        System.out.println("🔍 Chi tiết vé cho đổi vé:");
                        System.out.println(" - Mã vé: " + ve.getMaVe());
                        System.out.println(" - Tên hành khách: " + ve.getTenHanhKhach());
                        System.out.println(" - Ga đi: " + rs.getString("TenGaDi"));
                        System.out.println(" - Ga đến: " + rs.getString("TenGaDen"));
                        System.out.println(" - Loại vé: " + rs.getString("TenLoaiVe"));
                        System.out.println(" - Giờ đi: " + rs.getTimestamp("ThoiGianKhoiHanh"));
                        System.out.println(" - Giờ đến: " + rs.getTimestamp("ThoiGianDuKienDen"));

                        return ve;
                    }
                }
            }
        } catch (SQLException e) {
            handleSqlError("VeTauDAO.getChiTietVeForDoiVe", e);
        }
        return null;
    }

    
    /**
     * ✅ Cập nhật thông tin vé sau khi đổi (chuyên dùng cho Panel Đổi Vé)
     * Cập nhật mã lịch trình, mã chỗ, giá vé và tình trạng vé.
     */
    public boolean updateVeSauKhiDoiVe(VeTau ve) {
        String sql = """
            UPDATE Ve
            SET MaLichTrinh = ?, MaSoCho = ?, GiaVe = ?, TinhTrangVe = N'Đã đổi'
            WHERE MaVe = ?
        """;
        try {
            Connection c = ensureOpen();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, ve.getMaLichTrinh());
                ps.setString(2, ve.getMaSoCho());
                ps.setBigDecimal(3, ve.getGiaVe());
                ps.setString(4, ve.getMaVe());
                int result = ps.executeUpdate();
                if (result > 0) {
                    System.out.println("✅ Đã cập nhật vé đổi thành công: " + ve.getMaVe());
                    return true;
                }
            }
        } catch (SQLException e) {
            handleSqlError("VeTauDAO.updateVeSauKhiDoiVe", e);
        }
        return false;
    }

    
    
    /**
     * Đếm số vé đã bán theo lịch trình (không tính vé đã hủy).
     */
    public int getSoldByLichTrinh(String maLichTrinh) {
        int sold = 0;
        String sql = "SELECT COUNT(*) FROM Ve WHERE maLichTrinh = ? AND TinhTrangVe != N'Đã hủy'";
        
        try {
            Connection c = ensureOpen();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, maLichTrinh);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        sold = rs.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi truy vấn VeTauDAO.getSoldByLichTrinh: " + e.getMessage());
        }
        return sold;
    }

    /**
     * Kiểm tra chỗ ngồi đã được bán chưa.
     */
    public boolean isChoSold(String maLichTrinh, String maChoNgoi) {
        boolean sold = false;
        String sql = """
                SELECT COUNT(*) AS Count
                FROM Ve
                WHERE maLichTrinh = ? AND maSoCho = ? AND TinhTrangVe != N'Đã hủy'
                """;
        try {
            Connection c = ensureOpen();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, maLichTrinh);
                ps.setString(2, maChoNgoi);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        sold = rs.getInt("Count") > 0;
                    }
                }
            }
        } catch (SQLException e) {
            handleSqlError("VeTauDAO.isChoSold", e);
        }
        return sold;
    }

    /**
     * Đóng connection khi không dùng nữa.
     */
    public void close() {
        try {
            if (con != null && !con.isClosed()) {
                con.close();
                System.out.println("🔒 VeTauDAO connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi đóng kết nối VeTauDAO: " + e.getMessage());
        }
    }

    // =======================
    // HÀM HỖ TRỢ
    // =======================

    /** Chuyển đổi 1 dòng ResultSet thành đối tượng VeTau */
    private VeTau mapRow(ResultSet rs) throws SQLException {
        Date d = rs.getDate("NgaySinh");
        LocalDate ngaySinh = (d != null) ? d.toLocalDate() : null;

        return new VeTau(
                rs.getString("MaVe"),
                rs.getString("MaKH"),
                rs.getString("MaLichTrinh"),
                rs.getString("MaLoaiVe"),
                rs.getString("MaSoCho"),
                rs.getString("TenHanhKhach"),
                rs.getString("SoCCCD"),
                ngaySinh,
                rs.getString("TinhTrangVe"),
                rs.getBoolean("KhuHoi"),
                rs.getBigDecimal("GiaVe"),
                rs.getBigDecimal("GiaGiam")
        );
    }

    /** Ghi log và xử lý reconnect nếu cần */
    private void handleSqlError(String methodName, SQLException e) {
        String msg = e.getMessage() != null ? e.getMessage().toLowerCase() : "";
        if (msg.contains("connection is closed") || msg.contains("the connection is closed")) {
            System.err.println("⚠️ " + methodName + ": Connection closed, reconnecting...");
            try {
                DatabaseConnection.getInstance().connect();
                con = DatabaseConnection.getInstance().getConnection();
            } catch (SQLException e2) {
                System.err.println("❌ " + methodName + " reconnect failed: " + e2.getMessage());
            }
        } else {
            System.err.println("❌ Lỗi khi truy vấn " + methodName + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
}