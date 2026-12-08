package week_05;
import java.awt.*;
import javax.swing.*;

/** Bài 5.5 - Băm mật khẩu bằng BCrypt, đăng ký/đăng nhập SQL Server. */
public class frm_BCrypt extends JFrame {
    private final JTextField txt_user=new JTextField("sinhvien01",22);
    private final JPasswordField txt_password=new JPasswordField(22);
    private final JTextArea txt_hash=LabUI.mono(LabUI.area(2,true));
    private final JLabel lbl_result=new JLabel(" ");
    private final JLabel lbl_status=LabUI.status("Nhập mật khẩu rồi bấm Hash Password.",620);
    public frm_BCrypt() {
        super("BCrypt Password"); JPanel p=LabUI.column();
        LabUI.title(p,"BĂM MẬT KHẨU BẰNG BCRYPT");
        JLabel u=new JLabel("Username:"),w=new JLabel("Password:");
        u.setPreferredSize(new Dimension(80,22)); w.setPreferredSize(new Dimension(80,22));
        p.add(LabUI.row(u,txt_user));
        p.add(LabUI.row(w,txt_password,new JLabel("(ít nhất 8 ký tự)")));
        p.add(LabUI.row(LabUI.button("Hash Password",this::hash),LabUI.button("Verify Password",this::verify)));
        txt_hash.setWrapStyleWord(false);
        LabUI.field(p,"BCrypt hash:",txt_hash);
        p.add(LabUI.row(LabUI.button("Register SQL",this::register),LabUI.button("Login SQL",this::login)));
        lbl_result.setFont(new Font("Segoe UI",Font.BOLD,20));lbl_result.setPreferredSize(new Dimension(380,38));
        p.add(LabUI.row(LabUI.label("Kết quả:",80),lbl_result));
        p.add(lbl_status); LabUI.finish(this,p);
    }
    private String password(){char[] c=txt_password.getPassword();String s=new String(c);java.util.Arrays.fill(c,'\0');return s;}
    private void show(boolean ok,String yes,String no){lbl_result.setText(ok?yes:no);lbl_result.setForeground(ok?new Color(0,128,0):Color.RED);}
    private void hash() {
        try {
            long start=System.currentTimeMillis();
            txt_hash.setText(BCryptUtil.hash(password())); lbl_result.setText(" ");
            lbl_status.setText("Băm mất "+(System.currentTimeMillis()-start)+" ms. Bấm lại: chuỗi khác (salt mới).");
        } catch(IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this,ex.getMessage(),"Mật khẩu không hợp lệ",JOptionPane.ERROR_MESSAGE);
        }
    }
    private void verify() {
        try { show(BCryptUtil.verify(password(),txt_hash.getText().trim()),"ĐÚNG mật khẩu","SAI mật khẩu"); }
        catch(IllegalArgumentException ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Lỗi",JOptionPane.ERROR_MESSAGE);}
    }
    private void register() {
        try {
            UserDao.register(txt_user.getText(),password()); lbl_result.setText(" ");
            lbl_status.setText("Đăng ký thành công (SQL Server chỉ lưu chuỗi BCrypt).");
        } catch(IllegalArgumentException ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Lỗi",JOptionPane.ERROR_MESSAGE);
        } catch(java.sql.SQLException ex){JOptionPane.showMessageDialog(this,"Lỗi SQL Server: "+ex.getMessage(),"Lỗi SQL Server",JOptionPane.ERROR_MESSAGE);}
    }
    private void login() {
        try { show(UserDao.login(txt_user.getText(),password()),"ĐĂNG NHẬP THÀNH CÔNG","SAI USERNAME/MẬT KHẨU"); }
        catch(java.sql.SQLException ex){JOptionPane.showMessageDialog(this,"Lỗi SQL Server: "+ex.getMessage(),"Lỗi SQL Server",JOptionPane.ERROR_MESSAGE);}
    }
    public static void main(String[] args){SwingUtilities.invokeLater(()->new frm_BCrypt().setVisible(true));}
}
