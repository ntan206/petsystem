
package gui;

import business.DichVuBusiness;
import entity.*;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;

public class DichVuPanel extends JPanel implements Screen.Refreshable {

    private static final long serialVersionUID = 1L;

    private final DichVuBusiness api = new DichVuBusiness();

    private final DefaultTableModel model = UiKit.modelKhongSua(
        "Mã", "Dịch vụ", "Giá", "Thời lượng", "Trạng thái"
    );

    private final JTable table = UiKit.bang(model);

    private java.util.List<DichVu> items = java.util.List.of();

    private final JTextField search = UiKit.field(20);
    private final JTextField name = UiKit.field(18);
    private final JTextField price = UiKit.field(10);
    private final JTextField duration = UiKit.field(8);
    private final JTextField species = UiKit.field(12);

    private final JTextArea desc = UiKit.textArea(2);

    private final JComboBox<DanhMuc> categories = UiKit.combo();
    private boolean dangTai = false;
    private boolean canLamMoiLai = false;
    private boolean dangLamMoiTuDong = false;

    public DichVuPanel() {
        setLayout(new BorderLayout());

        JPanel content = Screen.vertical();

        // Danh sách dịch vụ
        JPanel list = UiKit.card(new BorderLayout(8, 10));

        list.add(
            Screen.row(
                search,
                Screen.buttonAlt("Tìm dịch vụ", this::load)
            ),
            BorderLayout.NORTH
        );

        table.setPreferredScrollableViewportSize(
            new Dimension(520, 200)
        );

        list.add(UiKit.khungCuon(table));

        content.add(list);
        content.add(Box.createVerticalStrut(12));

        // Form thông tin dịch vụ
        JPanel form = UiKit.card(new BorderLayout(8, 10));

        form.add(
            UiKit.h2("Thông tin gói dịch vụ"),
            BorderLayout.NORTH
        );

        form.add(
            Screen.form(
                UiKit.nhan("Danh mục", categories),
                UiKit.nhan("Tên dịch vụ (*)", name),
                UiKit.nhan("Giá dịch vụ", price),
                UiKit.nhan("Thời lượng (phút)", duration),
                UiKit.nhan("Loại thú cưng", species),
                UiKit.nhan("Mô tả", new JScrollPane(desc))
            )
        );

        form.add(
            Screen.row(
                Screen.button("Thêm dịch vụ", () -> save(false)),
                Screen.buttonAlt("Cập nhật", () -> save(true)),
                Screen.buttonAlt("Tạm ngưng / xóa", this::stop)
            ),
            BorderLayout.SOUTH
        );

        content.add(form);

        add(
            Screen.page(
                "Quản lý dịch vụ",
                "Admin · UC0013 / UC0014 / UC0015",
                Screen.scrollPage(content)
            )
        );

        // Xử lý chọn dịch vụ trên bảng
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !dangLamMoiTuDong) {
                select();
            }
        });

        SwingUtilities.invokeLater(this::load);
    }

    @Override
    public void lamMoiTuDong() {
        load(true);
    }

    // Tải danh sách dịch vụ và danh mục
    private void load() {
        load(false);
    }

    @SuppressWarnings("unchecked")
    private void load(boolean silent) {
        if (dangTai) {
            canLamMoiLai = true;
            return;
        }
        if (silent && categories.isPopupVisible()) {
            return;
        }
        dangTai = true;
        canLamMoiLai = false;

        String queryText = search.getText();
        java.util.concurrent.Callable<Object[]> task = () -> new Object[]{
            api.danhMucDichVu(),
            api.tim(queryText, null)
        };

        java.util.function.Consumer<Object[]> onDone = data -> {
            DanhMuc selectedCat = (DanhMuc) categories.getSelectedItem();
            String selectedCatId = selectedCat == null ? null : selectedCat.getMaDM();

            categories.removeAllItems();
            DanhMuc matchedCat = null;
            for (DanhMuc d : (java.util.List<DanhMuc>) data[0]) {
                categories.addItem(d);
                if (selectedCatId != null && selectedCatId.equals(d.getMaDM())) {
                    matchedCat = d;
                }
            }
            if (matchedCat != null) {
                categories.setSelectedItem(matchedCat);
            }

            DichVu prevItem = selected();
            String selectedId = prevItem == null ? null : prevItem.getMaDV();

            items = (java.util.List<DichVu>) data[1];

            dangLamMoiTuDong = silent;
            try {
                model.setRowCount(0);

                int restoreRow = -1;
                for (int idx = 0; idx < items.size(); idx++) {
                    DichVu x = items.get(idx);
                    model.addRow(new Object[]{
                        x.getMaDV(),
                        x.getTenDV(),
                        util.Tien.dinhDang(x.getGiaDV()),
                        x.getThoiLuong(),
                        x.getTrangThai()
                    });
                    if (selectedId != null && selectedId.equals(x.getMaDV())) {
                        restoreRow = idx;
                    }
                }

                if (restoreRow >= 0) {
                    int viewRow = table.convertRowIndexToView(restoreRow);
                    if (viewRow >= 0) {
                        table.setRowSelectionInterval(viewRow, viewRow);
                    }
                }
            } finally {
                dangLamMoiTuDong = false;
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

    // Lấy dịch vụ đang được chọn
    private DichVu selected() {
        int i = table.getSelectedRow();

        if (i < 0) {
            return null;
        }

        int m = table.convertRowIndexToModel(i);
        return (m < 0 || m >= items.size()) ? null : items.get(m);
    }

    // Hiển thị thông tin dịch vụ lên form
    private void select() {
        DichVu x = selected();

        if (x == null) {
            return;
        }

        name.setText(x.getTenDV());
        price.setText("" + x.getGiaDV());
        duration.setText(Screen.str(x.getThoiLuong()));
        species.setText(Screen.str(x.getLoaiThuCung()));
        desc.setText(Screen.str(x.getMoTa()));

        if (x.getDanhMuc() != null) {
            for (int i = 0; i < categories.getItemCount(); i++) {
                if (categories.getItemAt(i).getMaDM()
                        .equals(x.getDanhMuc().getMaDM())) {

                    categories.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    // Thêm hoặc cập nhật dịch vụ
    private void save(boolean update) {
        Screen.perform(this, () -> {

            DichVu x = selected();

            if (update && x == null) {
                throw new IllegalArgumentException(
                    "Chọn dịch vụ cần cập nhật."
                );
            }

            DanhMuc d = (DanhMuc) categories.getSelectedItem();

            if (d == null) {
                throw new IllegalArgumentException(
                    "Chưa có danh mục dịch vụ."
                );
            }

            String ten = name.getText();
            double gia = Screen.number(price);
            Integer mins = duration.getText().isBlank()
                ? null
                : Screen.integer(duration);
            String loai = species.getText();
            String moTa = desc.getText();

            UiKit.nen(this,
                () -> update
                    ? api.capNhat(
                        x.getMaDV(),
                        d.getMaDM(),
                        ten,
                        gia,
                        mins,
                        loai,
                        moTa,
                        x.getTrangThai()
                    )
                    : api.them(
                        d.getMaDM(),
                        ten,
                        gia,
                        mins,
                        loai,
                        moTa
                    ),
                r -> {
                    UiKit.thongBao(this, "Đã lưu dịch vụ.");
                    load();
                }
            );
        });
    }

    // Tạm ngưng hoặc xóa dịch vụ
    private void stop() {
        DichVu x = selected();

        if (x == null) {
            return;
        }

        if (!UiKit.xacNhan(
                this,
                "Tạm ngưng/xóa dịch vụ " + x.getTenDV() + "?")) {
            return;
        }

        UiKit.nen(this,
            () -> api.xoaHoacNgung(x.getMaDV()),
            r -> {
                UiKit.thongBao(this, "Đã xử lý dịch vụ.");
                load();
            }
        );
    }
}
