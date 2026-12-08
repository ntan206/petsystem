package business;

import dao.*;
import entity.*;
import enums.*;
import util.*;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.imageio.ImageIO;
import java.awt.Desktop;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** UC005 Tạo đơn hàng + UC006 Thanh toán (Nhân viên cửa hàng). */
public class ThanhToanBusiness {

    private final HoaDonDAO hoaDonDAO = new HoaDonDAO();
    private final KhachHangDAO khachHangDAO = new KhachHangDAO();
    private final SanPhamDAO sanPhamDAO = new SanPhamDAO();
    private final ThuCungDichVuDAO phieuDAO = new ThuCungDichVuDAO();
    private final KhuyenMaiDAO khuyenMaiDAO = new KhuyenMaiDAO();

    // ---------------------------------------------------------------- tra cứu
    public List<KhachHang> timKhachHang(String tuKhoa) {
        return khachHangDAO.tim(tuKhoa);
    }

    public KhachHang timKhachHangTheoMa(String maKH) {
        if (maKH == null || maKH.isBlank()) {
            return null;
        }
        return khachHangDAO.timTheoMa(maKH.trim());
    }

    public KhachHang timKhachHangTheoSdt(String tuKhoa) {
        if (tuKhoa == null || tuKhoa.isBlank()) {
            return null;
        }
        String clean = tuKhoa.trim();
        KhachHang exact = khachHangDAO.timTheoSdt(clean);
        if (exact != null) {
            return exact;
        }
        List<KhachHang> list = khachHangDAO.tim(clean);
        return list.isEmpty() ? null : list.get(0);
    }

    public List<ThuCungDichVu> dichVuChoThanhToan(KhachHang kh) {
        return kh == null ? List.of() : phieuDAO.timChuaLapHoaDon(kh.getMaKH());
    }

    public List<SanPhamPhuKien> timSanPham(String tuKhoa) {
        return sanPhamDAO.tim(tuKhoa, TrangThaiSanPham.HOAT_DONG, null);
    }

    /** Tìm khớp chính xác theo mã vạch hoặc mã sản phẩm (ưu tiên khi nhập/quét mã). */
    public SanPhamPhuKien timSanPhamTheoMaHoacMaVach(String input) {
        if (input == null || input.isBlank()) {
            return null;
        }
        String key = input.trim();
        List<SanPhamPhuKien> results = timSanPham(key);
        for (SanPhamPhuKien sp : results) {
            if (sp.getMaVach() != null && sp.getMaVach().trim().equalsIgnoreCase(key)) {
                return sp;
            }
        }
        for (SanPhamPhuKien sp : results) {
            if (sp.getMaSP() != null && sp.getMaSP().trim().equalsIgnoreCase(key)) {
                return sp;
            }
        }
        return results.size() == 1 ? results.get(0) : null;
    }

    /** 
     * Lấy danh sách sản phẩm bán chạy để hiển thị lên thẻ Gợi ý (UI)
     */
    public List<SanPhamPhuKien> timSanPhamBanChay(int limit) {
        // Lưu ý: Cần đảm bảo hàm timSanPhamBanChay(limit) đã được khai báo bên SanPhamDAO
        return sanPhamDAO.timSanPhamBanChay(limit);
    }

    public List<HoaDon> hoaDonChoThanhToan() {
        return hoaDonDAO.timChoThanhToan();
    }

    public HoaDon moHoaDon(String maHD) {
        HoaDon hd = hoaDonDAO.timTheoMa(maHD);
        if (hd == null) throw new BusinessException("Không tìm thấy hóa đơn " + maHD);
        return hd;
    }

    // ---------------------------------------------------------------- lập hóa đơn (UC005)
    public HoaDon taoHoaDonMoi() {
        PhienLamViec.yeuCauVaiTro(VaiTro.BAN_HANG);
        HoaDon hd = new HoaDon(hoaDonDAO.sinhMaMoi());
        hd.setNgayLap(LocalDateTime.now());
        
        NhanVienBanHang nvbh = PhienLamViec.getNhanVienBanHang();
        if (nvbh == null) {
            for (NhanVien n : new NhanVienDAO().timTheoLoai("BAN_HANG", true)) {
                if (n instanceof NhanVienBanHang b) { 
                    nvbh = b; 
                    break; 
                }
            }
        }
        
        hd.setNhanVien(nvbh);
        hd.setTrangThai(TrangThaiHoaDon.CHO_THANH_TOAN);
        return hd;
    }

