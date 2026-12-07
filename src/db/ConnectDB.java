package db;

import gui.UiKit;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public final class ConnectDB {

    public enum LoaiCSDL {
        MYSQL("MySQL (103.162.20.102:65534)"),
        SQL_SERVER("SQL Server (localhost,1433)");

        private final String nhan;

        LoaiCSDL(String nhan) {
            this.nhan = nhan;
        }

        @Override
        public String toString() {
            return nhan;
        }
    }

    private static final String MYSQL_URL =
            "jdbc:mysql://103.162.20.102:65534/piox"
            + "?useSSL=true"
            + "&allowPublicKeyRetrieval=true"
            + "&useUnicode=true"
            + "&characterEncoding=UTF-8"
            + "&sessionVariables=collation_connection=utf8mb4_uca1400_ai_ci"
            + "&serverTimezone=UTC"
            + "&connectTimeout=3000"
            + "&socketTimeout=10000";
    private static final String MYSQL_USER = "piox";
    private static final String MYSQL_PASSWORD = "v4elkJxIooiyi4[9";

    private static final String MSSQL_URL =
            "jdbc:sqlserver://localhost:1433"
            + ";databaseName=piox"
            + ";encrypt=true"
            + ";trustServerCertificate=true"
            + ";sendStringParametersAsUnicode=true"
            + ";loginTimeout=5"
            + ";socketTimeout=15000;";
    private static final String MSSQL_USER = "sa";
    private static final String MSSQL_PASSWORD = "123456";

    private static volatile LoaiCSDL loaiHienTai = LoaiCSDL.MYSQL;
    private static volatile boolean cheDoOffline = false;
    private static volatile boolean daKetNoiOnline = false;

    static {
        DriverManager.setLoginTimeout(5);
    }

    private ConnectDB() {
    }

    public static void chonCSDL(LoaiCSDL loai) {
        loaiHienTai = loai == null ? LoaiCSDL.MYSQL : loai;
        cheDoOffline = false;
        daKetNoiOnline = false;
        napDriver(loaiHienTai);
    }

    public static LoaiCSDL getLoaiCSDL() {
        return loaiHienTai;
    }

    public static boolean isSqlServer() {
        return !cheDoOffline && loaiHienTai == LoaiCSDL.SQL_SERVER;
    }

    private static void napDriver(LoaiCSDL loai) {
        String driverClass = loai == LoaiCSDL.SQL_SERVER
                ? "com.microsoft.sqlserver.jdbc.SQLServerDriver"
                : "com.mysql.cj.jdbc.Driver";
        try {
            Class.forName(driverClass);
        } catch (ClassNotFoundException ignored) {
        }
    }

    private static Connection moKetNoiTrucTiep() throws SQLException {
        napDriver(loaiHienTai);
        if (loaiHienTai == LoaiCSDL.SQL_SERVER) {
            return DriverManager.getConnection(MSSQL_URL, MSSQL_USER, MSSQL_PASSWORD);
        }
        return DriverManager.getConnection(MYSQL_URL, MYSQL_USER, MYSQL_PASSWORD);
    }

    public static Connection getConnection() throws SQLException {
        if (cheDoOffline) {
            return OfflineDB.getConnection();
        }

        try {
            Connection con = moKetNoiTrucTiep();
            daKetNoiOnline = true;
            return con;
        } catch (SQLException e) {
            if (daKetNoiOnline) {
                throw e;
            }
            System.err.println("Không kết nối được " + loaiHienTai + " (" + e.getMessage() + ") -> Tự động dùng dữ liệu nội bộ.");
            cheDoOffline = true;
            return OfflineDB.getConnection();
        }
    }

    public static String getUrl() {
        return loaiHienTai == LoaiCSDL.SQL_SERVER ? MSSQL_URL : MYSQL_URL;
    }

    public static boolean isOffline() {
        return cheDoOffline;
    }

    public static boolean thu() {
        try (Connection con = getConnection()) {
            return con != null && con.isValid(3);
        } catch (SQLException e) {
            System.err.println("Kết nối " + loaiHienTai + " thất bại: " + e.getMessage());
            return false;
        }
    }

    public static String thuKetNoiOnline() {
        try (Connection con = moKetNoiTrucTiep()) {
            if (con != null && con.isValid(3)) {
                daKetNoiOnline = true;
                cheDoOffline = false;
                return null;
            }
            return "Kết nối không hợp lệ.";
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UiKit.caiDatGiaoDien();

            while (true) {
                Object[] options = {
                        "MySQL (103.162.20.102)",
                        "SQL Server (localhost,1433)"
                };
                int choice = JOptionPane.showOptionDialog(
                        null,
                        "Chọn hệ quản trị cơ sở dữ liệu để kết nối (database: piox):",
                        "PIOX — Chọn Cơ Sở Dữ Liệu",
                        JOptionPane.DEFAULT_OPTION,
                        JOptionPane.QUESTION_MESSAGE,
                        null,
                        options,
                        options[0]
                );

                if (choice == JOptionPane.CLOSED_OPTION) {
                    System.exit(0);
                    return;
                }

                LoaiCSDL selected = (choice == 1) ? LoaiCSDL.SQL_SERVER : LoaiCSDL.MYSQL;
                chonCSDL(selected);
                System.out.println("Đang kết nối " + selected + "...");

                String loi = thuKetNoiOnline();
                if (loi == null) {
                    System.out.println("Kết nối " + selected + " thành công. Đang khởi chạy UI...");
                    new LoginFrame().setVisible(true);
                    return;
                }

                System.err.println("Kết nối " + selected + " thất bại: " + loi);
                Object[] fallbackOpts = { "Chọn lại CSDL", "Dùng chế độ Offline", "Thoát" };
                int fb = JOptionPane.showOptionDialog(
                        null,
                        "Không thể kết nối đến " + selected + ".\n\nChi tiết: " + loi
                                + "\n\nBạn muốn làm gì tiếp theo?",
                        "Lỗi kết nối cơ sở dữ liệu",
                        JOptionPane.DEFAULT_OPTION,
                        JOptionPane.WARNING_MESSAGE,
                        null,
                        fallbackOpts,
                        fallbackOpts[0]
                );

                if (fb == 0) {
                    continue;
                }
                if (fb == 1) {
                    cheDoOffline = true;
                    System.out.println("Chuyển sang chế độ dữ liệu nội bộ (Offline).");
                    new LoginFrame().setVisible(true);
                    return;
                }
                System.exit(0);
                return;
            }
        });
    }
}
