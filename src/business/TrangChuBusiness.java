package business;

import dao.*;
import entity.*;
import enums.*;
import util.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TrangChuBusiness {

    public static final class ThongKe {
        public int dangChamSoc;
        public int tongDangTheoDoi;
        public int lichHenHomNay;
        public int daTiepNhanHomNay;
        public double doanhThuHomNay;
        public int soHoaDonDaThanhToan;
        public int soHoaDonCho;
        public double tongCanThu;
        public List<ThuCungDichVu> dangTheoDoi = new ArrayList<>();
        public List<ThuCungDichVu> lichHen = new ArrayList<>();
    }

    private final ThuCungDichVuDAO phieuDAO = new ThuCungDichVuDAO();
    private final HoaDonDAO hoaDonDAO = new HoaDonDAO();

    public ThongKe homNay() {
        ThongKe tk = new ThongKe();
        LocalDate hom = LocalDate.now();

        tk.dangTheoDoi = phieuDAO.tim(null, Arrays.asList(TrangThaiPhieuDichVu.DANG_KY,
                TrangThaiPhieuDichVu.DANG_CHAM_SOC, TrangThaiPhieuDichVu.HOAN_TAT));
        tk.tongDangTheoDoi = tk.dangTheoDoi.size();
        for (ThuCungDichVu p : tk.dangTheoDoi) {
            if (p.getTrangThai() == TrangThaiPhieuDichVu.DANG_CHAM_SOC) tk.dangChamSoc++;
            if (p.getNgayThucHien() != null && p.getNgayThucHien().toLocalDate().equals(hom)) {
                tk.lichHenHomNay++;
                tk.lichHen.add(p);
                if (p.getTrangThai() != TrangThaiPhieuDichVu.DANG_KY) tk.daTiepNhanHomNay++;
            }
        }
        tk.lichHen.sort((a, b) -> a.getNgayThucHien().compareTo(b.getNgayThucHien()));

        for (HoaDon hd : hoaDonDAO.timDaThanhToan(hom.atStartOfDay(), hom.plusDays(1).atStartOfDay())) {
            tk.doanhThuHomNay += hd.tinhTongTien();
            tk.soHoaDonDaThanhToan++;
        }
        for (HoaDon hd : hoaDonDAO.timChoThanhToan()) {
            tk.soHoaDonCho++;
            tk.tongCanThu += hd.tinhTongTien();
        }
        return tk;
    }
}
