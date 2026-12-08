package business;

import entity.*;
import enums.*;
import util.*;

public final class PhienLamViec {

    private static TaiKhoan taiKhoan;

    private PhienLamViec() {
    }

    static void batDau(TaiKhoan taiKhoanDangNhap) {
        taiKhoan = taiKhoanDangNhap;
    }

    public static void ketThuc() {
        taiKhoan = null;
    }

    public static TaiKhoan getTaiKhoan() {
        return taiKhoan;
    }

    public static boolean daDangNhap() {
        return taiKhoan != null;
    }

    public static VaiTro getVaiTro() {
        return taiKhoan == null ? null : taiKhoan.getVaiTro();
    }

    public static boolean coVaiTro(VaiTro... cacVaiTro) {
        if (taiKhoan == null) return false;
        if (taiKhoan.getVaiTro() == VaiTro.CHU_CUA_HANG) return true;
        for (VaiTro vaiTro : cacVaiTro) if (taiKhoan.getVaiTro() == vaiTro) return true;
        return false;
    }

    public static void yeuCauVaiTro(VaiTro... cacVaiTro) {
        if (!coVaiTro(cacVaiTro)) {
            throw new BusinessException("Bạn không có quyền thực hiện chức năng này");
        }
    }

    public static String tenHienThi() {
        if (taiKhoan == null) return "";
        if (taiKhoan.getNhanVien() != null) return taiKhoan.getNhanVien().getHoTen();
        if (taiKhoan.getChuCuaHang() != null) return taiKhoan.getChuCuaHang().getHoTen();
        return taiKhoan.getTenDangNhap();
    }

    public static NhanVienBanHang getNhanVienBanHang() {
        NhanVien nhanVien = taiKhoan == null ? null : taiKhoan.getNhanVien();
        return nhanVien instanceof NhanVienBanHang b ? b : null;
    }

    public static NhanVienSpa getNhanVienSpa() {
        NhanVien nhanVien = taiKhoan == null ? null : taiKhoan.getNhanVien();
        return nhanVien instanceof NhanVienSpa s ? s : null;
    }
}
