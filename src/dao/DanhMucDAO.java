package dao;

import entity.*;
import java.util.List;

public class DanhMucDAO extends BaseDAO {

    private static final String SELECT = "SELECT " + Mapper.DM_COLS + ", dm.maChu FROM DanhMuc dm ";

    private static DanhMuc map(java.sql.ResultSet rs) throws java.sql.SQLException {
        DanhMuc danhMuc = Mapper.danhMuc(rs);
        ChuCuaHang chuCuaHang = new ChuCuaHang();
        chuCuaHang.setMaChu(rs.getString("maChu"));
        danhMuc.setChuCuaHang(chuCuaHang);
        return danhMuc;
    }

    public List<DanhMuc> timTheoLoai(String loai) {
        return truyVan(SELECT + "WHERE dm.loai = ? ORDER BY dm.tenDM", DanhMucDAO::map, loai);
    }

    public DanhMuc timTheoMa(String maDM) {
        return mot(SELECT + "WHERE dm.maDM = ?", DanhMucDAO::map, maDM);
    }
}
