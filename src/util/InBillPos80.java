package util;

import entity.ChiTietHoaDon;
import entity.HoaDon;
import entity.KhuyenMai;

import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.image.BufferedImage;
import java.awt.print.Book;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Tiện ích in hóa đơn nhiệt khổ 80mm chuẩn máy in POS-80C (vùng in thực tế 72mm / 576 dots).
 */
public final class InBillPos80 {

    private static final double MM_TO_PT = 72.0 / 25.4;

    /**
     * Khổ giấy cuộn 80mm của driver POS-80C có bề rộng đầu in nhiệt thực tế 72.0mm (204.1pt).
     * Lề 4mm hai bên của cuộn giấy 80mm là lề cứng ngoài đầu in, nên tọa độ X=0 của driver đã là mép đầu in 72mm.
     */
    public static final double HEAD_WIDTH_MM = 72.0;
    /** Lề an toàn trong vùng đầu in 72mm (2mm mỗi bên -> vùng vẽ 68mm = 192.7pt, cân giữa và không bao giờ cắt chữ mép phải). */
    public static final double MARGIN_X_MM = 2.0;
    public static final double MARGIN_TOP_MM = 2.0;
    /** Dư lề dưới để dao cắt tự động của POS-80C cắt gọn dưới chân bill. */
    public static final double MARGIN_BOTTOM_MM = 12.0;

    private static final double PAPER_WIDTH_PT = HEAD_WIDTH_MM * MM_TO_PT;
    private static final double MARGIN_X_PT = MARGIN_X_MM * MM_TO_PT;
    private static final double MARGIN_TOP_PT = MARGIN_TOP_MM * MM_TO_PT;
    private static final double MARGIN_BOTTOM_PT = MARGIN_BOTTOM_MM * MM_TO_PT;
    private static final double PRINTABLE_WIDTH_PT = (HEAD_WIDTH_MM - 2.0 * MARGIN_X_MM) * MM_TO_PT;

    private static final DateTimeFormatter FMT_DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static final Font F_BRAND = new Font(Font.SANS_SERIF, Font.BOLD, 11);
    private static final Font F_TITLE = new Font(Font.SANS_SERIF, Font.BOLD, 9);
    private static final Font F_SUB = new Font(Font.SANS_SERIF, Font.PLAIN, 7);
    private static final Font F_INFO = new Font(Font.SANS_SERIF, Font.PLAIN, 8);
    private static final Font F_INFO_BOLD = new Font(Font.SANS_SERIF, Font.BOLD, 8);
    private static final Font F_ITEM_NAME = new Font(Font.SANS_SERIF, Font.BOLD, 8);
    private static final Font F_ITEM_META = new Font(Font.SANS_SERIF, Font.PLAIN, 8);
    private static final Font F_TOTAL = new Font(Font.SANS_SERIF, Font.BOLD, 10);
    private static final Font F_FOOTER = new Font(Font.SANS_SERIF, Font.ITALIC, 8);

    private static final Stroke DASHED_STROKE = new BasicStroke(
            0.7f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 4f, new float[]{2.5f, 2f}, 0f
    );
    private static final Stroke SOLID_STROKE = new BasicStroke(1.0f);

    private InBillPos80() {
    }

    /**
     * In hóa đơn ra khổ giấy nhiệt 80mm (tự ưu tiên chọn máy in POS-80C nếu có trên máy).
     *
     * @return {@code true} nếu người dùng xác nhận in và lệnh in đã gửi thành công; {@code false} nếu hủy hộp thoại in.
     */
    public static boolean inHoaDon(HoaDon hd) throws PrinterException {
        if (hd == null) {
            throw new IllegalArgumentException("Không có dữ liệu hóa đơn để in.");
        }

        double contentHeightPt = doChieuCaoBill(hd, PRINTABLE_WIDTH_PT);
        double paperHeightPt = Math.max(contentHeightPt + MARGIN_TOP_PT + MARGIN_BOTTOM_PT, 60.0 * MM_TO_PT);

        PrinterJob job = PrinterJob.getPrinterJob();
        String maHD = hd.getMaHD() == null ? "Bill" : hd.getMaHD();
        job.setJobName("PIOX_80mm_" + maHD);

        PrintService pos80 = timMayInPos80();
        if (pos80 != null) {
            try {
                job.setPrintService(pos80);
            } catch (PrinterException ignored) {
                // Nếu driver máy in tạm không sẵn sàng, giữ máy in mặc định của hệ thống
            }
        }

        Printable printable = taoPrintable(hd);
        ganKhoGiay80mm(job, printable, paperHeightPt);

        if (!job.printDialog()) {
            return false;
        }

        // Áp lại chính xác khổ 80mm sau khi đóng printDialog để tránh driver Windows reset về A4/Letter
        ganKhoGiay80mm(job, printable, paperHeightPt);
        job.print();
        return true;
    }

