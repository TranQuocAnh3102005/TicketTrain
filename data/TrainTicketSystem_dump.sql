-- ============================================================
-- Train Ticket System - MariaDB Database Dump
-- Database : TrainTicketSystem
-- Generated: 2026-05-07
-- Tables   : 19 tables, max 20 sample rows each
-- Credentials: trainticket / trainticket123
-- Import   : mysql -u root -p TrainTicketSystem < TrainTicketSystem_dump.sql
-- ============================================================
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*M!100616 SET @OLD_NOTE_VERBOSITY=@@NOTE_VERBOSITY, NOTE_VERBOSITY=0 */;
DROP TABLE IF EXISTS `ChiTietHoaDon`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `ChiTietHoaDon` (
  `giaVeSauGiam` decimal(15,2) NOT NULL,
  `soluong` int(11) NOT NULL,
  `maHD` varchar(255) NOT NULL,
  `maVe` varchar(255) NOT NULL,
  PRIMARY KEY (`maHD`,`maVe`),
  KEY `FKiqhclnkijiouhonh4r5kufwn0` (`maVe`),
  CONSTRAINT `FK2kbafpq23m2cuqm32ifoiwi9d` FOREIGN KEY (`maHD`) REFERENCES `HoaDon` (`maHD`),
  CONSTRAINT `FKiqhclnkijiouhonh4r5kufwn0` FOREIGN KEY (`maVe`) REFERENCES `Ve` (`maVe`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `ChiTietHoaDon` WRITE;
/*!40000 ALTER TABLE `ChiTietHoaDon` DISABLE KEYS */;
INSERT INTO `ChiTietHoaDon` VALUES
(165000.00,1,'HD202512190001','V2025010107220');
/*!40000 ALTER TABLE `ChiTietHoaDon` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;
DROP TABLE IF EXISTS `ChiTietLichTrinh`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `ChiTietLichTrinh` (
  `maChiTietLichTrinh` varchar(20) NOT NULL,
  `gioDen` time(6) DEFAULT NULL,
  `gioDi` time(6) DEFAULT NULL,
  `thuTuGa` int(11) NOT NULL,
  `maLichTrinh` varchar(15) DEFAULT NULL,
  PRIMARY KEY (`maChiTietLichTrinh`),
  KEY `FKbficsfpoaf9cs1851uytvaj6a` (`maLichTrinh`),
  CONSTRAINT `FKbficsfpoaf9cs1851uytvaj6a` FOREIGN KEY (`maLichTrinh`) REFERENCES `LichTrinh` (`maLichTrinh`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `ChiTietLichTrinh` WRITE;
/*!40000 ALTER TABLE `ChiTietLichTrinh` DISABLE KEYS */;
/*!40000 ALTER TABLE `ChiTietLichTrinh` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;
DROP TABLE IF EXISTS `ChiTietTuyenDuong`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `ChiTietTuyenDuong` (
  `thuTu` int(11) NOT NULL,
  `maTuyen` varchar(255) NOT NULL,
  `maGa` varchar(10) DEFAULT NULL,
  PRIMARY KEY (`maTuyen`,`thuTu`),
  KEY `FKthsqli37vhtu8ooh8qhtpl5uw` (`maGa`),
  CONSTRAINT `FKkie820bg2vrafrd6dnrm2fxrt` FOREIGN KEY (`maTuyen`) REFERENCES `ChuyenTau` (`maChuyenTau`),
  CONSTRAINT `FKthsqli37vhtu8ooh8qhtpl5uw` FOREIGN KEY (`maGa`) REFERENCES `Ga` (`maGa`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `ChiTietTuyenDuong` WRITE;
/*!40000 ALTER TABLE `ChiTietTuyenDuong` DISABLE KEYS */;
INSERT INTO `ChiTietTuyenDuong` VALUES
(1,'CT00101','GA001'),
(1,'CT00103','GA001'),
(1,'CT00028','GA002'),
(3,'CT00101','GA002'),
(3,'CT00103','GA004'),
(2,'CT00101','GA007'),
(2,'CT00103','GA007'),
(4,'CT00028','GA009'),
(3,'CT00028','GA011'),
(5,'CT00028','GA019'),
(2,'CT00028','GA020');
/*!40000 ALTER TABLE `ChiTietTuyenDuong` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;
DROP TABLE IF EXISTS `ChoNgoi`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `ChoNgoi` (
  `maChoNgoi` varchar(30) NOT NULL,
  `giaChoNgoi` double NOT NULL,
  `khoang` int(11) DEFAULT NULL,
  `soGhe` int(11) DEFAULT NULL,
  `tang` int(11) DEFAULT NULL,
  `trangThaiCho` varchar(30) DEFAULT NULL,
  `MaLoaiToa` varchar(5) DEFAULT NULL,
  `toa` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`maChoNgoi`),
  KEY `FK5hndh8423w33lx47irtdk3fke` (`MaLoaiToa`),
  KEY `FKbclxbi466l9e054tnu1gwnj02` (`toa`),
  CONSTRAINT `FK5hndh8423w33lx47irtdk3fke` FOREIGN KEY (`MaLoaiToa`) REFERENCES `LoaiToa` (`maLoaiToa`),
  CONSTRAINT `FKbclxbi466l9e054tnu1gwnj02` FOREIGN KEY (`toa`) REFERENCES `Toa` (`maToa`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `ChoNgoi` WRITE;
/*!40000 ALTER TABLE `ChoNgoi` DISABLE KEYS */;
INSERT INTO `ChoNgoi` VALUES
('T001-01-GC-S01',150000,1,1,1,'Ghế trống','GC','T001-01-GC'),
('T001-01-GC-S02',150000,1,2,1,'Ghế trống','GC','T001-01-GC'),
('T001-01-GC-S03',150000,1,3,1,'Ghế trống','GC','T001-01-GC'),
('T001-01-GC-S04',150000,1,4,1,'Ghế trống','GC','T001-01-GC'),
('T001-01-GC-S05',150000,1,5,1,'Ghế trống','GC','T001-01-GC'),
('T001-01-GC-S06',150000,1,6,1,'Ghế trống','GC','T001-01-GC'),
('T001-01-GC-S07',150000,2,7,1,'Ghế trống','GC','T001-01-GC'),
('T001-01-GC-S08',150000,2,8,1,'Ghế trống','GC','T001-01-GC'),
('T001-01-GC-S09',150000,2,9,1,'Ghế trống','GC','T001-01-GC'),
('T001-01-GC-S10',150000,2,10,1,'Ghế trống','GC','T001-01-GC'),
('T001-01-GC-S11',150000,2,11,1,'Ghế trống','GC','T001-01-GC'),
('T001-01-GC-S12',150000,2,12,1,'Ghế trống','GC','T001-01-GC'),
('T001-01-GC-S13',150000,3,13,2,'Ghế trống','GC','T001-01-GC'),
('T001-01-GC-S14',150000,3,14,2,'Ghế trống','GC','T001-01-GC'),
('T001-01-GC-S15',150000,3,15,2,'Ghế trống','GC','T001-01-GC'),
('T001-01-GC-S16',150000,3,16,2,'Ghế trống','GC','T001-01-GC'),
('T001-01-GC-S17',150000,3,17,2,'Ghế trống','GC','T001-01-GC'),
('T001-01-GC-S18',150000,3,18,2,'Ghế trống','GC','T001-01-GC'),
('T001-01-GC-S19',150000,4,19,2,'Ghế trống','GC','T001-01-GC'),
('T001-01-GC-S20',150000,4,20,2,'Ghế trống','GC','T001-01-GC');
/*!40000 ALTER TABLE `ChoNgoi` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;
DROP TABLE IF EXISTS `ChuyenTau`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `ChuyenTau` (
  `maChuyenTau` varchar(15) NOT NULL,
  `trangThai` bit(1) NOT NULL,
  `gaDen` varchar(10) DEFAULT NULL,
  `gaDi` varchar(10) DEFAULT NULL,
  PRIMARY KEY (`maChuyenTau`),
  KEY `FKcjn89ve8n0y4ljp4t3vb2qc4y` (`gaDen`),
  KEY `FKn96tqvfebu10ubxb9t6dq1a1o` (`gaDi`),
  CONSTRAINT `FKcjn89ve8n0y4ljp4t3vb2qc4y` FOREIGN KEY (`gaDen`) REFERENCES `Ga` (`maGa`),
  CONSTRAINT `FKn96tqvfebu10ubxb9t6dq1a1o` FOREIGN KEY (`gaDi`) REFERENCES `Ga` (`maGa`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `ChuyenTau` WRITE;
/*!40000 ALTER TABLE `ChuyenTau` DISABLE KEYS */;
INSERT INTO `ChuyenTau` VALUES
('CT00001',0x01,'GA025','GA026'),
('CT00002',0x01,'GA024','GA026'),
('CT00003',0x01,'GA023','GA026'),
('CT00004',0x01,'GA022','GA026'),
('CT00005',0x01,'GA002','GA026'),
('CT00006',0x01,'GA024','GA025'),
('CT00007',0x01,'GA023','GA025'),
('CT00008',0x01,'GA022','GA025'),
('CT00009',0x01,'GA002','GA025'),
('CT00010',0x01,'GA021','GA025'),
('CT00011',0x01,'GA023','GA024'),
('CT00012',0x01,'GA022','GA024'),
('CT00013',0x01,'GA002','GA024'),
('CT00014',0x01,'GA021','GA024'),
('CT00015',0x01,'GA020','GA024'),
('CT00016',0x01,'GA022','GA023'),
('CT00017',0x01,'GA002','GA023'),
('CT00018',0x01,'GA021','GA023'),
('CT00019',0x01,'GA020','GA023'),
('CT00020',0x01,'GA019','GA023'),
('CT00028',0x01,'GA019','GA002'),
('CT00101',0x01,'GA002','GA001'),
('CT00103',0x01,'GA004','GA001');
/*!40000 ALTER TABLE `ChuyenTau` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;
DROP TABLE IF EXISTS `Ga`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `Ga` (
  `maGa` varchar(10) NOT NULL,
  `diaChi` varchar(200) DEFAULT NULL,
  `tenGa` varchar(100) NOT NULL,
  `trangThaiGa` bit(1) NOT NULL,
  PRIMARY KEY (`maGa`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `Ga` WRITE;
/*!40000 ALTER TABLE `Ga` DISABLE KEYS */;
INSERT INTO `Ga` VALUES
('GA001','Quận 3, TP. Hồ Chí Minh','Ga Sài Gòn',0x01),
('GA002','Hà Nội','Ga Hà Nội',0x01),
('GA003','Đà Nẵng','Ga Đà Nẵng',0x01),
('GA004','Thành phố Nha Trang, Khánh Hòa','Ga Nha Trang',0x01),
('GA005','Thành phố Huế, Thừa Thiên Huế','Ga Huế',0x01),
('GA006','Thành phố Phan Thiết, Bình Thuận','Ga Phan Thiết',0x00),
('GA007','Thành phố Biên Hòa, Đồng Nai','Ga Biên Hòa',0x01),
('GA008','Thành phố Vinh, Nghệ An','Ga Vinh',0x01),
('GA009','Thành phố Thanh Hóa','Ga Thanh Hóa',0x01),
('GA010','Thành phố Lào Cai','Ga Lào Cai',0x00),
('GA011','Nam Định','Ga Nam Định',0x01),
('GA012','Quảng Bình','Ga Đồng Hới',0x01),
('GA013','Quảng Trị','Ga Đông Hà',0x01),
('GA014','Quảng Nam','Ga Tam Kỳ',0x01),
('GA015','Quảng Ngãi','Ga Quảng Ngãi',0x01),
('GA016','Bình Định','Ga Diêu Trì',0x01),
('GA017','Phú Yên','Ga Tuy Hòa',0x01),
('GA018','Ninh Thuận','Ga Tháp Chàm',0x01),
('GA019','Hải Phòng','Ga Hải Phòng',0x01),
('GA020','Hải Dương','Ga Hải Dương',0x01),
('GA021','Hà Nội','Ga Gia Lâm',0x01),
('GA022','Phú Thọ','Ga Phú Thọ',0x01),
('GA023','Yên Bái','Ga Yên Bái',0x01),
('GA024','Bắc Giang','Ga Bắc Giang',0x01),
('GA025','Lạng Sơn','Ga Lạng Sơn',0x01),
('GA026','Lạng Sơn','Ga Đồng Đăng',0x01);
/*!40000 ALTER TABLE `Ga` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;
DROP TABLE IF EXISTS `HoaDon`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `HoaDon` (
  `maHD` varchar(15) NOT NULL,
  `NgayLapHoaDon` date NOT NULL,
  `TongGiamGia` decimal(15,2) NOT NULL,
  `TongTien` decimal(15,2) NOT NULL,
  `maKH` varchar(10) DEFAULT NULL,
  `maKM` varchar(15) DEFAULT NULL,
  `maNV` varchar(11) DEFAULT NULL,
  PRIMARY KEY (`maHD`),
  KEY `FKg1ebuq3tydt58wb4gutehmh9w` (`maKH`),
  KEY `FKlph8t397sm5x0cjgjakmr74vl` (`maKM`),
  KEY `FKoyaa1162ps1nyifmfv2pv2qr` (`maNV`),
  CONSTRAINT `FKg1ebuq3tydt58wb4gutehmh9w` FOREIGN KEY (`maKH`) REFERENCES `KhachHang` (`maKH`),
  CONSTRAINT `FKlph8t397sm5x0cjgjakmr74vl` FOREIGN KEY (`maKM`) REFERENCES `KhuyenMai` (`maKM`),
  CONSTRAINT `FKoyaa1162ps1nyifmfv2pv2qr` FOREIGN KEY (`maNV`) REFERENCES `NhanVien` (`maNhanVien`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `HoaDon` WRITE;
/*!40000 ALTER TABLE `HoaDon` DISABLE KEYS */;
INSERT INTO `HoaDon` VALUES
('HD202512190001','2025-12-19',87155.00,871549.00,'KH006','KM001','NV001'),
('HD202512190002','2025-12-19',142994.00,714969.00,'KH007','KM002','NV002'),
('HD202512190003','2025-12-19',83183.00,554553.00,'KH008','KM003','NV007'),
('HD202512190004','2025-12-19',63898.00,1277964.00,'KH009','KM004','NV009'),
('HD202512190005','2025-12-19',0.00,830340.00,'KH010','KM005','NV010'),
('HD202512190006','2025-12-19',51823.00,518228.00,'KH011','KM001','NV011'),
('HD202512190007','2025-12-19',129691.00,648457.00,'KH012','KM002','NV013'),
('HD202512190008','2025-12-19',190401.00,1269340.00,'KH013','KM003','NV015'),
('HD202512190009','2025-12-19',97142.00,1942832.00,'KH014','KM004','NV017'),
('HD202512190010','2025-12-19',0.00,1948087.00,'KH015','KM005','NV018'),
('HD202512190011','2025-12-19',53566.00,535660.00,'KH016','KM001','NV019'),
('HD202512190012','2025-12-19',262175.00,1310874.00,'KH017','KM002','NV001'),
('HD202512190013','2025-12-19',83371.00,555806.00,'KH018','KM003','NV002'),
('HD202512190014','2025-12-19',24981.00,499624.00,'KH019','KM004','NV003'),
('HD202512190015','2025-12-19',0.00,1036724.00,'KH020','KM005','NV005'),
('HD202512190016','2025-12-19',111647.00,1116471.00,'KH021','KM001','NV006'),
('HD202512190017','2025-12-19',132485.00,662423.00,'KH022','KM002','NV007'),
('HD202512190018','2025-12-19',128111.00,854071.00,'KH023','KM003','NV009'),
('HD202512190019','2025-12-19',83646.00,1672928.00,'KH024','KM004','NV010'),
('HD202512190020','2025-12-19',0.00,999972.00,'KH025','KM005','NV011');
/*!40000 ALTER TABLE `HoaDon` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;
DROP TABLE IF EXISTS `KhachHang`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `KhachHang` (
  `maKH` varchar(10) NOT NULL,
  `email` varchar(100) DEFAULT NULL,
  `sdt` varchar(15) DEFAULT NULL,
  `soCCCD` varchar(12) DEFAULT NULL,
  `tenKH` varchar(100) NOT NULL,
  PRIMARY KEY (`maKH`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `KhachHang` WRITE;
/*!40000 ALTER TABLE `KhachHang` DISABLE KEYS */;
INSERT INTO `KhachHang` VALUES
('KH006','tan.pm@gmail.com','0912345601','066205004622','Phạm Minh Tân'),
('KH007','ha.ntt@gmail.com','0912345602','066205004623','Nguyễn Thị Thu Hà'),
('KH008','bao.lq@gmail.com','0912345603','066205004624','Lê Quốc Bảo'),
('KH009','oanh.ttk@gmail.com','0912345604','066205004625','Trần Thị Kim Oanh'),
('KH010','long.vm@gmail.com','0912345605','066205004626','Võ Minh Long'),
('KH011','anh.nh@gmail.com','0912345606','066205004627','Nguyễn Hoàng Anh'),
('KH012','duyen.ptm@gmail.com','0912345607','066205004628','Phan Thị Mỹ Duyên'),
('KH013','khanh.bq@gmail.com','0912345608','066205004629','Bùi Quốc Khánh'),
('KH014','chau.dtm@gmail.com','0912345609','066205004630','Đỗ Thị Minh Châu'),
('KH015','phuc.nv@gmail.com','0912345610','066205004631','Ngô Văn Phúc'),
('KH016','khang.lm@gmail.com','0912345611','066205004632','Lý Minh Khang'),
('KH017','lananh.nt@gmail.com','0912345612','066205004633','Nguyễn Thị Lan Anh'),
('KH018','tai.pd@gmail.com','0912345613','066205004634','Phạm Đức Tài'),
('KH019','ngoc.htb@gmail.com','0912345614','066205004635','Hoàng Thị Bích Ngọc'),
('KH020','quan.tm@gmail.com','0912345615','066205004636','Trần Minh Quân'),
('KH021','linh.ltd@gmail.com','0912345616','066205004637','Lê Thị Diệu Linh'),
('KH022','nam.vh@gmail.com','0912345617','066205004638','Vũ Hoàng Nam'),
('KH023','kien.nt@gmail.com','0912345618','066205004639','Nguyễn Trung Kiên'),
('KH024','trang.dtt@gmail.com','0912345619','066205004640','Đặng Thị Thu Trang'),
('KH025','thao.ptt@gmail.com','0912345620','066205004641','Phan Thị Thu Thảo');
/*!40000 ALTER TABLE `KhachHang` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;
DROP TABLE IF EXISTS `KhoangCachGa`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `KhoangCachGa` (
  `khoangCach` decimal(10,2) NOT NULL,
  `maGaDen` varchar(255) NOT NULL,
  `maGaDi` varchar(255) NOT NULL,
  PRIMARY KEY (`maGaDen`,`maGaDi`),
  KEY `FKtmlp3latimayr29mpmruu4bw2` (`maGaDi`),
  CONSTRAINT `FK6v79hqhe9pn1ly14gjj8hg8li` FOREIGN KEY (`maGaDen`) REFERENCES `Ga` (`maGa`),
  CONSTRAINT `FKtmlp3latimayr29mpmruu4bw2` FOREIGN KEY (`maGaDi`) REFERENCES `Ga` (`maGa`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `KhoangCachGa` WRITE;
/*!40000 ALTER TABLE `KhoangCachGa` DISABLE KEYS */;
INSERT INTO `KhoangCachGa` VALUES
(35.00,'GA001','GA007'),
(103.00,'GA003','GA005'),
(120.00,'GA004','GA017'),
(70.00,'GA005','GA013'),
(100.00,'GA006','GA018'),
(180.00,'GA007','GA006'),
(135.00,'GA008','GA009'),
(155.00,'GA009','GA002'),
(190.00,'GA012','GA008'),
(160.00,'GA013','GA012'),
(70.00,'GA014','GA003'),
(90.00,'GA015','GA014'),
(160.00,'GA016','GA015'),
(90.00,'GA017','GA016'),
(150.00,'GA018','GA004'),
(102.00,'GA019','GA020'),
(115.00,'GA020','GA023'),
(98.00,'GA023','GA002'),
(85.00,'GA024','GA023'),
(70.00,'GA025','GA024');
/*!40000 ALTER TABLE `KhoangCachGa` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;
DROP TABLE IF EXISTS `KhuyenMai`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `KhuyenMai` (
  `maKM` varchar(15) NOT NULL,
  `loaiKM` varchar(50) DEFAULT NULL,
  `moTa` varchar(255) DEFAULT NULL,
  `mucKM` float DEFAULT NULL,
  `ngayApDung` date DEFAULT NULL,
  `NgayHetHan` date DEFAULT NULL,
  `trangThaiKM` bit(1) DEFAULT NULL,
  PRIMARY KEY (`maKM`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `KhuyenMai` WRITE;
/*!40000 ALTER TABLE `KhuyenMai` DISABLE KEYS */;
INSERT INTO `KhuyenMai` VALUES
('KM000','Khuyến mãi cố định','Không khuyến mãi',0,'2025-01-01','2025-12-31',0x01),
('KM001','Người lớn','Ưu đãi vé Người lớn: giảm 10%',0.1,'2025-01-01','2026-12-31',0x01),
('KM002','Trẻ em','Ưu đãi vé Trẻ em: giảm 20%',0.2,'2025-01-01','2026-12-31',0x01),
('KM003','Sinh viên','Ưu đãi vé Sinh viên: giảm 10%',0.1,'2025-01-01','2026-12-31',0x01),
('KM004','Người cao tuổi','Ưu đãi vé Người cao tuổi: giảm 15%',0.15,'2025-01-01','2026-12-31',0x01),
('KM005','Người khuyết tật','Ưu đãi vé Người khuyết tật: giảm 25%',0.25,'2025-01-01','2026-12-31',0x01);
/*!40000 ALTER TABLE `KhuyenMai` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;
DROP TABLE IF EXISTS `LichTrinh`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `LichTrinh` (
  `maLichTrinh` varchar(15) NOT NULL,
  `ThoiGianDuKienDen` datetime(6) DEFAULT NULL,
  `ThoiGianKhoiHanh` datetime(6) DEFAULT NULL,
  `trangThai` bit(1) NOT NULL,
  `maChuyenTau` varchar(15) DEFAULT NULL,
  `maTau` varchar(10) DEFAULT NULL,
  PRIMARY KEY (`maLichTrinh`),
  KEY `FKk2y8alhyhs85tmo7sw5hof39d` (`maChuyenTau`),
  KEY `FKi7thh3wuwsx08j4fthutet18x` (`maTau`),
  CONSTRAINT `FKi7thh3wuwsx08j4fthutet18x` FOREIGN KEY (`maTau`) REFERENCES `Tau` (`maTau`),
  CONSTRAINT `FKk2y8alhyhs85tmo7sw5hof39d` FOREIGN KEY (`maChuyenTau`) REFERENCES `ChuyenTau` (`maChuyenTau`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `LichTrinh` WRITE;
/*!40000 ALTER TABLE `LichTrinh` DISABLE KEYS */;
INSERT INTO `LichTrinh` VALUES
('LT20251219001','2025-12-20 07:00:00.000000','2025-12-19 01:00:00.000000',0x01,'CT00101','T001'),
('LT20251219002','2025-12-20 10:00:00.000000','2025-12-19 03:00:00.000000',0x01,'CT00101','T007'),
('LT20251219003','2025-12-20 20:00:00.000000','2025-12-19 15:00:00.000000',0x01,'CT00101','T006'),
('LT20251219006','2025-12-19 14:00:00.000000','2025-12-19 06:30:00.000000',0x01,'CT00103','T003'),
('LT20251220001','2025-12-21 07:00:00.000000','2025-12-20 01:00:00.000000',0x01,'CT00101','T001'),
('LT20251220002','2025-12-21 10:00:00.000000','2025-12-20 03:00:00.000000',0x01,'CT00101','T007'),
('LT20251220003','2025-12-21 20:00:00.000000','2025-12-20 15:00:00.000000',0x01,'CT00101','T006'),
('LT20251220006','2025-12-20 14:00:00.000000','2025-12-20 06:30:00.000000',0x01,'CT00103','T003'),
('LT20251221001','2025-12-22 07:00:00.000000','2025-12-21 01:00:00.000000',0x01,'CT00101','T001'),
('LT20251221002','2025-12-22 10:00:00.000000','2025-12-21 03:00:00.000000',0x01,'CT00101','T007'),
('LT20251221003','2025-12-22 20:00:00.000000','2025-12-21 15:00:00.000000',0x01,'CT00101','T006'),
('LT20251221006','2025-12-21 14:00:00.000000','2025-12-21 06:30:00.000000',0x01,'CT00103','T003'),
('LT202512220001','2025-12-22 02:00:00.000000','2025-12-22 00:00:00.000000',0x01,'CT00028','T006'),
('LT202512220002','2025-12-22 04:00:00.000000','2025-12-22 02:00:00.000000',0x01,'CT00028','T006'),
('LT202512220003','2025-12-22 06:00:00.000000','2025-12-22 04:00:00.000000',0x01,'CT00028','T006'),
('LT202512220004','2025-12-22 08:00:00.000000','2025-12-22 06:00:00.000000',0x01,'CT00028','T006'),
('LT202512220005','2025-12-22 10:00:00.000000','2025-12-22 08:00:00.000000',0x01,'CT00028','T006'),
('LT202512220006','2025-12-22 12:00:00.000000','2025-12-22 10:00:00.000000',0x01,'CT00028','T006'),
('LT202512220007','2025-12-22 14:00:00.000000','2025-12-22 12:00:00.000000',0x01,'CT00028','T006'),
('LT202512220008','2025-12-22 16:00:00.000000','2025-12-22 14:00:00.000000',0x01,'CT00028','T006'),
('LT20251228006','2025-12-28 14:00:00.000000','2025-12-28 06:30:00.000000',0x01,'CT00103','T003');
/*!40000 ALTER TABLE `LichTrinh` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;
DROP TABLE IF EXISTS `LoaiTau`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `LoaiTau` (
  `maLoaiTau` varchar(10) NOT NULL,
  `tenLoaiTau` varchar(50) NOT NULL,
  PRIMARY KEY (`maLoaiTau`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `LoaiTau` WRITE;
/*!40000 ALTER TABLE `LoaiTau` DISABLE KEYS */;
INSERT INTO `LoaiTau` VALUES
('HN','Tàu Hà Nội'),
('SE','Tàu thống nhất'),
('SNT','Tàu Sài Gòn - Nha Trang'),
('SPT','Tàu Sài Gòn - Phan Thiết'),
('TN','Tàu Bắc Nam');
/*!40000 ALTER TABLE `LoaiTau` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;
DROP TABLE IF EXISTS `LoaiToa`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `LoaiToa` (
  `maLoaiToa` varchar(5) NOT NULL,
  `tenLoaiToa` varchar(50) NOT NULL,
  PRIMARY KEY (`maLoaiToa`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `LoaiToa` WRITE;
/*!40000 ALTER TABLE `LoaiToa` DISABLE KEYS */;
INSERT INTO `LoaiToa` VALUES
('GC','Ghế cứng'),
('GM','Ghế mềm điều hòa'),
('GN4','Giường nằm khoang 4'),
('GN6','Giường nằm khoang 6'),
('VIP','Toa VIP');
/*!40000 ALTER TABLE `LoaiToa` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;
DROP TABLE IF EXISTS `LoaiVe`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `LoaiVe` (
  `maLoaiVe` varchar(10) NOT NULL,
  `mucGiamGia` decimal(3,2) NOT NULL,
  `tenLoaiVe` varchar(50) NOT NULL,
  PRIMARY KEY (`maLoaiVe`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `LoaiVe` WRITE;
/*!40000 ALTER TABLE `LoaiVe` DISABLE KEYS */;
INSERT INTO `LoaiVe` VALUES
('LV01',0.00,'Người lớn'),
('LV02',0.20,'Trẻ em'),
('LV03',0.10,'Sinh viên'),
('LV04',0.15,'Người cao tuổi'),
('LV05',0.25,'Người khuyết tật');
/*!40000 ALTER TABLE `LoaiVe` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;
DROP TABLE IF EXISTS `NhanVien`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `NhanVien` (
  `maNhanVien` varchar(11) NOT NULL,
  `ChucVu` varchar(50) DEFAULT NULL,
  `Email` varchar(100) DEFAULT NULL,
  `GioiTinh` bit(1) DEFAULT NULL,
  `hoTen` varchar(100) NOT NULL,
  `NgaySinh` date DEFAULT NULL,
  `NgayVaoLam` date DEFAULT NULL,
  `SoCCCD` varchar(12) DEFAULT NULL,
  `SoDienThoai` varchar(15) DEFAULT NULL,
  `TrangThai` varchar(30) DEFAULT NULL,
  PRIMARY KEY (`maNhanVien`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `NhanVien` WRITE;
/*!40000 ALTER TABLE `NhanVien` DISABLE KEYS */;
INSERT INTO `NhanVien` VALUES
('NV001','NhanVienBanVe','nam.nv@railway.vn',0x01,'Nguyễn Văn Nam','1990-05-15','2020-01-10','079090001234','0987654321','DangLam'),
('NV002','NhanVienBanVe','lan.tt@railway.vn',0x00,'Trần Thị Lan','1992-08-20','2021-02-15','079092001235','0976543210','DangLam'),
('NV003','QuanLyGa','huy.lq@railway.vn',0x01,'Lê Quang Huy','1988-03-10','2018-05-20','079088001236','0965432109','DangLam'),
('NV004','QuanLyGa','long@gmail.com',0x00,'Nguyễn Thành Long','1992-08-20','2021-02-15','079092001777','0976543211','DangLam'),
('NV005','QuanLyGa','hao@gmail.com',0x00,'Trần Thế Hào','1992-08-20','2021-02-15','079092001235','0976543212','DangLam'),
('NV006','QuanLyGa','nguyen@gmail.com',0x00,'Nguyễn Nam Trung Nguyên','1992-08-20','2021-02-15','079092001236','0976543213','DangLam'),
('NV007','NhanVienBanVe','anh@gmail.com',0x00,'Trần Quốc Anh','1992-08-20','2021-02-15','079092001237','0976543214','DangLam'),
('NV008','QuanLyGa','an@gmail.com',0x00,'Trần Quốc An','1992-08-20','2021-02-15','079092001238','0976543215','DangLam'),
('NV009','NhanVienBanVe','test@gmail.com',0x00,'Trần Văn Test','2020-10-23','2025-02-15','099092001238','0776543215','DangLam'),
('NV010','NhanVienBanVe','tuan.pm@railway.vn',0x01,'Phạm Minh Tuấn','1991-04-12','2021-03-01','079091000001','0987000001','DangLam'),
('NV011','NhanVienBanVe','hong.nt@railway.vn',0x00,'Nguyễn Thị Hồng','1993-06-18','2022-05-10','079091000002','0987000002','DangLam'),
('NV012','QuanLyGa','tuan.la@railway.vn',0x01,'Lê Anh Tuấn','1989-02-20','2020-08-01','079091000003','0987000003','DangLam'),
('NV013','NhanVienBanVe','mai.tt@railway.vn',0x00,'Trần Thị Mai','1994-11-05','2022-09-15','079091000004','0987000004','DangLam'),
('NV014','QuanLyGa','bao.vq@railway.vn',0x01,'Võ Quốc Bảo','1990-07-22','2021-01-20','079091000005','0987000005','DangLam'),
('NV015','NhanVienBanVe','anh.dn@railway.vn',0x00,'Đặng Ngọc Ánh','1995-03-14','2023-02-01','079091000006','0987000006','DangLam'),
('NV016','QuanLyGa','long.nh@railway.vn',0x01,'Nguyễn Hoàng Long','1988-12-30','2019-06-10','079091000007','0987000007','DangLam'),
('NV017','NhanVienBanVe','thanh.bt@railway.vn',0x00,'Bùi Thị Thanh','1996-09-09','2023-03-18','079091000008','0987000008','DangLam'),
('NV018','NhanVienBanVe','duc.pv@railway.vn',0x01,'Phan Văn Đức','1992-01-25','2020-10-05','079091000009','0987000009','DangLam'),
('NV019','NhanVienBanVe','lananh.nt@railway.vn',0x00,'Nguyễn Thị Lan Anh','1993-08-17','2021-11-11','079091000010','0987000010','DangLam'),
('NV020','QuanLyGa','khang.lm@railway.vn',0x01,'Lý Minh Khang','1987-05-06','2018-04-01','079091000011','0987000011','DangLam');
/*!40000 ALTER TABLE `NhanVien` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;
DROP TABLE IF EXISTS `TaiKhoan`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `TaiKhoan` (
  `userID` int(11) NOT NULL AUTO_INCREMENT,
  `createdDate` date DEFAULT NULL,
  `email` varchar(100) NOT NULL,
  `password` varchar(255) NOT NULL,
  `role` enum('QUANLY','NHANVIEN') NOT NULL,
  `status` bit(1) NOT NULL,
  `userName` varchar(100) NOT NULL,
  `maNhanVien` varchar(11) DEFAULT NULL,
  PRIMARY KEY (`userID`),
  UNIQUE KEY `UK_jt4mx9cx0q0bmhm2isdaejm4e` (`email`),
  KEY `FK9lupyi9pufop3bkwjm4ig97u` (`maNhanVien`),
  CONSTRAINT `FK9lupyi9pufop3bkwjm4ig97u` FOREIGN KEY (`maNhanVien`) REFERENCES `NhanVien` (`maNhanVien`)
) ENGINE=InnoDB AUTO_INCREMENT=27 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `TaiKhoan` WRITE;
/*!40000 ALTER TABLE `TaiKhoan` DISABLE KEYS */;
INSERT INTO `TaiKhoan` VALUES
(7,'2025-12-19','nam.nv@railway.vn','123456','NHANVIEN',0x01,'Nguyễn Văn Nam','NV001'),
(8,'2025-12-19','lan.tt@railway.vn','123456','NHANVIEN',0x01,'Trần Thị Lan','NV002'),
(9,'2025-12-19','anh@gmail.com','123456','NHANVIEN',0x01,'Trần Quốc Anh','NV007'),
(11,'2025-12-19','tuan.pm@railway.vn','123456','NHANVIEN',0x01,'Phạm Minh Tuấn','NV010'),
(12,'2025-12-19','hong.nt@railway.vn','123456','NHANVIEN',0x01,'Nguyễn Thị Hồng','NV011'),
(13,'2025-12-19','mai.tt@railway.vn','123456','NHANVIEN',0x01,'Trần Thị Mai','NV013'),
(14,'2025-12-19','anh.dn@railway.vn','123456','NHANVIEN',0x01,'Đặng Ngọc Ánh','NV015'),
(15,'2025-12-19','thanh.bt@railway.vn','123456','NHANVIEN',0x01,'Bùi Thị Thanh','NV017'),
(16,'2025-12-19','duc.pv@railway.vn','123456','NHANVIEN',0x01,'Phan Văn Đức','NV018'),
(17,'2025-12-19','huy.lq@railway.vn','123456','QUANLY',0x01,'Lê Quang Huy','NV003'),
(18,'2025-12-19','long@gmail.com','123456','NHANVIEN',0x01,'Nguyễn Thành Long','NV004'),
(19,'2025-12-19','hao@gmail.com','123456','QUANLY',0x01,'Trần Thế Hào','NV005'),
(20,'2025-12-19','nguyen@gmail.com','123456','QUANLY',0x01,'Nguyễn Nam Trung Nguyên','NV006'),
(21,'2025-12-19','an@gmail.com','123456','QUANLY',0x01,'Trần Quốc An','NV008'),
(22,'2025-12-19','tuan.la@railway.vn','123456','QUANLY',0x01,'Lê Anh Tuấn','NV012'),
(23,'2025-12-19','bao.vq@railway.vn','123456','QUANLY',0x01,'Võ Quốc Bảo','NV014'),
(24,'2025-12-19','long.nh@railway.vn','123456','QUANLY',0x01,'Nguyễn Hoàng Long','NV016'),
(25,'2025-12-19','khang.lm@railway.vn','123456','QUANLY',0x01,'Lý Minh Khang','NV020'),
(26,'2025-12-19','tai.pd@railway.vn','123456','QUANLY',0x01,'Phạm Đức Tài','NV024');
/*!40000 ALTER TABLE `TaiKhoan` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;
DROP TABLE IF EXISTS `Tau`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `Tau` (
  `maTau` varchar(10) NOT NULL,
  `tenTau` varchar(100) NOT NULL,
  `trangThai` bit(1) NOT NULL,
  `maLoaiTau` varchar(10) DEFAULT NULL,
  PRIMARY KEY (`maTau`),
  KEY `FK39xs4ql61jbco9wuij0d9xiis` (`maLoaiTau`),
  CONSTRAINT `FK39xs4ql61jbco9wuij0d9xiis` FOREIGN KEY (`maLoaiTau`) REFERENCES `LoaiTau` (`maLoaiTau`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `Tau` WRITE;
/*!40000 ALTER TABLE `Tau` DISABLE KEYS */;
INSERT INTO `Tau` VALUES
('T001','SE1 - Sài Gòn Hà Nội',0x01,'SE'),
('T002','SE2 - Hà Nội Sài Gòn',0x01,'SE'),
('T003','SNT1 - Sài Gòn Nha Trang',0x01,'SNT'),
('T004','SPT1 - Sài Gòn Phan Thiết',0x01,'SPT'),
('T005','TN1 - Đà Nẵng Huế',0x01,'TN'),
('T006','Tàu Bắc Nam',0x01,'TN'),
('T007','SE3 - Sài Gòn Hà Nội',0x01,'SE'),
('T008','SE4 - Hà Nội Sài Gòn',0x01,'SE'),
('T009','SNT2 - Nha Trang Sài Gòn',0x01,'SNT'),
('T010','SPT2 - Phan Thiết Sài Gòn',0x01,'SPT');
/*!40000 ALTER TABLE `Tau` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;
DROP TABLE IF EXISTS `Toa`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `Toa` (
  `maToa` varchar(20) NOT NULL,
  `soLuongGhe` int(11) NOT NULL,
  `soToa` int(11) NOT NULL,
  `loaiToa` varchar(5) DEFAULT NULL,
  `maTau` varchar(10) DEFAULT NULL,
  PRIMARY KEY (`maToa`),
  KEY `FKognyi9drpr0u3xw65xt8ro677` (`loaiToa`),
  KEY `FK58ks51lpols9l2pv8p5dyi1ja` (`maTau`),
  CONSTRAINT `FK58ks51lpols9l2pv8p5dyi1ja` FOREIGN KEY (`maTau`) REFERENCES `Tau` (`maTau`),
  CONSTRAINT `FKognyi9drpr0u3xw65xt8ro677` FOREIGN KEY (`loaiToa`) REFERENCES `LoaiToa` (`maLoaiToa`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `Toa` WRITE;
/*!40000 ALTER TABLE `Toa` DISABLE KEYS */;
INSERT INTO `Toa` VALUES
('T001-01-GC',24,1,'GC','T001'),
('T001-02-GC',24,2,'GC','T001'),
('T001-03-GM',24,3,'GM','T001'),
('T001-04-GM',24,4,'GM','T001'),
('T001-05-GN4',24,5,'GN4','T001'),
('T001-06-GN4',24,6,'GN4','T001'),
('T001-07-GN6',24,7,'GN6','T001'),
('T001-08-GN6',24,8,'GN6','T001'),
('T001-09-VIP',24,9,'VIP','T001'),
('T001-10-VIP',24,10,'VIP','T001'),
('T002-01-GC',24,1,'GC','T002'),
('T002-02-GC',24,2,'GC','T002'),
('T002-03-GM',24,3,'GM','T002'),
('T002-04-GM',24,4,'GM','T002'),
('T002-05-GN4',24,5,'GN4','T002'),
('T002-06-GN4',24,6,'GN4','T002'),
('T002-07-GN6',24,7,'GN6','T002'),
('T002-08-GN6',24,8,'GN6','T002'),
('T002-09-VIP',24,9,'VIP','T002'),
('T002-10-VIP',24,10,'VIP','T002');
/*!40000 ALTER TABLE `Toa` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;
DROP TABLE IF EXISTS `Ve`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `Ve` (
  `maVe` varchar(20) NOT NULL,
  `giaGiam` decimal(12,2) NOT NULL,
  `giaVe` decimal(12,2) NOT NULL,
  `khuHoi` bit(1) NOT NULL,
  `soCCCD` varchar(12) NOT NULL,
  `tenHanhKhach` varchar(100) NOT NULL,
  `tinhTrangVe` varchar(20) NOT NULL,
  `maSoCho` varchar(30) DEFAULT NULL,
  `maHD` varchar(15) DEFAULT NULL,
  `maKH` varchar(10) DEFAULT NULL,
  `maLichTrinh` varchar(15) DEFAULT NULL,
  `maLoaiVe` varchar(10) DEFAULT NULL,
  PRIMARY KEY (`maVe`),
  KEY `FKhpla8jcyta5fn6bc3nxorm8s4` (`maSoCho`),
  KEY `FKsgpoelfva7lm5xrdiw511rr30` (`maHD`),
  KEY `FKggqw2jvs01xld4hymexdgbosl` (`maKH`),
  KEY `FK2abkbog5m4s03987fifptts37` (`maLichTrinh`),
  KEY `FKdfotwcpewqccfoe042qg9qqxp` (`maLoaiVe`),
  CONSTRAINT `FK2abkbog5m4s03987fifptts37` FOREIGN KEY (`maLichTrinh`) REFERENCES `LichTrinh` (`maLichTrinh`),
  CONSTRAINT `FKdfotwcpewqccfoe042qg9qqxp` FOREIGN KEY (`maLoaiVe`) REFERENCES `LoaiVe` (`maLoaiVe`),
  CONSTRAINT `FKggqw2jvs01xld4hymexdgbosl` FOREIGN KEY (`maKH`) REFERENCES `KhachHang` (`maKH`),
  CONSTRAINT `FKhpla8jcyta5fn6bc3nxorm8s4` FOREIGN KEY (`maSoCho`) REFERENCES `ChoNgoi` (`maChoNgoi`),
  CONSTRAINT `FKsgpoelfva7lm5xrdiw511rr30` FOREIGN KEY (`maHD`) REFERENCES `HoaDon` (`maHD`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `Ve` WRITE;
/*!40000 ALTER TABLE `Ve` DISABLE KEYS */;
INSERT INTO `Ve` VALUES
('V2025010107220',0.00,165000.00,0x00,'066205004622','Phạm Minh Tân','Đã bán','T001-01-GC-S01','HD202512190001','KH006','LT20251228006','LV01'),
('V2025010107221',33000.00,132000.00,0x00,'066205004623','Nguyễn Thị Thu Hà','Đã bán','T001-01-GC-S02','HD202512190002','KH007','LT20251228006','LV02'),
('V2025010107222',16500.00,148500.00,0x00,'066205004624','Lê Quốc Bảo','Đã bán','T001-01-GC-S03','HD202512190003','KH008','LT20251228006','LV03'),
('V2025010107223',24750.00,140250.00,0x00,'066205004625','Trần Thị Kim Oanh','Đã bán','T001-01-GC-S04','HD202512190004','KH009','LT20251228006','LV04'),
('V2025010107224',41250.00,123750.00,0x00,'066205004626','Võ Minh Long','Đã bán','T001-01-GC-S05','HD202512190005','KH010','LT20251228006','LV05'),
('V2025010107225',0.00,165000.00,0x00,'066205004627','Nguyễn Hoàng Anh','Đã bán','T001-01-GC-S06','HD202512190006','KH011','LT20251228006','LV01'),
('V2025010107226',33000.00,132000.00,0x00,'066205004628','Phan Thị Mỹ Duyên','Đã bán','T001-01-GC-S07','HD202512190007','KH012','LT20251228006','LV02'),
('V2025010107227',16500.00,148500.00,0x00,'066205004629','Bùi Quốc Khánh','Đã bán','T001-01-GC-S08','HD202512190008','KH013','LT20251228006','LV03'),
('V2025010107228',24750.00,140250.00,0x00,'066205004630','Đỗ Thị Minh Châu','Đã bán','T001-01-GC-S09','HD202512190009','KH014','LT20251228006','LV04'),
('V2025010107229',41250.00,123750.00,0x00,'066205004631','Ngô Văn Phúc','Đã bán','T001-01-GC-S10','HD202512190010','KH015','LT20251228006','LV05'),
('V2025010107230',0.00,165000.00,0x00,'066205004632','Lý Minh Khang','Đã bán','T001-01-GC-S11','HD202512190011','KH016','LT20251228006','LV01'),
('V2025010107231',33000.00,132000.00,0x00,'066205004633','Nguyễn Thị Lan Anh','Đã bán','T001-01-GC-S12','HD202512190012','KH017','LT20251228006','LV02'),
('V2025010107232',16500.00,148500.00,0x00,'066205004634','Phạm Đức Tài','Đã bán','T001-01-GC-S13','HD202512190013','KH018','LT20251228006','LV03'),
('V2025010107233',24750.00,140250.00,0x00,'066205004635','Hoàng Thị Bích Ngọc','Đã bán','T001-01-GC-S14','HD202512190014','KH019','LT20251228006','LV04'),
('V2025010107234',41250.00,123750.00,0x00,'066205004636','Trần Minh Quân','Đã bán','T001-01-GC-S15','HD202512190015','KH020','LT20251228006','LV05'),
('V2025010107235',0.00,165000.00,0x00,'066205004637','Lê Thị Diệu Linh','Đã bán','T001-01-GC-S16','HD202512190016','KH021','LT20251228006','LV01'),
('V2025010107236',33000.00,132000.00,0x00,'066205004638','Vũ Hoàng Nam','Đã bán','T001-01-GC-S17','HD202512190017','KH022','LT20251228006','LV02'),
('V2025010107237',16500.00,148500.00,0x00,'066205004639','Nguyễn Trung Kiên','Đã bán','T001-01-GC-S18','HD202512190018','KH023','LT20251228006','LV03'),
('V2025010107238',24750.00,140250.00,0x00,'066205004640','Đặng Thị Thu Trang','Đã bán','T001-01-GC-S19','HD202512190019','KH024','LT20251228006','LV04'),
('V2025010107239',41250.00,123750.00,0x00,'066205004641','Phan Thị Thu Thảo','Đã bán','T001-01-GC-S20','HD202512190020','KH025','LT20251228006','LV05');
/*!40000 ALTER TABLE `Ve` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*M!100616 SET NOTE_VERBOSITY=@OLD_NOTE_VERBOSITY */;

