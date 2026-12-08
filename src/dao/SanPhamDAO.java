package dao;

import db.ConnectDB;
import entity.*;
import enums.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SanPhamDAO extends BaseDAO {

    private static final String SELECT = "SELECT " + Mapper.SP_COLS + ", " + Mapper.DM_COLS
            + " FROM SanPhamPhuKien sp JOIN DanhMuc dm ON dm.maDM = sp.maDM ";

    private static SanPhamPhuKien map(java.sql.ResultSet rs) throws SQLException {
        return Mapper.sanPham(rs, Mapper.danhMuc(rs));
    }

    public SanPhamPhuKien timTheoMa(String maSP) {
        return mot(SELECT + "WHERE sp.maSP = ?", SanPhamDAO::map, maSP);
    }

    /** Tìm theo tên/mã/mã vạch; trangThai và maDM có thể null (không lọc). */
    public List<SanPhamPhuKien> tim(String tuKhoa, TrangThaiSanPham trangThai, String maDM) {
        StringBuilder sql = new StringBuilder(SELECT).append("WHERE 1=1 ");
        List<Object> p = new ArrayList<>();
        if (tuKhoa != null && !tuKhoa.isBlank()) {
            sql.append("AND (sp.tenSP LIKE ? OR sp.maSP LIKE ? OR sp.maVach LIKE ?) ");
            String k = "%" + tuKhoa.trim() + "%";
            p.add(k);
            p.add(k);
            p.add(k);
        }
        if (trangThai != null) {
            sql.append("AND sp.trangThai = ? ");
            p.add(trangThai);
        }
        if (maDM != null) {
            sql.append("AND sp.maDM = ? ");
            p.add(maDM);
        }
        sql.append("ORDER BY sp.maSP");
        return truyVan(sql.toString(), SanPhamDAO::map, p.toArray());
    }
    /**
     * Tìm danh sách sản phẩm bán chạy nhất dựa trên tổng số lượng bán 
     * trong các hóa đơn đã thanh toán.
     * @param limit số lượng sản phẩm cần lấy (ví dụ: 5)
     */
    public List<SanPhamPhuKien> timSanPhamBanChay(int limit) {
        if (ConnectDB.isSqlServer()) {
            String sql = "SELECT " + Mapper.SP_COLS + ", " + Mapper.DM_COLS + " "
                    + "FROM ("
                    + "  SELECT TOP (?) ct.maSP, SUM(ct.soLuong) AS tongBan "
                    + "  FROM ChiTietHoaDon ct "
                    + "  JOIN HoaDon hd ON hd.maHD = ct.maHD "
                    + "  JOIN SanPhamPhuKien sp2 ON sp2.maSP = ct.maSP "
                    + "  WHERE hd.trangThai = 'DA_THANH_TOAN' AND sp2.trangThai = 'HOAT_DONG' "
                    + "  GROUP BY ct.maSP "
                    + "  ORDER BY SUM(ct.soLuong) DESC"
                    + ") topSp "
                    + "JOIN SanPhamPhuKien sp ON sp.maSP = topSp.maSP "
                    + "JOIN DanhMuc dm ON dm.maDM = sp.maDM "
                    + "ORDER BY topSp.tongBan DESC";
            return truyVan(sql, SanPhamDAO::map, limit);
        }

        String sql = "SELECT " + Mapper.SP_COLS + ", " + Mapper.DM_COLS + " "
                + "FROM SanPhamPhuKien sp "
                + "JOIN DanhMuc dm ON dm.maDM = sp.maDM "
                + "JOIN ChiTietHoaDon ct ON ct.maSP = sp.maSP "
                + "JOIN HoaDon hd ON hd.maHD = ct.maHD "
                + "WHERE hd.trangThai = 'DA_THANH_TOAN' AND sp.trangThai = 'HOAT_DONG' "
                + "GROUP BY sp.maSP "
                + "ORDER BY SUM(ct.soLuong) DESC "
                + "LIMIT ?";
                
        return truyVan(sql, SanPhamDAO::map, limit);
    }

    public String sinhMaMoi() {
        return sinhMa("SanPhamPhuKien", "maSP", "SP", 3);
    }

    public void them(SanPhamPhuKien s) {
        capNhat("INSERT INTO SanPhamPhuKien (maSP, maDM, tenSP, maVach, giaVon, giaBan, soLuongTon, nguongToiThieu, moTa, trangThai) VALUES (?,?,?,?,?,?,?,?,?,?)",
                s.getMaSP(), s.getDanhMuc().getMaDM(), s.getTenSP(), s.getMaVach(), s.getGiaVon(), s.getGiaBan(),
                s.getSoLuongTon(), s.getNguongToiThieu(), s.getMoTa(), s.getTrangThai());
    }

    public int capNhat(SanPhamPhuKien s) {
        return capNhat("UPDATE SanPhamPhuKien SET maDM=?, tenSP=?, maVach=?, giaVon=?, giaBan=?, soLuongTon=?, nguongToiThieu=?, moTa=?, trangThai=? WHERE maSP=?",
                s.getDanhMuc().getMaDM(), s.getTenSP(), s.getMaVach(), s.getGiaVon(), s.getGiaBan(), s.getSoLuongTon(),
                s.getNguongToiThieu(), s.getMoTa(), s.getTrangThai(), s.getMaSP());
    }

    public void datTrangThai(String maSP, TrangThaiSanPham tt) {
        capNhat("UPDATE SanPhamPhuKien SET trangThai = ? WHERE maSP = ?", tt, maSP);
    }

    public boolean tonTaiMaVach(String maVach, String boQuaMaSP) {
        return dem("SELECT COUNT(*) FROM SanPhamPhuKien WHERE maVach = ? AND maSP <> ?", maVach, boQuaMaSP == null ? "" : boQuaMaSP) > 0;
    }

    /** Trừ tồn kho trong cùng transaction; trả false nếu không đủ hàng. */
    boolean giamTon(Connection c, String maSP, int soLuong) throws SQLException {
        return capNhat(c, "UPDATE SanPhamPhuKien SET soLuongTon = soLuongTon - ? WHERE maSP = ? AND soLuongTon >= ?", soLuong, maSP, soLuong) > 0;
    }
}
