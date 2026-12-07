package db;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Kho dữ liệu dự phòng trong bộ nhớ (khởi tạo đúng theo piox_mysql.sql).
 * Tự động được sử dụng khi máy chủ MySQL từ xa (olympus.raccoon.edu.vn:65534) không phản hồi
 * hoặc bị chặn kết nối mạng, giúp ứng dụng luôn đăng nhập và thao tác được đầy đủ.
 */
public final class OfflineDB {

    private static final List<Map<String, Object>> CHU = new ArrayList<>();
    private static final List<Map<String, Object>> NHAN_VIEN = new ArrayList<>();
    private static final List<Map<String, Object>> TAI_KHOAN = new ArrayList<>();
    private static final List<Map<String, Object>> DANH_MUC = new ArrayList<>();
    private static final List<Map<String, Object>> SAN_PHAM = new ArrayList<>();
    private static final List<Map<String, Object>> DICH_VU = new ArrayList<>();
    private static final List<Map<String, Object>> KHACH_HANG = new ArrayList<>();
    private static final List<Map<String, Object>> THU_CUNG = new ArrayList<>();
    private static final List<Map<String, Object>> THU_CUNG_DV = new ArrayList<>();
    private static final List<Map<String, Object>> KHUYEN_MAI = new ArrayList<>();
    private static final List<Map<String, Object>> HOA_DON = new ArrayList<>();
    private static final List<Map<String, Object>> CHI_TIET_HD = new ArrayList<>();

    static {
        khoiTaoDuLieuMau();
    }

    private OfflineDB() {
    }

