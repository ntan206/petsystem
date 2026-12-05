
package gui;

import business.SanPhamBusiness;
import entity.*;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;

public class SanPhamPanel extends JPanel {

    private final SanPhamBusiness api = new SanPhamBusiness();

    private final DefaultTableModel model = UiKit.modelKhongSua(
        "Mã", "Tên sản phẩm", "Giá bán", "Tồn", "Trạng thái"
    );

    private final JTable table = UiKit.bang(model);

    private java.util.List<SanPhamPhuKien> items = java.util.List.of();

    private final JTextField search = UiKit.field(18);
    private final JTextField name = UiKit.field(16);
    private final JTextField barcode = UiKit.field(12);
    private final JTextField cost = UiKit.field(10);
    private final JTextField price = UiKit.field(10);
    private final JTextField stock = UiKit.field(7);
    private final JTextField minimum = UiKit.field(7);

    private final JTextArea desc = UiKit.textArea(2);

    private final JComboBox<DanhMuc> categories = UiKit.combo();

    public SanPhamPanel() {
        setLayout(new BorderLayout());

        JPanel content = Screen.vertical();

        // Danh sách sản phẩm
        barcode.setEditable(false);
        barcode.setFocusable(false);
        barcode.setEnabled(false);

        JPanel list = UiKit.card(new BorderLayout(8, 8));

        list.add(
            Screen.row(
                search,
                Screen.buttonAlt("Tìm sản phẩm", this::load)
            ),
            BorderLayout.NORTH
        );

        table.setPreferredScrollableViewportSize(
            new Dimension(550, 200)
        );

        list.add(UiKit.khungCuon(table));

        content.add(list);
        content.add(Box.createVerticalStrut(12));

        // Form thêm / cập nhật sản phẩm
        JPanel edit = UiKit.card(new BorderLayout(8, 10));

        edit.add(
            UiKit.h2("Thêm / cập nhật sản phẩm"),
            BorderLayout.NORTH
        );

        JPanel form = Screen.form(
            UiKit.nhan("Danh mục", categories),
            UiKit.nhan("Tên sản phẩm (*)", name),
            UiKit.nhan("Mã vạch", barcode),
            UiKit.nhan("Giá vốn", cost),
            UiKit.nhan("Giá bán (*)", price),
            UiKit.nhan("Số lượng tồn", stock),
            UiKit.nhan("Ngưỡng tối thiểu", minimum),
            UiKit.nhan("Mô tả", new JScrollPane(desc))
        );

        edit.add(form);

        edit.add(
            Screen.row(
                Screen.button("Thêm mới", () -> save(false)),
                Screen.buttonAlt("Cập nhật", () -> save(true)),
                Screen.buttonAlt("Xóa trắng", this::xoaTrang),
                Screen.buttonAlt("Tạm ngưng", () -> state(false)),
                Screen.buttonAlt("Kinh doanh lại", () -> state(true))
            ),
            BorderLayout.SOUTH
        );

        content.add(edit);

        add(
            Screen.page(
                "Quản lý sản phẩm & kho",
                "Admin · UC001 / UC002 / UC003",
                Screen.scrollPage(content)
            )
        );

        // Xử lý chọn sản phẩm trên bảng
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                select();
            }
        });

        SwingUtilities.invokeLater(this::load);
    }

    // Tải danh sách sản phẩm và danh mục
    private void load() {
        UiKit.nen(this, () -> new Object[]{
            api.danhMucSanPham(),
            api.tim(search.getText(), null)
        }, data -> {

            categories.removeAllItems();

            for (DanhMuc d : (java.util.List<DanhMuc>) data[0]) {
                categories.addItem(d);
            }

            items = (java.util.List<SanPhamPhuKien>) data[1];

            model.setRowCount(0);

            for (SanPhamPhuKien x : items) {
                model.addRow(new Object[]{
                    x.getMaSP(),
                    x.getTenSP(),
                    util.Tien.dinhDang(x.getGiaBan()),
                    x.getSoLuongTon(),
                    x.getTrangThai()
                });
            }
        });
    }

    // Lấy sản phẩm đang được chọn
    private SanPhamPhuKien selected() {
        int i = table.getSelectedRow();

        return i < 0
            ? null
            : items.get(table.convertRowIndexToModel(i));
    }

    // Hiển thị thông tin sản phẩm lên form
    private void select() {
        SanPhamPhuKien x = selected();

        if (x == null) {
            return;
        }

        name.setText(x.getTenSP());
        barcode.setText(Screen.str(x.getMaVach()));

        cost.setText("" + x.getGiaVon());
        price.setText("" + x.getGiaBan());
        stock.setText("" + x.getSoLuongTon());
        minimum.setText("" + x.getNguongToiThieu());

        desc.setText(Screen.str(x.getMoTa()));

        for (int i = 0; i < categories.getItemCount(); i++) {
            if (categories.getItemAt(i).getMaDM()
                    .equals(x.getDanhMuc().getMaDM())) {

                categories.setSelectedIndex(i);
            }
        }
    }

    // Xóa trắng thông tin trên form
    private void xoaTrang() {
        table.clearSelection();

        name.setText("");
        barcode.setText("");
        cost.setText("");
        price.setText("");
        stock.setText("");
        minimum.setText("");
        desc.setText("");

        if (categories.getItemCount() > 0) {
            categories.setSelectedIndex(0);
        }
    }

    // Thêm mới hoặc cập nhật sản phẩm
    private void save(boolean update) {
        Screen.perform(this, () -> {

            SanPhamPhuKien x = selected();

            if (update && x == null) {
                throw new IllegalArgumentException(
                    "Chọn sản phẩm cần cập nhật."
                );
            }

            DanhMuc d = (DanhMuc) categories.getSelectedItem();

            if (d == null) {
                throw new IllegalArgumentException(
                    "Chưa có danh mục sản phẩm."
                );
            }

            if (!UiKit.xacNhan(
                    this,
                    "Xác nhận " + (update ? "cập nhật" : "thêm")
                        + " sản phẩm?")) {
                return;
            }

            String maVach = (
                barcode.getText() == null
                || barcode.getText().isBlank()
            )
                ? api.sinhMaVachMoi()
                : barcode.getText().trim();

            barcode.setText(maVach);

            UiKit.nen(this,
                () -> update
                    ? api.capNhat(
                        x.getMaSP(),
                        d.getMaDM(),
                        name.getText(),
                        maVach,
                        Screen.number(cost),
                        Screen.number(price),
                        Screen.integer(stock),
                        Screen.integer(minimum),
                        desc.getText()
                    )
                    : api.them(
                        d.getMaDM(),
                        name.getText(),
                        maVach,
                        Screen.number(cost),
                        Screen.number(price),
                        Screen.integer(stock),
                        Screen.integer(minimum),
                        desc.getText()
                    ),
                result -> {
                    UiKit.thongBao(
                        this,
                        "Đã lưu sản phẩm: " + result.getMaSP()
                    );

                    load();
                    barcode.setText(maVach);
                }
            );
        });
    }

    // Thay đổi trạng thái kinh doanh sản phẩm
    private void state(boolean enabled) {
        SanPhamPhuKien x = selected();

        if (x == null) {
            UiKit.thongBao(this, "Chọn sản phẩm trước.");
            return;
        }

        if (!UiKit.xacNhan(
                this,
                "Thay đổi trạng thái sản phẩm "
                    + x.getTenSP() + "?")) {
            return;
        }

        UiKit.nen(this,
            () -> {
                if (enabled) {
                    api.kinhDoanhLai(x.getMaSP());
                } else {
                    api.tamNgung(x.getMaSP());
                }

                return true;
            },
            r -> load()
        );
    }
}
