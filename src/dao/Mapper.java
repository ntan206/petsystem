package dao;

import entity.*;
import enums.*;
import java.sql.ResultSet;
import java.sql.SQLException;


final class Mapper {

    static final String DM_COLS = "dm.maDM dm_maDM, dm.tenDM dm_tenDM, dm.loai dm_loai, dm.moTa dm_moTa";
    static final String SP_COLS = "sp.maSP sp_maSP, sp.tenSP sp_tenSP, sp.maVach sp_maVach, sp.giaVon sp_giaVon, sp.giaBan sp_giaBan, "
            + "sp.soLuongTon sp_soLuongTon, sp.nguongToiThieu sp_nguongToiThieu, sp.moTa sp_moTa, sp.trangThai sp_trangThai";
    static final String DV_COLS = "dv.maDV dv_maDV, dv.tenDV dv_tenDV, dv.giaDV dv_giaDV, dv.thoiLuong dv_thoiLuong, "
            + "dv.loaiThuCung dv_loaiThuCung, dv.moTa dv_moTa, dv.trangThai dv_trangThai";
    static final String KH_COLS = "kh.maKH kh_maKH, kh.hoTen kh_hoTen, kh.soDienThoai kh_soDienThoai, kh.diaChi kh_diaChi, kh.ghiChu kh_ghiChu, kh.ngayTao kh_ngayTao";
    static final String TC_COLS = "tc.maTC tc_maTC, tc.ten tc_ten, tc.loai tc_loai, tc.giong tc_giong, tc.tuoi tc_tuoi, tc.gioiTinh tc_gioiTinh, "
            + "tc.canNang tc_canNang, tc.tinhTrang tc_tinhTrang, tc.luuYDacBiet tc_luuYDacBiet, tc.trangThai tc_trangThai";
    static final String NV_COLS = "nv.maNV nv_maNV, nv.loaiNV nv_loaiNV, nv.hoTen nv_hoTen, nv.gioiTinh nv_gioiTinh, nv.ngaySinh nv_ngaySinh, "
            + "nv.ngayVaoLam nv_ngayVaoLam, nv.soDienThoai nv_soDienThoai, nv.email nv_email, nv.trangThai nv_trangThai, "
            + "nv.caLamViec nv_caLamViec, nv.chuyenMon nv_chuyenMon";
    static final String SD_COLS = "sd.maSuDungDV sd_maSuDungDV, sd.ngayThucHien sd_ngayThucHien, sd.trangThai sd_trangThai, sd.ghiChu sd_ghiChu";

    private Mapper() {
    }

    static DanhMuc danhMuc(ResultSet rs) throws SQLException {
        if (rs.getString("dm_maDM") == null) return null;
        DanhMuc d = new DanhMuc(rs.getString("dm_maDM"));
        d.setTenDM(rs.getString("dm_tenDM"));
        d.setLoai(rs.getString("dm_loai"));
        d.setMoTa(rs.getString("dm_moTa"));
        return d;
    }

    static SanPhamPhuKien sanPham(ResultSet rs, DanhMuc dm) throws SQLException {
        SanPhamPhuKien s = new SanPhamPhuKien(rs.getString("sp_maSP"));
        s.setDanhMuc(dm);
        s.setTenSP(rs.getString("sp_tenSP"));
        s.setMaVach(rs.getString("sp_maVach"));
        s.setGiaVon(rs.getDouble("sp_giaVon"));
        s.setGiaBan(rs.getDouble("sp_giaBan"));
        s.setSoLuongTon(rs.getInt("sp_soLuongTon"));
        s.setNguongToiThieu(rs.getInt("sp_nguongToiThieu"));
        s.setMoTa(rs.getString("sp_moTa"));
        s.setTrangThai(TrangThaiSanPham.valueOf(rs.getString("sp_trangThai")));
        return s;
    }

