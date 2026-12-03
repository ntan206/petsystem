package entity;

import util.Validator;
import enums.*;
import java.util.Objects;

public class DichVu {

    private String maDV;
    private DanhMuc danhMuc;
    private String tenDV;
    private double giaDV;
    private Integer thoiLuong;
    private String loaiThuCung;
    private String moTa;
    private TrangThaiDichVu trangThai;

    public DichVu() {
    }

    public DichVu(String maDV) {
        this.maDV = maDV;
    }

    public String getMaDV() { return maDV; }
    public void setMaDV(String maDV) { this.maDV = maDV; }

    public DanhMuc getDanhMuc() { return danhMuc; }
    public void setDanhMuc(DanhMuc danhMuc) { this.danhMuc = danhMuc; }

    public String getTenDV() { return tenDV; }
    public void setTenDV(String tenDV) { this.tenDV = Validator.required(tenDV, "Tên dịch vụ"); }

    public double getGiaDV() { return giaDV; }
    public void setGiaDV(double giaDV) {
        Validator.nonNegative(giaDV, "Giá dịch vụ");
        this.giaDV = giaDV;
    }

    public Integer getThoiLuong() { return thoiLuong; }
    public void setThoiLuong(Integer thoiLuong) { this.thoiLuong = thoiLuong; }

    public String getLoaiThuCung() { return loaiThuCung; }
    public void setLoaiThuCung(String loaiThuCung) { this.loaiThuCung = loaiThuCung; }

    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    public TrangThaiDichVu getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThaiDichVu trangThai) { this.trangThai = trangThai; }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof DichVu d && Objects.equals(maDV, d.maDV));
    }

    @Override
    public int hashCode() { return Objects.hash(maDV); }

    @Override
    public String toString() { return tenDV; }
}
