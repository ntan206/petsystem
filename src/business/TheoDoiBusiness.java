package business;

import dao.*;
import entity.*;
import enums.*;
import util.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class TheoDoiBusiness {

    private static final List<TrangThaiPhieuDichVu> DANG_THEO_DOI =
            Arrays.asList(TrangThaiPhieuDichVu.DANG_KY, TrangThaiPhieuDichVu.DANG_CHAM_SOC, TrangThaiPhieuDichVu.HOAN_TAT);

    private final ThuCungDichVuDAO phieuDAO = new ThuCungDichVuDAO();

    public List<ThuCungDichVu> danhSach(String tuKhoa, TrangThaiPhieuDichVu loc) {
        List<TrangThaiPhieuDichVu> tts = loc == null ? DANG_THEO_DOI : List.of(loc);
        if (tuKhoa == null || tuKhoa.isBlank()) {
            return phieuDAO.tim(null, tts);
        }
        List<ThuCungDichVu> kq = phieuDAO.tim(tuKhoa, tts);
        if (!kq.isEmpty()) {
            return kq;
        }
        String q = tuKhoa.trim().toLowerCase();
        List<ThuCungDichVu> all = phieuDAO.tim(null, tts);
        List<ThuCungDichVu> byPhone = new ArrayList<>();
        for (ThuCungDichVu p : all) {
            if (p.getKhachHang() != null && p.getKhachHang().getSoDienThoai() != null
                    && p.getKhachHang().getSoDienThoai().toLowerCase().contains(q)) {
                byPhone.add(p);
            }
        }
        return byPhone;
    }

    public ThuCungDichVu chiTiet(String maSuDungDV) {
        ThuCungDichVu p = phieuDAO.timTheoMa(maSuDungDV);
        if (p == null) throw new BusinessException("Không tìm thấy phiếu dịch vụ " + maSuDungDV);
        return p;
    }

    public Map<TrangThaiPhieuDichVu, Long> demTheoTrangThai() {
        Map<TrangThaiPhieuDichVu, Long> m = new EnumMap<>(TrangThaiPhieuDichVu.class);
        for (TrangThaiPhieuDichVu t : DANG_THEO_DOI) m.put(t, phieuDAO.dem(t));
        return m;
    }

    public List<TrangThaiPhieuDichVu> trangThaiTiepTheo(TrangThaiPhieuDichVu hienTai) {
        List<TrangThaiPhieuDichVu> kq = new ArrayList<>();
        for (TrangThaiPhieuDichVu t : TrangThaiPhieuDichVu.values()) {
            if (t != TrangThaiPhieuDichVu.DA_THANH_TOAN && hienTai.coTheChuyenSang(t)) kq.add(t);
        }
        return kq;
    }

    public void capNhatTrangThai(String maSuDungDV, TrangThaiPhieuDichVu moi, String ghiChu) {
        PhienLamViec.yeuCauVaiTro(VaiTro.SPA);
        ThuCungDichVu p = chiTiet(maSuDungDV);
        if (moi == null) throw new BusinessException("Vui lòng chọn trạng thái mới");
        if (!trangThaiTiepTheo(p.getTrangThai()).contains(moi)) {
            throw new BusinessException("Không thể chuyển từ \"" + p.getTrangThai() + "\" sang \"" + moi + "\"");
        }
        phieuDAO.capNhatTrangThai(maSuDungDV, moi, ghiChu == null || ghiChu.isBlank() ? null : ghiChu.trim());
    }
}
