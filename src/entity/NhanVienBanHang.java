package entity;


public class NhanVienBanHang extends NhanVien {

    public NhanVienBanHang() {
    }

    public NhanVienBanHang(String maNV) {
        super(maNV);
    }

    @Override
    public String getLoaiNhanVien() {
        return "BAN_HANG";
    }
}
