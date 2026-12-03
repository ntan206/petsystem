package entity;

import util.Validator;
import enums.*;
import java.util.Objects;

public class SanPhamPhuKien {

    private String maSP;
    private DanhMuc danhMuc;
    private String tenSP;
    private String maVach;
    private double giaVon;
    private double giaBan;
    private int soLuongTon;
    private int nguongToiThieu;
    private String moTa;
    private TrangThaiSanPham trangThai;

    public SanPhamPhuKien() {
    }

    public SanPhamPhuKien(String maSP) {
        this.maSP = maSP;
    }

    public String getMaSP() { return maSP; }
    public void setMaSP(String maSP) { this.maSP = maSP; }

    public DanhMuc getDanhMuc() { return danhMuc; }
    public void setDanhMuc(DanhMuc danhMuc) { this.danhMuc = danhMuc; }

    public String getTenSP() { return tenSP; }
    public void setTenSP(String tenSP) { this.tenSP = Validator.required(tenSP, "Tên sản phẩm"); }

    public String getMaVach() { return maVach; }
    public void setMaVach(String maVach) { this.maVach = maVach; }

    public double getGiaVon() { return giaVon; }
    public void setGiaVon(double giaVon) {
        Validator.nonNegative(giaVon, "Giá vốn");
        this.giaVon = giaVon;
    }

    public double getGiaBan() { return giaBan; }
    public void setGiaBan(double giaBan) {
        Validator.nonNegative(giaBan, "Giá bán");
        this.giaBan = giaBan;
    }

    public int getSoLuongTon() { return soLuongTon; }
    public void setSoLuongTon(int soLuongTon) {
        Validator.nonNegative(soLuongTon, "Số lượng tồn");
        this.soLuongTon = soLuongTon;
    }

    public int getNguongToiThieu() { return nguongToiThieu; }
    public void setNguongToiThieu(int nguongToiThieu) {
        Validator.nonNegative(nguongToiThieu, "Ngưỡng tối thiểu");
        this.nguongToiThieu = nguongToiThieu;
    }

    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    public TrangThaiSanPham getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThaiSanPham trangThai) { this.trangThai = trangThai; }

    /** Dẫn xuất: sắp hết hàng khi tồn <= ngưỡng. */
    public boolean isSapHetHang() { return soLuongTon <= nguongToiThieu; }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof SanPhamPhuKien s && Objects.equals(maSP, s.maSP));
    }

    @Override
    public int hashCode() { return Objects.hash(maSP); }

    @Override
    public String toString() { return tenSP; }
}
