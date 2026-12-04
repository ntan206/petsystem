package business;

import dao.*;
import entity.*;
import enums.*;
import util.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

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

    public List<ThuCungDichVu> dichVuChoThanhToan(KhachHang kh) {
        return kh == null ? List.of() : phieuDAO.timChuaLapHoaDon(kh.getMaKH());
    }

    public List<SanPhamPhuKien> timSanPham(String tuKhoa) {
        return sanPhamDAO.tim(tuKhoa, TrangThaiSanPham.HOAT_DONG, null);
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
        if (maHoacTen == null || maHoacTen.isBlank()) throw new BusinessException("Vui lòng nhập mã khuyến mãi");
        
        KhuyenMai km = khuyenMaiDAO.timTheoMaHoacTen(maHoacTen.trim());
        if (km == null) throw new BusinessException("Mã khuyến mãi không tồn tại");
        
        LocalDate hom = LocalDate.now();
        if (!"HOAT_DONG".equals(km.getTrangThai()) || hom.isBefore(km.getNgayBatDau()) || hom.isAfter(km.getNgayKetThuc())) {
            throw new BusinessException("Khuyến mãi đã hết hạn hoặc chưa có hiệu lực");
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

    /** Nội dung bill (in/xem trước). Mọi con số đều tính từ chi tiết hóa đơn. */
    public String taoBill(HoaDon hd) {
        StringBuilder sb = new StringBuilder();
        sb.append("        PIOX PET SHOP & CARE\n");
        sb.append("Hóa đơn: ").append(hd.getMaHD()).append('\n');
        sb.append("Ngày: ").append(hd.getNgayLap().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append('\n');
        
        if (hd.getNhanVien() != null) sb.append("Thu ngân: ").append(hd.getNhanVien().getHoTen()).append('\n');
        if (hd.getKhachHang() != null) sb.append("Khách hàng: ").append(hd.getKhachHang().getHoTen()).append('\n');
        
        sb.append("--------------------------------------\n");
        for (ChiTietHoaDon ct : hd.getChiTiet()) {
            sb.append(String.format("%-22s x%-2d %10s%n", cat(ct.getTen(), 22), ct.getSoLuong(), Tien.dinhDang(ct.tinhThanhTien())));
        }
        
        sb.append("--------------------------------------\n");
        sb.append(String.format("%-27s %10s%n", "Tạm tính", Tien.dinhDang(hd.tinhTamTinh())));
        
        if (hd.getKhuyenMai() != null) {
            sb.append(String.format("%-27s %10s%n", "Khuyến mãi (" + hd.getKhuyenMai().getTenKM().split(" ")[0] + ")", "-" + Tien.dinhDang(hd.tinhTienGiam())));
        }
        
        sb.append(String.format("%-27s %10s%n", "TỔNG THANH TOÁN", Tien.dinhDang(hd.tinhTongTien())));
        
        if (hd.getPhuongThucTT() != null) sb.append("Thanh toán: ").append(hd.getPhuongThucTT()).append('\n');
        
        if (hd.getTienKhachDua() != null) {
            sb.append(String.format("%-27s %10s%n", "Tiền khách đưa", Tien.dinhDang(hd.getTienKhachDua())));
            sb.append(String.format("%-27s %10s%n", "Tiền thừa", Tien.dinhDang(hd.tinhTienThua())));
        }
        
        sb.append("\n      Cảm ơn quý khách!\n");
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
}