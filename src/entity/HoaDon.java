package entity;

import enums.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;


public class HoaDon {

    private String maHD;
    private LocalDateTime ngayLap = LocalDateTime.now();
    private NhanVienBanHang nhanVien;
    private KhachHang khachHang;
    private KhuyenMai khuyenMai;
    private PhuongThucThanhToan phuongThucTT;
    private Double tienKhachDua;
    private TrangThaiHoaDon trangThai;
    private String lyDoHuy;
    private final List<ChiTietHoaDon> chiTiet = new ArrayList<>();

    public HoaDon() {
    }

    public HoaDon(String maHD) {
        this.maHD = maHD;
    }

    public String getMaHD() { return maHD; }
    public void setMaHD(String maHD) { this.maHD = maHD; }

    public LocalDateTime getNgayLap() { return ngayLap; }
    public void setNgayLap(LocalDateTime ngayLap) { this.ngayLap = ngayLap; }

    public NhanVienBanHang getNhanVien() { return nhanVien; }
    public void setNhanVien(NhanVienBanHang nhanVien) { this.nhanVien = nhanVien; }

    public KhachHang getKhachHang() { return khachHang; }
    public void setKhachHang(KhachHang khachHang) { this.khachHang = khachHang; }

    public KhuyenMai getKhuyenMai() { return khuyenMai; }
    public void setKhuyenMai(KhuyenMai khuyenMai) { this.khuyenMai = khuyenMai; }

    public PhuongThucThanhToan getPhuongThucTT() { return phuongThucTT; }
    public void setPhuongThucTT(PhuongThucThanhToan phuongThucTT) { this.phuongThucTT = phuongThucTT; }

    public Double getTienKhachDua() { return tienKhachDua; }
    public void setTienKhachDua(Double tienKhachDua) { this.tienKhachDua = tienKhachDua; }

    public TrangThaiHoaDon getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThaiHoaDon trangThai) { this.trangThai = trangThai; }

    public String getLyDoHuy() { return lyDoHuy; }
    public void setLyDoHuy(String lyDoHuy) { this.lyDoHuy = lyDoHuy; }

    public boolean isDaHuy() { return lyDoHuy != null && !lyDoHuy.isBlank(); }

    public List<ChiTietHoaDon> getChiTiet() { return Collections.unmodifiableList(chiTiet); }

    public void themChiTiet(ChiTietHoaDon ct) {
        Objects.requireNonNull(ct, "Chi tiết hóa đơn không được rỗng");
        ct.setSoDong(chiTiet.size() + 1);
        chiTiet.add(ct);
    }

    public void xoaChiTiet(ChiTietHoaDon ct) {
        chiTiet.remove(ct);
        for (int i = 0; i < chiTiet.size(); i++) chiTiet.get(i).setSoDong(i + 1);
    }

    // ---- Thuộc tính dẫn xuất (không lưu) ----

    public double tinhTamTinh() {
        double t = 0;
        for (ChiTietHoaDon ct : chiTiet) t += ct.tinhThanhTien();
        return t;
    }

    public double tinhTienGiam() {
        return khuyenMai == null ? 0 : Math.min(khuyenMai.tinhTienGiam(tinhTamTinh()), tinhTamTinh());
    }

    public double tinhTongTien() {
        return tinhTamTinh() - tinhTienGiam();
    }

    public double tinhTienThua() {
        return tienKhachDua == null ? 0 : Math.max(0, tienKhachDua - tinhTongTien());
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof HoaDon h && Objects.equals(maHD, h.maHD));
    }

    @Override
    public int hashCode() { return Objects.hash(maHD); }

    @Override
    public String toString() { return maHD; }
}
