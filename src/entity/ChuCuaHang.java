package entity;

import util.Validator;

public class ChuCuaHang {

    private String maChu;
    private String hoTen;
    private String soDienThoai;
    private String email;
    private String diaChi;
    private String thongTinCuaHang;

    public ChuCuaHang() {
    }

    public String getMaChu() {
        return maChu;
    }

    public void setMaChu(String maChu) {
        this.maChu = maChu;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = Validator.required(hoTen, "Họ tên");
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = Validator.phone(soDienThoai, "Số điện thoại");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = Validator.required(email, "Email");
    }

    public String getDiaChi() {
        return diaChi;
    }

    public void setDiaChi(String diaChi) {
        this.diaChi = Validator.required(diaChi, "Địa chỉ");
    }

    public String getThongTinCuaHang() {
        return thongTinCuaHang;
    }

    public void setThongTinCuaHang(String thongTinCuaHang) {
        this.thongTinCuaHang = Validator.required(thongTinCuaHang, "Thông tin cửa hàng");
    }

    @Override
    public String toString() {
        return hoTen;
    }
}
