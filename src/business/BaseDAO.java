package dao;

import db.ConnectDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Tiện ích JDBC dùng chung cho các DAO, tránh lặp code mở/đóng kết nối. */
public abstract class BaseDAO {

    @FunctionalInterface
    protected interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    protected <T> List<T> truyVan(String sql, RowMapper<T> mapper, Object... params) {
        try (Connection c = ConnectDB.getConnection()) {
            return truyVan(c, sql, mapper, params);
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi truy vấn CSDL: " + e.getMessage(), e);
        }
    }

    protected <T> List<T> truyVan(Connection c, String sql, RowMapper<T> mapper, Object... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            gan(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> ds = new ArrayList<>();
                while (rs.next()) ds.add(mapper.map(rs));
                return ds;
            }
        }
    }

    protected <T> T mot(String sql, RowMapper<T> mapper, Object... params) {
        List<T> ds = truyVan(sql, mapper, params);
        return ds.isEmpty() ? null : ds.get(0);
    }

    protected int capNhat(String sql, Object... params) {
        try (Connection c = ConnectDB.getConnection()) {
            return capNhat(c, sql, params);
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi cập nhật CSDL: " + e.getMessage(), e);
        }
    }

    protected int capNhat(Connection c, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            gan(ps, params);
            return ps.executeUpdate();
        }
    }

    protected long dem(String sql, Object... params) {
        Long v = mot(sql, rs -> rs.getLong(1), params);
        return v == null ? 0 : v;
    }

    private void gan(PreparedStatement ps, Object[] params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            Object p = params[i];
            if (p instanceof LocalDate d) ps.setDate(i + 1, java.sql.Date.valueOf(d));
            else if (p instanceof LocalDateTime t) ps.setTimestamp(i + 1, Timestamp.valueOf(t));
            else if (p instanceof Enum<?> e) ps.setString(i + 1, e.name());
            else if (p instanceof Boolean b) ps.setBoolean(i + 1, b);
            else ps.setObject(i + 1, p);
        }
    }

    /** Sinh mã kế tiếp theo tiền tố, ví dụ ("SP", 3) -> SP008 dựa trên MAX hiện có. */
    protected String sinhMa(String bang, String cot, String tienTo, int doDai) {
        return sinhMa(null, bang, cot, tienTo, doDai);
    }

    protected String sinhMa(Connection c, String bang, String cot, String tienTo, int doDai) {
        String sql = "SELECT MAX(" + cot + ") FROM " + bang + " WHERE " + cot + " LIKE ?";
        String max;
        try {
            if (c == null) {
                max = mot(sql, rs -> rs.getString(1), tienTo + "%");
            } else {
                List<String> r = truyVan(c, sql, rs -> rs.getString(1), tienTo + "%");
                max = r.isEmpty() ? null : r.get(0);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Không sinh được mã: " + e.getMessage(), e);
        }
        int so = 0;
        if (max != null) {
            try {
                so = Integer.parseInt(max.substring(tienTo.length()));
            } catch (NumberFormatException ignored) {
            }
        }
        return tienTo + String.format("%0" + doDai + "d", so + 1);
    }

    protected static LocalDate ngay(ResultSet rs, String cot) throws SQLException {
        java.sql.Date d = rs.getDate(cot);
        return d == null ? null : d.toLocalDate();
    }

    protected static LocalDateTime gio(ResultSet rs, String cot) throws SQLException {
        Timestamp t = rs.getTimestamp(cot);
        return t == null ? null : t.toLocalDateTime();
    }
}
