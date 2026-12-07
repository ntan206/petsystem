package entity;

import util.Validator;
import enums.*;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.Objects;

public class KhuyenMai {

    private String maKM;
    private NhanVienBanHang nhanVienTao;
    private String tenKM;
    private String loai;
    private double giaTri;
    private String dieuKien;
    private LocalDate ngayBatDau;
    private LocalDate ngayKetThuc;
    private String trangThai;

    public KhuyenMai() {
    }

    public KhuyenMai(String maKM) {
        this.maKM = maKM;
    }

    public String getMaKM() { return maKM; }
    public void setMaKM(String maKM) { this.maKM = maKM; }

    public NhanVienBanHang getNhanVienTao() { return nhanVienTao; }
    public void setNhanVienTao(NhanVienBanHang nhanVienTao) { this.nhanVienTao = nhanVienTao; }

    public String getTenKM() { return tenKM; }
    public void setTenKM(String tenKM) { this.tenKM = Validator.required(tenKM, "Tên khuyến mãi"); }

    public String getLoai() { return loai; }
    public void setLoai(String loai) { this.loai = loai; }

    public static String taoMaLoai(double phanTram) {
        if (Math.abs(phanTram - Math.rint(phanTram)) < 1e-6) {
            return "PHAN_TRAM_" + (int) Math.rint(phanTram);
        }
        String num = String.valueOf(phanTram).replace('.', '_');
        String code = "PHAN_TRAM_" + num;
        return code.length() > 20 ? code.substring(0, 20) : code;
    }

    public double getGiaTri() { return giaTri; }
    public void setGiaTri(double giaTri) {
        Validator.positive(giaTri, "Giá trị");
        if (giaTri > 100) {
            throw new IllegalArgumentException("Phần trăm giảm không được vượt quá 100%");
        }
        this.giaTri = giaTri;
    }

    public String getDieuKien() { return dieuKien; }
    public void setDieuKien(String dieuKien) { this.dieuKien = dieuKien; }

    public LoaiDieuKienKhuyenMai getLoaiDieuKien() {
        if (dieuKien == null || dieuKien.isBlank()) {
            return LoaiDieuKienKhuyenMai.MAC_DINH;
        }
        String maLoai = dieuKien.split("\\|", 2)[0];
        try {
            return LoaiDieuKienKhuyenMai.valueOf(maLoai);
        } catch (IllegalArgumentException ex) {
            return LoaiDieuKienKhuyenMai.MAC_DINH;
        }
    }

    public void setLoaiDieuKien(LoaiDieuKienKhuyenMai loaiDieuKien, Set<String> maSanPham) {
        if (loaiDieuKien == null) {
            throw new IllegalArgumentException("Vui lòng chọn điều kiện khuyến mãi");
        }
        if (loaiDieuKien == LoaiDieuKienKhuyenMai.SAN_PHAM_TON_KHO_TREN_300) {
            this.dieuKien = loaiDieuKien.name();
        } else if (loaiDieuKien == LoaiDieuKienKhuyenMai.SAN_PHAM_IT_BAN_30_NGAY) {
            if (maSanPham == null || maSanPham.isEmpty()) {
                throw new IllegalArgumentException("Chưa có sản phẩm nào đủ điều kiện khuyến mãi");
            }
            this.dieuKien = loaiDieuKien.name() + "|"
                    + maSanPham.stream().sorted().collect(Collectors.joining(","));
        } else {
            this.dieuKien = loaiDieuKien.name();
        }
    }

    public Set<String> getMaSanPhamApDung() {
        if (!laDieuKienSanPham(getLoaiDieuKien())
                || dieuKien == null) {
            return Set.of();
        }
        String[] parts = dieuKien.split("\\|", 2);
        if (parts.length < 2 || parts[1].isBlank()) {
            return Set.of();
        }
        return Arrays.stream(parts[1].split(","))
                .map(String::trim)
                .filter(code -> !code.isEmpty())
                .collect(Collectors.toUnmodifiableSet());
    }

    public boolean apDungDuoc(HoaDon hoaDon) {
        if (hoaDon == null) {
            return false;
        }
        return switch (getLoaiDieuKien()) {
            case MAC_DINH -> hoaDon.tinhTamTinh() > 0;
            case DON_HANG_TREN_500K -> hoaDon.tinhTamTinh() > 500_000;
            case SAN_PHAM_TON_KHO_TREN_300 -> hoaDon.getChiTiet().stream()
                    .map(ChiTietHoaDon::getSanPham)
                    .filter(Objects::nonNull)
                    .anyMatch(sp -> sp.getTrangThai() == TrangThaiSanPham.HOAT_DONG
                            && sp.getSoLuongTon() > 300);
            case SAN_PHAM_IT_BAN_30_NGAY ->
                    hoaDon.getChiTiet().stream()
                    .anyMatch(ct -> ct.getSanPham() != null
                            && getMaSanPhamApDung().contains(ct.getSanPham().getMaSP()));
        };
    }

    public double tinhTienGiam(HoaDon hoaDon) {
        boolean daThanhToan = hoaDon != null
                && hoaDon.getTrangThai() == TrangThaiHoaDon.DA_THANH_TOAN;
        if (hoaDon == null || (!daThanhToan && !apDungDuoc(hoaDon))) {
            return 0;
        }
        double coSo = switch (getLoaiDieuKien()) {
            case MAC_DINH, DON_HANG_TREN_500K -> hoaDon.tinhTamTinh();
            case SAN_PHAM_TON_KHO_TREN_300, SAN_PHAM_IT_BAN_30_NGAY ->
                    hoaDon.getChiTiet().stream()
                    .filter(ct -> ct.getSanPham() != null)
                    .mapToDouble(ChiTietHoaDon::tinhThanhTien)
                    .sum();
        };
        return tinhTienGiam(coSo);
    }

    private static boolean laDieuKienSanPham(LoaiDieuKienKhuyenMai loaiDieuKien) {
        return loaiDieuKien == LoaiDieuKienKhuyenMai.SAN_PHAM_IT_BAN_30_NGAY;
    }

    public LocalDate getNgayBatDau() { return ngayBatDau; }
    public void setNgayBatDau(LocalDate ngayBatDau) { this.ngayBatDau = ngayBatDau; }

    public LocalDate getNgayKetThuc() { return ngayKetThuc; }
    public void setNgayKetThuc(LocalDate ngayKetThuc) { this.ngayKetThuc = ngayKetThuc; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    /** Dẫn xuất: số tiền được giảm trên tạm tính (giaTri hiện đang là %). */
    public double tinhTienGiam(double tamTinh) {
        return tamTinh * giaTri / 100.0;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof KhuyenMai k && Objects.equals(maKM, k.maKM));
    }

    @Override
    public int hashCode() { return Objects.hash(maKM); }

    @Override
    public String toString() {
        String pct = Math.abs(giaTri - Math.rint(giaTri)) < 1e-6
                ? String.valueOf((int) Math.rint(giaTri))
                : String.valueOf(giaTri);
        return tenKM + " (-" + pct + "%)";
    }
}
