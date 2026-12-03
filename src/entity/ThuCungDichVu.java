package entity;

import util.Validator;
import enums.*;
import java.time.LocalDateTime;
import java.util.Objects;


public class ThuCungDichVu {

    private String maSuDungDV;
    private ThuCung thuCung;
    private DichVu dichVu;
    private NhanVienSpa nhanVienSpa;
    private LocalDateTime ngayThucHien;
    private TrangThaiPhieuDichVu trangThai;
    private String ghiChu;

    public ThuCungDichVu() {
    }

    public ThuCungDichVu(String maSuDungDV) {
        this.maSuDungDV = maSuDungDV;
    }

    public String getMaSuDungDV() { return maSuDungDV; }
    public void setMaSuDungDV(String maSuDungDV) { this.maSuDungDV = maSuDungDV; }

    public ThuCung getThuCung() { return thuCung; }
    public void setThuCung(ThuCung thuCung) { this.thuCung = thuCung; }

    public DichVu getDichVu() { return dichVu; }
    public void setDichVu(DichVu dichVu) { this.dichVu = dichVu; }

    public NhanVienSpa getNhanVienSpa() { return nhanVienSpa; }
    public void setNhanVienSpa(NhanVienSpa nhanVienSpa) { this.nhanVienSpa = nhanVienSpa; }

    public LocalDateTime getNgayThucHien() { return ngayThucHien; }
    public void setNgayThucHien(LocalDateTime ngayThucHien) { this.ngayThucHien = ngayThucHien; }

    public TrangThaiPhieuDichVu getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThaiPhieuDichVu trangThai) { this.trangThai = trangThai; }

    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }

    /** Chủ nuôi dẫn xuất từ thú cưng. */
    public KhachHang getKhachHang() { return thuCung != null ? thuCung.getKhachHang() : null; }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof ThuCungDichVu t && Objects.equals(maSuDungDV, t.maSuDungDV));
    }

    @Override
    public int hashCode() { return Objects.hash(maSuDungDV); }

    @Override
    public String toString() { return maSuDungDV; }
}
