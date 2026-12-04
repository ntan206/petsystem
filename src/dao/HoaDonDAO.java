package dao;

import entity.*;
import enums.*;
import util.BusinessException;
import db.*;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.*;


public class HoaDonDAO extends BaseDAO {

    private static final String SELECT_HD = "SELECT h.maHD, h.ngayLap, h.maKM, h.phuongThucTT, h.tienKhachDua, h.trangThai, h.lyDoHuy, "
            + Mapper.NV_COLS + ", " + Mapper.KH_COLS
            + " FROM HoaDon h JOIN NhanVien nv ON nv.maNV = h.maNV LEFT JOIN KhachHang kh ON kh.maKH = h.maKH ";

    private static final String SELECT_CT = "SELECT ct.maHD, ct.soDong, ct.soLuong, ct.donGia, " + Mapper.SP_COLS + ", "
            + Mapper.SD_COLS + ", " + Mapper.TC_COLS + ", " + Mapper.DV_COLS
            + " FROM ChiTietHoaDon ct LEFT JOIN SanPhamPhuKien sp ON sp.maSP = ct.maSP "
            + "LEFT JOIN ThuCungDichVu sd ON sd.maSuDungDV = ct.maSuDungDV "
            + "LEFT JOIN ThuCung tc ON tc.maTC = sd.maTC LEFT JOIN DichVu dv ON dv.maDV = sd.maDV ";

    private final KhuyenMaiDAO khuyenMaiDAO = new KhuyenMaiDAO();
    private final SanPhamDAO sanPhamDAO = new SanPhamDAO();

    // ------------------------------------------------------------ đọc

    public HoaDon timTheoMa(String maHD) {
        List<HoaDon> ds = timVoiDieuKien("h.maHD = ?", "h.ngayLap", maHD);
        return ds.isEmpty() ? null : ds.get(0);
    }

    public List<HoaDon> timChoThanhToan() {
        return timVoiDieuKien("h.trangThai = 'CHO_THANH_TOAN'", "h.ngayLap DESC");
    }

    public List<HoaDon> timDaThanhToan(LocalDateTime tu, LocalDateTime den) {
        return timVoiDieuKien("h.trangThai = 'DA_THANH_TOAN' AND h.ngayLap >= ? AND h.ngayLap < ?", "h.ngayLap", tu, den);
    }

    public List<HoaDon> timTheoTuKhoa(String tuKhoa) {
        String k = "%" + (tuKhoa == null ? "" : tuKhoa.trim()) + "%";
        return timVoiDieuKien("h.maHD LIKE ? OR kh.hoTen LIKE ?", "h.ngayLap DESC", k, k);
    }

    private List<HoaDon> timVoiDieuKien(String where, String orderBy, Object... p) {
        try (Connection c = ConnectDB.getConnection()) {
            Map<String, HoaDon> map = new LinkedHashMap<>();
            Map<String, String> maKM = new HashMap<>();
            for (HoaDon h : truyVan(c, SELECT_HD + "WHERE " + where + " ORDER BY " + orderBy, rs -> {
                HoaDon hd = new HoaDon(rs.getString("maHD"));
                hd.setNgayLap(gio(rs, "ngayLap"));
                NhanVien nv = Mapper.nhanVien(rs);
                hd.setNhanVien(nv instanceof NhanVienBanHang b ? b : null);
                hd.setKhachHang(Mapper.khachHang(rs));
                String pt = rs.getString("phuongThucTT");
                hd.setPhuongThucTT(pt == null ? null : PhuongThucThanhToan.valueOf(pt));
                double tien = rs.getDouble("tienKhachDua");
                hd.setTienKhachDua(rs.wasNull() ? null : tien);
                hd.setTrangThai(TrangThaiHoaDon.valueOf(rs.getString("trangThai")));
                hd.setLyDoHuy(rs.getString("lyDoHuy"));
                String km = rs.getString("maKM");
                if (km != null) maKM.put(hd.getMaHD(), km);
                return hd;
            }, p)) {
                map.put(h.getMaHD(), h);
            }
            if (map.isEmpty()) return new ArrayList<>();

            Map<String, KhuyenMai> cacheKM = new HashMap<>();
            for (Map.Entry<String, String> e : maKM.entrySet()) {
                KhuyenMai km = cacheKM.computeIfAbsent(e.getValue(), khuyenMaiDAO::timTheoMa);
                map.get(e.getKey()).setKhuyenMai(km);
            }

            String sqlCT = SELECT_CT + "WHERE ct.maHD IN (SELECT h.maHD FROM HoaDon h LEFT JOIN KhachHang kh ON kh.maKH = h.maKH WHERE "
                    + where + ") ORDER BY ct.maHD, ct.soDong";
            for (Object[] row : truyVan(c, sqlCT, rs -> {
                ChiTietHoaDon ct = new ChiTietHoaDon();
                ct.setSoLuong(rs.getInt("soLuong"));
                ct.setDonGia(rs.getDouble("donGia"));
                if (rs.getString("sp_maSP") != null) {
                    ct.setSanPham(Mapper.sanPham(rs, null));
                } else {
                    ThuCung tc = Mapper.thuCung(rs, null);
                    ct.setSuDungDichVu(Mapper.suDungDichVu(rs, tc, Mapper.dichVu(rs, null), null));
                }
                return new Object[]{rs.getString("maHD"), ct};
            }, p)) {
                map.get((String) row[0]).themChiTiet((ChiTietHoaDon) row[1]);
            }
            return new ArrayList<>(map.values());
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đọc hóa đơn: " + e.getMessage(), e);
        }
    }


