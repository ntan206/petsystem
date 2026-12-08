package gui;

import dao.DataAccessException;
import util.BusinessException;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/** Bộ giao diện dùng chung (màu sắc, phông chữ, component dựng sẵn) bám theo thiết kế Figma của Piox. */
public final class UiKit {

    public static final Color PRIMARY = new Color(0x1F8E8E);
    public static final Color PRIMARY_DARK = new Color(0x17706F);
    public static final Color PRIMARY_SOFT = new Color(0xE6F4F1);
    public static final Color TEXT = new Color(0x12384A);
    public static final Color MUTED = new Color(0x6B7C86);
    public static final Color BG = new Color(0xF5F7F8);
    public static final Color BORDER = new Color(0xE1E7EA);
    public static final Color WARN_BG = new Color(0xFFF1E0);
    public static final Color WARN_FG = new Color(0xD9822B);
    public static final Color DANGER = new Color(0xC0392B);
    public static final Color WHITE = Color.WHITE;

    public static final Font F_BASE = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font F_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font F_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font F_H1 = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font F_H2 = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font F_BIG = new Font("Segoe UI", Font.BOLD, 28);

    private UiKit() {
    }

    public static void caiDatGiaoDien() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // dùng LAF mặc định
        }
        UIManager.put("defaultFont", F_BASE);
        for (Object k : UIManager.getLookAndFeelDefaults().keySet().toArray()) {
            if (k.toString().endsWith(".font")) UIManager.put(k, F_BASE);
        }
        UIManager.put("OptionPane.messageFont", F_BASE);
        UIManager.put("OptionPane.buttonFont", F_BASE);
        UIManager.put("Panel.background", BG);
        UIManager.put("TabbedPane.selected", WHITE);
        UIManager.put("Button.select", PRIMARY_SOFT);
        UIManager.put("ScrollBar.thumb", new Color(0xCBD5D9));
        UIManager.put("ScrollBar.track", new Color(0xF1F4F6));
        UIManager.put("ScrollBar.width", 10);
    }

    // ------------------------------------------------------------ nhãn
    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    public static JLabel title(String t) {
        return label(t, F_H1, TEXT);
    }

    public static JLabel h2(String t) {
        return label(t, F_H2, TEXT);
    }

    public static JLabel muted(String t) {
        return label(t, F_SMALL, MUTED);
    }

    public static JLabel bold(String t) {
        return label(t, F_BOLD, TEXT);
    }

    /** Nhãn dạng "huy hiệu" bo tròn (trạng thái). */
    public static JLabel badge(String text, Color bg, Color fg) {
        JLabel l = new JLabel(text, SwingConstants.CENTER) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), getHeight(), getHeight()));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setOpaque(false);
        l.setBackground(bg);
        l.setForeground(fg);
        l.setFont(F_SMALL);
        l.setBorder(new EmptyBorder(3, 10, 3, 10));
        return l;
    }

    // ------------------------------------------------------------ nút
    public static JButton primary(String text) {
        return nut(text, PRIMARY, WHITE, PRIMARY);
    }

    public static JButton secondary(String text) {
        return nut(text, WHITE, PRIMARY, BORDER);
    }

    public static JButton danger(String text) {
        return nut(text, WHITE, DANGER, BORDER);
    }

    private static JButton nut(String text, Color bg, Color fg, Color vien) {
        JButton b = new JButton(text) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = bg;
                if (!isEnabled()) c = new Color(0xDDE3E6);
                else if (getModel().isPressed()) c = bg.equals(WHITE) ? PRIMARY_SOFT : PRIMARY_DARK;
                g2.setColor(c);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 10, 10));
                g2.setColor(vien);
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 10, 10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(F_BOLD);
        b.setForeground(fg);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setOpaque(false);
        b.setBorder(new EmptyBorder(9, 16, 9, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton link(String text) {
        JButton b = new JButton(text);
        b.setFont(F_SMALL);
        b.setForeground(PRIMARY);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ------------------------------------------------------------ ô nhập
    public static Border oNhapBorder() {
        return BorderFactory.createCompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(7, 10, 7, 10));
    }

    public static JTextField field(int cols) {
        JTextField f = new JTextField(cols);
        f.setFont(F_BASE);
        f.setBorder(oNhapBorder());
        return f;
    }

    public static JPasswordField password(int cols) {
        JPasswordField f = new JPasswordField(cols);
        f.setFont(F_BASE);
        f.setBorder(oNhapBorder());
        return f;
    }

    public static JTextArea textArea(int rows) {
        JTextArea a = new JTextArea(rows, 20);
        a.setFont(F_BASE);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setBorder(new EmptyBorder(6, 8, 6, 8));
        return a;
    }

    public static JScrollPane khungCuon(JComponent c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(new LineBorder(BORDER, 1, true));
        sp.getVerticalScrollBar().setUnitIncrement(12);
        sp.getVerticalScrollBar().setBlockIncrement(24);
        sp.getHorizontalScrollBar().setUnitIncrement(12);
        sp.getHorizontalScrollBar().setBlockIncrement(24);
        return sp;
    }

    public static <T> JComboBox<T> combo() {
        JComboBox<T> c = new JComboBox<>();
        return styleCombo(c);
    }

    @SafeVarargs
    public static <T> JComboBox<T> combo(T... items) {
        return styleCombo(new JComboBox<>(items));
    }

    /** Combo gọn gàng: nền trắng, viền mảnh, cao cố định 34px. */
    public static <T> JComboBox<T> styleCombo(JComboBox<T> c) {
        c.setFont(F_BASE);
        c.setBackground(WHITE);
        c.setBorder(new LineBorder(BORDER, 1, true));
        Dimension d = c.getPreferredSize();
        c.setPreferredSize(new Dimension(Math.max(d.width, 120), 34));
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        return c;
    }

    /** Ô nhập có dòng chữ gợi ý khi trống. */
    public static JTextField hintField(String hint, int cols) {
        JTextField f = new JTextField(cols) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(new Color(0x9AA8B0));
                    g2.setFont(getFont());
                    Insets in = getInsets();
                    FontMetrics fm = g2.getFontMetrics();
                    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString(hint, in.left, y);
                    g2.dispose();
                }
            }
        };
        f.setFont(F_BASE);
        f.setBorder(oNhapBorder());
        return f;
    }

    /** Ô nhập có nhãn phía trên. Chiều cao luôn giữ ở mức tự nhiên (không bị kéo giãn). */
    public static JPanel nhan(String text, JComponent c) {
        JPanel p = new JPanel(new BorderLayout(0, 4)) {
            private static final long serialVersionUID = 1L;

            @Override
            public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        p.setOpaque(false);
        p.add(label(text, F_SMALL, MUTED), BorderLayout.NORTH);
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    /** Ảnh đại diện tròn (hình người cách điệu) dùng cho thẻ tài khoản. */
    public static JComponent avatar(int size) {
        JComponent a = new JComponent() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int s = Math.min(getWidth(), getHeight());
                g2.setPaint(new GradientPaint(0, 0, new Color(0x4FB8AE), s, s, PRIMARY_DARK));
                g2.fillOval(0, 0, s - 1, s - 1);
                g2.setClip(new java.awt.geom.Ellipse2D.Float(0, 0, s - 1, s - 1));
                g2.setColor(new Color(255, 255, 255, 235));
                int head = s * 38 / 100;
                g2.fillOval((s - head) / 2, s * 18 / 100, head, head);
                int bodyW = s * 72 / 100;
                g2.fillOval((s - bodyW) / 2, s * 60 / 100, bodyW, s * 70 / 100);
                g2.dispose();
            }
        };
        Dimension d = new Dimension(size, size);
        a.setPreferredSize(d);
        a.setMinimumSize(d);
        a.setMaximumSize(d);
        return a;
    }

    // ------------------------------------------------------------ khung
    /** Thẻ trắng bo góc có viền mảnh. */
    public static JPanel card(LayoutManager lm) {
        JPanel p = new JPanel(lm) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(WHITE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 14, 14));
                g2.setColor(BORDER);
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 14, 14));
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(16, 18, 16, 18));
        return p;
    }

    public static JPanel statCard(String tieuDe, JLabel giaTri, JLabel phu) {
        JPanel p = card(new GridLayout(3, 1, 0, 2));
        p.add(muted(tieuDe));
        giaTri.setFont(F_BIG);
        giaTri.setForeground(TEXT);
        p.add(giaTri);
        phu.setFont(F_SMALL);
        phu.setForeground(MUTED);
        p.add(phu);
        return p;
    }

    /** Tiêu đề trang (dòng mô tả nhỏ đã được bỏ theo yêu cầu, giữ tham số để tương thích). */
    public static JPanel pageHeader(String tieuDe, String moTa) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(title(tieuDe), BorderLayout.WEST);
        return p;
    }

    public static JPanel trang() {
        JPanel p = new JPanel(new BorderLayout(0, 14));
        p.setBackground(BG);
        p.setBorder(new EmptyBorder(20, 24, 20, 24));
        return p;
    }

    // ------------------------------------------------------------ bảng
    public static DefaultTableModel modelKhongSua(String... cot) {
        return new DefaultTableModel(cot, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
    }

    public static JTable bang(DefaultTableModel m) {
        JTable t = new JTable(m);
        t.setRowHeight(38);
        t.setFont(F_BASE);
        t.setForeground(TEXT);
        t.setShowVerticalLines(false);
        t.setGridColor(new Color(0xEEF1F3));
        t.setSelectionBackground(PRIMARY_SOFT);
        t.setSelectionForeground(TEXT);
        t.setFillsViewportHeight(true);
        t.setIntercellSpacing(new Dimension(0, 1));
        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(10, 36));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tb, v, false, false, r, c);
                l.setFont(F_SMALL);
                l.setForeground(MUTED);
                l.setBackground(new Color(0xF8FAFA));
                l.setBorder(new EmptyBorder(0, 10, 0, 10));
                return l;
            }
        });
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tb, v, s, false, r, c);
                l.setBorder(new EmptyBorder(0, 10, 0, 10));
                return l;
            }
        });
        return t;
    }

    public static void canPhai(JTable t, int... cot) {
        DefaultTableCellRenderer r = new DefaultTableCellRenderer();
        r.setHorizontalAlignment(SwingConstants.RIGHT);
        r.setBorder(new EmptyBorder(0, 10, 0, 10));
        for (int c : cot) t.getColumnModel().getColumn(c).setCellRenderer(r);
    }

    // ------------------------------------------------------------ thông báo & nền
    public static void loi(Component cha, Throwable e) {
        String msg;
        if (e instanceof BusinessException || e instanceof IllegalArgumentException) msg = e.getMessage();
        else if (e instanceof DataAccessException) msg = e.getMessage() + "\n\nLỗi truy xuất cơ sở dữ liệu. Vui lòng kiểm tra lại kết nối.";
        else {
            msg = "Đã xảy ra lỗi: " + e;
            e.printStackTrace();
        }
        JOptionPane.showMessageDialog(cha, msg, "Thông báo", JOptionPane.WARNING_MESSAGE);
    }

    public static void thongBao(Component cha, String msg) {
        JOptionPane.showMessageDialog(cha, msg, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean xacNhan(Component cha, String msg) {
        return JOptionPane.showConfirmDialog(cha, msg, "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    /** Chạy tác vụ (gọi DB) ở luồng nền rồi trả kết quả về luồng giao diện. */
    public static <T> void nen(Component cha, Callable<T> viec, Consumer<T> khiXong) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return viec.call();
            }

            @Override
            protected void done() {
                try {
                    khiXong.accept(get());
                } catch (java.util.concurrent.ExecutionException e) {
                    loi(cha, e.getCause() == null ? e : e.getCause());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    public static <T> void nen(Component cha, Runnable viec, Runnable khiXong) {
        nen(cha, () -> {
            viec.run();
            return Boolean.TRUE;
        }, ok -> khiXong.run());
    }

    /** Chạy tác vụ nền im lặng (không hiện popup lỗi) dùng cho tự động làm mới SQL. */
    public static <T> void nenImLang(
            Callable<T> viec,
            Consumer<T> khiXong,
            Runnable khiKetThuc) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return viec.call();
            }

            @Override
            protected void done() {
                try {
                    khiXong.accept(get());
                } catch (java.util.concurrent.ExecutionException e) {
                    Throwable cause = e.getCause() == null ? e : e.getCause();
                    System.err.println("Lỗi tự động làm mới SQL: " + cause.getMessage());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    if (khiKetThuc != null) {
                        khiKetThuc.run();
                    }
                }
            }
        }.execute();
    }
}
