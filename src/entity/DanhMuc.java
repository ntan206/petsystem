package entity;

import util.Validator;
import java.util.Objects;

public class DanhMuc {

    private String maDM;
    private ChuCuaHang chuCuaHang;
    private String tenDM;
    private String loai;
    private String moTa;

    public DanhMuc() {
    }

    public DanhMuc(String maDM) {
        this.maDM = maDM;
    }

    public String getMaDM() { return maDM; }
    public void setMaDM(String maDM) { this.maDM = maDM; }

    public ChuCuaHang getChuCuaHang() { return chuCuaHang; }
    public void setChuCuaHang(ChuCuaHang chuCuaHang) { this.chuCuaHang = chuCuaHang; }

    public String getTenDM() { return tenDM; }
    public void setTenDM(String tenDM) { this.tenDM = Validator.required(tenDM, "Tên danh mục"); }

    public String getLoai() { return loai; }
    public void setLoai(String loai) { this.loai = Validator.required(loai, "Loại"); }

    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof DanhMuc d && Objects.equals(maDM, d.maDM));
    }

    @Override
    public int hashCode() { return Objects.hash(maDM); }

    @Override
    public String toString() { return tenDM; }
}
