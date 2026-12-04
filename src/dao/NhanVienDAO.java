package dao;

import entity.*;
import java.util.List;

public class NhanVienDAO extends BaseDAO {

    private static final String SELECT = "SELECT " + Mapper.NV_COLS + " FROM NhanVien nv ";

    public NhanVien timTheoMa(String maNV) {
        return mot(SELECT + "WHERE nv.maNV = ?", Mapper::nhanVien, maNV);
    }

    public List<NhanVien> timTatCa() {
        return truyVan(SELECT + "ORDER BY nv.maNV", Mapper::nhanVien);
    }

    /** loai = "SPA" hoặc "BAN_HANG". */
    public List<NhanVien> timTheoLoai(String loai, boolean chiDangLamViec) {
        String sql = SELECT + "WHERE nv.loaiNV = ?" + (chiDangLamViec ? " AND nv.trangThai = 1" : "") + " ORDER BY nv.hoTen";
        return truyVan(sql, Mapper::nhanVien, loai);
    }

    public boolean tonTaiEmail(String email) {
        return dem("SELECT COUNT(*) FROM NhanVien WHERE email = ?", email) > 0;
    }

    public String sinhMaMoi() {
        return sinhMa("NhanVien", "maNV", "NV", 3);
    }

    public void them(NhanVien nv) {
        try (java.sql.Connection c = db.ConnectDB.getConnection()) {
            them(c, nv);
        } catch (java.sql.SQLException e) {
            throw new DataAccessException("Lỗi thêm nhân viên: " + e.getMessage(), e);
        }
    }

    /** Thêm trong transaction của người gọi. */
    void them(java.sql.Connection c, NhanVien nv) throws java.sql.SQLException {
        capNhat(c, "INSERT INTO NhanVien (maNV, maChu, loaiNV, hoTen, gioiTinh, ngaySinh, ngayVaoLam, soDienThoai, email, trangThai, caLamViec, chuyenMon) "
                        + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?)",
                nv.getMaNV(), maChu(nv.getChuCuaHang()), nv.getLoaiNhanVien(), nv.getHoTen(), nv.getGioiTinh(),
                nv.getNgaySinh(), nv.getNgayVaoLam(), nv.getSoDienThoai(), nv.getEmail(), nv.isTrangThai(),
                nv.getCaLamViec(), nv instanceof NhanVienSpa s ? s.getChuyenMon() : null);
    }

    private static String maChu(ChuCuaHang c) {
        return c == null ? null : c.getMaChu();
    }
}
