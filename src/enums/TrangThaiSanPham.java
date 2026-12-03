package enums;


public enum TrangThaiSanPham {
    HOAT_DONG("Đang kinh doanh"),
    TAM_NGUNG("Tạm ngưng");

    private final String nhan;

    TrangThaiSanPham(String nhan) {
        this.nhan = nhan;
    }

    @Override
    public String toString() {
        return nhan;
    }
}
