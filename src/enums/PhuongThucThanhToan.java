package enums;

public enum PhuongThucThanhToan {
    TIEN_MAT("Tiền mặt"),
    CHUYEN_KHOAN("Chuyển khoản"),
    THE("Thẻ");

    private final String nhan;

    PhuongThucThanhToan(String nhan) {
        this.nhan = nhan;
    }

    @Override
    public String toString() {
        return nhan;
    }
}
