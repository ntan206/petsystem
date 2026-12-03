package enums;


/** Vòng đời một lần sử dụng dịch vụ: DANG_KY -> DANG_CHAM_SOC -> HOAN_TAT -> DA_THANH_TOAN (hoặc DA_HUY). */
public enum TrangThaiPhieuDichVu {
    DANG_KY("Chờ thực hiện"),
    DANG_CHAM_SOC("Đang chăm sóc"),
    HOAN_TAT("Chờ đón"),
    DA_THANH_TOAN("Đã thanh toán"),
    DA_HUY("Đã hủy");

    private final String nhan;

    TrangThaiPhieuDichVu(String nhan) {
        this.nhan = nhan;
    }

    public boolean coTheChuyenSang(TrangThaiPhieuDichVu moi) {
        switch (this) {
            case DANG_KY:
                return moi == DANG_CHAM_SOC || moi == DA_HUY;
            case DANG_CHAM_SOC:
                return moi == HOAN_TAT || moi == DA_HUY;
            case HOAN_TAT:
                return moi == DA_THANH_TOAN;
            default:
                return false;
        }
    }

    @Override
    public String toString() {
        return nhan;
    }
}
