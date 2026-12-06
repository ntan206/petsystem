package dao;

import entity.*;
import java.util.List;

public class DanhMucDAO extends BaseDAO {

    private static final String SELECT = "SELECT " + Mapper.DM_COLS + ", dm.maChu FROM DanhMuc dm ";

    private static DanhMuc map(java.sql.ResultSet rs) throws java.sql.SQLException {
        DanhMuc d = Mapper.danhMuc(rs);
        ChuCuaHang chu = new ChuCuaHang();
        chu.setMaChu(rs.getString("maChu"));
        d.setChuCuaHang(chu);
        return d;
    }

    public List<DanhMuc> timTheoLoai(String loai) {
        return truyVan(SELECT + "WHERE dm.loai = ? ORDER BY dm.tenDM", DanhMucDAO::map, loai);
    }

    public DanhMuc timTheoMa(String maDM) {
        return mot(SELECT + "WHERE dm.maDM = ?", DanhMucDAO::map, maDM);
    }
}
