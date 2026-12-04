package business;

import dao.*;
import entity.*;
import enums.*;
import util.*;
import java.util.List;


public class DichVuBusiness {

    private final DichVuDAO dichVuDAO = new DichVuDAO();
    private final DanhMucDAO danhMucDAO = new DanhMucDAO();

    public List<DanhMuc> danhMucDichVu() {
        return danhMucDAO.timTheoLoai("DICH_VU");
    }

    public List<DichVu> tim(String tuKhoa, TrangThaiDichVu trangThai) {
        return dichVuDAO.tim(tuKhoa, trangThai);
    }

    public List<DichVu> timDangApDung() {
        return dichVuDAO.tim(null, TrangThaiDichVu.HOAT_DONG);
    }

    public DichVu them(String maDM, String ten, double gia, Integer thoiLuongPhut, String loaiThuCung, String moTa) {
        PhienLamViec.yeuCauVaiTro(VaiTro.CHU_CUA_HANG);
        DichVu d = new DichVu(dichVuDAO.sinhMaMoi());
        dienThongTin(d, maDM, ten, gia, thoiLuongPhut, loaiThuCung, moTa);
        d.setTrangThai(TrangThaiDichVu.HOAT_DONG);
        dichVuDAO.them(d);
        return d;
    }

    public DichVu capNhat(String maDV, String maDM, String ten, double gia, Integer thoiLuongPhut, String loaiThuCung, String moTa, TrangThaiDichVu trangThai) {
        PhienLamViec.yeuCauVaiTro(VaiTro.CHU_CUA_HANG);
        DichVu d = dichVuDAO.timTheoMa(maDV);
        if (d == null) throw new BusinessException("Không tìm thấy dịch vụ " + maDV);
        dienThongTin(d, maDM, ten, gia, thoiLuongPhut, loaiThuCung, moTa);
        if (trangThai != null) d.setTrangThai(trangThai);
        dichVuDAO.capNhat(d);
        return d;
    }

    public void tamNgung(String maDV) {
        PhienLamViec.yeuCauVaiTro(VaiTro.CHU_CUA_HANG);
        dichVuDAO.datTrangThai(maDV, TrangThaiDichVu.TAM_NGUNG);
    }

    public boolean xoaHoacNgung(String maDV) {
        PhienLamViec.yeuCauVaiTro(VaiTro.CHU_CUA_HANG);
        if (dichVuDAO.daPhatSinhGiaoDich(maDV)) {
            dichVuDAO.datTrangThai(maDV, TrangThaiDichVu.TAM_NGUNG);
            return false;
        }
        dichVuDAO.xoa(maDV);
        return true;
    }

    private void dienThongTin(DichVu d, String maDM, String ten, double gia, Integer thoiLuong, String loaiThuCung, String moTa) {
        DanhMuc dm = maDM == null ? null : danhMucDAO.timTheoMa(maDM);
        if (dm == null || !"DICH_VU".equals(dm.getLoai())) throw new BusinessException("Vui lòng chọn danh mục dịch vụ hợp lệ");
        if (thoiLuong != null && thoiLuong <= 0) throw new BusinessException("Thời lượng phải lớn hơn 0");
        try {
            d.setDanhMuc(dm);
            d.setTenDV(ten);
            if (gia <= 0) throw new IllegalArgumentException("Giá dịch vụ phải lớn hơn 0");
            d.setGiaDV(gia);
            d.setThoiLuong(thoiLuong);
            d.setLoaiThuCung(loaiThuCung);
            d.setMoTa(moTa);
        } catch (IllegalArgumentException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }
}
