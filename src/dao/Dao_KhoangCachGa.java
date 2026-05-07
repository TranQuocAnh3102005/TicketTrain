package dao;

import connect_database.DatabaseConnection;

import java.sql.*;

public class Dao_KhoangCachGa {

    private Connection connection;

    public Dao_KhoangCachGa() {
        // constructor rỗng
    }

    public Dao_KhoangCachGa(Connection connection) {
        this.connection = connection;
    }

    /**
     * ✅ Lấy connection mới (hoặc dùng lại connection có sẵn)
     */
    private Connection getConnection() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            return connection;
        }

        Connection conn = DatabaseConnection.getInstance().getConnection();
        if (conn == null || conn.isClosed()) {
            DatabaseConnection.getInstance().connect();
            conn = DatabaseConnection.getInstance().getConnection();
        }
        return conn;
    }

    /**
     * ✅ Lấy khoảng cách giữa 2 ga KHÔNG PHÂN BIỆT CHIỀU
     *  - Ưu tiên (maGaDi, maGaDen)
     *  - Nếu không có thì dùng (maGaDen, maGaDi)
     *  - Nếu không có luôn → trả 0
     */
    public double getKhoangCach(String maGaDi, String maGaDen) {
        double kc = 0;

        if (maGaDi == null || maGaDen == null) {
            return 0;
        }

        String sql = """
            SELECT KhoangCach 
            FROM KhoangCachGa 
            WHERE (maGaDi = ? AND maGaDen = ?)
               OR (maGaDi = ? AND maGaDen = ?)
        """;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // chiều thuận
            ps.setString(1, maGaDi);
            ps.setString(2, maGaDen);
            // chiều ngược
            ps.setString(3, maGaDen);
            ps.setString(4, maGaDi);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    kc = rs.getDouble("KhoangCach");
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi lấy khoảng cách ga: " + e.getMessage());
            e.printStackTrace();
        }

        // Log cho dễ debug
        if (kc <= 0) {
            System.err.println("⚠️ Không tìm thấy khoảng cách " 
                + maGaDi + " - " + maGaDen + " (cả 2 chiều) → trả về 0, sẽ dùng hệ số 1.0 ở ngoài");
        } else {
            System.out.println("✅ Khoảng cách " + maGaDi + " - " + maGaDen + " = " + kc + " km");
        }

        return kc;
    }
}
