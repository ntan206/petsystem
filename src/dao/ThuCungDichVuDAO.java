package dao;

import entity.*;
import enums.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ThuCungDichVuDAO extends BaseDAO {

    private static final String SELECT = "SELECT " + Mapper.SD_COLS + ", " + Mapper.TC_COLS + ", " + Mapper.KH_COLS + ", "
            + Mapper.DV_COLS + ", " + Mapper.NV_COLS
            + " FROM ThuCungDichVu sd JOIN ThuCung tc ON tc.maTC = sd.maTC JOIN KhachHang kh ON kh.maKH = tc.maKH "
            + "JOIN DichVu dv ON dv.maDV = sd.maDV LEFT JOIN NhanVien nv ON nv.maNV = sd.maNVSP ";

    static ThuCungDichVu map(ResultSet rs) throws SQLException {
        NhanVien nv = Mapper.nhanVien(rs);
        return Mapper.suDungDichVu(rs, Mapper.thuCung(rs, Mapper.khachHang(rs)), Mapper.dichVu(rs, null),
                nv instanceof NhanVienSpa spa ? spa : null);
    }

    public ThuCungDichVu timTheoMa(String ma) {
        return mot(SELECT + "WHERE sd.maSuDungDV = ?", ThuCungDichVuDAO::map, ma);
    }

    public List<ThuCungDichVu> tim(String tuKhoa, List<TrangThaiPhieuDichVu> trangThais) {
        StringBuilder sql = new StringBuilder(SELECT).append("WHERE 1=1 ");
        List<Object> p = new ArrayList<>();
        if (tuKhoa != null && !tuKhoa.isBlank()) {
            sql.append("AND (tc.ten LIKE ? OR kh.hoTen LIKE ? OR sd.maSuDungDV LIKE ? OR tc.maTC LIKE ?) ");
            String k = "%" + tuKhoa.trim() + "%";
            for (int i = 0; i < 4; i++) p.add(k);
        }
        if (trangThais != null && !trangThais.isEmpty()) {
            sql.append("AND sd.trangThai IN (");
            for (int i = 0; i < trangThais.size(); i++) {
                sql.append(i == 0 ? "?" : ",?");
                p.add(trangThais.get(i));
            }
            sql.append(") ");
        }
        sql.append("ORDER BY sd.ngayThucHien DESC");
        return truyVan(sql.toString(), ThuCungDichVuDAO::map, p.toArray());
    }

    /** Dịch vụ đã hoàn tất của khách hàng mà chưa nằm trong hóa đơn nào còn hiệu lực. */
    public List<ThuCungDichVu> timChuaLapHoaDon(String maKH) {
        return truyVan(SELECT + "WHERE kh.maKH = ? AND sd.trangThai = 'HOAN_TAT' AND NOT EXISTS ("
                + "SELECT 1 FROM ChiTietHoaDon ct JOIN HoaDon h ON h.maHD = ct.maHD "
                + "WHERE ct.maSuDungDV = sd.maSuDungDV AND h.trangThai <> 'DA_HUY') ORDER BY sd.ngayThucHien",
                ThuCungDichVuDAO::map, maKH);
    }

    public String sinhMaMoi() {
        return sinhMa("ThuCungDichVu", "maSuDungDV", "SD", 4);
    }

    public void them(ThuCungDichVu s) {
        capNhat("INSERT INTO ThuCungDichVu (maSuDungDV, maTC, maDV, maNVSP, ngayThucHien, trangThai, ghiChu) VALUES (?,?,?,?,?,?,?)",
                s.getMaSuDungDV(), s.getThuCung().getMaTC(), s.getDichVu().getMaDV(),
                s.getNhanVienSpa() == null ? null : s.getNhanVienSpa().getMaNV(),
                s.getNgayThucHien(), s.getTrangThai(), s.getGhiChu());
    }

    public void capNhatTrangThai(String ma, TrangThaiPhieuDichVu tt, String ghiChu) {
        if (ghiChu == null) {
            capNhat("UPDATE ThuCungDichVu SET trangThai = ? WHERE maSuDungDV = ?", tt, ma);
        } else {
            capNhat("UPDATE ThuCungDichVu SET trangThai = ?, ghiChu = ? WHERE maSuDungDV = ?", tt, ghiChu, ma);
        }
    }

    public long dem(TrangThaiPhieuDichVu tt) {
        return dem("SELECT COUNT(*) FROM ThuCungDichVu WHERE trangThai = ?", tt);
    }
}
