package business;

import dao.*;
import entity.*;
import enums.*;
import util.*;

public class AuthBusiness {

    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();
    public TaiKhoan dangNhap(String tenDangNhap, String matKhau, VaiTro vaiTroChon) {
        if (tenDangNhap == null || tenDangNhap.isBlank()) throw new BusinessException("Vui lòng nhập tài khoản");
        if (matKhau == null || matKhau.isEmpty()) throw new BusinessException("Vui lòng nhập mật khẩu");

        TaiKhoan t = taiKhoanDAO.timTheoTenHoacEmail(tenDangNhap.trim());
        if (t == null || !t.getMatKhau().equals(PasswordUtil.hash(matKhau))) {
            throw new BusinessException("Tài khoản hoặc mật khẩu không đúng");
        }
        if (!t.isTrangThai()) throw new BusinessException("Tài khoản đã bị khóa");
        if (t.getNhanVien() != null && !t.getNhanVien().isTrangThai()) {
            throw new BusinessException("Nhân viên đã nghỉ việc, không thể đăng nhập");
        }
        if (vaiTroChon != null && t.getVaiTro() != vaiTroChon) {
            throw new BusinessException("Tài khoản này không thuộc vai trò \"" + vaiTroChon + "\"");
        }
        PhienLamViec.batDau(t);
        return t;
    }

    public void dangXuat() {
        PhienLamViec.ketThuc();
    }

    public void doiMatKhau(String matKhauCu, String matKhauMoi) {
        TaiKhoan t = PhienLamViec.getTaiKhoan();
        if (t == null) throw new BusinessException("Chưa đăng nhập");
        if (!t.getMatKhau().equals(PasswordUtil.hash(matKhauCu))) throw new BusinessException("Mật khẩu cũ không đúng");
        if (matKhauMoi == null || matKhauMoi.length() < 8) throw new BusinessException("Mật khẩu mới phải có ít nhất 8 ký tự");
        String bam = PasswordUtil.hash(matKhauMoi);
        taiKhoanDAO.doiMatKhau(t.getMaTK(), bam);
        t.setMatKhau(bam);
    }
    public String yeuCauKhoiPhuc(String taiKhoanHoacEmail) {
        if (taiKhoanHoacEmail == null || taiKhoanHoacEmail.isBlank()) {
            throw new BusinessException("Vui lòng nhập tài khoản hoặc thư điện tử");
        }
        TaiKhoan t = taiKhoanDAO.timTheoTenHoacEmail(taiKhoanHoacEmail.trim());
        if (t != null && t.isTrangThai()) {
        }
        return "Nếu tài khoản tồn tại, hướng dẫn khôi phục sẽ được gửi đến thư điện tử đã đăng ký.";
    }
}
