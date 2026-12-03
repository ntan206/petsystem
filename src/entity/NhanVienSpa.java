package entity;

import util.Validator;

public class NhanVienSpa extends NhanVien {

    private String chuyenMon;

    public NhanVienSpa() {
    }

    public NhanVienSpa(String maNV) {
        super(maNV);
    }

    @Override
    public String getLoaiNhanVien() {
        return "SPA";
    }

    public String getChuyenMon() { return chuyenMon; }
    public void setChuyenMon(String chuyenMon) { this.chuyenMon = Validator.required(chuyenMon, "Chuyên môn"); }
}
