

package business;

import dao.*;
import entity.*;
import enums.*;
import util.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class TaiKhoanBusiness {

    private static final Pattern MA_DANG_NHAP_NHAN_VIEN =
            Pattern.compile("^(CH|CS)\\d{3}$", Pattern.CASE_INSENSITIVE);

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

    public static boolean laMaDangNhapNhanVienHopLe(String tenDangNhap) {
        return tenDangNhap != null
                && MA_DANG_NHAP_NHAN_VIEN.matcher(tenDangNhap.trim()).matches();
    }

    public List<TaiKhoan> danhSachTaiKhoan() {
        List<TaiKhoan> ketQua = new ArrayList<>();
        for (TaiKhoan tk : taiKhoanDAO.timTatCa()) {
            if (laMaDangNhapNhanVienHopLe(tk.getTenDangNhap())) {
                ketQua.add(tk);
            }
        }
        return ketQua;
    }

    public void capNhatTrangThaiTaiKhoan(String maTK, boolean hoatDong) {
        PhienLamViec.yeuCauVaiTro(VaiTro.CHU_CUA_HANG);
        if (maTK == null || maTK.isBlank()) {
            throw new BusinessException("Vui lòng chọn tài khoản cần cập nhật");
        }
        TaiKhoan tk = taiKhoanDAO.timTheoMa(maTK.trim());
        if (tk == null) {
            throw new BusinessException("Không tìm thấy tài khoản " + maTK);
        }
        if (tk.getVaiTro() == VaiTro.CHU_CUA_HANG) {
            throw new BusinessException("Không thể tạm ngưng tài khoản Chủ cửa hàng");
        }
        if (PhienLamViec.getTaiKhoan() != null && maTK.equals(PhienLamViec.getTaiKhoan().getMaTK())) {
            throw new BusinessException("Không thể tự tạm ngưng tài khoản đang đăng nhập");
        }
        taiKhoanDAO.capNhatTrangThai(tk.getMaTK(), hoatDong);
    }

    public String sinhMaDangNhap(VaiTro vaiTro) {
        if (vaiTro != VaiTro.BAN_HANG && vaiTro != VaiTro.SPA) {
            throw new BusinessException("Vai trò phải là Nhân viên cửa hàng hoặc Nhân viên chăm sóc");
        }
        return taiKhoanDAO.sinhMaDangNhap(vaiTro);
    }

    public KetQua taoTaiKhoanNhanVien(String hoTen, String email, VaiTro vaiTro) {
        PhienLamViec.yeuCauVaiTro(VaiTro.CHU_CUA_HANG);
        if (vaiTro != VaiTro.BAN_HANG && vaiTro != VaiTro.SPA) {
            throw new BusinessException("Vai trò phải là Nhân viên cửa hàng hoặc Nhân viên chăm sóc");
        }
        String ten, mail;
        try {
            ten = Validator.required(hoTen, "Họ và tên");
            mail = Validator.email(email, "Email");
        } catch (IllegalArgumentException e) {
            throw new BusinessException(e.getMessage(), e);
        }
        if (nhanVienDAO.tonTaiEmail(mail)) throw new BusinessException("Email đã được sử dụng");

        String dn = taiKhoanDAO.sinhMaDangNhap(vaiTro);
        NhanVien nv = vaiTro == VaiTro.SPA ? new NhanVienSpa(nhanVienDAO.sinhMaMoi()) : new NhanVienBanHang(nhanVienDAO.sinhMaMoi());
        TaiKhoan tk = new TaiKhoan(taiKhoanDAO.sinhMaMoi());
        String matKhauTam = PasswordUtil.taoMatKhauTam();
        try {
            nv.setChuCuaHang(chuDAO.layChu());
            nv.setHoTen(ten);
            nv.setEmail(mail);
            nv.setGioiTinh("Chưa cập nhật");
            nv.setNgaySinh(LocalDate.now().minusYears(18).minusDays(1));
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

    public KetQua taoTaiKhoanNhanVien(String hoTen, String email, String tenDangNhap, VaiTro vaiTro) {
        return taoTaiKhoanNhanVien(hoTen, email, vaiTro);
    }
}
