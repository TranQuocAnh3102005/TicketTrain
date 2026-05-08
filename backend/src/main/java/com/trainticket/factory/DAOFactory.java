package com.trainticket.factory;

import com.trainticket.dao.*;

public class DAOFactory {

    private static final DAOFactory INSTANCE = new DAOFactory();

    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();
    private final NhanVienDAO nhanVienDAO = new NhanVienDAO();
    private final KhachHangDAO khachHangDAO = new KhachHangDAO();
    private final LichTrinhDAO lichTrinhDAO = new LichTrinhDAO();
    private final VeTauDAO veTauDAO = new VeTauDAO();
    private final HoaDonDAO hoaDonDAO = new HoaDonDAO();
    private final ChoNgoiDAO choNgoiDAO = new ChoNgoiDAO();
    private final ChuyenTauDAO chuyenTauDAO = new ChuyenTauDAO();
    private final GaTauDAO gaTauDAO = new GaTauDAO();
    private final TauDAO tauDAO = new TauDAO();
    private final ToaTauDAO toaTauDAO = new ToaTauDAO();
    private final LoaiTauDAO loaiTauDAO = new LoaiTauDAO();
    private final LoaiToaDAO loaiToaDAO = new LoaiToaDAO();
    private final LoaiVeDAO loaiVeDAO = new LoaiVeDAO();
    private final KhuyenMaiDAO khuyenMaiDAO = new KhuyenMaiDAO();
    private final ChiTietHoaDonDAO chiTietHoaDonDAO = new ChiTietHoaDonDAO();
    private final ChiTietLichTrinhDAO chiTietLichTrinhDAO = new ChiTietLichTrinhDAO();
    private final ChiTietTuyenDuongDAO chiTietTuyenDuongDAO = new ChiTietTuyenDuongDAO();
    private final KhoangCachGaDAO khoangCachGaDAO = new KhoangCachGaDAO();

    public static DAOFactory getInstance() { return INSTANCE; }

    public TaiKhoanDAO getTaiKhoanDAO() { return taiKhoanDAO; }
    public NhanVienDAO getNhanVienDAO() { return nhanVienDAO; }
    public KhachHangDAO getKhachHangDAO() { return khachHangDAO; }
    public LichTrinhDAO getLichTrinhDAO() { return lichTrinhDAO; }
    public VeTauDAO getVeTauDAO() { return veTauDAO; }
    public HoaDonDAO getHoaDonDAO() { return hoaDonDAO; }
    public ChoNgoiDAO getChoNgoiDAO() { return choNgoiDAO; }
    public ChuyenTauDAO getChuyenTauDAO() { return chuyenTauDAO; }
    public GaTauDAO getGaTauDAO() { return gaTauDAO; }
    public TauDAO getTauDAO() { return tauDAO; }
    public ToaTauDAO getToaTauDAO() { return toaTauDAO; }
    public LoaiTauDAO getLoaiTauDAO() { return loaiTauDAO; }
    public LoaiToaDAO getLoaiToaDAO() { return loaiToaDAO; }
    public LoaiVeDAO getLoaiVeDAO() { return loaiVeDAO; }
    public KhuyenMaiDAO getKhuyenMaiDAO() { return khuyenMaiDAO; }
    public ChiTietHoaDonDAO getChiTietHoaDonDAO() { return chiTietHoaDonDAO; }
    public ChiTietLichTrinhDAO getChiTietLichTrinhDAO() { return chiTietLichTrinhDAO; }
    public ChiTietTuyenDuongDAO getChiTietTuyenDuongDAO() { return chiTietTuyenDuongDAO; }
    public KhoangCachGaDAO getKhoangCachGaDAO() { return khoangCachGaDAO; }
}
