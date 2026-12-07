<div align="center">

# 🐾 PIOX Pet Shop & Care

**Hệ thống Quản lý Cửa hàng Thú cưng, Bán lẻ Phụ kiện & Dịch vụ Chăm sóc Spa**

![Java](https://img.shields.io/badge/Java-JDK%2021-orange?style=for-the-badge&logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/GUI-Java%20Swing-007396?style=for-the-badge&logo=java&logoColor=white)
![SQL Server](https://img.shields.io/badge/SQL%20Server-Supported-CC2927?style=for-the-badge&logo=microsoftsqlserver&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.x%20Supported-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![PDF Export](https://img.shields.io/badge/PDF-Pure%20Java%20A4-149682?style=for-the-badge)

</div>

---

## 📖 Giới thiệu dự án

**PIOX Pet Shop & Care** là ứng dụng desktop xây dựng bằng **Java Swing + JDBC**, phục vụ toàn diện quy trình vận hành của một cửa hàng thú cưng kết hợp dịch vụ chăm sóc (Spa & Grooming):

- **Bán hàng & Thanh toán nhanh:** hỗ trợ nhập mã sản phẩm hoặc quét mã vạch (bấm `Enter` tự thêm vào hóa đơn), gộp phiếu dịch vụ chăm sóc thú cưng, áp dụng khuyến mãi theo phần trăm và điều kiện đơn hàng, xem trước và in hóa đơn (Bill).
- **Quy trình chăm sóc thú cưng khép kín:** từ tiếp nhận khách hàng – thú cưng – đăng ký gói dịch vụ, theo dõi tiến trình (`Chờ thực hiện` → `Đang chăm sóc` → `Chờ đón` → `Đã thanh toán`), đến thanh toán tại quầy.
- **Thống kê trực quan & Xuất báo cáo PDF:** biểu đồ doanh thu – lợi nhuận 30 ngày gần nhất và 6 tháng gần nhất (chuyển đổi linh hoạt dạng **Cột / Đường**), lọc báo cáo theo khoảng thời gian và xuất trực tiếp **file PDF khổ A4 hỗ trợ tiếng Việt có dấu**.
- **Hỗ trợ đa cơ sở dữ liệu:** tương thích cả **Microsoft SQL Server (T-SQL)**, **MySQL / MariaDB** và tích hợp chế độ dữ liệu **Offline** dự phòng khi mất kết nối mạng.

---

## 👥 Thành viên thực hiện

| STT | Họ và tên | Vai trò |
| :-: | :--- | :--- |
| 1 | **Trần Gia Bảo** | Nhóm trưởng |
| 2 | **Trần Ngọc Tân** | Nhóm phó, Báo cáo |
| 3 | **Trần Cao Ti** | Thư ký |
| 4 | **Đỗ Thanh Tiến** | Quản lý thời gian |

---

## ✨ Tính năng chính theo phân quyền

Hệ thống phân quyền chặt chẽ theo 3 nhóm người dùng (`CHU_CUA_HANG`, `BAN_HANG`, `SPA`):

### 🔐 Dùng chung (Xác thực & Điều hướng)
- **Đăng nhập / Đăng xuất:** xác thực mật khẩu băm `SHA-256`, quản lý phiên làm việc (`PhienLamViec`).
- **Quên mật khẩu:** xác minh thông tin tài khoản và đặt lại mật khẩu.
- **Trang chủ (Dashboard):** tổng quan nhanh trạng thái hoạt động cửa hàng và lối tắt tới các nghiệp vụ theo vai trò.

### 🛒 Nhân viên Cửa hàng (`BAN_HANG`)
- **Tiếp nhận thú cưng:** tra cứu/tạo mới hồ sơ khách hàng, thú cưng và lập phiếu đăng ký dịch vụ Spa.
- **Thanh toán & Lập hóa đơn:**
  - Tìm kiếm / quét mã vạch sản phẩm (`Enter` tự động thêm vào giỏ và tự đưa con trỏ về ô nhập).
  - Nạp các phiếu dịch vụ đã hoàn tất (`Chờ đón`) vào hóa đơn thanh toán.
  - Tự động kiểm tra tồn kho an toàn giao dịch (Transaction lock).
- **Áp dụng khuyến mãi:** áp dụng mã khuyến mãi hợp lệ theo điều kiện đơn hàng và phần trăm giảm giá.
- **In Bill:** xem trước nội dung hóa đơn và in/xuất phiếu thanh toán.

### 🐶 Nhân viên Chăm sóc (`SPA`)
- **Theo dõi thú cưng:** xem danh sách các phiếu chăm sóc theo trạng thái và thời gian thực hiện.
- **Xem chi tiết gói dịch vụ:** theo dõi thông tin giống loài, cân nặng, tình trạng sức khỏe và lưu ý đặc biệt của thú cưng.
- **Cập nhật trạng thái chăm sóc:** chuyển trạng thái hợp lệ theo vòng đời (`Chờ thực hiện` → `Đang chăm sóc` → `Chờ đón`).

### 👑 Chủ cửa hàng (`CHU_CUA_HANG`)
Ngoài quyền sử dụng các nghiệp vụ tại quầy, Chủ cửa hàng có toàn quyền truy cập 2 nhóm chức năng quản trị:
- **Quản lý hệ thống:**
  - **Quản lý sản phẩm:** thêm, cập nhật, ngừng kinh doanh sản phẩm, theo dõi giá vốn – giá bán – ngưỡng tồn kho tối thiểu.
  - **Quản lý dịch vụ:** thêm, cập nhật, ngừng áp dụng các gói dịch vụ Spa theo loại thú cưng và thời lượng.
  - **Quản lý khuyến mãi:** tạo và điều chỉnh chương trình giảm giá theo `%` tự nhập (`0 < % ≤ 100`) kèm điều kiện áp dụng và thời hạn.
  - **Quản lý nhân viên & tài khoản:** tạo hồ sơ nhân viên (Bán hàng / Spa), cấp tài khoản, khóa/mở khóa tài khoản.
- **Thống kê & Báo cáo:**
  - **Thống kê:** 2 tab **Doanh thu** & **Lợi nhuận** với 4 thẻ KPI và 2 biểu đồ trực quan (30 ngày gần nhất & 6 tháng gần nhất).
  - **Báo cáo:** 2 tab **Báo cáo doanh thu** & **Báo cáo lợi nhuận**, lọc theo khoảng ngày (`Tất cả`, `Hôm nay`, `7 ngày`, `30 ngày`, hoặc tùy chọn ngày), bảng tổng hợp theo tháng (`DoanhThu`) và nút **Tạo báo cáo (PDF)** xuất file A4 sắc nét.

---

## 🏗️ Kiến trúc & Cấu trúc dự án

Dự án được tổ chức theo kiến trúc **4 tầng rõ ràng** (`GUI` → `Business` → `DAO` → `Entity / DB`):

```text
ThuNghiem_2/
├── lib/                          # Thư viện JDBC & DatePicker
│   ├── jdatepicker-2.0.1.jar
│   ├── mssql-jdbc-12.8.1.jre11.jar
│   └── mysql-connector-j-8.4.0.jar
├── src/
│   ├── gui/                      # Giao diện người dùng (Java Swing)
│   │   ├── MainFrame.java        # Khung ứng dụng chính & Sidebar phân quyền
│   │   ├── DashboardPanel.java   # Màn hình Trang chủ
│   │   ├── TiepNhanPanel.java    # Màn hình Tiếp nhận thú cưng
│   │   ├── ThanhToanPanel.java   # Màn hình Thanh toán & Quét mã vạch
│   │   ├── TheoDoiPanel.java     # Màn hình Theo dõi chăm sóc thú cưng
│   │   ├── SanPhamPanel.java     # Màn hình Quản lý sản phẩm
│   │   ├── DichVuPanel.java      # Màn hình Quản lý dịch vụ
│   │   ├── KhuyenMaiPanel.java   # Màn hình Quản lý khuyến mãi
│   │   ├── TaiKhoanPanel.java    # Màn hình Quản lý nhân viên & tài khoản
│   │   ├── LichSuHoaDonPanel.java# Màn hình Thống kê (Biểu đồ Doanh thu / Lợi nhuận)
│   │   ├── BaoCaoPanel.java      # Màn hình Báo cáo & Xuất PDF
│   │   └── ...
│   ├── business/                 # Tầng xử lý nghiệp vụ & xuất PDF A4
│   ├── dao/                      # Tầng truy xuất CSDL (tương thích SQL Server & MySQL)
│   ├── entity/                   # 15 lớp thực thể miền (Domain Entities)
│   ├── enums/                    # 7 kiểu liệt kê trạng thái, vai trò, điều kiện
│   ├── db/                       # Quản lý kết nối đa CSDL & chế độ Offline
│   ├── util/                     # Các lớp tiện ích định dạng, mã hóa, kiểm tra dữ liệu
│   ├── db.properties             # Cấu hình kết nối MySQL mặc định
│   └── piox_sqlserver.sql        # Script khởi tạo CSDL & dữ liệu mẫu cho SQL Server
├── PIOX.jar                      # File thực thi đóng gói sẵn (Runnable Fat JAR)
└── README.md
```

---

## 🗄️ Cơ sở dữ liệu

Hệ thống sử dụng cơ sở dữ liệu quan hệ **`piox`** gồm 12 bảng nghiệp vụ chính (và 17 ràng buộc khóa ngoại):

| Nhóm | Các bảng |
| :--- | :--- |
| **Quản trị & Tài khoản** | `ChuCuaHang`, `NhanVien`, `TaiKhoan` |
| **Danh mục & Hàng hóa** | `DanhMuc`, `SanPhamPhuKien`, `DichVu` |
| **Khách hàng & Chăm sóc** | `KhachHang`, `ThuCung`, `ThuCungDichVu` |
| **Khuyến mãi & Giao dịch** | `KhuyenMai`, `HoaDon`, `ChiTietHoaDon` |

---

## 🛠️ Công nghệ & Thư viện sử dụng

- **Ngôn ngữ:** Java SE (JDK 21)
- **Giao diện:** Java Swing (Custom `UiKit` hiện đại + `JDatePicker 2.0.1`)
- **Kết nối CSDL:** JDBC (`mssql-jdbc-12.8.1.jre11.jar`, `mysql-connector-j-8.4.0.jar`)
- **Xuất báo cáo:** Bộ sinh PDF khổ A4 viết thuần Java (`BaoCaoBusiness`), hỗ trợ đầy đủ phông tiếng Việt Unicode và phân trang tự động.
- **IDE phát triển:** Eclipse IDE for Java Developers

---

## 🚀 Hướng dẫn cài đặt & Chạy ứng dụng

### Yêu cầu môi trường
- **Java JDK 21** (hoặc JRE 21 trở lên).
- **Microsoft SQL Server** (nếu chạy cục bộ) hoặc kết nối tới máy chủ **MySQL**.

### Bước 1: Khởi tạo cơ sở dữ liệu (SQL Server)
1. Mở **SQL Server Management Studio (SSMS)**.
2. Mở file [`src/piox_sqlserver.sql`](src/piox_sqlserver.sql).
3. Nhấn **Execute (`F5`)** để tự động tạo database `piox`, đầy đủ bảng, khóa ngoại, trigger và dữ liệu mẫu.

### Bước 2: Chạy ứng dụng

#### Cách 1: Chạy trực tiếp file đóng gói `PIOX.jar` (Khuyên dùng)
```bash
java -jar PIOX.jar
```
Khi khởi động, hộp thoại chọn nguồn dữ liệu sẽ xuất hiện cho phép chọn **SQL Server (Local)**, **MySQL** hoặc chế độ **Offline**.

#### Cách 2: Chạy bằng Eclipse IDE
1. Mở Eclipse → **File → Import → Existing Projects into Workspace** → chọn thư mục dự án.
2. Đảm bảo đã thêm đủ 3 file `.jar` trong thư mục `lib/` vào **Java Build Path**.
3. Chạy lớp khởi động chính: `src/db/ConnectDB.java` (**Run As → Java Application**).

### Tài khoản mẫu để trải nghiệm

| Vai trò | Tên đăng nhập | Mật khẩu |
| :--- | :---: | :---: |
| **Chủ cửa hàng** (`CHU_CUA_HANG`) | `admin` | `123456` |
| **Nhân viên cửa hàng** (`BAN_HANG`) | `hoangnam` | `123456` |
| **Nhân viên chăm sóc** (`SPA`) | `spa001` | `123456` |

---

<div align="center">
  <sub>© 2026 — PIOX Pet Shop & Care · Đồ án môn học</sub>
</div>
