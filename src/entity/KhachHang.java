package entity;

import util.Validator;
import java.time.LocalDate;

public class KhachHang {

    private String maKH;
    private String hoTen;
    private String soDienThoai;
    private String diaChi;
    private String ghiChu;
    private LocalDate ngayTao;

    public KhachHang() {
    }

    public String getMaKH() {
        return maKH;
    }

    public void setMaKH(String maKH) {
        this.maKH = maKH;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = Validator.required(hoTen, "Họ tên khách hàng");
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = Validator.phone(soDienThoai, "Số điện thoại");
    }

    public String getDiaChi() {
        return diaChi;
    }

    public void setDiaChi(String diaChi) {
        this.diaChi = diaChi;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public LocalDate getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(LocalDate ngayTao) {
        this.ngayTao = ngayTao;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof KhachHang)) return false;
        return maKH != null && maKH.equals(((KhachHang) o).maKH);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(maKH);
    }

    @Override
    public String toString() {
        return hoTen + " - " + soDienThoai;
    }
}
