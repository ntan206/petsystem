
package gui;

import business.BaoCaoBusiness;

import javax.swing.*;
import javax.swing.table.*;

import java.awt.*;
import java.time.LocalDate;

public class BaoCaoPanel extends JPanel {

    private final BaoCaoBusiness api = new BaoCaoBusiness();

    private final JDatePicker from = new JDatePicker();
    private final JDatePicker to = new JDatePicker();

    private final DefaultTableModel model = UiKit.modelKhongSua(
        "Ngày", "Hóa đơn", "Sản phẩm", "SPA", "Tổng"
    );

    private final JTable table = UiKit.bang(model);

    private BaoCaoBusiness.BaoCao current;

    private final JLabel summary = UiKit.h2("Chưa có số liệu");

    public BaoCaoPanel() {
        setLayout(new BorderLayout());

        from.setDate(LocalDate.now().minusDays(6));
        to.setDate(LocalDate.now());

        // Khu vực bộ lọc báo cáo
        JPanel content = UiKit.card(
            new BorderLayout(10, 12)
        );

        content.add(
            Screen.row(
                UiKit.bold("Từ ngày"),
                from,
                UiKit.bold("Đến ngày"),
                to,
                Screen.button("Xem báo cáo", this::load),
                Screen.buttonAlt("Xuất CSV", this::export)
            ),
            BorderLayout.NORTH
        );

        // Bảng dữ liệu báo cáo
        content.add(
            UiKit.khungCuon(table),
            BorderLayout.CENTER
        );

        // Tổng hợp doanh thu
        content.add(
            summary,
            BorderLayout.SOUTH
        );

        add(
            Screen.page(
                "Báo cáo doanh thu",
                "Admin · UC0010 / UC0011 / UC0012 / UC0016",
                content
            )
        );

        SwingUtilities.invokeLater(this::load);
    }

    // Tải dữ liệu báo cáo doanh thu
    private void load() {
        Screen.perform(this, () -> {

            LocalDate a = from.getDate();
            LocalDate b = to.getDate();

            UiKit.nen(
                this,
                () -> api.doanhThu(a, b),
                result -> {
                    current = result;

                    model.setRowCount(0);

                    for (BaoCaoBusiness.DongNgay d : result.cacNgay) {
                        model.addRow(new Object[]{
                            d.ngay,
                            d.soHoaDon,
                            util.Tien.dinhDang(d.sanPham),
                            util.Tien.dinhDang(d.spa),
                            util.Tien.dinhDang(d.tong())
                        });
                    }

                    summary.setText(
                        "Tổng doanh thu: "
                        + util.Tien.dinhDang(result.tongDoanhThu())
                        + "    |    Hóa đơn: "
                        + result.tongHoaDon()
                    );
                }
            );
        });
    }

    // Xuất báo cáo ra file CSV
    private void export() {
        if (current == null) {
            UiKit.thongBao(this, "Hãy xem báo cáo trước.");
            return;
        }

        JFileChooser chooser = new JFileChooser();

        chooser.setSelectedFile(
            new java.io.File("piox-doanh-thu.csv")
        );

        if (chooser.showSaveDialog(this)
                == JFileChooser.APPROVE_OPTION) {

            UiKit.nen(
                this,
                () -> {
                    api.xuatCsv(
                        current,
                        chooser.getSelectedFile().toPath()
                    );

                    return true;
                },
                x -> UiKit.thongBao(
                    this,
                    "Xuất CSV thành công."
                )
            );
        }
    }
}
