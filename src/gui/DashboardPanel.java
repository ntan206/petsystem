package gui;

import business.PhienLamViec;
import business.TrangChuBusiness;
import entity.DichVu;
import entity.KhachHang;
import entity.ThuCung;
import entity.ThuCungDichVu;
import enums.TrangThaiPhieuDichVu;
import enums.VaiTro;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class DashboardPanel extends JPanel implements Screen.Refreshable {
    private static final long serialVersionUID = 1L;
    static final Color INK = new Color(20, 56, 76);
    static final Color CANVAS = new Color(246, 248, 250);
    static final Color SOFT = new Color(232, 246, 244);
    static final Color LINE = new Color(229, 234, 237);
    static final Color SIDEBAR_BG = new Color(239, 249, 248);
    static final Color TEAL = new Color(25, 169, 151);
    static final Color TEAL_DARK = UiKit.PRIMARY_DARK;
    static final Color MUTED = UiKit.MUTED;
    static final Color SIDEBAR_ACTIVE = new Color(34, 174, 153);
    static final Color SIDEBAR_TEXT = new Color(42, 63, 76);
    static final Color SIDEBAR_ICON = new Color(77, 132, 139);
    static final Color BLUE = new Color(43, 157, 221);
    static final Color PURPLE = new Color(139, 103, 226);
    static final String ASSET_ROOT = "PIOX_PetShop_Assets/";
    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private final Consumer<String> chuyenTrang;
    private final JLabel thongBao;
    private JPanel petRows;
    private JPanel timelineRows;
    private JLabel petCountLabel;
    private JLabel appointmentCountLabel;
    private JLabel appointmentDateLabel;
    private List<ThuCungDichVu> lichHenHomNay = Collections.emptyList();
    private boolean dangTaiTongQuan = false;
    private boolean canLamMoiLai = false;
    private String boLocLichHen = "Tất cả";
    private final Map<String, JButton> nutLocLichHen = new LinkedHashMap<>();

    public DashboardPanel() {
        this(null, null);
    }

    public DashboardPanel(Consumer<String> chuyenTrang) {
        this(chuyenTrang, null);
    }

    public DashboardPanel(Consumer<String> chuyenTrang, JLabel thongBao) {
        this.chuyenTrang = chuyenTrang;
        this.thongBao = thongBao != null ? thongBao : new JLabel(" ");
        setLayout(new BorderLayout());
        setBackground(CANVAS);
        add(taoTongQuan(), BorderLayout.CENTER);
        SwingUtilities.invokeLater(this::taiDuLieuTongQuan);
    }

    private void dieuHuong(String destination) {
        if (chuyenTrang != null && destination != null) {
            chuyenTrang.accept(destination);
        }
    }

    private String layTenDangNhap() {
        if (PhienLamViec.getTaiKhoan() != null && PhienLamViec.getTaiKhoan().getTenDangNhap() != null) {
            return PhienLamViec.getTaiKhoan().getTenDangNhap();
        }
        String ten = PhienLamViec.tenHienThi();
        return (ten == null || ten.isEmpty()) ? "admin" : ten;
    }

    private JPanel taoTongQuan() {
        JPanel main = new DashboardScrollPanel();
        main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
        main.setBackground(CANVAS);
        main.setBorder(new EmptyBorder(12, 14, 16, 14));

        main.add(taoWelcomeBanner());
        main.add(Box.createVerticalStrut(18));
        main.add(sectionHeading("Bạn muốn làm gì?", null));
        main.add(Box.createVerticalStrut(10));

        JPanel actions = new JPanel(new GridLayout(1, 3, 12, 0));
        actions.setOpaque(false);
        actions.setPreferredSize(new Dimension(0, 76));
        actions.setMinimumSize(new Dimension(0, 76));
        actions.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);

        VaiTro vaiTro = PhienLamViec.getVaiTro();
        boolean canReceive = vaiTro == null || vaiTro == VaiTro.BAN_HANG
                || vaiTro == VaiTro.CHU_CUA_HANG;
        boolean canPay = vaiTro == null || vaiTro == VaiTro.BAN_HANG
                || vaiTro == VaiTro.CHU_CUA_HANG;
        boolean canBook = vaiTro == null || vaiTro == VaiTro.SPA
                || vaiTro == VaiTro.CHU_CUA_HANG;

        actions.add(action("Tiếp nhận thú cưng", "Tạo hồ sơ và bắt đầu chăm sóc",
                "Tiếp nhận thú cưng", "paw", canReceive));
        actions.add(action("Tạo thanh toán", "Lập hóa đơn, ghi nhận thanh toán",
                "Thanh toán", "wallet", canPay));
        actions.add(action("Đặt lịch hẹn", "Sắp xếp dịch vụ cho các bé",
                "Theo dõi thú cưng", "addCalendar", canBook));

        main.add(actions);
        main.add(Box.createVerticalStrut(18));

        JPanel lower = new JPanel(new BorderLayout(14, 0));
        lower.setOpaque(false);
        lower.setPreferredSize(new Dimension(0, 470));
        lower.setMinimumSize(new Dimension(0, 400));
        lower.setMaximumSize(new Dimension(Integer.MAX_VALUE, 470));
        lower.setAlignmentX(Component.LEFT_ALIGNMENT);
        lower.add(taoTheLichChamSoc(), BorderLayout.CENTER);

        JPanel rightColumn = new JPanel();
        rightColumn.setOpaque(false);
        rightColumn.setLayout(new BoxLayout(rightColumn, BoxLayout.Y_AXIS));
        rightColumn.setPreferredSize(new Dimension(280, 0));
        rightColumn.setMinimumSize(new Dimension(250, 0));
        rightColumn.setMaximumSize(new Dimension(300, Integer.MAX_VALUE));

        rightColumn.add(taoTheLichHomNay());
        rightColumn.add(Box.createVerticalStrut(12));
        rightColumn.add(taoTheNhacNho());

        lower.add(rightColumn, BorderLayout.EAST);
        main.add(lower);

        JScrollPane sc = new JScrollPane(main);
        sc.setBorder(BorderFactory.createEmptyBorder());
        sc.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sc.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        sc.getViewport().setBackground(CANVAS);
        sc.setBackground(CANVAS);
        sc.getVerticalScrollBar().setUnitIncrement(16);

        return wrap(sc);
    }

    private JPanel taoWelcomeBanner() {
        BannerPanel banner = new BannerPanel();
        banner.setLayout(new BorderLayout(12, 0));
        banner.setBorder(new EmptyBorder(13, 22, 13, 16));

        JPanel greeting = new JPanel(new BorderLayout(13, 0));
        greeting.setOpaque(false);
        JLabel sun = new JLabel(new MenuIcon("sun", new Color(238, 174, 24), 30));
        greeting.add(sun, BorderLayout.WEST);
        JPanel copy = new JPanel();
        copy.setOpaque(false);
        copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));
        JLabel title = text("Chào buổi làm việc, " + layTenDangNhap() + "!",
                22, true, INK);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        copy.add(title);
        copy.add(Box.createVerticalStrut(4));
        copy.add(text("Cùng xem công việc hôm nay nhé.", 13, false, new Color(86, 116, 128)));
        greeting.add(copy, BorderLayout.CENTER);
        banner.add(greeting, BorderLayout.WEST);

        JButton today = new RoundedPillButton("Hôm nay, " + LocalDate.now().format(DATE),
                new MenuIcon("calendar", new Color(50, 151, 137), 13));
        today.setFont(new Font("Segoe UI", Font.BOLD, 10));
        today.setForeground(new Color(67, 151, 139));
        today.setIconTextGap(5);
        today.setOpaque(false);
        today.setBackground(new Color(248, 253, 252, 240));
        today.setContentAreaFilled(false);
        today.setBorderPainted(false);
        today.setBorder(new EmptyBorder(4, 8, 4, 8));
        today.setFocusPainted(false);
        today.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        today.setPreferredSize(new Dimension(160, 30));
        today.setToolTipText("Xem ngày làm việc hiện tại");
        today.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Ngày làm việc: " + LocalDate.now().format(DATE), "Ngày hiện tại",
                JOptionPane.INFORMATION_MESSAGE));
        JPanel dateSlot = new JPanel(new GridBagLayout());
        dateSlot.setOpaque(false);
        dateSlot.add(today);
        banner.add(dateSlot, BorderLayout.EAST);

        banner.setAlignmentX(Component.LEFT_ALIGNMENT);
        updateBannerSize(banner);
        banner.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                updateBannerSize(banner);
            }
        });
        return banner;
    }

    private JPanel taoTheLichChamSoc() {
        JPanel card = card(new BorderLayout(0, 9), Color.WHITE);
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JPanel titleRow = new JPanel(new BorderLayout(8, 0));
        titleRow.setOpaque(false);
        JPanel title = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        title.setOpaque(false);
        title.add(text("Thú cưng đang chăm sóc", 15, true, INK));
        petCountLabel = text("Đang tải", 9, true, TEAL_DARK);
        petCountLabel.setOpaque(true);
        petCountLabel.setBackground(new Color(232, 247, 244));
        petCountLabel.setBorder(new EmptyBorder(3, 7, 3, 7));
        title.add(petCountLabel);
        titleRow.add(title, BorderLayout.WEST);
        JButton viewAll = linkButton("Xem tất cả  →");
        viewAll.addActionListener(e -> dieuHuong("Theo dõi thú cưng"));
        titleRow.add(viewAll, BorderLayout.EAST);
        header.add(titleRow);
        JLabel subtitle = text("Theo dõi các lịch chăm sóc và hẹn trong ngày",
                10, false, MUTED);
        subtitle.setBorder(new EmptyBorder(4, 0, 0, 0));
        header.add(subtitle);
        header.add(Box.createVerticalStrut(7));
        header.add(taoBoLocLichHen());
        card.add(header, BorderLayout.NORTH);
        card.add(taoBangLichHen(), BorderLayout.CENTER);
        JLabel footer = text("Dữ liệu lấy từ lịch hẹn trong hệ thống",
                9, false, MUTED);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private JPanel taoBoLocLichHen() {
        JPanel tabs = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        tabs.setOpaque(false);
        String[] filters = { "Tất cả", "Chờ xác nhận", "Đang thực hiện", "Đã hoàn tất" };
        for (String filter : filters) {
            JButton tab = new JButton(filter);
            nutLocLichHen.put(filter, tab);
            tab.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            tab.setForeground(MUTED);
            tab.setBorder(new EmptyBorder(5, 7, 5, 7));
            tab.setContentAreaFilled(false);
            tab.setBorderPainted(false);
            tab.setFocusPainted(false);
            tab.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            tab.addActionListener(e -> {
                boLocLichHen = filter;
                capNhatHienThiBoLoc();
                capNhatLichHenDashboard(lichHenHomNay);
            });
            tabs.add(tab);
        }
        capNhatHienThiBoLoc();
        return tabs;
    }

    private void capNhatHienThiBoLoc() {
        for (Map.Entry<String, JButton> entry : nutLocLichHen.entrySet()) {
            boolean selected = entry.getKey().equals(boLocLichHen);
            JButton button = entry.getValue();
            button.setForeground(selected ? TEAL_DARK : MUTED);
            button.setFont(new Font("Segoe UI", selected ? Font.BOLD : Font.PLAIN, 11));
            button.setContentAreaFilled(selected);
            button.setBackground(new Color(232, 247, 244));
        }
    }

    private JComponent taoBangLichHen() {
        JPanel table = new JPanel(new BorderLayout(0, 0));
        table.setOpaque(false);

        JPanel columns = new JPanel(new AppointmentRowLayout(38));
        columns.setOpaque(true);
        columns.setBackground(new Color(244, 247, 249));
        columns.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, LINE));

        String[] labels = {
            "Thú cưng", "Chủ nuôi", "Dịch vụ", "Trạng thái", "Giờ nhận", ""
        };
        int[] alignments = {
            SwingConstants.LEFT,
            SwingConstants.LEFT,
            SwingConstants.LEFT,
            SwingConstants.LEFT,
            SwingConstants.CENTER,
            SwingConstants.CENTER
        };

        for (int i = 0; i < labels.length; i++) {
            JLabel label = text(labels[i], 11, true, MUTED);
            label.setHorizontalAlignment(alignments[i]);
            columns.add(label);
        }

        petRows = new PetRowsPanel();
        petRows.setOpaque(true);
        petRows.setBackground(Color.WHITE);
        petRows.setLayout(new BoxLayout(petRows, BoxLayout.Y_AXIS));

        JScrollPane scroll = new JScrollPane(petRows);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        scroll.setColumnHeaderView(columns);
        if (scroll.getColumnHeader() != null) {
            scroll.getColumnHeader().setBackground(new Color(244, 247, 249));
        }

        table.add(scroll, BorderLayout.CENTER);
        return table;
    }

    private JPanel taoTheLichHomNay() {
        JPanel card = card(new BorderLayout(0, 7), Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(new Color(226, 234, 237), 13),
                new EmptyBorder(10, 11, 8, 11)));
        JPanel header = new JPanel(new BorderLayout(4, 7));
        header.setOpaque(false);
        JPanel title = new JPanel(new BorderLayout(5, 0));
        title.setOpaque(false);
        title.add(text("Lịch hẹn hôm nay", 13, true, INK), BorderLayout.CENTER);
        JButton calendar = new ToolIconButton("calendar", "Mở lịch hẹn");
        calendar.setPreferredSize(new Dimension(22, 22));
        calendar.addActionListener(e -> dieuHuong("Theo dõi thú cưng"));
        title.add(calendar, BorderLayout.EAST);
        header.add(title, BorderLayout.NORTH);
        JPanel count = new JPanel(new BorderLayout());
        count.setOpaque(false);
        JPanel upcomingCount = new JPanel(new FlowLayout(FlowLayout.LEFT, 3, 0));
        upcomingCount.setOpaque(false);
        appointmentCountLabel = text("0", 8, false, MUTED);
        upcomingCount.add(appointmentCountLabel);
        upcomingCount.add(text("lịch hẹn sắp tới", 8, false, MUTED));
        count.add(upcomingCount, BorderLayout.WEST);
        appointmentDateLabel = text(LocalDate.now().format(
                DateTimeFormatter.ofPattern("d 'tháng' M")), 8, true, TEAL_DARK);
        appointmentDateLabel.setOpaque(true);
        appointmentDateLabel.setBackground(new Color(232, 247, 244));
        appointmentDateLabel.setBorder(new EmptyBorder(3, 6, 3, 6));
        count.add(appointmentDateLabel, BorderLayout.EAST);
        header.add(count, BorderLayout.SOUTH);
        card.add(header, BorderLayout.NORTH);
        timelineRows = new JPanel(new BorderLayout());
        timelineRows.setOpaque(false);
        card.add(timelineRows, BorderLayout.CENTER);
        JButton viewSchedule = linkButton("Xem toàn bộ lịch hẹn  →");
        viewSchedule.setAlignmentX(Component.CENTER_ALIGNMENT);
        viewSchedule.addActionListener(e -> dieuHuong("Theo dõi thú cưng"));
        viewSchedule.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, LINE),
                new EmptyBorder(7, 0, 0, 0)));
        card.add(viewSchedule, BorderLayout.SOUTH);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setPreferredSize(new Dimension(280, 310));
        card.setMinimumSize(new Dimension(250, 290));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 310));
        return card;
    }

    private JPanel taoTheNhacNho() {
        JPanel reminder = new JPanel(new BorderLayout(9, 0));
        reminder.setBackground(new Color(255, 246, 232));
        reminder.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(new Color(255, 235, 206), 12),
                new EmptyBorder(10, 11, 10, 11)));
        reminder.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel icon = new JLabel(new MenuIcon("bell", new Color(238, 143, 45)));
        reminder.add(icon, BorderLayout.WEST);
        JPanel copy = new JPanel();
        copy.setOpaque(false);
        copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));
        copy.add(text("Đừng quên lịch chăm sóc hôm nay", 9, true, INK));
        copy.add(Box.createVerticalStrut(3));
        copy.add(text("Kiểm tra ghi chú và trạng thái lịch hẹn trước khi tiếp nhận.",
                8, false, MUTED));
        reminder.add(copy, BorderLayout.CENTER);
        reminder.setPreferredSize(new Dimension(280, 64));
        reminder.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        return reminder;
    }

    private JButton linkButton(String label) {
        JButton button = new JButton(label);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        button.setForeground(TEAL_DARK);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void capNhatLichHenDashboard(List<ThuCungDichVu> appointments) {
        lichHenHomNay = new ArrayList<>(appointments);
        lichHenHomNay.sort(Comparator.comparing(
                a -> a.getNgayThucHien() == null ? java.time.LocalDateTime.MIN : a.getNgayThucHien()));
        petRows.removeAll();
        List<ThuCungDichVu> filtered = new ArrayList<>();
        for (ThuCungDichVu appointment : lichHenHomNay) {
            if (phuHopBoLoc(appointment)) {
                filtered.add(appointment);
            }
        }
        petCountLabel.setText(filtered.size() + " lịch");
        capNhatDemBoLoc();
        if (filtered.isEmpty()) {
            JLabel empty = text(appointments.isEmpty()
                    ? "Hôm nay chưa có lịch chăm sóc thú cưng."
                    : "Không có lịch hẹn trong trạng thái này.",
                    11, false, MUTED);
            empty.setBorder(new EmptyBorder(24, 12, 24, 12));
            petRows.add(empty);
        } else {
            for (ThuCungDichVu appointment : filtered) {
                petRows.add(taoDongThuCung(appointment));
            }
        }
        petRows.revalidate();
        petRows.repaint();
        capNhatTimeline(lichHenHomNay);
    }

    private void capNhatDemBoLoc() {
        for (Map.Entry<String, JButton> entry : nutLocLichHen.entrySet()) {
            int count = 0;
            String filter = entry.getKey();
            for (ThuCungDichVu appointment : lichHenHomNay) {
                if ("Tất cả".equals(filter) || trangThaiPhuHop(appointment, filter)) {
                    count++;
                }
            }
            entry.getValue().setText(filter + " (" + count + ")");
        }
    }

    private boolean phuHopBoLoc(ThuCungDichVu appointment) {
        return "Tất cả".equals(boLocLichHen) || trangThaiPhuHop(appointment, boLocLichHen);
    }

    private boolean trangThaiPhuHop(ThuCungDichVu appointment, String filter) {
        TrangThaiPhieuDichVu tt = appointment.getTrangThai();
        switch (filter) {
            case "Chờ xác nhận":
                return tt == TrangThaiPhieuDichVu.DANG_KY;
            case "Đã xác nhận":
                return tt == TrangThaiPhieuDichVu.DANG_KY;
            case "Đang thực hiện":
                return tt == TrangThaiPhieuDichVu.DANG_CHAM_SOC;
            case "Đã hoàn tất":
                return tt == TrangThaiPhieuDichVu.HOAN_TAT || tt == TrangThaiPhieuDichVu.DA_THANH_TOAN;
            default:
                return true;
        }
    }

    private JPanel taoDongThuCung(ThuCungDichVu appointment) {
        JPanel row = new JPanel(new AppointmentRowLayout(66));
        row.setOpaque(true);
        row.setBackground(Color.WHITE);
        row.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, LINE));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));

        ThuCung tc = appointment.getThuCung();
        KhachHang kh = appointment.getKhachHang();
        DichVu dv = appointment.getDichVu();

        JPanel pet = new JPanel(new BorderLayout(9, 0));
        pet.setOpaque(false);
        pet.add(new JLabel(new AssetIcon(
                avatarAsset(tc), 34, 34, new PawIcon(24, TEAL)
        )), BorderLayout.WEST);

        JPanel petCopy = new JPanel();
        petCopy.setOpaque(false);
        petCopy.setLayout(new BoxLayout(petCopy, BoxLayout.Y_AXIS));
        petCopy.add(text(tc == null ? "—" : tc.getTen(), 11, true, INK));

        String giong = tc == null || tc.getGiong() == null ? "" : tc.getGiong();
        int tuoi = tc == null ? 0 : tc.getTuoi();
        petCopy.add(Box.createVerticalStrut(3));
        petCopy.add(text(giong + " · " + tuoi + " tuổi", 9, false, MUTED));
        pet.add(petCopy, BorderLayout.CENTER);

        String hoTen = kh == null || kh.getHoTen() == null ? "—" : kh.getHoTen();
        String sdt = kh == null || kh.getSoDienThoai() == null ? "" : kh.getSoDienThoai();
        String tenDV = dv == null || dv.getTenDV() == null ? "—" : dv.getTenDV();
        String moTaDV = dv == null || dv.getMoTa() == null ? "" : dv.getMoTa();
        String gio = appointment.getNgayThucHien() == null
                ? "—" : appointment.getNgayThucHien().format(TIME);

        JLabel timeLabel = text(gio, 11, false, MUTED);
        timeLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JButton more = new JButton(new DotsIcon(MUTED, INK));
        more.setToolTipText("Xem thông tin lịch hẹn");
        more.setContentAreaFilled(false);
        more.setBorderPainted(false);
        more.setFocusPainted(false);
        more.setOpaque(false);
        more.setRolloverEnabled(true);
        more.setMargin(new Insets(0, 0, 0, 0));
        more.setPreferredSize(new Dimension(32, 32));
        more.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        more.addActionListener(e -> hienThiChiTietLichHen(appointment));

        row.add(pet);
        row.add(twoLineCell(hoTen, sdt));
        row.add(twoLineCell(tenDV, moTaDV));
        row.add(badgeCell(trangThaiBadge(appointment.getTrangThai())));
        row.add(timeLabel);
        row.add(more);

        return row;
    }

    private JPanel badgeCell(JLabel badge) {
        JPanel cell = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        cell.setOpaque(false);
        cell.add(badge);
        return cell;
    }

    private JPanel twoLineCell(String primary, String secondary) {
        JPanel cell = new JPanel();
        cell.setOpaque(false);
        cell.setLayout(new BoxLayout(cell, BoxLayout.Y_AXIS));
        cell.add(text(primary == null ? "" : primary, 11, false, INK));
        cell.add(Box.createVerticalStrut(3));
        cell.add(text(secondary == null ? "" : secondary, 9, false, MUTED));
        return cell;
    }

    private JLabel trangThaiBadge(TrangThaiPhieuDichVu status) {
        String label;
        Color foreground;
        Color background;

        if (status == null) {
            label = "Không xác định";
            foreground = MUTED;
            background = new Color(244, 247, 249);
        } else {
            switch (status) {
                case DANG_KY:
                    label = "Chờ xác nhận";
                    foreground = new Color(190, 117, 38);
                    background = new Color(255, 244, 230);
                    break;
                case DANG_CHAM_SOC:
                    label = "Đang chăm sóc";
                    foreground = TEAL_DARK;
                    background = new Color(232, 247, 244);
                    break;
                case HOAN_TAT:
                    label = "Hoàn tất";
                    foreground = new Color(74, 139, 103);
                    background = new Color(236, 248, 239);
                    break;
                case DA_THANH_TOAN:
                    label = "Đã thanh toán";
                    foreground = new Color(48, 119, 190);
                    background = new Color(235, 244, 253);
                    break;
                case DA_HUY:
                    label = "Đã hủy";
                    foreground = new Color(158, 85, 84);
                    background = new Color(250, 239, 239);
                    break;
                default:
                    label = "Không xác định";
                    foreground = MUTED;
                    background = new Color(244, 247, 249);
                    break;
            }
        }

        JLabel badge = text(label, 9, true, foreground);
        badge.setOpaque(true);
        badge.setBackground(background);
        badge.setBorder(new EmptyBorder(5, 9, 5, 9));
        return badge;
    }

    private void capNhatTimeline(List<ThuCungDichVu> appointments) {
        timelineRows.removeAll();
        appointmentCountLabel.setText(String.valueOf(appointments.size()));
        if (appointments.isEmpty()) {
            JPanel emptyState = new JPanel(new GridBagLayout());
            emptyState.setOpaque(false);
            JLabel empty = text("Chưa có lịch hẹn hôm nay", 9, false, MUTED);
            emptyState.add(empty);
            timelineRows.add(emptyState, BorderLayout.CENTER);
        } else {
            int visible = Math.min(4, appointments.size());
            JPanel rows = new JPanel(new GridLayout(visible, 1));
            rows.setOpaque(false);
            for (int i = 0; i < visible; i++) {
                rows.add(taoDongTimeline(appointments.get(i)));
            }
            timelineRows.add(rows, BorderLayout.CENTER);
        }
        timelineRows.revalidate();
        timelineRows.repaint();
    }

    private JPanel taoDongTimeline(ThuCungDichVu appointment) {
        JPanel row = new JPanel(new BorderLayout(6, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, LINE));
        row.setPreferredSize(new Dimension(0, 58));
        row.setMinimumSize(new Dimension(0, 58));
        String gio = appointment.getNgayThucHien() == null ? "" : appointment.getNgayThucHien().format(TIME);
        JLabel time = text(gio, 7, false, MUTED);
        time.setPreferredSize(new Dimension(31, 18));
        row.add(time, BorderLayout.WEST);
        JPanel details = new JPanel(new BorderLayout(3, 1));
        details.setOpaque(false);
        details.setBorder(new EmptyBorder(2, 6, 2, 0));
        JPanel petAndStaff = new JPanel(new BorderLayout(3, 0));
        petAndStaff.setOpaque(false);
        ThuCung tc = appointment.getThuCung();
        DichVu dv = appointment.getDichVu();
        petAndStaff.add(text(tc == null ? "" : tc.getTen(), 8, true, INK), BorderLayout.CENTER);
        String staffName = appointment.getNhanVienSpa() == null
                ? "Chưa phân công"
                : appointment.getNhanVienSpa().getHoTen();
        JLabel staff = text(staffName, 7, false, MUTED);
        staff.setHorizontalAlignment(SwingConstants.RIGHT);
        petAndStaff.add(staff, BorderLayout.EAST);
        details.add(petAndStaff, BorderLayout.NORTH);
        String tenDV = dv == null ? "" : dv.getTenDV();
        String giong = tc == null || tc.getGiong() == null ? "" : tc.getGiong();
        details.add(text(tenDV + " · " + giong, 7, false, MUTED), BorderLayout.CENTER);
        details.add(text(trangThaiText(appointment.getTrangThai()), 7, false, TEAL_DARK),
                BorderLayout.SOUTH);
        JPanel timeline = new JPanel(new BorderLayout());
        timeline.setOpaque(false);
        timeline.setBorder(BorderFactory.createMatteBorder(0, 2, 0, 0,
                new Color(219, 232, 236)));
        timeline.add(details, BorderLayout.CENTER);
        row.add(timeline, BorderLayout.CENTER);
        return row;
    }

    private String trangThaiText(TrangThaiPhieuDichVu status) {
        if (status == null) {
            return "Không xác định";
        }
        switch (status) {
            case DANG_KY:
                return "Chờ xác nhận";
            case DANG_CHAM_SOC:
                return "Đang chăm sóc";
            case HOAN_TAT:
                return "Đã hoàn tất";
            case DA_THANH_TOAN:
                return "Đã thanh toán";
            case DA_HUY:
                return "Đã hủy";
            default:
                return status.toString();
        }
    }

    private String avatarAsset(ThuCung pet) {
        if (pet == null) {
            return "images/pets/pet_group.png";
        }
        String species = pet.getLoai() == null ? "" : pet.getLoai().toLowerCase(Locale.ROOT);
        String breed = pet.getGiong() == null ? "" : pet.getGiong().toLowerCase(Locale.ROOT);
        if (species.contains("mèo") || species.contains("meo") || species.contains("cat")) {
            return "images/pet_avatars/pet_cat_gray.png";
        }
        if (breed.contains("poodle")) {
            return "images/pet_avatars/pet_poodle.png";
        }
        if (species.contains("chó") || species.contains("cho") || species.contains("dog")) {
            return "images/pet_avatars/pet_corgi.png";
        }
        return "images/pets/pet_group.png";
    }

    private void hienThiChiTietLichHen(ThuCungDichVu appointment) {
        ThuCung tc = appointment.getThuCung();
        KhachHang kh = appointment.getKhachHang();
        DichVu dv = appointment.getDichVu();
        String message = "Mã phiếu: " + appointment.getMaSuDungDV()
                + "\nThú cưng: " + (tc == null ? "—" : tc.getTen())
                + "\nChủ nuôi: " + (kh == null ? "—" : kh.getHoTen())
                + "\nSố điện thoại: " + (kh == null ? "—" : kh.getSoDienThoai())
                + "\nDịch vụ: " + (dv == null ? "—" : dv.getTenDV())
                + "\nThời gian: " + (appointment.getNgayThucHien() == null ? "—"
                        : appointment.getNgayThucHien().format(DateTimeFormatter.ofPattern("HH:mm, dd/MM/yyyy")))
                + "\nTrạng thái: " + trangThaiText(appointment.getTrangThai());
        JOptionPane.showMessageDialog(this, message, "Chi tiết lịch hẹn", JOptionPane.INFORMATION_MESSAGE);
    }

    private JPanel sectionHeading(String title, String icon) {
        JPanel heading = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        heading.setOpaque(false);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        heading.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        if (icon == null || "sun".equals(icon)) {
            heading.add(text(title, 12, true, INK));
        } else {
            heading.add(new JLabel(new MenuIcon(icon, TEAL_DARK)));
            heading.add(text(title, 16, true, INK));
        }
        return heading;
    }

    private void updateBannerSize(BannerPanel banner) {
        int width = banner.getWidth();
        BufferedImage image = loadAsset("images/banner/banner_welcome.png");
        if (width <= 0) {
            width = Math.max(900, getWidth() - 300);
        }
        int imageWidth = (int) Math.round(width * 0.60);
        int height = image == null
                ? 120
                : Math.max(104, (int) Math.round((double) imageWidth * image.getHeight() / image.getWidth()));
        height = Math.min(136, height);
        Dimension size = new Dimension(Integer.MAX_VALUE, height);
        if (banner.getPreferredSize().height != height || banner.getMaximumSize().height != height) {
            banner.setPreferredSize(new Dimension(width, height));
            banner.setMaximumSize(size);
            banner.setMinimumSize(new Dimension(0, height));
            banner.revalidate();
        }
    }

    private JPanel wrap(JComponent content) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(content, BorderLayout.CENTER);
        return p;
    }

    private JButton action(String heading, String detail, String destination, String icon, boolean enabled) {
        JButton button = new ActionTile(icon, heading, detail);
        button.setEnabled(enabled);
        if (enabled) {
            button.addActionListener(e -> dieuHuong(destination));
        }
        button.setToolTipText(enabled ? heading : "Chức năng không thuộc vai trò hiện tại");
        return button;
    }

    static JPanel card(LayoutManager layout, Color color) {
        JPanel p = new JPanel(layout);
        p.setBackground(color);
        p.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(new Color(226, 234, 237), 14),
                new EmptyBorder(10, 12, 10, 12)));
        return p;
    }

    static JLabel text(String value, int size, boolean bold, Color color) {
        JLabel label = new JLabel(value);
        label.setFont(new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, Math.max(11, size)));
        label.setForeground(color);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    public void lamMoiTuDong() {
        taiDuLieuTongQuan();
    }

    public void taiDuLieuTongQuan() {
        if (dangTaiTongQuan) {
            canLamMoiLai = true;
            return;
        }
        dangTaiTongQuan = true;
        canLamMoiLai = false;
        new SwingWorker<List<ThuCungDichVu>, Void>() {
            @Override
            protected List<ThuCungDichVu> doInBackground() {
                TrangChuBusiness.ThongKe tk = new TrangChuBusiness().homNay();
                return tk.dangTheoDoi;
            }

            @Override
            protected void done() {
                try {
                    List<ThuCungDichVu> data = get();
                    capNhatLichHenDashboard(data);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    petRows.removeAll();
                    petRows.add(text("Tải danh sách bị gián đoạn.", 11, false, MUTED));
                    appointmentCountLabel.setText("Không tải được");
                    thongBao.setText("Tải lịch hẹn bị gián đoạn.");
                } catch (ExecutionException ex) {
                    petRows.removeAll();
                    petRows.add(text("Không thể tải lịch hẹn.", 11, false, MUTED));
                    appointmentCountLabel.setText("Không tải được");
                    Throwable cause = ex.getCause();
                    thongBao.setText("Lỗi đọc lịch: "
                            + (cause == null ? ex.getMessage() : cause.getMessage()));
                } finally {
                    dangTaiTongQuan = false;
                    if (canLamMoiLai) {
                        canLamMoiLai = false;
                        taiDuLieuTongQuan();
                    }
                }
                petRows.revalidate();
                petRows.repaint();
                timelineRows.revalidate();
                timelineRows.repaint();
            }
        }.execute();
    }

    static final class RoundedBorder extends javax.swing.border.AbstractBorder {
        private static final long serialVersionUID = 1L;
        private final Color color;
        private final int radius;

        RoundedBorder(Color color, int radius) {
            this.color = color;
            this.radius = radius;
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(1, 1, 1, 1);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(1, 1, 1, 1);
            return insets;
        }

        @Override
        public void paintBorder(Component c, Graphics graphics, int x, int y, int width, int height) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(color);
            g.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g.dispose();
        }
    }

    static final class MenuIcon implements Icon {
        private final String name;
        private final Color color;
        private final int size;

        MenuIcon(String name) {
            this(name, MUTED, 16);
        }

        MenuIcon(String name, Color color) {
            this(name, color, 16);
        }

        MenuIcon(String name, Color color, int size) {
            this.name = name;
            this.color = color;
            this.size = size;
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.translate(x, y);
            double iconScale = size / 16.0;
            g.scale(iconScale, iconScale);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean selected = component instanceof AbstractButton && ((AbstractButton) component).isSelected();
            String asset = menuAsset(name);
            BufferedImage image = asset == null || selected ? null : loadAsset(asset);
            if (image != null) {
                g.drawImage(image, 0, 0, 16, 16, component);
                g.dispose();
                return;
            }
            g.setColor(selected ? Color.WHITE : color);
            g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            switch (name) {
                case "edit":
                    g.rotate(-Math.PI / 4, 8, 8);
                    g.drawRoundRect(6, 1, 4, 11, 1, 1);
                    g.drawLine(6, 1, 8, 0);
                    g.drawLine(10, 1, 8, 0);
                    g.drawLine(6, 12, 10, 12);
                    g.drawLine(6, 12, 8, 15);
                    g.drawLine(10, 12, 8, 15);
                    break;
                case "home":
                    g.drawLine(2, 7, 8, 2);
                    g.drawLine(8, 2, 14, 7);
                    g.drawRoundRect(4, 7, 8, 7, 1, 1);
                    g.drawRect(7, 10, 3, 4);
                    break;
                case "payment":
                case "wallet":
                    g.drawRoundRect(1, 3, 14, 11, 2, 2);
                    g.drawLine(2, 6, 14, 6);
                    g.drawRoundRect(9, 8, 6, 4, 1, 1);
                    g.fillOval(11, 9, 1, 1);
                    break;
                case "intake":
                case "paw":
                    g.fillOval(6, 1, 4, 4);
                    g.fillOval(1, 5, 4, 4);
                    g.fillOval(11, 5, 4, 4);
                    g.fillOval(3, 1, 3, 4);
                    g.fillOval(10, 1, 3, 4);
                    g.fill(new java.awt.geom.Ellipse2D.Double(4, 8, 8, 6));
                    break;
                case "pets":
                    g.drawArc(2, 1, 12, 13, 35, 285);
                    g.drawLine(3, 6, 6, 8);
                    g.drawLine(6, 8, 8, 6);
                    g.drawLine(8, 6, 11, 8);
                    g.drawLine(11, 8, 14, 6);
                    break;
                case "settings":
                    g.drawOval(3, 3, 10, 10);
                    g.drawOval(6, 6, 4, 4);
                    g.drawLine(8, 0, 8, 3);
                    g.drawLine(8, 13, 8, 16);
                    g.drawLine(0, 8, 3, 8);
                    g.drawLine(13, 8, 16, 8);
                    g.drawLine(2, 2, 4, 4);
                    g.drawLine(12, 12, 14, 14);
                    g.drawLine(2, 14, 4, 12);
                    g.drawLine(12, 4, 14, 2);
                    break;
                case "report":
                    g.drawRoundRect(3, 1, 10, 14, 1, 1);
                    g.drawLine(5, 5, 11, 5);
                    g.drawLine(5, 8, 11, 8);
                    g.drawLine(5, 11, 9, 11);
                    break;
                case "statistics":
                    g.drawLine(2, 14, 14, 14);
                    g.drawLine(3, 12, 6, 8);
                    g.drawLine(6, 8, 9, 10);
                    g.drawLine(9, 10, 13, 3);
                    g.drawLine(10, 3, 13, 3);
                    g.drawLine(13, 3, 13, 6);
                    break;
                case "spark":
                    g.drawLine(8, 1, 8, 4);
                    g.drawLine(8, 12, 8, 15);
                    g.drawLine(1, 8, 4, 8);
                    g.drawLine(12, 8, 15, 8);
                    g.drawLine(3, 3, 5, 5);
                    g.drawLine(11, 11, 13, 13);
                    g.drawLine(3, 13, 5, 11);
                    g.drawLine(11, 5, 13, 3);
                    g.drawOval(6, 6, 4, 4);
                    break;
                case "sun":
                    g.drawOval(5, 5, 6, 6);
                    g.drawLine(8, 0, 8, 3);
                    g.drawLine(8, 13, 8, 16);
                    g.drawLine(0, 8, 3, 8);
                    g.drawLine(13, 8, 16, 8);
                    g.drawLine(2, 2, 4, 4);
                    g.drawLine(12, 12, 14, 14);
                    g.drawLine(2, 14, 4, 12);
                    g.drawLine(12, 4, 14, 2);
                    break;
                case "help":
                    g.drawOval(2, 2, 12, 12);
                    g.drawString("?", 6, 12);
                    break;
                case "calendar":
                case "addCalendar":
                    g.drawRoundRect(2, 3, 12, 11, 1, 1);
                    g.drawLine(2, 6, 14, 6);
                    g.drawLine(5, 1, 5, 5);
                    g.drawLine(11, 1, 11, 5);
                    if ("addCalendar".equals(name)) {
                        g.drawLine(8, 8, 8, 12);
                        g.drawLine(6, 10, 10, 10);
                    }
                    break;
                case "coins":
                    g.drawOval(2, 2, 9, 5);
                    g.drawArc(2, 4, 9, 5, 180, 180);
                    g.drawArc(2, 7, 9, 5, 180, 180);
                    g.drawOval(7, 5, 8, 5);
                    break;
                case "receipt":
                    g.drawRoundRect(3, 1, 10, 14, 1, 1);
                    g.drawLine(5, 5, 11, 5);
                    g.drawLine(5, 8, 11, 8);
                    g.drawLine(5, 11, 9, 11);
                    break;
                case "search":
                    g.drawOval(2, 2, 9, 9);
                    g.drawLine(10, 10, 15, 15);
                    break;
                case "bell":
                    g.drawArc(3, 2, 10, 12, 0, 180);
                    g.drawLine(3, 8, 3, 12);
                    g.drawLine(13, 8, 13, 12);
                    g.drawLine(2, 12, 14, 12);
                    g.drawArc(6, 11, 4, 4, 180, 180);
                    g.setColor(new Color(230, 82, 72));
                    g.fillOval(12, 1, 4, 4);
                    break;
                case "profile":
                    g.drawOval(5, 1, 7, 7);
                    g.drawArc(2, 8, 13, 9, 0, 180);
                    break;
                case "logout":
                    g.drawLine(1, 8, 9, 8);
                    g.drawLine(6, 5, 9, 8);
                    g.drawLine(6, 11, 9, 8);
                    g.drawLine(10, 2, 14, 2);
                    g.drawLine(14, 2, 14, 14);
                    g.drawLine(14, 14, 10, 14);
                    break;
                default:
                    break;
            }
            g.dispose();
        }
    }

    static String menuAsset(String iconName) {
        switch (iconName) {
            case "home":
                return "icons/menu/ic_home.png";
            case "payment":
                return "icons/menu/ic_payment.png";
            case "intake":
                return "icons/menu/ic_reception.png";
            case "pets":
                return "icons/menu/ic_tracking.png";
            case "settings":
                return "icons/menu/ic_system.png";
            case "report":
                return "icons/menu/ic_report.png";
            case "statistics":
                return "icons/menu/ic_statistics.png";
            case "help":
                return "icons/menu/ic_help.png";
            case "logout":
                return "icons/menu/ic_logout.png";
            default:
                return null;
        }
    }

    static String actionAsset(String iconName) {
        switch (iconName) {
            case "paw":
                return "icons/action/ic_action_reception.png";
            case "wallet":
                return "icons/action/ic_action_payment.png";
            default:
                return "icons/action/ic_action_appointment.png";
        }
    }

    static BufferedImage loadAsset(String relativePath) {
        return AssetImages.load(relativePath);
    }

    static final class AssetImages {
        private static final Map<String, BufferedImage> CACHE = new HashMap<>();
        private static final Map<String, Boolean> MISSING = new HashMap<>();

        private AssetImages() {
        }

        static synchronized BufferedImage load(String relativePath) {
            String path = ASSET_ROOT + relativePath;
            if (CACHE.containsKey(path)) {
                return CACHE.get(path);
            }
            try {
                java.net.URL resource = DashboardPanel.class.getClassLoader().getResource(path);
                if (resource != null) {
                    BufferedImage image = ImageIO.read(resource);
                    if (image != null) {
                        CACHE.put(path, image);
                        return image;
                    }
                }

                Path current = Paths.get(System.getProperty("user.dir")).toAbsolutePath().normalize();
                for (int level = 0; current != null && level < 7; level++, current = current.getParent()) {
                    Path candidate = current.resolve(path).normalize();
                    if (Files.isRegularFile(candidate)) {
                        BufferedImage image = ImageIO.read(candidate.toFile());
                        if (image != null) {
                            CACHE.put(path, image);
                            return image;
                        }
                    }
                }
                if (!MISSING.containsKey(path)) {
                    MISSING.put(path, Boolean.TRUE);
                }
            } catch (IOException | SecurityException ex) {
                MISSING.put(path, Boolean.TRUE);
            }
            return null;
        }
    }

    static class AssetIcon implements Icon {
        private final String path;
        private final int width;
        private final int height;
        private final Icon fallback;

        AssetIcon(String path, int width, int height, Icon fallback) {
            this.path = path;
            this.width = width;
            this.height = height;
            this.fallback = fallback;
        }

        @Override
        public int getIconWidth() {
            return width;
        }

        @Override
        public int getIconHeight() {
            return height;
        }

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            BufferedImage image = loadAsset(path);
            if (image == null) {
                if (fallback != null) {
                    int fx = x + (width - fallback.getIconWidth()) / 2;
                    int fy = y + (height - fallback.getIconHeight()) / 2;
                    fallback.paintIcon(component, graphics, fx, fy);
                }
                return;
            }
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            drawImageContain(g, image, x, y, width, height, component);
            g.dispose();
        }
    }

    static final class ActionIcon extends AssetIcon {
        ActionIcon(String name) {
            super(actionAsset(name), 52, 40, new MenuIcon(name, TEAL_DARK, 22));
        }
    }

    static final class ToolIconButton extends JButton {
        private static final long serialVersionUID = 1L;
        ToolIconButton(String iconName, String tooltip) {
            super(new MenuIcon(iconName, new Color(51, 84, 96)));
            setToolTipText(tooltip);
            setPreferredSize(new Dimension(32, 34));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
    }

    static final class PlaceholderTextField extends JTextField {
        private static final long serialVersionUID = 1L;
        private final String placeholder;

        PlaceholderTextField(String placeholder) {
            this.placeholder = placeholder;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (getText().isEmpty() && !isFocusOwner()) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g.setColor(new Color(126, 145, 153));
                Insets insets = getInsets();
                FontMetrics metrics = g.getFontMetrics(getFont());
                int baseline = (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent();
                g.drawString(placeholder, insets.left, baseline);
                g.dispose();
            }
        }
    }

    private static final class PetRowsPanel extends JPanel implements Scrollable {
        private static final long serialVersionUID = 1L;

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 24;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(24, visibleRect.height - 24);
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

    private static final class AppointmentRowLayout implements LayoutManager {
        private static final int PAD_X = 12;
        private static final int GAP = 8;
        private static final int STATUS_W = 118;
        private static final int TIME_W = 64;
        private static final int ACTION_W = 30;
        private final int rowHeight;

        AppointmentRowLayout(int rowHeight) {
            this.rowHeight = rowHeight;
        }

        @Override
        public void addLayoutComponent(String name, Component comp) {
        }

        @Override
        public void removeLayoutComponent(Component comp) {
        }

        @Override
        public Dimension preferredLayoutSize(Container parent) {
            Insets in = parent.getInsets();
            return new Dimension(0, rowHeight + in.top + in.bottom);
        }

        @Override
        public Dimension minimumLayoutSize(Container parent) {
            return preferredLayoutSize(parent);
        }

        @Override
        public void layoutContainer(Container parent) {
            int count = parent.getComponentCount();
            if (count == 0) {
                return;
            }
            Insets in = parent.getInsets();
            int availW = Math.max(0, parent.getWidth() - in.left - in.right - PAD_X * 2);
            int availH = Math.max(0, parent.getHeight() - in.top - in.bottom);
            int fixed = STATUS_W + TIME_W + ACTION_W + GAP * 5;
            int flex = Math.max(180, availW - fixed);

            int w0 = (int) Math.round(flex * 0.32);
            int w1 = (int) Math.round(flex * 0.26);
            int w2 = Math.max(60, flex - w0 - w1);
            int[] widths = { w0, w1, w2, STATUS_W, TIME_W, ACTION_W };

            int x = in.left + PAD_X;
            for (int i = 0; i < count && i < widths.length; i++) {
                Component comp = parent.getComponent(i);
                Dimension pref = comp.getPreferredSize();
                int ch = Math.min(availH, Math.max(1, pref.height));
                int cy = in.top + (availH - ch) / 2;
                comp.setBounds(x, cy, widths[i], ch);
                x += widths[i] + GAP;
            }
        }
    }

    static final class DotsIcon implements Icon {
        private final Color color;
        private final Color rolloverColor;

        DotsIcon(Color color, Color rolloverColor) {
            this.color = color;
            this.rolloverColor = rolloverColor;
        }

        @Override
        public int getIconWidth() {
            return 18;
        }

        @Override
        public int getIconHeight() {
            return 18;
        }

        @Override
        public void paintIcon(Component c, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean hover = c instanceof AbstractButton && ((AbstractButton) c).getModel().isRollover();
            g.setColor(hover ? rolloverColor : color);
            double d = 3.5;
            double cy = y + (getIconHeight() - d) / 2.0;
            g.fill(new java.awt.geom.Ellipse2D.Double(x + 1.5, cy, d, d));
            g.fill(new java.awt.geom.Ellipse2D.Double(x + 7.25, cy, d, d));
            g.fill(new java.awt.geom.Ellipse2D.Double(x + 13.0, cy, d, d));
            g.dispose();
        }
    }

    private static final class DashboardScrollPanel extends JPanel implements Scrollable {
        private static final long serialVersionUID = 1L;
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 15;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(15, visibleRect.height - 15);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return true;
        }
    }

    private static final class RoundedPillButton extends JButton {
        private static final long serialVersionUID = 1L;
        RoundedPillButton(String text, Icon icon) {
            super(text, icon);
            setHorizontalAlignment(SwingConstants.CENTER);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(getModel().isRollover()
                    ? new Color(255, 255, 255, 250)
                    : new Color(248, 253, 252, 240));
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                    getHeight(), getHeight());
            g.setColor(new Color(225, 241, 238));
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                    getHeight(), getHeight());
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static final class ActionTile extends JButton {
        private static final long serialVersionUID = 1L;
        private final JLabel badge;
        private final JLabel title;
        private final JLabel detail;

        ActionTile(String icon, String titleText, String detailText) {
            badge = new JLabel(new ActionIcon(icon));
            badge.setHorizontalAlignment(SwingConstants.CENTER);
            badge.setPreferredSize(new Dimension(54, 42));

            title = new JLabel(titleText);
            title.setFont(new Font("Segoe UI", Font.BOLD, 13));
            title.setForeground(INK);
            detail = new JLabel(detailText);
            detail.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            detail.setForeground(MUTED);

            JPanel copy = new JPanel();
            copy.setOpaque(false);
            copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));
            title.setAlignmentX(Component.LEFT_ALIGNMENT);
            detail.setAlignmentX(Component.LEFT_ALIGNMENT);
            copy.add(title);
            copy.add(Box.createVerticalStrut(4));
            copy.add(detail);

            setLayout(new BorderLayout(11, 0));
            setBorder(new EmptyBorder(8, 12, 8, 11));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            add(badge, BorderLayout.WEST);
            add(copy, BorderLayout.CENTER);
            JLabel arrow = new JLabel("›");
            arrow.setFont(new Font("Segoe UI", Font.PLAIN, 24));
            arrow.setForeground(TEAL_DARK);
            add(arrow, BorderLayout.EAST);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color fill = isEnabled()
                    ? (getModel().isRollover() ? new Color(225, 247, 243) : new Color(247, 253, 252))
                    : new Color(247, 248, 248);
            g.setColor(fill);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 13, 13);
            g.setColor(isEnabled() ? new Color(173, 226, 218) : LINE);
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 13, 13);
            g.dispose();
            title.setForeground(isEnabled() ? INK : MUTED);
            detail.setForeground(isEnabled() ? MUTED : new Color(156, 165, 168));
            super.paintComponent(graphics);
        }
    }

    static final class PawIcon implements Icon {
        private final int size;
        private final Color color;

        PawIcon(int size, Color color) {
            this.size = size;
            this.color = color;
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        @Override
        public void paintIcon(Component c, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.translate(x, y);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(color);
            int scale = Math.max(2, size / 4);
            g.fillOval(scale, scale / 3, scale - 2, scale);
            g.fillOval(scale * 2, 0, scale - 2, scale);
            g.fillOval(scale * 3, scale / 3, scale - 2, scale);
            g.fillOval(scale / 2, scale * 7 / 5, scale - 2, scale);
            g.fillOval(scale * 3, scale * 7 / 5, scale - 2, scale);
            g.fill(new java.awt.geom.Ellipse2D.Double(scale * 1.2, scale * 1.7, scale * 1.8, scale * 1.6));
            g.dispose();
        }
    }

    private static final class BannerPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        BannerPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setPaint(new GradientPaint(0, 0, new Color(224, 248, 243), getWidth(), getHeight(),
                    new Color(236, 248, 247)));
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
            BufferedImage banner = loadAsset("images/banner/banner_welcome.png");
            if (banner != null) {
                Shape oldClip = g.getClip();
                g.clip(new java.awt.geom.RoundRectangle2D.Float(
                        0, 0, getWidth(), getHeight(), 18, 18));
                int imageX = (int) Math.round(getWidth() * 0.10);
                drawImageContain(g, banner, imageX, 0,
                        getWidth() - imageX, getHeight(), this);
                g.setClip(oldClip);
            }
            g.dispose();
        }
    }

    static void drawImageContain(Graphics2D graphics, BufferedImage image,
            int x, int y, int width, int height, Component observer) {
        if (image == null || width <= 0 || height <= 0) {
            return;
        }
        double scale = Math.min((double) width / image.getWidth(), (double) height / image.getHeight());
        int drawWidth = Math.max(1, (int) Math.round(image.getWidth() * scale));
        int drawHeight = Math.max(1, (int) Math.round(image.getHeight() * scale));
        int drawX = x + (width - drawWidth) / 2;
        int drawY = y + (height - drawHeight) / 2;
        graphics.drawImage(image, drawX, drawY, drawWidth, drawHeight, observer);
    }
}
