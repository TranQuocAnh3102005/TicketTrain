# TEST REPORT — Train Ticket System (Hibernate + Jetty)
**Date:** 2026-05-08  
**Architecture:** Java Enterprise — Hibernate 6.6.1 + Embedded Jetty 11.0.20  
**Tester:** Automated QA (Claude Code)

---

## Phase 1: Startup Validation

| Check | Result |
|-------|--------|
| MariaDB running | PASS |
| Java 21 available | PASS |
| `mvn compile -pl backend` | PASS — BUILD SUCCESS |
| Backend starts from source (`mvn exec:java`) | PASS |
| Server on http://localhost:8080 | PASS |
| HikariCP pool initialized | PASS |
| Hibernate SessionFactory initialized | PASS |

---

## Phase 2: API Endpoint Tests — ALL PASS

### Reference Data Endpoints
| Endpoint | Status |
|----------|--------|
| GET /api/ga-tau | 200 OK |
| GET /api/loai-tau | 200 OK |
| GET /api/loai-toa | 200 OK |
| GET /api/loai-ve | 200 OK |
| GET /api/tau | 200 OK |
| GET /api/toa-tau | 200 OK |
| GET /api/chuyen-tau | 200 OK |
| GET /api/khuyen-mai | 200 OK |
| GET /api/cho-ngoi | 200 OK |
| GET /api/khoang-cach-ga | 200 OK |

### Business Data Endpoints
| Endpoint | Status |
|----------|--------|
| GET /api/lich-trinh | 200 OK |
| GET /api/khach-hang | 200 OK |
| GET /api/nhan-vien | 200 OK |
| GET /api/tai-khoan | 200 OK |
| GET /api/hoa-don | 200 OK |
| GET /api/ve-tau | 200 OK |
| GET /api/chi-tiet-hoa-don | 200 OK |
| GET /api/chi-tiet-lich-trinh | 200 OK |
| GET /api/chi-tiet-tuyen-duong | 200 OK |

### Swing API Endpoints
| Endpoint | Status |
|----------|--------|
| GET /api/swing/lich-trinh/today | 200 OK |
| GET /api/swing/lich-trinh/by-ga?gaA=GA001&gaB=GA002 | 200 OK |
| GET /api/swing/lich-trinh/tau-active | 200 OK |
| GET /api/swing/lich-trinh/chuyen-tau-active | 200 OK |
| GET /api/swing/ve-tau/top30 | 200 OK |
| GET /api/swing/ve-tau/generate-seq | 200 OK |
| GET /api/swing/hoa-don/generate-ma | 200 OK |
| GET /api/swing/khach-hang/generate-ma | 200 OK |
| GET /api/swing/nhan-vien/generate-ma | 200 OK |
| GET /api/swing/khuyen-mai/hieu-luc | 200 OK |
| GET /api/swing/thong-ke/today | 200 OK |
| GET /api/swing/tong-quan/daily-revenue | 200 OK |
| GET /api/swing/tong-quan/upcoming-schedules?limit=5 | 200 OK |
| GET /api/swing/tong-quan/weekly-revenue?weekOffset=0 | 200 OK |
| GET /api/swing/chi-tiet-tuyen-duong/find-tuyen?gaA=GA001&gaB=GA002 | 200 OK |
| GET /api/swing/ve-tau/sold-seats/{maLT} | 200 OK |
| GET /api/swing/ve-tau/sold-count/{maLT} | 200 OK |

### Auth
| Endpoint | Status |
|----------|--------|
| POST /api/auth/login (valid email+password) | 200 OK |
| POST /api/auth/login (invalid) | 401 Unauthorized |

---

## Phase 3: End-to-End Booking Workflow — PASS

Tested complete ticket booking flow:

1. **Search schedules** — 20 upcoming schedules returned
2. **Create customer** (KH_WF01) — 201 Created
3. **Create invoice** (HD_WF01, NV001, KH_WF01) — 201 Created
4. **Create ticket** (V_WF001, seat T001-01-GC-S02, 165,000 VND) — 201 Created
5. **Create ChiTietHoaDon** (invoice detail) — 201 Created
6. **Mark seat sold** via PATCH — seat status updated
7. **Verify sold seat** — `isChoSold` returns true
8. **Verify tickets by invoice** — 1 ticket found on HD_WF01

---

## Phase 4: Bugs Found and Fixed

### Bug 1: BaseDAO session/transaction pattern
**Error:** `IllegalStateException: org.hibernate.resource.jdbc.internal.LogicalConnectionManagedImpl is closed`  
**Root Cause:** `try-with-resources` closes Session before `catch` block can call `tx.rollback()`  
**Fix:** Changed `save()`, `saveAll()`, `deleteById()` to manual `Session s = openSession()` with `finally { s.close(); }`  
**File:** `backend/src/main/java/com/trainticket/dao/BaseDAO.java`

### Bug 2: LichTrinhDAO updateDaChay same issue
**Fix:** Same pattern fix applied.  
**File:** `backend/src/main/java/com/trainticket/dao/LichTrinhDAO.java`

### Bug 3: ChiTietHoaDonServlet @MapsId
**Error:** `IdentifierGenerationException: attempted to assign id from null one-to-one property`  
**Root Cause:** `ChiTietHoaDon` uses `@MapsId("maHD")` and `@MapsId("maVe")` — Hibernate derives ID from associated entity references, not from the embedded ID directly. Servlet was setting `ChiTietHoaDonId` but leaving `hoaDon` and `veTau` null.  
**Fix:** Servlet now loads `HoaDon` and `VeTau` from their DAOs and sets them on the entity before saving.  
**File:** `backend/src/main/java/com/trainticket/servlet/ChiTietHoaDonServlet.java`

### Bug 4: HoaDonServlet missing date range query
**Error:** `GET /api/hoa-don?tuNgay=...&denNgay=...` returned all records ignoring params  
**Fix:** Added query parameter handling for `tuNgay`, `denNgay`, `maKH`, `maNV`. Added `/khach-hang/{maKH}` path segment routing.  
**File:** `backend/src/main/java/com/trainticket/servlet/HoaDonServlet.java`

### Bug 5: VeTauServlet missing sub-path routing
**Error:** `GET /api/ve-tau/khach-hang/{maKH}` and `/api/ve-tau/hoa-don/{maHD}` returned 404  
**Fix:** Added routing for `/khach-hang/{maKH}` and `/hoa-don/{maHD}` path segments.  
**File:** `backend/src/main/java/com/trainticket/servlet/VeTauServlet.java`

---

## Phase 5: Final Build Validation

| Check | Result |
|-------|--------|
| `mvn clean package -pl backend` | BUILD SUCCESS |
| Fat JAR size | 29 MB |
| Backend starts from JAR | PASS |
| Backend starts from source | PASS |
| All 36 API endpoints | 200/201 OK |
| End-to-end workflow | PASS |
