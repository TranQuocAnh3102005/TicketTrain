# Hướng Dẫn Chạy — Train Ticket System (Hibernate + Jetty)

## 1. Yêu Cầu Hệ Thống

| Thứ | Phiên bản |
|-----|-----------|
| Java | 17+ |
| Maven | 3.8+ |
| MariaDB | 10.6+ hoặc MySQL 8+ |

---

## 2. Cài Đặt Cơ Sở Dữ Liệu

### 2.1 Tạo database và user

```sql
CREATE DATABASE IF NOT EXISTS TrainTicketSystem
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'trainticket'@'localhost'
  IDENTIFIED BY 'trainticket123';

GRANT ALL PRIVILEGES ON TrainTicketSystem.* TO 'trainticket'@'localhost';
FLUSH PRIVILEGES;
```

### 2.2 Import dữ liệu mẫu (sau khi server đã chạy lần đầu)

```bash
# Chạy server trước để Hibernate tạo schema (hbm2ddl.auto=update)
# Sau đó import dữ liệu mẫu tháng 06/2026:
mysql -u trainticket -ptrainticket123 TrainTicketSystem < data/sample_data_06_2026.sql
```

---

## 3. Build Project

```bash
# Build toàn bộ
mvn clean package -DskipTests

# Hoặc chỉ build backend
mvn clean package -pl backend -DskipTests
```

Kết quả: `backend/target/train-ticket-backend-1.0.0.jar` (fat JAR)

---

## 4. Chạy Server (Jetty)

### Cách 1: Chạy từ fat JAR (khuyến nghị)

```bash
java -jar backend/target/train-ticket-backend-1.0.0.jar
```

### Cách 2: Chạy từ source

```bash
mvn compile exec:exec -pl backend \
  -Dexec.executable=java \
  -Dexec.args="-classpath %classpath com.trainticket.TrainTicketServerApplication"
```

Server khởi động tại: **http://localhost:8080**

---

## 5. Chạy Client (Swing)

```bash
# Terminal khác (server phải đang chạy)
mvn compile exec:exec -pl client
```

---

## 6. Kiểm Tra API (curl examples)

### Đăng nhập
```bash
curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"an.nv@train.vn","password":"admin123"}' | python3 -m json.tool
```

### Lấy danh sách lịch trình hôm nay
```bash
curl -s http://localhost:8080/api/swing/lich-trinh/today | python3 -m json.tool
```

### Lấy tất cả ga tàu
```bash
curl -s http://localhost:8080/api/ga-tau | python3 -m json.tool
```

### Lấy doanh thu tháng 6/2026
```bash
curl -s "http://localhost:8080/api/swing/thong-ke/tong-doanh-thu-thang?month=6&year=2026"
```

### Lịch trình theo ga
```bash
curl -s "http://localhost:8080/api/swing/lich-trinh/by-ga?gaA=G001&gaB=G003" | python3 -m json.tool
```

### Tạo khách hàng mới
```bash
curl -s -X POST http://localhost:8080/api/khach-hang \
  -H "Content-Type: application/json" \
  -d '{"maKH":"KH00099","tenKH":"Test User","soCCCD":"099099099099","sdt":"0999999999","email":"test@test.com"}'
```

---

## 7. API Endpoints (tóm tắt)

| Endpoint | Mô tả |
|----------|-------|
| `POST /api/auth/login` | Đăng nhập |
| `GET/POST/PUT/DELETE /api/lich-trinh/*` | Quản lý lịch trình |
| `GET/POST/PUT/DELETE /api/ve-tau/*` | Quản lý vé |
| `GET/POST/PUT/DELETE /api/hoa-don/*` | Quản lý hóa đơn |
| `GET/POST/PUT/DELETE /api/khach-hang/*` | Quản lý khách hàng |
| `GET/POST/PUT/DELETE /api/nhan-vien/*` | Quản lý nhân viên |
| `GET/POST/PUT/DELETE /api/tai-khoan/*` | Quản lý tài khoản |
| `GET/PATCH /api/cho-ngoi/*` | Quản lý chỗ ngồi |
| `GET /api/swing/*` | API tổng hợp cho Swing client |
| `GET /api/swing/thong-ke/*` | Thống kê doanh thu |
| `GET /api/swing/tong-quan/*` | Tổng quan dashboard |

---

## 8. Cấu Hình Kết Nối

Sửa trong `HibernateUtil.java`:

```java
hikariConfig.setJdbcUrl("jdbc:mariadb://localhost:3306/TrainTicketSystem?...");
hikariConfig.setUsername("trainticket");
hikariConfig.setPassword("trainticket123");
```

---

## 9. Troubleshooting

### Server không khởi động — lỗi kết nối DB

```
Cannot connect to localhost:3306
```

→ Kiểm tra MariaDB đang chạy: `sudo systemctl status mariadb`

### Lỗi bảng không tồn tại

```
Table 'TrainTicketSystem.TaiKhoan' doesn't exist
```

→ Chạy server trước (Hibernate tự tạo schema với `hbm2ddl.auto=update`), sau đó import SQL.

### Lỗi Authentication khi import SQL

```
Access denied for user 'trainticket'@'localhost'
```

→ Kiểm tra lại GRANT PRIVILEGES ở bước 2.1.

### Client không kết nối được server

→ Đảm bảo server đang chạy tại port 8080 và không bị firewall chặn.

---

## 10. Kiến Trúc Hệ Thống

```
client/ (Swing GUI)
    └── ApiClient → HTTP → localhost:8080

backend/ (Jetty + Hibernate)
    ├── TrainTicketServerApplication  ← main(), khởi động Jetty
    ├── servlet/                      ← HttpServlet (thay @RestController)
    ├── service/                      ← Business logic
    ├── dao/                          ← Hibernate Session (thay Spring Data JPA)
    ├── factory/                      ← DAOFactory, ServiceFactory (manual DI)
    ├── entity/                       ← JPA entities (jakarta.persistence.*)
    └── util/HibernateUtil            ← SessionFactory singleton + HikariCP
```

