package business;

import dao.*;
import entity.*;
import enums.*;
import util.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TiepNhanBusiness {

    private final KhachHangDAO khachHangDAO = new KhachHangDAO();
    private final ThuCungDAO thuCungDAO = new ThuCungDAO();
    private final ThuCungDichVuDAO phieuDAO = new ThuCungDichVuDAO();
    private final NhanVienDAO nhanVienDAO = new NhanVienDAO();

    public static final class KetQua {
        public final List<ThuCungDichVu> phieus;
        public final double tongDuKien;

        KetQua(List<ThuCungDichVu> phieus, double tongDuKien) {
            this.phieus = phieus;
            this.tongDuKien = tongDuKien;
        }
    }

    public List<KhachHang> timChuNuoi(String tuKhoa) {
        return khachHangDAO.tim(tuKhoa);
    }

    public List<ThuCung> thuCungCuaKhach(String maKH) {
        return thuCungDAO.timTheoKhachHang(maKH);
    }

    public List<NhanVienSpa> danhSachNhanVienSpa() {
        List<NhanVienSpa> ds = new ArrayList<>();
        for (NhanVien nv : nhanVienDAO.timTheoLoai("SPA", true)) if (nv instanceof NhanVienSpa s) ds.add(s);
        return ds;
    }    public double tinhTongDuKien(List<DichVu> dichVus) {
        double t = 0;
        for (DichVu d : dichVus) t += d.getGiaDV();
        return t;
    }

    public KetQua tiepNhan(KhachHang khachHang, ThuCung thuCung, List<DichVu> dichVus, NhanVienSpa nhanVienSpa,
                           LocalDateTime gioNhan, String ghiChu) {
        PhienLamViec.yeuCauVaiTro(VaiTro.BAN_HANG);
        if (khachHang == null) throw new BusinessException("Vui lòng nhập thông tin chủ nuôi");
        if (thuCung == null) throw new BusinessException("Vui lòng nhập thông tin thú cưng");
        if (dichVus == null || dichVus.isEmpty()) throw new BusinessException("Vui lòng chọn ít nhất một dịch vụ");
        if (nhanVienSpa == null) throw new BusinessException("Vui lòng chọn nhân viên phụ trách");
        if (gioNhan == null) throw new BusinessException("Vui lòng chọn thời gian tiếp nhận");
        if (gioNhan.isBefore(LocalDateTime.now().minusHours(12))) throw new BusinessException("Thời gian tiếp nhận không hợp lệ");
        for (DichVu d : dichVus) {
            if (d.getTrangThai() != TrangThaiDichVu.HOAT_DONG) throw new BusinessException("Dịch vụ \"" + d.getTenDV() + "\" đã tạm ngưng");
        }
        if (khachHang.getMaKH() == null) {
            if (khachHangDAO.timTheoSdt(khachHang.getSoDienThoai()) != null) {
                throw new BusinessException("Số điện thoại đã có hồ sơ - hãy chọn \"Chủ nuôi đã có hồ sơ\"");
            }
            khachHang.setMaKH(khachHangDAO.sinhMaMoi());
            khachHang.setNgayTao(LocalDate.now());
            khachHangDAO.them(khachHang);
        }
        if (thuCung.getMaTC() == null) {
            thuCung.setKhachHang(khachHang);
            thuCung.setMaTC(thuCungDAO.sinhMaMoi());
            thuCung.setTrangThai("HOAT_DONG");
            thuCungDAO.them(thuCung);
        } else {
        	ThuCung db = thuCungDAO.timTheoMa(thuCung.getMaTC());
        	if (db == null) {
        	    throw new BusinessException("Không tìm thấy thú cưng " + thuCung.getMaTC());
        	}
        	String maChuDB = db.getKhachHang() == null ? null : db.getKhachHang().getMaKH();
        	if (maChuDB == null || khachHang == null
        	        || !maChuDB.trim().equalsIgnoreCase(khachHang.getMaKH().trim())) {
        	    throw new BusinessException("Thú cưng không thuộc chủ nuôi này");
        	}
        	thuCungDAO.capNhat(thuCung);
        }
        for (ThuCungDichVu p : phieuDAO.tim(thuCung.getMaTC(), Arrays.asList(TrangThaiPhieuDichVu.DANG_KY, TrangThaiPhieuDichVu.DANG_CHAM_SOC))) {
            if (p.getThuCung().equals(thuCung)) throw new BusinessException("\"" + thuCung.getTen() + "\" đang có phiếu dịch vụ chưa hoàn tất");
        }

        List<ThuCungDichVu> phieus = new ArrayList<>();
        for (DichVu d : dichVus) {
            ThuCungDichVu p = new ThuCungDichVu(phieuDAO.sinhMaMoi());
            p.setThuCung(thuCung);
            p.setDichVu(d);
            p.setNhanVienSpa(nhanVienSpa);
            p.setNgayThucHien(gioNhan);
            p.setTrangThai(TrangThaiPhieuDichVu.DANG_KY);
            p.setGhiChu(ghiChu);
            phieuDAO.them(p);
            phieus.add(p);
        }
        return new KetQua(phieus, tinhTongDuKien(dichVus));
    }
}
