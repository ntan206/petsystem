
package gui;

import business.DichVuBusiness;
import entity.*;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;

public class DichVuPanel extends JPanel {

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
            if (!e.getValueIsAdjusting()) {
                select();
            }
        });

        SwingUtilities.invokeLater(this::load);
    }

    // Tải danh sách dịch vụ và danh mục
    private void load() {
        UiKit.nen(this, () -> new Object[]{
            api.danhMucDichVu(),
            api.tim(search.getText(), null)
        }, data -> {

            categories.removeAllItems();

            for (DanhMuc d : (java.util.List<DanhMuc>) data[0]) {
                categories.addItem(d);
            }

            items = (java.util.List<DichVu>) data[1];

            model.setRowCount(0);

            for (DichVu x : items) {
                model.addRow(new Object[]{
                    x.getMaDV(),
                    x.getTenDV(),
                    util.Tien.dinhDang(x.getGiaDV()),
                    x.getThoiLuong(),
                    x.getTrangThai()
                });
            }
        });
    }

    // Lấy dịch vụ đang được chọn
    private DichVu selected() {
        int i = table.getSelectedRow();

        return i < 0
            ? null
            : items.get(table.convertRowIndexToModel(i));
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

        for (int i = 0; i < categories.getItemCount(); i++) {
            if (categories.getItemAt(i).getMaDM()
                    .equals(x.getDanhMuc().getMaDM())) {

                categories.setSelectedIndex(i);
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

            Integer mins = duration.getText().isBlank()
                ? null
                : Screen.integer(duration);

            UiKit.nen(this,
                () -> update
                    ? api.capNhat(
                        x.getMaDV(),
                        d.getMaDM(),
                        name.getText(),
                        Screen.number(price),
                        mins,
                        species.getText(),
                        desc.getText(),
                        x.getTrangThai()
                    )
                    : api.them(
                        d.getMaDM(),
                        name.getText(),
                        Screen.number(price),
                        mins,
                        species.getText(),
                        desc.getText()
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
