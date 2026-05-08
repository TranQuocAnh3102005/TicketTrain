package com.trainticket.servlet;

import com.trainticket.dao.*;
import com.trainticket.entity.*;
import com.trainticket.factory.DAOFactory;
import com.trainticket.factory.ServiceFactory;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class SwingApiServlet extends BaseServlet {

    private final LichTrinhDAO lichTrinhDao;
    private final VeTauDAO veTauDao;
    private final ChoNgoiDAO choNgoiDao;
    private final HoaDonDAO hoaDonDao;
    private final KhachHangDAO khachHangDao;
    private final NhanVienDAO nhanVienDao;
    private final TaiKhoanDAO taiKhoanDao;
    private final ChiTietTuyenDuongDAO chiTietTuyenDuongDao;
    private final KhuyenMaiDAO khuyenMaiDao;
    private final ChuyenTauDAO chuyenTauDao;

    public SwingApiServlet(ServiceFactory sf) {
        DAOFactory df = DAOFactory.getInstance();
        this.lichTrinhDao = df.getLichTrinhDAO();
        this.veTauDao = df.getVeTauDAO();
        this.choNgoiDao = df.getChoNgoiDAO();
        this.hoaDonDao = df.getHoaDonDAO();
        this.khachHangDao = df.getKhachHangDAO();
        this.nhanVienDao = df.getNhanVienDAO();
        this.taiKhoanDao = df.getTaiKhoanDAO();
        this.chiTietTuyenDuongDao = df.getChiTietTuyenDuongDAO();
        this.khuyenMaiDao = df.getKhuyenMaiDAO();
        this.chuyenTauDao = df.getChuyenTauDAO();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String seg0 = seg(req, 0), seg1 = seg(req, 1), seg2 = seg(req, 2);

        // ── lich-trinh ──────────────────────────────────────────────────────
        if ("lich-trinh".equals(seg0)) {
            if ("today".equals(seg1)) {
                writeJson(resp, lichTrinhDao.findToday()); return;
            }
            if ("by-ga".equals(seg1)) {
                writeJson(resp, lichTrinhDao.findByGa(req.getParameter("gaA"), req.getParameter("gaB"))); return;
            }
            if ("by-ga-ngay".equals(seg1)) {
                LocalDate ngay = LocalDate.parse(req.getParameter("ngay"));
                writeJson(resp, lichTrinhDao.findByGaAndNgay(req.getParameter("gaA"), req.getParameter("gaB"), ngay)); return;
            }
            if (seg1 != null && "cung-ngay-cung-tuyen".equals(seg2)) {
                writeJson(resp, lichTrinhDao.findCungNgayCungTuyen(seg1)); return;
            }
            if ("tau-active".equals(seg1)) {
                writeJson(resp, lichTrinhDao.findMaTauActive()); return;
            }
            if ("tau-chua-lich".equals(seg1)) {
                writeJson(resp, lichTrinhDao.findTauChuaCoLich()); return;
            }
            if ("chuyen-tau-active".equals(seg1)) {
                writeJson(resp, lichTrinhDao.findMaChuyenTauActive()); return;
            }
            if ("check-trung".equals(seg1)) {
                LocalDateTime dt = LocalDateTime.parse(req.getParameter("tgKH"));
                writeJson(resp, lichTrinhDao.isTrungThoiDiem(req.getParameter("maTau"), dt)); return;
            }
            if ("check-trung-exclude".equals(seg1)) {
                LocalDateTime dt = LocalDateTime.parse(req.getParameter("tgKH"));
                writeJson(resp, lichTrinhDao.isTrungThoiDiemExclude(req.getParameter("maTau"), dt, req.getParameter("maLT"))); return;
            }
            if ("check-trung-chuyen".equals(seg1)) {
                LocalDateTime dt = LocalDateTime.parse(req.getParameter("tgKH"));
                writeJson(resp, lichTrinhDao.isTrungChuyenTau(req.getParameter("maTau"), req.getParameter("maChuyenTau"), dt)); return;
            }
            if (seg1 != null && "ga-info".equals(seg2)) {
                lichTrinhDao.findById(seg1).ifPresentOrElse(lt -> {
                    Map<String, String> m = new HashMap<>();
                    if (lt.getChuyenTau() != null) {
                        GaTau gaDi = lt.getChuyenTau().getGaDi(), gaDen = lt.getChuyenTau().getGaDen();
                        m.put("gaDi", gaDi != null ? gaDi.getTenGa() : "");
                        m.put("gaDen", gaDen != null ? gaDen.getTenGa() : "");
                    }
                    try { writeJson(resp, m); } catch (IOException ex) { throw new RuntimeException(ex); }
                }, () -> { try { writeJson(resp, Map.of("gaDi", "", "gaDen", "")); } catch (IOException ex) { throw new RuntimeException(ex); } });
                return;
            }
        }

        // ── ve-tau ──────────────────────────────────────────────────────────
        if ("ve-tau".equals(seg0)) {
            if (seg1 != null && "sold-seats".equals(seg1) && seg2 != null) {
                // path: /ve-tau/sold-seats/{maLT}
                writeJson(resp, veTauDao.findSoldSeatIds(seg2)); return;
            }
            if (seg1 != null && "sold-count".equals(seg1) && seg2 != null) {
                writeJson(resp, veTauDao.countSold(seg2)); return;
            }
            if ("check-cho-sold".equals(seg1)) {
                writeJson(resp, veTauDao.isChoSold(req.getParameter("maLT"), req.getParameter("maCho"))); return;
            }
            if ("top30".equals(seg1)) {
                writeJson(resp, veTauDao.findTop30MoiBan()); return;
            }
            if ("generate-seq".equals(seg1)) {
                String prefix = "V" + LocalDate.now().toString().replace("-", "");
                Integer max = veTauDao.findMaxSeq(prefix);
                writeJson(resp, (max == null ? 0 : max) + 1); return;
            }
        }

        // ── cho-ngoi ────────────────────────────────────────────────────────
        // (only PATCH endpoints for cho-ngoi in SwingApiController, handled in doPost/doPatch)

        // ── hoa-don ─────────────────────────────────────────────────────────
        if ("hoa-don".equals(seg0)) {
            if ("generate-ma".equals(seg1)) {
                List<HoaDon> all = hoaDonDao.findAll();
                int next = all.stream().map(h -> { try { return Integer.parseInt(h.getMaHD().replaceAll("[^0-9]", "")); } catch (Exception e) { return 0; } })
                        .max(Integer::compareTo).orElse(0) + 1;
                writeJson(resp, String.format("HD%05d", next)); return;
            }
            if ("search".equals(seg1)) {
                String kw = req.getParameter("keyword").toLowerCase();
                writeJson(resp, hoaDonDao.findAll().stream().filter(h ->
                    h.getMaHD().toLowerCase().contains(kw)
                    || (h.getKhachHang() != null && h.getKhachHang().getMaKH().toLowerCase().contains(kw))
                    || (h.getKhachHang() != null && h.getKhachHang().getTenKH().toLowerCase().contains(kw))
                ).collect(Collectors.toList())); return;
            }
            if ("by-ve".equals(seg1) && seg2 != null) {
                veTauDao.findById(seg2).filter(v -> v.getHoaDon() != null).ifPresentOrElse(
                    v -> { try { writeJson(resp, v.getHoaDon()); } catch (IOException ex) { throw new RuntimeException(ex); } },
                    () -> { try { writeError(resp, 404, "Not found"); } catch (IOException ex) { throw new RuntimeException(ex); } });
                return;
            }
        }

        // ── khach-hang ──────────────────────────────────────────────────────
        if ("khach-hang".equals(seg0)) {
            if ("generate-ma".equals(seg1)) {
                List<KhachHang> all = khachHangDao.findAll();
                int next = all.stream().map(k -> { try { return Integer.parseInt(k.getMaKH().replaceAll("[^0-9]", "")); } catch (Exception e) { return 0; } })
                        .max(Integer::compareTo).orElse(0) + 1;
                writeJson(resp, String.format("KH%05d", next)); return;
            }
            if ("search".equals(seg1)) {
                String kw = req.getParameter("keyword").toLowerCase();
                writeJson(resp, khachHangDao.findAll().stream().filter(k ->
                    (k.getSoCCCD() != null && k.getSoCCCD().contains(kw)) || k.getTenKH().toLowerCase().contains(kw)
                ).collect(Collectors.toList())); return;
            }
        }

        // ── nhan-vien ───────────────────────────────────────────────────────
        if ("nhan-vien".equals(seg0)) {
            if ("generate-ma".equals(seg1)) {
                List<NhanVien> all = nhanVienDao.findAll();
                int next = all.stream().map(n -> { try { return Integer.parseInt(n.getMaNhanVien().replaceAll("[^0-9]", "")); } catch (Exception e) { return 0; } })
                        .max(Integer::compareTo).orElse(0) + 1;
                writeJson(resp, String.format("NV%04d", next)); return;
            }
            if ("loc".equals(seg1)) {
                String maNV = req.getParameter("maNV"), gioiTinh = req.getParameter("gioiTinh");
                String chucVu = req.getParameter("chucVu"), trangThai = req.getParameter("trangThai");
                boolean gt = "Nam".equalsIgnoreCase(gioiTinh);
                writeJson(resp, nhanVienDao.loc(
                    maNV == null ? "" : maNV.isBlank() ? "" : maNV,
                    gioiTinh == null ? "" : gioiTinh.isBlank() ? "" : gioiTinh,
                    gt,
                    chucVu == null ? "" : chucVu.isBlank() ? "" : chucVu,
                    trangThai == null ? "" : trangThai.isBlank() ? "" : trangThai)); return;
            }
            if ("check-sdt".equals(seg1)) {
                String sdt = req.getParameter("sdt"), maNVEx = req.getParameter("maNVExclude");
                boolean r = (maNVEx == null || maNVEx.isBlank()) ? nhanVienDao.existsBySoDienThoai(sdt) : nhanVienDao.existsBySoDienThoaiAndMaNhanVienNot(sdt, maNVEx);
                writeJson(resp, r); return;
            }
            if ("check-cccd".equals(seg1)) {
                String cccd = req.getParameter("cccd"), maNVEx = req.getParameter("maNVExclude");
                boolean r = (maNVEx == null || maNVEx.isBlank()) ? nhanVienDao.existsBySoCCCD(cccd) : nhanVienDao.existsBySoCCCDAndMaNhanVienNot(cccd, maNVEx);
                writeJson(resp, r); return;
            }
            if ("check-email".equals(seg1)) {
                String email = req.getParameter("email"), maNVEx = req.getParameter("maNVExclude");
                boolean r = (maNVEx == null || maNVEx.isBlank()) ? nhanVienDao.existsByEmail(email) : nhanVienDao.existsByEmailAndMaNhanVienNot(email, maNVEx);
                writeJson(resp, r); return;
            }
        }

        // ── tai-khoan ───────────────────────────────────────────────────────
        if ("tai-khoan".equals(seg0)) {
            if ("by-nhan-vien".equals(seg1) && seg2 != null) {
                writeJson(resp, taiKhoanDao.findByNhanVienMaNhanVien(seg2)); return;
            }
            if ("search".equals(seg1)) {
                writeJson(resp, taiKhoanDao.search(req.getParameter("keyword"))); return;
            }
            if ("check-email".equals(seg1)) {
                writeJson(resp, taiKhoanDao.existsByEmail(req.getParameter("email"))); return;
            }
            if ("by-ngay-tao".equals(seg1)) {
                writeJson(resp, taiKhoanDao.findByCreatedDate(LocalDate.parse(req.getParameter("ngay")))); return;
            }
        }

        // ── chi-tiet-tuyen-duong ────────────────────────────────────────────
        if ("chi-tiet-tuyen-duong".equals(seg0)) {
            if ("find-tuyen".equals(seg1)) {
                String gaA = req.getParameter("gaA"), gaB = req.getParameter("gaB");
                chuyenTauDao.findAll().stream()
                    .filter(ct -> ct.getGaDi() != null && ct.getGaDen() != null
                        && ct.getGaDi().getMaGa().equals(gaA) && ct.getGaDen().getMaGa().equals(gaB))
                    .findFirst()
                    .ifPresentOrElse(
                        ct -> { try { writeJson(resp, Map.of("maTuyen", ct.getMaChuyenTau())); } catch (IOException ex) { throw new RuntimeException(ex); } },
                        () -> { try { writeJson(resp, Map.of("maTuyen", "")); } catch (IOException ex) { throw new RuntimeException(ex); } });
                return;
            }
            if (seg1 != null && "thu-tu".equals(seg2)) {
                String maGa = req.getParameter("maGa");
                chiTietTuyenDuongDao.findByMaTuyenOrderByThuTu(seg1).stream()
                    .filter(c -> c.getGa() != null && maGa.equals(c.getGa().getMaGa())).findFirst()
                    .ifPresentOrElse(
                        c -> { try { writeJson(resp, Map.of("thuTu", c.getId().getThuTu())); } catch (IOException ex) { throw new RuntimeException(ex); } },
                        () -> { try { writeJson(resp, Map.of("thuTu", -1)); } catch (IOException ex) { throw new RuntimeException(ex); } });
                return;
            }
            if (seg1 != null && "ga-list".equals(seg2)) {
                int tu = Integer.parseInt(req.getParameter("tu")), den = Integer.parseInt(req.getParameter("den"));
                boolean desc = Boolean.parseBoolean(req.getParameter("desc"));
                List<ChiTietTuyenDuong> list = chiTietTuyenDuongDao.findByMaTuyenOrderByThuTu(seg1).stream()
                    .filter(c -> c.getId().getThuTu() >= tu && c.getId().getThuTu() <= den)
                    .collect(Collectors.toList());
                if (desc) Collections.reverse(list);
                writeJson(resp, list.stream().map(c -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("maTuyen", c.getId().getMaTuyen()); m.put("thuTu", c.getId().getThuTu());
                    m.put("maGa", c.getGa() != null ? c.getGa().getMaGa() : null);
                    m.put("tenGa", c.getGa() != null ? c.getGa().getTenGa() : null);
                    return m;
                }).collect(Collectors.toList())); return;
            }
        }

        // ── khuyen-mai ──────────────────────────────────────────────────────
        if ("khuyen-mai".equals(seg0) && "hieu-luc".equals(seg1)) {
            LocalDate today = LocalDate.now();
            writeJson(resp, khuyenMaiDao.findAll().stream()
                .filter(k -> k.isTrangThai() && !today.isBefore(k.getNgayApDung()) && !today.isAfter(k.getNgayKetThuc()))
                .collect(Collectors.toList())); return;
        }

        // ── chuyen-tau ──────────────────────────────────────────────────────
        if ("chuyen-tau".equals(seg0) && "generate-ma".equals(seg1)) {
            int next = chuyenTauDao.findAll().stream()
                .map(c -> { try { return Integer.parseInt(c.getMaChuyenTau().replaceAll("[^0-9]", "")); } catch (Exception e) { return 0; } })
                .max(Integer::compareTo).orElse(0) + 1;
            writeJson(resp, String.format("CT%03d", next)); return;
        }

        // ── thong-ke / tong-quan ─────────────────────────────────────────────
        if ("thong-ke".equals(seg0)) {
            handleThongKe(req, resp, seg1); return;
        }
        if ("tong-quan".equals(seg0)) {
            handleTongQuan(req, resp, seg1); return;
        }

        writeError(resp, 404, "Not found");
    }

    private void handleThongKe(HttpServletRequest req, HttpServletResponse resp, String action) throws IOException {
        if ("tong-doanh-thu-thang".equals(action)) {
            int month = Integer.parseInt(req.getParameter("month")), year = Integer.parseInt(req.getParameter("year"));
            LocalDate from = LocalDate.of(year, month, 1), to = from.withDayOfMonth(from.lengthOfMonth());
            List<HoaDon> hds = hoaDonDao.findByNgayLapHoaDonBetween(from, to);
            double total = hds.stream().mapToDouble(h -> h.getTongTien() != null ? h.getTongTien().doubleValue() : 0).sum();
            long veCount = hds.stream().mapToLong(h -> veTauDao.findByHoaDonMaHD(h.getMaHD()).size()).sum();
            writeJson(resp, Map.of("doanhThu", total, "soVe", veCount, "soHoaDon", (long) hds.size())); return;
        }
        if ("today".equals(action)) {
            LocalDate today = LocalDate.now();
            String maNV = req.getParameter("maNV");
            List<HoaDon> hds = (maNV != null && !maNV.isBlank())
                ? hoaDonDao.findByNhanVienMaNhanVien(maNV).stream().filter(h -> today.equals(h.getNgayLapHoaDon())).collect(Collectors.toList())
                : hoaDonDao.findByNgayLapHoaDon(today);
            double doanhThu = hds.stream().mapToDouble(h -> h.getTongTien() != null ? h.getTongTien().doubleValue() : 0).sum();
            long soVe = hds.stream().mapToLong(h -> veTauDao.findByHoaDonMaHD(h.getMaHD()).size()).sum();
            writeJson(resp, Map.of("doanhThu", doanhThu, "soVe", soVe, "soHoaDon", (long) hds.size())); return;
        }
        if ("doanh-thu-ngay".equals(action)) {
            int month = Integer.parseInt(req.getParameter("month")), year = Integer.parseInt(req.getParameter("year"));
            LocalDate from = LocalDate.of(year, month, 1), to = from.withDayOfMonth(from.lengthOfMonth());
            double total = hoaDonDao.findByNgayLapHoaDonBetween(from, to).stream()
                .mapToDouble(h -> h.getTongTien() != null ? h.getTongTien().doubleValue() : 0).sum();
            writeJson(resp, total); return;
        }
        if ("so-ve-ngay".equals(action)) {
            int month = Integer.parseInt(req.getParameter("month")), year = Integer.parseInt(req.getParameter("year"));
            LocalDate from = LocalDate.of(year, month, 1), to = from.withDayOfMonth(from.lengthOfMonth());
            long count = hoaDonDao.findByNgayLapHoaDonBetween(from, to).stream()
                .mapToLong(h -> veTauDao.findByHoaDonMaHD(h.getMaHD()).size()).sum();
            writeJson(resp, count); return;
        }
        if ("so-ve-loai-ghe".equals(action)) {
            int month = Integer.parseInt(req.getParameter("month")), year = Integer.parseInt(req.getParameter("year"));
            LocalDate from = LocalDate.of(year, month, 1), to = from.withDayOfMonth(from.lengthOfMonth());
            long total = hoaDonDao.findByNgayLapHoaDonBetween(from, to).stream()
                .mapToLong(h -> veTauDao.findByHoaDonMaHD(h.getMaHD()).size()).sum();
            writeJson(resp, Map.of("Ghế", total)); return;
        }
        if ("so-ve-tuyen".equals(action)) {
            int month = Integer.parseInt(req.getParameter("month")), year = Integer.parseInt(req.getParameter("year"));
            LocalDate from = LocalDate.of(year, month, 1), to = from.withDayOfMonth(from.lengthOfMonth());
            Map<String, Long> result = new LinkedHashMap<>();
            hoaDonDao.findByNgayLapHoaDonBetween(from, to).stream()
                .flatMap(h -> veTauDao.findByHoaDonMaHD(h.getMaHD()).stream())
                .forEach(v -> { if (v.getLichTrinh() != null) result.merge(v.getLichTrinh().getMaLichTrinh(), 1L, Long::sum); });
            writeJson(resp, result); return;
        }
        writeError(resp, 404, "Not found");
    }

    private void handleTongQuan(HttpServletRequest req, HttpServletResponse resp, String action) throws IOException {
        if ("daily-revenue".equals(action)) {
            double rev = hoaDonDao.findByNgayLapHoaDon(LocalDate.now()).stream()
                .mapToDouble(h -> h.getTongTien() != null ? h.getTongTien().doubleValue() : 0).sum();
            writeJson(resp, Map.of("revenue", rev)); return;
        }
        if ("monthly-revenue".equals(action)) {
            LocalDate from = LocalDate.now().withDayOfMonth(1), to = LocalDate.now();
            double rev = hoaDonDao.findByNgayLapHoaDonBetween(from, to).stream()
                .mapToDouble(h -> h.getTongTien() != null ? h.getTongTien().doubleValue() : 0).sum();
            writeJson(resp, Map.of("revenue", rev)); return;
        }
        if ("passenger-count".equals(action)) {
            long count = hoaDonDao.findByNgayLapHoaDon(LocalDate.now()).stream()
                .mapToLong(h -> veTauDao.findByHoaDonMaHD(h.getMaHD()).size()).sum();
            writeJson(resp, Map.of("count", count)); return;
        }
        if ("upcoming-schedules".equals(action)) {
            int limit = req.getParameter("limit") != null ? Integer.parseInt(req.getParameter("limit")) : 5;
            List<LichTrinh> list = lichTrinhDao.findByTrangThai(true).stream()
                .filter(l -> l.getThoiGianKhoiHanh() != null && l.getThoiGianKhoiHanh().isAfter(LocalDateTime.now()))
                .sorted(Comparator.comparing(LichTrinh::getThoiGianKhoiHanh))
                .limit(limit).collect(Collectors.toList());
            writeJson(resp, list); return;
        }
        if ("weekly-revenue".equals(action)) {
            int weekOffset = req.getParameter("weekOffset") != null ? Integer.parseInt(req.getParameter("weekOffset")) : 0;
            double[] days = new double[7];
            LocalDate base = LocalDate.now().minusWeeks(weekOffset).with(java.time.DayOfWeek.MONDAY);
            for (int i = 0; i < 7; i++) {
                LocalDate day = base.plusDays(i);
                days[i] = hoaDonDao.findByNgayLapHoaDon(day).stream()
                    .mapToDouble(h -> h.getTongTien() != null ? h.getTongTien().doubleValue() : 0).sum();
            }
            writeJson(resp, Map.of("days", days)); return;
        }
        writeError(resp, 404, "Not found");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String seg0 = seg(req, 0), seg1 = seg(req, 1);
        if ("lich-trinh".equals(seg0) && "update-da-chay".equals(seg1)) {
            int count = lichTrinhDao.updateDaChay(LocalDateTime.now());
            writeJson(resp, Map.of("updated", count)); return;
        }
        if ("ve-tau".equals(seg0) && "upsert-hold".equals(seg1)) {
            VeTau ve = readBody(req, VeTau.class);
            writeJson(resp, veTauDao.save(ve)); return;
        }
        writeError(resp, 404, "Not found");
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String seg0 = seg(req, 0), seg1 = seg(req, 1), seg2 = seg(req, 2);
        if ("ve-tau".equals(seg0) && seg1 != null && "doi-ve".equals(seg2)) {
            VeTau ve = readBody(req, VeTau.class);
            ve.setMaVe(seg1);
            writeJson(resp, veTauDao.save(ve)); return;
        }
        writeError(resp, 404, "Not found");
    }

    @Override
    protected void doPatch(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String seg0 = seg(req, 0), seg1 = seg(req, 1), seg2 = seg(req, 2);
        if ("cho-ngoi".equals(seg0) && seg1 != null && "trang-thai".equals(seg2)) {
            String trangThai = req.getParameter("trangThai");
            choNgoiDao.findById(seg1).ifPresentOrElse(c -> {
                c.setTrangThaiCho(trangThai);
                try { writeJson(resp, choNgoiDao.save(c)); } catch (IOException ex) { throw new RuntimeException(ex); }
            }, () -> { try { writeError(resp, 404, "Not found"); } catch (IOException ex) { throw new RuntimeException(ex); } });
            return;
        }
        if ("cho-ngoi".equals(seg0) && "gia-by-loai".equals(seg1)) {
            String loaiToa = req.getParameter("loaiToa");
            double tyLe = Double.parseDouble(req.getParameter("tyLe"));
            List<ChoNgoi> list = choNgoiDao.findAll().stream()
                .filter(c -> c.getLoaiChoNgoi() != null && loaiToa.equals(c.getLoaiChoNgoi().getMaLoaiToa()))
                .collect(Collectors.toList());
            list.forEach(c -> c.setGiaChoNgoi(c.getGiaChoNgoi() * tyLe));
            choNgoiDao.saveAll(list);
            writeJson(resp, Map.of("updated", list.size())); return;
        }
        writeError(resp, 404, "Not found");
    }
}