    /** Tìm máy in nhiệt 80mm (ưu tiên đúng tên POS-80C, sau đó POS-80 / XP-80 / 80mm). */
    public static PrintService timMayInPos80() {
        PrintService[] services = PrintServiceLookup.lookupPrintServices(null, null);
        if (services == null || services.length == 0) {
            return null;
        }
        PrintService fallback = null;
        for (PrintService s : services) {
            String name = s.getName() == null ? "" : s.getName().toLowerCase(Locale.ROOT);
            if (name.contains("pos-80c") || name.contains("pos80c")) {
                return s;
            }
            if (fallback == null && (name.contains("pos-80") || name.contains("pos80")
                    || name.contains("xp-80") || name.contains("80mm") || name.contains("80c"))) {
                fallback = s;
            }
        }
        return fallback;
    }

    private static void ganKhoGiay80mm(PrinterJob job, Printable printable, double paperHeightPt) {
        PageFormat pf = job.defaultPage();
        pf.setOrientation(PageFormat.PORTRAIT);

        // Dùng đúng bề rộng đầu in 72mm (204pt) của driver POS-80C và đặt vùng imageable từ (0, 0)
        // để driver Windows không tự cộng thêm lề mặc định 1 inch (72pt) làm lệch sang phải
        double driverW = pf.getWidth();
        double targetW = (driverW > 120.0 && driverW <= 230.0) ? driverW : PAPER_WIDTH_PT;

        Paper paper = new Paper();
        paper.setSize(targetW, paperHeightPt);
        paper.setImageableArea(0.0, 0.0, targetW, paperHeightPt);
        pf.setPaper(paper);

        Book book = new Book();
        book.append(printable, pf);
        job.setPageable(book);
    }

