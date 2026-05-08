package com.trainticket.factory;

import com.trainticket.service.*;

public class ServiceFactory {

    private static final ServiceFactory INSTANCE = new ServiceFactory();
    private final DAOFactory df = DAOFactory.getInstance();

    private final TaiKhoanService taiKhoanService = new TaiKhoanService(df.getTaiKhoanDAO());
    private final NhanVienService nhanVienService = new NhanVienService(df.getNhanVienDAO());
    private final KhachHangService khachHangService = new KhachHangService(df.getKhachHangDAO());
    private final LichTrinhService lichTrinhService = new LichTrinhService(df.getLichTrinhDAO());
    private final VeTauService veTauService = new VeTauService(df.getVeTauDAO());
    private final HoaDonService hoaDonService = new HoaDonService(df.getHoaDonDAO());
    private final ChoNgoiService choNgoiService = new ChoNgoiService(df.getChoNgoiDAO());
    private final ChuyenTauService chuyenTauService = new ChuyenTauService(df.getChuyenTauDAO());
    private final GaTauService gaTauService = new GaTauService(df.getGaTauDAO());
    private final TauService tauService = new TauService(df.getTauDAO());
    private final ToaTauService toaTauService = new ToaTauService(df.getToaTauDAO());
    private final LoaiTauService loaiTauService = new LoaiTauService(df.getLoaiTauDAO());
    private final LoaiToaService loaiToaService = new LoaiToaService(df.getLoaiToaDAO());
    private final LoaiVeService loaiVeService = new LoaiVeService(df.getLoaiVeDAO());
    private final KhuyenMaiService khuyenMaiService = new KhuyenMaiService(df.getKhuyenMaiDAO());
    private final ChiTietHoaDonService chiTietHoaDonService = new ChiTietHoaDonService(df.getChiTietHoaDonDAO());
    private final ChiTietLichTrinhService chiTietLichTrinhService = new ChiTietLichTrinhService(df.getChiTietLichTrinhDAO());
    private final ChiTietTuyenDuongService chiTietTuyenDuongService = new ChiTietTuyenDuongService(df.getChiTietTuyenDuongDAO());
    private final KhoangCachGaService khoangCachGaService = new KhoangCachGaService(df.getKhoangCachGaDAO());

    public static ServiceFactory getInstance() { return INSTANCE; }

    public TaiKhoanService getTaiKhoanService() { return taiKhoanService; }
    public NhanVienService getNhanVienService() { return nhanVienService; }
    public KhachHangService getKhachHangService() { return khachHangService; }
    public LichTrinhService getLichTrinhService() { return lichTrinhService; }
    public VeTauService getVeTauService() { return veTauService; }
    public HoaDonService getHoaDonService() { return hoaDonService; }
    public ChoNgoiService getChoNgoiService() { return choNgoiService; }
    public ChuyenTauService getChuyenTauService() { return chuyenTauService; }
    public GaTauService getGaTauService() { return gaTauService; }
    public TauService getTauService() { return tauService; }
    public ToaTauService getToaTauService() { return toaTauService; }
    public LoaiTauService getLoaiTauService() { return loaiTauService; }
    public LoaiToaService getLoaiToaService() { return loaiToaService; }
    public LoaiVeService getLoaiVeService() { return loaiVeService; }
    public KhuyenMaiService getKhuyenMaiService() { return khuyenMaiService; }
    public ChiTietHoaDonService getChiTietHoaDonService() { return chiTietHoaDonService; }
    public ChiTietLichTrinhService getChiTietLichTrinhService() { return chiTietLichTrinhService; }
    public ChiTietTuyenDuongService getChiTietTuyenDuongService() { return chiTietTuyenDuongService; }
    public KhoangCachGaService getKhoangCachGaService() { return khoangCachGaService; }
}
