package entity;

import util.Validator;
import enums.*;
import java.time.LocalDate;
import java.util.Objects;

public class KhuyenMai {

    private String maKM;
    private NhanVienBanHang nhanVienTao;
    private String tenKM;
    private LoaiKhuyenMai loai;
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

    public LoaiKhuyenMai getLoai() { return loai; }
    public void setLoai(LoaiKhuyenMai loai) { this.loai = loai; }

    public double getGiaTri() { return giaTri; }
    public void setGiaTri(double giaTri) {
        Validator.positive(giaTri, "Giá trị");
        this.giaTri = giaTri;
    }

    public String getDieuKien() { return dieuKien; }
    public void setDieuKien(String dieuKien) { this.dieuKien = dieuKien; }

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
    public String toString() { return tenKM + " (-" + (int) giaTri + "%)"; }
}