    static DichVu dichVu(ResultSet rs, DanhMuc dm) throws SQLException {
        DichVu d = new DichVu(rs.getString("dv_maDV"));
        d.setDanhMuc(dm);
        d.setTenDV(rs.getString("dv_tenDV"));
        d.setGiaDV(rs.getDouble("dv_giaDV"));
        int tl = rs.getInt("dv_thoiLuong");
        d.setThoiLuong(rs.wasNull() ? null : tl);
        d.setLoaiThuCung(rs.getString("dv_loaiThuCung"));
        d.setMoTa(rs.getString("dv_moTa"));
        d.setTrangThai(TrangThaiDichVu.valueOf(rs.getString("dv_trangThai")));
        return d;
    }

    static KhachHang khachHang(ResultSet rs) throws SQLException {
        if (rs.getString("kh_maKH") == null) return null;
        KhachHang k = new KhachHang();
        k.setMaKH(rs.getString("kh_maKH"));
        k.setHoTen(rs.getString("kh_hoTen"));
        k.setSoDienThoai(rs.getString("kh_soDienThoai"));
        k.setDiaChi(rs.getString("kh_diaChi"));
        k.setGhiChu(rs.getString("kh_ghiChu"));
        k.setNgayTao(BaseDAO.ngay(rs, "kh_ngayTao"));
        return k;
    }

    static ThuCung thuCung(ResultSet rs, KhachHang kh) throws SQLException {
        ThuCung t = new ThuCung(rs.getString("tc_maTC"));
        t.setKhachHang(kh);
        t.setTen(rs.getString("tc_ten"));
        t.setLoai(rs.getString("tc_loai"));
        t.setGiong(rs.getString("tc_giong"));
        t.setTuoi(rs.getInt("tc_tuoi"));
        t.setGioiTinh(rs.getString("tc_gioiTinh"));
        double cn = rs.getDouble("tc_canNang");
        t.setCanNang(rs.wasNull() ? null : cn);
        t.setTinhTrang(rs.getString("tc_tinhTrang"));
        t.setLuuYDacBiet(rs.getString("tc_luuYDacBiet"));
        t.setTrangThai(rs.getString("tc_trangThai"));
        return t;
    }

    static NhanVien nhanVien(ResultSet rs) throws SQLException {
        if (rs.getString("nv_maNV") == null) return null;
        NhanVien n;
        if ("SPA".equals(rs.getString("nv_loaiNV"))) {
            NhanVienSpa spa = new NhanVienSpa(rs.getString("nv_maNV"));
            String cm = rs.getString("nv_chuyenMon");
            if (cm != null && !cm.isBlank()) spa.setChuyenMon(cm);
            n = spa;
        } else {
            n = new NhanVienBanHang(rs.getString("nv_maNV"));
        }
        n.setHoTen(rs.getString("nv_hoTen"));
        n.setGioiTinh(rs.getString("nv_gioiTinh"));
        n.setNgaySinh(BaseDAO.ngay(rs, "nv_ngaySinh"));
        n.setNgayVaoLam(BaseDAO.ngay(rs, "nv_ngayVaoLam"));
        String sdt = rs.getString("nv_soDienThoai");
        if (sdt != null && !sdt.isBlank()) n.setSoDienThoai(sdt);
        n.setEmail(rs.getString("nv_email"));
        n.setTrangThai(rs.getBoolean("nv_trangThai"));
        String ca = rs.getString("nv_caLamViec");
        if (ca != null && !ca.isBlank()) n.setCaLamViec(ca);
        return n;
    }

    static ThuCungDichVu suDungDichVu(ResultSet rs, ThuCung tc, DichVu dv, NhanVienSpa spa) throws SQLException {
        ThuCungDichVu s = new ThuCungDichVu(rs.getString("sd_maSuDungDV"));
        s.setThuCung(tc);
        s.setDichVu(dv);
        s.setNhanVienSpa(spa);
        s.setNgayThucHien(BaseDAO.gio(rs, "sd_ngayThucHien"));
        s.setTrangThai(TrangThaiPhieuDichVu.valueOf(rs.getString("sd_trangThai")));
        s.setGhiChu(rs.getString("sd_ghiChu"));
        return s;
    }
}
