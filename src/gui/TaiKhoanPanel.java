package gui;
import business.TaiKhoanBusiness;
import enums.VaiTro;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
public class TaiKhoanPanel extends JPanel {
    private final TaiKhoanBusiness business=new TaiKhoanBusiness();
    public TaiKhoanPanel(){setLayout(new BorderLayout());setBackground(UiKit.BG);
        JTextField name=UiKit.hintField("VD: Nguyễn Văn A",24),mail=UiKit.hintField("VD: nhanvien@piox.vn",24),username=UiKit.hintField("VD: nguyenvana",24);
        JComboBox<VaiTro> role=UiKit.combo(VaiTro.BAN_HANG,VaiTro.SPA);

        JPanel card=UiKit.card(new BorderLayout(0,16));card.setBorder(new EmptyBorder(18,22,18,22));
        JPanel head=new JPanel(new GridLayout(2,1,0,2));head.setOpaque(false);
        head.add(UiKit.h2("Tạo tài khoản nhân viên"));
        head.add(UiKit.muted("Mật khẩu tạm sẽ được tạo tự động và chỉ hiển thị một lần."));
        card.add(head,BorderLayout.NORTH);

        JPanel fields=Screen.form(UiKit.nhan("Họ tên nhân viên *",name),UiKit.nhan("Email *",mail),UiKit.nhan("Tên đăng nhập *",username),UiKit.nhan("Phân quyền",role));
        card.add(fields,BorderLayout.CENTER);

        JButton clear=UiKit.secondary("Xóa nhập");clear.addActionListener(e->{name.setText("");mail.setText("");username.setText("");});
        JButton create=Screen.button("Tạo tài khoản",()->{
            if(!UiKit.xacNhan(this,"Tạo tài khoản cho nhân viên này?"))return;
            UiKit.nen(this,()->business.taoTaiKhoanNhanVien(name.getText(),mail.getText(),username.getText(),(VaiTro)role.getSelectedItem()),result->{
                JOptionPane.showMessageDialog(this,"Tài khoản: "+result.taiKhoan.getTenDangNhap()+"\nMật khẩu tạm: "+result.matKhauTam+"\nHãy yêu cầu nhân viên đổi mật khẩu.","Tạo tài khoản thành công",JOptionPane.INFORMATION_MESSAGE);
                name.setText("");mail.setText("");username.setText("");
            });});
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));actions.setOpaque(false);actions.add(clear);actions.add(create);
        card.add(actions,BorderLayout.SOUTH);

        JPanel wrap=new JPanel(new BorderLayout());wrap.setOpaque(false);
        JPanel limit=new JPanel(new BorderLayout());limit.setOpaque(false);limit.setPreferredSize(new Dimension(820,0));
        limit.add(card,BorderLayout.NORTH);
        wrap.add(limit,BorderLayout.WEST);
        add(Screen.page("Quản lý nhân viên và tài khoản","",wrap));
    }
}
