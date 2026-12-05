package dao;

import entity.*;
import enums.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class KhuyenMaiDAO extends BaseDAO {

    private static KhuyenMai map(ResultSet rs) throws SQLException {
        KhuyenMai k = new KhuyenMai(rs.getString("maKM"));
        k.setTenKM(rs.getString("tenKM"));
        k.setLoai(LoaiKhuyenMai.valueOf(rs.getString("loai")));
        k.setGiaTri(rs.getDouble("giaTri"));
        k.setDieuKien(rs.getString("dieuKien"));
        k.setNgayBatDau(ngay(rs, "ngayBatDau"));
        k.setNgayKetThuc(ngay(rs, "ngayKetThuc"));
        k.setTrangThai(rs.getString("trangThai"));
        return k;
    }

    public KhuyenMai timTheoMa(String maKM) {
        return mot("SELECT * FROM KhuyenMai WHERE maKM = ?", KhuyenMaiDAO::map, maKM);
    }

    /** Tìm theo mã hoặc tên (không phân biệt hoa thường) - dùng cho ô nhập mã giảm giá. */
    public KhuyenMai timTheoMaHoacTen(String giaTri) {
        return mot("SELECT * FROM KhuyenMai WHERE maKM = ? OR tenKM LIKE ? LIMIT 1", KhuyenMaiDAO::map, giaTri, giaTri + "%");
    }

    public List<KhuyenMai> timConHieuLuc() {
        return truyVan("SELECT * FROM KhuyenMai WHERE trangThai = 'HOAT_DONG' AND CURRENT_DATE() BETWEEN ngayBatDau AND ngayKetThuc ORDER BY giaTri",
                KhuyenMaiDAO::map);
    }
}