    public void themSanPham(HoaDon hd, SanPhamPhuKien sp, int soLuong) {
        kiemTraSua(hd);
        if (sp == null) throw new BusinessException("Vui lòng chọn sản phẩm");
        if (soLuong <= 0) throw new BusinessException("Số lượng phải lớn hơn 0");
        
        SanPhamPhuKien moi = sanPhamDAO.timTheoMa(sp.getMaSP()); // lấy số liệu tồn kho mới nhất
        if (moi == null || moi.getTrangThai() != TrangThaiSanPham.HOAT_DONG) {
            throw new BusinessException("Sản phẩm đã tạm ngưng kinh doanh");
        }

        // Tự động cộng dồn số lượng nếu sản phẩm đã có trong hóa đơn
        ChiTietHoaDon daCo = null;
        for (ChiTietHoaDon ct : hd.getChiTiet()) {
            if (ct.getSanPham() != null && ct.getSanPham().getMaSP().equals(moi.getMaSP())) {
                daCo = ct;
                break;
            }
        }
        
        int tong = soLuong + (daCo == null ? 0 : daCo.getSoLuong());
        if (tong > moi.getSoLuongTon()) {
            throw new BusinessException("Tồn kho \"" + moi.getTenSP() + "\" chỉ còn " + moi.getSoLuongTon());
        }
        
        if (daCo != null) {
            daCo.setSoLuong(tong);
            daCo.setDonGia(moi.getGiaBan()); // Cập nhật lại giá nhỡ có thay đổi
        } else {
            hd.themChiTiet(ChiTietHoaDon.ofSanPham(moi, soLuong));
        }
    }

    public void themDichVu(HoaDon hd, ThuCungDichVu phieu) {
        kiemTraSua(hd);
        if (phieu == null) throw new BusinessException("Vui lòng chọn dịch vụ");
        
        for (ChiTietHoaDon ct : hd.getChiTiet()) {
            if (ct.getSuDungDichVu() != null && ct.getSuDungDichVu().getMaSuDungDV().equals(phieu.getMaSuDungDV())) {
                throw new BusinessException("Dịch vụ đã có trong hóa đơn");
            }
        }
        
        ThuCungDichVu moi = phieuDAO.timTheoMa(phieu.getMaSuDungDV());
        if (moi == null || moi.getTrangThai() != TrangThaiPhieuDichVu.HOAN_TAT) {
            throw new BusinessException("Chỉ thanh toán được dịch vụ đã hoàn tất");
        }
        hd.themChiTiet(ChiTietHoaDon.ofDichVu(moi));
    }

    public void doiSoLuong(HoaDon hd, ChiTietHoaDon ct, int soLuong) {
        kiemTraSua(hd);
        if (ct.getSanPham() == null) throw new BusinessException("Dịch vụ luôn có số lượng 1");
        
        SanPhamPhuKien sp = sanPhamDAO.timTheoMa(ct.getSanPham().getMaSP());
        if (soLuong <= 0) throw new BusinessException("Số lượng phải lớn hơn 0");
        if (sp == null || soLuong > sp.getSoLuongTon()) {
            throw new BusinessException("Vượt quá tồn kho (còn " + (sp == null ? 0 : sp.getSoLuongTon()) + ")");
        }
        
        ct.setSoLuong(soLuong);
    }

    public void xoaDong(HoaDon hd, ChiTietHoaDon ct) {
        kiemTraSua(hd);
        hd.xoaChiTiet(ct);
    }

    public void datKhachHang(HoaDon hd, KhachHang kh) {
        kiemTraSua(hd);
        hd.setKhachHang(kh);
    }

