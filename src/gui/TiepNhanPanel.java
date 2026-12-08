package gui;

import business.*;
import entity.*;
import util.Tien;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Tiếp nhận thú cưng theo 3 bước: Thông tin & Thú cưng → Chọn dịch vụ → Xác nhận. */
public class TiepNhanPanel extends JPanel implements Screen.Refreshable {
    private static final long serialVersionUID = 1L;
    private static final String[] STEP_NAMES = {"Thông tin & Thú cưng", "Chọn dịch vụ", "Xác nhận"};
    private static final DateTimeFormatter D_FMT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter H_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final TiepNhanBusiness service = new TiepNhanBusiness();
    private final JTextField find = UiKit.hintField("Nhập số điện thoại hoặc tên khách hàng...", 20);
    private final JTextField name = UiKit.field(16), phone = UiKit.field(12), address = UiKit.field(18);
    private final JTextField petName = UiKit.field(14), breed = UiKit.field(12), age = UiKit.field(6), weight = UiKit.field(8);
    private final JComboBox<String> species = UiKit.combo("Chó", "Mèo", "Khác");
    private final JComboBox<String> sex = UiKit.combo("Cái", "Đực");
    private final JTextField ngayNhan = UiKit.field(10);
    private final JComboBox<String> gioNhan = UiKit.combo();
    private final JComboBox<String> gioXong = UiKit.combo();
    private final JTextArea note = UiKit.textArea(3);

    private final JComboBox<KhachHang> customers = UiKit.combo();
    private final JComboBox<ThuCung> pets = UiKit.combo();
    private final JComboBox<NhanVienSpa> staff = UiKit.combo();

    private final JPanel serviceCards = new JPanel(new GridLayout(0, 3, 10, 10));
    private final List<DichVu> available = new ArrayList<>();
    private final Set<DichVu> selectedServices = new LinkedHashSet<>();
    private boolean dangTai = false;
    private boolean canLamMoiLai = false;
    private boolean dangCapNhatCombo = false;

    private final JLabel sumPetName = UiKit.bold("Chưa chọn thú cưng");
    private final JLabel sumPetSub = UiKit.muted("Nhập hoặc chọn hồ sơ thú cưng");
    private final JLabel sumServices = UiKit.bold("Chưa chọn");
    private final JLabel sumPrice = UiKit.label("0 đ", new Font("Segoe UI", Font.BOLD, 18), UiKit.PRIMARY_DARK);

    // Wizard
    private final CardLayout stepLayout = new CardLayout();
    private final JPanel steps = new JPanel(stepLayout);
    private final Stepper stepper = new Stepper();
    private final JButton btnBack = UiKit.secondary("←  Quay lại");
    private final JButton btnNext = UiKit.primary("Tiếp tục  →");
    private final JButton btnConfirm = UiKit.primary("Xác nhận tiếp nhận");
    private final JPanel review = new JPanel(new GridLayout(0, 1, 0, 0));
    private int step = 0;

    public TiepNhanPanel() {
        setLayout(new BorderLayout());
        setBackground(UiKit.BG);

        initThoiGian();
        customers.setPreferredSize(new Dimension(200, 34));
        pets.setPreferredSize(new Dimension(170, 34));

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setOpaque(false);
        root.setBorder(new EmptyBorder(16, 22, 20, 22));
        root.add(stepper, BorderLayout.NORTH);

        steps.setOpaque(false);
        steps.add(top(buildStep1()), "0");
        steps.add(top(buildStep2()), "1");
        steps.add(top(buildStep3()), "2");

        JPanel nav = new JPanel(new BorderLayout());
        nav.setOpaque(false);
        nav.setBorder(new EmptyBorder(12, 0, 0, 0));
        btnBack.addActionListener(e -> goTo(step - 1));
        btnNext.addActionListener(e -> goTo(step + 1));
        btnConfirm.addActionListener(e -> submit());
        nav.add(btnBack, BorderLayout.WEST);
        JPanel navRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        navRight.setOpaque(false);
        navRight.add(btnNext);
        navRight.add(btnConfirm);
        nav.add(navRight, BorderLayout.EAST);

        JPanel leftCol = new JPanel(new BorderLayout());
        leftCol.setOpaque(false);
        leftCol.add(steps, BorderLayout.CENTER);
        leftCol.add(nav, BorderLayout.SOUTH);

        JPanel centerWrap = new JPanel(new BorderLayout(16, 0));
        centerWrap.setOpaque(false);
        centerWrap.add(leftCol, BorderLayout.CENTER);
        centerWrap.add(top(buildRight()), BorderLayout.EAST);
        root.add(centerWrap, BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(root);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        customers.addActionListener(e -> {
            if (!dangCapNhatCombo) selectCustomer();
        });
        pets.addActionListener(e -> {
            if (!dangCapNhatCombo) selectPet();
        });
        species.addActionListener(e -> capNhatTomTat());
        DocumentListener dl = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { capNhatTomTat(); }
            @Override public void removeUpdate(DocumentEvent e) { capNhatTomTat(); }
            @Override public void changedUpdate(DocumentEvent e) { capNhatTomTat(); }
        };
        petName.getDocument().addDocumentListener(dl);
        breed.getDocument().addDocumentListener(dl);
        age.getDocument().addDocumentListener(dl);
        weight.getDocument().addDocumentListener(dl);

        goTo(0);
        SwingUtilities.invokeLater(this::load);
    }

