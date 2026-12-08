package dao;

import entity.*;
import enums.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

public class TaiKhoanDAO extends BaseDAO {

    private final ChuCuaHangDAO chuDAO = new ChuCuaHangDAO();

    private static final String SELECT = "SELECT tk.maTK, tk.tenDangNhap, tk.matKhau, tk.trangThai, tk.vaiTro, tk.ngayTao, tk.maChu, "
            + Mapper.NV_COLS + " FROM TaiKhoan tk LEFT JOIN NhanVien nv ON nv.maNV = tk.maNV ";

    private TaiKhoan map(ResultSet rs) throws SQLException {
        TaiKhoan t = new TaiKhoan(rs.getString("maTK"));
        t.setTenDangNhap(rs.getString("tenDangNhap"));
        t.setMatKhau(rs.getString("matKhau"));
        t.setTrangThai(rs.getBoolean("trangThai"));
        t.setVaiTro(VaiTro.valueOf(rs.getString("vaiTro")));
        t.setNgayTao(ngay(rs, "ngayTao"));
        t.setNhanVien(Mapper.nhanVien(rs));
        String maChu = rs.getString("maChu");
        if (maChu != null) t.setChuCuaHang(chuDAO.timTheoMa(maChu));
        return t;
    }

    public TaiKhoan timTheoMa(String maTK) {
        return mot(SELECT + "WHERE tk.maTK = ?", this::map, maTK);
    }

    public List<TaiKhoan> timTatCa() {
        return truyVan(SELECT + "ORDER BY tk.maTK", this::map);
    }

    public TaiKhoan timTheoTenDangNhap(String tenDangNhap) {
        return mot(SELECT + "WHERE tk.tenDangNhap = ?", this::map, tenDangNhap);
    }

    /** Tìm theo tên đăng nhập hoặc email (dùng cho đăng nhập / quên mật khẩu). */
    public TaiKhoan timTheoTenHoacEmail(String giaTri) {
        return mot(SELECT + "LEFT JOIN ChuCuaHang ch ON ch.maChu = tk.maChu WHERE tk.tenDangNhap = ? OR nv.email = ? OR ch.email = ?",
                this::map, giaTri, giaTri, giaTri);
    }

    public boolean tonTaiTenDangNhap(String tenDangNhap) {
        return dem("SELECT COUNT(*) FROM TaiKhoan WHERE tenDangNhap = ?", tenDangNhap) > 0;
    }

    public long demDangHoatDong() {
        return dem("SELECT COUNT(*) FROM TaiKhoan WHERE trangThai = 1");
    }

    public String sinhMaMoi() {
        return sinhMa("TaiKhoan", "maTK", "TK", 3);
    }

    public static String tienToMaDangNhap(VaiTro vaiTro) {
        if (vaiTro == VaiTro.SPA) return "CS";
        if (vaiTro == VaiTro.BAN_HANG) return "CH";
        throw new IllegalArgumentException("Vai trò phải là Nhân viên cửa hàng hoặc Nhân viên chăm sóc");
    }

    /** Tự sinh mã đăng nhập theo chức vụ: 2 chữ cái đầu + 3 chữ số tăng dần (VD: CS001, CH001). */
    public String sinhMaDangNhap(VaiTro vaiTro) {
        String prefix = tienToMaDangNhap(vaiTro);
        List<String> ds = truyVan(
                "SELECT tenDangNhap FROM TaiKhoan WHERE tenDangNhap LIKE ?",
                rs -> rs.getString(1),
                prefix + "%"
        );
        int max = 0;
        for (String ma : ds) {
            if (ma == null) continue;
            String upper = ma.trim().toUpperCase(Locale.ROOT);
            if (upper.startsWith(prefix) && upper.length() > prefix.length()) {
                String phanSo = upper.substring(prefix.length());
                if (phanSo.matches("\\d+")) {
                    try {
                        int so = Integer.parseInt(phanSo);
                        if (so > max) max = so;
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }
        int next = max + 1;
        String candidate = prefix + String.format("%03d", next);
        while (tonTaiTenDangNhap(candidate)) {
            next++;
            candidate = prefix + String.format("%03d", next);
        }
        return candidate;
    }

    public void them(TaiKhoan t) {
        NhanVien nv = t.getNhanVien();
        ChuCuaHang chu = t.getChuCuaHang();
        capNhat("INSERT INTO TaiKhoan (maTK, tenDangNhap, matKhau, trangThai, vaiTro, ngayTao, maNV, maChu) VALUES (?,?,?,?,?,?,?,?)",
                t.getMaTK(), t.getTenDangNhap(), t.getMatKhau(), t.isTrangThai(), t.getVaiTro(), t.getNgayTao(),
                nv == null ? null : nv.getMaNV(), chu == null ? null : chu.getMaChu());
    }

    public void themCungNhanVien(NhanVien nv, TaiKhoan t) {
        try (java.sql.Connection c = db.ConnectDB.getConnection()) {
            c.setAutoCommit(false);
            try {
                new NhanVienDAO().them(c, nv);
                capNhat(c, "INSERT INTO TaiKhoan (maTK, tenDangNhap, matKhau, trangThai, vaiTro, ngayTao, maNV, maChu) VALUES (?,?,?,?,?,?,?,NULL)",
                        t.getMaTK(), t.getTenDangNhap(), t.getMatKhau(), t.isTrangThai(), t.getVaiTro(), t.getNgayTao(), nv.getMaNV());
                c.commit();
            } catch (java.sql.SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (java.sql.SQLException e) {
            throw new DataAccessException("Lỗi tạo tài khoản: " + e.getMessage(), e);
        }
    }

    public void doiMatKhau(String maTK, String matKhauDaBam) {
        capNhat("UPDATE TaiKhoan SET matKhau = ? WHERE maTK = ?", matKhauDaBam, maTK);
    }

    public void capNhatTrangThai(String maTK, boolean trangThai) {
        capNhat("UPDATE TaiKhoan SET trangThai = ? WHERE maTK = ?", trangThai, maTK);
    }
}
