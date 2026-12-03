package enums;


public enum VaiTro {
    CHU_CUA_HANG("Chủ cửa hàng"),
    BAN_HANG("Nhân viên cửa hàng"),
    SPA("Nhân viên chăm sóc");

    private final String nhan;

    VaiTro(String nhan) {
        this.nhan = nhan;
    }

    public String getNhan() {
        return nhan;
    }

    @Override
    public String toString() {
        return nhan;
    }
}
