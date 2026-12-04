package business;

import dao.*;
import entity.*;
import enums.*;
import util.*;
import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class BaoCaoBusiness {

    private final HoaDonDAO hoaDonDAO = new HoaDonDAO();

 
    public static final class DongNgay {
        public final LocalDate ngay;
        public int soHoaDon;
        public double sanPham;
        public double spa;

        DongNgay(LocalDate ngay) {
            this.ngay = ngay;
        }

        public double tong() {
            return sanPham + spa;
        }
    }

    public static final class BaoCao {
        public final LocalDate tuNgay;
        public final LocalDate denNgay;
        public final List<DongNgay> cacNgay = new ArrayList<>();
        public final Map<PhuongThucThanhToan, Double> theoPhuongThuc = new EnumMap<>(PhuongThucThanhToan.class);

        BaoCao(LocalDate tuNgay, LocalDate denNgay) {
            this.tuNgay = tuNgay;
            this.denNgay = denNgay;
        }

        public int tongHoaDon() {
            return cacNgay.stream().mapToInt(d -> d.soHoaDon).sum();
        }

        public double tongSanPham() {
            return cacNgay.stream().mapToDouble(d -> d.sanPham).sum();
        }

        public double tongSpa() {
            return cacNgay.stream().mapToDouble(d -> d.spa).sum();
        }

        public double tongDoanhThu() {
            return tongSanPham() + tongSpa();
        }
    }


    public BaoCao doanhThu(LocalDate tuNgay, LocalDate denNgay) {
        PhienLamViec.yeuCauVaiTro(VaiTro.CHU_CUA_HANG);
        if (tuNgay == null || denNgay == null) throw new BusinessException("Vui lòng chọn khoảng thời gian");
        if (denNgay.isBefore(tuNgay)) throw new BusinessException("Đến ngày phải lớn hơn hoặc bằng Từ ngày");

        Map<LocalDate, DongNgay> theoNgay = new TreeMap<>();
        for (LocalDate d = tuNgay; !d.isAfter(denNgay); d = d.plusDays(1)) theoNgay.put(d, new DongNgay(d));
        BaoCao bc = new BaoCao(tuNgay, denNgay);

        for (HoaDon hd : hoaDonDAO.timDaThanhToan(tuNgay.atStartOfDay(), denNgay.plusDays(1).atStartOfDay())) {
            double tam = hd.tinhTamTinh();
            double tong = hd.tinhTongTien();
            double tiLe = tam == 0 ? 0 : tong / tam;
            double sp = 0;
            for (ChiTietHoaDon ct : hd.getChiTiet()) if (ct.getSanPham() != null) sp += ct.tinhThanhTien();
            DongNgay dong = theoNgay.get(hd.getNgayLap().toLocalDate());
            dong.soHoaDon++;
            dong.sanPham += sp * tiLe;
            dong.spa += (tam - sp) * tiLe;
            bc.theoPhuongThuc.merge(hd.getPhuongThucTT(), tong, Double::sum);
        }
        bc.cacNgay.addAll(theoNgay.values());
        return bc;
    }

    /** Xuất báo cáo ra file CSV (mở được bằng Excel, mã hóa UTF-8 có BOM). */
    public void xuatCsv(BaoCao bc, Path file) {
        PhienLamViec.yeuCauVaiTro(VaiTro.CHU_CUA_HANG);
        try (Writer w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            w.write('\ufeff');
            w.write("Ngày,Số hóa đơn,Doanh thu sản phẩm,Doanh thu Spa,Tổng doanh thu\n");
            for (DongNgay d : bc.cacNgay) {
                w.write(String.format("%s,%d,%.0f,%.0f,%.0f%n", d.ngay, d.soHoaDon, d.sanPham, d.spa, d.tong()));
            }
            w.write(String.format("Tổng cộng,%d,%.0f,%.0f,%.0f%n", bc.tongHoaDon(), bc.tongSanPham(), bc.tongSpa(), bc.tongDoanhThu()));
        } catch (IOException e) {
            throw new BusinessException("Không ghi được file: " + e.getMessage(), e);
        }
    }
}
