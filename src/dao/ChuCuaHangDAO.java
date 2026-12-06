package dao;

import entity.ChuCuaHang;
import java.util.List;

public class ChuCuaHangDAO extends BaseDAO {

    private static ChuCuaHang map(java.sql.ResultSet rs) throws java.sql.SQLException {
        ChuCuaHang c = new ChuCuaHang();
        c.setMaChu(rs.getString("maChu"));
        c.setHoTen(rs.getString("hoTen"));
        c.setSoDienThoai(rs.getString("soDienThoai"));
        c.setEmail(rs.getString("email"));
        c.setDiaChi(rs.getString("diaChi"));
        c.setThongTinCuaHang(rs.getString("thongTinCuaHang"));
        return c;
    }

    public ChuCuaHang timTheoMa(String maChu) {
        return mot("SELECT * FROM ChuCuaHang WHERE maChu = ?", ChuCuaHangDAO::map, maChu);
    }

    /** Cửa hàng chỉ có một chủ - lấy chủ đầu tiên. */
    public ChuCuaHang layChu() {
        List<ChuCuaHang> ds = truyVan("SELECT * FROM ChuCuaHang ORDER BY maChu LIMIT 1", ChuCuaHangDAO::map);
        return ds.isEmpty() ? null : ds.get(0);
    }
}
