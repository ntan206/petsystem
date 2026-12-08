package dao;

import entity.*;
import java.util.List;

public class KhachHangDAO extends BaseDAO {

    private static final String SELECT = "SELECT " + Mapper.KH_COLS + " FROM KhachHang kh ";

    public KhachHang timTheoMa(String maKH) {
        return mot(SELECT + "WHERE kh.maKH = ?", Mapper::khachHang, maKH);
    }

    public KhachHang timTheoSdt(String sdt) {
        return mot(SELECT + "WHERE kh.soDienThoai = ?", Mapper::khachHang, sdt);
    }

    /** Tìm theo tên, số điện thoại hoặc mã khách hàng. */
    public List<KhachHang> tim(String tuKhoa) {
        String k = "%" + (tuKhoa == null ? "" : tuKhoa.trim()) + "%";
        return truyVan(SELECT + "WHERE kh.hoTen LIKE ? OR kh.soDienThoai LIKE ? OR kh.maKH LIKE ? ORDER BY kh.hoTen",
                Mapper::khachHang, k, k, k);
    }

    public String sinhMaMoi() {
        return sinhMa("KhachHang", "maKH", "KH", 4);
    }

    public void them(KhachHang k) {
        capNhat("INSERT INTO KhachHang (maKH, hoTen, soDienThoai, diaChi, ghiChu, ngayTao) VALUES (?,?,?,?,?,?)",
                k.getMaKH(), k.getHoTen(), k.getSoDienThoai(), k.getDiaChi(), k.getGhiChu(), k.getNgayTao());
    }

    public void capNhat(KhachHang k) {
        capNhat("UPDATE KhachHang SET hoTen=?, soDienThoai=?, diaChi=?, ghiChu=? WHERE maKH=?",
                k.getHoTen(), k.getSoDienThoai(), k.getDiaChi(), k.getGhiChu(), k.getMaKH());
    }
}
