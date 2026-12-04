package dao;

import entity.*;
import enums.*;
import java.util.ArrayList;
import java.util.List;

public class DichVuDAO extends BaseDAO {

    private static final String SELECT = "SELECT " + Mapper.DV_COLS + ", " + Mapper.DM_COLS
            + " FROM DichVu dv JOIN DanhMuc dm ON dm.maDM = dv.maDM ";

    private static DichVu map(java.sql.ResultSet rs) throws java.sql.SQLException {
        return Mapper.dichVu(rs, Mapper.danhMuc(rs));
    }

    public DichVu timTheoMa(String maDV) {
        return mot(SELECT + "WHERE dv.maDV = ?", DichVuDAO::map, maDV);
    }

    public List<DichVu> tim(String tuKhoa, TrangThaiDichVu trangThai) {
        StringBuilder sql = new StringBuilder(SELECT).append("WHERE 1=1 ");
        List<Object> p = new ArrayList<>();
        if (tuKhoa != null && !tuKhoa.isBlank()) {
            sql.append("AND (dv.tenDV LIKE ? OR dv.maDV LIKE ?) ");
            String k = "%" + tuKhoa.trim() + "%";
            p.add(k);
            p.add(k);
        }
        if (trangThai != null) {
            sql.append("AND dv.trangThai = ? ");
            p.add(trangThai);
        }
        sql.append("ORDER BY dv.maDV");
        return truyVan(sql.toString(), DichVuDAO::map, p.toArray());
    }

    public String sinhMaMoi() {
        return sinhMa("DichVu", "maDV", "DV", 3);
    }

    public void them(DichVu d) {
        capNhat("INSERT INTO DichVu (maDV, maDM, tenDV, giaDV, thoiLuong, loaiThuCung, moTa, trangThai) VALUES (?,?,?,?,?,?,?,?)",
                d.getMaDV(), d.getDanhMuc().getMaDM(), d.getTenDV(), d.getGiaDV(), d.getThoiLuong(), d.getLoaiThuCung(),
                d.getMoTa(), d.getTrangThai());
    }

    public int capNhat(DichVu d) {
        return capNhat("UPDATE DichVu SET maDM=?, tenDV=?, giaDV=?, thoiLuong=?, loaiThuCung=?, moTa=?, trangThai=? WHERE maDV=?",
                d.getDanhMuc().getMaDM(), d.getTenDV(), d.getGiaDV(), d.getThoiLuong(), d.getLoaiThuCung(), d.getMoTa(),
                d.getTrangThai(), d.getMaDV());
    }

    public void datTrangThai(String maDV, TrangThaiDichVu tt) {
        capNhat("UPDATE DichVu SET trangThai = ? WHERE maDV = ?", tt, maDV);
    }

    /** Dịch vụ đã từng được thú cưng sử dụng (đã phát sinh giao dịch)? */
    public boolean daPhatSinhGiaoDich(String maDV) {
        return dem("SELECT COUNT(*) FROM ThuCungDichVu WHERE maDV = ?", maDV) > 0;
    }

    public void xoa(String maDV) {
        capNhat("DELETE FROM DichVu WHERE maDV = ?", maDV);
    }
}