    public String sinhMaMoi() {
        return sinhMa("HoaDon", "maHD", "HD", 4);
    }

    /** Lưu hóa đơn nháp (CHO_THANH_TOAN): thêm mới hoặc thay toàn bộ chi tiết nếu đã tồn tại. */
    public void luu(HoaDon hd) {
        try (Connection c = ConnectDB.getConnection()) {
            c.setAutoCommit(false);
            try {
                luu(c, hd);
                c.commit();
            } catch (RuntimeException | SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi lưu hóa đơn: " + e.getMessage(), e);
        }
    }

    private void luu(Connection c, HoaDon hd) throws SQLException {
        boolean daCo = !truyVan(c, "SELECT 1 FROM HoaDon WHERE maHD = ?", rs -> 1, hd.getMaHD()).isEmpty();
        String maKH = hd.getKhachHang() == null ? null : hd.getKhachHang().getMaKH();
        String maKM = hd.getKhuyenMai() == null ? null : hd.getKhuyenMai().getMaKM();
        if (daCo) {
            capNhat(c, "UPDATE HoaDon SET maKH=?, maKM=?, phuongThucTT=?, tienKhachDua=?, trangThai=?, lyDoHuy=? WHERE maHD=?",
                    maKH, maKM, hd.getPhuongThucTT(), hd.getTienKhachDua(), hd.getTrangThai(), hd.getLyDoHuy(), hd.getMaHD());
            capNhat(c, "DELETE FROM ChiTietHoaDon WHERE maHD = ?", hd.getMaHD());
        } else {
            capNhat(c, "INSERT INTO HoaDon (maHD, ngayLap, maNV, maKH, maKM, phuongThucTT, tienKhachDua, trangThai, lyDoHuy) VALUES (?,?,?,?,?,?,?,?,?)",
                    hd.getMaHD(), hd.getNgayLap(), hd.getNhanVien().getMaNV(), maKH, maKM, hd.getPhuongThucTT(),
                    hd.getTienKhachDua(), hd.getTrangThai(), hd.getLyDoHuy());
        }
        for (ChiTietHoaDon ct : hd.getChiTiet()) {
            capNhat(c, "INSERT INTO ChiTietHoaDon (maHD, soDong, maSP, maSuDungDV, soLuong, donGia) VALUES (?,?,?,?,?,?)",
                    hd.getMaHD(), ct.getSoDong(),
                    ct.getSanPham() == null ? null : ct.getSanPham().getMaSP(),
                    ct.getSuDungDichVu() == null ? null : ct.getSuDungDichVu().getMaSuDungDV(),
                    ct.getSoLuong(), ct.getDonGia());
        }
    }

    /**
     * Chốt thanh toán trong một transaction: lưu hóa đơn đã thanh toán, trừ tồn kho từng sản phẩm,
     * chuyển các lần sử dụng dịch vụ sang DA_THANH_TOAN. Lỗi bất kỳ -> rollback toàn bộ.
     */
    public void thanhToan(HoaDon hd) {
        try (Connection c = ConnectDB.getConnection()) {
            c.setAutoCommit(false);
            try {
                List<String> cu = truyVan(c, "SELECT trangThai FROM HoaDon WHERE maHD = ? FOR UPDATE", rs -> rs.getString(1), hd.getMaHD());
                if (!cu.isEmpty() && !"CHO_THANH_TOAN".equals(cu.get(0))) {
                    throw new BusinessException("Hóa đơn " + hd.getMaHD() + " đã được xử lý trước đó");
                }
                luu(c, hd);
                for (ChiTietHoaDon ct : hd.getChiTiet()) {
                    if (ct.getSanPham() != null && !sanPhamDAO.giamTon(c, ct.getSanPham().getMaSP(), ct.getSoLuong())) {
                        throw new BusinessException("Sản phẩm \"" + ct.getSanPham().getTenSP() + "\" không đủ tồn kho");
                    }
                    if (ct.getSuDungDichVu() != null) {
                        capNhat(c, "UPDATE ThuCungDichVu SET trangThai = ? WHERE maSuDungDV = ?",
                                TrangThaiPhieuDichVu.DA_THANH_TOAN, ct.getSuDungDichVu().getMaSuDungDV());
                    }
                }
                c.commit();
            } catch (RuntimeException | SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi thanh toán: " + e.getMessage(), e);
        }
    }

    public void huy(String maHD, String lyDo) {
        capNhat("UPDATE HoaDon SET trangThai = 'DA_HUY', lyDoHuy = ? WHERE maHD = ? AND trangThai = 'CHO_THANH_TOAN'", lyDo, maHD);
    }
}
