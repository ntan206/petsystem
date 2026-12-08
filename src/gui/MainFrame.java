
package gui;

import business.*;
import enums.VaiTro;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.RoundRectangle2D;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final Color SIDE_BG = new Color(0xF2FAF8);
    private static final Color HOVER_BG = new Color(0xDDF0EC);

    private static final int TOP_H = 64;

    private static final Font ICON_FONT =
            new Font("Segoe UI Symbol", Font.PLAIN, 15);

    private final JPanel cards = new JPanel(new CardLayout());
    private final JPanel menu = new JPanel();

    private final Map<String, NavItem> links = new LinkedHashMap<>();
    private final Map<String, JPanel> pages = new LinkedHashMap<>();
    private final Map<String, NavGroup> pageGroups = new LinkedHashMap<>();
    private final List<NavGroup> groups = new ArrayList<>();
    private final Timer autoRefreshTimer;

    private String current;

    public MainFrame(Runnable backToLogin) {

        setTitle("PIOX Pet Shop & Care");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setSize(1280, 780);
        setMinimumSize(new Dimension(1040, 680));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiKit.BG);

        // ==================== SIDEBAR ====================

        JPanel side = new JPanel(new BorderLayout());
        side.setPreferredSize(new Dimension(236, 0));
        side.setBackground(SIDE_BG);

        side.setBorder(
                BorderFactory.createMatteBorder(
                        0, 0, 0, 1, UiKit.BORDER
                )
        );

        // Brand
        JPanel brand = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 0)
        );

        brand.setOpaque(false);
        brand.setPreferredSize(new Dimension(236, TOP_H));
        brand.setBorder(new EmptyBorder(12, 10, 0, 0));

        JLabel paw = new JLabel("\uD83D\uDC3E");
        paw.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
        paw.setForeground(UiKit.PRIMARY);

        JPanel brandTxt = new JPanel(new GridLayout(2, 1));
        brandTxt.setOpaque(false);

        brandTxt.add(
                UiKit.label(
                        "PIOX",
                        new Font("Segoe UI", Font.BOLD, 20),
                        UiKit.TEXT
                )
        );

        brandTxt.add(
                UiKit.label(
                        "PET SHOP & CARE",
                        new Font("Segoe UI", Font.BOLD, 9),
                        UiKit.PRIMARY_DARK
                )
        );

        brand.add(paw);
        brand.add(brandTxt);

        // Navigation heading
        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);

        north.add(brand, BorderLayout.NORTH);

        JLabel nav = UiKit.label(
                "ĐIỀU HƯỚNG",
                new Font("Segoe UI", Font.BOLD, 10),
                UiKit.MUTED
        );

        nav.setBorder(new EmptyBorder(18, 22, 8, 0));

        north.add(nav, BorderLayout.SOUTH);
        side.add(north, BorderLayout.NORTH);

        // Navigation menu
        menu.setOpaque(false);
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBorder(new EmptyBorder(0, 12, 8, 12));

        JScrollPane menuScroll = new JScrollPane(menu);
        menuScroll.setBorder(null);
        menuScroll.setOpaque(false);
        menuScroll.getViewport().setOpaque(false);
        menuScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        menuScroll.getVerticalScrollBar().setUnitIncrement(14);
        menuScroll.getVerticalScrollBar().setPreferredSize(new Dimension(6, 0));

        side.add(menuScroll, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel(new GridLayout(2, 1, 0, 10));
        footer.setOpaque(false);

        footer.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(
                                1, 0, 0, 0, UiKit.BORDER
                        ),
                        new EmptyBorder(14, 12, 14, 12)
                )
        );

        JPanel me = UiKit.card(new BorderLayout(10, 0));
        me.setBorder(new EmptyBorder(8, 10, 8, 10));

        me.add(UiKit.avatar(38), BorderLayout.WEST);

        JPanel meTxt = new JPanel(new GridLayout(2, 1));
        meTxt.setOpaque(false);

        meTxt.add(UiKit.bold(PhienLamViec.tenHienThi()));
        meTxt.add(
                UiKit.muted(
                        String.valueOf(PhienLamViec.getVaiTro())
                )
        );

        me.add(meTxt, BorderLayout.CENTER);

        JButton logout = UiKit.danger("Đăng xuất");
        logout.setIcon(taoIconDangXuat(UiKit.DANGER));
        logout.setIconTextGap(8);

        logout.addActionListener(e -> {

            if (!UiKit.xacNhan(this, "Bạn muốn đăng xuất?")) {
                return;
            }

            new AuthBusiness().dangXuat();

            dispose();
            backToLogin.run();
        });

        footer.add(me);
        footer.add(logout);

        side.add(footer, BorderLayout.SOUTH);

        // ==================== TOP BAR ====================

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.setPreferredSize(new Dimension(0, TOP_H));

        top.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(
                                0, 0, 1, 0, UiKit.BORDER
                        ),
                        new EmptyBorder(12, 22, 12, 22)
                )
        );

        JPanel info = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 12, 0)
        );

        info.setOpaque(false);

        JLabel date = UiKit.label(
                "Hôm nay  " + LocalDate.now().format(
                        DateTimeFormatter.ofPattern("dd/MM/yyyy")
                ),
                UiKit.F_SMALL,
                UiKit.TEXT
        );

        date.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(UiKit.BORDER, 1, true),
                        new EmptyBorder(7, 12, 7, 12)
                )
        );

        info.add(date);

        JPanel user = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 0)
        );

        user.setOpaque(false);

        user.add(UiKit.avatar(32));
        user.add(UiKit.bold(PhienLamViec.tenHienThi()));

        info.add(user);

        top.add(info, BorderLayout.EAST);

        JPanel center = new JPanel(new BorderLayout());

        center.add(top, BorderLayout.NORTH);
        center.add(cards, BorderLayout.CENTER);

        root.add(side, BorderLayout.WEST);
        root.add(center, BorderLayout.CENTER);

        add(root);

        // ==================== PHÂN QUYỀN ====================

        VaiTro role = PhienLamViec.getVaiTro();

        // Trang chủ: tất cả vai trò
        addPage(
                "Trang chủ",
                "\u2302",
                new DashboardPanel(this::show)
        );

        // Chủ cửa hàng và nhân viên bán hàng
        if (role == VaiTro.CHU_CUA_HANG
                || role == VaiTro.BAN_HANG) {

            addPage(
                    "Tiếp nhận thú cưng",
                    "\u271A",
                    new TiepNhanPanel()
            );

            addPage(
                    "Thanh toán",
                    "\u25A4",
                    new ThanhToanPanel(this::lamMoiTatCaTrang)
            );
        }

        // Chủ cửa hàng và nhân viên chăm sóc
        if (role == VaiTro.CHU_CUA_HANG
                || role == VaiTro.SPA) {

            addPage(
                    "Theo dõi thú cưng",
                    "\u2661",
                    new TheoDoiPanel()
            );
        }

        // ==================== CHỦ CỬA HÀNG / ADMIN ====================

        if (role == VaiTro.CHU_CUA_HANG) {

            NavGroup sysGroup = addGroup("Quản lý hệ thống", "\u2699");
            addGroupPage(sysGroup, "Quản lý sản phẩm", "\u25A3", new SanPhamPanel());
            addGroupPage(sysGroup, "Quản lý dịch vụ", "\u2726", new DichVuPanel());
            addGroupPage(sysGroup, "Quản lý khuyến mãi", "\u2605", new KhuyenMaiPanel());
            addGroupPage(sysGroup, "Quản lý nhân viên", "\u263A", new TaiKhoanPanel());

            NavGroup reportGroup = addGroup("Thống kê & Báo cáo", "\u25A4");
            addGroupPage(reportGroup, "Thống kê", "\u25A4", new LichSuHoaDonPanel());
            addGroupPage(reportGroup, "Báo cáo", "\u2630", new BaoCaoPanel());
        }

        show("Trang chủ");

        autoRefreshTimer = new Timer(3000, e -> {
            if (isDisplayable() && isVisible()) {
                lamMoiTrangHienTai();
            }
        });
        autoRefreshTimer.setRepeats(true);
        autoRefreshTimer.start();

        addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                lamMoiTrangHienTai();
            }
        });
    }

    @Override
    public void dispose() {
        if (autoRefreshTimer != null) {
            autoRefreshTimer.stop();
        }
        super.dispose();
    }

    private static Icon taoIconDangXuat(Color color) {
        return new Icon() {
            @Override
            public int getIconWidth() {
                return 16;
            }

            @Override
            public int getIconHeight() {
                return 16;
            }

            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.translate(x, y);
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                // Khung cửa bên trái
                g2.drawLine(7, 2, 3, 2);
                g2.drawLine(3, 2, 3, 14);
                g2.drawLine(3, 14, 7, 14);
                // Mũi tên thoát sang phải
                g2.drawLine(7, 8, 14, 8);
                g2.drawLine(11, 5, 14, 8);
                g2.drawLine(11, 11, 14, 8);
                g2.dispose();
            }
        };
    }

    // ==================== ADD PAGE & GROUP ====================

    private void addPage(String name, String icon, JPanel page) {

        cards.add(page, name);
        pages.put(name, page);

        NavItem b = createNavItem(name, icon, false);
        links.put(name, b);

        menu.add(b);
        menu.add(Box.createVerticalStrut(4));
    }

    private NavGroup addGroup(String title, String icon) {
        NavGroup group = new NavGroup(title, icon, () -> {
            menu.revalidate();
            menu.repaint();
        });
        groups.add(group);
        menu.add(group);
        menu.add(Box.createVerticalStrut(4));
        return group;
    }

    private void addGroupPage(NavGroup group, String name, String icon, JPanel page) {
        cards.add(page, name);
        pages.put(name, page);
        pageGroups.put(name, group);

        NavItem child = createNavItem(name, icon, true);
        links.put(name, child);
        group.addChild(child);
    }

    private NavItem createNavItem(String name, String icon, boolean subItem) {
        NavItem b = new NavItem(name, icon, subItem);

        b.addMouseListener(new MouseAdapter() {

            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    show(name);
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                b.hover = true;
                b.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                b.hover = false;
                b.repaint();
            }
        });
        return b;
    }

    // ==================== NAVIGATION ====================

    private void show(String name) {

        if (!links.containsKey(name)) {
            return;
        }

        current = name;

        ((CardLayout) cards.getLayout()).show(cards, name);

        links.forEach((k, b) -> b.setActive(k.equals(name)));

        NavGroup activeGroup = pageGroups.get(name);
        if (activeGroup != null && !activeGroup.expanded) {
            activeGroup.setExpanded(true);
        }
        for (NavGroup g : groups) {
            g.setContainsActive(g == activeGroup);
        }

        lamMoiTrangHienTai();
    }

    private void lamMoiTrangHienTai() {
        if (current == null) {
            return;
        }
        JPanel page = pages.get(current);
        if (page instanceof Screen.Refreshable refreshable) {
            refreshable.lamMoiTuDong();
        }
    }

    private void lamMoiTatCaTrang() {
        for (JPanel page : pages.values()) {
            if (page instanceof Screen.Refreshable refreshable) {
                refreshable.lamMoiTuDong();
            }
        }
    }

    // ==================== NAV GROUP ====================

    private static final class NavGroup extends JPanel {

        private static final long serialVersionUID = 1L;

        private final NavGroupHeader header;
        private final JPanel childrenPanel;
        private final Runnable onToggle;
        private boolean expanded = false;

        NavGroup(String title, String icon, Runnable onToggle) {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setOpaque(false);
            setAlignmentX(LEFT_ALIGNMENT);

            this.onToggle = onToggle;
            this.header = new NavGroupHeader(title, icon);
            this.header.addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    if (SwingUtilities.isLeftMouseButton(e)) {
                        setExpanded(!expanded);
                    }
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    header.hover = true;
                    header.repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    header.hover = false;
                    header.repaint();
                }
            });

            this.childrenPanel = new JPanel();
            this.childrenPanel.setLayout(new BoxLayout(childrenPanel, BoxLayout.Y_AXIS));
            this.childrenPanel.setOpaque(false);
            this.childrenPanel.setAlignmentX(LEFT_ALIGNMENT);
            this.childrenPanel.setBorder(new EmptyBorder(3, 12, 2, 0));
            this.childrenPanel.setVisible(false);

            add(header);
            add(childrenPanel);
        }

        void addChild(NavItem item) {
            childrenPanel.add(item);
            childrenPanel.add(Box.createVerticalStrut(3));
        }

        void setExpanded(boolean exp) {
            this.expanded = exp;
            childrenPanel.setVisible(exp);
            header.setExpanded(exp);
            revalidate();
            repaint();
            if (onToggle != null) {
                onToggle.run();
            }
        }

        void setContainsActive(boolean hasActive) {
            header.setContainsActive(hasActive);
        }
    }

    private static final class NavGroupHeader extends JPanel {

        private static final long serialVersionUID = 1L;

        private final JLabel ic;
        private final JLabel tx;
        private final JLabel arrow;
        private boolean hover;
        private boolean containsActive;

        NavGroupHeader(String text, String icon) {
            super(new BorderLayout(12, 0));
            setOpaque(false);
            setBorder(new EmptyBorder(0, 14, 0, 12));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            ic = new JLabel(icon, SwingConstants.CENTER);
            ic.setFont(ICON_FONT);
            ic.setForeground(UiKit.PRIMARY_DARK);
            ic.setPreferredSize(new Dimension(20, 20));

            tx = new JLabel(text);
            tx.setFont(UiKit.F_BASE);
            tx.setForeground(UiKit.TEXT);

            arrow = new JLabel("\u25B8", SwingConstants.CENTER);
            arrow.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 12));
            arrow.setForeground(UiKit.MUTED);

            add(ic, BorderLayout.WEST);
            add(tx, BorderLayout.CENTER);
            add(arrow, BorderLayout.EAST);

            setPreferredSize(new Dimension(210, 42));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setAlignmentX(LEFT_ALIGNMENT);
        }

        void setExpanded(boolean expanded) {
            arrow.setText(expanded ? "\u25BE" : "\u25B8");
            repaint();
        }

        void setContainsActive(boolean active) {
            this.containsActive = active;
            tx.setFont(active ? UiKit.F_BOLD : UiKit.F_BASE);
            tx.setForeground(active ? UiKit.PRIMARY_DARK : UiKit.TEXT);
            arrow.setForeground(active ? UiKit.PRIMARY_DARK : UiKit.MUTED);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (hover || containsActive) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hover ? HOVER_BG : new Color(0xE6F4F1));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }

    // ==================== NAV ITEM ====================

    private static final class NavItem extends JPanel {

        private static final long serialVersionUID = 1L;

        private final JLabel ic;
        private final JLabel tx;
        private final boolean subItem;

        private boolean hover;
        private boolean active;

        NavItem(String text, String icon, boolean subItem) {

            super(new BorderLayout(subItem ? 10 : 12, 0));
            this.subItem = subItem;

            setOpaque(false);
            setBorder(new EmptyBorder(0, subItem ? 12 : 14, 0, 10));

            setCursor(
                    Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
            );

            ic = new JLabel(icon, SwingConstants.CENTER);
            ic.setFont(subItem ? new Font("Segoe UI Symbol", Font.PLAIN, 13) : ICON_FONT);
            ic.setPreferredSize(new Dimension(subItem ? 16 : 20, 20));

            tx = new JLabel(text);
            tx.setFont(subItem ? new Font("Segoe UI", Font.PLAIN, 13) : UiKit.F_BASE);

            add(ic, BorderLayout.WEST);
            add(tx, BorderLayout.CENTER);

            int h = subItem ? 36 : 42;
            setPreferredSize(new Dimension(subItem ? 196 : 210, h));

            setMaximumSize(
                    new Dimension(Integer.MAX_VALUE, h)
            );

            setAlignmentX(LEFT_ALIGNMENT);

            setActive(false);
        }

        void setActive(boolean a) {

            active = a;

            Color fg = a ? Color.WHITE : UiKit.TEXT;

            ic.setForeground(
                    a ? Color.WHITE : UiKit.PRIMARY_DARK
            );

            tx.setForeground(fg);

            if (subItem) {
                tx.setFont(new Font("Segoe UI", a ? Font.BOLD : Font.PLAIN, 13));
            } else {
                tx.setFont(a ? UiKit.F_BOLD : UiKit.F_BASE);
            }

            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {

            if (active || hover) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(
                        active ? UiKit.PRIMARY : HOVER_BG
                );

                g2.fill(
                        new RoundRectangle2D.Float(
                                0,
                                0,
                                getWidth(),
                                getHeight(),
                                12,
                                12
                        )
                );

                g2.dispose();
            }

            super.paintComponent(g);
        }
    }
}
