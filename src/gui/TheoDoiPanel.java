
package gui;

import business.*;
import entity.*;
import enums.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;

import java.awt.*;

public class TheoDoiPanel extends JPanel {

    private final TheoDoiBusiness service = new TheoDoiBusiness();

    private final JTextField search = UiKit.hintField(
        "Tìm tên thú cưng, chủ nuôi, mã phiếu...",
        22
    );

    private final JComboBox<Object> filter = UiKit.combo();

    private final DefaultTableModel model = UiKit.modelKhongSua(
        "Mã phiếu",
        "Thú cưng",
        "Chủ nuôi",
        "Dịch vụ",
        "Phụ trách",
        "Trạng thái"
    );

    private final JTable table = UiKit.bang(model);

    private java.util.List<ThuCungDichVu> items =
        java.util.List.of();

    private final JTextArea note = UiKit.textArea(3);

    private final JComboBox<TrangThaiPhieuDichVu> next =
        UiKit.combo();

    // Thẻ chi tiết
    private final JLabel dPet = UiKit.label(
        "Chọn một phiếu",
        new Font("Segoe UI", Font.BOLD, 17),
        UiKit.TEXT
    );

    private final JLabel dCode = UiKit.muted(
        "Bấm vào một dòng trong danh sách để xem chi tiết"
    );

    private final JLabel dStatus = UiKit.badge(
        " ",
        UiKit.PRIMARY_SOFT,
        UiKit.PRIMARY_DARK
    );

    private final JLabel vOwner = val();
    private final JLabel vPhone = val();
    private final JLabel vService = val();
    private final JLabel vPrice = val();
    private final JLabel vStaff = val();

    private final JLabel vWarn = new JLabel();

    private final JPanel warnBox = new JPanel(
        new BorderLayout()
    );

    private static JLabel val() {
        JLabel l = UiKit.bold("—");

        l.setHorizontalAlignment(SwingConstants.RIGHT);

        return l;
    }

