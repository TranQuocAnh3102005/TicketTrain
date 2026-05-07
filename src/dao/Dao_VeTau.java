package dao;

import connect_database.DatabaseConnection;
import entity.VeTau;

import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Dao_VeTau {

    private Connection con;

    public Dao_VeTau() {
        con = DatabaseConnection.getInstance().getConnection();
    }

    // Dùng trong giao diện bán vé
    public Dao_VeTau(Connection conn) {
        this.con = conn;
    }

    /** Đảm bảo connection luôn mở. */
    private Connection ensureOpen() throws SQLException {
        if (con == null || con.isClosed()) {
            DatabaseConnection.getInstance().connect();
            con = DatabaseConnection.getInstance().getConnection();
            System.out.println("🔁 VeTauDAO reconnected.");
        }
        return con;
    }
    
    public static String generateMaVe(int sequence) {
        String datePart = new java.text.SimpleDateFormat("yyyyMMdd").format(new java.util.Date());
        return "V" + datePart + String.format("%05d", sequence);
    }


    /** ✅ Insert vé (đã bỏ NgaySinh) */
    public boolean insertSimple(VeTau ve) {
    	String sql = """
    	        INSERT INTO Ve (MaVe, MaKH, MaLichTrinh, MaLoaiVe, MaSoCho,
    	                        TenHanhKhach, SoCCCD, TinhTrangVe, 
    	                        KhuHoi, GiaVe, GiaGiam, MaHD)
    	        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
    	        """;

        try {
            Connection c = ensureOpen();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, ve.getMaVe());
                ps.setString(2, ve.getMaKH());
                ps.setString(3, ve.getMaLichTrinh());
                ps.setString(4, ve.getMaLoaiVe());
                ps.setString(5, ve.getMaSoCho());
                ps.setString(6, ve.getTenHanhKhach());
                ps.setString(7, ve.getSoCCCD());
                ps.setString(8, ve.getTinhTrangVe() != null ? ve.getTinhTrangVe() : "Đã bán");
                ps.setBoolean(9, ve.isKhuHoi());
                ps.setBigDecimal(10, ve.getGiaVe());
                ps.setBigDecimal(11, ve.getGiaGiam());
                // 🆕 GÁN MAHD CHO VÉ
                String maHD = ve.getMaHD();
                if (maHD == null || maHD.trim().isEmpty()) {
                    ps.setNull(12, java.sql.Types.VARCHAR);  // nếu sau này có vé chưa gắn HĐ
                } else {
                    ps.setString(12, maHD);
                }
                int result = ps.executeUpdate();
                if (result > 0)
                    System.out.println("✅ Đã insert vé: " + ve.getMaVe());
                return result > 0;
            }
        } catch (SQLException e) {
            handleSqlError("VeTauDAO.insertSimple", e);
            return false;
        }
    }

    /** Lấy số thứ tự tiếp theo cho MaVe theo định dạng VyyyyMMddXXXXX */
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

    /** Lấy toàn bộ vé tàu (đã bỏ NgaySinh) */
    public List<VeTau> getAll() {
        List<VeTau> list = new ArrayList<>();
        String sql = """
                SELECT MaVe, MaKH, MaLichTrinh, MaLoaiVe, MaSoCho,
                       TenHanhKhach, SoCCCD, TinhTrangVe,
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
    
    /** Lấy 30 vé mới nhất (mã vé lớn hơn = mới hơn) */
    /** Lấy 30 vé mới bán nhất (dựa theo NgayLapHoaDon của HóaĐơn) */
    public List<VeTau> getTop30VeMoiBan() {
        List<VeTau> list = new ArrayList<>();

        String sql = """
            SELECT TOP 30
                v.MaVe, v.MaKH, v.MaLichTrinh, v.MaLoaiVe, v.MaSoCho,
                v.TenHanhKhach, v.SoCCCD, v.TinhTrangVe,
                v.KhuHoi, v.GiaVe, v.GiaGiam
            FROM Ve v
            JOIN ChiTietHoaDon ct ON ct.MaVe = v.MaVe
            JOIN HoaDon h ON h.MaHD = ct.MaHD
            ORDER BY
                h.NgayLapHoaDon DESC,
                h.MaHD DESC,
                v.MaVe DESC
            """;

        try {
            Connection c = ensureOpen();
            try (PreparedStatement ps = c.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    list.add(mapRow(rs)); // mapRow của bạn đang map đúng các cột của Ve
                }
            }
        } catch (SQLException e) {
            handleSqlError("VeTauDAO.getTop30VeMoiBan", e);
        }

        return list;
    }



    /** Lấy vé theo mã vé */
    public VeTau getVeByMaVe(String maVe) {
        String sql = """
                SELECT MaVe, MaKH, MaLichTrinh, MaLoaiVe, MaSoCho,
                       TenHanhKhach, SoCCCD, TinhTrangVe,
                       KhuHoi, GiaVe, GiaGiam
                FROM Ve
                WHERE MaVe = ?
                """;
        try {
            Connection c = ensureOpen();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, maVe);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            handleSqlError("VeTauDAO.getVeByMaVe", e);
        }
        return null;
    }

    /** Lấy danh sách vé theo mã khách hàng */
    public List<VeTau> getByMaKH(String maKH) {
        List<VeTau> list = new ArrayList<>();
        String sql = """
                SELECT MaVe, MaKH, MaLichTrinh, MaLoaiVe, MaSoCho,
                       TenHanhKhach, SoCCCD, TinhTrangVe,
                       KhuHoi, GiaVe, GiaGiam
                FROM Ve
                WHERE MaKH = ?
                """;
        try {
            Connection c = ensureOpen();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, maKH);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            handleSqlError("VeTauDAO.getByMaKH", e);
        }
        return list;
    }
    
 // Dao_VeTau.java
    /** ✅ KEY FIX: Lấy Set mã chỗ (maSoCho) đã bán/đổi/đặt theo MÃ LỊCH TRÌNH */
 // Dao_VeTau.java
    /** ✅ KEY FIX: Lấy Set mã chỗ (maSoCho) đã bán/đổi/đặt/đang giữ theo MÃ LỊCH TRÌNH */
    /** ✅ Lấy Set mã chỗ (maSoCho) đang chiếm theo MÃ LỊCH TRÌNH (KHÔNG tính 'Đã đổi') */
    public Set<String> getSoldSeatIdsByLichTrinh(String maLichTrinh) {
        Set<String> sold = new HashSet<>();
        if (maLichTrinh == null || maLichTrinh.trim().isEmpty()) return sold;

        String sql = """
            SELECT MaSoCho
            FROM Ve
            WHERE MaLichTrinh = ?
              AND TinhTrangVe IN (N'Đã bán', N'Đã đặt', N'Đang giữ')
        """;

        try {
            Connection c = ensureOpen();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, maLichTrinh.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String maSoCho = rs.getString("MaSoCho");
                        if (maSoCho != null) sold.add(maSoCho.trim());
                    }
                }
            }
        } catch (SQLException e) {
            handleSqlError("VeTauDAO.getSoldSeatIdsByLichTrinh", e);
        }

        return sold;
    }



    /** Lấy danh sách vé theo mã hóa đơn */
    public List<VeTau> getByHoaDon(String maHD) {
        List<VeTau> list = new ArrayList<>();
        String sql = """
                SELECT v.MaVe, v.MaKH, v.MaLichTrinh, v.MaLoaiVe, v.MaSoCho,
                       v.TenHanhKhach, v.SoCCCD, v.TinhTrangVe,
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
                    while (rs.next()) list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            handleSqlError("VeTauDAO.getByHoaDon", e);
        }
        return list;
    }
    
    
 // Thêm vào class Dao_VeTau
    public boolean upsertHoldSeat(VeTau ve) {
        if (ve == null) return false;
        if (ve.getMaLichTrinh() == null || ve.getMaLichTrinh().trim().isEmpty()) return false;
        if (ve.getMaSoCho() == null || ve.getMaSoCho().trim().isEmpty()) return false;

        String maLichTrinh = ve.getMaLichTrinh().trim();
        String maSoCho = ve.getMaSoCho().trim();

        // ✅ BỎ 'Đã đổi' -> vé đã đổi coi như hủy/trả, không chiếm ghế
        String sqlCheckOccupied = """
            SELECT TOP 1 TinhTrangVe
            FROM Ve
            WHERE MaLichTrinh = ?
              AND MaSoCho = ?
              AND TinhTrangVe IN (N'Đã bán', N'Đã đặt')
        """;

        String sqlCheckHold = """
            SELECT TOP 1 MaVe
            FROM Ve
            WHERE MaLichTrinh = ?
              AND MaSoCho = ?
              AND TinhTrangVe = N'Đang giữ'
              AND MaHD IS NULL
        """;

        String sqlUpdateHold = """
            UPDATE Ve
            SET MaKH = ?,
                MaLoaiVe = ?,
                TenHanhKhach = ?,
                SoCCCD = ?,
                TinhTrangVe = N'Đang giữ',
                KhuHoi = ?,
                GiaVe = ?,
                GiaGiam = ?,
                MaHD = NULL
            WHERE MaVe = ?
        """;

        try {
            Connection c = ensureOpen();

            // 1) Nếu đã bán/đặt => không cho giữ
            try (PreparedStatement ps = c.prepareStatement(sqlCheckOccupied)) {
                ps.setString(1, maLichTrinh);
                ps.setString(2, maSoCho);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("❌ Ghế đã bị chiếm (bán/đặt): " + maLichTrinh + " - " + maSoCho);
                        return false;
                    }
                }
            }

            // 2) Nếu đã có hold => update
            String maVeHold = null;
            try (PreparedStatement ps = c.prepareStatement(sqlCheckHold)) {
                ps.setString(1, maLichTrinh);
                ps.setString(2, maSoCho);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) maVeHold = rs.getString("MaVe");
                }
            }

            if (maVeHold != null && !maVeHold.trim().isEmpty()) {
                try (PreparedStatement ps = c.prepareStatement(sqlUpdateHold)) {
                    ps.setString(1, ve.getMaKH());
                    ps.setString(2, ve.getMaLoaiVe());
                    ps.setString(3, ve.getTenHanhKhach());
                    ps.setString(4, ve.getSoCCCD());
                    ps.setBoolean(5, ve.isKhuHoi());
                    ps.setBigDecimal(6, ve.getGiaVe());
                    ps.setBigDecimal(7, ve.getGiaGiam());
                    ps.setString(8, maVeHold.trim());

                    int n = ps.executeUpdate();
                    if (n > 0) {
                        System.out.println("✅ Update giữ ghế: " + maLichTrinh + " - " + maSoCho + " (MaVe=" + maVeHold + ")");
                        return true;
                    }
                    return false;
                }
            }

            // 3) Chưa có hold => insert vé mới trạng thái Đang giữ
            ve.setTinhTrangVe("Đang giữ");
            ve.setMaHD(null);

            // Tạo MaVe nếu chưa có
            if (ve.getMaVe() == null || ve.getMaVe().trim().isEmpty()) {
                int seq = getNextMaVeSequence();
                ve.setMaVe(generateMaVe(seq));
            }

            return insertSimple(ve);

        } catch (SQLException e) {
            handleSqlError("VeTauDAO.upsertHoldSeat", e);
            return false;
        }
    }

    

    /** Lấy chi tiết vé (cho đổi vé) */
    public VeTau getChiTietVeForDoiVe(String maVe) {
        String sql = """
            SELECT v.MaVe, v.MaKH, v.MaLichTrinh, v.MaLoaiVe, v.MaSoCho,
                   v.TenHanhKhach, v.SoCCCD, v.TinhTrangVe,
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
                        VeTau ve = mapRow(rs);
                        System.out.println("🔍 Chi tiết vé đổi: " + ve.getMaVe());
                        return ve;
                    }
                }
            }
        } catch (SQLException e) {
            handleSqlError("VeTauDAO.getChiTietVeForDoiVe", e);
        }
        return null;
    }

    /** Cập nhật vé sau khi đổi vé */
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
                if (result > 0)
                    System.out.println("✅ Cập nhật vé đổi: " + ve.getMaVe());
                return result > 0;
            }
        } catch (SQLException e) {
            handleSqlError("VeTauDAO.updateVeSauKhiDoiVe", e);
        }
        return false;
    }

    /** Đếm số vé đã bán theo lịch trình */
    /** Đếm số vé còn chiếm chỗ theo lịch trình */
    /** Đếm số vé đang chiếm chỗ theo lịch trình (KHÔNG tính 'Đã đổi') */
    public int getSoldByLichTrinh(String maLichTrinh) {
        String sql = """
            SELECT COUNT(*)
            FROM Ve
            WHERE MaLichTrinh = ?
              AND TinhTrangVe IN (N'Đã bán', N'Đã đặt', N'Đang giữ')
        """;

        try {
            Connection c = ensureOpen();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, maLichTrinh);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            handleSqlError("VeTauDAO.getSoldByLichTrinh", e);
        }
        return 0;
    }



    /** Kiểm tra chỗ ngồi đã được bán chưa */
    /** Kiểm tra chỗ ngồi đã được bán/đổi chưa (ghế đang bị chiếm) */
    /** Kiểm tra chỗ ngồi đang bị chiếm (KHÔNG tính 'Đã đổi') */
    public boolean isChoSold(String maLichTrinh, String maChoNgoi) {
        String sql = """
            SELECT COUNT(*) AS Count
            FROM Ve
            WHERE MaLichTrinh = ?
              AND MaSoCho = ?
              AND TinhTrangVe IN (N'Đã bán', N'Đã đặt', N'Đang giữ')
        """;

        try {
            Connection c = ensureOpen();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, maLichTrinh);
                ps.setString(2, maChoNgoi);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() && rs.getInt("Count") > 0;
                }
            }
        } catch (SQLException e) {
            handleSqlError("VeTauDAO.isChoSold", e);
        }
        return false;
    }



    /** Đóng connection */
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

    // ======================= HỖ TRỢ =======================
    private VeTau mapRow(ResultSet rs) throws SQLException {
        return new VeTau(
                rs.getString("MaVe"),
                rs.getString("MaKH"),
                rs.getString("MaLichTrinh"),
                rs.getString("MaLoaiVe"),
                rs.getString("MaSoCho"),
                rs.getString("TenHanhKhach"),
                rs.getString("SoCCCD"),
                rs.getString("TinhTrangVe"),
                rs.getBoolean("KhuHoi"),
                rs.getBigDecimal("GiaVe"),
                rs.getBigDecimal("GiaGiam")
        );
    }

    private void handleSqlError(String methodName, SQLException e) {
        String msg = e.getMessage() != null ? e.getMessage().toLowerCase() : "";
        if (msg.contains("connection is closed")) {
            System.err.println("⚠️ " + methodName + ": Connection closed, reconnecting...");
            try {
                DatabaseConnection.getInstance().connect();
                con = DatabaseConnection.getInstance().getConnection();
            } catch (SQLException e2) {
                System.err.println("❌ " + methodName + " reconnect failed: " + e2.getMessage());
            }
        } else {
            System.err.println("❌ Lỗi khi truy vấn " + methodName + ": " + e.getMessage());
        }
    }
}
