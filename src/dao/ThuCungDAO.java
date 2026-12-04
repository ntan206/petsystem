package dao;

import entity.*;
import java.util.List;

public class ThuCungDAO extends BaseDAO {

    private static final String SELECT = "SELECT " + Mapper.TC_COLS + ", " + Mapper.KH_COLS
            + " FROM ThuCung tc JOIN KhachHang kh ON kh.maKH = tc.maKH ";

    private static ThuCung map(java.sql.ResultSet rs) throws java.sql.SQLException {
        return Mapper.thuCung(rs, Mapper.khachHang(rs));
    }

    public ThuCung timTheoMa(String maTC) {
        return mot(SELECT + "WHERE tc.maTC = ?", ThuCungDAO::map, maTC);
    }

    public List<ThuCung> timTheoKhachHang(String maKH) {
        return truyVan(SELECT + "WHERE tc.maKH = ? ORDER BY tc.ten", ThuCungDAO::map, maKH);
    }

    public List<ThuCung> tim(String tuKhoa) {
        String k = "%" + (tuKhoa == null ? "" : tuKhoa.trim()) + "%";
        return truyVan(SELECT + "WHERE tc.ten LIKE ? OR tc.maTC LIKE ? OR kh.hoTen LIKE ? ORDER BY tc.ten",
                ThuCungDAO::map, k, k, k);
    }

    public String sinhMaMoi() {
        return sinhMa("ThuCung", "maTC", "TC", 4);
    }

    public void them(ThuCung t) {
        capNhat("INSERT INTO ThuCung (maTC, maKH, ten, loai, giong, tuoi, gioiTinh, canNang, tinhTrang, luuYDacBiet, trangThai) VALUES (?,?,?,?,?,?,?,?,?,?,?)",
                t.getMaTC(), t.getKhachHang().getMaKH(), t.getTen(), t.getLoai(), t.getGiong(), t.getTuoi(), t.getGioiTinh(),
                t.getCanNang(), t.getTinhTrang(), t.getLuuYDacBiet(), t.getTrangThai() == null ? "HOAT_DONG" : t.getTrangThai());
    }

    public void capNhat(ThuCung t) {
        capNhat("UPDATE ThuCung SET ten=?, loai=?, giong=?, tuoi=?, gioiTinh=?, canNang=?, tinhTrang=?, luuYDacBiet=? WHERE maTC=?",
                t.getTen(), t.getLoai(), t.getGiong(), t.getTuoi(), t.getGioiTinh(), t.getCanNang(), t.getTinhTrang(),
                t.getLuuYDacBiet(), t.getMaTC());
    }
}
