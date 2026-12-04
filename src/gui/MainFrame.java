
package gui;

import business.*;

import enums.VaiTro;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import java.util.LinkedHashMap;
import java.util.Map;


public class MainFrame extends JFrame {

    private static final Color SIDE_BG = new Color(0xF2FAF8);
    private static final Color HOVER_BG = new Color(0xDDF0EC);

    private static final int TOP_H = 64;

    private static final Font ICON_FONT =
            new Font("Segoe UI Symbol", Font.PLAIN, 15);

    private final JPanel cards = new JPanel(new CardLayout());
    private final JPanel menu = new JPanel();

    private final Map<String, NavItem> links = new LinkedHashMap<>();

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
        menu.setBorder(new EmptyBorder(0, 12, 0, 12));

        side.add(menu, BorderLayout.CENTER);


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

        JButton logout = UiKit.danger("\u21AA  Đăng xuất");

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


        addPage(
                "Trang chủ",
                "\u2302",
                new DashboardPanel(this::show)
        );

        VaiTro role = PhienLamViec.getVaiTro();

        if (role == VaiTro.CHU_CUA_HANG || role == VaiTro.BAN_HANG) {

            addPage(
                    "Tiếp nhận thú cưng",
                    "\u271A",
                    new TiepNhanPanel()
            );

            addPage(
                    "Thanh toán",
                    "\u25A4",
                    new ThanhToanPanel()
            );
        }

        if (role == VaiTro.CHU_CUA_HANG || role == VaiTro.SPA) {

            addPage(
                    "Theo dõi thú cưng",
                    "\u2661",
                    new TheoDoiPanel()
            );
        }

        if (role == VaiTro.CHU_CUA_HANG) {

            addPage(
                    "Sản phẩm & kho",
                    "\u25A3",
                    new SanPhamPanel()
            );

            addPage(
                    "Quản lý dịch vụ",
                    "\u2699",
                    new DichVuPanel()
            );

            addPage(
                    "Nhân viên & tài khoản",
                    "\u263A",
                    new TaiKhoanPanel()
            );

            addPage(
                    "Báo cáo",
                    "\u2630",
                    new BaoCaoPanel()
            );
        }

        show("Trang chủ");
    }
    private void addPage(String name, String icon, JPanel page) {

        cards.add(page, name);

        NavItem b = new NavItem(name, icon);

        b.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {
                show(name);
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

        links.put(name, b);

        menu.add(b);
        menu.add(Box.createVerticalStrut(4));
    }

    private void show(String name) {

        if (!links.containsKey(name)) {
            return;
        }

        current = name;

        ((CardLayout) cards.getLayout()).show(cards, name);

        links.forEach((k, b) -> b.setActive(k.equals(name)));
    }


    private static final class NavItem extends JPanel {

        private final JLabel ic;
        private final JLabel tx;

        private boolean hover;
        private boolean active;

        NavItem(String text, String icon) {

            super(new BorderLayout(12, 0));

            setOpaque(false);
            setBorder(new EmptyBorder(0, 14, 0, 10));

            setCursor(
                    Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
            );

            ic = new JLabel(icon, SwingConstants.CENTER);
            ic.setFont(ICON_FONT);
            ic.setPreferredSize(new Dimension(20, 20));

            tx = new JLabel(text);
            tx.setFont(UiKit.F_BASE);

            add(ic, BorderLayout.WEST);
            add(tx, BorderLayout.CENTER);

            setPreferredSize(new Dimension(210, 42));

            setMaximumSize(
                    new Dimension(Integer.MAX_VALUE, 42)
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

            tx.setFont(
                    a ? UiKit.F_BOLD : UiKit.F_BASE
            );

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
