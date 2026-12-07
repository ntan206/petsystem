package entity;

import util.Validator;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Doanh thu tháng: tổng doanh thu & lợi nhuận là dẫn xuất (từ hóa đơn và chi phí). */
public class DoanhThu {

    private String maDT;
    private int thang;
    private int nam;
    private double chiPhi;
    private final List<HoaDon> hoaDons = new ArrayList<>();

    public DoanhThu() {
    }

    public DoanhThu(String maDT) {
        this.maDT = maDT;
    }

    public String getMaDT() { return maDT; }
    public void setMaDT(String maDT) { this.maDT = maDT; }

    public int getThang() { return thang; }
    public void setThang(int thang) {
        if (thang < 1 || thang > 12) throw new IllegalArgumentException("Tháng phải từ 1 đến 12");
        this.thang = thang;
    }

    public int getNam() { return nam; }
    public void setNam(int nam) { this.nam = nam; }

    public double getChiPhi() { return chiPhi; }
    public void setChiPhi(double chiPhi) {
        Validator.nonNegative(chiPhi, "Chi phí");
        this.chiPhi = chiPhi;
    }

    public void congChiPhi(double them) {
        Validator.nonNegative(them, "Chi phí");
        this.chiPhi += them;
    }

    public YearMonth getThangNam() {
        return YearMonth.of(nam, thang);
    }

    public List<HoaDon> getHoaDons() { return Collections.unmodifiableList(hoaDons); }
    public void themHoaDon(HoaDon hd) { hoaDons.add(hd); }

    public int tinhSoHoaDon() {
        return (int) hoaDons.stream().filter(h -> !h.isDaHuy()).count();
    }

    public double tinhTongDoanhThu() {
        return hoaDons.stream().filter(h -> !h.isDaHuy()).mapToDouble(HoaDon::tinhTongTien).sum();
    }

    public double tinhLoiNhuan() {
        return tinhTongDoanhThu() - chiPhi;
    }

    public double tinhTySuatLoiNhuan() {
        double tong = tinhTongDoanhThu();
        return tong > 0 ? (tinhLoiNhuan() / tong) * 100.0 : 0.0;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof DoanhThu d && Objects.equals(maDT, d.maDT));
    }

    @Override
    public int hashCode() { return Objects.hash(maDT); }

    @Override
    public String toString() { return thang + "/" + nam; }
}