    // ---------------------------------------------------------------- khuyến mãi
    public KhuyenMai apDungKhuyenMai(HoaDon hd, String maHoacTen) {
        kiemTraSua(hd);

        if (maHoacTen == null || maHoacTen.isBlank()) {
            throw new BusinessException("Vui lòng nhập mã khuyến mãi");
        }

        KhuyenMai km = khuyenMaiDAO.timTheoMaHoacTen(maHoacTen.trim());

        if (km == null) {
            throw new BusinessException("Mã khuyến mãi không tồn tại");
        }

        LocalDate hom = LocalDate.now();

        if (!"HOAT_DONG".equals(km.getTrangThai())
                || hom.isBefore(km.getNgayBatDau())
                || hom.isAfter(km.getNgayKetThuc())) {
            throw new BusinessException("Khuyến mãi đã hết hạn hoặc chưa có hiệu lực");
        }
        if (!km.apDungDuoc(hd)) {
            throw new BusinessException(thongBaoKhongDuDieuKien(km));
        }

        hd.setKhuyenMai(km);
        return km;
    }

    public void boKhuyenMai(HoaDon hd) {
        kiemTraSua(hd);
        hd.setKhuyenMai(null);
    }

    public List<KhuyenMai> khuyenMaiConHieuLuc() {
        return khuyenMaiDAO.timConHieuLuc();
    }

    public KhuyenMai apDungKhuyenMaiTotNhat(HoaDon hd) {
        kiemTraSua(hd);
        return chonKhuyenMaiTotNhat(hd, khuyenMaiDAO.timConHieuLuc());
    }

    public KhuyenMai chonKhuyenMaiTotNhat(HoaDon hd, List<KhuyenMai> danhSach) {
        if (hd == null || hd.getTrangThai() != TrangThaiHoaDon.CHO_THANH_TOAN) {
            return null;
        }
        if (danhSach == null || danhSach.isEmpty()) {
            hd.setKhuyenMai(null);
            return null;
        }
        KhuyenMai best = null;
        double maxGiam = -1;
        for (KhuyenMai km : danhSach) {
            if (km == null || !km.apDungDuoc(hd)) continue;
            double giam = km.tinhTienGiam(hd);
            if (giam > maxGiam) {
                maxGiam = giam;
                best = km;
            }
        }
        hd.setKhuyenMai(best);
        return best;
    }

    private static String thongBaoKhongDuDieuKien(KhuyenMai km) {
        return switch (km.getLoaiDieuKien()) {
            case DON_HANG_TREN_500K ->
                "Hóa đơn phải trên 500.000đ mới áp dụng được khuyến mãi này";
            case SAN_PHAM_TON_KHO_TREN_300 ->
                "Hóa đơn cần có ít nhất một sản phẩm đang kinh doanh có tồn kho hiện tại trên 300";
            case SAN_PHAM_IT_BAN_30_NGAY ->
                "Khuyến mãi sản phẩm ít bán cũ cần được cập nhật";
            case MAC_DINH -> "Hóa đơn chưa đủ điều kiện áp dụng khuyến mãi";
        };
    }


    // ---------------------------------------------------------------- lưu nháp & thanh toán (UC006)
    public void luuNhap(HoaDon hd) {
        kiemTraSua(hd);
        if (hd.getChiTiet().isEmpty()) throw new BusinessException("Hóa đơn chưa có sản phẩm/dịch vụ nào");
        hoaDonDAO.luu(hd);
    }

    /**
     * Xác nhận thanh toán. Tiền mặt: tiền khách đưa phải đủ; chuyển khoản/thẻ: không cần nhập tiền khách đưa.
     * Kết quả (DAO, một transaction): hóa đơn DA_THANH_TOAN + trừ tồn kho + đóng các phiếu dịch vụ.
     */
    public HoaDon thanhToan(HoaDon hd, PhuongThucThanhToan phuongThuc, Double tienKhachDua) {
        kiemTraSua(hd);
        if (hd.getChiTiet().isEmpty()) throw new BusinessException("Hóa đơn chưa có sản phẩm/dịch vụ nào");
        if (phuongThuc == null) throw new BusinessException("Vui lòng chọn phương thức thanh toán");
        
        double tong = hd.tinhTamTinh() - hd.tinhTienGiam();
        if (phuongThuc == PhuongThucThanhToan.TIEN_MAT) {
            if (tienKhachDua == null || tienKhachDua < tong) {
                throw new BusinessException("Tiền khách đưa (" + Tien.dinhDang(tienKhachDua == null ? 0 : tienKhachDua)
                        + ") chưa đủ " + Tien.dinhDang(tong));
            }
            hd.setTienKhachDua(tienKhachDua);
        } else {
            hd.setTienKhachDua(null);
        }
        
        hd.setPhuongThucTT(phuongThuc);
        hd.setTrangThai(TrangThaiHoaDon.DA_THANH_TOAN);
        
        try {
            hoaDonDAO.thanhToan(hd);
        } catch (RuntimeException e) {
            hd.setTrangThai(TrangThaiHoaDon.CHO_THANH_TOAN); // trả về trạng thái cũ để người dùng thử lại
            throw e;
        }
        return hd;
    }

