-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1:65534
-- Generation Time: Dec 07, 2026 at 08:08 PM
-- Server version: 11.8.6-MariaDB-5ubuntu0.1 from Ubuntu
-- PHP Version: 8.3.37

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `piox`
--
-- piox colorize

-- --------------------------------------------------------

--
-- Table structure for table `ChiTietHoaDon`
--

CREATE TABLE `ChiTietHoaDon` (
  `maHD` varchar(20) NOT NULL,
  `soDong` int(11) NOT NULL CHECK (`soDong` > 0),
  `maSP` varchar(20) DEFAULT NULL,
  `maSuDungDV` varchar(20) DEFAULT NULL,
  `soLuong` int(11) NOT NULL CHECK (`soLuong` > 0),
  `donGia` decimal(18,2) NOT NULL CHECK (`donGia` >= 0)
) ;

--
-- Dumping data for table `ChiTietHoaDon`
--

INSERT INTO `ChiTietHoaDon` (`maHD`, `soDong`, `maSP`, `maSuDungDV`, `soLuong`, `donGia`) VALUES
('HD0001', 1, 'SP003', NULL, 1, 450000.00),
('HD0001', 2, 'SP001', NULL, 2, 50000.00),
('HD0002', 1, 'SP006', NULL, 2, 120000.00),
('HD0002', 2, 'SP004', NULL, 1, 90000.00),
('HD0002', 3, NULL, 'SH0000', 1, 300000.00),
('HD0003', 1, 'SP003', NULL, 1, 450000.00),
('HD0003', 2, 'SP001', NULL, 2, 50000.00),
('HD0004', 1, 'SP006', NULL, 2, 120000.00),
('HD0004', 2, 'SP004', NULL, 1, 90000.00),
('HD0004', 3, NULL, 'SH0001', 1, 300000.00),
('HD0005', 1, 'SP003', NULL, 1, 450000.00),
('HD0005', 2, 'SP001', NULL, 2, 50000.00),
('HD0006', 1, 'SP006', NULL, 2, 120000.00),
('HD0006', 2, 'SP004', NULL, 1, 90000.00),
('HD0006', 3, NULL, 'SH0002', 1, 300000.00),
('HD0007', 1, 'SP003', NULL, 1, 450000.00),
('HD0007', 2, 'SP001', NULL, 2, 50000.00),
('HD0008', 1, 'SP006', NULL, 2, 120000.00),
('HD0008', 2, 'SP004', NULL, 1, 90000.00),
('HD0008', 3, NULL, 'SH0003', 1, 300000.00),
('HD0009', 1, 'SP003', NULL, 1, 450000.00),
('HD0009', 2, 'SP001', NULL, 2, 50000.00),
('HD0010', 1, 'SP006', NULL, 2, 120000.00),
('HD0010', 2, 'SP004', NULL, 1, 90000.00),
('HD0010', 3, NULL, 'SH0004', 1, 300000.00),
('HD0011', 1, 'SP003', NULL, 1, 450000.00),
('HD0011', 2, 'SP001', NULL, 2, 50000.00),
('HD0012', 1, 'SP006', NULL, 2, 120000.00),
('HD0012', 2, 'SP004', NULL, 1, 90000.00),
('HD0012', 3, NULL, 'SH0005', 1, 300000.00),
('HD0013', 1, 'SP003', NULL, 1, 450000.00),
('HD0013', 2, 'SP001', NULL, 2, 50000.00),
('HD0014', 1, 'SP006', NULL, 2, 120000.00),
('HD0014', 2, 'SP004', NULL, 1, 90000.00),
('HD0014', 3, NULL, 'SH0006', 1, 300000.00),
('HD0015', 1, NULL, 'SD0004', 1, 200000.00),
('HD0016', 1, NULL, 'SD0008', 1, 250000.00),
('HD0016', 2, NULL, 'SD0007', 1, 150000.00),
('HD0016', 3, NULL, 'SD0006', 1, 50000.00),
('HD0017', 1, 'SP002', NULL, 1, 22000.00),
('HD0017', 2, NULL, 'SD0003', 1, 150000.00),
('HD0018', 1, 'SP002', NULL, 1, 22000.00),
('HD0018', 2, 'SP003', NULL, 1, 450000.00),
('HD0018', 3, 'SP004', NULL, 1, 90000.00),
('HD0018', 4, 'SP001', NULL, 1, 50000.00),
('HD0018', 5, 'SP006', NULL, 1, 120000.00),
('HD0019', 1, NULL, 'SD0012', 1, 250000.00),
('HD0020', 1, 'SP003', NULL, 1, 450000.00),
('HD0020', 2, 'SP002', NULL, 1, 22000.00),
('HD0021', 1, 'SP004', NULL, 1, 90000.00),
('HD0021', 2, 'SP003', NULL, 1, 450000.00),
('HD0022', 1, 'SP003', NULL, 1, 450000.00),
('HD0022', 2, 'SP006', NULL, 1, 120000.00),
('HD0023', 1, 'SP006', NULL, 1, 120000.00),
('HD0023', 2, 'SP003', NULL, 1, 450000.00),
('HD0023', 3, 'SP004', NULL, 1, 90000.00),
('HD0024', 1, 'SP003', NULL, 1, 450000.00),
('HD0024', 2, 'SP001', NULL, 1, 50000.00),
('HD0024', 3, 'SP006', NULL, 1, 120000.00),
('HD0024', 4, 'SP004', NULL, 1, 90000.00),
('HD0024', 5, 'SP002', NULL, 7, 22000.00),
('HD0024', 6, NULL, 'SD0002', 1, 250000.00),
('HD0025', 1, NULL, 'SD0011', 1, 50000.00),
('HD0025', 2, NULL, 'SD0010', 1, 300000.00),
('HD0026', 1, 'SP006', NULL, 1, 120000.00),
('HD0026', 2, 'SP007', NULL, 200, 95000.00),
('HD0027', 1, 'SP004', NULL, 100, 90000.00),
('HD0028', 1, 'SP010', NULL, 100, 500000.00),
('HD0029', 1, 'SP011', NULL, 300, 40000.00),
('HD0030', 1, NULL, 'SD0013', 1, 50000.00),
('HD0030', 2, 'SP001', NULL, 1, 50000.00),
('HD0031', 1, 'SP011', NULL, 7, 40000.00),
('HD0032', 1, 'SP010', NULL, 1, 500000.00),
('HD0032', 2, 'SP001', NULL, 1, 50000.00),
('HD0032', 3, 'SP007', NULL, 1, 95000.00),
('HD0033', 1, 'SP007', NULL, 1, 95000.00),
('HD0033', 2, 'SP010', NULL, 1, 500000.00),
('HD0033', 3, 'SP011', NULL, 1, 40000.00),
('HD0034', 1, 'SP011', NULL, 6, 40000.00),
('HD0035', 1, 'SP011', NULL, 1, 40000.00),
('HD0036', 1, 'SP012', NULL, 290, 60000.00),
('HD0037', 1, 'SP012', NULL, 2, 60000.00),
('HD0038', 1, 'SP012', NULL, 5, 60000.00),
('HD0039', 1, 'SP011', NULL, 1, 40000.00),
('HD0040', 1, 'SP011', NULL, 1, 40000.00),
('HD0041', 1, 'SP001', NULL, 1, 50000.00),
('HD0042', 1, 'SP001', NULL, 1, 50000.00);

