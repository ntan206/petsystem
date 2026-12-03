package entity;

import util.Validator;
import enums.*;
import java.time.LocalDate;
import java.util.Objects;


public class TaiKhoan {

    private String maTK;
    private String tenDangNhap;
    private String matKhau;
    private boolean trangThai = true;
    private VaiTro vaiTro;
    private LocalDate ngayTao = LocalDate.now();
    private NhanVien nhanVien;
    private ChuCuaHang chuCuaHang;

    public TaiKhoan() {
    }

    public TaiKhoan(String maTK) {
        this.maTK = maTK;
    }

    public String getMaTK() { return maTK; }
    public void setMaTK(String maTK) { this.maTK = maTK; }

    public String getTenDangNhap() { return tenDangNhap; }
    public void setTenDangNhap(String tenDangNhap) { this.tenDangNhap = Validator.required(tenDangNhap, "Tên đăng nhập"); }

    public String getMatKhau() { return matKhau; }
    public void setMatKhau(String matKhau) { this.matKhau = Validator.required(matKhau, "Mật khẩu"); }

    public boolean isTrangThai() { return trangThai; }
    public void setTrangThai(boolean trangThai) { this.trangThai = trangThai; }

    public VaiTro getVaiTro() { return vaiTro; }
    public void setVaiTro(VaiTro vaiTro) { this.vaiTro = vaiTro; }

    public LocalDate getNgayTao() { return ngayTao; }
    public void setNgayTao(LocalDate ngayTao) {
        Validator.notFuture(ngayTao, "Ngày tạo");
        this.ngayTao = ngayTao;
    }

    public NhanVien getNhanVien() { return nhanVien; }
    public void setNhanVien(NhanVien nhanVien) { this.nhanVien = nhanVien; }

    public ChuCuaHang getChuCuaHang() { return chuCuaHang; }
    public void setChuCuaHang(ChuCuaHang chuCuaHang) { this.chuCuaHang = chuCuaHang; }

    public boolean kiemTraMatKhau(String mk) { return matKhau != null && matKhau.equals(mk); }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof TaiKhoan t && Objects.equals(maTK, t.maTK));
    }

    @Override
    public int hashCode() { return Objects.hash(maTK); }

    @Override
    public String toString() { return tenDangNhap; }
}
