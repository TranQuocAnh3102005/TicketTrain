package dao;

import entity.ChoNgoi;
import java.sql.*;
import java.util.*;

import connect_database.DatabaseConnection;

public class Dao_GiaChoNgoi {
    private Connection con;

    public Dao_GiaChoNgoi() {
        con = DatabaseConnection.getInstance().getConnection(); // dùng singleton kết nối của bạn
    }

    // ====== LẤY TẤT CẢ CHỖ NGỒI ======
    public List<ChoNgoi> getAll() {
        List<ChoNgoi> ds = new ArrayList<>();
        try {
            String sql = "SELECT * FROM ChoNgoi";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                ChoNgoi c = new ChoNgoi(
                    rs.getString("MaChoNgoi"),
                    rs.getInt("Tang"),
                    rs.getInt("Khoang"),
                    rs.getString("Toa"),
                    rs.getInt("SoGhe"),
                    rs.getString("MaLoaiToa"), // alias cho loaiChoNgoi
                    rs.getString("TrangThaiCho"),
                    rs.getDouble("GiaChoNgoi")
                );
                ds.add(c);
            }
            rs.close();
            st.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return ds;
    }

    // ====== CẬP NHẬT GIÁ MỘT GHẾ ======
    public boolean updateGia(String maChoNgoi, double giaMoi) {
        try {
            PreparedStatement ps = con.prepareStatement(
                "UPDATE ChoNgoi SET GiaChoNgoi = ? WHERE MaChoNgoi = ?");
            ps.setDouble(1, giaMoi);
            ps.setString(2, maChoNgoi);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // ====== CẬP NHẬT GIÁ HÀNG LOẠT THEO LOẠI TOA ======
    public int updateGiaTheoLoai(String loaiToa, double tyLe) {
        try {
            PreparedStatement ps = con.prepareStatement(
                "UPDATE ChoNgoi SET GiaChoNgoi = GiaChoNgoi * ? WHERE MaLoaiToa = ?");
            ps.setDouble(1, tyLe);
            ps.setString(2, loaiToa);
            return ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }
}