    private static Map<String, Object> row(Object... kv) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            m.put((String) kv[i], kv[i + 1]);
        }
        return m;
    }

    private static void khoiTaoDuLieuMau() {
        CHU.add(row("maChu", "CH001", "hoTen", "Trần Ngọc Bảo", "soDienThoai", "0901234567",
                "email", "bao.tran@piox.vn", "diaChi", "28 Nguyễn Văn Cừ, Quận 5, TP.HCM",
                "thongTinCuaHang", "Piox Pet Shop & Care - Chi nhánh trung tâm"));

        NHAN_VIEN.add(row("maNV", "NV001", "maChu", "CH001", "loaiNV", "BAN_HANG", "hoTen", "Nguyễn Minh Anh",
                "gioiTinh", "Nữ", "ngaySinh", LocalDate.of(2000, 5, 12), "ngayVaoLam", LocalDate.of(2025, 1, 10),
                "soDienThoai", "0911111111", "email", "minhanh@piox.vn", "trangThai", true, "caLamViec", "Sáng (8h-15h)", "chuyenMon", null));
        NHAN_VIEN.add(row("maNV", "NV002", "maChu", "CH001", "loaiNV", "BAN_HANG", "hoTen", "Lê Hoàng Nam",
                "gioiTinh", "Nam", "ngaySinh", LocalDate.of(1999, 9, 20), "ngayVaoLam", LocalDate.of(2025, 2, 1),
                "soDienThoai", "0922222222", "email", "hoangnam@piox.vn", "trangThai", true, "caLamViec", "Chiều (15h-23h)", "chuyenMon", null));
        NHAN_VIEN.add(row("maNV", "NV003", "maChu", "CH001", "loaiNV", "SPA", "hoTen", "Trần Đỗ Cao Ti",
                "gioiTinh", "Nam", "ngaySinh", LocalDate.of(2001, 3, 3), "ngayVaoLam", LocalDate.of(2025, 3, 15),
                "soDienThoai", "0933333333", "email", "caoti@piox.vn", "trangThai", true, "caLamViec", "Sáng (8h-15h)", "chuyenMon", "Tắm & cắt tỉa"));
        NHAN_VIEN.add(row("maNV", "NV004", "maChu", "CH001", "loaiNV", "SPA", "hoTen", "Phạm Thu Trang",
                "gioiTinh", "Nữ", "ngaySinh", LocalDate.of(2002, 7, 7), "ngayVaoLam", LocalDate.of(2025, 4, 1),
                "soDienThoai", "0944444444", "email", "thutrang@piox.vn", "trangThai", true, "caLamViec", "Chiều (15h-23h)", "chuyenMon", "Vệ sinh tai & móng"));

        String hash123456 = "8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92";
        TAI_KHOAN.add(row("maTK", "TK001", "tenDangNhap", "admin", "matKhau", hash123456, "trangThai", true,
                "vaiTro", "CHU_CUA_HANG", "ngayTao", LocalDate.of(2025, 1, 1), "maNV", null, "maChu", "CH001"));
        TAI_KHOAN.add(row("maTK", "TK002", "tenDangNhap", "minhanh", "matKhau", hash123456, "trangThai", true,
                "vaiTro", "BAN_HANG", "ngayTao", LocalDate.of(2025, 1, 10), "maNV", "NV001", "maChu", null));
        TAI_KHOAN.add(row("maTK", "TK003", "tenDangNhap", "hoangnam", "matKhau", hash123456, "trangThai", true,
                "vaiTro", "BAN_HANG", "ngayTao", LocalDate.of(2025, 2, 1), "maNV", "NV002", "maChu", null));
        TAI_KHOAN.add(row("maTK", "TK004", "tenDangNhap", "caoti", "matKhau", hash123456, "trangThai", true,
                "vaiTro", "SPA", "ngayTao", LocalDate.of(2025, 3, 15), "maNV", "NV003", "maChu", null));
        TAI_KHOAN.add(row("maTK", "TK005", "tenDangNhap", "thutrang", "matKhau", hash123456, "trangThai", true,
                "vaiTro", "SPA", "ngayTao", LocalDate.of(2025, 4, 1), "maNV", "NV004", "maChu", null));

        DANH_MUC.add(row("maDM", "DM001", "maChu", "CH001", "tenDM", "Thức ăn", "loai", "SAN_PHAM", "moTa", "Thức ăn hạt, pate cho chó mèo"));
        DANH_MUC.add(row("maDM", "DM002", "maChu", "CH001", "tenDM", "Phụ kiện", "loai", "SAN_PHAM", "moTa", "Vòng cổ, đồ chơi, dây dắt"));
        DANH_MUC.add(row("maDM", "DM003", "maChu", "CH001", "tenDM", "Vệ sinh", "loai", "SAN_PHAM", "moTa", "Sữa tắm, cát vệ sinh"));
        DANH_MUC.add(row("maDM", "DM004", "maChu", "CH001", "tenDM", "Chăm sóc cơ bản", "loai", "DICH_VU", "moTa", "Tắm, vệ sinh"));
        DANH_MUC.add(row("maDM", "DM005", "maChu", "CH001", "tenDM", "Làm đẹp", "loai", "DICH_VU", "moTa", "Cắt tỉa, tạo kiểu"));
        DANH_MUC.add(row("maDM", "DM006", "maChu", "CH001", "tenDM", "Khách sạn thú cưng", "loai", "DICH_VU", "moTa", "Lưu trú"));

        SAN_PHAM.add(row("maSP", "SP001", "maDM", "DM001", "tenSP", "Snack thưởng cho chó vị gà 80g", "maVach", "8930000000011", "giaVon", 30000.0, "giaBan", 50000.0, "soLuongTon", 40, "nguongToiThieu", 10, "moTa", "Vị gà, gói 80g", "trangThai", "HOAT_DONG"));
        SAN_PHAM.add(row("maSP", "SP002", "maDM", "DM001", "tenSP", "Pate mèo 60g", "maVach", "8930000000028", "giaVon", 12000.0, "giaBan", 22000.0, "soLuongTon", 10, "nguongToiThieu", 15, "moTa", "Pate cá ngừ", "trangThai", "HOAT_DONG"));
        SAN_PHAM.add(row("maSP", "SP003", "maDM", "DM001", "tenSP", "Hạt Royal Canin 2kg", "maVach", "8930000000035", "giaVon", 350000.0, "giaBan", 450000.0, "soLuongTon", 12, "nguongToiThieu", 5, "moTa", "Hạt cho chó trưởng thành", "trangThai", "HOAT_DONG"));
        SAN_PHAM.add(row("maSP", "SP004", "maDM", "DM002", "tenSP", "Vòng cổ da size M", "maVach", "8930000000042", "giaVon", 40000.0, "giaBan", 90000.0, "soLuongTon", 25, "nguongToiThieu", 5, "moTa", null, "trangThai", "HOAT_DONG"));
        SAN_PHAM.add(row("maSP", "SP005", "maDM", "DM002", "tenSP", "Bóng cao su đồ chơi", "maVach", "8930000000059", "giaVon", 15000.0, "giaBan", 35000.0, "soLuongTon", 50, "nguongToiThieu", 10, "moTa", null, "trangThai", "HOAT_DONG"));
        SAN_PHAM.add(row("maSP", "SP006", "maDM", "DM003", "tenSP", "Sữa tắm khử mùi 500ml", "maVach", "8930000000066", "giaVon", 70000.0, "giaBan", 120000.0, "soLuongTon", 18, "nguongToiThieu", 6, "moTa", null, "trangThai", "HOAT_DONG"));
        SAN_PHAM.add(row("maSP", "SP007", "maDM", "DM003", "tenSP", "Cát vệ sinh mèo 5L", "maVach", "8930000000073", "giaVon", 60000.0, "giaBan", 95000.0, "soLuongTon", 8, "nguongToiThieu", 10, "moTa", null, "trangThai", "HOAT_DONG"));

        DICH_VU.add(row("maDV", "DV001", "maDM", "DM004", "tenDV", "Tắm vệ sinh", "giaDV", 150000.0, "thoiLuong", 45, "loaiThuCung", "Chó dưới 5 kg", "moTa", "Chăm sóc cơ bản", "trangThai", "HOAT_DONG"));
        DICH_VU.add(row("maDV", "DV002", "maDM", "DM005", "tenDV", "Tắm & cắt tỉa", "giaDV", 300000.0, "thoiLuong", 90, "loaiThuCung", "Chó dưới 5 kg", "moTa", "Chăm sóc toàn diện", "trangThai", "HOAT_DONG"));
        DICH_VU.add(row("maDV", "DV003", "maDM", "DM005", "tenDV", "Cắt tỉa lông", "giaDV", 200000.0, "thoiLuong", 60, "loaiThuCung", "Chó, mèo", "moTa", "Làm đẹp - vệ sinh tai & móng", "trangThai", "HOAT_DONG"));
        DICH_VU.add(row("maDV", "DV004", "maDM", "DM006", "tenDV", "Lưu trú", "giaDV", 250000.0, "thoiLuong", 1440, "loaiThuCung", "Chó, mèo", "moTa", "Khách sạn thú cưng - theo ngày", "trangThai", "HOAT_DONG"));
        DICH_VU.add(row("maDV", "DV005", "maDM", "DM004", "tenDV", "Vệ sinh tai & cắt móng", "giaDV", 50000.0, "thoiLuong", 20, "loaiThuCung", "Chó, mèo", "moTa", "Dịch vụ bổ sung", "trangThai", "HOAT_DONG"));

        KHACH_HANG.add(row("maKH", "KH0128", "hoTen", "Nguyễn Thu Hà", "soDienThoai", "0903451286", "diaChi", "28 Nguyễn Văn Cừ, Q.5, TP.HCM", "ghiChu", null, "ngayTao", LocalDate.of(2026, 1, 5)));
        KHACH_HANG.add(row("maKH", "KH0129", "hoTen", "Trần Minh Khang", "soDienThoai", "0935554568", "diaChi", "12 Lê Lợi, Q.1, TP.HCM", "ghiChu", null, "ngayTao", LocalDate.of(2026, 2, 11)));
        KHACH_HANG.add(row("maKH", "KH0130", "hoTen", "Lê Hoàng Nam", "soDienThoai", "0917777823", "diaChi", "45 Hai Bà Trưng, Q.3, TP.HCM", "ghiChu", null, "ngayTao", LocalDate.of(2026, 3, 2)));
        KHACH_HANG.add(row("maKH", "KH0131", "hoTen", "Phạm Ngọc Linh", "soDienThoai", "0988883391", "diaChi", "9 Cách Mạng Tháng 8, Q.10, TP.HCM", "ghiChu", null, "ngayTao", LocalDate.of(2026, 3, 20)));
        KHACH_HANG.add(row("maKH", "KH0132", "hoTen", "Vũ Đức Huy", "soDienThoai", "0966665520", "diaChi", "77 Võ Văn Tần, Q.3, TP.HCM", "ghiChu", null, "ngayTao", LocalDate.of(2026, 4, 1)));

        THU_CUNG.add(row("maTC", "TC0024", "maKH", "KH0128", "ten", "Bông", "loai", "Chó", "giong", "Poodle", "tuoi", 2, "gioiTinh", "Cái", "canNang", 4.5, "tinhTrang", "Khỏe mạnh", "luuYDacBiet", "Da nhạy cảm, không dùng sản phẩm có hương liệu mạnh", "trangThai", "HOAT_DONG"));
        THU_CUNG.add(row("maTC", "TC0025", "maKH", "KH0129", "ten", "Milo", "loai", "Mèo", "giong", "Mèo Anh", "tuoi", 1, "gioiTinh", "Đực", "canNang", 3.8, "tinhTrang", "Khỏe mạnh", "luuYDacBiet", null, "trangThai", "HOAT_DONG"));
        THU_CUNG.add(row("maTC", "TC0026", "maKH", "KH0130", "ten", "Đậu", "loai", "Chó", "giong", "Corgi", "tuoi", 3, "gioiTinh", "Đực", "canNang", 9.0, "tinhTrang", "Khỏe mạnh", "luuYDacBiet", null, "trangThai", "HOAT_DONG"));
        THU_CUNG.add(row("maTC", "TC0027", "maKH", "KH0131", "ten", "Luna", "loai", "Mèo", "giong", "Mèo Ba Tư", "tuoi", 2, "gioiTinh", "Cái", "canNang", 3.2, "tinhTrang", "Khỏe mạnh", "luuYDacBiet", null, "trangThai", "HOAT_DONG"));
        THU_CUNG.add(row("maTC", "TC0028", "maKH", "KH0132", "ten", "Lucky", "loai", "Chó", "giong", "Golden", "tuoi", 4, "gioiTinh", "Đực", "canNang", 28.0, "tinhTrang", "Khỏe mạnh", "luuYDacBiet", null, "trangThai", "HOAT_DONG"));

        LocalDateTime now = LocalDateTime.now();
        THU_CUNG_DV.add(row("maSuDungDV", "SD0001", "maTC", "TC0024", "maDV", "DV002", "maNVSP", "NV003", "ngayThucHien", now.minusHours(3), "trangThai", "DANG_CHAM_SOC", "ghiChu", "Tắm - bước 2/4"));
        THU_CUNG_DV.add(row("maSuDungDV", "SD0002", "maTC", "TC0025", "maDV", "DV004", "maNVSP", "NV004", "ngayThucHien", now.minusHours(24), "trangThai", "DANG_CHAM_SOC", "ghiChu", "Lưu trú ngày 2/3"));
        THU_CUNG_DV.add(row("maSuDungDV", "SD0003", "maTC", "TC0026", "maDV", "DV001", "maNVSP", "NV003", "ngayThucHien", now.minusHours(2), "trangThai", "HOAN_TAT", "ghiChu", "Đã hoàn tất, chờ đón"));
        THU_CUNG_DV.add(row("maSuDungDV", "SD0004", "maTC", "TC0027", "maDV", "DV003", "maNVSP", "NV004", "ngayThucHien", now.minusHours(1), "trangThai", "HOAN_TAT", "ghiChu", "Cắt tỉa lông xong"));
        THU_CUNG_DV.add(row("maSuDungDV", "SD0005", "maTC", "TC0028", "maDV", "DV004", "maNVSP", "NV004", "ngayThucHien", now.minusHours(24), "trangThai", "DANG_CHAM_SOC", "ghiChu", "Lưu trú ngày 1/2"));

        KHUYEN_MAI.add(row("maKM", "KM001", "maNV", "NV001", "tenKM", "PIOX25 - Giảm 25%", "loai", "PHAN_TRAM_25", "giaTri", 25.0, "dieuKien", "Mọi hóa đơn", "ngayBatDau", LocalDate.of(2026, 1, 1), "ngayKetThuc", LocalDate.of(2026, 12, 31), "trangThai", "HOAT_DONG"));
        KHUYEN_MAI.add(row("maKM", "KM002", "maNV", "NV001", "tenKM", "PIOX50 - Giảm 50%", "loai", "PHAN_TRAM_50", "giaTri", 50.0, "dieuKien", "Khách thân thiết", "ngayBatDau", LocalDate.of(2026, 1, 1), "ngayKetThuc", LocalDate.of(2026, 12, 31), "trangThai", "HOAT_DONG"));

        for (int day = 0; day < 7; day++) {
            String hd1 = String.format("HD%04d", day * 2 + 1);
            String hd2 = String.format("HD%04d", day * 2 + 2);
            String sh = String.format("SH%04d", day);
            LocalDateTime dt = now.minusDays(day);
            HOA_DON.add(row("maHD", hd1, "ngayLap", dt, "maNV", "NV001", "maKH", "KH0128", "maKM", null, "phuongThucTT", "TIEN_MAT", "tienKhachDua", 1000000.0, "trangThai", "DA_THANH_TOAN", "lyDoHuy", null));
            HOA_DON.add(row("maHD", hd2, "ngayLap", dt, "maNV", "NV002", "maKH", "KH0129", "maKM", null, "phuongThucTT", "CHUYEN_KHOAN", "tienKhachDua", null, "trangThai", "DA_THANH_TOAN", "lyDoHuy", null));
            CHI_TIET_HD.add(row("maHD", hd1, "soDong", 1, "maSP", "SP003", "maSuDungDV", null, "soLuong", 1, "donGia", 450000.0));
            CHI_TIET_HD.add(row("maHD", hd1, "soDong", 2, "maSP", "SP001", "maSuDungDV", null, "soLuong", 2, "donGia", 50000.0));
            CHI_TIET_HD.add(row("maHD", hd2, "soDong", 1, "maSP", "SP006", "maSuDungDV", null, "soLuong", 2, "donGia", 120000.0));
            CHI_TIET_HD.add(row("maHD", hd2, "soDong", 2, "maSP", "SP004", "maSuDungDV", null, "soLuong", 1, "donGia", 90000.0));
            THU_CUNG_DV.add(row("maSuDungDV", sh, "maTC", "TC0025", "maDV", "DV002", "maNVSP", "NV003", "ngayThucHien", dt, "trangThai", "DA_THANH_TOAN", "ghiChu", "Dữ liệu mẫu"));
            CHI_TIET_HD.add(row("maHD", hd2, "soDong", 3, "maSP", null, "maSuDungDV", sh, "soLuong", 1, "donGia", 300000.0));
        }
    }

    public static Connection getConnection() {
        return (Connection) Proxy.newProxyInstance(
                OfflineDB.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if ("prepareStatement".equals(name)) {
                        return createStatement((String) args[0]);
                    }
                    if ("isValid".equals(name)) return true;
                    if ("close".equals(name) || "setAutoCommit".equals(name) || "commit".equals(name) || "rollback".equals(name)) {
                        return null;
                    }
                    if ("isClosed".equals(name)) return false;
                    return null;
                });
    }

    private static PreparedStatement createStatement(String sql) {
        final List<Object> params = new ArrayList<>();
        return (PreparedStatement) Proxy.newProxyInstance(
                OfflineDB.class.getClassLoader(),
                new Class<?>[]{PreparedStatement.class},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if (name.startsWith("set") && args != null && args.length >= 2 && args[0] instanceof Integer idx) {
                        while (params.size() < idx) params.add(null);
                        params.set(idx - 1, args[1]);
                        return null;
                    }
                    if ("executeQuery".equals(name)) {
                        return createResultSet(thucThiTruyVan(sql, params));
                    }
                    if ("executeUpdate".equals(name)) {
                        return thucThiCapNhat(sql, params);
                    }
                    if ("close".equals(name)) return null;
                    return null;
                });
    }

    private static ResultSet createResultSet(List<Map<String, Object>> rows) {
        return (ResultSet) Proxy.newProxyInstance(
                OfflineDB.class.getClassLoader(),
                new Class<?>[]{ResultSet.class},
                new InvocationHandler() {
                    int index = -1;
                    boolean lastWasNull = false;

                    private Object getVal(Object key) {
                        Map<String, Object> r = rows.get(index);
                        Object v;
                        if (key instanceof Integer colIdx) {
                            Iterator<Object> it = r.values().iterator();
                            v = null;
                            for (int i = 1; i <= colIdx && it.hasNext(); i++) v = it.next();
                        } else {
                            v = r.get((String) key);
                        }
                        lastWasNull = (v == null);
                        return v;
                    }

                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) {
                        String m = method.getName();
                        if ("next".equals(m)) {
                            index++;
                            return index < rows.size();
                        }
                        if ("close".equals(m)) return null;
                        if ("wasNull".equals(m)) return lastWasNull;
                        Object k = (args != null && args.length > 0) ? args[0] : null;
                        Object v = getVal(k);
                        if ("getString".equals(m)) return v == null ? null : v.toString();
                        if ("getBoolean".equals(m)) {
                            if (v instanceof Boolean b) return b;
                            if (v instanceof Number n) return n.intValue() != 0;
                            return Boolean.parseBoolean(String.valueOf(v));
                        }
                        if ("getInt".equals(m)) return v instanceof Number n ? n.intValue() : 0;
                        if ("getLong".equals(m)) return v instanceof Number n ? n.longValue() : 0L;
                        if ("getDouble".equals(m)) return v instanceof Number n ? n.doubleValue() : 0.0;
                        if ("getDate".equals(m)) {
                            if (v instanceof Date d) return d;
                            if (v instanceof LocalDate ld) return Date.valueOf(ld);
                            return null;
                        }
                        if ("getTimestamp".equals(m)) {
                            if (v instanceof Timestamp ts) return ts;
                            if (v instanceof LocalDateTime ldt) return Timestamp.valueOf(ldt);
                            return null;
                        }
                        return v;
                    }
                });
    }

    // ----------------------- Xử lý truy vấn -----------------------

    private static void ghepPrefix(Map<String, Object> dest, String prefix, Map<String, Object> src) {
        if (src == null) return;
        for (Map.Entry<String, Object> e : src.entrySet()) {
            dest.put(prefix + "_" + e.getKey(), e.getValue());
        }
    }

    private static Map<String, Object> timTheo(List<Map<String, Object>> bang, String cot, Object val) {
        if (val == null) return null;
        for (Map<String, Object> r : bang) {
            if (val.toString().equalsIgnoreCase(String.valueOf(r.get(cot)))) return r;
        }
        return null;
    }

    private static boolean khopLike(Object giaTri, Object mau) {
        if (giaTri == null || mau == null) return false;
        String s = giaTri.toString().toLowerCase();
        String p = mau.toString().toLowerCase().replace("%", "");
        return s.contains(p);
    }

    private static LocalDate toDate(Object o) {
        if (o instanceof LocalDate ld) return ld;
        if (o instanceof Date d) return d.toLocalDate();
        if (o instanceof String s) return LocalDate.parse(s);
        return LocalDate.now();
    }

    private static LocalDateTime toDateTime(Object o) {
        if (o instanceof LocalDateTime ldt) return ldt;
        if (o instanceof Timestamp ts) return ts.toLocalDateTime();
        return LocalDateTime.now();
    }

    private static synchronized List<Map<String, Object>> thucThiTruyVan(String sql, List<Object> p) {
        String s = sql.trim();

        // 1. SELECT MAX(...)
        if (s.startsWith("SELECT MAX(")) {
            String[] parts = s.split("\\s+");
            String cot = parts[1].substring(4, parts[1].length() - 1);
            String bang = parts[3];
            String prefix = p.isEmpty() ? "" : p.get(0).toString().replace("%", "");
            List<Map<String, Object>> tbl = layBang(bang);
            String max = null;
            for (Map<String, Object> r : tbl) {
                String v = String.valueOf(r.get(cot));
                if (v.startsWith(prefix) && (max == null || v.compareTo(max) > 0)) max = v;
            }
            return Collections.singletonList(row("max", max));
        }

        // 2. SELECT COUNT(*)
        if (s.startsWith("SELECT COUNT(*)")) {
            long c = 0;
            if (s.contains("FROM TaiKhoan WHERE tenDangNhap")) {
                c = TAI_KHOAN.stream().filter(r -> r.get("tenDangNhap").equals(p.get(0))).count();
            } else if (s.contains("FROM TaiKhoan WHERE trangThai = 1")) {
                c = TAI_KHOAN.stream().filter(r -> Boolean.TRUE.equals(r.get("trangThai"))).count();
            } else if (s.contains("FROM ThuCungDichVu WHERE maDV")) {
                c = THU_CUNG_DV.stream().filter(r -> r.get("maDV").equals(p.get(0))).count();
            } else if (s.contains("FROM ThuCungDichVu WHERE trangThai")) {
                c = THU_CUNG_DV.stream().filter(r -> r.get("trangThai").equals(String.valueOf(p.get(0)))).count();
            } else if (s.contains("FROM NhanVien WHERE email")) {
                c = NHAN_VIEN.stream().filter(r -> p.get(0).equals(r.get("email"))).count();
            } else if (s.contains("FROM SanPhamPhuKien WHERE maVach")) {
                c = SAN_PHAM.stream().filter(r -> p.get(0).equals(r.get("maVach")) && !p.get(1).equals(r.get("maSP"))).count();
            }
            return Collections.singletonList(row("count", c));
        }

        // 3. ChuCuaHang
        if (s.contains("FROM ChuCuaHang")) {
            if (s.contains("WHERE maChu")) {
                Map<String, Object> r = timTheo(CHU, "maChu", p.get(0));
                return r == null ? Collections.emptyList() : Collections.singletonList(new LinkedHashMap<>(r));
            }
            return CHU.isEmpty() ? Collections.emptyList() : Collections.singletonList(new LinkedHashMap<>(CHU.get(0)));
        }

        // 4. TaiKhoan
        if (s.contains("FROM TaiKhoan tk")) {
            List<Map<String, Object>> kq = new ArrayList<>();
            boolean timTatCa = !s.contains("WHERE ");
            boolean timTheoMa = s.contains("WHERE tk.maTK = ?");
            String key = p.isEmpty() ? "" : String.valueOf(p.get(0));
            for (Map<String, Object> tk : TAI_KHOAN) {
                Map<String, Object> nv = timTheo(NHAN_VIEN, "maNV", tk.get("maNV"));
                Map<String, Object> ch = timTheo(CHU, "maChu", tk.get("maChu"));
                boolean match;
                if (timTatCa) {
                    match = true;
                } else if (timTheoMa) {
                    match = key.equalsIgnoreCase(String.valueOf(tk.get("maTK")));
                } else {
                    match = key.equalsIgnoreCase(String.valueOf(tk.get("tenDangNhap")))
                            || (nv != null && key.equalsIgnoreCase(String.valueOf(nv.get("email"))))
                            || (ch != null && key.equalsIgnoreCase(String.valueOf(ch.get("email"))));
                }
                if (match) {
                    Map<String, Object> m = new LinkedHashMap<>(tk);
                    ghepPrefix(m, "nv", nv);
                    kq.add(m);
                }
            }
            return kq;
        }
        if (s.contains("SELECT tenDangNhap FROM TaiKhoan WHERE tenDangNhap LIKE ?")) {
            List<Map<String, Object>> kq = new ArrayList<>();
            Object mau = p.isEmpty() ? "" : p.get(0);
            for (Map<String, Object> tk : TAI_KHOAN) {
                if (khopLike(tk.get("tenDangNhap"), mau)) {
                    kq.add(row("tenDangNhap", tk.get("tenDangNhap")));
                }
            }
            return kq;
        }

        // 5. DanhMuc
        if (s.contains("FROM DanhMuc dm")) {
            List<Map<String, Object>> kq = new ArrayList<>();
            for (Map<String, Object> dm : DANH_MUC) {
                if (s.contains("dm.loai = ?") && !dm.get("loai").equals(p.get(0))) continue;
                if (s.contains("dm.maDM = ?") && !dm.get("maDM").equals(p.get(0))) continue;
                Map<String, Object> m = new LinkedHashMap<>();
                ghepPrefix(m, "dm", dm);
                m.put("maChu", dm.get("maChu"));
                kq.add(m);
            }
            return kq;
        }

        // 6. DichVu
        if (s.contains("FROM DichVu dv")) {
            List<Map<String, Object>> kq = new ArrayList<>();
            for (Map<String, Object> dv : DICH_VU) {
                int idx = 0;
                if (s.contains("dv.maDV = ?") && !dv.get("maDV").equals(p.get(idx++))) continue;
                if (s.contains("dv.tenDV LIKE ?")) {
                    Object k = p.get(idx);
                    idx += 2;
                    if (!khopLike(dv.get("tenDV"), k) && !khopLike(dv.get("maDV"), k)) continue;
                }
                if (s.contains("dv.trangThai = ?") && !dv.get("trangThai").equals(String.valueOf(p.get(idx)))) continue;
                Map<String, Object> m = new LinkedHashMap<>();
                ghepPrefix(m, "dv", dv);
                ghepPrefix(m, "dm", timTheo(DANH_MUC, "maDM", dv.get("maDM")));
                kq.add(m);
            }
            return kq;
        }

        // 7. SanPhamPhuKien
        if (s.contains("FROM SanPhamPhuKien sp")) {
            if (s.contains("SUM(ct.soLuong)")) {
                Map<String, Integer> sold = new HashMap<>();
                for (Map<String, Object> ct : CHI_TIET_HD) {
                    Object maSP = ct.get("maSP");
                    if (maSP == null) continue;
                    Map<String, Object> hd = timTheo(HOA_DON, "maHD", ct.get("maHD"));
                    if (hd != null && "DA_THANH_TOAN".equals(hd.get("trangThai"))) {
                        int sl = ct.get("soLuong") instanceof Number n ? n.intValue() : 0;
                        sold.merge(String.valueOf(maSP), sl, Integer::sum);
                    }
                }
                int limit = p.isEmpty() ? 5 : ((Number) p.get(p.size() - 1)).intValue();
                List<Map<String, Object>> ranked = new ArrayList<>();
                for (Map<String, Object> sp : SAN_PHAM) {
                    if (!"HOAT_DONG".equals(sp.get("trangThai"))) continue;
                    String id = String.valueOf(sp.get("maSP"));
                    if (!sold.containsKey(id)) continue;
                    Map<String, Object> m = new LinkedHashMap<>();
                    ghepPrefix(m, "sp", sp);
                    ghepPrefix(m, "dm", timTheo(DANH_MUC, "maDM", sp.get("maDM")));
                    ranked.add(m);
                }
                ranked.sort((a, b) -> Integer.compare(
                        sold.getOrDefault(String.valueOf(b.get("sp_maSP")), 0),
                        sold.getOrDefault(String.valueOf(a.get("sp_maSP")), 0)));
                return ranked.size() > limit ? new ArrayList<>(ranked.subList(0, limit)) : ranked;
            }
            List<Map<String, Object>> kq = new ArrayList<>();
            for (Map<String, Object> sp : SAN_PHAM) {
                int idx = 0;
                if (s.contains("sp.maSP = ?") && !sp.get("maSP").equals(p.get(idx++))) continue;
                if (s.contains("sp.tenSP LIKE ?")) {
                    Object k = p.get(idx);
                    idx += 3;
                    if (!khopLike(sp.get("tenSP"), k) && !khopLike(sp.get("maSP"), k) && !khopLike(sp.get("maVach"), k)) continue;
                }
                if (s.contains("sp.trangThai = ?") && !sp.get("trangThai").equals(String.valueOf(p.get(idx++)))) continue;
                if (s.contains("sp.maDM = ?") && !sp.get("maDM").equals(String.valueOf(p.get(idx)))) continue;
                Map<String, Object> m = new LinkedHashMap<>();
                ghepPrefix(m, "sp", sp);
                ghepPrefix(m, "dm", timTheo(DANH_MUC, "maDM", sp.get("maDM")));
                kq.add(m);
            }
            return kq;
        }

        // 8. KhachHang
        if (s.contains("FROM KhachHang kh")) {
            List<Map<String, Object>> kq = new ArrayList<>();
            for (Map<String, Object> kh : KHACH_HANG) {
                if (s.contains("kh.maKH = ?") && !kh.get("maKH").equals(p.get(0))) continue;
                if (s.contains("kh.soDienThoai = ?") && !kh.get("soDienThoai").equals(p.get(0))) continue;
                if (s.contains("kh.hoTen LIKE ?")) {
                    Object k = p.get(0);
                    if (!khopLike(kh.get("hoTen"), k) && !khopLike(kh.get("soDienThoai"), k) && !khopLike(kh.get("maKH"), k)) continue;
                }
                Map<String, Object> m = new LinkedHashMap<>();
                ghepPrefix(m, "kh", kh);
                kq.add(m);
            }
            return kq;
        }

        // 9. ThuCung
        if (s.contains("FROM ThuCung tc")) {
            List<Map<String, Object>> kq = new ArrayList<>();
            for (Map<String, Object> tc : THU_CUNG) {
                Map<String, Object> kh = timTheo(KHACH_HANG, "maKH", tc.get("maKH"));
                if (s.contains("tc.maTC = ?") && !tc.get("maTC").equals(p.get(0))) continue;
                if (s.contains("tc.maKH = ?") && !tc.get("maKH").equals(p.get(0))) continue;
                if (s.contains("tc.ten LIKE ?")) {
                    Object k = p.get(0);
                    if (!khopLike(tc.get("ten"), k) && !khopLike(tc.get("maTC"), k) && (kh == null || !khopLike(kh.get("hoTen"), k))) continue;
                }
                Map<String, Object> m = new LinkedHashMap<>();
                ghepPrefix(m, "tc", tc);
                ghepPrefix(m, "kh", kh);
                kq.add(m);
            }
            return kq;
        }

        // 10. NhanVien
        if (s.contains("FROM NhanVien nv")) {
            List<Map<String, Object>> kq = new ArrayList<>();
            for (Map<String, Object> nv : NHAN_VIEN) {
                if (s.contains("nv.maNV = ?") && !nv.get("maNV").equals(p.get(0))) continue;
                if (s.contains("nv.loaiNV = ?") && !nv.get("loaiNV").equals(p.get(0))) continue;
                if (s.contains("nv.trangThai = 1") && !Boolean.TRUE.equals(nv.get("trangThai"))) continue;
                Map<String, Object> m = new LinkedHashMap<>();
                ghepPrefix(m, "nv", nv);
                kq.add(m);
            }
            return kq;
        }

        // 11. ThuCungDichVu
        if (s.contains("FROM ThuCungDichVu sd")) {
            List<Map<String, Object>> kq = new ArrayList<>();
            for (Map<String, Object> sd : THU_CUNG_DV) {
                Map<String, Object> tc = timTheo(THU_CUNG, "maTC", sd.get("maTC"));
                Map<String, Object> kh = tc == null ? null : timTheo(KHACH_HANG, "maKH", tc.get("maKH"));
                Map<String, Object> dv = timTheo(DICH_VU, "maDV", sd.get("maDV"));
                Map<String, Object> nv = timTheo(NHAN_VIEN, "maNV", sd.get("maNVSP"));

                if (s.contains("sd.maSuDungDV = ?") && !sd.get("maSuDungDV").equals(p.get(0))) continue;
                if (s.contains("NOT EXISTS")) {
                    if (kh == null || !kh.get("maKH").equals(p.get(0))) continue;
                    if (!"HOAN_TAT".equals(sd.get("trangThai"))) continue;
                    boolean daLap = CHI_TIET_HD.stream().anyMatch(ct -> {
                        if (!sd.get("maSuDungDV").equals(ct.get("maSuDungDV"))) return false;
                        Map<String, Object> hd = timTheo(HOA_DON, "maHD", ct.get("maHD"));
                        return hd != null && !"DA_HUY".equals(hd.get("trangThai"));
                    });
                    if (daLap) continue;
                } else {
                    int idx = 0;
                    if (s.contains("tc.ten LIKE ?")) {
                        Object k = p.get(0);
                        idx += 4;
                        boolean ok = (tc != null && (khopLike(tc.get("ten"), k) || khopLike(tc.get("maTC"), k)))
                                || (kh != null && khopLike(kh.get("hoTen"), k))
                                || khopLike(sd.get("maSuDungDV"), k);
                        if (!ok) continue;
                    }
                    if (s.contains("sd.trangThai IN")) {
                        Set<String> allowed = new HashSet<>();
                        for (int i = idx; i < p.size(); i++) allowed.add(String.valueOf(p.get(i)));
                        if (!allowed.contains(String.valueOf(sd.get("trangThai")))) continue;
                    }
                }
                Map<String, Object> m = new LinkedHashMap<>();
                ghepPrefix(m, "sd", sd);
                ghepPrefix(m, "tc", tc);
                ghepPrefix(m, "kh", kh);
                ghepPrefix(m, "dv", dv);
                ghepPrefix(m, "nv", nv);
                kq.add(m);
            }
            return kq;
        }

        // 12. KhuyenMai
        if (s.contains("FROM KhuyenMai")) {
            List<Map<String, Object>> kq = new ArrayList<>();
            LocalDate homNay = LocalDate.now();
            for (Map<String, Object> km : KHUYEN_MAI) {
                if (s.contains("WHERE maKM = ? AND") || (s.contains("WHERE maKM = ?") && !s.contains("OR tenKM"))) {
                    if (!String.valueOf(km.get("maKM")).equalsIgnoreCase(String.valueOf(p.get(0)))) continue;
                } else if (s.contains("OR tenKM LIKE ?")) {
                    if (!String.valueOf(km.get("maKM")).equalsIgnoreCase(String.valueOf(p.get(0)))
                            && !khopLike(km.get("tenKM"), p.get(1))) continue;
                } else if (s.contains("CURRENT_DATE()")) {
                    if (!"HOAT_DONG".equals(km.get("trangThai"))) continue;
                    LocalDate bd = toDate(km.get("ngayBatDau"));
                    LocalDate kt = toDate(km.get("ngayKetThuc"));
                    if (homNay.isBefore(bd) || homNay.isAfter(kt)) continue;
                }
                kq.add(new LinkedHashMap<>(km));
            }
            return kq;
        }

        // 13. HoaDon
        if (s.contains("SELECT 1 FROM HoaDon WHERE maHD = ?")) {
            Map<String, Object> hd = timTheo(HOA_DON, "maHD", p.get(0));
            return hd == null ? Collections.emptyList() : Collections.singletonList(row("1", 1));
        }
        if (s.contains("SELECT trangThai FROM HoaDon")) {
            Map<String, Object> hd = timTheo(HOA_DON, "maHD", p.get(0));
            return hd == null ? Collections.emptyList() : Collections.singletonList(row("trangThai", hd.get("trangThai")));
        }
        if (s.contains("FROM ChiTietHoaDon ct")) {
            Set<String> maHDs = new HashSet<>();
            for (Map<String, Object> h : locHoaDon(s, p)) maHDs.add(String.valueOf(h.get("maHD")));
            List<Map<String, Object>> kq = new ArrayList<>();
            for (Map<String, Object> ct : CHI_TIET_HD) {
                if (!maHDs.contains(String.valueOf(ct.get("maHD")))) continue;
                Map<String, Object> m = new LinkedHashMap<>(ct);
                if (ct.get("maSP") != null) {
                    ghepPrefix(m, "sp", timTheo(SAN_PHAM, "maSP", ct.get("maSP")));
                } else if (ct.get("maSuDungDV") != null) {
                    Map<String, Object> sd = timTheo(THU_CUNG_DV, "maSuDungDV", ct.get("maSuDungDV"));
                    ghepPrefix(m, "sd", sd);
                    if (sd != null) {
                        ghepPrefix(m, "tc", timTheo(THU_CUNG, "maTC", sd.get("maTC")));
                        ghepPrefix(m, "dv", timTheo(DICH_VU, "maDV", sd.get("maDV")));
                    }
                }
                kq.add(m);
            }
            return kq;
        }
        if (s.contains("FROM HoaDon h")) {
            return locHoaDon(s, p);
        }

        return Collections.emptyList();
    }

    private static List<Map<String, Object>> locHoaDon(String s, List<Object> p) {
        List<Map<String, Object>> kq = new ArrayList<>();
        for (Map<String, Object> hd : HOA_DON) {
            Map<String, Object> nv = timTheo(NHAN_VIEN, "maNV", hd.get("maNV"));
            Map<String, Object> kh = timTheo(KHACH_HANG, "maKH", hd.get("maKH"));
            if (s.contains("h.maHD = ?") && !hd.get("maHD").equals(p.get(0))) continue;
            if (s.contains("h.trangThai = 'CHO_THANH_TOAN'") && !"CHO_THANH_TOAN".equals(hd.get("trangThai"))) continue;
            if (s.contains("h.trangThai = 'DA_THANH_TOAN'")) {
                if (!"DA_THANH_TOAN".equals(hd.get("trangThai"))) continue;
                LocalDateTime nl = toDateTime(hd.get("ngayLap"));
                LocalDateTime tu = toDateTime(p.get(0));
                LocalDateTime den = toDateTime(p.get(1));
                if (nl.isBefore(tu) || !nl.isBefore(den)) continue;
            }
            if (s.contains("h.maHD LIKE ?")) {
                Object k = p.get(0);
                if (!khopLike(hd.get("maHD"), k) && (kh == null || !khopLike(kh.get("hoTen"), k))) continue;
            }
            Map<String, Object> m = new LinkedHashMap<>(hd);
            ghepPrefix(m, "nv", nv);
            ghepPrefix(m, "kh", kh);
            kq.add(m);
        }
        return kq;
    }

    private static synchronized int thucThiCapNhat(String sql, List<Object> p) {
        String s = sql.trim();
        if (s.startsWith("UPDATE KhuyenMai SET tenKM")) {
            Map<String, Object> r = timTheo(KHUYEN_MAI, "maKM", p.get(6));
            if (r == null) return 0;
            r.put("tenKM", p.get(0));
            r.put("loai", String.valueOf(p.get(1)));
            r.put("giaTri", p.get(2));
            r.put("dieuKien", p.get(3));
            r.put("ngayBatDau", toDate(p.get(4)));
            r.put("ngayKetThuc", toDate(p.get(5)));
            return 1;
        }
        if (s.startsWith("INSERT INTO KhuyenMai")) {
            KHUYEN_MAI.add(row(
                    "maKM", p.get(0),
                    "maNV", p.get(1),
                    "tenKM", p.get(2),
                    "loai", String.valueOf(p.get(3)),
                    "giaTri", p.get(4),
                    "dieuKien", p.get(5),
                    "ngayBatDau", toDate(p.get(6)),
                    "ngayKetThuc", toDate(p.get(7)),
                    "trangThai", String.valueOf(p.get(8))
            ));
            return 1;
        }
        if (s.startsWith("INSERT INTO TaiKhoan")) {
            TAI_KHOAN.add(row("maTK", p.get(0), "tenDangNhap", p.get(1), "matKhau", p.get(2), "trangThai", p.get(3),
                    "vaiTro", String.valueOf(p.get(4)), "ngayTao", toDate(p.get(5)), "maNV", p.get(6),
                    "maChu", p.size() > 7 ? p.get(7) : null));
            return 1;
        }
        if (s.startsWith("UPDATE TaiKhoan SET matKhau")) {
            Map<String, Object> r = timTheo(TAI_KHOAN, "maTK", p.get(1));
            if (r != null) r.put("matKhau", p.get(0));
            return 1;
        }
        if (s.startsWith("UPDATE TaiKhoan SET trangThai")) {
            Map<String, Object> r = timTheo(TAI_KHOAN, "maTK", p.get(1));
            if (r != null) r.put("trangThai", p.get(0));
            return 1;
        }
        if (s.startsWith("INSERT INTO NhanVien")) {
            NHAN_VIEN.add(row("maNV", p.get(0), "maChu", p.get(1), "loaiNV", p.get(2), "hoTen", p.get(3),
                    "gioiTinh", p.get(4), "ngaySinh", toDate(p.get(5)), "ngayVaoLam", toDate(p.get(6)),
                    "soDienThoai", p.get(7), "email", p.get(8), "trangThai", p.get(9), "caLamViec", p.get(10), "chuyenMon", p.get(11)));
            return 1;
        }
        if (s.startsWith("INSERT INTO DichVu")) {
            DICH_VU.add(row("maDV", p.get(0), "maDM", p.get(1), "tenDV", p.get(2), "giaDV", p.get(3),
                    "thoiLuong", p.get(4), "loaiThuCung", p.get(5), "moTa", p.get(6), "trangThai", String.valueOf(p.get(7))));
            return 1;
        }
        if (s.startsWith("UPDATE DichVu SET maDM")) {
            Map<String, Object> r = timTheo(DICH_VU, "maDV", p.get(7));
            if (r != null) {
                r.put("maDM", p.get(0)); r.put("tenDV", p.get(1)); r.put("giaDV", p.get(2));
                r.put("thoiLuong", p.get(3)); r.put("loaiThuCung", p.get(4)); r.put("moTa", p.get(5));
                r.put("trangThai", String.valueOf(p.get(6)));
            }
            return 1;
        }
        if (s.startsWith("UPDATE DichVu SET trangThai")) {
            Map<String, Object> r = timTheo(DICH_VU, "maDV", p.get(1));
            if (r != null) r.put("trangThai", String.valueOf(p.get(0)));
            return 1;
        }
        if (s.startsWith("UPDATE KhuyenMai SET trangThai")) {
            Map<String, Object> r = timTheo(KHUYEN_MAI, "maKM", p.get(1));
            if (r == null) return 0;
            r.put("trangThai", String.valueOf(p.get(0)));
            return 1;
        }
        if (s.startsWith("DELETE FROM DichVu")) {
            DICH_VU.removeIf(r -> r.get("maDV").equals(p.get(0)));
            return 1;
        }
        if (s.startsWith("INSERT INTO SanPhamPhuKien")) {
            SAN_PHAM.add(row("maSP", p.get(0), "maDM", p.get(1), "tenSP", p.get(2), "maVach", p.get(3),
                    "giaVon", p.get(4), "giaBan", p.get(5), "soLuongTon", p.get(6), "nguongToiThieu", p.get(7),
                    "moTa", p.get(8), "trangThai", String.valueOf(p.get(9))));
            return 1;
        }
        if (s.startsWith("UPDATE SanPhamPhuKien SET maDM")) {
            Map<String, Object> r = timTheo(SAN_PHAM, "maSP", p.get(9));
            if (r != null) {
                r.put("maDM", p.get(0)); r.put("tenSP", p.get(1)); r.put("maVach", p.get(2));
                r.put("giaVon", p.get(3)); r.put("giaBan", p.get(4)); r.put("soLuongTon", p.get(5));
                r.put("nguongToiThieu", p.get(6)); r.put("moTa", p.get(7)); r.put("trangThai", String.valueOf(p.get(8)));
            }
            return 1;
        }
        if (s.startsWith("UPDATE SanPhamPhuKien SET trangThai")) {
            Map<String, Object> r = timTheo(SAN_PHAM, "maSP", p.get(1));
            if (r != null) r.put("trangThai", String.valueOf(p.get(0)));
            return 1;
        }
        if (s.startsWith("UPDATE SanPhamPhuKien SET soLuongTon")) {
            Map<String, Object> r = timTheo(SAN_PHAM, "maSP", p.get(1));
            int sl = ((Number) p.get(0)).intValue();
            if (r != null && ((Number) r.get("soLuongTon")).intValue() >= sl) {
                r.put("soLuongTon", ((Number) r.get("soLuongTon")).intValue() - sl);
                return 1;
            }
            return 0;
        }
        if (s.startsWith("INSERT INTO KhachHang")) {
            KHACH_HANG.add(row("maKH", p.get(0), "hoTen", p.get(1), "soDienThoai", p.get(2),
                    "diaChi", p.get(3), "ghiChu", p.get(4), "ngayTao", toDate(p.get(5))));
            return 1;
        }
        if (s.startsWith("UPDATE KhachHang")) {
            Map<String, Object> r = timTheo(KHACH_HANG, "maKH", p.get(4));
            if (r != null) {
                r.put("hoTen", p.get(0)); r.put("soDienThoai", p.get(1)); r.put("diaChi", p.get(2)); r.put("ghiChu", p.get(3));
            }
            return 1;
        }
        if (s.startsWith("INSERT INTO ThuCung (")) {
            THU_CUNG.add(row("maTC", p.get(0), "maKH", p.get(1), "ten", p.get(2), "loai", p.get(3),
                    "giong", p.get(4), "tuoi", p.get(5), "gioiTinh", p.get(6), "canNang", p.get(7),
                    "tinhTrang", p.get(8), "luuYDacBiet", p.get(9), "trangThai", p.get(10)));
            return 1;
        }
        if (s.startsWith("UPDATE ThuCung SET")) {
            Map<String, Object> r = timTheo(THU_CUNG, "maTC", p.get(8));
            if (r != null) {
                r.put("ten", p.get(0)); r.put("loai", p.get(1)); r.put("giong", p.get(2)); r.put("tuoi", p.get(3));
                r.put("gioiTinh", p.get(4)); r.put("canNang", p.get(5)); r.put("tinhTrang", p.get(6)); r.put("luuYDacBiet", p.get(7));
            }
            return 1;
        }
        if (s.startsWith("INSERT INTO ThuCungDichVu")) {
            THU_CUNG_DV.add(row("maSuDungDV", p.get(0), "maTC", p.get(1), "maDV", p.get(2), "maNVSP", p.get(3),
                    "ngayThucHien", toDateTime(p.get(4)), "trangThai", String.valueOf(p.get(5)), "ghiChu", p.get(6)));
            return 1;
        }
        if (s.startsWith("UPDATE ThuCungDichVu SET trangThai = ?, ghiChu")) {
            Map<String, Object> r = timTheo(THU_CUNG_DV, "maSuDungDV", p.get(2));
            if (r != null) {
                r.put("trangThai", String.valueOf(p.get(0)));
                if (p.get(1) != null) r.put("ghiChu", p.get(1));
            }
            return 1;
        }
        if (s.startsWith("UPDATE ThuCungDichVu SET trangThai = ? WHERE")) {
            Map<String, Object> r = timTheo(THU_CUNG_DV, "maSuDungDV", p.get(1));
            if (r != null) r.put("trangThai", String.valueOf(p.get(0)));
            return 1;
        }
        if (s.startsWith("INSERT INTO HoaDon")) {
            HOA_DON.add(row("maHD", p.get(0), "ngayLap", toDateTime(p.get(1)), "maNV", p.get(2), "maKH", p.get(3),
                    "maKM", p.get(4), "phuongThucTT", p.get(5) == null ? null : String.valueOf(p.get(5)),
                    "tienKhachDua", p.get(6), "trangThai", String.valueOf(p.get(7)), "lyDoHuy", p.get(8)));
            return 1;
        }
        if (s.startsWith("UPDATE HoaDon SET maKH")) {
            Map<String, Object> r = timTheo(HOA_DON, "maHD", p.get(6));
            if (r != null) {
                r.put("maKH", p.get(0)); r.put("maKM", p.get(1));
                r.put("phuongThucTT", p.get(2) == null ? null : String.valueOf(p.get(2)));
                r.put("tienKhachDua", p.get(3)); r.put("trangThai", String.valueOf(p.get(4))); r.put("lyDoHuy", p.get(5));
            }
            return 1;
        }
        if (s.startsWith("UPDATE HoaDon SET trangThai = 'DA_HUY'")) {
            Map<String, Object> r = timTheo(HOA_DON, "maHD", p.get(1));
            if (r != null) {
                r.put("trangThai", "DA_HUY"); r.put("lyDoHuy", p.get(0));
            }
            return 1;
        }
        if (s.startsWith("DELETE FROM ChiTietHoaDon")) {
            CHI_TIET_HD.removeIf(r -> r.get("maHD").equals(p.get(0)));
            return 1;
        }
        if (s.startsWith("INSERT INTO ChiTietHoaDon")) {
            CHI_TIET_HD.add(row("maHD", p.get(0), "soDong", p.get(1), "maSP", p.get(2),
                    "maSuDungDV", p.get(3), "soLuong", p.get(4), "donGia", p.get(5)));
            return 1;
        }
        return 1;
    }

    private static List<Map<String, Object>> layBang(String ten) {
        return switch (ten) {
            case "TaiKhoan" -> TAI_KHOAN;
            case "NhanVien" -> NHAN_VIEN;
            case "DichVu" -> DICH_VU;
            case "SanPhamPhuKien" -> SAN_PHAM;
            case "KhachHang" -> KHACH_HANG;
            case "ThuCung" -> THU_CUNG;
            case "ThuCungDichVu" -> THU_CUNG_DV;
            case "HoaDon" -> HOA_DON;
            case "KhuyenMai" -> KHUYEN_MAI;
            default -> Collections.emptyList();
        };
    }
}
