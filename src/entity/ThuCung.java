package entity;

import util.Validator;
import java.util.Objects;


public class ThuCung {

    private String maTC;
    private KhachHang khachHang;
    private String ten;
    private String loai;
    private String giong;
    private int tuoi;
    private String gioiTinh;
    private Double canNang;
    private String tinhTrang;
    private String luuYDacBiet;
    private String trangThai;

    public ThuCung() {
    }

    public ThuCung(String maTC) {
        this.maTC = maTC;
    }

    public String getMaTC() { return maTC; }
    public void setMaTC(String maTC) { this.maTC = maTC; }

    public KhachHang getKhachHang() { return khachHang; }
    public void setKhachHang(KhachHang khachHang) { this.khachHang = khachHang; }

    public String getTen() { return ten; }
    public void setTen(String ten) { this.ten = Validator.required(ten, "Tên thú cưng"); }

    public String getLoai() { return loai; }
    public void setLoai(String loai) { this.loai = loai; }

    public String getGiong() { return giong; }
    public void setGiong(String giong) { this.giong = giong; }

    public int getTuoi() { return tuoi; }
    public void setTuoi(int tuoi) {
        Validator.nonNegative(tuoi, "Tuổi");
        this.tuoi = tuoi;
    }

    public String getGioiTinh() { return gioiTinh; }
    public void setGioiTinh(String gioiTinh) { this.gioiTinh = gioiTinh; }

    public Double getCanNang() { return canNang; }
    public void setCanNang(Double canNang) { this.canNang = canNang; }

    public String getTinhTrang() { return tinhTrang; }
    public void setTinhTrang(String tinhTrang) { this.tinhTrang = tinhTrang; }

    public String getLuuYDacBiet() { return luuYDacBiet; }
    public void setLuuYDacBiet(String luuYDacBiet) { this.luuYDacBiet = luuYDacBiet; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof ThuCung t && Objects.equals(maTC, t.maTC));
    }

    @Override
    public int hashCode() { return Objects.hash(maTC); }

    @Override
    public String toString() { return ten; }
}
