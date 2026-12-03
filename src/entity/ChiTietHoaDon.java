package entity;

import util.Validator;


public class ChiTietHoaDon {

    private int soDong;
    private SanPhamPhuKien sanPham;
    private ThuCungDichVu suDungDichVu;
    private int soLuong = 1;
    private double donGia;

    public ChiTietHoaDon() {
    }

    public static ChiTietHoaDon ofSanPham(SanPhamPhuKien sp, int soLuong) {
        ChiTietHoaDon ct = new ChiTietHoaDon();
        ct.sanPham = sp;
        ct.setSoLuong(soLuong);
        ct.setDonGia(sp.getGiaBan());
        return ct;
    }

    public static ChiTietHoaDon ofDichVu(ThuCungDichVu sd) {
        ChiTietHoaDon ct = new ChiTietHoaDon();
        ct.suDungDichVu = sd;
        ct.setSoLuong(1);
        ct.setDonGia(sd.getDichVu().getGiaDV());
        return ct;
    }

    public int getSoDong() { return soDong; }
    public void setSoDong(int soDong) { this.soDong = soDong; }

    public SanPhamPhuKien getSanPham() { return sanPham; }
    public void setSanPham(SanPhamPhuKien sanPham) { this.sanPham = sanPham; }

    public ThuCungDichVu getSuDungDichVu() { return suDungDichVu; }
    public void setSuDungDichVu(ThuCungDichVu suDungDichVu) { this.suDungDichVu = suDungDichVu; }

    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) {
        Validator.positive(soLuong, "Số lượng");
        this.soLuong = soLuong;
    }

    public double getDonGia() { return donGia; }
    public void setDonGia(double donGia) {
        Validator.nonNegative(donGia, "Đơn giá");
        this.donGia = donGia;
    }

    /** Tên hiển thị dẫn xuất từ sản phẩm/dịch vụ (bỏ field "ten" sao chép). */
    public String getTen() {
        return sanPham != null ? sanPham.getTenSP() : suDungDichVu.getDichVu().getTenDV();
    }

    /** Thuộc tính dẫn xuất. */
    public double tinhThanhTien() { return soLuong * donGia; }

    @Override
    public String toString() { return getTen() + " x" + soLuong; }
}
