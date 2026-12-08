package business;

import dao.*;
import entity.*;
import enums.*;
import util.*;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.MemoryCacheImageOutputStream;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public class BaoCaoBusiness {

    private final HoaDonDAO hoaDonDAO = new HoaDonDAO();
    private final LichSuHoaDonBusiness thongKeBus = new LichSuHoaDonBusiness();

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
        public final List<DoanhThu> theoThang = new ArrayList<>();
        public final List<HoaDon> danhSachHoaDon = new ArrayList<>();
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

        public double tongTamTinh() {
            return danhSachHoaDon.stream().mapToDouble(HoaDon::tinhTamTinh).sum();
        }

        public double tongGiamGia() {
            return danhSachHoaDon.stream().mapToDouble(HoaDon::tinhTienGiam).sum();
        }
    }

    public BaoCao doanhThu(LocalDate tuNgay, LocalDate denNgay) {
        PhienLamViec.yeuCauVaiTro(VaiTro.CHU_CUA_HANG);
        if (tuNgay != null && denNgay != null && denNgay.isBefore(tuNgay)) {
            throw new BusinessException("Đến ngày phải lớn hơn hoặc bằng Từ ngày");
        }

        boolean hasFullRange = (tuNgay != null && denNgay != null);
        LocalDate queryFrom = tuNgay != null ? tuNgay : LocalDate.of(2000, 1, 1);
        LocalDate queryTo = denNgay != null ? denNgay : LocalDate.now();

        Map<LocalDate, DongNgay> theoNgay = new TreeMap<>();
        if (hasFullRange) {
            for (LocalDate d = tuNgay; !d.isAfter(denNgay); d = d.plusDays(1)) {
                theoNgay.put(d, new DongNgay(d));
            }
        }
        BaoCao bc = new BaoCao(tuNgay, denNgay);

        List<HoaDon> ds = hoaDonDAO.timDaThanhToan(queryFrom.atStartOfDay(), queryTo.plusDays(1).atStartOfDay());
        for (HoaDon hd : ds) {
            if (hd.getNgayLap() == null) continue;
            LocalDate ngayHd = hd.getNgayLap().toLocalDate();
            DongNgay dong = hasFullRange
                    ? theoNgay.get(ngayHd)
                    : theoNgay.computeIfAbsent(ngayHd, DongNgay::new);
            if (dong == null) continue;

            double tam = hd.tinhTamTinh();
            double tong = hd.tinhTongTien();
            double tiLe = tam == 0 ? 0 : tong / tam;
            double sp = 0;
            for (ChiTietHoaDon ct : hd.getChiTiet()) {
                if (ct.getSanPham() != null) sp += ct.tinhThanhTien();
            }
            dong.soHoaDon++;
            dong.sanPham += sp * tiLe;
            dong.spa += (tam - sp) * tiLe;
            bc.danhSachHoaDon.add(hd);
            if (hd.getPhuongThucTT() != null) {
                bc.theoPhuongThuc.merge(hd.getPhuongThucTT(), tong, Double::sum);
            }
        }
        bc.danhSachHoaDon.sort(Comparator.comparing(
                (HoaDon h) -> h.getNgayLap() == null ? LocalDateTime.MIN : h.getNgayLap()
        ).reversed());
        bc.cacNgay.addAll(theoNgay.values());
        bc.theoThang.addAll(LichSuHoaDonBusiness.tongHopDoanhThuTheoThang(bc.danhSachHoaDon));
        return bc;
    }

    public List<DoanhThu> doanhThuTheoThang(LocalDate tuNgay, LocalDate denNgay) {
        return doanhThu(tuNgay, denNgay).theoThang;
    }

    public LichSuHoaDonBusiness.ThongKeLoiNhuan loiNhuan(LocalDate tuNgay, LocalDate denNgay, String tuKhoa) {
        PhienLamViec.yeuCauVaiTro(VaiTro.CHU_CUA_HANG);
        return thongKeBus.thongKeLoiNhuanTheoHoaDon(tuNgay, denNgay, tuKhoa);
    }

    /** Xuất báo cáo doanh thu ra file CSV (mở được bằng Excel, mã hóa UTF-8 có BOM). */
    public void xuatCsv(BaoCao bc, Path file) {
        PhienLamViec.yeuCauVaiTro(VaiTro.CHU_CUA_HANG);
        try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writer.write('\ufeff');
            writer.write("Ngày,Số hóa đơn,Doanh thu sản phẩm,Doanh thu Spa,Tổng doanh thu\n");
            for (DongNgay dongNgay : bc.cacNgay) {
                writer.write(String.format("%s,%d,%.0f,%.0f,%.0f%n", dongNgay.ngay, dongNgay.soHoaDon, dongNgay.sanPham, dongNgay.spa, dongNgay.tong()));
            }
            writer.write(String.format("Tổng cộng,%d,%.0f,%.0f,%.0f%n", bc.tongHoaDon(), bc.tongSanPham(), bc.tongSpa(), bc.tongDoanhThu()));
        } catch (IOException e) {
            throw new BusinessException("Không ghi được file: " + e.getMessage(), e);
        }
    }

    /** Xuất báo cáo doanh thu đã lọc ra file PDF chuẩn A4 (hỗ trợ đầy đủ tiếng Việt). */
    public void xuatPdfDoanhThu(BaoCao bc, Path file) {
        PhienLamViec.yeuCauVaiTro(VaiTro.CHU_CUA_HANG);
        if (bc == null) {
            throw new BusinessException("Chưa có dữ liệu báo cáo doanh thu để xuất PDF");
        }
        DateTimeFormatter dFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter dtFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        PdfReportBuilder pdf = new PdfReportBuilder(
                "BÁO CÁO DOANH THU",
                "Kỳ báo cáo: " + formatPeriod(bc.tuNgay, bc.denNgay, dFmt),
                null
        );

        pdf.addKpiRow(new String[][]{
                {"Số hóa đơn", String.valueOf(bc.tongHoaDon()), "normal"},
                {"Doanh thu sản phẩm", Tien.dinhDang(bc.tongSanPham()), "normal"},
                {"Doanh thu Spa", Tien.dinhDang(bc.tongSpa()), "normal"},
                {"Tổng doanh thu", Tien.dinhDang(bc.tongDoanhThu()), "primary"}
        });

        // I. Tổng hợp phương thức thanh toán
        if (!bc.theoPhuongThuc.isEmpty()) {
            pdf.addSectionTitle("I. TỔNG HỢP THEO PHƯƠNG THỨC THANH TOÁN");
            List<String[]> ptRows = new ArrayList<>();
            double tong = bc.tongDoanhThu();
            for (Map.Entry<PhuongThucThanhToan, Double> e : bc.theoPhuongThuc.entrySet()) {
                double pct = tong > 0 ? (e.getValue() / tong) * 100.0 : 0.0;
                ptRows.add(new String[]{
                        String.valueOf(e.getKey()),
                        Tien.dinhDang(e.getValue()),
                        String.format(Locale.US, "%.1f%%", pct)
                });
            }
            pdf.addTable(
                    new String[]{"Phương thức thanh toán", "Doanh thu", "Tỷ trọng"},
                    new double[]{0.50, 0.32, 0.18},
                    new int[]{0, 2, 2},
                    ptRows,
                    new String[]{"TỔNG CỘNG", Tien.dinhDang(tong), "100.0%"}
            );
        }

        // II. Tổng hợp doanh thu theo tháng (entity.DoanhThu)
        if (!bc.theoThang.isEmpty()) {
            addMonthlyDoanhThuSection(pdf, "II. TỔNG HỢP DOANH THU THEO THÁNG", bc.theoThang);
        }

        // III. Doanh thu theo từng ngày
        pdf.addSectionTitle("III. DOANH THU THEO TỪNG NGÀY");
        List<String[]> dayRows = new ArrayList<>();
        for (DongNgay d : bc.cacNgay) {
            dayRows.add(new String[]{
                    d.ngay.format(dFmt),
                    String.valueOf(d.soHoaDon),
                    Tien.dinhDang(d.sanPham),
                    Tien.dinhDang(d.spa),
                    Tien.dinhDang(d.tong())
            });
        }
        pdf.addTable(
                new String[]{"Ngày", "Số HĐ", "Doanh thu sản phẩm", "Doanh thu Spa", "Tổng doanh thu"},
                new double[]{0.18, 0.12, 0.24, 0.22, 0.24},
                new int[]{0, 2, 2, 2, 2},
                dayRows,
                new String[]{
                        "TỔNG CỘNG",
                        String.valueOf(bc.tongHoaDon()),
                        Tien.dinhDang(bc.tongSanPham()),
                        Tien.dinhDang(bc.tongSpa()),
                        Tien.dinhDang(bc.tongDoanhThu())
                }
        );

        // IV. Danh sách hóa đơn trong kỳ
        pdf.addSectionTitle("IV. DANH SÁCH HÓA ĐƠN TRONG KỲ (" + bc.danhSachHoaDon.size() + " hóa đơn)");
        List<String[]> invRows = new ArrayList<>();
        for (HoaDon hd : bc.danhSachHoaDon) {
            double giam = hd.tinhTienGiam();
            invRows.add(new String[]{
                    hd.getMaHD(),
                    hd.getNgayLap() == null ? "-" : hd.getNgayLap().format(dtFmt),
                    hd.getKhachHang() == null ? "Khách lẻ" : hd.getKhachHang().getHoTen(),
                    hd.getNhanVien() == null ? "-" : hd.getNhanVien().getHoTen(),
                    Tien.dinhDang(hd.tinhTamTinh()),
                    giam > 0 ? "-" + Tien.dinhDang(giam) : "0 đ",
                    Tien.dinhDang(hd.tinhTongTien()),
                    hd.getPhuongThucTT() == null ? "-" : hd.getPhuongThucTT().toString()
            });
        }
        pdf.addTable(
                new String[]{"Mã HĐ", "Ngày lập", "Khách hàng", "Nhân viên", "Tạm tính", "Giảm giá", "Doanh thu", "Thanh toán"},
                new double[]{0.09, 0.14, 0.16, 0.15, 0.12, 0.10, 0.13, 0.11},
                new int[]{0, 0, 0, 0, 2, 2, 2, 0},
                invRows,
                new String[]{
                        "TỔNG",
                        bc.danhSachHoaDon.size() + " HĐ",
                        "",
                        "",
                        Tien.dinhDang(bc.tongTamTinh()),
                        bc.tongGiamGia() > 0 ? "-" + Tien.dinhDang(bc.tongGiamGia()) : "0 đ",
                        Tien.dinhDang(bc.tongDoanhThu()),
                        ""
                }
        );

        pdf.addSignatureBlock();
        pdf.save(file);
    }

    /** Xuất báo cáo lợi nhuận đã lọc ra file PDF chuẩn A4 (hỗ trợ đầy đủ tiếng Việt). */
    public void xuatPdfLoiNhuan(LichSuHoaDonBusiness.ThongKeLoiNhuan ln, String tuKhoa, Path file) {
        PhienLamViec.yeuCauVaiTro(VaiTro.CHU_CUA_HANG);
        if (ln == null) {
            throw new BusinessException("Chưa có dữ liệu báo cáo lợi nhuận để xuất PDF");
        }
        DateTimeFormatter dFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter dtFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        String filterNote = (tuKhoa != null && !tuKhoa.isBlank()) ? "Từ khóa lọc: \"" + tuKhoa.trim() + "\"" : null;
        PdfReportBuilder pdf = new PdfReportBuilder(
                "BÁO CÁO LỢI NHUẬN",
                "Kỳ báo cáo: " + formatPeriod(ln.tuNgay, ln.denNgay, dFmt),
                filterNote
        );

        pdf.addKpiRow(new String[][]{
                {"Số hóa đơn", String.valueOf(ln.soHoaDon()), "normal"},
                {"Tổng doanh thu", Tien.dinhDang(ln.tongDoanhThu), "normal"},
                {"Tổng giá vốn", Tien.dinhDang(ln.tongGiaVon), "muted"},
                {
                        "Tổng lợi nhuận",
                        formatSigned(ln.tongLoiNhuan) + " (" + String.format(Locale.US, "%.1f%%", ln.tySuat) + ")",
                        ln.tongLoiNhuan < 0 ? "danger" : "primary"
                }
        });

        // I. Tổng hợp doanh thu & lợi nhuận theo tháng (entity.DoanhThu)
        if (!ln.theoThang.isEmpty()) {
            addMonthlyDoanhThuSection(pdf, "I. TỔNG HỢP DOANH THU & LỢI NHUẬN THEO THÁNG", ln.theoThang);
        }

        // II. Thống kê lợi nhuận theo từng hóa đơn
        pdf.addSectionTitle("II. THỐNG KÊ LỢI NHUẬN THEO TỪNG HÓA ĐƠN (" + ln.soHoaDon() + " hóa đơn)");
        List<String[]> invRows = new ArrayList<>();
        for (LichSuHoaDonBusiness.DongLoiNhuan row : ln.danhSach) {
            HoaDon hd = row.hoaDon;
            invRows.add(new String[]{
                    hd.getMaHD(),
                    hd.getNgayLap() == null ? "-" : hd.getNgayLap().format(dtFmt),
                    hd.getKhachHang() == null ? "Khách lẻ" : hd.getKhachHang().getHoTen(),
                    hd.getNhanVien() == null ? "-" : hd.getNhanVien().getHoTen(),
                    Tien.dinhDang(row.doanhThu),
                    Tien.dinhDang(row.giaVon),
                    formatSigned(row.loiNhuan),
                    String.format(Locale.US, "%.1f%%", row.tySuat)
            });
        }
        pdf.addTable(
                new String[]{"Mã HĐ", "Ngày lập", "Khách hàng", "Nhân viên", "Doanh thu", "Giá vốn", "Lợi nhuận", "Tỷ suất"},
                new double[]{0.09, 0.14, 0.16, 0.15, 0.13, 0.12, 0.13, 0.08},
                new int[]{0, 0, 0, 0, 2, 2, 2, 2},
                invRows,
                new String[]{
                        "TỔNG",
                        ln.soHoaDon() + " HĐ",
                        "",
                        "",
                        Tien.dinhDang(ln.tongDoanhThu),
                        Tien.dinhDang(ln.tongGiaVon),
                        formatSigned(ln.tongLoiNhuan),
                        String.format(Locale.US, "%.1f%%", ln.tySuat)
                }
        );

        // II. Chi tiết lợi nhuận theo sản phẩm / dịch vụ
        List<String[]> detailRows = new ArrayList<>();
        for (LichSuHoaDonBusiness.DongLoiNhuan row : ln.danhSach) {
            HoaDon hd = row.hoaDon;
            for (ChiTietHoaDon ct : hd.getChiTiet()) {
                double thuDong = LichSuHoaDonBusiness.tinhDoanhThuThucDong(hd, ct);
                double vonDong = LichSuHoaDonBusiness.tinhGiaVonDong(ct);
                double lnDong = thuDong - vonDong;
                detailRows.add(new String[]{
                        hd.getMaHD(),
                        ct.getTen(),
                        String.valueOf(ct.getSoLuong()),
                        Tien.dinhDang(thuDong),
                        Tien.dinhDang(vonDong),
                        formatSigned(lnDong)
                });
            }
        }
        pdf.addSectionTitle("III. CHI TIẾT LỢI NHUẬN THEO SẢN PHẨM / DỊCH VỤ (" + detailRows.size() + " dòng)");
        pdf.addTable(
                new String[]{"Mã HĐ", "Sản phẩm / Dịch vụ", "SL", "Doanh thu", "Giá vốn", "Lợi nhuận"},
                new double[]{0.11, 0.37, 0.07, 0.15, 0.15, 0.15},
                new int[]{0, 0, 2, 2, 2, 2},
                detailRows,
                new String[]{
                        "TỔNG",
                        detailRows.size() + " mục",
                        "",
                        Tien.dinhDang(ln.tongDoanhThu),
                        Tien.dinhDang(ln.tongGiaVon),
                        formatSigned(ln.tongLoiNhuan)
                }
        );

        pdf.addSignatureBlock();
        pdf.save(file);
    }

    private static void addMonthlyDoanhThuSection(PdfReportBuilder pdf, String sectionTitle, List<DoanhThu> months) {
        pdf.addSectionTitle(sectionTitle);
        List<String[]> rows = new ArrayList<>();
        int sumHd = 0;
        double sumRev = 0;
        double sumCost = 0;
        for (DoanhThu dt : months) {
            int hd = dt.tinhSoHoaDon();
            double rev = dt.tinhTongDoanhThu();
            double cost = dt.getChiPhi();
            double prof = dt.tinhLoiNhuan();
            sumHd += hd;
            sumRev += rev;
            sumCost += cost;
            rows.add(new String[]{
                    dt.getMaDT(),
                    String.format(Locale.US, "%02d/%04d", dt.getThang(), dt.getNam()),
                    String.valueOf(hd),
                    Tien.dinhDang(rev),
                    Tien.dinhDang(cost),
                    formatSigned(prof),
                    String.format(Locale.US, "%.1f%%", dt.tinhTySuatLoiNhuan())
            });
        }
        double sumProf = sumRev - sumCost;
        double sumMargin = sumRev > 0 ? (sumProf / sumRev) * 100.0 : 0.0;
        pdf.addTable(
                new String[]{"Mã DT", "Tháng/Năm", "Số HĐ", "Doanh thu", "Chi phí (Giá vốn)", "Lợi nhuận", "Tỷ suất"},
                new double[]{0.14, 0.13, 0.09, 0.18, 0.18, 0.18, 0.10},
                new int[]{0, 0, 2, 2, 2, 2, 2},
                rows,
                new String[]{
                        "TỔNG CỘNG",
                        months.size() + " tháng",
                        String.valueOf(sumHd),
                        Tien.dinhDang(sumRev),
                        Tien.dinhDang(sumCost),
                        formatSigned(sumProf),
                        String.format(Locale.US, "%.1f%%", sumMargin)
                }
        );
    }

    private static String formatPeriod(LocalDate tuNgay, LocalDate denNgay, DateTimeFormatter dFmt) {
        if (tuNgay == null && denNgay == null) {
            return "Tất cả thời gian";
        }
        if (tuNgay != null && denNgay != null) {
            return tuNgay.format(dFmt) + "  đến  " + denNgay.format(dFmt);
        }
        if (tuNgay != null) {
            return "Từ " + tuNgay.format(dFmt) + " đến nay";
        }
        return "Đến " + denNgay.format(dFmt);
    }

    private static String formatSigned(double amount) {
        if (amount < 0) return "-" + Tien.dinhDang(Math.abs(amount));
        return Tien.dinhDang(amount);
    }

    // ==================== PURE-JAVA A4 PDF GENERATOR ====================

    private static final class PdfReportBuilder {
        // A4 at 150 DPI: 1240 x 1754 px -> crisp text & tables, full Vietnamese Unicode via Java2D
        private static final int PAGE_W = 1240;
        private static final int PAGE_H = 1754;
        private static final int MARGIN_X = 64;
        private static final int MARGIN_TOP = 60;
        private static final int MARGIN_BOTTOM = 72;
        private static final int CONTENT_W = PAGE_W - MARGIN_X * 2;

        private static final Color PRIMARY = new Color(20, 150, 130);
        private static final Color PRIMARY_DARK = new Color(13, 115, 101);
        private static final Color DANGER = new Color(192, 57, 43);
        private static final Color TEXT = new Color(34, 46, 58);
        private static final Color MUTED = new Color(112, 126, 140);
        private static final Color BORDER = new Color(215, 224, 230);
        private static final Color HEADER_BG = new Color(235, 244, 243);
        private static final Color ALT_ROW = new Color(248, 250, 251);
        private static final Color TOTAL_BG = new Color(224, 242, 238);

        private final List<BufferedImage> pages = new ArrayList<>();
        private final String reportTitle;
        private final String periodLine;
        private Graphics2D g;
        private int cursorY;

        PdfReportBuilder(String reportTitle, String periodLine, String extraFilterLine) {
            this.reportTitle = reportTitle;
            this.periodLine = periodLine;
            startNewPage(true, extraFilterLine);
        }

        private void startNewPage(boolean firstPage, String extraFilterLine) {
            if (g != null) {
                g.dispose();
            }
            BufferedImage img = new BufferedImage(PAGE_W, PAGE_H, BufferedImage.TYPE_INT_RGB);
            pages.add(img);
            g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            g.setColor(Color.WHITE);
            g.fillRect(0, 0, PAGE_W, PAGE_H);

            if (firstPage) {
                // Header banner
                g.setPaint(new GradientPaint(MARGIN_X, MARGIN_TOP, PRIMARY_DARK, MARGIN_X + CONTENT_W, MARGIN_TOP, PRIMARY));
                g.fill(new RoundRectangle2D.Double(MARGIN_X, MARGIN_TOP, CONTENT_W, 118, 14, 14));

                g.setColor(Color.WHITE);
                g.setFont(new Font("Segoe UI", Font.BOLD, 16));
                g.drawString("PIOX PET SHOP & CARE", MARGIN_X + 24, MARGIN_TOP + 34);

                g.setFont(new Font("Segoe UI", Font.BOLD, 30));
                g.drawString(reportTitle, MARGIN_X + 24, MARGIN_TOP + 76);

                g.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                g.setColor(new Color(220, 248, 242));
                g.drawString(periodLine, MARGIN_X + 24, MARGIN_TOP + 102);

                String exportedAt = "Ngày xuất: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
                String author = "Người lập: " + PhienLamViec.tenHienThi();
                g.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                FontMetrics fmRight = g.getFontMetrics();
                g.setColor(Color.WHITE);
                g.drawString(exportedAt, MARGIN_X + CONTENT_W - 24 - fmRight.stringWidth(exportedAt), MARGIN_TOP + 38);
                g.drawString(author, MARGIN_X + CONTENT_W - 24 - fmRight.stringWidth(author), MARGIN_TOP + 60);
                if (extraFilterLine != null && !extraFilterLine.isBlank()) {
                    g.setColor(new Color(255, 245, 200));
                    g.drawString(extraFilterLine, MARGIN_X + CONTENT_W - 24 - fmRight.stringWidth(extraFilterLine), MARGIN_TOP + 86);
                }

                cursorY = MARGIN_TOP + 140;
            } else {
                // Continuation compact header
                g.setFont(new Font("Segoe UI", Font.BOLD, 13));
                g.setColor(PRIMARY_DARK);
                g.drawString("PIOX PET SHOP & CARE  —  " + reportTitle, MARGIN_X, MARGIN_TOP + 16);
                g.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                g.setColor(MUTED);
                FontMetrics fm = g.getFontMetrics();
                g.drawString(periodLine, MARGIN_X + CONTENT_W - fm.stringWidth(periodLine), MARGIN_TOP + 16);
                g.setColor(BORDER);
                g.drawLine(MARGIN_X, MARGIN_TOP + 26, MARGIN_X + CONTENT_W, MARGIN_TOP + 26);
                cursorY = MARGIN_TOP + 46;
            }
        }

        private void ensureSpace(int neededHeight) {
            if (cursorY + neededHeight > PAGE_H - MARGIN_BOTTOM) {
                startNewPage(false, null);
            }
        }

        void addKpiRow(String[][] items) {
            int boxH = 82;
            ensureSpace(boxH + 16);
            int gap = 14;
            int count = items.length;
            int boxW = (CONTENT_W - gap * (count - 1)) / count;

            for (int i = 0; i < count; i++) {
                int x = MARGIN_X + i * (boxW + gap);
                g.setColor(new Color(248, 251, 251));
                g.fill(new RoundRectangle2D.Double(x, cursorY, boxW, boxH, 10, 10));
                g.setColor(BORDER);
                g.draw(new RoundRectangle2D.Double(x, cursorY, boxW, boxH, 10, 10));

                g.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                g.setColor(MUTED);
                g.drawString(items[i][0], x + 16, cursorY + 28);

                Color valColor = TEXT;
                if ("primary".equals(items[i][2])) valColor = PRIMARY_DARK;
                else if ("danger".equals(items[i][2])) valColor = DANGER;
                else if ("muted".equals(items[i][2])) valColor = MUTED;

                g.setColor(valColor);
                Font valFont = new Font("Segoe UI", Font.BOLD, 20);
                g.setFont(valFont);
                String valText = items[i][1];
                if (g.getFontMetrics().stringWidth(valText) > boxW - 28) {
                    g.setFont(new Font("Segoe UI", Font.BOLD, 16));
                }
                g.drawString(truncate(g, valText, boxW - 28), x + 16, cursorY + 62);
            }
            cursorY += boxH + 24;
        }

        void addSectionTitle(String title) {
            ensureSpace(50);
            g.setFont(new Font("Segoe UI", Font.BOLD, 16));
            g.setColor(PRIMARY_DARK);
            g.drawString(title, MARGIN_X, cursorY + 18);
            g.setColor(PRIMARY);
            g.fillRect(MARGIN_X, cursorY + 26, 48, 3);
            cursorY += 40;
        }

        void addTable(String[] headers, double[] weights, int[] aligns, List<String[]> rows, String[] totalRow) {
            int headerH = 34;
            int rowH = 30;
            int[] colW = new int[weights.length];
            int used = 0;
            for (int i = 0; i < weights.length; i++) {
                colW[i] = (i == weights.length - 1) ? (CONTENT_W - used) : (int) Math.round(CONTENT_W * weights[i]);
                used += colW[i];
            }

            ensureSpace(headerH + rowH * 2);
            drawTableHeader(headers, colW, aligns, headerH);

            if (rows.isEmpty()) {
                g.setColor(Color.WHITE);
                g.fillRect(MARGIN_X, cursorY, CONTENT_W, rowH);
                g.setColor(BORDER);
                g.drawRect(MARGIN_X, cursorY, CONTENT_W, rowH);
                g.setFont(new Font("Segoe UI", Font.ITALIC, 13));
                g.setColor(MUTED);
                String empty = "Không có dữ liệu trong khoảng thời gian đã chọn";
                FontMetrics fm = g.getFontMetrics();
                g.drawString(empty, MARGIN_X + (CONTENT_W - fm.stringWidth(empty)) / 2, cursorY + 20);
                cursorY += rowH;
            } else {
                for (int r = 0; r < rows.size(); r++) {
                    if (cursorY + rowH > PAGE_H - MARGIN_BOTTOM) {
                        startNewPage(false, null);
                        drawTableHeader(headers, colW, aligns, headerH);
                    }
                    String[] row = rows.get(r);
                    g.setColor(r % 2 == 1 ? ALT_ROW : Color.WHITE);
                    g.fillRect(MARGIN_X, cursorY, CONTENT_W, rowH);
                    g.setColor(BORDER);
                    g.drawLine(MARGIN_X, cursorY + rowH, MARGIN_X + CONTENT_W, cursorY + rowH);
                    g.drawLine(MARGIN_X, cursorY, MARGIN_X, cursorY + rowH);
                    g.drawLine(MARGIN_X + CONTENT_W, cursorY, MARGIN_X + CONTENT_W, cursorY + rowH);

                    drawRowCells(row, colW, aligns, rowH, false);
                    cursorY += rowH;
                }
            }

            if (totalRow != null) {
                if (cursorY + headerH > PAGE_H - MARGIN_BOTTOM) {
                    startNewPage(false, null);
                    drawTableHeader(headers, colW, aligns, headerH);
                }
                g.setColor(TOTAL_BG);
                g.fillRect(MARGIN_X, cursorY, CONTENT_W, headerH);
                g.setColor(PRIMARY);
                g.drawRect(MARGIN_X, cursorY, CONTENT_W, headerH);
                drawRowCells(totalRow, colW, aligns, headerH, true);
                cursorY += headerH;
            }

            cursorY += 22;
        }

        private void drawTableHeader(String[] headers, int[] colW, int[] aligns, int headerH) {
            g.setColor(HEADER_BG);
            g.fillRect(MARGIN_X, cursorY, CONTENT_W, headerH);
            g.setColor(BORDER);
            g.drawRect(MARGIN_X, cursorY, CONTENT_W, headerH);

            g.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g.setColor(TEXT);
            FontMetrics fm = g.getFontMetrics();
            int x = MARGIN_X;
            for (int i = 0; i < headers.length; i++) {
                String txt = truncate(g, headers[i], colW[i] - 12);
                int tx = aligns[i] == 2 ? (x + colW[i] - 8 - fm.stringWidth(txt)) : (x + 8);
                g.drawString(txt, tx, cursorY + (headerH + fm.getAscent() - fm.getDescent()) / 2);
                x += colW[i];
            }
            cursorY += headerH;
        }

        private void drawRowCells(String[] row, int[] colW, int[] aligns, int rowH, boolean bold) {
            g.setFont(new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, 12));
            FontMetrics fm = g.getFontMetrics();
            int x = MARGIN_X;
            for (int i = 0; i < row.length && i < colW.length; i++) {
                String txt = row[i] == null ? "" : row[i];
                txt = truncate(g, txt, colW[i] - 12);
                if (bold) {
                    g.setColor(txt.startsWith("-") ? DANGER : PRIMARY_DARK);
                } else {
                    g.setColor(TEXT);
                }
                int tx = aligns[i] == 2 ? (x + colW[i] - 8 - fm.stringWidth(txt)) : (x + 8);
                g.drawString(txt, tx, cursorY + (rowH + fm.getAscent() - fm.getDescent()) / 2);
                x += colW[i];
            }
        }

        void addSignatureBlock() {
            ensureSpace(130);
            cursorY += 12;
            LocalDate now = LocalDate.now();
            String dateStr = "Ngày " + now.getDayOfMonth() + " tháng " + now.getMonthValue() + " năm " + now.getYear();

            int leftCenter = MARGIN_X + CONTENT_W / 4;
            int rightCenter = MARGIN_X + (CONTENT_W * 3) / 4;

            g.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            g.setColor(MUTED);
            FontMetrics fmItalic = g.getFontMetrics();
            g.drawString(dateStr, rightCenter - fmItalic.stringWidth(dateStr) / 2, cursorY + 14);

            g.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g.setColor(TEXT);
            FontMetrics fmBold = g.getFontMetrics();
            String leftTitle = "NGƯỜI LẬP BÁO CÁO";
            String rightTitle = "CHỦ CỬA HÀNG";
            g.drawString(leftTitle, leftCenter - fmBold.stringWidth(leftTitle) / 2, cursorY + 40);
            g.drawString(rightTitle, rightCenter - fmBold.stringWidth(rightTitle) / 2, cursorY + 40);

            g.setFont(new Font("Segoe UI", Font.ITALIC, 12));
            g.setColor(MUTED);
            String note = "(Ký và ghi rõ họ tên)";
            g.drawString(note, leftCenter - fmItalic.stringWidth(note) / 2, cursorY + 60);
            g.drawString(note, rightCenter - fmItalic.stringWidth(note) / 2, cursorY + 60);

            g.setFont(new Font("Segoe UI", Font.BOLD, 13));
            g.setColor(TEXT);
            String signer = PhienLamViec.tenHienThi();
            g.drawString(signer, leftCenter - fmBold.stringWidth(signer) / 2, cursorY + 118);
        }

        private String truncate(Graphics2D g2, String text, int maxW) {
            if (text == null) return "";
            FontMetrics fm = g2.getFontMetrics();
            if (fm.stringWidth(text) <= maxW) return text;
            String ellipsis = "...";
            int ellW = fm.stringWidth(ellipsis);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < text.length(); i++) {
                char c = text.charAt(i);
                if (fm.stringWidth(sb.toString() + c) + ellW > maxW) break;
                sb.append(c);
            }
            return sb.append(ellipsis).toString();
        }

        void save(Path file) {
            if (g != null) {
                g.dispose();
                g = null;
            }
            // Stamp page numbers on every page
            int total = pages.size();
            for (int i = 0; i < total; i++) {
                Graphics2D fg = pages.get(i).createGraphics();
                fg.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                fg.setColor(BORDER);
                fg.drawLine(MARGIN_X, PAGE_H - 46, MARGIN_X + CONTENT_W, PAGE_H - 46);
                fg.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                fg.setColor(MUTED);
                fg.drawString("PIOX Pet Shop & Care — Hệ thống quản lý bán hàng & dịch vụ Spa", MARGIN_X, PAGE_H - 26);
                String pageLabel = "Trang " + (i + 1) + " / " + total;
                FontMetrics fm = fg.getFontMetrics();
                fg.drawString(pageLabel, MARGIN_X + CONTENT_W - fm.stringWidth(pageLabel), PAGE_H - 26);
                fg.dispose();
            }

            try {
                writePdfDocument(pages, file);
            } catch (IOException e) {
                throw new BusinessException("Không xuất được file PDF: " + e.getMessage(), e);
            }
        }

        private static byte[] encodeJpeg(BufferedImage img) throws IOException {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpeg");
            if (!writers.hasNext()) {
                ImageIO.write(img, "jpeg", baos);
                return baos.toByteArray();
            }
            ImageWriter writer = writers.next();
            try (MemoryCacheImageOutputStream mcios = new MemoryCacheImageOutputStream(baos)) {
                writer.setOutput(mcios);
                ImageWriteParam param = writer.getDefaultWriteParam();
                param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                param.setCompressionQuality(0.92f);
                writer.write(null, new IIOImage(img, null, null), param);
            } finally {
                writer.dispose();
            }
            return baos.toByteArray();
        }

        private static void writePdfDocument(List<BufferedImage> pageImages, Path file) throws IOException {
            List<byte[]> jpegs = new ArrayList<>(pageImages.size());
            for (BufferedImage img : pageImages) {
                jpegs.add(encodeJpeg(img));
            }

            // PDF object numbering:
            // 1: Catalog
            // 2: Pages
            // For page i (0..n-1):
            //   imgObj = 3 + i*3
            //   contentObj = 4 + i*3
            //   pageObj = 5 + i*3
            int n = jpegs.size();
            int totalObjects = 2 + n * 3;
            long[] offsets = new long[totalObjects + 1];

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            writeAscii(out, "%PDF-1.4\n%\u00e2\u00e3\u00cf\u00d3\n");

            // 1: Catalog
            offsets[1] = out.size();
            writeAscii(out, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

            // 2: Pages
            offsets[2] = out.size();
            StringBuilder kids = new StringBuilder();
            for (int i = 0; i < n; i++) {
                kids.append(5 + i * 3).append(" 0 R ");
            }
            writeAscii(out, "2 0 obj\n<< /Type /Pages /Kids [ " + kids + "] /Count " + n + " >>\nendobj\n");

            // A4 media box in points (72 DPI): 595.28 x 841.89
            String mediaBox = "[0 0 595.28 841.89]";
            byte[] contentBytes = "q\n595.28 0 0 841.89 0 0 cm\n/Im0 Do\nQ\n".getBytes(StandardCharsets.US_ASCII);

            for (int i = 0; i < n; i++) {
                int imgObj = 3 + i * 3;
                int contentObj = 4 + i * 3;
                int pageObj = 5 + i * 3;
                byte[] jpg = jpegs.get(i);

                offsets[imgObj] = out.size();
                writeAscii(out, imgObj + " 0 obj\n<< /Type /XObject /Subtype /Image /Width " + PAGE_W
                        + " /Height " + PAGE_H
                        + " /ColorSpace /DeviceRGB /BitsPerComponent 8 /Filter /DCTDecode /Length "
                        + jpg.length + " >>\nstream\n");
                out.write(jpg);
                writeAscii(out, "\nendstream\nendobj\n");

                offsets[contentObj] = out.size();
                writeAscii(out, contentObj + " 0 obj\n<< /Length " + contentBytes.length + " >>\nstream\n");
                out.write(contentBytes);
                writeAscii(out, "endstream\nendobj\n");

                offsets[pageObj] = out.size();
                writeAscii(out, pageObj + " 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox " + mediaBox
                        + " /Resources << /XObject << /Im0 " + imgObj + " 0 R >> >> /Contents "
                        + contentObj + " 0 R >>\nendobj\n");
            }

            long xrefStart = out.size();
            writeAscii(out, "xref\n0 " + (totalObjects + 1) + "\n");
            writeAscii(out, "0000000000 65535 f \n");
            for (int obj = 1; obj <= totalObjects; obj++) {
                writeAscii(out, String.format(Locale.US, "%010d 00000 n \n", offsets[obj]));
            }
            writeAscii(out, "trailer\n<< /Size " + (totalObjects + 1) + " /Root 1 0 R >>\n");
            writeAscii(out, "startxref\n" + xrefStart + "\n%%EOF\n");

            try (OutputStream fos = Files.newOutputStream(file)) {
                out.writeTo(fos);
            }
        }

        private static void writeAscii(ByteArrayOutputStream out, String s) throws IOException {
            out.write(s.getBytes(StandardCharsets.ISO_8859_1));
        }
    }
}