    public TheoDoiPanel() {
        setLayout(new BorderLayout());
        setBackground(UiKit.BG);

        // Khởi tạo bộ lọc trạng thái
        filter.addItem("Tất cả đang theo dõi");

        for (TrangThaiPhieuDichVu v :
                new TrangThaiPhieuDichVu[]{
                    TrangThaiPhieuDichVu.DANG_KY,
                    TrangThaiPhieuDichVu.DANG_CHAM_SOC,
                    TrangThaiPhieuDichVu.HOAN_TAT
                }) {

            filter.addItem(v);
        }

        filter.setPreferredSize(new Dimension(190, 34));
        search.setPreferredSize(new Dimension(280, 34));

        // Khu vực danh sách phiếu
        JPanel left = UiKit.card(
            new BorderLayout(8, 12)
        );

        left.add(
            Screen.row(
                search,
                filter,
                Screen.buttonAlt("Tìm / Làm mới", this::load)
            ),
            BorderLayout.NORTH
        );

        left.add(
            UiKit.khungCuon(table),
            BorderLayout.CENTER
        );

        // Khu vực thông tin chi tiết
        JPanel right = UiKit.card(
            new BorderLayout(0, 14)
        );

        right.setPreferredSize(new Dimension(360, 0));

        right.setBorder(
            new EmptyBorder(18, 20, 18, 20)
        );

        // Đầu thẻ: tên thú cưng và trạng thái
        JPanel head = new JPanel(
            new BorderLayout(10, 0)
        );

        head.setOpaque(false);

        JPanel headTxt = new JPanel(
            new GridLayout(2, 1, 0, 2)
        );

        headTxt.setOpaque(false);
        headTxt.add(dPet);
        headTxt.add(dCode);

        head.add(headTxt, BorderLayout.CENTER);

        JPanel stWrap = new JPanel(
            new GridBagLayout()
        );

        stWrap.setOpaque(false);
        stWrap.add(dStatus);

        dStatus.setVisible(false);

        head.add(stWrap, BorderLayout.EAST);

        right.add(head, BorderLayout.NORTH);

        // Nội dung chi tiết
        JPanel body = Screen.vertical();

        // Thông tin thú cưng và dịch vụ
        JPanel infoBox = new JPanel(
            new GridLayout(0, 1, 0, 0)
        );

        infoBox.setBackground(new Color(0xF7FBFA));

        infoBox.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiKit.BORDER),
                new EmptyBorder(4, 12, 4, 12)
            )
        );

        infoBox.add(dong("Chủ nuôi", vOwner));
        infoBox.add(dong("Số điện thoại", vPhone));
        infoBox.add(dong("Dịch vụ", vService));
        infoBox.add(dong("Giá dịch vụ", vPrice));
        infoBox.add(dong("Phụ trách", vStaff));

        infoBox.setMaximumSize(
            new Dimension(
                Integer.MAX_VALUE,
                infoBox.getPreferredSize().height
            )
        );

        body.add(infoBox);
        body.add(Box.createVerticalStrut(10));

        // Cảnh báo lưu ý đặc biệt
        warnBox.setBackground(UiKit.WARN_BG);

        warnBox.setBorder(
            new EmptyBorder(8, 12, 8, 12)
        );

        vWarn.setFont(UiKit.F_SMALL);
        vWarn.setForeground(UiKit.WARN_FG);

        warnBox.add(vWarn);
        warnBox.setVisible(false);

        body.add(warnBox);
        body.add(Box.createVerticalStrut(14));

        // Cập nhật trạng thái và ghi chú
        body.add(
            UiKit.nhan("Chuyển sang trạng thái", next)
        );

        body.add(Box.createVerticalStrut(10));

        JScrollPane ns = UiKit.khungCuon(note);

        ns.setPreferredSize(new Dimension(100, 70));

        body.add(
            UiKit.nhan("Ghi chú khi cập nhật", ns)
        );

        body.add(Box.createVerticalGlue());

        right.add(body, BorderLayout.CENTER);

        // Nút cập nhật trạng thái
        JButton update = Screen.button(
            "Lưu trạng thái",
            this::update
        );

        update.setEnabled(
            PhienLamViec.coVaiTro(VaiTro.SPA)
        );

        right.add(update, BorderLayout.SOUTH);

        // Ghép danh sách và thẻ chi tiết
        JPanel center = new JPanel(
            new BorderLayout(14, 0)
        );

        center.setOpaque(false);

        center.add(left, BorderLayout.CENTER);
        center.add(right, BorderLayout.EAST);

        add(
            Screen.page(
                "Theo dõi thú cưng",
                "",
                center
            )
        );

        // Xử lý chọn phiếu trên bảng
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                select();
            }
        });

        SwingUtilities.invokeLater(this::load);
    }

    // Tạo một dòng thông tin
    private static JPanel dong(String k, JLabel v) {
        JPanel p = new JPanel(
            new BorderLayout(10, 0)
        );

        p.setOpaque(false);

        p.setBorder(
            new EmptyBorder(7, 0, 7, 0)
        );

        p.add(UiKit.muted(k), BorderLayout.WEST);
        p.add(v, BorderLayout.CENTER);

        return p;
    }

    // Tìm kiếm phiếu theo số điện thoại
    public void timKiemSoDienThoai(String query) {
        search.setText(
            query == null ? "" : query.trim()
        );

        filter.setSelectedIndex(0);

        load();
    }

    // Tải danh sách phiếu theo dõi
    private void load() {
        Object pick = filter.getSelectedItem();

        TrangThaiPhieuDichVu status =
            pick instanceof TrangThaiPhieuDichVu t
                ? t
                : null;

        UiKit.nen(
            this,
            () -> service.danhSach(search.getText(), status),
            ds -> {
                items = ds;

                model.setRowCount(0);

                for (ThuCungDichVu p : ds) {
                    model.addRow(new Object[]{
                        p.getMaSuDungDV(),
                        p.getThuCung().getTen(),
                        p.getKhachHang() == null
                            ? ""
                            : p.getKhachHang().getHoTen(),
                        p.getDichVu().getTenDV(),
                        p.getNhanVienSpa() == null
                            ? "—"
                            : p.getNhanVienSpa().getHoTen(),
                        p.getTrangThai()
                    });
                }
            }
        );
    }

    // Hiển thị chi tiết phiếu được chọn
    private void select() {
        int i = table.getSelectedRow();

        if (i < 0 || i >= items.size()) {
            return;
        }

        ThuCungDichVu p = items.get(
            table.convertRowIndexToModel(i)
        );

        ThuCung tc = p.getThuCung();
        KhachHang kh = p.getKhachHang();

        dPet.setText(
            tc.getTen()
            + (
                tc.getGiong() == null || tc.getGiong().isBlank()
                    ? ""
                    : "  ·  " + tc.getGiong()
            )
        );

        dCode.setText(
            "Phiếu " + p.getMaSuDungDV()
        );

        dStatus.setText(
            String.valueOf(p.getTrangThai())
        );

        dStatus.setVisible(true);

        vOwner.setText(
            kh == null ? "—" : kh.getHoTen()
        );

        vPhone.setText(
            kh == null
                ? "—"
                : Screen.str(kh.getSoDienThoai())
        );

        vService.setText(
            p.getDichVu().getTenDV()
        );

        vPrice.setText(
            util.Tien.dinhDang(p.getDichVu().getGiaDV())
        );

        vStaff.setText(
            p.getNhanVienSpa() == null
                ? "—"
                : p.getNhanVienSpa().getHoTen()
        );

        // Hiển thị lưu ý đặc biệt của thú cưng
        String warn = Screen.str(tc.getLuuYDacBiet());

        vWarn.setText(
            "<html><b>Lưu ý:</b> " + warn + "</html>"
        );

        warnBox.setVisible(!warn.isBlank());

        // Ghi chú và trạng thái tiếp theo
        note.setText(
            Screen.str(p.getGhiChu())
        );

        next.removeAllItems();

        for (TrangThaiPhieuDichVu t :
                service.trangThaiTiepTheo(p.getTrangThai())) {

            next.addItem(t);
        }

        revalidate();
        repaint();
    }

    // Cập nhật trạng thái phiếu dịch vụ
    private void update() {
        int i = table.getSelectedRow();

        if (i < 0) {
            UiKit.thongBao(
                this,
                "Chọn một phiếu trước."
            );

            return;
        }

        ThuCungDichVu p = items.get(
            table.convertRowIndexToModel(i)
        );

        TrangThaiPhieuDichVu status =
            (TrangThaiPhieuDichVu) next.getSelectedItem();

        if (!UiKit.xacNhan(
                this,
                "Cập nhật trạng thái phiếu "
                    + p.getMaSuDungDV() + "?")) {

            return;
        }

        UiKit.nen(
            this,
            () -> {
                service.capNhatTrangThai(
                    p.getMaSuDungDV(),
                    status,
                    note.getText()
                );

                return true;
            },
            ok -> {
                UiKit.thongBao(
                    this,
                    "Đã cập nhật trạng thái."
                );

                load();
            }
        );
    }
}
