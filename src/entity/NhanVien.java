package entity;

import util.Validator;
import java.time.LocalDate;
import java.util.Objects;


public abstract class NhanVien {

    private String maNV;
    private ChuCuaHang chuCuaHang;
    private String hoTen;
    private String gioiTinh;
    private LocalDate ngaySinh;
    private LocalDate ngayVaoLam;
    private String soDienThoai;
    private String email;
    private boolean trangThai = true;
    private String caLamViec;

    protected NhanVien() {
    }

    protected NhanVien(String maNV) {
        this.maNV = maNV;
    }

    /** Mỗi loại nhân viên tự cho biết vai trò của mình (đa hình). */
    public abstract String getLoaiNhanVien();

    public String getMaNV() { return maNV; }
    public void setMaNV(String maNV) { this.maNV = maNV; }

    public ChuCuaHang getChuCuaHang() { return chuCuaHang; }
    public void setChuCuaHang(ChuCuaHang chuCuaHang) { this.chuCuaHang = chuCuaHang; }

    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = Validator.required(hoTen, "Họ tên"); }

    public String getGioiTinh() { return gioiTinh; }
    public void setGioiTinh(String gioiTinh) { this.gioiTinh = Validator.required(gioiTinh, "Giới tính"); }

    public LocalDate getNgaySinh() { return ngaySinh; }
    public void setNgaySinh(LocalDate ngaySinh) {
        Validator.adult(ngaySinh);
        this.ngaySinh = ngaySinh;
    }

    public LocalDate getNgayVaoLam() { return ngayVaoLam; }
    public void setNgayVaoLam(LocalDate ngayVaoLam) {
        Validator.notFuture(ngayVaoLam, "Ngày vào làm");
        this.ngayVaoLam = ngayVaoLam;
    }

    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = Validator.phone(soDienThoai, "Số điện thoại"); }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public boolean isTrangThai() { return trangThai; }
    public void setTrangThai(boolean trangThai) { this.trangThai = trangThai; }

    public String getCaLamViec() { return caLamViec; }
    public void setCaLamViec(String caLamViec) { this.caLamViec = Validator.required(caLamViec, "Ca làm việc"); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return Objects.equals(maNV, ((NhanVien) o).maNV);
    }

    @Override
    public int hashCode() { return Objects.hash(maNV); }

    @Override
    public String toString() { return hoTen; }
}
