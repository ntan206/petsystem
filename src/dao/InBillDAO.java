package dao;

import db.ConnectDB;
import entity.HoaDon;
import java.sql.SQLException;
import java.util.UUID;

public class InBillDAO extends BaseDAO {


    public String sinhMaInMoi() {
        String randomStr = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
        return "PX-" + randomStr;
    }

    public void luuLichSuIn(String maHD, String maNV) {
        String maIn = sinhMaInMoi();
        String sql = "INSERT INTO LichSuInBill (maIn, maHD, thoiGianIn, maNV) VALUES (?, ?, NOW(), ?)";
        int soDong = capNhat(sql, maIn, maHD, maNV);
        if (ConnectDB.isOffline()) {
            throw new DataAccessException(
                    "Chưa lưu được lịch sử in vào MySQL vì ứng dụng đang ở chế độ Offline. Hãy kiểm tra kết nối mạng/MySQL rồi thử lại.",
                    new SQLException("Lịch sử in không được ghi vào cơ sở dữ liệu từ xa."));
        }
        if (soDong != 1) {
            throw new DataAccessException(
                    "Không lưu được lịch sử in hóa đơn " + maHD + ".",
                    new SQLException("INSERT không tạo được bản ghi."));
        }
    }

    public HoaDon timHoaDonTheoMaIn(String maIn) {
        String sql = "SELECT h.* FROM HoaDon h "
                   + "JOIN LichSuInBill l ON h.maHD = l.maHD "
                   + "WHERE l.maIn = ?";
        return mot(sql, rs -> {
            HoaDon hd = new HoaDon(rs.getString("maHD"));
            return hd;
        }, maIn);
    }
}