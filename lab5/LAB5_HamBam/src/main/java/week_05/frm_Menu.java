package week_05;
import javax.swing.*;
import java.awt.*;
public class frm_Menu extends JFrame {
 public frm_Menu(){super("LAB 5 - Hàm băm");JPanel p=LabUI.column();LabUI.title(p,"LAB 5 - HÀM BĂM, CHỨNG CHỈ SỐ, BCRYPT");
  p.add(new JLabel("Chọn bài để mở form tương ứng:"));p.add(Box.createVerticalStrut(12));
  JPanel b=new JPanel(new GridLayout(4,2,10,10));b.setAlignmentX(0);
  b.add(LabUI.button("5.1 MD5",()->new frm_MD5().setVisible(true)));b.add(LabUI.button("5.2 SHA",()->new frm_SHA().setVisible(true)));
  b.add(LabUI.button("5.3 File Hash",()->new frm_FileHash().setVisible(true)));b.add(LabUI.button("5.4 Chứng chỉ X.509",()->new frm_SSL().setVisible(true)));
  b.add(LabUI.button("5.5 BCrypt",()->new frm_BCrypt().setVisible(true)));b.add(LabUI.button("Kết nối SQL Server",()->new frm_KetNoiSQL().setVisible(true)));
  b.add(LabUI.button("Xem lịch sử băm",()->new frm_LichSu().setVisible(true)));b.setPreferredSize(new Dimension(620,220));p.add(b);LabUI.finish(this,p);setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
 }
 public static void main(String[] args){SwingUtilities.invokeLater(()->new frm_Menu().setVisible(true));}
}
