package entity;

import util.Validator;
import java.time.LocalDate;
import java.util.Objects;

public class DoiSoatQuy {

    private String maDSQ;
    private DoanhThu doanhThu;
    private LocalDate ngayDoiSoat;
    private String loai;
    private double soTienThu;
    private double soTienChi;
    private String ghiChu;

    public DoiSoatQuy() {
    }

    public DoiSoatQuy(String maDSQ) {
        this.maDSQ = maDSQ;
    }

    public String getMaDSQ() { return maDSQ; }
    public void setMaDSQ(String maDSQ) { this.maDSQ = maDSQ; }

    public DoanhThu getDoanhThu() { return doanhThu; }
    public void setDoanhThu(DoanhThu doanhThu) { this.doanhThu = doanhThu; }

    public LocalDate getNgayDoiSoat() { return ngayDoiSoat; }
    public void setNgayDoiSoat(LocalDate ngayDoiSoat) { this.ngayDoiSoat = ngayDoiSoat; }

    public String getLoai() { return loai; }
    public void setLoai(String loai) { this.loai = loai; }

    public double getSoTienThu() { return soTienThu; }
    public void setSoTienThu(double soTienThu) {
        Validator.nonNegative(soTienThu, "Số tiền thu");
        this.soTienThu = soTienThu;
    }

    public double getSoTienChi() { return soTienChi; }
    public void setSoTienChi(double soTienChi) {
        Validator.nonNegative(soTienChi, "Số tiền chi");
        this.soTienChi = soTienChi;
    }

    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }

    /** Dẫn xuất. */
    public double tinhChenhLech() { return soTienThu - soTienChi; }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof DoiSoatQuy d && Objects.equals(maDSQ, d.maDSQ));
    }

    @Override
    public int hashCode() { return Objects.hash(maDSQ); }

    @Override
    public String toString() { return maDSQ; }
}
