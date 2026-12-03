package enums;

public enum TrangThaiDichVu {
    HOAT_DONG("Đang áp dụng"),
    TAM_NGUNG("Tạm ngưng");

    private final String nhan;

    TrangThaiDichVu(String nhan) {
        this.nhan = nhan;
    }

    @Override
    public String toString() {
        return nhan;
    }
}
