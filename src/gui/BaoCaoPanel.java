package gui;

import business.BaoCaoBusiness;
import business.BaoCaoBusiness.BaoCao;
import business.BaoCaoBusiness.DongNgay;
import business.LichSuHoaDonBusiness;
import business.LichSuHoaDonBusiness.DongLoiNhuan;
import business.LichSuHoaDonBusiness.ThongKeLoiNhuan;
import business.PhienLamViec;
import entity.ChiTietHoaDon;
import entity.DoanhThu;
import entity.HoaDon;
import enums.PhuongThucThanhToan;
import enums.VaiTro;
import util.Tien;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class BaoCaoPanel extends JPanel implements Screen.Refreshable {

    private static final long serialVersionUID = 1L;

    private final BaoCaoBusiness api = new BaoCaoBusiness();

    private final Color PRIMARY = new Color(20, 150, 130);
    private final Color PRIMARY_DARK = new Color(13, 115, 101);
    private final Color PDF_ACCENT = new Color(22, 115, 180);
    private final Color DANGER = new Color(192, 57, 43);
    private final Color BG = new Color(244, 247, 249);
    private final Color WHITE = Color.WHITE;
    private final Color TEXT = new Color(40, 52, 65);
    private final Color MUTED = new Color(130, 143, 155);
    private final Color BORDER = new Color(225, 232, 236);

    private final DateTimeFormatter dayFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final DateTimeFormatter dtFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final DateTimeFormatter fileDateFmt = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final JTabbedPane tabs = new JTabbedPane();

    // ==================== TAB 1: BÁO CÁO DOANH THU ====================
    private final JDatePicker revFrom = new JDatePicker();
    private final JDatePicker revTo = new JDatePicker();

    private final JLabel kpiRevCount = new JLabel("0");
    private final JLabel kpiRevProduct = new JLabel("0 đ");
    private final JLabel kpiRevSpa = new JLabel("0 đ");
    private final JLabel kpiRevTotal = new JLabel("0 đ");
    private final JLabel revPaymentSummary = new JLabel("Phương thức thanh toán: -");

    private final DefaultTableModel revDayModel = new DefaultTableModel(
            new Object[]{"Ngày", "Số hóa đơn", "Doanh thu sản phẩm", "Doanh thu Spa", "Tổng doanh thu"}, 0
    ) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable revDayTable = new JTable(revDayModel);

    private final DefaultTableModel revMonthModel = new DefaultTableModel(
            new Object[]{"Mã DT", "Tháng/Năm", "Số HĐ", "Doanh thu", "Chi phí (Giá vốn)", "Lợi nhuận", "Tỷ suất"}, 0
    ) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable revMonthTable = new JTable(revMonthModel);

    private final DefaultTableModel revInvoiceModel = new DefaultTableModel(
            new Object[]{
                    "Mã hóa đơn", "Ngày lập", "Khách hàng", "Nhân viên",
                    "Tạm tính", "Giảm giá", "Doanh thu", "Thanh toán"
            }, 0
    ) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable revInvoiceTable = new JTable(revInvoiceModel);

    private boolean loadingRev = false;
    private boolean pendingRev = false;

    // ==================== TAB 2: BÁO CÁO LỢI NHUẬN ====================
    private final JDatePicker profFrom = new JDatePicker();
    private final JDatePicker profTo = new JDatePicker();
    private final JTextField profKeyword = UiKit.hintField("Mã HĐ, khách, NV...", 13);

    private final JLabel kpiProfCount = new JLabel("0");
    private final JLabel kpiProfRevenue = new JLabel("0 đ");
    private final JLabel kpiProfCost = new JLabel("0 đ");
    private final JLabel kpiProfNet = new JLabel("0 đ");

    private final DefaultTableModel profMonthModel = new DefaultTableModel(
            new Object[]{"Mã DT", "Tháng/Năm", "Số HĐ", "Doanh thu", "Chi phí (Giá vốn)", "Lợi nhuận", "Tỷ suất"}, 0
    ) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable profMonthTable = new JTable(profMonthModel);

    private final DefaultTableModel profInvoiceModel = new DefaultTableModel(
            new Object[]{
                    "Mã hóa đơn", "Ngày lập", "Khách hàng", "Nhân viên",
                    "Doanh thu", "Giá vốn", "Lợi nhuận", "Tỷ suất"
            }, 0
    ) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable profInvoiceTable = new JTable(profInvoiceModel);

    private final DefaultTableModel profDetailModel = new DefaultTableModel(
            new Object[]{"Sản phẩm / Dịch vụ", "SL", "Doanh thu", "Giá vốn", "Lợi nhuận"}, 0
    ) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable profDetailTable = new JTable(profDetailModel);

    private final JLabel profInvoiceId = new JLabel("Chưa chọn hóa đơn");
    private final JLabel profCustomer = new JLabel("-");
    private final JLabel profDate = new JLabel("-");
    private final JLabel profRevenue = new JLabel("0 đ");
    private final JLabel profCost = new JLabel("0 đ");
    private final JLabel profNet = new JLabel("0 đ");
    private final JLabel profMargin = new JLabel("0%");

    private List<DongLoiNhuan> profRows = List.of();
    private boolean loadingProf = false;
    private boolean pendingProf = false;
    private boolean autoUpdatingProf = false;

    public BaoCaoPanel() {
        setLayout(new BorderLayout());
        setBackground(BG);

        if (PhienLamViec.getVaiTro() != VaiTro.CHU_CUA_HANG) {
            add(new JLabel("Bạn không có quyền truy cập chức năng này.",
                    SwingConstants.CENTER), BorderLayout.CENTER);
            return;
        }

        // Mặc định để trống tiêu chí lọc -> hiển thị & xuất tất cả
        revFrom.clearDate();
        revTo.clearDate();
        profFrom.clearDate();
        profTo.clearDate();

        configureComponents();
        initComponents();
        initEvents();

        SwingUtilities.invokeLater(() -> {
            loadRevenueReport(false);
            loadProfitReport(false);
        });
    }

    private void configureComponents() {
        styleSearchField(profKeyword);

        styleTable(revDayTable);
        styleTable(revMonthTable);
        styleTable(revInvoiceTable);
        styleTable(profMonthTable);
        styleTable(profInvoiceTable);
        styleTable(profDetailTable);

        revDayTable.setAutoCreateRowSorter(true);
        revMonthTable.setAutoCreateRowSorter(true);
        revInvoiceTable.setAutoCreateRowSorter(true);
        profMonthTable.setAutoCreateRowSorter(true);
        profInvoiceTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        profInvoiceTable.setAutoCreateRowSorter(true);
        profDetailTable.setAutoCreateRowSorter(true);

        alignRight(revDayTable, 1, 2, 3, 4);
        alignRight(revMonthTable, 2, 3, 4, 5, 6);
        alignRight(revInvoiceTable, 4, 5, 6);
        alignRight(profMonthTable, 2, 3, 4, 5, 6);
        alignRight(profInvoiceTable, 4, 5, 6, 7);
        alignRight(profDetailTable, 1, 2, 3, 4);

        revMonthTable.getColumnModel().getColumn(5).setCellRenderer(createProfitCellRenderer());
        profMonthTable.getColumnModel().getColumn(5).setCellRenderer(createProfitCellRenderer());
        profInvoiceTable.getColumnModel().getColumn(6).setCellRenderer(createProfitCellRenderer());
        profDetailTable.getColumnModel().getColumn(4).setCellRenderer(createProfitCellRenderer());

        revPaymentSummary.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        revPaymentSummary.setForeground(MUTED);

        profInvoiceId.setFont(new Font("Segoe UI", Font.BOLD, 15));
        profInvoiceId.setForeground(PRIMARY_DARK);
        profNet.setFont(new Font("Segoe UI", Font.BOLD, 18));
        profNet.setForeground(PRIMARY_DARK);

        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.setBackground(BG);
        tabs.setForeground(TEXT);
    }

    private void styleSearchField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        field.setForeground(TEXT);
        field.setBackground(WHITE);
        field.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(6, 8, 6, 8)
        ));
        field.setPreferredSize(new Dimension(150, 34));
    }

    private void styleTable(JTable table) {
        table.setRowHeight(34);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setForeground(TEXT);
        table.setBackground(WHITE);
        table.setGridColor(BORDER);
        table.setSelectionBackground(new Color(220, 243, 238));
        table.setSelectionForeground(TEXT);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);

        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(239, 245, 245));
        table.getTableHeader().setForeground(TEXT);
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
    }

    private void alignRight(JTable table, int... cols) {
        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int col : cols) {
            table.getColumnModel().getColumn(col).setCellRenderer(right);
        }
    }

    private DefaultTableCellRenderer createProfitCellRenderer() {
        return new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(
                    JTable tb, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tb, v, s, false, r, c);
                l.setHorizontalAlignment(SwingConstants.RIGHT);
                l.setFont(new Font("Segoe UI", Font.BOLD, 12));
                String text = v == null ? "" : v.toString();
                if (!s) {
                    l.setForeground(text.startsWith("-") ? DANGER : PRIMARY_DARK);
                }
                return l;
            }
        };
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(18, 20, 18, 20));

        root.add(createHeader(), BorderLayout.NORTH);

        tabs.addTab("Báo cáo doanh thu", createRevenueTab());
        tabs.addTab("Báo cáo lợi nhuận", createProfitTab());

        root.add(tabs, BorderLayout.CENTER);
        add(root, BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);

        JLabel title = new JLabel("Báo cáo");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel("Lọc báo cáo doanh thu, lợi nhuận theo khoảng ngày và xuất file PDF");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(MUTED);

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(4));
        titlePanel.add(subtitle);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 5));
        actions.setOpaque(false);
        actions.add(createButton("Tạo báo cáo (PDF)", PDF_ACCENT, WHITE, this::exportActiveTabPdf));
        actions.add(createButton("Làm mới", new Color(239, 245, 245), TEXT, () -> {
            loadRevenueReport(false);
            loadProfitReport(false);
        }));

        panel.add(titlePanel, BorderLayout.WEST);
        panel.add(actions, BorderLayout.EAST);
        return panel;
    }

    // ==================== TAB 1 UI: BÁO CÁO DOANH THU ====================

    private JPanel createRevenueTab() {
        JPanel tab = new JPanel(new BorderLayout(0, 10));
        tab.setBackground(BG);
        tab.setBorder(new EmptyBorder(10, 4, 4, 4));

        JPanel filterBar = createCard();
        filterBar.setLayout(new BorderLayout(8, 0));
        filterBar.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));
        JPanel revLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        revLeft.setOpaque(false);
        revLeft.add(UiKit.bold("Từ ngày"));
        revLeft.add(revFrom);
        revLeft.add(UiKit.bold("Đến ngày"));
        revLeft.add(revTo);
        revLeft.add(createButton("Lọc", PRIMARY, WHITE, () -> loadRevenueReport(false)));
        revLeft.add(createButton("Tất cả", new Color(239, 245, 245), TEXT, () -> {
            revFrom.clearDate();
            revTo.clearDate();
            loadRevenueReport(false);
        }));
        revLeft.add(createQuickRangeBtn("Hôm nay", revFrom, revTo, 0, () -> loadRevenueReport(false)));
        revLeft.add(createQuickRangeBtn("7 ngày", revFrom, revTo, 6, () -> loadRevenueReport(false)));
        revLeft.add(createQuickRangeBtn("30 ngày", revFrom, revTo, 29, () -> loadRevenueReport(false)));

        JPanel revRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2));
        revRight.setOpaque(false);
        revRight.add(createButton("Xuất CSV", new Color(239, 245, 245), TEXT, this::exportRevenueCsv));

        filterBar.add(revLeft, BorderLayout.CENTER);
        filterBar.add(revRight, BorderLayout.EAST);

        tab.add(filterBar, BorderLayout.NORTH);

        ScrollableBody body = new ScrollableBody();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(BG);
        body.setBorder(new EmptyBorder(0, 0, 8, 4));

        JPanel kpis = new JPanel(new GridLayout(1, 4, 12, 0));
        kpis.setOpaque(false);
        kpis.setAlignmentX(Component.LEFT_ALIGNMENT);
        kpis.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));
        kpis.add(createKpiCard("Số hóa đơn", kpiRevCount, TEXT));
        kpis.add(createKpiCard("Doanh thu sản phẩm", kpiRevProduct, TEXT));
        kpis.add(createKpiCard("Doanh thu Spa", kpiRevSpa, TEXT));
        kpis.add(createKpiCard("Tổng doanh thu", kpiRevTotal, PRIMARY_DARK));

        JPanel dayCard = createCard();
        dayCard.setLayout(new BorderLayout(8, 8));
        dayCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        dayCard.setPreferredSize(new Dimension(0, 260));
        dayCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));
        JLabel dayTitle = new JLabel("BÁO CÁO DOANH THU THEO TỪNG NGÀY");
        dayTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        dayTitle.setForeground(TEXT);
        dayCard.add(dayTitle, BorderLayout.NORTH);

        JScrollPane dayScroll = new JScrollPane(revDayTable);
        dayScroll.setBorder(new LineBorder(BORDER, 1, true));
        dayScroll.getViewport().setBackground(WHITE);
        dayCard.add(dayScroll, BorderLayout.CENTER);
        dayCard.add(revPaymentSummary, BorderLayout.SOUTH);

        JPanel invCard = createCard();
        invCard.setLayout(new BorderLayout(8, 8));
        invCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        invCard.setPreferredSize(new Dimension(0, 260));
        invCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));
        JLabel invTitle = new JLabel("DANH SÁCH HÓA ĐƠN TRONG KỲ");
        invTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        invTitle.setForeground(TEXT);
        invCard.add(invTitle, BorderLayout.NORTH);

        JScrollPane invScroll = new JScrollPane(revInvoiceTable);
        invScroll.setBorder(new LineBorder(BORDER, 1, true));
        invScroll.getViewport().setBackground(WHITE);
        invCard.add(invScroll, BorderLayout.CENTER);

        JPanel monthCard = createMonthlyDoanhThuCard("TỔNG HỢP DOANH THU THEO THÁNG", revMonthTable);

        body.add(kpis);
        body.add(Box.createVerticalStrut(10));
        body.add(monthCard);
        body.add(Box.createVerticalStrut(10));
        body.add(dayCard);
        body.add(Box.createVerticalStrut(10));
        body.add(invCard);

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setBackground(BG);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        tab.add(scroll, BorderLayout.CENTER);
        return tab;
    }

    // ==================== TAB 2 UI: BÁO CÁO LỢI NHUẬN ====================

    private JPanel createProfitTab() {
        JPanel tab = new JPanel(new BorderLayout(0, 10));
        tab.setBackground(BG);
        tab.setBorder(new EmptyBorder(10, 4, 4, 4));

        JPanel filterBar = createCard();
        filterBar.setLayout(new BorderLayout(8, 0));
        filterBar.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));
        JPanel profLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        profLeft.setOpaque(false);
        profLeft.add(UiKit.bold("Từ ngày"));
        profLeft.add(profFrom);
        profLeft.add(UiKit.bold("Đến ngày"));
        profLeft.add(profTo);
        profLeft.add(profKeyword);
        profLeft.add(createButton("Lọc", PRIMARY, WHITE, () -> loadProfitReport(false)));
        profLeft.add(createButton("Tất cả", new Color(239, 245, 245), TEXT, () -> {
            profFrom.clearDate();
            profTo.clearDate();
            profKeyword.setText("");
            loadProfitReport(false);
        }));
        profLeft.add(createQuickRangeBtn("Hôm nay", profFrom, profTo, 0, () -> loadProfitReport(false)));
        profLeft.add(createQuickRangeBtn("7 ngày", profFrom, profTo, 6, () -> loadProfitReport(false)));
        profLeft.add(createQuickRangeBtn("30 ngày", profFrom, profTo, 29, () -> loadProfitReport(false)));

        filterBar.add(profLeft, BorderLayout.CENTER);

        tab.add(filterBar, BorderLayout.NORTH);

        ScrollableBody body = new ScrollableBody();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(BG);
        body.setBorder(new EmptyBorder(0, 0, 8, 4));

        JPanel kpis = new JPanel(new GridLayout(1, 4, 12, 0));
        kpis.setOpaque(false);
        kpis.setAlignmentX(Component.LEFT_ALIGNMENT);
        kpis.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));
        kpis.add(createKpiCard("Số hóa đơn", kpiProfCount, TEXT));
        kpis.add(createKpiCard("Tổng doanh thu", kpiProfRevenue, TEXT));
        kpis.add(createKpiCard("Tổng giá vốn", kpiProfCost, MUTED));
        kpis.add(createKpiCard("Tổng lợi nhuận", kpiProfNet, PRIMARY_DARK));

        JPanel listCard = createCard();
        listCard.setLayout(new BorderLayout(8, 8));
        listCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        listCard.setPreferredSize(new Dimension(0, 260));
        listCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));
        JLabel listTitle = new JLabel("THỐNG KÊ LỢI NHUẬN THEO TỪNG HÓA ĐƠN");
        listTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        listTitle.setForeground(TEXT);
        listCard.add(listTitle, BorderLayout.NORTH);

        JScrollPane listScroll = new JScrollPane(profInvoiceTable);
        listScroll.setBorder(new LineBorder(BORDER, 1, true));
        listScroll.getViewport().setBackground(WHITE);
        listCard.add(listScroll, BorderLayout.CENTER);

        JPanel detailCard = createProfitDetailCard();
        detailCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        detailCard.setPreferredSize(new Dimension(0, 240));
        detailCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));

        JPanel monthCard = createMonthlyDoanhThuCard("TỔNG HỢP DOANH THU & LỢI NHUẬN THEO THÁNG", profMonthTable);

        body.add(kpis);
        body.add(Box.createVerticalStrut(10));
        body.add(monthCard);
        body.add(Box.createVerticalStrut(10));
        body.add(listCard);
        body.add(Box.createVerticalStrut(10));
        body.add(detailCard);

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setBackground(BG);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        tab.add(scroll, BorderLayout.CENTER);
        return tab;
    }

    private JPanel createProfitDetailCard() {
        JPanel panel = createCard();
        panel.setLayout(new BorderLayout(10, 10));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("CHI TIẾT LỢI NHUẬN HÓA ĐƠN");
        title.setFont(new Font("Segoe UI", Font.BOLD, 13));
        title.setForeground(TEXT);
        header.add(title, BorderLayout.WEST);
        header.add(profInvoiceId, BorderLayout.EAST);

        JPanel info = new JPanel(new GridLayout(1, 4, 12, 0));
        info.setOpaque(false);
        info.add(infoItem("Khách hàng", profCustomer));
        info.add(infoItem("Ngày lập", profDate));
        info.add(infoItem("Doanh thu", profRevenue));
        info.add(infoItem("Tỷ suất lợi nhuận", profMargin));

        JScrollPane scroll = new JScrollPane(profDetailTable);
        scroll.setBorder(new LineBorder(BORDER, 1, true));
        scroll.getViewport().setBackground(WHITE);
        scroll.setPreferredSize(new Dimension(0, 120));

        JPanel summary = new JPanel(new GridLayout(1, 2, 16, 0));
        summary.setOpaque(false);
        summary.add(createInlineSummary("Tổng giá vốn:", profCost));
        summary.add(createInlineSummary("LỢI NHUẬN HÓA ĐƠN:", profNet));

        JPanel body = new JPanel(new BorderLayout(0, 8));
        body.setOpaque(false);
        body.add(info, BorderLayout.NORTH);
        body.add(scroll, BorderLayout.CENTER);
        body.add(summary, BorderLayout.SOUTH);

        panel.add(header, BorderLayout.NORTH);
        panel.add(body, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createMonthlyDoanhThuCard(String titleText, JTable table) {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(8, 8));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setPreferredSize(new Dimension(0, 170));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 190));

        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Segoe UI", Font.BOLD, 13));
        title.setForeground(TEXT);
        card.add(title, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(BORDER, 1, true));
        scroll.getViewport().setBackground(WHITE);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private void populateMonthlyModel(DefaultTableModel model, List<DoanhThu> months) {
        model.setRowCount(0);
        if (months == null) return;
        for (DoanhThu dt : months) {
            model.addRow(new Object[]{
                    dt.getMaDT(),
                    String.format(Locale.US, "%02d/%04d", dt.getThang(), dt.getNam()),
                    dt.tinhSoHoaDon(),
                    Tien.dinhDang(dt.tinhTongDoanhThu()),
                    Tien.dinhDang(dt.getChiPhi()),
                    formatSignedMoney(dt.tinhLoiNhuan()),
                    String.format(Locale.US, "%.1f%%", dt.tinhTySuatLoiNhuan())
            });
        }
    }

    // ==================== SHARED UI HELPERS ====================

    private JButton createQuickRangeBtn(String label, JDatePicker fromPicker, JDatePicker toPicker,
                                        int daysBack, Runnable onFilter) {
        return createButton(label, new Color(239, 245, 245), TEXT, () -> {
            LocalDate now = LocalDate.now();
            fromPicker.setDate(now.minusDays(daysBack));
            toPicker.setDate(now);
            onFilter.run();
        });
    }

    private JPanel createKpiCard(String caption, JLabel valueLabel, Color valueColor) {
        JPanel card = createCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(12, 14, 12, 14)
        ));

        JLabel cap = new JLabel(caption);
        cap.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cap.setForeground(MUTED);
        cap.setAlignmentX(Component.LEFT_ALIGNMENT);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        valueLabel.setForeground(valueColor);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(cap);
        card.add(Box.createVerticalStrut(4));
        card.add(valueLabel);
        return card;
    }

    private JPanel infoItem(String title, JLabel value) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel label = new JLabel(title);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        label.setForeground(MUTED);

        value.setFont(new Font("Segoe UI", Font.BOLD, 12));
        value.setForeground(TEXT);

        panel.add(label);
        panel.add(Box.createVerticalStrut(2));
        panel.add(value);
        return panel;
    }

    private JPanel createInlineSummary(String title, JLabel value) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        p.setOpaque(false);
        JLabel l = new JLabel(title);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(MUTED);
        if (value.getFont().getSize() < 14) {
            value.setFont(new Font("Segoe UI", Font.BOLD, 14));
            value.setForeground(TEXT);
        }
        p.add(l);
        p.add(value);
        return p;
    }

    private JPanel createCard() {
        JPanel panel = new JPanel();
        panel.setBackground(WHITE);
        panel.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(12, 14, 12, 14)
        ));
        return panel;
    }

    private JButton createButton(String text, Color bg, Color fg, Runnable action) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(7, 10, 7, 10));
        button.setBackground(bg);
        button.setForeground(fg);
        button.addActionListener(e -> action.run());
        return button;
    }

    // ==================== EVENTS ====================

    private void initEvents() {
        profKeyword.addActionListener(e -> loadProfitReport(false));

        profInvoiceTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !autoUpdatingProf) {
                showSelectedProfitInvoice();
            }
        });

        tabs.addChangeListener(e -> lamMoiTuDong());
    }

    // ==================== AUTO-REFRESH SQL ====================

    @Override
    public void lamMoiTuDong() {
        if (PhienLamViec.getVaiTro() != VaiTro.CHU_CUA_HANG) {
            return;
        }
        loadRevenueReport(true);
        loadProfitReport(true);
    }

    // ==================== TAB 1 DATA LOGIC ====================

    private void loadRevenueReport(boolean silent) {
        if (loadingRev) {
            pendingRev = true;
            return;
        }

        Runnable action = () -> {
            LocalDate from = revFrom.getDateOrNull();
            LocalDate to = revTo.getDateOrNull();

            loadingRev = true;
            pendingRev = false;

            java.util.function.Consumer<BaoCao> onDone = this::applyRevenueResult;

            Runnable onFinish = () -> {
                loadingRev = false;
                if (pendingRev) {
                    pendingRev = false;
                    loadRevenueReport(true);
                }
            };

            if (silent) {
                UiKit.nenImLang(() -> api.doanhThu(from, to), onDone, onFinish);
            } else {
                UiKit.nen(this, () -> {
                    try {
                        return api.doanhThu(from, to);
                    } finally {
                        SwingUtilities.invokeLater(onFinish);
                    }
                }, onDone);
            }
        };

        if (silent) {
            try {
                action.run();
            } catch (Exception ignored) {
                loadingRev = false;
            }
        } else {
            Screen.perform(this, action);
        }
    }

    private void applyRevenueResult(BaoCao result) {
        kpiRevCount.setText(String.valueOf(result.tongHoaDon()));
        kpiRevProduct.setText(Tien.dinhDang(result.tongSanPham()));
        kpiRevSpa.setText(Tien.dinhDang(result.tongSpa()));
        kpiRevTotal.setText(Tien.dinhDang(result.tongDoanhThu()));
        populateMonthlyModel(revMonthModel, result.theoThang);

        int prevDay = revDayTable.getSelectedRow();
        revDayModel.setRowCount(0);
        for (DongNgay d : result.cacNgay) {
            revDayModel.addRow(new Object[]{
                    d.ngay.format(dayFmt),
                    d.soHoaDon,
                    Tien.dinhDang(d.sanPham),
                    Tien.dinhDang(d.spa),
                    Tien.dinhDang(d.tong())
            });
        }
        if (prevDay >= 0 && prevDay < revDayModel.getRowCount()) {
            revDayTable.setRowSelectionInterval(prevDay, prevDay);
        }

        revInvoiceModel.setRowCount(0);
        for (HoaDon hd : result.danhSachHoaDon) {
            double giam = hd.tinhTienGiam();
            revInvoiceModel.addRow(new Object[]{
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

        if (result.theoPhuongThuc.isEmpty()) {
            revPaymentSummary.setText("Phương thức thanh toán: Chưa có phát sinh trong kỳ");
        } else {
            StringBuilder sb = new StringBuilder("Theo phương thức thanh toán:  ");
            boolean first = true;
            for (Map.Entry<PhuongThucThanhToan, Double> e : result.theoPhuongThuc.entrySet()) {
                if (!first) sb.append("   |   ");
                sb.append(e.getKey()).append(": ").append(Tien.dinhDang(e.getValue()));
                first = false;
            }
            revPaymentSummary.setText(sb.toString());
        }
    }

    // ==================== TAB 2 DATA LOGIC ====================

    private void loadProfitReport(boolean silent) {
        if (loadingProf) {
            pendingProf = true;
            return;
        }

        Runnable action = () -> {
            LocalDate from = profFrom.getDateOrNull();
            LocalDate to = profTo.getDateOrNull();
            String kw = profKeyword.getText().trim();

            loadingProf = true;
            pendingProf = false;

            java.util.function.Consumer<ThongKeLoiNhuan> onDone = this::applyProfitResult;

            Runnable onFinish = () -> {
                loadingProf = false;
                if (pendingProf) {
                    pendingProf = false;
                    loadProfitReport(true);
                }
            };

            if (silent) {
                UiKit.nenImLang(() -> api.loiNhuan(from, to, kw), onDone, onFinish);
            } else {
                UiKit.nen(this, () -> {
                    try {
                        return api.loiNhuan(from, to, kw);
                    } finally {
                        SwingUtilities.invokeLater(onFinish);
                    }
                }, onDone);
            }
        };

        if (silent) {
            try {
                action.run();
            } catch (Exception ignored) {
                loadingProf = false;
            }
        } else {
            Screen.perform(this, action);
        }
    }

    private void applyProfitResult(ThongKeLoiNhuan stats) {
        int prevViewRow = profInvoiceTable.getSelectedRow();
        String selectedMaHD = null;
        if (prevViewRow >= 0 && profRows != null) {
            int mRow = profInvoiceTable.convertRowIndexToModel(prevViewRow);
            if (mRow >= 0 && mRow < profRows.size()) {
                selectedMaHD = profRows.get(mRow).hoaDon.getMaHD();
            }
        }

        profRows = stats.danhSach;

        kpiProfCount.setText(String.valueOf(stats.soHoaDon()));
        kpiProfRevenue.setText(Tien.dinhDang(stats.tongDoanhThu));
        kpiProfCost.setText(Tien.dinhDang(stats.tongGiaVon));
        kpiProfNet.setText(formatSignedMoney(stats.tongLoiNhuan)
                + " (" + String.format(Locale.US, "%.1f%%", stats.tySuat) + ")");
        kpiProfNet.setForeground(stats.tongLoiNhuan < 0 ? DANGER : PRIMARY_DARK);
        populateMonthlyModel(profMonthModel, stats.theoThang);

        autoUpdatingProf = true;
        DongLoiNhuan matched = null;
        try {
            profInvoiceModel.setRowCount(0);
            for (int i = 0; i < profRows.size(); i++) {
                DongLoiNhuan row = profRows.get(i);
                HoaDon hd = row.hoaDon;
                profInvoiceModel.addRow(new Object[]{
                        hd.getMaHD(),
                        hd.getNgayLap() == null ? "-" : hd.getNgayLap().format(dtFmt),
                        hd.getKhachHang() == null ? "Khách lẻ" : hd.getKhachHang().getHoTen(),
                        hd.getNhanVien() == null ? "-" : hd.getNhanVien().getHoTen(),
                        Tien.dinhDang(row.doanhThu),
                        Tien.dinhDang(row.giaVon),
                        formatSignedMoney(row.loiNhuan),
                        String.format(Locale.US, "%.1f%%", row.tySuat)
                });
                if (selectedMaHD != null && selectedMaHD.equals(hd.getMaHD())) {
                    int viewRow = profInvoiceTable.convertRowIndexToView(i);
                    if (viewRow >= 0) {
                        profInvoiceTable.setRowSelectionInterval(viewRow, viewRow);
                    }
                    matched = row;
                }
            }
        } finally {
            autoUpdatingProf = false;
        }

        if (matched != null) {
            displayProfitDetail(matched);
        } else {
            clearProfitDetail();
        }
    }

    private void showSelectedProfitInvoice() {
        int viewRow = profInvoiceTable.getSelectedRow();
        if (viewRow < 0) return;
        int modelRow = profInvoiceTable.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= profRows.size()) return;
        displayProfitDetail(profRows.get(modelRow));
    }

    private void displayProfitDetail(DongLoiNhuan row) {
        HoaDon hd = row.hoaDon;
        profInvoiceId.setText("Hóa đơn: " + hd.getMaHD());
        profCustomer.setText(hd.getKhachHang() == null ? "Khách lẻ" : hd.getKhachHang().getHoTen());
        profDate.setText(hd.getNgayLap() == null ? "-" : hd.getNgayLap().format(dtFmt));
        profRevenue.setText(Tien.dinhDang(row.doanhThu));
        profMargin.setText(String.format(Locale.US, "%.1f%%", row.tySuat));

        profDetailModel.setRowCount(0);
        for (ChiTietHoaDon ct : hd.getChiTiet()) {
            double thuDong = LichSuHoaDonBusiness.tinhDoanhThuThucDong(hd, ct);
            double vonDong = LichSuHoaDonBusiness.tinhGiaVonDong(ct);
            double lnDong = thuDong - vonDong;
            profDetailModel.addRow(new Object[]{
                    ct.getTen(),
                    ct.getSoLuong(),
                    Tien.dinhDang(thuDong),
                    Tien.dinhDang(vonDong),
                    formatSignedMoney(lnDong)
            });
        }

        profCost.setText(Tien.dinhDang(row.giaVon));
        profNet.setText(formatSignedMoney(row.loiNhuan));
        profNet.setForeground(row.loiNhuan < 0 ? DANGER : PRIMARY_DARK);
    }

    private void clearProfitDetail() {
        profInvoiceId.setText("Chưa chọn hóa đơn");
        profCustomer.setText("-");
        profDate.setText("-");
        profRevenue.setText("0 đ");
        profMargin.setText("0%");
        profDetailModel.setRowCount(0);
        profCost.setText("0 đ");
        profNet.setText("0 đ");
        profNet.setForeground(PRIMARY_DARK);
    }

    // ==================== EXPORT ACTIONS ====================

    private void exportActiveTabPdf() {
        if (tabs.getSelectedIndex() == 1) {
            exportProfitPdf();
        } else {
            exportRevenuePdf();
        }
    }

    private void exportRevenuePdf() {
        Screen.perform(this, () -> {
            LocalDate from = revFrom.getDateOrNull();
            LocalDate to = revTo.getDateOrNull();
            String defaultName = "bao-cao-doanh-thu-" + buildFileSuffix(from, to) + ".pdf";
            Path out = choosePdfFile(defaultName);
            if (out == null) return;

            UiKit.nen(this, () -> {
                BaoCao fresh = api.doanhThu(from, to);
                api.xuatPdfDoanhThu(fresh, out);
                return fresh;
            }, fresh -> {
                applyRevenueResult(fresh);
                afterPdfExported(out);
            });
        });
    }

    private void exportProfitPdf() {
        Screen.perform(this, () -> {
            LocalDate from = profFrom.getDateOrNull();
            LocalDate to = profTo.getDateOrNull();
            String kw = profKeyword.getText().trim();
            String defaultName = "bao-cao-loi-nhuan-" + buildFileSuffix(from, to) + ".pdf";
            Path out = choosePdfFile(defaultName);
            if (out == null) return;

            UiKit.nen(this, () -> {
                ThongKeLoiNhuan fresh = api.loiNhuan(from, to, kw);
                api.xuatPdfLoiNhuan(fresh, kw, out);
                return fresh;
            }, fresh -> {
                applyProfitResult(fresh);
                afterPdfExported(out);
            });
        });
    }

    private String buildFileSuffix(LocalDate from, LocalDate to) {
        if (from == null && to == null) return "tat-ca";
        if (from != null && to != null) return from.format(fileDateFmt) + "-" + to.format(fileDateFmt);
        if (from != null) return "tu-" + from.format(fileDateFmt);
        return "den-" + to.format(fileDateFmt);
    }

    private Path choosePdfFile(String defaultName) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Lưu báo cáo PDF");
        chooser.setFileFilter(new FileNameExtensionFilter("PDF Document (*.pdf)", "pdf"));
        chooser.setSelectedFile(new File(defaultName));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File selected = chooser.getSelectedFile();
        if (!selected.getName().toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            selected = new File(selected.getParentFile(), selected.getName() + ".pdf");
        }
        return selected.toPath();
    }

    private void afterPdfExported(Path file) {
        int choice = JOptionPane.showOptionDialog(
                this,
                "Đã tạo báo cáo PDF thành công:\n" + file.toAbsolutePath(),
                "Xuất báo cáo PDF",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                new Object[]{"Mở file PDF", "Đóng"},
                "Mở file PDF"
        );
        if (choice == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) {
            try {
                Desktop.getDesktop().open(file.toFile());
            } catch (Exception ex) {
                UiKit.thongBao(this, "Không thể tự mở file PDF: " + ex.getMessage());
            }
        }
    }

    private void exportRevenueCsv() {
        Screen.perform(this, () -> {
            LocalDate from = revFrom.getDateOrNull();
            LocalDate to = revTo.getDateOrNull();
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File("bao-cao-doanh-thu-" + buildFileSuffix(from, to) + ".csv"));
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                Path path = chooser.getSelectedFile().toPath();
                UiKit.nen(this, () -> {
                    BaoCao fresh = api.doanhThu(from, to);
                    api.xuatCsv(fresh, path);
                    return fresh;
                }, fresh -> {
                    applyRevenueResult(fresh);
                    UiKit.thongBao(this, "Xuất CSV thành công.");
                });
            }
        });
    }

    private static String formatSignedMoney(double amount) {
        if (amount < 0) {
            return "-" + Tien.dinhDang(Math.abs(amount));
        }
        return Tien.dinhDang(amount);
    }

    // ==================== SCROLLABLE BODY ====================

    private static final class ScrollableBody extends JPanel implements Scrollable {
        private static final long serialVersionUID = 1L;

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 18;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(40, visibleRect.height - 40);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