    public void huyHoaDon(HoaDon hd, String lyDo) {
        PhienLamViec.yeuCauVaiTro(VaiTro.BAN_HANG);
        if (lyDo == null || lyDo.isBlank()) throw new BusinessException("Vui lòng nhập lý do hủy");
        
        hoaDonDAO.huy(hd.getMaHD(), lyDo.trim());
        hd.setLyDoHuy(lyDo.trim());
        hd.setTrangThai(TrangThaiHoaDon.DA_HUY);
    }

    /** Nội dung bill chuẩn khổ 80mm (42 ký tự/dòng, dùng cho xem trước/xuất text). */
    public String taoBill(HoaDon hd) {
        StringBuilder sb = new StringBuilder();
        sb.append("           PIOX PET SHOP & CARE           \n");
        sb.append(" Địa chỉ: 862 Lê Đức Thọ, P. An Hội Đông, \n");
        sb.append("          Thành Phố Hồ Chí Minh           \n");
        sb.append("             HÓA ĐƠN BÁN HÀNG             \n");
        sb.append("------------------------------------------\n");
        sb.append("Mã HĐ          : ").append(hd.getMaHD()).append('\n');
        sb.append("Ngày giờ       : ").append(hd.getNgayLap().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append('\n');
        sb.append("Ngày thanh toán: ").append(java.time.LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append('\n');

        if (hd.getNhanVien() != null) sb.append("Thu ngân       : ").append(hd.getNhanVien().getHoTen()).append('\n');
        sb.append("Khách hàng     : ").append(hd.getKhachHang() != null ? hd.getKhachHang().getHoTen() : "Khách lẻ").append('\n');
        if (hd.getPhuongThucTT() != null) sb.append("Thanh toán     : ").append(hd.getPhuongThucTT()).append('\n');

        sb.append("==========================================\n");
        for (int i = 0; i < hd.getChiTiet().size(); i++) {
            ChiTietHoaDon ct = hd.getChiTiet().get(i);
            sb.append(i + 1).append(". ").append(cat(ct.getTen(), 39)).append('\n');
            String slGia = "   " + ct.getSoLuong() + " x " + Tien.dinhDang(ct.getDonGia());
            sb.append(String.format("%-28s %13s%n", cat(slGia, 28), Tien.dinhDang(ct.tinhThanhTien())));
        }

        sb.append("------------------------------------------\n");
        sb.append(String.format("%-28s %13s%n", "Tạm tính:", Tien.dinhDang(hd.tinhTamTinh())));

        if (hd.getKhuyenMai() != null && hd.tinhTienGiam() > 0) {
            String maKm = hd.getKhuyenMai().getMaKM() != null ? hd.getKhuyenMai().getMaKM() : "KM";
            sb.append(String.format("%-28s %13s%n", "Giảm giá (" + maKm + "):", "-" + Tien.dinhDang(hd.tinhTienGiam())));
        }

        sb.append("==========================================\n");
        sb.append(String.format("%-28s %13s%n", "TỔNG CỘNG:", Tien.dinhDang(hd.tinhTongTien())));

        if (hd.getTienKhachDua() != null) {
            sb.append(String.format("%-28s %13s%n", "Tiền khách đưa:", Tien.dinhDang(hd.getTienKhachDua())));
            sb.append(String.format("%-28s %13s%n", "Tiền thừa:", Tien.dinhDang(hd.tinhTienThua())));
        }

        sb.append("------------------------------------------\n");
        sb.append("      Cảm ơn quý khách & hẹn gặp lại!     \n");
        return sb.toString();
    }

    private static String cat(String s, int n) {
        return s.length() <= n ? s : s.substring(0, n - 1) + "…";
    }

    private void kiemTraSua(HoaDon hd) {
        PhienLamViec.yeuCauVaiTro(VaiTro.BAN_HANG);
        if (hd == null) throw new BusinessException("Chưa có hóa đơn");
        if (hd.getTrangThai() != TrangThaiHoaDon.CHO_THANH_TOAN) throw new BusinessException("Hóa đơn đã đóng, không thể chỉnh sửa");
    }

    // ---------------------------------------------------------------- SePay Payment Gateway (Chuyển khoản tự động)

    public SePayGateway.PhienChuyenKhoan taoPhienChuyenKhoan(HoaDon hd) {
        kiemTraSua(hd);
        if (hd.getChiTiet().isEmpty()) {
            throw new BusinessException("Hóa đơn chưa có sản phẩm/dịch vụ nào");
        }
        long soTien = Math.round(hd.tinhTongTien());
        if (soTien <= 0) {
            throw new BusinessException("Số tiền thanh toán phải lớn hơn 0");
        }
        String maDonSePay = hd.getMaHD() + "T" + (System.currentTimeMillis() / 1000L);
        String moTa = "Thanh toan hoa don " + hd.getMaHD();
        return SePayGateway.khoiTaoPhien(maDonSePay, soTien, moTa);
    }

    public static final class SePayGateway {

        public static final String MERCHANT_ID = "SP-LIVE-TN8B2B67";
        public static final String MERCHANT_NAME = "Trần Ngọc Tân";
        private static final String SECRET_KEY = "spsk_live_ECPGgDcpKL6htwnKDXFkFDqKLZGd4U8i";

        private static final String CHECKOUT_URL = "https://pay.sepay.vn/v1/checkout/init";
        private static final String ORDER_DETAIL_URL = "https://pgapi.sepay.vn/v1/order/detail/";
        private static final String ORDER_CANCEL_URL = "https://pgapi.sepay.vn/v1/order/cancel";

        private static final String[] SIGN_FIELDS_ORDER = {
                "order_amount", "merchant", "currency", "operation",
                "order_description", "order_invoice_number", "customer_id",
                "payment_method", "success_url", "error_url", "cancel_url"
        };

        private static final Pattern ORDER_STATUS_PATTERN =
                Pattern.compile("\"order_status\"\\s*:\\s*\"([^\"]+)\"");
        private static final Pattern TX_STATUS_PATTERN =
                Pattern.compile("\"transaction_status\"\\s*:\\s*\"([^\"]+)\"");
        private static final Pattern QR_IMG_CLASS_PATTERN =
                Pattern.compile("<img[^>]*src=\"([^\"]+)\"[^>]*class=\"[^\"]*qrcode[^\"]*\"", Pattern.CASE_INSENSITIVE);
        private static final Pattern QR_DIRECT_URL_PATTERN =
                Pattern.compile("(https?://(?:vietqr\\.app|qr\\.sepay\\.vn)/img\\?[^\"'\\s<>]+)", Pattern.CASE_INSENSITIVE);
        private static final Pattern ACCOUNT_NUMBER_PATTERN =
                Pattern.compile("<span[^>]*class=\"[^\"]*account-number[^\"]*\"[^>]*>\\s*([^<]+?)\\s*</span>", Pattern.CASE_INSENSITIVE);
        private static final Pattern REMARK_PATTERN =
                Pattern.compile("<span[^>]*class=\"[^\"]*remark[^\"]*\"[^>]*>\\s*([^<]+?)\\s*</span>", Pattern.CASE_INSENSITIVE);
        private static final Pattern ORDER_ID_JS_PATTERN =
                Pattern.compile("const\\s+ORDER_ID\\s*=\\s*`([^`]+)`");
        private static final Pattern BANK_NAME_PATTERN =
                Pattern.compile("<span>\\s*(Ngân hàng[^<]+?)\\s*</span>", Pattern.CASE_INSENSITIVE);

        private SePayGateway() {
        }

        public enum TrangThai {
            CHO_THANH_TOAN,
            DA_THANH_TOAN,
            DA_HUY,
            LOI
        }

        public static final class KetQuaKiemTra {
            public final TrangThai trangThai;
            public final String rawStatus;
            public final String thongDiep;

            public KetQuaKiemTra(TrangThai trangThai, String rawStatus, String thongDiep) {
                this.trangThai = trangThai;
                this.rawStatus = rawStatus;
                this.thongDiep = thongDiep;
            }
        }

        public static String taoChuKy(Map<String, String> fields) {
            return taoChuKy(fields, SECRET_KEY);
        }

        public static String taoChuKy(Map<String, String> fields, String secretKey) {
            List<String> parts = new ArrayList<>();
            for (String key : SIGN_FIELDS_ORDER) {
                String value = fields.get(key);
                if (value == null || value.isEmpty() || "0".equals(value)) {
                    continue;
                }
                parts.add(key + "=" + value);
            }
            String signedString = String.join(",", parts);
            try {
                Mac mac = Mac.getInstance("HmacSHA256");
                mac.init(new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
                byte[] raw = mac.doFinal(signedString.getBytes(StandardCharsets.UTF_8));
                return Base64.getEncoder().encodeToString(raw);
            } catch (Exception e) {
                throw new BusinessException("Không tạo được chữ ký SePay: " + e.getMessage(), e);
            }
        }

        private static String basicAuthHeader() {
            String raw = MERCHANT_ID + ":" + SECRET_KEY;
            return "Basic " + Base64.getEncoder().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
        }

        public static PhienChuyenKhoan khoiTaoPhien(
                String orderInvoiceNumber,
                long amountVnd,
                String description) {
            // Quan trọng: thứ tự trường gửi POST phải khớp chính xác SIGN_FIELDS_ORDER
            Map<String, String> fields = new LinkedHashMap<>();
            fields.put("order_amount", String.valueOf(amountVnd));
            fields.put("merchant", MERCHANT_ID);
            fields.put("currency", "VND");
            fields.put("operation", "PURCHASE");
            fields.put("order_description", description);
            fields.put("order_invoice_number", orderInvoiceNumber);
            fields.put("payment_method", "BANK_TRANSFER");
            fields.put("signature", taoChuKy(fields));

            StringBuilder formBody = new StringBuilder();
            for (Map.Entry<String, String> e : fields.entrySet()) {
                if (formBody.length() > 0) formBody.append('&');
                formBody.append(URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8))
                        .append('=')
                        .append(URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8));
            }

            try {
                String currentUrl = CHECKOUT_URL;
                List<String> cookies = new ArrayList<>();
                HttpURLConnection conn = (HttpURLConnection) URI.create(currentUrl).toURL().openConnection();
                conn.setInstanceFollowRedirects(false);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
                conn.setRequestProperty("User-Agent", "Mozilla/5.0");
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(formBody.toString().getBytes(StandardCharsets.UTF_8));
                }

                int code = conn.getResponseCode();
                collectCookies(conn, cookies);
                String location = conn.getHeaderField("Location");
                String html = readStream(conn, code);
                conn.disconnect();

                int hops = 0;
                while ((code == 301 || code == 302 || code == 303 || code == 307 || code == 308)
                        && location != null && hops < 5) {
                    hops++;
                    currentUrl = URI.create(currentUrl).resolve(location).toString();
                    conn = (HttpURLConnection) URI.create(currentUrl).toURL().openConnection();
                    conn.setInstanceFollowRedirects(false);
                    conn.setConnectTimeout(10000);
                    conn.setReadTimeout(10000);
                    conn.setRequestMethod("GET");
                    conn.setRequestProperty("User-Agent", "Mozilla/5.0");
                    if (!cookies.isEmpty()) {
                        conn.setRequestProperty("Cookie", String.join("; ", cookies));
                    }
                    code = conn.getResponseCode();
                    collectCookies(conn, cookies);
                    location = conn.getHeaderField("Location");
                    html = readStream(conn, code);
                    conn.disconnect();
                }

                String qrUrl = extractRegex(QR_IMG_CLASS_PATTERN, html);
                if (qrUrl == null) {
                    qrUrl = extractRegex(QR_DIRECT_URL_PATTERN, html);
                }
                if (qrUrl != null) {
                    qrUrl = unescapeHtml(qrUrl).trim();
                }

                if (qrUrl == null || qrUrl.isBlank()) {
                    throw new BusinessException(
                            "Không lấy được mã QR từ SePay (HTTP " + code + "). Vui lòng kiểm tra kết nối mạng hoặc tài khoản SePay.");
                }

                String accountNumber = extractRegex(ACCOUNT_NUMBER_PATTERN, html);
                String transferContent = extractRegex(REMARK_PATTERN, html);
                if (transferContent == null || transferContent.isBlank()) {
                    transferContent = extractRegex(ORDER_ID_JS_PATTERN, html);
                }
                String bankName = extractRegex(BANK_NAME_PATTERN, html);

                BufferedImage qrImage = taiAnhQr(qrUrl);

                return new PhienChuyenKhoan(
                        orderInvoiceNumber,
                        amountVnd,
                        currentUrl,
                        qrUrl,
                        qrImage,
                        bankName == null ? "Ngân hàng liên kết SePay" : bankName.trim(),
                        accountNumber == null ? "-" : accountNumber.trim(),
                        transferContent == null ? orderInvoiceNumber : transferContent.trim()
                );
            } catch (BusinessException e) {
                throw e;
            } catch (Exception e) {
                throw new BusinessException("Không thể khởi tạo mã QR SePay: " + e.getMessage(), e);
            }
        }

        private static BufferedImage taiAnhQr(String qrUrl) throws IOException {
            HttpURLConnection conn = (HttpURLConnection) URI.create(qrUrl).toURL().openConnection();
            conn.setInstanceFollowRedirects(true);
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            try {
                int code = conn.getResponseCode();
                if (code < 200 || code >= 300) {
                    throw new IOException("Tải ảnh QR thất bại (HTTP " + code + ")");
                }
                try (InputStream is = conn.getInputStream()) {
                    BufferedImage img = ImageIO.read(is);
                    if (img == null) {
                        throw new IOException("Dữ liệu ảnh QR không hợp lệ");
                    }
                    return img;
                }
            } finally {
                conn.disconnect();
            }
        }

        private static void collectCookies(HttpURLConnection conn, List<String> cookies) {
            List<String> setCookies = conn.getHeaderFields().get("Set-Cookie");
            if (setCookies == null) return;
            for (String sc : setCookies) {
                if (sc == null || sc.isBlank()) continue;
                int semi = sc.indexOf(';');
                String pair = semi >= 0 ? sc.substring(0, semi).trim() : sc.trim();
                if (!pair.isEmpty()) {
                    cookies.add(pair);
                }
            }
        }

        private static String readStream(HttpURLConnection conn, int code) throws IOException {
            InputStream is = (code >= 200 && code < 400) ? conn.getInputStream() : conn.getErrorStream();
            return is == null ? "" : new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }

        public static KetQuaKiemTra kiemTraTrangThaiDon(String orderInvoiceNumber) {
            HttpURLConnection conn = null;
            try {
                String encoded = URLEncoder.encode(orderInvoiceNumber, StandardCharsets.UTF_8);
                conn = (HttpURLConnection) URI.create(ORDER_DETAIL_URL + encoded).toURL().openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(8000);
                conn.setRequestProperty("Authorization", basicAuthHeader());
                conn.setRequestProperty("Accept", "application/json");

                int code = conn.getResponseCode();
                InputStream is = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();
                String body = is == null ? "" : new String(is.readAllBytes(), StandardCharsets.UTF_8);

                if (code == 404) {
                    return new KetQuaKiemTra(
                            TrangThai.CHO_THANH_TOAN,
                            "PENDING",
                            "Đang chờ khách hàng quét mã QR chuyển khoản...");
                }
                if (code < 200 || code >= 300) {
                    return new KetQuaKiemTra(
                            TrangThai.LOI,
                            "HTTP_" + code,
                            "SePay phản hồi HTTP " + code);
                }

                String orderStatus = extractRegex(ORDER_STATUS_PATTERN, body);
                String txStatus = extractRegex(TX_STATUS_PATTERN, body);

                if ("CAPTURED".equalsIgnoreCase(orderStatus)
                        || "PAID".equalsIgnoreCase(orderStatus)
                        || "APPROVED".equalsIgnoreCase(txStatus)) {
                    return new KetQuaKiemTra(
                            TrangThai.DA_THANH_TOAN,
                            orderStatus != null ? orderStatus : txStatus,
                            "Đã nhận thanh toán chuyển khoản thành công từ SePay!");
                }

                if ("CANCELLED".equalsIgnoreCase(orderStatus)
                        || "CANCELED".equalsIgnoreCase(orderStatus)
                        || "VOIDED".equalsIgnoreCase(orderStatus)
                        || "FAILED".equalsIgnoreCase(orderStatus)) {
                    return new KetQuaKiemTra(
                            TrangThai.DA_HUY,
                            orderStatus,
                            "Giao dịch chuyển khoản đã bị hủy hoặc hết hạn (" + orderStatus + ").");
                }

                return new KetQuaKiemTra(
                        TrangThai.CHO_THANH_TOAN,
                        orderStatus == null ? "PENDING" : orderStatus,
                        "Đang chờ khách hàng quét mã QR chuyển khoản...");
            } catch (Exception e) {
                return new KetQuaKiemTra(TrangThai.LOI, "ERROR", "Lỗi kết nối SePay: " + e.getMessage());
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        }

        public static void huyDonHang(String orderInvoiceNumber) {
            if (orderInvoiceNumber == null || orderInvoiceNumber.isBlank()) return;
            HttpURLConnection conn = null;
            try {
                String json = "{\"order_invoice_number\":\"" + escapeJson(orderInvoiceNumber) + "\"}";
                conn = (HttpURLConnection) URI.create(ORDER_CANCEL_URL).toURL().openConnection();
                conn.setRequestMethod("POST");
                conn.setConnectTimeout(6000);
                conn.setReadTimeout(6000);
                conn.setDoOutput(true);
                conn.setRequestProperty("Authorization", basicAuthHeader());
                conn.setRequestProperty("Content-Type", "application/json");
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(json.getBytes(StandardCharsets.UTF_8));
                }
                conn.getResponseCode();
            } catch (Exception ignored) {
                // Bỏ qua lỗi khi hủy đơn
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        }

        private static String extractRegex(Pattern p, String text) {
            Matcher m = p.matcher(text);
            return m.find() ? m.group(1) : null;
        }

        private static String unescapeHtml(String s) {
            return s.replace("&amp;", "&")
                    .replace("&#x3A;", ":")
                    .replace("&#x2F;", "/")
                    .replace("&#x3F;", "?")
                    .replace("&#x3D;", "=");
        }

        private static String escapeJson(String s) {
            return s.replace("\\", "\\\\").replace("\"", "\\\"");
        }

        public static final class PhienChuyenKhoan {
            public final String orderInvoiceNumber;
            public final long amountVnd;
            public final String checkoutUrl;
            public final String qrImageUrl;
            public final BufferedImage qrImage;
            public final String bankName;
            public final String accountNumber;
            public final String transferContent;

            PhienChuyenKhoan(String orderInvoiceNumber, long amountVnd, String checkoutUrl,
                             String qrImageUrl, BufferedImage qrImage,
                             String bankName, String accountNumber, String transferContent) {
                this.orderInvoiceNumber = orderInvoiceNumber;
                this.amountVnd = amountVnd;
                this.checkoutUrl = checkoutUrl;
                this.qrImageUrl = qrImageUrl;
                this.qrImage = qrImage;
                this.bankName = bankName;
                this.accountNumber = accountNumber;
                this.transferContent = transferContent;
            }

            public void moTrangThanhToan() {
                if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                    throw new BusinessException("Không thể mở trình duyệt. Đường dẫn: " + checkoutUrl);
                }
                try {
                    Desktop.getDesktop().browse(URI.create(checkoutUrl));
                } catch (IOException e) {
                    throw new BusinessException("Không mở được trang SePay: " + e.getMessage(), e);
                }
            }

            public KetQuaKiemTra kiemTraTrangThai() {
                return SePayGateway.kiemTraTrangThaiDon(orderInvoiceNumber);
            }

            public void huyDonTrenSePay() {
                SePayGateway.huyDonHang(orderInvoiceNumber);
            }
        }
    }
}