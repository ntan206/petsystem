package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public final class ConnectDB {
    private static final String url = 
            "jdbc:mysql://103.162.20.102:65534/piox"
            + "?useSSL=true"
            + "&allowPublicKeyRetrieval=true"
            + "&useUnicode=true"
            + "&characterEncoding=UTF-8"
            + "&sessionVariables=collation_connection=utf8mb4_uca1400_ai_ci"
            + "&serverTimezone=UTC"
            + "&connectTimeout=3000"
            + "&socketTimeout=10000";

    private static final String user = "piox";
    private static final String password = "v4elkJxIooiyi4[9";

    private static volatile boolean cheDoOffline = false;

    static {
        DriverManager.setLoginTimeout(3);
    }

    private ConnectDB() {
    }

    public static Connection getConnection() throws SQLException {
        if (cheDoOffline) {
            return OfflineDB.getConnection();
        }

        try {
            return DriverManager.getConnection(url, user, password);

        } catch (SQLException e) {
            System.err.println("Không kết nối được MySQL từ xa (" + e.getMessage() + ") -> Tự động dùng dữ liệu Piox nội bộ.");
            cheDoOffline = true;
            return OfflineDB.getConnection();
        }
    }

    public static String getUrl() {
        return url;
    }

    public static boolean isOffline() {
        return cheDoOffline;
    }

    public static boolean thu() {
        try (Connection con = getConnection()) {
            return con != null && con.isValid(3);
        } catch (SQLException e) {
            System.err.println("Kết nối MySQL thất bại: " + e.getMessage());
            return false;
        }
    }

    public static void main(String[] args) {
        // Kiểm tra kết nối database trước khi khởi động giao diện
        System.out.println("Đang kết nối cơ sở dữ liệu...");
        
        if (thu()) {
            System.out.println("Kết nối CSDL thành công. Đang khởi chạy UI...");
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        } else {
            // Nếu không thể kết nối cả Online lẫn Offline, báo lỗi và thoát
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(null,
                        "Không thể kết nối đến cơ sở dữ liệu (cả Online và Offline).\nVui lòng kiểm tra lại mạng hoặc máy chủ DB.\n\nỨng dụng sẽ thoát.",
                        "Lỗi Cơ Sở Dữ Liệu",
                        JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            });
        }
    }
}