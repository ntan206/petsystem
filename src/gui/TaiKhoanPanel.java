package gui;

import business.PhienLamViec;
import business.TaiKhoanBusiness;
import entity.TaiKhoan;
import enums.VaiTro;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class TaiKhoanPanel extends JPanel implements Screen.Refreshable {
    private static final long serialVersionUID = 1L;

    private final TaiKhoanBusiness business = new TaiKhoanBusiness();

    private final JTextField name = UiKit.hintField("VD: Nguyễn Văn A", 20);
    private final JTextField mail = UiKit.hintField("VD: nhanvien@piox.vn", 20);
    private final JTextField loginCode = UiKit.field(20);
    private final JComboBox<VaiTro> role = UiKit.combo(VaiTro.BAN_HANG, VaiTro.SPA);

    private final JTextField searchField = UiKit.hintField("Tìm tên, email, mã...", 16);
    private final JLabel countBadge = UiKit.badge("0 tài khoản", UiKit.PRIMARY_SOFT, UiKit.PRIMARY_DARK);
    private final JLabel selectedHint = UiKit.muted("Chọn nhân viên trong bảng để tạo mật khẩu tạm, tạm ngưng hoặc mở lại.");
    private final JButton tempPwdBtn = UiKit.primary("Tạo mật khẩu tạm");
    private final JButton suspendBtn = UiKit.danger("Tạm ngưng");
    private final JButton reactivateBtn = UiKit.secondary("Mở lại");

    private final DefaultTableModel model = UiKit.modelKhongSua(
            "Tên", "Email", "Mã đăng nhập", "Chức vụ", "Trạng thái"
    );
    private final JTable table = UiKit.bang(model);

    private List<TaiKhoan> allAccounts = List.of();
    private List<TaiKhoan> displayedAccounts = List.of();
    private boolean loadingList = false;
    private boolean pendingReload = false;
    private boolean updatingTable = false;

    public TaiKhoanPanel() {
        setLayout(new BorderLayout());
        setBackground(UiKit.BG);

        configureFields();
        configureTable();

        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setOpaque(false);

        JPanel leftWrap = new JPanel(new BorderLayout());
        leftWrap.setOpaque(false);
        leftWrap.setPreferredSize(new Dimension(320, 0));
        leftWrap.add(createFormCard(), BorderLayout.CENTER);

        body.add(leftWrap, BorderLayout.WEST);
        body.add(createTableCard(), BorderLayout.CENTER);

        add(Screen.page("Quản lý nhân viên và tài khoản", "", body), BorderLayout.CENTER);

        initEvents();
        updateActionButtons();

        SwingUtilities.invokeLater(() -> {
            capNhatMaDangNhap(false);
            taiDanhSachTaiKhoan(false);
        });
    }

    private void configureFields() {
        loginCode.setEditable(false);
        loginCode.setFocusable(false);
        loginCode.setBackground(new Color(0xF1F5F7));
        loginCode.setForeground(UiKit.PRIMARY_DARK);
        loginCode.setFont(UiKit.F_BOLD);
        loginCode.setToolTipText("Mã đăng nhập được tự động sinh theo chức vụ");

        searchField.setPreferredSize(new Dimension(210, 34));
    }

    private void configureTable() {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(40);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        table.getColumnModel().getColumn(0).setPreferredWidth(135);
        table.getColumnModel().getColumn(1).setPreferredWidth(155);
        table.getColumnModel().getColumn(2).setPreferredWidth(105);
        table.getColumnModel().getColumn(3).setPreferredWidth(155);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);

        table.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tb, v, s, false, r, c);
                l.setFont(UiKit.F_BOLD);
                l.setForeground(s ? UiKit.TEXT : UiKit.PRIMARY_DARK);
                l.setBorder(new EmptyBorder(0, 10, 0, 10));
                return l;
            }
        });

        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tb, v, s, false, r, c);
                String text = v == null ? "" : v.toString();
                boolean suspended = "Tạm ngưng".equals(text);
                l.setFont(UiKit.F_BOLD);
                l.setForeground(suspended ? UiKit.DANGER : UiKit.PRIMARY_DARK);
                l.setBorder(new EmptyBorder(0, 10, 0, 10));
                return l;
            }
        });
    }

    private JPanel createFormCard() {
        JPanel card = UiKit.card(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        JLabel title = UiKit.h2("Tạo tài khoản nhân viên");
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sub1 = UiKit.muted("Mã đăng nhập tự động sinh theo chức vụ.");
        sub1.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sub2 = UiKit.muted("Mật khẩu tạm chỉ hiển thị một lần.");
        sub2.setAlignmentX(Component.LEFT_ALIGNMENT);
        head.add(title);
        head.add(Box.createVerticalStrut(4));
        head.add(sub1);
        head.add(Box.createVerticalStrut(2));
        head.add(sub2);
        head.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiKit.BORDER),
                new EmptyBorder(0, 0, 12, 0)
        ));
        card.add(head, BorderLayout.NORTH);

        JPanel fields = new JPanel();
        fields.setOpaque(false);
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));

        JPanel fName = UiKit.nhan("Họ tên nhân viên *", name);
        JPanel fMail = UiKit.nhan("Email *", mail);
        JPanel fRole = UiKit.nhan("Chức vụ", role);
        JPanel fCode = UiKit.nhan("Mã đăng nhập", loginCode);

        fName.setAlignmentX(Component.LEFT_ALIGNMENT);
        fMail.setAlignmentX(Component.LEFT_ALIGNMENT);
        fRole.setAlignmentX(Component.LEFT_ALIGNMENT);
        fCode.setAlignmentX(Component.LEFT_ALIGNMENT);

        fields.add(fName);
        fields.add(Box.createVerticalStrut(12));
        fields.add(fMail);
        fields.add(Box.createVerticalStrut(12));
        fields.add(fRole);
        fields.add(Box.createVerticalStrut(12));
        fields.add(fCode);

        JPanel formWrap = new JPanel(new BorderLayout());
        formWrap.setOpaque(false);
        formWrap.add(fields, BorderLayout.NORTH);
        card.add(formWrap, BorderLayout.CENTER);

        JButton clear = UiKit.secondary("Xóa nhập");
        clear.addActionListener(e -> {
            name.setText("");
            mail.setText("");
            capNhatMaDangNhap(false);
        });

        JButton create = Screen.button("Tạo tài khoản", this::taoTaiKhoan);

        JPanel actions = new JPanel(new GridLayout(1, 2, 10, 0));
        actions.setOpaque(false);
        actions.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UiKit.BORDER),
                new EmptyBorder(12, 0, 0, 0)
        ));
        actions.add(clear);
        actions.add(create);
        card.add(actions, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createTableCard() {
        JPanel card = UiKit.card(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel head = new JPanel(new BorderLayout(12, 0));
        head.setOpaque(false);
        head.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiKit.BORDER),
                new EmptyBorder(0, 0, 12, 0)
        ));

        JPanel titleGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titleGroup.setOpaque(false);
        titleGroup.add(UiKit.h2("Danh sách tài khoản"));
        titleGroup.add(countBadge);

        JPanel rightTools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightTools.setOpaque(false);
        rightTools.add(searchField);
        JButton refreshBtn = UiKit.secondary("Làm mới");
        refreshBtn.addActionListener(e -> {
            capNhatMaDangNhap(false);
            taiDanhSachTaiKhoan(false);
        });
        rightTools.add(refreshBtn);

        head.add(titleGroup, BorderLayout.WEST);
        head.add(rightTools, BorderLayout.EAST);
        card.add(head, BorderLayout.NORTH);

        card.add(UiKit.khungCuon(table), BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(10, 0));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UiKit.BORDER),
                new EmptyBorder(12, 0, 0, 0)
        ));

        footer.add(selectedHint, BorderLayout.CENTER);

        if (PhienLamViec.getVaiTro() == VaiTro.CHU_CUA_HANG) {
            JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            btnGroup.setOpaque(false);
            btnGroup.add(tempPwdBtn);
            btnGroup.add(reactivateBtn);
            btnGroup.add(suspendBtn);
            footer.add(btnGroup, BorderLayout.EAST);
        }

        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private void initEvents() {
        role.addActionListener(e -> capNhatMaDangNhap(false));

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                renderTable(null);
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                renderTable(null);
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                renderTable(null);
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !updatingTable) {
                updateActionButtons();
            }
        });

        tempPwdBtn.addActionListener(e -> taoMatKhauTam());
        suspendBtn.addActionListener(e -> doiTrangThaiTaiKhoan(false));
        reactivateBtn.addActionListener(e -> doiTrangThaiTaiKhoan(true));
    }

    private void taoTaiKhoan() {
        if (!UiKit.xacNhan(this, "Tạo tài khoản cho nhân viên này?")) return;
        VaiTro selectedRole = (VaiTro) role.getSelectedItem();
        UiKit.nen(
                this,
                () -> business.taoTaiKhoanNhanVien(name.getText(), mail.getText(), selectedRole),
                result -> {
                    name.setText("");
                    mail.setText("");
                    capNhatMaDangNhap(false);
                    taiDanhSachTaiKhoan(false);
                    hienThiThongTinTaiKhoanMoi(result);
                }
        );
    }

    private void hienThiThongTinTaiKhoanMoi(TaiKhoanBusiness.KetQua result) {
        hienThiHopThoaiMatKhauTam(
                "Tạo tài khoản thành công",
                "Tạo tài khoản nhân viên thành công!",
                result
        );
    }

    private void hienThiHopThoaiMatKhauTam(String dialogTitle, String bannerTitle, TaiKhoanBusiness.KetQua result) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, dialogTitle, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(UiKit.WHITE);
        root.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel banner = new JPanel(new BorderLayout(0, 4));
        banner.setBackground(UiKit.PRIMARY_SOFT);
        banner.setBorder(new CompoundBorder(
                new LineBorder(new Color(0xC3E8E0), 1, true),
                new EmptyBorder(12, 14, 12, 14)
        ));
        JLabel title = UiKit.label(bannerTitle, new Font("Segoe UI", Font.BOLD, 16), UiKit.PRIMARY_DARK);
        JLabel note = UiKit.muted("Bạn có thể bôi đen trực tiếp hoặc bấm Sao chép để gửi cho nhân viên.");
        banner.add(title, BorderLayout.NORTH);
        banner.add(note, BorderLayout.SOUTH);
        root.add(banner, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        String maDN = result.taiKhoan.getTenDangNhap();
        String mkTam = result.matKhauTam;

        JLabel copyStatus = UiKit.label(" ", UiKit.F_SMALL, UiKit.PRIMARY_DARK);
        copyStatus.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(taoDongSaoChep("Mã đăng nhập", maDN, copyStatus));
        content.add(Box.createVerticalStrut(12));
        content.add(taoDongSaoChep("Mật khẩu tạm", mkTam, copyStatus));
        content.add(Box.createVerticalStrut(10));

        JLabel warn = UiKit.muted("Mật khẩu tạm chỉ hiển thị một lần. Hãy yêu cầu nhân viên đổi mật khẩu sau khi đăng nhập.");
        warn.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(warn);
        content.add(Box.createVerticalStrut(4));
        content.add(copyStatus);

        root.add(content, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        JButton copyAll = UiKit.secondary("Sao chép tất cả");
        copyAll.addActionListener(e -> {
            saoChepClipboard("Mã đăng nhập: " + maDN + "\nMật khẩu tạm: " + mkTam);
            copyStatus.setText("Đã sao chép mã đăng nhập và mật khẩu tạm vào clipboard.");
        });

        JButton close = UiKit.primary("Đóng");
        close.addActionListener(e -> dialog.dispose());

        actions.add(copyAll);
        actions.add(close);
        root.add(actions, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(470, dialog.getHeight()));
        dialog.setLocationRelativeTo(owner != null ? owner : this);
        dialog.setVisible(true);
    }

    private JPanel taoDongSaoChep(String nhan, String giaTri, JLabel statusLabel) {
        JPanel wrap = new JPanel(new BorderLayout(0, 5));
        wrap.setOpaque(false);
        wrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        wrap.add(UiKit.label(nhan, UiKit.F_SMALL, UiKit.MUTED), BorderLayout.NORTH);

        JTextField field = new JTextField(giaTri);
        field.setEditable(false);
        field.setFocusable(true);
        field.setFont(new Font("Consolas", Font.BOLD, 14));
        field.setForeground(UiKit.TEXT);
        field.setBackground(new Color(0xF6F9FA));
        field.setBorder(UiKit.oNhapBorder());
        field.setCaretPosition(0);

        JButton copyBtn = UiKit.secondary("Sao chép");
        copyBtn.setPreferredSize(new Dimension(102, 34));
        copyBtn.addActionListener(e -> {
            saoChepClipboard(giaTri);
            field.requestFocusInWindow();
            field.selectAll();
            statusLabel.setText("Đã sao chép " + nhan.toLowerCase(Locale.ROOT) + ".");
        });

        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.add(field, BorderLayout.CENTER);
        row.add(copyBtn, BorderLayout.EAST);
        wrap.add(row, BorderLayout.CENTER);
        return wrap;
    }

    private static void saoChepClipboard(String text) {
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
    }

    private void taoMatKhauTam() {
        TaiKhoan tk = selectedAccount();
        if (tk == null) {
            UiKit.thongBao(this, "Vui lòng chọn một tài khoản nhân viên trong bảng.");
            return;
        }
        String ten = layTen(tk);
        if (!UiKit.xacNhan(this, "Bạn có chắc muốn đặt mật khẩu tạm (" + TaiKhoanBusiness.MAT_KHAU_TAM_MAC_DINH
                + ") cho tài khoản " + tk.getTenDangNhap() + " (" + ten + ")?")) {
            return;
        }
        String maTK = tk.getMaTK();
        UiKit.nen(
                this,
                () -> business.taoMatKhauTam(maTK),
                result -> hienThiHopThoaiMatKhauTam(
                        "Tạo mật khẩu tạm thành công",
                        "Đã đặt mật khẩu tạm thành công!",
                        result
                )
        );
    }

    private void doiTrangThaiTaiKhoan(boolean hoatDong) {
        TaiKhoan tk = selectedAccount();
        if (tk == null) {
            UiKit.thongBao(this, "Vui lòng chọn một tài khoản nhân viên trong bảng.");
            return;
        }
        String hanhDong = hoatDong ? "mở lại" : "tạm ngưng";
        String ten = layTen(tk);
        if (!UiKit.xacNhan(this, "Bạn có chắc muốn " + hanhDong + " tài khoản "
                + tk.getTenDangNhap() + " (" + ten + ")?")) {
            return;
        }
        String maTK = tk.getMaTK();
        UiKit.nen(
                this,
                () -> {
                    business.capNhatTrangThaiTaiKhoan(maTK, hoatDong);
                    return business.danhSachTaiKhoan();
                },
                list -> {
                    allAccounts = list;
                    renderTable(maTK);
                    UiKit.thongBao(this, hoatDong
                            ? "Đã mở lại tài khoản " + tk.getTenDangNhap() + "."
                            : "Đã tạm ngưng tài khoản " + tk.getTenDangNhap() + ".");
                }
        );
    }

    @Override
    public void lamMoiTuDong() {
        capNhatMaDangNhap(true);
        taiDanhSachTaiKhoan(true);
    }

    private void capNhatMaDangNhap(boolean silent) {
        VaiTro selected = (VaiTro) role.getSelectedItem();
        if (selected == null) {
            loginCode.setText("");
            return;
        }
        if (!silent) {
            loginCode.setText("Đang tạo mã...");
        }
        java.util.function.Consumer<String> onDone = code -> {
            if (role.getSelectedItem() == selected) {
                loginCode.setText(code);
            }
        };
        if (silent) {
            UiKit.nenImLang(() -> business.sinhMaDangNhap(selected), onDone, null);
        } else {
            UiKit.nen(this, () -> business.sinhMaDangNhap(selected), onDone);
        }
    }

    private void taiDanhSachTaiKhoan(boolean silent) {
        if (loadingList) {
            pendingReload = true;
            return;
        }
        loadingList = true;
        pendingReload = false;

        TaiKhoan prev = selectedAccount();
        String prevMaTK = prev == null ? null : prev.getMaTK();

        java.util.function.Consumer<List<TaiKhoan>> onDone = list -> {
            allAccounts = list == null ? List.of() : list;
            renderTable(prevMaTK);
        };

        Runnable onFinish = () -> {
            loadingList = false;
            if (pendingReload) {
                pendingReload = false;
                taiDanhSachTaiKhoan(true);
            }
        };

        if (silent) {
            UiKit.nenImLang(business::danhSachTaiKhoan, onDone, onFinish);
        } else {
            UiKit.nen(
                    this,
                    () -> {
                        try {
                            return business.danhSachTaiKhoan();
                        } finally {
                            SwingUtilities.invokeLater(onFinish);
                        }
                    },
                    onDone
            );
        }
    }

    private void renderTable(String restoreMaTK) {
        String keepMaTK = restoreMaTK;
        if (keepMaTK == null) {
            TaiKhoan curr = selectedAccount();
            if (curr != null) keepMaTK = curr.getMaTK();
        }

        String kw = searchField.getText().trim().toLowerCase(Locale.ROOT);
        List<TaiKhoan> filtered = new ArrayList<>();
        for (TaiKhoan tk : allAccounts) {
            if (!TaiKhoanBusiness.laMaDangNhapNhanVienHopLe(tk.getTenDangNhap())) {
                continue;
            }
            if (kw.isEmpty()
                    || layTen(tk).toLowerCase(Locale.ROOT).contains(kw)
                    || layEmail(tk).toLowerCase(Locale.ROOT).contains(kw)
                    || Screen.str(tk.getTenDangNhap()).toLowerCase(Locale.ROOT).contains(kw)
                    || layChucVu(tk).toLowerCase(Locale.ROOT).contains(kw)) {
                filtered.add(tk);
            }
        }
        displayedAccounts = filtered;
        countBadge.setText(filtered.size() + " tài khoản");

        updatingTable = true;
        try {
            model.setRowCount(0);
            int restoreRow = -1;
            for (int i = 0; i < filtered.size(); i++) {
                TaiKhoan tk = filtered.get(i);
                model.addRow(new Object[]{
                        layTen(tk),
                        layEmail(tk),
                        tk.getTenDangNhap(),
                        layChucVu(tk),
                        tk.isTrangThai() ? "Hoạt động" : "Tạm ngưng"
                });
                if (keepMaTK != null && keepMaTK.equals(tk.getMaTK())) {
                    restoreRow = i;
                }
            }
            if (restoreRow >= 0 && restoreRow < table.getRowCount()) {
                table.setRowSelectionInterval(restoreRow, restoreRow);
            }
        } finally {
            updatingTable = false;
        }
        updateActionButtons();
    }

    private TaiKhoan selectedAccount() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        int modelRow = table.convertRowIndexToModel(row);
        if (modelRow < 0 || modelRow >= displayedAccounts.size()) return null;
        return displayedAccounts.get(modelRow);
    }

    private void updateActionButtons() {
        boolean isOwner = PhienLamViec.getVaiTro() == VaiTro.CHU_CUA_HANG;
        TaiKhoan tk = selectedAccount();
        if (tk == null) {
            tempPwdBtn.setEnabled(false);
            suspendBtn.setEnabled(false);
            reactivateBtn.setEnabled(false);
            selectedHint.setText("Chọn nhân viên trong bảng để tạo mật khẩu tạm, tạm ngưng hoặc mở lại.");
            return;
        }
        if (tk.getVaiTro() == VaiTro.CHU_CUA_HANG) {
            tempPwdBtn.setEnabled(false);
            suspendBtn.setEnabled(false);
            reactivateBtn.setEnabled(false);
            selectedHint.setText("Không thể thao tác trên tài khoản Chủ cửa hàng.");
            return;
        }
        tempPwdBtn.setEnabled(isOwner);
        suspendBtn.setEnabled(isOwner && tk.isTrangThai());
        reactivateBtn.setEnabled(isOwner && !tk.isTrangThai());
        selectedHint.setText("Đang chọn: " + layTen(tk) + " (" + tk.getTenDangNhap() + ")");
    }

    private static String layTen(TaiKhoan tk) {
        if (tk.getNhanVien() != null && tk.getNhanVien().getHoTen() != null) {
            return tk.getNhanVien().getHoTen();
        }
        if (tk.getChuCuaHang() != null && tk.getChuCuaHang().getHoTen() != null) {
            return tk.getChuCuaHang().getHoTen();
        }
        return "—";
    }

    private static String layEmail(TaiKhoan tk) {
        if (tk.getNhanVien() != null && tk.getNhanVien().getEmail() != null) {
            return tk.getNhanVien().getEmail();
        }
        if (tk.getChuCuaHang() != null && tk.getChuCuaHang().getEmail() != null) {
            return tk.getChuCuaHang().getEmail();
        }
        return "—";
    }

    private static String layChucVu(TaiKhoan tk) {
        return tk.getVaiTro() == null ? "—" : tk.getVaiTro().getNhan();
    }
}
