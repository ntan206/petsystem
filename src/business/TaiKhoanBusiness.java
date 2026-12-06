

package business;

import dao.*;
import entity.*;
import enums.*;
import util.*;
import java.time.LocalDate;

public class TaiKhoanBusiness {

    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();
    private final NhanVienDAO nhanVienDAO = new NhanVienDAO();
    private final ChuCuaHangDAO chuDAO = new ChuCuaHangDAO();

    public static final class KetQua {
        public final TaiKhoan taiKhoan;
        public final String matKhauTam;

        KetQua(TaiKhoan taiKhoan, String matKhauTam) {
            this.taiKhoan = taiKhoan;
            this.matKhauTam = matKhauTam;
        }
    }

    public long demTaiKhoanHoatDong() {
        return taiKhoanDAO.demDangHoatDong();
    }

    public KetQua taoTaiKhoanNhanVien(String hoTen, String email, String tenDangNhap, VaiTro vaiTro) {
        PhienLamViec.yeuCauVaiTro(VaiTro.CHU_CUA_HANG);
        if (vaiTro != VaiTro.BAN_HANG && vaiTro != VaiTro.SPA) {
            throw new BusinessException("Vai trò phải là Nhân viên cửa hàng hoặc Nhân viên chăm sóc");
        }
        String ten, mail, dn;
        try {
            ten = Validator.required(hoTen, "Họ và tên");
            mail = Validator.email(email, "Email");
            dn = Validator.required(tenDangNhap, "Tên đăng nhập");
        } catch (IllegalArgumentException e) {
            throw new BusinessException(e.getMessage(), e);
        }
        if (!dn.matches("[A-Za-z0-9._]{4,50}")) {
            throw new BusinessException("Tên đăng nhập gồm 4-50 ký tự chữ, số, dấu chấm hoặc gạch dưới");
        }
        if (taiKhoanDAO.tonTaiTenDangNhap(dn)) throw new BusinessException("Tên đăng nhập đã tồn tại");
        if (nhanVienDAO.tonTaiEmail(mail)) throw new BusinessException("Email đã được sử dụng");

        NhanVien nv = vaiTro == VaiTro.SPA ? new NhanVienSpa(nhanVienDAO.sinhMaMoi()) : new NhanVienBanHang(nhanVienDAO.sinhMaMoi());
        TaiKhoan tk = new TaiKhoan(taiKhoanDAO.sinhMaMoi());
        String matKhauTam = PasswordUtil.taoMatKhauTam();
        try {
            nv.setChuCuaHang(chuDAO.layChu());
            nv.setHoTen(ten);
            nv.setEmail(mail);
            nv.setGioiTinh("Chưa cập nhật");
            nv.setNgaySinh(LocalDate.now().minusYears(18));
            nv.setNgayVaoLam(LocalDate.now());
            nv.setCaLamViec("Chưa phân ca");
            if (nv instanceof NhanVienSpa spa) spa.setChuyenMon("Chưa cập nhật");
            tk.setTenDangNhap(dn);
            tk.setMatKhau(PasswordUtil.hash(matKhauTam));
            tk.setVaiTro(vaiTro);
            tk.setNhanVien(nv);
        } catch (IllegalArgumentException e) {
            throw new BusinessException(e.getMessage(), e);
        }
        taiKhoanDAO.themCungNhanVien(nv, tk);
        return new KetQua(tk, matKhauTam);
    }
}