    private static Printable taoPrintable(HoaDon hd) {
        return (Graphics graphics, PageFormat pageFormat, int pageIndex) -> {
            if (pageIndex > 0) {
                return Printable.NO_SUCH_PAGE;
            }
            Graphics2D g2 = (Graphics2D) graphics.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);

                double pageW = pageFormat.getWidth();
                boolean isThermalRoll = pageW <= 240.0;

                double originX;
                double originY;
                double usableWidth;

                if (isThermalRoll) {
                    // Căn chuẩn giữa đầu in nhiệt 72mm: lề trái 2mm, vùng vẽ 68mm -> mép phải cách biên đầu in >= 2mm
                    usableWidth = Math.min(pageW - 2.0 * MARGIN_X_PT, PRINTABLE_WIDTH_PT);
                    originX = Math.max(MARGIN_X_PT, (pageW - usableWidth) / 2.0);
                    originY = MARGIN_TOP_PT;
                } else {
                    // Khi in thử ra A4 / Microsoft Print to PDF vẫn giữ đúng khung bill 80mm gọn gàng
                    originX = Math.max(pageFormat.getImageableX(), 18.0);
                    originY = Math.max(pageFormat.getImageableY(), 18.0);
                    usableWidth = PRINTABLE_WIDTH_PT;
                }

                g2.translate(originX, originY);
                veNoiDungBill(g2, hd, (int) Math.floor(usableWidth), true);
                return Printable.PAGE_EXISTS;
            } finally {
                g2.dispose();
            }
        };
    }

    private static double doChieuCaoBill(HoaDon hd, double widthPt) {
        BufferedImage probe = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = probe.createGraphics();
        try {
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            return veNoiDungBill(g2, hd, (int) Math.floor(widthPt), false);
        } finally {
            g2.dispose();
        }
    }

    /**
     * Vẽ (hoặc chỉ đo chiều cao khi {@code draw == false}) toàn bộ hóa đơn trong vùng rộng {@code w} pt (~72mm).
     */
    private static int veNoiDungBill(Graphics2D g2, HoaDon hd, int w, boolean draw) {
        g2.setColor(Color.BLACK);
        int y = 2;

        // ==================== TIÊU ĐỀ CỬA HÀNG ====================
        y = veCanGiua(g2, "PIOX PET SHOP & CARE", F_BRAND, w, y, draw);
        y += 2;
        y = veCanGiuaNhieuDong(
                g2,
                "Địa chỉ: 862 Lê Đức Thọ, Phường An Hội Đông, Thành Phố Hồ Chí Minh",
                F_SUB, w, y, draw
        );
        y += 3;
        y = veCanGiua(g2, "HÓA ĐƠN BÁN HÀNG", F_TITLE, w, y, draw);
        y += 4;
        y = veDuongKe(g2, w, y, true, draw);

        // ==================== THÔNG TIN HÓA ĐƠN ====================
        LocalDateTime ngayLap = hd.getNgayLap() != null ? hd.getNgayLap() : LocalDateTime.now();
        LocalDateTime ngayThanhToan = LocalDateTime.now();
        String maHD = hd.getMaHD() == null || hd.getMaHD().isBlank() ? "-" : hd.getMaHD();
        String thuNgan = hd.getNhanVien() != null && hd.getNhanVien().getHoTen() != null
                ? hd.getNhanVien().getHoTen() : "-";
        String khachHang = hd.getKhachHang() != null && hd.getKhachHang().getHoTen() != null
                ? hd.getKhachHang().getHoTen() : "Khách lẻ";
        String pttt = hd.getPhuongThucTT() != null ? hd.getPhuongThucTT().toString() : "-";

        g2.setFont(F_INFO_BOLD);
        int valueX = g2.getFontMetrics().stringWidth("Ngày thanh toán: ") + 3;
        y = veThongTin(g2, "Mã HĐ:", maHD, F_INFO_BOLD, F_INFO, valueX, w, y, draw);
        y = veThongTin(g2, "Ngày giờ:", ngayLap.format(FMT_DATE_TIME), F_INFO_BOLD, F_INFO, valueX, w, y, draw);
        y = veThongTin(g2, "Ngày thanh toán:", ngayThanhToan.format(FMT_DATE_TIME), F_INFO_BOLD, F_INFO, valueX, w, y, draw);
        y = veThongTin(g2, "Thu ngân:", thuNgan, F_INFO_BOLD, F_INFO, valueX, w, y, draw);
        y = veThongTin(g2, "Khách hàng:", khachHang, F_INFO_BOLD, F_INFO, valueX, w, y, draw);
        y = veThongTin(g2, "Thanh toán:", pttt, F_INFO_BOLD, F_INFO, valueX, w, y, draw);

        y += 4;
        y = veDuongKe(g2, w, y, false, draw);

        // ==================== DANH SÁCH SẢN PHẨM / DỊCH VỤ ====================
        y = veHaiCot(g2, "Mặt hàng (SL x Đơn giá)", "Thành tiền", F_INFO_BOLD, F_INFO_BOLD, w, y, draw);
        y += 2;
        y = veDuongKe(g2, w, y, true, draw);

        List<ChiTietHoaDon> ds = hd.getChiTiet();
        if (ds != null && !ds.isEmpty()) {
            for (int i = 0; i < ds.size(); i++) {
                ChiTietHoaDon ct = ds.get(i);
                String ten = tenHienThiChiTiet(ct);
                y = veNhieuDong(g2, (i + 1) + ". " + ten, F_ITEM_NAME, 0, w, y, draw);

                String slDonGia = "   " + ct.getSoLuong() + " x " + Tien.dinhDang(ct.getDonGia());
                String thanhTien = Tien.dinhDang(ct.tinhThanhTien());
                y = veHaiCot(g2, slDonGia, thanhTien, F_ITEM_META, F_INFO_BOLD, w, y, draw);
                y += 3;
            }
        } else {
            y = veCanGiua(g2, "(Không có sản phẩm / dịch vụ)", F_INFO, w, y, draw);
            y += 3;
        }

        y = veDuongKe(g2, w, y, true, draw);

        // ==================== TỔNG TIỀN & THANH TOÁN ====================
        y = veHaiCot(g2, "Tạm tính:", Tien.dinhDang(hd.tinhTamTinh()), F_INFO, F_INFO, w, y, draw);

        KhuyenMai km = hd.getKhuyenMai();
        double tienGiam = hd.tinhTienGiam();
        if (km != null && tienGiam > 0) {
            String nhanKm = "Giảm giá (" + (km.getMaKM() != null ? km.getMaKM() : "KM") + "):";
            y = veHaiCot(g2, nhanKm, "-" + Tien.dinhDang(tienGiam), F_INFO, F_INFO, w, y, draw);
        }

        y += 3;
        y = veDuongKe(g2, w, y, false, draw);
        y += 2;

        y = veHaiCot(g2, "TỔNG CỘNG:", Tien.dinhDang(hd.tinhTongTien()), F_TOTAL, F_TOTAL, w, y, draw);

        if (hd.getTienKhachDua() != null) {
            y += 3;
            y = veHaiCot(g2, "Tiền khách đưa:", Tien.dinhDang(hd.getTienKhachDua()), F_INFO, F_INFO, w, y, draw);
            y = veHaiCot(g2, "Tiền thừa:", Tien.dinhDang(hd.tinhTienThua()), F_INFO_BOLD, F_INFO_BOLD, w, y, draw);
        }

        // ==================== CHÂN HÓA ĐƠN ====================
        y += 6;
        y = veDuongKe(g2, w, y, true, draw);
        y += 4;
        y = veCanGiua(g2, "Cảm ơn quý khách & hẹn gặp lại!", F_FOOTER, w, y, draw);
        y += 2;
        y = veCanGiua(g2, "PIOX Pet Shop & Care", F_SUB, w, y, draw);
        y += 8;

        return y;
    }

    private static String tenHienThiChiTiet(ChiTietHoaDon ct) {
        if (ct == null) {
            return "";
        }
        String ten = ct.getTen();
        if (ct.getSuDungDichVu() != null && ct.getSuDungDichVu().getThuCung() != null) {
            String tenTc = ct.getSuDungDichVu().getThuCung().getTen();
            if (tenTc != null && !tenTc.isBlank()) {
                return ten + " (Bé " + tenTc.trim() + ")";
            }
        }
        return ten == null ? "" : ten;
    }

    private static int veCanGiua(Graphics2D g2, String text, Font font, int width, int y, boolean draw) {
        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics();
        int lineH = fm.getHeight();
        int baseline = y + fm.getAscent();
        if (draw && text != null) {
            int tw = fm.stringWidth(text);
            int x = Math.max(0, (width - tw) / 2);
            g2.drawString(text, x, baseline);
        }
        return y + lineH;
    }

    private static int veCanGiuaNhieuDong(Graphics2D g2, String text, Font font, int width, int y, boolean draw) {
        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics();
        List<String> lines = ngatDong(text == null ? "" : text, fm, width);
        int lineH = fm.getHeight();
        for (String line : lines) {
            if (draw) {
                int tw = fm.stringWidth(line);
                int x = Math.max(0, (width - tw) / 2);
                g2.drawString(line, x, y + fm.getAscent());
            }
            y += lineH;
        }
        return y;
    }

    /** Vẽ 1 dòng thông tin sát nhau bên trái (nhãn cố định lề trái, giá trị nằm ngay kế bên và thẳng cột). */
    private static int veThongTin(Graphics2D g2, String label, String value, Font labelFont, Font valueFont,
                                  int valueX, int width, int y, boolean draw) {
        g2.setFont(labelFont);
        FontMetrics lFm = g2.getFontMetrics();
        g2.setFont(valueFont);
        FontMetrics vFm = g2.getFontMetrics();

        int maxValW = Math.max(40, width - valueX);
        List<String> lines = ngatDong(value == null ? "" : value, vFm, maxValW);
        int lineH = Math.max(lFm.getHeight(), vFm.getHeight());
        int ascent = Math.max(lFm.getAscent(), vFm.getAscent());

        if (draw && label != null) {
            g2.setFont(labelFont);
            g2.drawString(label, 0, y + ascent);
        }
        g2.setFont(valueFont);
        for (int i = 0; i < lines.size(); i++) {
            if (draw) {
                g2.drawString(lines.get(i), valueX, y + ascent + i * vFm.getHeight());
            }
        }
        return y + lineH + Math.max(0, lines.size() - 1) * vFm.getHeight() + 1;
    }

    private static int veHaiCot(Graphics2D g2, String left, String right, Font leftFont, Font rightFont,
                                int width, int y, boolean draw) {
        g2.setFont(rightFont);
        FontMetrics rFm = g2.getFontMetrics();
        String rText = right == null ? "" : right;
        int rw = rFm.stringWidth(rText);

        g2.setFont(leftFont);
        FontMetrics lFm = g2.getFontMetrics();
        int maxLeftW = Math.max(40, width - rw - 6);
        String lText = catTheoDoRong(left == null ? "" : left, lFm, maxLeftW);

        int lineH = Math.max(lFm.getHeight(), rFm.getHeight());
        int ascent = Math.max(lFm.getAscent(), rFm.getAscent());
        int baseline = y + ascent;

        if (draw) {
            g2.setFont(leftFont);
            g2.drawString(lText, 0, baseline);
            g2.setFont(rightFont);
            g2.drawString(rText, Math.max(0, width - rw), baseline);
        }
        return y + lineH + 1;
    }

    private static int veNhieuDong(Graphics2D g2, String text, Font font, int x, int maxWidth, int y, boolean draw) {
        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics();
        List<String> lines = ngatDong(text == null ? "" : text, fm, maxWidth);
        int lineH = fm.getHeight();
        for (String line : lines) {
            if (draw) {
                g2.drawString(line, x, y + fm.getAscent());
            }
            y += lineH;
        }
        return y;
    }

    private static int veDuongKe(Graphics2D g2, int width, int y, boolean dashed, boolean draw) {
        if (draw) {
            Stroke old = g2.getStroke();
            g2.setStroke(dashed ? DASHED_STROKE : SOLID_STROKE);
            g2.drawLine(0, y + 2, width, y + 2);
            g2.setStroke(old);
        }
        return y + 6;
    }

    private static List<String> ngatDong(String text, FontMetrics fm, int maxWidth) {
        List<String> result = new ArrayList<>();
        if (text.isEmpty() || fm.stringWidth(text) <= maxWidth) {
            result.add(text);
            return result;
        }
        String[] words = text.split("\\s+");
        StringBuilder cur = new StringBuilder();
        for (String word : words) {
            String candidate = cur.isEmpty() ? word : cur + " " + word;
            if (fm.stringWidth(candidate) <= maxWidth) {
                cur.setLength(0);
                cur.append(candidate);
            } else {
                if (!cur.isEmpty()) {
                    result.add(cur.toString());
                    cur.setLength(0);
                }
                if (fm.stringWidth(word) <= maxWidth) {
                    cur.append(word);
                } else {
                    // Cắt từ quá dài vượt khổ 72mm
                    StringBuilder chunk = new StringBuilder();
                    for (int i = 0; i < word.length(); i++) {
                        char ch = word.charAt(i);
                        if (fm.stringWidth(chunk.toString() + ch) > maxWidth && !chunk.isEmpty()) {
                            result.add(chunk.toString());
                            chunk.setLength(0);
                        }
                        chunk.append(ch);
                    }
                    cur.append(chunk);
                }
            }
        }
        if (!cur.isEmpty()) {
            result.add(cur.toString());
        }
        return result;
    }

    private static String catTheoDoRong(String text, FontMetrics fm, int maxWidth) {
        if (fm.stringWidth(text) <= maxWidth) {
            return text;
        }
        String ellipsis = "...";
        int ellW = fm.stringWidth(ellipsis);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (fm.stringWidth(sb.toString() + ch) + ellW > maxWidth) {
                break;
            }
            sb.append(ch);
        }
        return sb.append(ellipsis).toString();
    }
}