    /** Giữ nội dung ở phía trên, không bị kéo giãn theo chiều cao. */
    private static JPanel top(JComponent c) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(c, BorderLayout.NORTH);
        return p;
    }

    private static JPanel header(String title, JComponent right) {
        JPanel h = new JPanel(new BorderLayout());
        h.setOpaque(false);
        h.add(UiKit.h2(title), BorderLayout.WEST);
        if (right != null) h.add(right, BorderLayout.EAST);
        return h;
    }

    /** Ngày/giờ mặc định: hiện tại, dự kiến xong sau 1 giờ (không vượt qua 23:59 cùng ngày). */
    private void initThoiGian() {
        LocalTime now = LocalTime.now().withSecond(0).withNano(0);
        LocalTime out = now.plusHours(1);
        if (out.isBefore(now)) out = LocalTime.of(23, 59);

        String[] times = new String[24 * 60];
        LocalTime time = LocalTime.MIDNIGHT;
        for (int minute = 0; minute < times.length; minute++) {
            times[minute] = time.plusMinutes(minute).format(H_FMT);
        }
        gioNhan.setModel(new DefaultComboBoxModel<>(times));
        gioXong.setModel(new DefaultComboBoxModel<>(times));
        gioNhan.setEditable(false);
        gioXong.setEditable(false);
        gioNhan.setMaximumRowCount(12);
        gioXong.setMaximumRowCount(12);

        ngayNhan.setText(LocalDate.now().format(D_FMT));
        gioNhan.setSelectedItem(now.format(H_FMT));
        gioXong.setSelectedItem(out.format(H_FMT));
    }

    // ------------------------------------------------------------ Bước 1
    private JPanel buildStep1() {
        JPanel col = Screen.vertical();

        JButton btnNewKh = UiKit.secondary("+ Khách hàng mới");
        btnNewKh.addActionListener(e -> {
            customers.setSelectedItem(null);
            name.setText(""); phone.setText(""); address.setText("");
            pets.removeAllItems();
            clearPetFields();
            name.requestFocusInWindow();
        });
        JPanel cardKhach = UiKit.card(new BorderLayout(0, 12));
        cardKhach.add(header("Thông tin khách hàng", btnNewKh), BorderLayout.NORTH);
        JPanel khBody = new JPanel(new BorderLayout(0, 12));
        khBody.setOpaque(false);
        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setOpaque(false);
        searchRow.add(find, BorderLayout.CENTER);
        JPanel sr = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        sr.setOpaque(false);
        sr.add(Screen.buttonAlt("Tìm", this::searchCustomer));
        sr.add(customers);
        searchRow.add(sr, BorderLayout.EAST);
        find.addActionListener(e -> searchCustomer());
        khBody.add(searchRow, BorderLayout.NORTH);
        JPanel khGrid = new JPanel(new GridLayout(1, 3, 12, 0));
        khGrid.setOpaque(false);
        khGrid.add(UiKit.nhan("Họ tên khách hàng *", name));
        khGrid.add(UiKit.nhan("Số điện thoại *", phone));
        khGrid.add(UiKit.nhan("Địa chỉ", address));
        khBody.add(khGrid, BorderLayout.CENTER);
        cardKhach.add(khBody, BorderLayout.CENTER);
        col.add(cardKhach);
        col.add(Box.createVerticalStrut(12));

        JPanel petTopRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        petTopRight.setOpaque(false);
        petTopRight.add(UiKit.muted("Hồ sơ cũ:"));
        petTopRight.add(pets);
        JButton btnNewPet = UiKit.secondary("+ Thú cưng mới");
        btnNewPet.addActionListener(e -> {
            pets.setSelectedItem(null);
            clearPetFields();
            petName.requestFocusInWindow();
        });
        petTopRight.add(btnNewPet);
        JPanel cardPet = UiKit.card(new BorderLayout(0, 12));
        cardPet.add(header("Thông tin thú cưng", petTopRight), BorderLayout.NORTH);
        JPanel petCenter = new JPanel(new BorderLayout(16, 0));
        petCenter.setOpaque(false);
        JLabel avatar = UiKit.badge("\uD83D\uDC36", UiKit.PRIMARY_SOFT, UiKit.PRIMARY_DARK);
        avatar.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 34));
        avatar.setPreferredSize(new Dimension(76, 76));
        JPanel avWrap = new JPanel(new BorderLayout());
        avWrap.setOpaque(false);
        avWrap.add(avatar, BorderLayout.NORTH);
        petCenter.add(avWrap, BorderLayout.WEST);
        JPanel petGrid = new JPanel(new GridLayout(2, 3, 12, 10));
        petGrid.setOpaque(false);
        petGrid.add(UiKit.nhan("Tên thú cưng *", petName));
        petGrid.add(UiKit.nhan("Loài *", species));
        petGrid.add(UiKit.nhan("Giống", breed));
        petGrid.add(UiKit.nhan("Tuổi", age));
        petGrid.add(UiKit.nhan("Cân nặng (kg)", weight));
        petGrid.add(UiKit.nhan("Giới tính", sex));
        petCenter.add(petGrid, BorderLayout.CENTER);
        cardPet.add(petCenter, BorderLayout.CENTER);
        col.add(cardPet);
        return col;
    }

    // ------------------------------------------------------------ Bước 2
    private JPanel buildStep2() {
        JPanel col = Screen.vertical();
        JPanel cardSv = UiKit.card(new BorderLayout(0, 12));
        cardSv.add(header("Dịch vụ chăm sóc", UiKit.muted("Bấm để chọn / bỏ chọn")), BorderLayout.NORTH);
        serviceCards.setOpaque(false);
        cardSv.add(serviceCards, BorderLayout.CENTER);
        col.add(cardSv);
        col.add(Box.createVerticalStrut(12));

        JPanel cardNote = UiKit.card(new BorderLayout(0, 10));
        cardNote.add(header("Ghi chú", null), BorderLayout.NORTH);
        JScrollPane ns = UiKit.khungCuon(note);
        ns.setPreferredSize(new Dimension(100, 72));
        cardNote.add(ns, BorderLayout.CENTER);
        col.add(cardNote);
        return col;
    }

    // ------------------------------------------------------------ Bước 3
    private JPanel buildStep3() {
        JPanel card = UiKit.card(new BorderLayout(0, 12));
        card.add(header("Kiểm tra lại thông tin", UiKit.muted("Bấm vào bước 1 hoặc 2 để sửa")), BorderLayout.NORTH);
        review.setBackground(new Color(0xF7FBFA));
        review.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(UiKit.BORDER), new EmptyBorder(4, 14, 4, 14)));
        card.add(review, BorderLayout.CENTER);
        return card;
    }

    private void fillReview() {
        review.removeAll();
        addReview("Khách hàng", name.getText().trim() + "  ·  " + phone.getText().trim());
        addReview("Địa chỉ", address.getText().trim().isEmpty() ? "—" : address.getText().trim());
        addReview("Thú cưng", sumPetName.getText() + "  (" + sumPetSub.getText() + ")");
        addReview("Dịch vụ", sumServices.getText());
        addReview("Thời gian", ngayNhan.getText() + "   " + gioNhan.getSelectedItem() + " → " + gioXong.getSelectedItem());
        addReview("Nhân viên phụ trách", staff.getSelectedItem() == null ? "—" : staff.getSelectedItem().toString());
        addReview("Ghi chú", note.getText().trim().isEmpty() ? "—" : note.getText().trim());
        addReview("Chi phí dự kiến", sumPrice.getText());
        review.revalidate();
        review.repaint();
    }

    private void addReview(String k, String v) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xE9EFEE)), new EmptyBorder(9, 0, 9, 0)));
        JLabel kl = UiKit.muted(k);
        kl.setPreferredSize(new Dimension(150, 18));
        row.add(kl, BorderLayout.WEST);
        row.add(UiKit.bold(v), BorderLayout.CENTER);
        review.add(row);
    }

    // ------------------------------------------------------------ Cột phải
    private JPanel buildRight() {
        JPanel rightCol = Screen.vertical();
        rightCol.setPreferredSize(new Dimension(320, 520));

        JPanel cardTime = UiKit.card(new BorderLayout(0, 12));
        cardTime.add(header("Thời gian & Nhân viên", null), BorderLayout.NORTH);
        JPanel tg = Screen.vertical();
        tg.add(UiKit.nhan("Ngày tiếp nhận *", ngayNhan)); tg.add(Box.createVerticalStrut(8));
        JPanel gio = new JPanel(new GridLayout(1, 2, 10, 0));
        gio.setOpaque(false);
        gio.add(UiKit.nhan("Giờ tiếp nhận *", gioNhan));
        gio.add(UiKit.nhan("Dự kiến xong *", gioXong));
        tg.add(gio); tg.add(Box.createVerticalStrut(8));
        tg.add(UiKit.nhan("Nhân viên phụ trách *", staff));
        cardTime.add(tg, BorderLayout.CENTER);
        cardTime.setMaximumSize(new Dimension(Integer.MAX_VALUE, cardTime.getPreferredSize().height));
        rightCol.add(cardTime);
        rightCol.add(Box.createVerticalStrut(12));

        JPanel cardSum = UiKit.card(new BorderLayout(0, 12));
        cardSum.add(header("Tóm tắt tiếp nhận", null), BorderLayout.NORTH);
        JPanel sumBody = Screen.vertical();
        JPanel petBox = new JPanel(new BorderLayout(10, 0));
        petBox.setBackground(UiKit.PRIMARY_SOFT);
        petBox.setBorder(new EmptyBorder(10, 12, 10, 12));
        JLabel miniDog = new JLabel("\uD83D\uDC36");
        miniDog.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        petBox.add(miniDog, BorderLayout.WEST);
        JPanel petBoxTxt = new JPanel(new GridLayout(2, 1));
        petBoxTxt.setOpaque(false);
        petBoxTxt.add(sumPetName);
        petBoxTxt.add(sumPetSub);
        petBox.add(petBoxTxt, BorderLayout.CENTER);
        sumBody.add(petBox);
        sumBody.add(Box.createVerticalStrut(12));
        JPanel rowDv = new JPanel(new BorderLayout(10, 0));
        rowDv.setOpaque(false);
        rowDv.add(UiKit.muted("Dịch vụ"), BorderLayout.WEST);
        sumServices.setHorizontalAlignment(SwingConstants.RIGHT);
        rowDv.add(sumServices, BorderLayout.CENTER);
        sumBody.add(rowDv);
        sumBody.add(Box.createVerticalStrut(8));
        JPanel rowCost = new JPanel(new BorderLayout());
        rowCost.setOpaque(false);
        rowCost.add(UiKit.muted("Chi phí dự kiến"), BorderLayout.WEST);
        rowCost.add(sumPrice, BorderLayout.EAST);
        sumBody.add(rowCost);
        cardSum.add(sumBody, BorderLayout.CENTER);
        rightCol.add(cardSum);
        return rightCol;
    }

    // ------------------------------------------------------------ Điều hướng bước
    private void goTo(int target) {
        if (target < 0 || target > 2) return;
        if (target > step) {
            // kiểm tra trước khi tiến lên
            for (int s = step; s < target; s++) {
                String err = validate(s);
                if (err != null) {
                    UiKit.thongBao(this, err);
                    target = s;
                    break;
                }
            }
        }
        step = target;
        if (step == 2) fillReview();
        stepLayout.show(steps, String.valueOf(step));
        stepper.repaint();
        btnBack.setVisible(step > 0);
        btnNext.setVisible(step < 2);
        btnConfirm.setVisible(step == 2);
    }

    private String validate(int s) {
        if (s == 0) {
            if (name.getText().isBlank()) return "Vui lòng nhập họ tên khách hàng";
            if (!phone.getText().replaceAll("\\D", "").matches("0\\d{9}"))
                return "Số điện thoại phải gồm 10 chữ số, bắt đầu bằng 0";
            if (petName.getText().isBlank()) return "Vui lòng nhập tên thú cưng";
            try {
                if (!age.getText().isBlank() && Integer.parseInt(age.getText().trim()) < 0)
                    return "Tuổi không hợp lệ";
                if (!weight.getText().isBlank()
                        && Double.parseDouble(weight.getText().trim().replace(',', '.')) <= 0)
                    return "Cân nặng phải lớn hơn 0";
            } catch (NumberFormatException e) {
                return "Tuổi và cân nặng phải là số";
            }
        } else if (s == 1) {
            if (selectedServices.isEmpty()) return "Vui lòng chọn ít nhất một dịch vụ";
            if (staff.getSelectedItem() == null) return "Vui lòng chọn nhân viên phụ trách";
            return kiemTraThoiGian();
        }
        return null;
    }

    private String kiemTraThoiGian() {
        try {
            LocalDate d = LocalDate.parse(ngayNhan.getText().trim(), D_FMT);
            LocalTime in = LocalTime.parse(String.valueOf(gioNhan.getSelectedItem()).trim(), H_FMT);
            LocalTime out = LocalTime.parse(String.valueOf(gioXong.getSelectedItem()).trim(), H_FMT);
            if (d.isBefore(LocalDate.now())) return "Ngày tiếp nhận không được ở quá khứ";
            if (d.equals(LocalDate.now()) && in.isBefore(LocalTime.now().minusMinutes(5)))
                return "Giờ tiếp nhận không được ở quá khứ";
            if (!out.isAfter(in)) return "Giờ dự kiến xong phải sau giờ tiếp nhận";
        } catch (DateTimeParseException e) {
            return "Ngày/giờ sai định dạng (dd/MM/yyyy và HH:mm)";
        }
        return null;
    }

    private LocalDateTime thoiGianTiepNhan() {
        return LocalDateTime.of(LocalDate.parse(ngayNhan.getText().trim(), D_FMT),
                LocalTime.parse(String.valueOf(gioNhan.getSelectedItem()).trim(), H_FMT));
    }

    /** Thanh tiến trình 3 bước, bấm được để chuyển qua lại. */
    private final class Stepper extends JPanel {
        private static final long serialVersionUID = 1L;
        Stepper() {
            setOpaque(false);
            setPreferredSize(new Dimension(0, 72));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    int w = getWidth() / 3;
                    goTo(Math.min(2, e.getX() / Math.max(1, w)));
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);
            g2.setColor(UiKit.BORDER);
            g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);
            int seg = w / 3, r = 13, cy = 26;
            for (int i = 0; i < 2; i++) {
                int x1 = seg * i + seg / 2 + r + 8, x2 = seg * (i + 1) + seg / 2 - r - 8;
                g2.setColor(i < step ? UiKit.PRIMARY : new Color(0xDDE3E6));
                g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x1, cy, x2, cy);
            }
            g2.setStroke(new BasicStroke(1));
            for (int i = 0; i < 3; i++) {
                int cx = seg * i + seg / 2;
                boolean done = i < step, cur = i == step;
                g2.setColor(done || cur ? UiKit.PRIMARY : new Color(0xDDE3E6));
                g2.fillOval(cx - r, cy - r, r * 2, r * 2);
                if (cur) {
                    g2.setColor(new Color(31, 142, 142, 60));
                    g2.setStroke(new BasicStroke(4));
                    g2.drawOval(cx - r - 3, cy - r - 3, r * 2 + 6, r * 2 + 6);
                    g2.setStroke(new BasicStroke(1));
                }
                g2.setColor(done || cur ? Color.WHITE : UiKit.MUTED);
                g2.setFont(UiKit.F_BOLD);
                String n = done ? "\u2713" : String.valueOf(i + 1);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(n, cx - fm.stringWidth(n) / 2, cy + fm.getAscent() / 2 - 2);
                g2.setFont(cur ? UiKit.F_BOLD : UiKit.F_SMALL);
                g2.setColor(cur ? UiKit.PRIMARY_DARK : (done ? UiKit.TEXT : UiKit.MUTED));
                fm = g2.getFontMetrics();
                g2.drawString(STEP_NAMES[i], cx - fm.stringWidth(STEP_NAMES[i]) / 2, cy + r + 20);
            }
            g2.dispose();
        }
    }

    // ------------------------------------------------------------ Dịch vụ
    private void veLaiTheDichVu() {
        serviceCards.removeAll();
        for (DichVu d : available) {
            boolean chon = selectedServices.contains(d);
            JPanel item = new JPanel(new GridLayout(2, 1, 0, 4));
            item.setBackground(chon ? UiKit.PRIMARY_SOFT : Color.WHITE);
            item.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(chon ? UiKit.PRIMARY : UiKit.BORDER, chon ? 2 : 1, true),
                    new EmptyBorder(12, 12, 12, 12)));
            item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            JLabel lblTen = UiKit.bold((chon ? "\u2713  " : "") + d.getTenDV());
            lblTen.setHorizontalAlignment(SwingConstants.CENTER);
            JLabel lblGia = UiKit.label(Tien.dinhDang(d.getGiaDV()), UiKit.F_BOLD, UiKit.PRIMARY_DARK);
            lblGia.setHorizontalAlignment(SwingConstants.CENTER);
            item.add(lblTen);
            item.add(lblGia);
            item.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (selectedServices.contains(d)) selectedServices.remove(d);
                    else selectedServices.add(d);
                    veLaiTheDichVu();
                    capNhatTomTat();
                }
            });
            serviceCards.add(item);
        }
        serviceCards.revalidate();
        serviceCards.repaint();
    }

    private void capNhatTomTat() {
        String ten = petName.getText().trim();
        sumPetName.setText(ten.isEmpty() ? "Chưa chọn thú cưng" : ten);
        String g = breed.getText().trim().isEmpty() ? String.valueOf(species.getSelectedItem()) : breed.getText().trim();
        String t = age.getText().trim().isEmpty() ? "0" : age.getText().trim();
        String cn = weight.getText().trim().isEmpty() ? "—" : weight.getText().trim();
        sumPetSub.setText(g + " · " + t + " tuổi · " + cn + " kg");
        if (selectedServices.isEmpty()) {
            sumServices.setText("Chưa chọn");
            sumPrice.setText("0 đ");
        } else {
            List<String> names = new ArrayList<>();
            double total = 0;
            for (DichVu d : selectedServices) {
                names.add(d.getTenDV());
                total += d.getGiaDV();
            }
            sumServices.setText("<html><div style='text-align:right'>" + String.join(", ", names) + "</div></html>");
            sumPrice.setText(Tien.dinhDang(total));
        }
    }

    @Override
    public void lamMoiTuDong() {
        load(true);
    }

    private void load() {
        load(false);
    }

    @SuppressWarnings("unchecked")
    private void load(boolean silent) {
        if (dangTai) {
            canLamMoiLai = true;
            return;
        }
        if (silent && staff.isPopupVisible()) {
            return;
        }
        dangTai = true;
        canLamMoiLai = false;

        boolean reloadCustomers = customers.getItemCount() > 1 || !find.getText().trim().isEmpty();
        String customerQuery = find.getText().trim();
        KhachHang currentCust = (KhachHang) customers.getSelectedItem();
        String currentCustId = currentCust == null ? null : currentCust.getMaKH();

        java.util.concurrent.Callable<Object[]> task = () -> new Object[]{
            service.danhSachNhanVienSpa(),
            new DichVuBusiness().timDangApDung(),
            reloadCustomers ? service.timChuNuoi(customerQuery) : null,
            currentCustId != null ? service.thuCungCuaKhach(currentCustId) : null
        };

        java.util.function.Consumer<Object[]> onDone = o -> {
            NhanVienSpa selectedStaff = (NhanVienSpa) staff.getSelectedItem();
            String selectedStaffId = selectedStaff == null ? null : selectedStaff.getMaNV();

            staff.removeAllItems();
            NhanVienSpa matchedStaff = null;
            for (NhanVienSpa x : (List<NhanVienSpa>) o[0]) {
                staff.addItem(x);
                if (selectedStaffId != null && selectedStaffId.equals(x.getMaNV())) {
                    matchedStaff = x;
                }
            }
            staff.setSelectedItem(matchedStaff);

            if (o[2] != null && !customers.isPopupVisible()) {
                dangCapNhatCombo = true;
                try {
                    KhachHang prev = (KhachHang) customers.getSelectedItem();
                    String prevId = prev == null ? null : prev.getMaKH();
                    customers.removeAllItems();
                    customers.addItem(null);
                    KhachHang matchedCust = null;
                    for (KhachHang k : (List<KhachHang>) o[2]) {
                        customers.addItem(k);
                        if (prevId != null && prevId.equals(k.getMaKH())) {
                            matchedCust = k;
                        }
                    }
                    if (matchedCust != null) {
                        customers.setSelectedItem(matchedCust);
                    }
                } finally {
                    dangCapNhatCombo = false;
                }
            }

            if (o[3] != null && !pets.isPopupVisible()) {
                dangCapNhatCombo = true;
                try {
                    ThuCung prevPet = (ThuCung) pets.getSelectedItem();
                    String prevPetId = prevPet == null ? null : prevPet.getMaTC();
                    pets.removeAllItems();
                    pets.addItem(null);
                    ThuCung matchedPet = null;
                    for (ThuCung p : (List<ThuCung>) o[3]) {
                        pets.addItem(p);
                        if (prevPetId != null && prevPetId.equals(p.getMaTC())) {
                            matchedPet = p;
                        }
                    }
                    if (matchedPet != null) {
                        pets.setSelectedItem(matchedPet);
                    }
                } finally {
                    dangCapNhatCombo = false;
                }
            }

            Set<String> prevServiceIds = new LinkedHashSet<>();
            for (DichVu dv : selectedServices) {
                if (dv.getMaDV() != null) {
                    prevServiceIds.add(dv.getMaDV());
                }
            }

            List<DichVu> newServices = (List<DichVu>) o[1];
            boolean servicesChanged = available.size() != newServices.size();
            if (!servicesChanged) {
                for (int i = 0; i < available.size(); i++) {
                    DichVu a = available.get(i);
                    DichVu b = newServices.get(i);
                    if (!java.util.Objects.equals(a.getMaDV(), b.getMaDV())
                            || !java.util.Objects.equals(a.getTenDV(), b.getTenDV())
                            || Double.compare(a.getGiaDV(), b.getGiaDV()) != 0
                            || !java.util.Objects.equals(a.getThoiLuong(), b.getThoiLuong())
                            || a.getTrangThai() != b.getTrangThai()) {
                        servicesChanged = true;
                        break;
                    }
                }
            }

            if (servicesChanged || !silent) {
                available.clear();
                selectedServices.clear();
                available.addAll(newServices);
                for (DichVu dv : newServices) {
                    if (dv.getMaDV() != null && prevServiceIds.contains(dv.getMaDV())) {
                        selectedServices.add(dv);
                    }
                }
                veLaiTheDichVu();
                capNhatTomTat();
            }
        };

        Runnable onFinish = () -> {
            dangTai = false;
            if (canLamMoiLai) {
                canLamMoiLai = false;
                load(true);
            }
        };

        if (silent) {
            UiKit.nenImLang(task, onDone, onFinish);
        } else {
            UiKit.nen(this, () -> {
                try {
                    return task.call();
                } finally {
                    SwingUtilities.invokeLater(onFinish);
                }
            }, onDone);
        }
    }

    // ------------------------------------------------------------ Làm mới sau khi tiếp nhận
    private void clearPetFields() {
        petName.setText(""); breed.setText(""); age.setText(""); weight.setText("");
        species.setSelectedIndex(0);
        sex.setSelectedIndex(0);
        capNhatTomTat();
    }

    private void resetForm() {
        customers.setSelectedItem(null);
        pets.removeAllItems();
        find.setText("");
        name.setText(""); phone.setText(""); address.setText("");
        clearPetFields();
        selectedServices.clear();
        note.setText("");
        initThoiGian();
        staff.setSelectedItem(null);
        veLaiTheDichVu();
        capNhatTomTat();
        goTo(0);
    }

    // ------------------------------------------------------------ Khách hàng / thú cưng
    private void searchCustomer() {
        UiKit.nen(this, () -> service.timChuNuoi(find.getText()), list -> {
            customers.removeAllItems();
            customers.addItem(null);
            for (KhachHang k : list) customers.addItem(k);
            if (!list.isEmpty()) customers.setSelectedItem(list.get(0));
            else UiKit.thongBao(this, "Không tìm thấy khách hàng. Hãy nhập thông tin khách hàng mới.");
        });
    }

    private void selectCustomer() {
        KhachHang k = (KhachHang) customers.getSelectedItem();
        if (k == null) return;
        name.setText(k.getHoTen());
        phone.setText(k.getSoDienThoai());
        address.setText(Screen.str(k.getDiaChi()));
        UiKit.nen(this, () -> service.thuCungCuaKhach(k.getMaKH()), ds -> {
            pets.removeAllItems();
            pets.addItem(null);
            for (ThuCung p : ds) pets.addItem(p);
            if (!ds.isEmpty()) pets.setSelectedItem(ds.get(0));
        });
    }

    private void selectPet() {
        ThuCung p = (ThuCung) pets.getSelectedItem();
        if (p == null) return;
        petName.setText(p.getTen());
        species.setSelectedItem(Screen.str(p.getLoai()));
        breed.setText(Screen.str(p.getGiong()));
        age.setText(String.valueOf(p.getTuoi()));
        weight.setText(p.getCanNang() == null ? "" : p.getCanNang().toString());
        sex.setSelectedItem(p.getGioiTinh());
        capNhatTomTat();
    }

    // ------------------------------------------------------------ Xác nhận
    private void submit() {
        Screen.perform(this, () -> {
            for (int s = 0; s <= 1; s++) {
                String err = validate(s);
                if (err != null) {
                    UiKit.thongBao(this, err);
                    return;
                }
            }

            KhachHang selected = (KhachHang) customers.getSelectedItem();
            KhachHang k = selected == null ? new KhachHang() : selected;
            k.setHoTen(name.getText().trim());
            k.setSoDienThoai(phone.getText().replaceAll("\\D", ""));
            k.setDiaChi(address.getText().trim());

            ThuCung existing = (ThuCung) pets.getSelectedItem();
            ThuCung p = existing == null ? new ThuCung() : existing;
            p.setTen(petName.getText().trim());
            p.setLoai(Screen.str(species.getSelectedItem()));
            p.setGiong(breed.getText().trim());
            p.setGioiTinh(Screen.str(sex.getSelectedItem()));
            p.setTuoi(age.getText().isBlank() ? 0 : Screen.integer(age));
            p.setCanNang(weight.getText().isBlank() ? null : Screen.number(weight));
            // Không ghi ghi chú phiếu vào luuYDacBiet: đó là dữ liệu hồ sơ thú cưng, không phải ghi chú lần này.

            List<DichVu> chosen = new ArrayList<>(selectedServices);
            NhanVienSpa nv = (NhanVienSpa) staff.getSelectedItem();
            String ghiChu = "Giờ dự kiến hoàn tất: " + String.valueOf(gioXong.getSelectedItem()).trim()
                    + (note.getText().isBlank() ? "" : "\n" + note.getText().trim());
            LocalDateTime batDau = thoiGianTiepNhan();

            if (!UiKit.xacNhan(this, "Xác nhận tiếp nhận " + p.getTen() + " với " + chosen.size() + " dịch vụ?")) return;

            btnConfirm.setEnabled(false);
            UiKit.nen(this, () -> {
                try {
                    return service.tiepNhan(k, p, chosen, nv, batDau, ghiChu);
                } finally {
                    // Luôn bật lại nút dù thành công hay lỗi (tránh khóa nút vĩnh viễn)
                    SwingUtilities.invokeLater(() -> btnConfirm.setEnabled(true));
                }
            }, res -> {
                UiKit.thongBao(this, "Đã tạo " + res.phieus.size() + " phiếu. Tạm tính: " + Tien.dinhDang(res.tongDuKien));
                resetForm();
            });
        });
    }
}
