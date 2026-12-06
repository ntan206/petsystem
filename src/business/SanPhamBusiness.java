package business;

import dao.*;
import entity.*;
import enums.*;
import util.*;
import java.util.List;
import java.util.UUID;


public class SanPhamBusiness {

    private final SanPhamDAO sanPhamDAO = new SanPhamDAO();
    private final DanhMucDAO danhMucDAO = new DanhMucDAO();

    public List<DanhMuc> danhMucSanPham() {
        return danhMucDAO.timTheoLoai("SAN_PHAM");
    }

    public List<SanPhamPhuKien> tim(String tuKhoa, TrangThaiSanPham trangThai) {
        return sanPhamDAO.tim(tuKhoa, trangThai, null);
    }

    public List<SanPhamPhuKien> timDangKinhDoanh(String tuKhoa) {
        return sanPhamDAO.tim(tuKhoa, TrangThaiSanPham.HOAT_DONG, null);
    }

    public SanPhamPhuKien them(String maDM, String ten, String maVach, double giaVon, double giaBan, int tonKho, int nguong, String moTa) {
        PhienLamViec.yeuCauVaiTro(VaiTro.CHU_CUA_HANG);
        SanPhamPhuKien s = new SanPhamPhuKien(sanPhamDAO.sinhMaMoi());
        dienThongTin(s, maDM, ten, maVach, giaVon, giaBan, tonKho, nguong, moTa);
        s.setTrangThai(TrangThaiSanPham.HOAT_DONG);
        sanPhamDAO.them(s);
        return s;
    }

    public SanPhamPhuKien capNhat(String maSP, String maDM, String ten, String maVach, double giaVon, double giaBan, int tonKho, int nguong, String moTa) {
        PhienLamViec.yeuCauVaiTro(VaiTro.CHU_CUA_HANG);
        SanPhamPhuKien s = sanPhamDAO.timTheoMa(maSP);
        if (s == null) throw new BusinessException("Không tìm thấy sản phẩm " + maSP);
        dienThongTin(s, maDM, ten, maVach, giaVon, giaBan, tonKho, nguong, moTa);
        sanPhamDAO.capNhat(s);
        return s;
    }

    public void tamNgung(String maSP) {
        PhienLamViec.yeuCauVaiTro(VaiTro.CHU_CUA_HANG);
        sanPhamDAO.datTrangThai(maSP, TrangThaiSanPham.TAM_NGUNG);
    }

    public void kinhDoanhLai(String maSP) {
        PhienLamViec.yeuCauVaiTro(VaiTro.CHU_CUA_HANG);
        sanPhamDAO.datTrangThai(maSP, TrangThaiSanPham.HOAT_DONG);
    }

    public String sinhMaVachMoi() {
        String maVach;
        do {
            String random = UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
            maVach = "MV" + random;
        } while (sanPhamDAO.tonTaiMaVach(maVach, null));
        return maVach;
    }

    private void dienThongTin(SanPhamPhuKien s, String maDM, String ten, String maVach, double giaVon, double giaBan, int ton, int nguong, String moTa) {
        DanhMuc dm = maDM == null ? null : danhMucDAO.timTheoMa(maDM);
        if (dm == null || !"SAN_PHAM".equals(dm.getLoai())) throw new BusinessException("Vui lòng chọn danh mục sản phẩm hợp lệ");
        String mv = maVach == null || maVach.isBlank() ? sinhMaVachMoi() : maVach.trim();
        if (sanPhamDAO.tonTaiMaVach(mv, s.getMaSP())) throw new BusinessException("Mã vạch đã tồn tại");
        try {
            s.setDanhMuc(dm);
            s.setTenSP(ten);
            s.setMaVach(mv);
            s.setGiaVon(giaVon);
            if (giaBan <= 0) throw new IllegalArgumentException("Giá bán phải lớn hơn 0");
            s.setGiaBan(giaBan);
            s.setSoLuongTon(ton);
            s.setNguongToiThieu(nguong);
            s.setMoTa(moTa);
        } catch (IllegalArgumentException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }
}
