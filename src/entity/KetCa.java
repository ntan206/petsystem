package entity;

import enums.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;


public class KetCa {

    private String maKC;
    private NhanVien nhanVien;
    private LocalDateTime batDau;
    private LocalDateTime ketThuc;
    private double tienMatThucTe;
    private String ghiChu;
    private final List<HoaDon> hoaDons = new ArrayList<>();

    public KetCa() {
    }

    public KetCa(String maKC) {
        this.maKC = maKC;
    }

    public String getMaKC() { return maKC; }
    public void setMaKC(String maKC) { this.maKC = maKC; }

    public NhanVien getNhanVien() { return nhanVien; }
    public void setNhanVien(NhanVien nhanVien) { this.nhanVien = nhanVien; }

    public LocalDateTime getBatDau() { return batDau; }
    public void setBatDau(LocalDateTime batDau) { this.batDau = batDau; }

    public LocalDateTime getKetThuc() { return ketThuc; }
    public void setKetThuc(LocalDateTime ketThuc) { this.ketThuc = ketThuc; }

    public double getTienMatThucTe() { return tienMatThucTe; }
    public void setTienMatThucTe(double tienMatThucTe) { this.tienMatThucTe = tienMatThucTe; }

    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }

    public List<HoaDon> getHoaDons() { return Collections.unmodifiableList(hoaDons); }
    public void themHoaDon(HoaDon hd) { hoaDons.add(hd); }

    public int tinhSoHoaDon() {
        return (int) hoaDons.stream().filter(h -> !h.isDaHuy()).count();
    }

    public double tinhTienMatHeThong() {
        return hoaDons.stream()
                .filter(h -> !h.isDaHuy() && h.getPhuongThucTT() == PhuongThucThanhToan.TIEN_MAT)
                .mapToDouble(HoaDon::tinhTongTien).sum();
    }

    public double tinhChuyenKhoanHeThong() {
        return hoaDons.stream()
                .filter(h -> !h.isDaHuy() && h.getPhuongThucTT() != PhuongThucThanhToan.TIEN_MAT)
                .mapToDouble(HoaDon::tinhTongTien).sum();
    }

    public double tinhChenhLech() {
        return tienMatThucTe - tinhTienMatHeThong();
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof KetCa k && Objects.equals(maKC, k.maKC));
    }

    @Override
    public int hashCode() { return Objects.hash(maKC); }

    @Override
    public String toString() { return maKC; }
}
