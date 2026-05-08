# HƯỚNG DẪN CHẠY — Train Ticket System (Hibernate + Jetty)

## Yêu cầu hệ thống

- **Java 21+** (`java -version`)
- **Maven 3.9+** (`mvn -version`)
- **MariaDB 10.6+** (chạy trên cổng 3306)

---

## Bước 1: Thiết lập cơ sở dữ liệu

```sql
-- Chạy trong MariaDB shell
CREATE DATABASE IF NOT EXISTS TrainTicketSystem CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'trainticket'@'localhost' IDENTIFIED BY 'trainticket123';
GRANT ALL PRIVILEGES ON TrainTicketSystem.* TO 'trainticket'@'localhost';
FLUSH PRIVILEGES;
```

Nạp dữ liệu mẫu (tháng 6/2026):
```bash
mysql -u trainticket -ptrainticket123 TrainTicketSystem < data/sample_data_06_2026.sql
```

---

## Bước 2: Build dự án

```bash
# Build toàn bộ (từ thư mục gốc Final22_12_Nhom2_TrainTicketSystem)
mvn clean install -pl backend

# Hoặc chỉ build backend
mvn clean package -pl backend
```

---

## Bước 3: Chạy Backend

### Cách 1: Chạy từ source code (Maven — khuyên dùng khi phát triển)
```bash
mvn exec:java -pl backend -Dexec.mainClass=com.trainticket.TrainTicketServerApplication
```

### Cách 2: Chạy từ fat JAR
```bash
java -jar backend/target/train-ticket-backend-1.0.0.jar
```

Backend sẽ khởi động tại **http://localhost:8080**

Log khi khởi động thành công:
```
Khoi tao Hibernate SessionFactory...
HikariPool-1 - Start completed.
Hibernate SessionFactory san sang.
Train Ticket Server dang chay tai http://localhost:8080
```

---

## Bước 4: Chạy Client (Swing GUI)

```bash
mvn exec:java -pl client
```

Hoặc từ IDE: Chạy file `client/src/main/java/Main.java`

---

## Cấu hình kết nối cơ sở dữ liệu

Chỉnh sửa file: `backend/src/main/java/com/trainticket/util/HibernateUtil.java`

```java
hikariConfig.setJdbcUrl("jdbc:mariadb://localhost:3306/TrainTicketSystem?...");
hikariConfig.setUsername("trainticket");
hikariConfig.setPassword("trainticket123");
```

---

## API Endpoints chính

### Xác thực
```bash
# Đăng nhập
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"nam.nv@railway.vn","password":"123456"}'
```

### Tìm kiếm lịch trình
```bash
# Lịch trình sắp tới
curl http://localhost:8080/api/swing/lich-trinh/today

# Tìm theo ga và ngày
curl "http://localhost:8080/api/swing/lich-trinh/by-ga-ngay?gaA=GA001&gaB=GA002&ngay=2026-06-01"
```

### Đặt vé (workflow đầy đủ)
```bash
# 1. Tạo hóa đơn
curl -X POST http://localhost:8080/api/hoa-don \
  -H "Content-Type: application/json" \
  -d '{"maHD":"HD00001","nhanVien":{"maNhanVien":"NV001"},"khachHang":{"maKH":"KH001"},"ngayLapHoaDon":"2026-06-01","tongTien":500000,"tongGiamGia":0}'

# 2. Tạo vé
curl -X POST http://localhost:8080/api/ve-tau \
  -H "Content-Type: application/json" \
  -d '{"maVe":"V20260601001","khachHang":{"maKH":"KH001"},"lichTrinh":{"maLichTrinh":"LT2026060101"},"loaiVe":{"maLoaiVe":"LV01"},"choNgoi":{"maChoNgoi":"T001-01-GC-S01"},"tenHanhKhach":"Nguyen Van A","soCCCD":"001234567890","tinhTrangVe":"Đã bán","khuHoi":false,"giaVe":500000,"giaGiam":0,"hoaDon":{"maHD":"HD00001"}}'

# 3. Cập nhật trạng thái ghế
curl -X PATCH "http://localhost:8080/api/swing/cho-ngoi/T001-01-GC-S01/trang-thai?trangThai=Đã%20bán"
```

### Thống kê
```bash
# Doanh thu hôm nay
curl http://localhost:8080/api/swing/thong-ke/today

# Doanh thu tháng
curl "http://localhost:8080/api/swing/thong-ke/tong-doanh-thu-thang?month=6&year=2026"

# Tổng quan dashboard
curl http://localhost:8080/api/swing/tong-quan/daily-revenue
curl http://localhost:8080/api/swing/tong-quan/monthly-revenue
curl "http://localhost:8080/api/swing/tong-quan/upcoming-schedules?limit=5"
```

---

## Tài khoản đăng nhập mẫu

| Email | Mật khẩu | Vai trò |
|-------|----------|---------|
| nam.nv@railway.vn | 123456 | Nhân viên |
| lan.tt@railway.vn | 123456 | Nhân viên |
| anh@gmail.com | 123456 | Nhân viên |

---

## Kiến trúc hệ thống

```
TrainTicketServerApplication (main)
    └── Jetty 11.0.20 (embedded server, port 8080)
        └── 22 HttpServlets (one per entity type)
            └── ServiceFactory (singleton)
                └── DAOFactory (singleton)
                    └── BaseDAO<T,ID> (Hibernate Session per operation)
                        └── HibernateUtil.SessionFactory (HikariCP pool → MariaDB)
```

**Công nghệ:**
- Hibernate 6.6.1.Final (pure, không Spring)
- Embedded Jetty 11.0.20
- HikariCP 5.1.0 (connection pool)
- Jackson 2.15.4 (JSON)
- MariaDB JDBC 3.4.0
- Logback (logging)

---

## Xử lý sự cố

### Lỗi "Port 8080 already in use"
```bash
# Tìm và dừng process
lsof -i :8080
kill <PID>
```

### Lỗi kết nối MariaDB
1. Kiểm tra MariaDB đang chạy: `brew services list | grep mariadb`
2. Kiểm tra credentials trong `HibernateUtil.java`
3. Kiểm tra database tồn tại: `mysql -u root -e "SHOW DATABASES;"`

### Lỗi "Table doesn't exist"
Hibernate tự tạo bảng với `hbm2ddl.auto=update`. Nếu cần tạo mới hoàn toàn:
```sql
DROP DATABASE TrainTicketSystem;
CREATE DATABASE TrainTicketSystem;
-- Rồi chạy lại sample_data_06_2026.sql
```