-- --------------------------------------------------------

--
-- Table structure for table `ChuCuaHang`
--

CREATE TABLE `ChuCuaHang` (
  `maChu` varchar(20) NOT NULL,
  `hoTen` varchar(100) NOT NULL,
  `soDienThoai` varchar(10) NOT NULL,
  `email` varchar(254) NOT NULL,
  `diaChi` varchar(255) NOT NULL,
  `thongTinCuaHang` varchar(500) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `ChuCuaHang`
--

INSERT INTO `ChuCuaHang` (`maChu`, `hoTen`, `soDienThoai`, `email`, `diaChi`, `thongTinCuaHang`) VALUES
('CH001', 'Trần Ngọc Bảo', '0901234567', 'bao.tran@piox.vn', '28 Nguyễn Văn Cừ, Quận 5, TP.HCM', 'Piox Pet Shop & Care - Chi nhánh trung tâm');

-- --------------------------------------------------------

--
-- Table structure for table `DanhMuc`
--

CREATE TABLE `DanhMuc` (
  `maDM` varchar(20) NOT NULL,
  `maChu` varchar(20) NOT NULL,
  `tenDM` varchar(100) NOT NULL,
  `loai` varchar(20) NOT NULL CHECK (`loai` in ('SAN_PHAM','DICH_VU')),
  `moTa` varchar(500) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `DanhMuc`
--

INSERT INTO `DanhMuc` (`maDM`, `maChu`, `tenDM`, `loai`, `moTa`) VALUES
('DM001', 'CH001', 'Thức ăn', 'SAN_PHAM', 'Thức ăn hạt, pate cho chó mèo'),
('DM002', 'CH001', 'Phụ kiện', 'SAN_PHAM', 'Vòng cổ, đồ chơi, dây dắt'),
('DM003', 'CH001', 'Vệ sinh', 'SAN_PHAM', 'Sữa tắm, cát vệ sinh'),
('DM004', 'CH001', 'Chăm sóc cơ bản', 'DICH_VU', 'Tắm, vệ sinh'),
('DM005', 'CH001', 'Làm đẹp', 'DICH_VU', 'Cắt tỉa, tạo kiểu'),
('DM006', 'CH001', 'Khách sạn thú cưng', 'DICH_VU', 'Lưu trú');

-- --------------------------------------------------------

--
-- Table structure for table `DichVu`
--

CREATE TABLE `DichVu` (
  `maDV` varchar(20) NOT NULL,
  `maDM` varchar(20) NOT NULL,
  `tenDV` varchar(150) NOT NULL,
  `giaDV` decimal(18,2) NOT NULL CHECK (`giaDV` > 0),
  `thoiLuong` int(11) DEFAULT NULL CHECK (`thoiLuong` > 0),
  `loaiThuCung` varchar(100) DEFAULT NULL,
  `moTa` varchar(500) DEFAULT NULL,
  `trangThai` varchar(30) NOT NULL DEFAULT 'HOAT_DONG' CHECK (`trangThai` in ('HOAT_DONG','TAM_NGUNG'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `DichVu`
--

INSERT INTO `DichVu` (`maDV`, `maDM`, `tenDV`, `giaDV`, `thoiLuong`, `loaiThuCung`, `moTa`, `trangThai`) VALUES
('DV001', 'DM004', 'Tắm vệ sinh', 150000.00, 45, 'Chó dưới 5 kg', 'Chăm sóc cơ bản', 'HOAT_DONG'),
('DV002', 'DM005', 'Tắm & cắt tỉa', 300000.00, 90, 'Chó dưới 5 kg', 'Chăm sóc toàn diện', 'HOAT_DONG'),
('DV003', 'DM005', 'Cắt tỉa lông', 200000.00, 60, 'Chó, mèo', 'Làm đẹp - vệ sinh tai & móng', 'HOAT_DONG'),
('DV004', 'DM006', 'Lưu trú', 250000.00, 1440, 'Chó, mèo', 'Khách sạn thú cưng - theo ngày', 'HOAT_DONG'),
('DV005', 'DM004', 'Vệ sinh tai & cắt móng', 50000.00, 20, 'Chó, mèo', 'Dịch vụ bổ sung', 'HOAT_DONG'),
('DV006', 'DM004', 'Vệ sinh tai & cắt móng', 50000.00, 20, 'Chó, mèo', 'Dịch vụ bổ sung', 'HOAT_DONG'),
('DV007', 'DM005', 'Vệ sinh tai & cắt móng', 50000.00, 20, 'Chó, mèo', 'Dịch vụ bổ sung', 'HOAT_DONG');

-- --------------------------------------------------------

--
-- Table structure for table `HoaDon`
--

CREATE TABLE `HoaDon` (
  `maHD` varchar(20) NOT NULL,
  `ngayLap` datetime NOT NULL DEFAULT current_timestamp(),
  `maNV` varchar(20) NOT NULL,
  `maKH` varchar(20) DEFAULT NULL,
  `maKM` varchar(20) DEFAULT NULL,
  `phuongThucTT` varchar(20) DEFAULT NULL CHECK (`phuongThucTT` in ('TIEN_MAT','CHUYEN_KHOAN','THE')),
  `tienKhachDua` decimal(18,2) DEFAULT NULL CHECK (`tienKhachDua` >= 0),
  `trangThai` varchar(30) NOT NULL DEFAULT 'CHO_THANH_TOAN' CHECK (`trangThai` in ('CHO_THANH_TOAN','DA_THANH_TOAN','DA_HUY')),
  `lyDoHuy` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `HoaDon`
--

INSERT INTO `HoaDon` (`maHD`, `ngayLap`, `maNV`, `maKH`, `maKM`, `phuongThucTT`, `tienKhachDua`, `trangThai`, `lyDoHuy`) VALUES
('HD0001', '2026-11-10 19:00:11', 'NV001', 'KH0128', NULL, 'TIEN_MAT', 1000000.00, 'DA_THANH_TOAN', NULL),
('HD0002', '2026-11-10 19:00:11', 'NV002', 'KH0129', NULL, 'CHUYEN_KHOAN', NULL, 'DA_THANH_TOAN', NULL),
('HD0003', '2026-11-09 19:00:11', 'NV001', 'KH0128', NULL, 'TIEN_MAT', 1000000.00, 'DA_THANH_TOAN', NULL),
('HD0004', '2026-11-09 19:00:11', 'NV002', 'KH0129', NULL, 'CHUYEN_KHOAN', NULL, 'DA_THANH_TOAN', NULL),
('HD0005', '2026-11-08 19:00:11', 'NV001', 'KH0128', NULL, 'TIEN_MAT', 1000000.00, 'DA_THANH_TOAN', NULL),
('HD0006', '2026-11-08 19:00:11', 'NV002', 'KH0129', NULL, 'CHUYEN_KHOAN', NULL, 'DA_THANH_TOAN', NULL),
('HD0007', '2026-11-07 19:00:11', 'NV001', 'KH0128', NULL, 'TIEN_MAT', 1000000.00, 'DA_THANH_TOAN', NULL),
('HD0008', '2026-11-07 19:00:11', 'NV002', 'KH0129', NULL, 'CHUYEN_KHOAN', NULL, 'DA_THANH_TOAN', NULL),
('HD0009', '2026-11-06 19:00:11', 'NV001', 'KH0128', NULL, 'TIEN_MAT', 1000000.00, 'DA_THANH_TOAN', NULL),
('HD0010', '2026-11-06 19:00:11', 'NV002', 'KH0129', NULL, 'CHUYEN_KHOAN', NULL, 'DA_THANH_TOAN', NULL),
('HD0011', '2026-11-05 19:00:11', 'NV001', 'KH0128', NULL, 'TIEN_MAT', 1000000.00, 'DA_THANH_TOAN', NULL),
('HD0012', '2026-11-05 19:00:11', 'NV002', 'KH0129', NULL, 'CHUYEN_KHOAN', NULL, 'DA_THANH_TOAN', NULL),
('HD0013', '2026-11-04 19:00:11', 'NV001', 'KH0128', NULL, 'TIEN_MAT', 1000000.00, 'DA_THANH_TOAN', NULL),
('HD0014', '2026-11-04 19:00:11', 'NV002', 'KH0129', NULL, 'CHUYEN_KHOAN', NULL, 'DA_THANH_TOAN', NULL),
('HD0015', '2026-11-10 12:03:07', 'NV002', 'KH0131', 'KM001', 'TIEN_MAT', 170000.00, 'DA_THANH_TOAN', NULL),
('HD0016', '2026-11-10 12:06:44', 'NV002', 'KH0131', 'KM001', 'CHUYEN_KHOAN', NULL, 'DA_THANH_TOAN', NULL),
('HD0017', '2026-11-10 12:20:00', 'NV002', 'KH0130', NULL, 'CHUYEN_KHOAN', NULL, 'DA_THANH_TOAN', NULL),
('HD0018', '2026-11-10 12:58:30', 'NV002', NULL, 'KM001', 'TIEN_MAT', 550000.00, 'DA_THANH_TOAN', NULL),
('HD0019', '2026-11-10 13:07:36', 'NV002', 'KH0129', 'KM001', 'TIEN_MAT', 250000.00, 'DA_THANH_TOAN', NULL),
('HD0020', '2026-11-10 14:03:55', 'NV002', NULL, NULL, 'TIEN_MAT', 600000.00, 'DA_THANH_TOAN', NULL),
('HD0021', '2026-11-10 14:09:59', 'NV002', NULL, NULL, 'TIEN_MAT', 550000.00, 'DA_THANH_TOAN', NULL),
('HD0022', '2026-11-10 14:17:39', 'NV002', NULL, NULL, 'TIEN_MAT', 570000.00, 'DA_THANH_TOAN', NULL),
('HD0023', '2026-11-10 14:27:10', 'NV002', 'KH0128', NULL, 'TIEN_MAT', 800000.00, 'DA_THANH_TOAN', NULL),
('HD0024', '2026-11-11 05:56:47', 'NV002', 'KH0129', 'KM001', 'TIEN_MAT', 1000000.00, 'DA_THANH_TOAN', NULL),
('HD0025', '2026-11-11 08:07:23', 'NV002', 'KH0133', NULL, 'TIEN_MAT', 350000.00, 'DA_THANH_TOAN', NULL),
('HD0026', '2026-11-11 09:10:20', 'NV002', 'KH0134', NULL, 'TIEN_MAT', 20000000.00, 'DA_THANH_TOAN', NULL),
('HD0027', '2026-12-06 17:09:51', 'NV002', 'KH0128', 'KM001', 'CHUYEN_KHOAN', NULL, 'DA_THANH_TOAN', NULL),
('HD0028', '2026-12-06 17:42:30', 'NV002', 'KH0134', 'KM002', 'TIEN_MAT', 30000000.00, 'DA_THANH_TOAN', NULL),
('HD0029', '2026-12-06 17:50:01', 'NV002', 'KH0134', 'KM002', 'TIEN_MAT', 7500000.00, 'DA_THANH_TOAN', NULL),
('HD0030', '2026-12-07 07:02:20', 'NV002', 'KH0134', 'KM002', 'TIEN_MAT', 50000.00, 'DA_THANH_TOAN', NULL),
('HD0031', '2026-12-07 07:18:53', 'NV002', 'KH0134', 'KM002', 'CHUYEN_KHOAN', NULL, 'DA_THANH_TOAN', NULL),
('HD0032', '2026-12-07 07:25:43', 'NV002', 'KH0134', 'KM002', 'CHUYEN_KHOAN', NULL, 'DA_THANH_TOAN', NULL),
('HD0033', '2026-12-07 07:56:58', 'NV002', 'KH0134', 'KM002', 'CHUYEN_KHOAN', NULL, 'DA_THANH_TOAN', NULL),
('HD0034', '2026-12-07 08:44:57', 'NV002', 'KH0134', 'KM002', 'CHUYEN_KHOAN', NULL, 'DA_THANH_TOAN', NULL),
('HD0035', '2026-12-07 08:46:41', 'NV002', 'KH0134', 'KM002', 'CHUYEN_KHOAN', NULL, 'DA_THANH_TOAN', NULL),
('HD0036', '2026-12-07 08:57:14', 'NV002', 'KH0136', 'KM002', 'TIEN_MAT', 8700000.00, 'DA_THANH_TOAN', NULL),
('HD0037', '2026-12-07 09:10:35', 'NV002', 'KH0134', 'KM002', 'CHUYEN_KHOAN', NULL, 'DA_THANH_TOAN', NULL),
('HD0038', '2026-12-07 09:18:49', 'NV002', NULL, 'KM002', 'TIEN_MAT', 300000.00, 'DA_THANH_TOAN', NULL),
('HD0039', '2026-12-07 15:38:35', 'NV002', NULL, 'KM002', 'CHUYEN_KHOAN', NULL, 'DA_THANH_TOAN', NULL),
('HD0040', '2026-12-07 17:41:28', 'NV011', NULL, 'KM003', 'CHUYEN_KHOAN', NULL, 'DA_THANH_TOAN', NULL),
('HD0041', '2026-12-07 18:24:50', 'NV011', NULL, 'KM005', 'TIEN_MAT', 40000.00, 'DA_THANH_TOAN', NULL),
('HD0042', '2026-12-07 18:44:12', 'NV011', NULL, 'KM005', 'TIEN_MAT', 40000.00, 'DA_THANH_TOAN', NULL);

-- --------------------------------------------------------

--
-- Table structure for table `KhachHang`
--

CREATE TABLE `KhachHang` (
  `maKH` varchar(20) NOT NULL,
  `hoTen` varchar(100) NOT NULL,
  `soDienThoai` varchar(10) NOT NULL,
  `diaChi` varchar(255) DEFAULT NULL,
  `ghiChu` varchar(500) DEFAULT NULL,
  `ngayTao` date NOT NULL DEFAULT curdate()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `KhachHang`
--

INSERT INTO `KhachHang` (`maKH`, `hoTen`, `soDienThoai`, `diaChi`, `ghiChu`, `ngayTao`) VALUES
('KH0128', 'Nguyễn Thu Hà', '0903451286', '28 Nguyễn Văn Cừ, Q.5, TP.HCM', NULL, '2026-01-05'),
('KH0129', 'Trần Minh Khang', '0935554568', '12 Lê Lợi, Q.1, TP.HCM', NULL, '2026-02-11'),
('KH0130', 'Lê Hoàng Nam', '0917777823', '45 Hai Bà Trưng, Q.3, TP.HCM', NULL, '2026-03-02'),
('KH0131', 'Phạm Ngọc Linh', '0988883391', '9 Cách Mạng Tháng 8, Q.10, TP.HCM', NULL, '2026-03-20'),
('KH0132', 'Vũ Đức Huy', '0966665520', '77 Võ Văn Tần, Q.3, TP.HCM', NULL, '2026-04-01'),
('KH0133', 'Do Thanh Tien', '0238238289', 'Xa Nhon Loc', NULL, '2026-11-10'),
('KH0134', 'Trần Ngọc Tân', '0795645277', 'Xã Hoài Hải', NULL, '2026-11-11'),
('KH0135', 'Tran Van Hao', '0324567890', 'Nhà Ga Xe Lửa', NULL, '2026-12-07'),
('KH0136', 'Tiến', '0326530388', '37B Nguyễn Văn Đậu', NULL, '2026-12-07');

-- --------------------------------------------------------

--
-- Table structure for table `KhuyenMai`
--

CREATE TABLE `KhuyenMai` (
  `maKM` varchar(20) NOT NULL,
  `maNV` varchar(20) NOT NULL,
  `tenKM` varchar(150) NOT NULL,
  `loai` varchar(20) NOT NULL,
  `giaTri` decimal(5,2) NOT NULL,
  `dieuKien` varchar(500) DEFAULT NULL,
  `ngayBatDau` date NOT NULL,
  `ngayKetThuc` date NOT NULL,
  `trangThai` varchar(30) NOT NULL DEFAULT 'HOAT_DONG'
) ;

--
-- Dumping data for table `KhuyenMai`
--

INSERT INTO `KhuyenMai` (`maKM`, `maNV`, `tenKM`, `loai`, `giaTri`, `dieuKien`, `ngayBatDau`, `ngayKetThuc`, `trangThai`) VALUES
('KM001', 'NV001', 'PIOX25 - Giảm 25%', 'PHAN_TRAM_25', 25.00, 'Mọi hóa đơn', '2026-01-01', '2026-12-31', 'TAM_NGUNG'),
('KM002', 'NV001', 'PIOX50 - Giảm 50%', 'PHAN_TRAM_50', 50.00, 'Khách thân thiết', '2026-01-01', '2026-12-31', 'TAM_NGUNG'),
('KM003', 'NV002', 'PIOX25 - Giảm 25%', 'PHAN_TRAM_25', 25.00, 'DON_HANG_TREN_500K', '2026-12-08', '2026-12-08', 'HOAT_DONG'),
('KM004', 'NV008', 'PIOX10 - Giảm 10%', 'PHAN_TRAM_10', 10.00, 'SAN_PHAM_TON_KHO_TREN_300|SP010,SP011', '2026-12-08', '2026-12-08', 'HOAT_DONG'),
('KM005', 'NV011', 'UocGi', 'PHAN_TRAM_30', 30.00, 'MAC_DINH', '2026-12-08', '2026-12-08', 'HOAT_DONG');

-- --------------------------------------------------------

--
-- Table structure for table `NhanVien`
--

CREATE TABLE `NhanVien` (
  `maNV` varchar(20) NOT NULL,
  `maChu` varchar(20) NOT NULL,
  `loaiNV` varchar(20) NOT NULL CHECK (`loaiNV` in ('BAN_HANG','SPA')),
  `hoTen` varchar(100) NOT NULL,
  `gioiTinh` varchar(20) NOT NULL,
  `ngaySinh` date NOT NULL,
  `ngayVaoLam` date NOT NULL,
  `soDienThoai` varchar(10) DEFAULT NULL,
  `email` varchar(254) DEFAULT NULL,
  `trangThai` tinyint(1) NOT NULL DEFAULT 1,
  `caLamViec` varchar(50) DEFAULT NULL,
  `chuyenMon` varchar(100) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `NhanVien`
--

INSERT INTO `NhanVien` (`maNV`, `maChu`, `loaiNV`, `hoTen`, `gioiTinh`, `ngaySinh`, `ngayVaoLam`, `soDienThoai`, `email`, `trangThai`, `caLamViec`, `chuyenMon`) VALUES
('NV001', 'CH001', 'BAN_HANG', 'Nguyễn Minh Anh', 'Nữ', '2000-05-12', '2025-01-10', '0911111111', 'minhanh@piox.vn', 1, 'Sáng (8h-15h)', NULL),
('NV002', 'CH001', 'BAN_HANG', 'Lê Hoàng Nam', 'Nam', '1999-09-20', '2025-02-01', '0922222222', 'hoangnam@piox.vn', 1, 'Chiều (15h-23h)', NULL),
('NV003', 'CH001', 'SPA', 'Trần Đỗ Cao Ti', 'Nam', '2001-03-03', '2025-03-15', '0933333333', 'caoti@piox.vn', 1, 'Sáng (8h-15h)', 'Tắm & cắt tỉa'),
('NV004', 'CH001', 'SPA', 'Phạm Thu Trang', 'Nữ', '2002-07-07', '2025-04-01', '0944444444', 'thutrang@piox.vn', 1, 'Chiều (15h-23h)', 'Vệ sinh tai & móng'),
('NV005', 'CH001', 'SPA', 'Nguyễn Văn Cao Ti', 'Chưa cập nhật', '2008-11-10', '2026-11-10', NULL, 'trannt@a.com', 1, 'Chưa phân ca', 'Chưa cập nhật'),
('NV006', 'CH001', 'BAN_HANG', 'Tran Van Bao', 'Chưa cập nhật', '2008-11-11', '2026-11-11', NULL, 'bao@bao.vn', 1, 'Chưa phân ca', NULL),
('NV007', 'CH001', 'BAN_HANG', 'Trần Thanh Ti', 'Chưa cập nhật', '2008-12-07', '2026-12-07', NULL, 'Ti09@gmail.com', 1, 'Chưa phân ca', NULL),
('NV008', 'CH001', 'BAN_HANG', 'Tran Ngoc Tan', 'Chưa cập nhật', '2008-12-07', '2026-12-07', NULL, 'tandeptrai@gmail.com', 1, 'Chưa phân ca', NULL),
('NV009', 'CH001', 'SPA', 'Nguyễn Cao Tiến', 'Chưa cập nhật', '2008-12-07', '2026-12-07', NULL, 'CaoTienzzz06@gmail.com', 1, 'Chưa phân ca', 'Chưa cập nhật'),
('NV010', 'CH001', 'BAN_HANG', 'Trần Ngọc Tân', 'Chưa cập nhật', '2008-12-07', '2026-12-07', NULL, 'piox@gmail.vn', 1, 'Chưa phân ca', NULL),
('NV011', 'CH001', 'BAN_HANG', 'Đoàn Văn Sáng', 'Chưa cập nhật', '2008-12-08', '2026-12-08', NULL, 'sang@piox.vn', 1, 'Chưa phân ca', NULL);

--
-- Triggers `NhanVien`
--
DELIMITER $$
CREATE TRIGGER `trg_NhanVien_validate_insert` BEFORE INSERT ON `NhanVien` FOR EACH ROW BEGIN
    IF NEW.ngaySinh > DATE_SUB(CURRENT_DATE(), INTERVAL 18 YEAR) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Nhan vien phai du 18 tuoi';
    END IF;
    IF NEW.ngayVaoLam > CURRENT_DATE() THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ngay vao lam khong duoc o tuong lai';
    END IF;
END
$$
DELIMITER ;
DELIMITER $$
CREATE TRIGGER `trg_NhanVien_validate_update` BEFORE UPDATE ON `NhanVien` FOR EACH ROW BEGIN
    IF NEW.ngaySinh > DATE_SUB(CURRENT_DATE(), INTERVAL 18 YEAR) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Nhan vien phai du 18 tuoi';
    END IF;
    IF NEW.ngayVaoLam > CURRENT_DATE() THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ngay vao lam khong duoc o tuong lai';
    END IF;
END
$$
DELIMITER ;

-- --------------------------------------------------------

--
-- Table structure for table `SanPhamPhuKien`
--

CREATE TABLE `SanPhamPhuKien` (
  `maSP` varchar(20) NOT NULL,
  `maDM` varchar(20) NOT NULL,
  `tenSP` varchar(150) NOT NULL,
  `maVach` varchar(50) DEFAULT NULL,
  `giaVon` decimal(18,2) NOT NULL DEFAULT 0.00 CHECK (`giaVon` >= 0),
  `giaBan` decimal(18,2) NOT NULL CHECK (`giaBan` > 0),
  `soLuongTon` int(11) NOT NULL DEFAULT 0 CHECK (`soLuongTon` >= 0),
  `nguongToiThieu` int(11) NOT NULL DEFAULT 0 CHECK (`nguongToiThieu` >= 0),
  `moTa` varchar(500) DEFAULT NULL,
  `trangThai` varchar(30) NOT NULL DEFAULT 'HOAT_DONG' CHECK (`trangThai` in ('HOAT_DONG','TAM_NGUNG'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `SanPhamPhuKien`
--

INSERT INTO `SanPhamPhuKien` (`maSP`, `maDM`, `tenSP`, `maVach`, `giaVon`, `giaBan`, `soLuongTon`, `nguongToiThieu`, `moTa`, `trangThai`) VALUES
('SP001', 'DM001', 'Snack thưởng cho chó vị gà 80g', '8930000000011', 30000.00, 50000.00, 34, 10, 'Vị gà, gói 80g', 'HOAT_DONG'),
('SP002', 'DM001', 'Pate mèo 60g', '8930000000028', 12000.00, 22000.00, 40, 15, 'Pate cá ngừ', 'HOAT_DONG'),
('SP003', 'DM001', 'Hạt Royal Canin 2kg', '8930000000035', 350000.00, 450000.00, 6, 5, 'Hạt cho chó trưởng thành', 'HOAT_DONG'),
('SP004', 'DM002', 'Vòng cổ da size M', '8930000000042', 40000.00, 90000.00, 400, 5, '', 'HOAT_DONG'),
('SP005', 'DM002', 'Bóng cao su đồ chơi', '8930000000059', 15000.00, 35000.00, 50, 10, NULL, 'HOAT_DONG'),
('SP006', 'DM003', 'Sữa tắm khử mùi 500ml', '8930000000066', 70000.00, 120000.00, 13, 6, NULL, 'TAM_NGUNG'),
('SP007', 'DM003', 'Cát vệ sinh mèo 5L', '8930000000073', 60000.00, 95000.00, 48, 10, '', 'HOAT_DONG'),
('SP008', 'DM002', 'Vòng cổ da size M', '8930000000009', 40000.00, 90000.00, 24, 5, '', 'HOAT_DONG'),
('SP009', 'DM001', 'Cám Con Lợn', 'MV453BADF60F8F', 50000.00, 75000.00, 10, 3, '', 'HOAT_DONG'),
('SP010', 'DM001', 'Cát Vệ Sinh Chó 9L', 'MVDA7F755E23A4', 300000.00, 500000.00, 898, 20, '', 'HOAT_DONG'),
('SP011', 'DM001', 'Đồ vệ sinh', 'MV0B08C144BEB8', 20000.00, 40000.00, 683, 20, '', 'HOAT_DONG'),
('SP012', 'DM003', 'cát', 'MV10839539CFC7', 40000.00, 60000.00, 3, 12, '', 'HOAT_DONG');

-- --------------------------------------------------------

--
-- Table structure for table `TaiKhoan`
--

CREATE TABLE `TaiKhoan` (
  `maTK` varchar(20) NOT NULL,
  `tenDangNhap` varchar(100) NOT NULL,
  `matKhau` varchar(255) NOT NULL,
  `trangThai` tinyint(1) NOT NULL DEFAULT 1,
  `vaiTro` varchar(20) NOT NULL CHECK (`vaiTro` in ('BAN_HANG','SPA','CHU_CUA_HANG')),
  `ngayTao` date NOT NULL DEFAULT curdate(),
  `maNV` varchar(20) DEFAULT NULL,
  `maChu` varchar(20) DEFAULT NULL
) ;

--
-- Dumping data for table `TaiKhoan`
--

INSERT INTO `TaiKhoan` (`maTK`, `tenDangNhap`, `matKhau`, `trangThai`, `vaiTro`, `ngayTao`, `maNV`, `maChu`) VALUES
('TK001', 'admin', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 1, 'CHU_CUA_HANG', '2025-01-01', NULL, 'CH001'),
('TK002', 'nv001', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 0, 'BAN_HANG', '2025-01-10', 'NV001', NULL),
('TK003', 'hoangnam', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 1, 'BAN_HANG', '2025-02-01', 'NV002', NULL),
('TK004', 'spa001', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 1, 'SPA', '2025-03-15', 'NV003', NULL),
('TK005', 'thutrang', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 1, 'SPA', '2025-04-01', 'NV004', NULL),
('TK006', 'caoti1', '5b461a9228bd337dd9a9277cf11f87d482bcfab6f6ec0e9283187ff1b3dd4af5', 1, 'SPA', '2026-11-10', 'NV005', NULL),
('TK007', 'vanbao', '3a94e31e7b07116b9a3f46984d7f766212d2bd6c9d6522062bd020bc4e800d23', 1, 'BAN_HANG', '2026-11-11', 'NV006', NULL),
('TK008', 'CH001', 'fe62882fcaae4b5b602b302c4ee2ec0023b73b2a0cd0b1efcd01176bc6d4fa38', 1, 'BAN_HANG', '2026-12-07', 'NV007', NULL),
('TK009', 'CH002', '43e63a8e0ac2badf331683933ed14376b0dc2dab5d732c103a8323761adde8a7', 1, 'BAN_HANG', '2026-12-07', 'NV008', NULL),
('TK010', 'CS001', 'a6d39dcfc83046f7309b86d7c50ab3ae0c8db1cbc6276408e9ab14ab43331763', 1, 'SPA', '2026-12-07', 'NV009', NULL),
('TK011', 'CH003', '2bd6f2789e487387c16408701ac465421cac7806f359c55196effac29efc1f54', 1, 'BAN_HANG', '2026-12-07', 'NV010', NULL),
('TK012', 'CH004', 'bdcb0fc3f9950abbe8a1eb75b68b66e29df0c00acf2a0dd4b89dd4e4e9b2941c', 1, 'BAN_HANG', '2026-12-08', 'NV011', NULL);

-- --------------------------------------------------------

--
-- Table structure for table `ThuCung`
--

CREATE TABLE `ThuCung` (
  `maTC` varchar(20) NOT NULL,
  `maKH` varchar(20) NOT NULL,
  `ten` varchar(100) NOT NULL,
  `loai` varchar(100) NOT NULL,
  `giong` varchar(100) NOT NULL,
  `tuoi` int(11) NOT NULL DEFAULT 0 CHECK (`tuoi` >= 0),
  `gioiTinh` varchar(20) NOT NULL,
  `canNang` decimal(6,2) DEFAULT NULL CHECK (`canNang` > 0),
  `tinhTrang` varchar(255) DEFAULT NULL,
  `luuYDacBiet` varchar(500) DEFAULT NULL,
  `trangThai` varchar(30) NOT NULL DEFAULT 'HOAT_DONG'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `ThuCung`
--

INSERT INTO `ThuCung` (`maTC`, `maKH`, `ten`, `loai`, `giong`, `tuoi`, `gioiTinh`, `canNang`, `tinhTrang`, `luuYDacBiet`, `trangThai`) VALUES
('TC0024', 'KH0128', 'Bông', 'Chó', 'Poodle', 2, 'Cái', 4.50, 'Khỏe mạnh', 'Da nhạy cảm, không dùng sản phẩm có hương liệu mạnh', 'HOAT_DONG'),
('TC0025', 'KH0129', 'Milo', 'Mèo', 'Mèo Anh', 1, 'Đực', 3.80, 'Khỏe mạnh', NULL, 'HOAT_DONG'),
('TC0026', 'KH0130', 'Đậu', 'Chó', 'Corgi', 3, 'Đực', 9.00, 'Khỏe mạnh', NULL, 'HOAT_DONG'),
('TC0027', 'KH0131', 'Luna', 'Mèo', 'Mèo Ba Tư', 2, 'Cái', 3.20, 'Khỏe mạnh', '', 'HOAT_DONG'),
('TC0028', 'KH0132', 'Lucky', 'Chó', 'Golden', 4, 'Đực', 28.00, 'Khỏe mạnh', NULL, 'HOAT_DONG'),
('TC0029', 'KH0131', 'Heo Peppa', 'Mèo', 'Anh', 5, 'Cái', 3.00, NULL, '', 'HOAT_DONG'),
('TC0030', 'KH0133', 'Dai Tran', 'Chó', 'Cỏ', 4, 'Cái', 4.00, NULL, NULL, 'HOAT_DONG'),
('TC0031', 'KH0129', 'Ti', 'Chó', 'Cỏ', 5, 'Cái', 5.00, NULL, NULL, 'HOAT_DONG'),
('TC0032', 'KH0134', 'Tien', 'Chó', 'Ta', 5, 'Đực', 10.00, NULL, NULL, 'HOAT_DONG'),
('TC0033', 'KH0135', 'Beo', 'Chó', 'Poodle', 5, 'Cái', 25.00, NULL, NULL, 'HOAT_DONG'),
('TC0034', 'KH0136', 'Bi', 'Chó', 'Husky', 2, 'Đực', 3.00, NULL, NULL, 'HOAT_DONG');

-- --------------------------------------------------------

--
-- Table structure for table `ThuCungDichVu`
--

CREATE TABLE `ThuCungDichVu` (
  `maSuDungDV` varchar(20) NOT NULL,
  `maTC` varchar(20) NOT NULL,
  `maDV` varchar(20) NOT NULL,
  `maNVSP` varchar(20) DEFAULT NULL,
  `ngayThucHien` datetime NOT NULL,
  `trangThai` varchar(30) NOT NULL DEFAULT 'DANG_KY' CHECK (`trangThai` in ('DANG_KY','DANG_CHAM_SOC','HOAN_TAT','DA_THANH_TOAN','DA_HUY')),
  `ghiChu` varchar(500) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `ThuCungDichVu`
--

INSERT INTO `ThuCungDichVu` (`maSuDungDV`, `maTC`, `maDV`, `maNVSP`, `ngayThucHien`, `trangThai`, `ghiChu`) VALUES
('SD0001', 'TC0024', 'DV002', 'NV003', '2026-11-10 16:00:11', 'HOAN_TAT', 'Tắm - bước 2/4'),
('SD0002', 'TC0025', 'DV004', 'NV004', '2026-11-09 19:00:11', 'DA_THANH_TOAN', 'Lưu trú ngày 2/3'),
('SD0003', 'TC0026', 'DV001', 'NV003', '2026-11-10 17:00:11', 'DA_THANH_TOAN', 'Đã hoàn tất, chờ đón'),
('SD0004', 'TC0027', 'DV003', 'NV004', '2026-11-10 18:00:11', 'DA_THANH_TOAN', 'Cắt tỉa lông xong'),
('SD0005', 'TC0028', 'DV004', 'NV004', '2026-11-09 19:00:11', 'DANG_CHAM_SOC', 'Lưu trú ngày 1/2'),
('SD0006', 'TC0029', 'DV005', 'NV004', '2026-11-10 12:02:37', 'DA_THANH_TOAN', ''),
('SD0007', 'TC0029', 'DV001', 'NV004', '2026-11-10 12:02:37', 'DA_THANH_TOAN', ''),
('SD0008', 'TC0029', 'DV004', 'NV004', '2026-11-10 12:02:37', 'DA_THANH_TOAN', ''),
('SD0009', 'TC0027', 'DV005', 'NV004', '2026-11-10 12:11:43', 'DANG_CHAM_SOC', ''),
('SD0010', 'TC0030', 'DV002', 'NV004', '2026-11-10 13:07:00', 'DA_THANH_TOAN', 'Giờ dự kiến hoàn tất: 21:07'),
('SD0011', 'TC0030', 'DV005', 'NV004', '2026-11-10 13:07:00', 'DA_THANH_TOAN', 'Giờ dự kiến hoàn tất: 21:07'),
('SD0012', 'TC0031', 'DV004', 'NV003', '2026-11-10 13:09:00', 'DA_THANH_TOAN', 'Giờ dự kiến hoàn tất: 21:09\nChó tốt'),
('SD0013', 'TC0032', 'DV007', 'NV003', '2026-11-11 08:07:00', 'DA_THANH_TOAN', 'Giờ dự kiến hoàn tất: 16:07'),
('SD0014', 'TC0033', 'DV001', 'NV003', '2026-12-07 07:25:00', 'HOAN_TAT', 'Giờ dự kiến hoàn tất: 15:02'),
('SD0015', 'TC0034', 'DV001', 'NV009', '2026-12-07 08:50:00', 'DANG_KY', 'Giờ dự kiến hoàn tất: 16:46'),
('SD0016', 'TC0034', 'DV002', 'NV009', '2026-12-07 08:50:00', 'DANG_KY', 'Giờ dự kiến hoàn tất: 16:46'),
('SH0000', 'TC0025', 'DV002', 'NV003', '2026-11-10 19:00:11', 'DA_THANH_TOAN', 'Dữ liệu mẫu'),
('SH0001', 'TC0025', 'DV002', 'NV003', '2026-11-09 19:00:11', 'DA_THANH_TOAN', 'Dữ liệu mẫu'),
('SH0002', 'TC0025', 'DV002', 'NV003', '2026-11-08 19:00:11', 'DA_THANH_TOAN', 'Dữ liệu mẫu'),
('SH0003', 'TC0025', 'DV002', 'NV003', '2026-11-07 19:00:11', 'DA_THANH_TOAN', 'Dữ liệu mẫu'),
('SH0004', 'TC0025', 'DV002', 'NV003', '2026-11-06 19:00:11', 'DA_THANH_TOAN', 'Dữ liệu mẫu'),
('SH0005', 'TC0025', 'DV002', 'NV003', '2026-11-05 19:00:11', 'DA_THANH_TOAN', 'Dữ liệu mẫu'),
('SH0006', 'TC0025', 'DV002', 'NV003', '2026-11-04 19:00:11', 'DA_THANH_TOAN', 'Dữ liệu mẫu');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `ChiTietHoaDon`
--
ALTER TABLE `ChiTietHoaDon`
  ADD PRIMARY KEY (`maHD`,`soDong`),
  ADD KEY `fk_ChiTietHoaDon_maSP` (`maSP`),
  ADD KEY `fk_ChiTietHoaDon_maSuDungDV` (`maSuDungDV`);

--
-- Indexes for table `ChuCuaHang`
--
ALTER TABLE `ChuCuaHang`
  ADD PRIMARY KEY (`maChu`),
  ADD UNIQUE KEY `soDienThoai` (`soDienThoai`),
  ADD UNIQUE KEY `email` (`email`);

--
-- Indexes for table `DanhMuc`
--
ALTER TABLE `DanhMuc`
  ADD PRIMARY KEY (`maDM`),
  ADD KEY `fk_DanhMuc_maChu` (`maChu`);

--
-- Indexes for table `DichVu`
--
ALTER TABLE `DichVu`
  ADD PRIMARY KEY (`maDV`),
  ADD KEY `fk_DichVu_maDM` (`maDM`);

--
-- Indexes for table `HoaDon`
--
ALTER TABLE `HoaDon`
  ADD PRIMARY KEY (`maHD`),
  ADD KEY `fk_HoaDon_maNV` (`maNV`),
  ADD KEY `fk_HoaDon_maKH` (`maKH`),
  ADD KEY `fk_HoaDon_maKM` (`maKM`);

--
-- Indexes for table `KhachHang`
--
ALTER TABLE `KhachHang`
  ADD PRIMARY KEY (`maKH`),
  ADD UNIQUE KEY `soDienThoai` (`soDienThoai`);

--
-- Indexes for table `KhuyenMai`
--
ALTER TABLE `KhuyenMai`
  ADD PRIMARY KEY (`maKM`),
  ADD KEY `fk_KhuyenMai_maNV` (`maNV`);

--
-- Indexes for table `NhanVien`
--
ALTER TABLE `NhanVien`
  ADD PRIMARY KEY (`maNV`),
  ADD KEY `fk_NhanVien_maChu` (`maChu`);

--
-- Indexes for table `SanPhamPhuKien`
--
ALTER TABLE `SanPhamPhuKien`
  ADD PRIMARY KEY (`maSP`),
  ADD KEY `fk_SanPhamPhuKien_maDM` (`maDM`);

--
-- Indexes for table `TaiKhoan`
--
ALTER TABLE `TaiKhoan`
  ADD PRIMARY KEY (`maTK`),
  ADD UNIQUE KEY `tenDangNhap` (`tenDangNhap`),
  ADD UNIQUE KEY `maNV` (`maNV`),
  ADD UNIQUE KEY `maChu` (`maChu`);

--
-- Indexes for table `ThuCung`
--
ALTER TABLE `ThuCung`
  ADD PRIMARY KEY (`maTC`),
  ADD KEY `fk_ThuCung_maKH` (`maKH`);

--
-- Indexes for table `ThuCungDichVu`
--
ALTER TABLE `ThuCungDichVu`
  ADD PRIMARY KEY (`maSuDungDV`),
  ADD KEY `fk_ThuCungDichVu_maTC` (`maTC`),
  ADD KEY `fk_ThuCungDichVu_maDV` (`maDV`),
  ADD KEY `fk_ThuCungDichVu_maNVSP` (`maNVSP`);

--
-- Constraints for dumped tables
--

--
-- Constraints for table `ChiTietHoaDon`
--
ALTER TABLE `ChiTietHoaDon`
  ADD CONSTRAINT `fk_ChiTietHoaDon_maHD` FOREIGN KEY (`maHD`) REFERENCES `HoaDon` (`maHD`) ON DELETE CASCADE,
  ADD CONSTRAINT `fk_ChiTietHoaDon_maSP` FOREIGN KEY (`maSP`) REFERENCES `SanPhamPhuKien` (`maSP`),
  ADD CONSTRAINT `fk_ChiTietHoaDon_maSuDungDV` FOREIGN KEY (`maSuDungDV`) REFERENCES `ThuCungDichVu` (`maSuDungDV`);

--
-- Constraints for table `DanhMuc`
--
ALTER TABLE `DanhMuc`
  ADD CONSTRAINT `fk_DanhMuc_maChu` FOREIGN KEY (`maChu`) REFERENCES `ChuCuaHang` (`maChu`);

--
-- Constraints for table `DichVu`
--
ALTER TABLE `DichVu`
  ADD CONSTRAINT `fk_DichVu_maDM` FOREIGN KEY (`maDM`) REFERENCES `DanhMuc` (`maDM`);

--
-- Constraints for table `HoaDon`
--
ALTER TABLE `HoaDon`
  ADD CONSTRAINT `fk_HoaDon_maKH` FOREIGN KEY (`maKH`) REFERENCES `KhachHang` (`maKH`),
  ADD CONSTRAINT `fk_HoaDon_maKM` FOREIGN KEY (`maKM`) REFERENCES `KhuyenMai` (`maKM`),
  ADD CONSTRAINT `fk_HoaDon_maNV` FOREIGN KEY (`maNV`) REFERENCES `NhanVien` (`maNV`);

--
-- Constraints for table `KhuyenMai`
--
ALTER TABLE `KhuyenMai`
  ADD CONSTRAINT `fk_KhuyenMai_maNV` FOREIGN KEY (`maNV`) REFERENCES `NhanVien` (`maNV`);

--
-- Constraints for table `NhanVien`
--
ALTER TABLE `NhanVien`
  ADD CONSTRAINT `fk_NhanVien_maChu` FOREIGN KEY (`maChu`) REFERENCES `ChuCuaHang` (`maChu`);

--
-- Constraints for table `SanPhamPhuKien`
--
ALTER TABLE `SanPhamPhuKien`
  ADD CONSTRAINT `fk_SanPhamPhuKien_maDM` FOREIGN KEY (`maDM`) REFERENCES `DanhMuc` (`maDM`);

--
-- Constraints for table `TaiKhoan`
--
ALTER TABLE `TaiKhoan`
  ADD CONSTRAINT `fk_TaiKhoan_maChu` FOREIGN KEY (`maChu`) REFERENCES `ChuCuaHang` (`maChu`),
  ADD CONSTRAINT `fk_TaiKhoan_maNV` FOREIGN KEY (`maNV`) REFERENCES `NhanVien` (`maNV`);

--
-- Constraints for table `ThuCung`
--
ALTER TABLE `ThuCung`
  ADD CONSTRAINT `fk_ThuCung_maKH` FOREIGN KEY (`maKH`) REFERENCES `KhachHang` (`maKH`);

--
-- Constraints for table `ThuCungDichVu`
--
ALTER TABLE `ThuCungDichVu`
  ADD CONSTRAINT `fk_ThuCungDichVu_maDV` FOREIGN KEY (`maDV`) REFERENCES `DichVu` (`maDV`),
  ADD CONSTRAINT `fk_ThuCungDichVu_maNVSP` FOREIGN KEY (`maNVSP`) REFERENCES `NhanVien` (`maNV`),
  ADD CONSTRAINT `fk_ThuCungDichVu_maTC` FOREIGN KEY (`maTC`) REFERENCES `ThuCung` (`maTC`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
