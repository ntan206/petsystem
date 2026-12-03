package enums;

public enum LoaiKhuyenMai {
    PHAN_TRAM_25(25),
    PHAN_TRAM_50(50),
    PHAN_TRAM_75(75);

    private final int phanTram;

    LoaiKhuyenMai(int phanTram) {
        this.phanTram = phanTram;
    }

    public int getPhanTram() {
        return phanTram;
    }

    @Override
    public String toString() {
        return "Giảm " + phanTram + "%";
    }
}
