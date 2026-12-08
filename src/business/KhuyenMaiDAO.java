
package dao;

import db.ConnectDB;
import entity.KhuyenMai;
import entity.NhanVienBanHang;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class KhuyenMaiDAO extends BaseDAO {

    private static KhuyenMai map(ResultSet rs) throws SQLException {
        KhuyenMai km = new KhuyenMai(rs.getString("maKM"));

        String maNV = rs.getString("maNV");
        if (maNV != null) {
            km.setNhanVienTao(new NhanVienBanHang(maNV));
        }
        km.setTenKM(rs.getString("tenKM"));
        double giaTri = rs.getDouble("giaTri");
        km.setLoai(rs.getString("loai"));
        km.setGiaTri(giaTri);
        km.setDieuKien(rs.getString("dieuKien"));
        km.setNgayBatDau(ngay(rs, "ngayBatDau"));
        km.setNgayKetThuc(ngay(rs, "ngayKetThuc"));
        km.setTrangThai(rs.getString("trangThai"));

        return km;
    }

    public KhuyenMai timTheoMa(String maKM) {
        return mot(
                "SELECT * FROM KhuyenMai WHERE maKM = ?",
                KhuyenMaiDAO::map,
                maKM
        );
    }

    public List<KhuyenMai> timTatCa() {
        return truyVan(
                "SELECT * FROM KhuyenMai ORDER BY maKM",
                KhuyenMaiDAO::map
        );
    }

    public int datTrangThai(String maKM, String trangThai) {
        return capNhat(
                "UPDATE KhuyenMai SET trangThai = ? WHERE maKM = ?",
                trangThai,
                maKM
        );
    }

    public String sinhMaMoi() {
        return sinhMa("KhuyenMai", "maKM", "KM", 3);
    }

    public void them(KhuyenMai km, String maNV) {
        String sql = "INSERT INTO KhuyenMai (maKM, maNV, tenKM, loai, giaTri, dieuKien, ngayBatDau, ngayKetThuc, trangThai) "
                + "VALUES (?,?,?,?,?,?,?,?,?)";
        try {
            capNhat(sql,
                    km.getMaKM(), maNV, km.getTenKM(), km.getLoai(), km.getGiaTri(),
                    km.getDieuKien(), km.getNgayBatDau(), km.getNgayKetThuc(), km.getTrangThai());
        } catch (DataAccessException ex) {
            if (laLoiRangBuocPhanTram(ex) && noiLongRangBuocPhanTram()) {
                capNhat(sql,
                        km.getMaKM(), maNV, km.getTenKM(), km.getLoai(), km.getGiaTri(),
                        km.getDieuKien(), km.getNgayBatDau(), km.getNgayKetThuc(), km.getTrangThai());
            } else {
                throw ex;
            }
        }
    }

    public int capNhat(KhuyenMai km) {
        String sql = "UPDATE KhuyenMai SET tenKM = ?, loai = ?, giaTri = ?, dieuKien = ?, "
                + "ngayBatDau = ?, ngayKetThuc = ? WHERE maKM = ?";
        try {
            return capNhat(sql,
                    km.getTenKM(), km.getLoai(), km.getGiaTri(), km.getDieuKien(),
                    km.getNgayBatDau(), km.getNgayKetThuc(), km.getMaKM());
        } catch (DataAccessException ex) {
            if (laLoiRangBuocPhanTram(ex) && noiLongRangBuocPhanTram()) {
                return capNhat(sql,
                        km.getTenKM(), km.getLoai(), km.getGiaTri(), km.getDieuKien(),
                        km.getNgayBatDau(), km.getNgayKetThuc(), km.getMaKM());
            }
            throw ex;
        }
    }

    private static boolean laLoiRangBuocPhanTram(Throwable ex) {
        String msg = ex.getMessage();
        if (msg == null) return false;
        String upper = msg.toUpperCase();
        return upper.contains("CK_KHUYENMAI_LOAI")
                || upper.contains("CK_KHUYENMAI_GIATRI")
                || (upper.contains("CHECK") && (upper.contains("LOAI") || upper.contains("GIATRI")));
    }

    /** Tự động gỡ CHECK constraint cứng (25/50/75...) nếu DB còn ràng buộc cũ, thay bằng (0 < giaTri <= 100). */
    private static boolean noiLongRangBuocPhanTram() {
        if (ConnectDB.isOffline()) return false;
        try (Connection c = ConnectDB.getConnection(); Statement st = c.createStatement()) {
            if (ConnectDB.isSqlServer()) {
                tryExec(st, "IF EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = 'CK_KhuyenMai_loai') ALTER TABLE dbo.KhuyenMai DROP CONSTRAINT CK_KhuyenMai_loai");
                tryExec(st, "IF EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = 'CK_KhuyenMai_giaTri') ALTER TABLE dbo.KhuyenMai DROP CONSTRAINT CK_KhuyenMai_giaTri");
                tryExec(st, "ALTER TABLE dbo.KhuyenMai ADD CONSTRAINT CK_KhuyenMai_giaTri CHECK (giaTri > 0 AND giaTri <= 100)");
            } else {
                tryExec(st, "ALTER TABLE KhuyenMai DROP CONSTRAINT CK_KhuyenMai_loai");
                tryExec(st, "ALTER TABLE KhuyenMai DROP CONSTRAINT CK_KhuyenMai_giaTri");
                tryExec(st, "ALTER TABLE KhuyenMai ADD CONSTRAINT CK_KhuyenMai_giaTri CHECK (giaTri > 0 AND giaTri <= 100)");
            }
            return true;
        } catch (SQLException ignored) {
            return false;
        }
    }

    private static void tryExec(Statement st, String sql) {
        try {
            st.execute(sql);
        } catch (SQLException ignored) {
        }
    }

    public KhuyenMai timTheoMaHoacTen(String giaTri) {
        String sql = ConnectDB.isSqlServer()
                ? "SELECT TOP 1 * FROM KhuyenMai WHERE maKM = ? OR tenKM LIKE ? ORDER BY giaTri DESC"
                : "SELECT * FROM KhuyenMai WHERE maKM = ? OR tenKM LIKE ? ORDER BY giaTri DESC LIMIT 1";
        return mot(
                sql,
                KhuyenMaiDAO::map,
                giaTri,
                "%" + giaTri + "%"
        );
    }

    public List<KhuyenMai> timConHieuLuc() {
        String todayExpr = ConnectDB.isSqlServer() ? "CAST(GETDATE() AS DATE)" : "CURRENT_DATE()";
        return truyVan(
                "SELECT * FROM KhuyenMai " +
                "WHERE trangThai = 'HOAT_DONG' " +
                "AND " + todayExpr + " BETWEEN ngayBatDau AND ngayKetThuc " +
                "ORDER BY giaTri",
                KhuyenMaiDAO::map
        );
    }
}
