package db;

import business.AuthBusiness;
import gui.UiKit;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private final JTextField user = UiKit.field(26);
    private final JPasswordField password = UiKit.password(26);
    private final AuthBusiness auth = new AuthBusiness();
    private final JButton submit = UiKit.primary("Đăng nhập vào Piox");

    public LoginFrame() {
        UiKit.caiDatGiaoDien();
        setTitle("PIOX | Đăng nhập");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(920, 560);
        setMinimumSize(new Dimension(760, 480));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridLayout(1, 2));
        root.setBackground(UiKit.BG);

        // ================= TRÁI: BANNER & BRANDING =================
        JPanel left = new JPanel(new GridBagLayout());
        left.setBackground(UiKit.PRIMARY_SOFT);
        
        // Sử dụng HTML để định dạng typography canh giữa, phân cấp rõ ràng
        String brandHtml = "<html><div style='text-align:center; font-family: Segoe UI, sans-serif;'>"
                + "<h1 style='font-size:42px; color:#17706f; margin:0;'>PIOX</h1>"
                + "<p style='font-size:16px; color:#333333; margin-top:5px; font-weight:bold;'>Pet Shop & Care</p>"
                + "<br><br>"
                + "<p style='font-size:15px; color:#4a4a4a; line-height:1.5;'>"
                + "Một nơi quản lý.<br>Ngàn điều yêu thương."
                + "</p></div></html>";
                
        JLabel brand = new JLabel(brandHtml);
        
        GridBagConstraints gbcLeft = new GridBagConstraints();
        gbcLeft.anchor = GridBagConstraints.CENTER;
        left.add(brand, gbcLeft);
        root.add(left);

        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(Color.WHITE);

        JPanel fields = new JPanel();
        fields.setBackground(Color.WHITE);
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        fields.setBorder(new EmptyBorder(30, 40, 30, 40));

        JLabel lblTitle = UiKit.title("Đăng nhập");
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        fields.add(lblTitle);
        fields.add(Box.createVerticalStrut(30));

        JPanel pnlUser = UiKit.nhan("Tên tài khoản hoặc email", user);
        pnlUser.setAlignmentX(Component.CENTER_ALIGNMENT);
        fields.add(pnlUser);
        fields.add(Box.createVerticalStrut(15));

        JPanel pnlPass = UiKit.nhan("Mật khẩu", password);
        pnlPass.setAlignmentX(Component.CENTER_ALIGNMENT);
        fields.add(pnlPass);
        fields.add(Box.createVerticalStrut(30));
        submit.setAlignmentX(Component.CENTER_ALIGNMENT);
        submit.setPreferredSize(new Dimension(280, 42)); 
        submit.setMaximumSize(new Dimension(320, 42));
        submit.addActionListener(e -> login());
        fields.add(submit);
        
        fields.add(Box.createVerticalStrut(15));
        
        JButton forgot = UiKit.link("Quên mật khẩu?");
        forgot.setAlignmentX(Component.CENTER_ALIGNMENT);
        forgot.addActionListener(e -> {
            String account = JOptionPane.showInputDialog(this, "Nhập tên tài khoản hoặc email:");
            if (account != null && !account.trim().isEmpty()) {
                UiKit.nen(this, () -> auth.yeuCauKhoiPhuc(account), msg -> UiKit.thongBao(this, msg));
            }
        });
        fields.add(forgot);
        
        GridBagConstraints gbcRight = new GridBagConstraints();
        gbcRight.anchor = GridBagConstraints.CENTER;
        right.add(fields, gbcRight);
        
        root.add(right);
        add(root);
        getRootPane().setDefaultButton(submit);
    }

    private void login() {
        final String u = user.getText().trim();
        final String p = new String(password.getPassword());
        
        if(u.isEmpty() || p.isEmpty()) {
            UiKit.thongBao(this, "Vui lòng nhập đầy đủ tài khoản và mật khẩu!");
            return;
        }
        
        submit.setEnabled(false);
        submit.setText("Đang đăng nhập...");
        
        new SwingWorker<Void, Void>() {
            @Override 
            protected Void doInBackground() {
                auth.dangNhap(u, p, null);
                return null;
            }
            
            @Override 
            protected void done() {
                submit.setEnabled(true);
                submit.setText("Đăng nhập vào Piox");
                try {
                    get();
                    new gui.MainFrame(() -> new LoginFrame().setVisible(true)).setVisible(true);
                    dispose();
                } catch (java.util.concurrent.ExecutionException ex) {
                    UiKit.loi(LoginFrame.this, ex.getCause() == null ? ex : ex.getCause());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }
}