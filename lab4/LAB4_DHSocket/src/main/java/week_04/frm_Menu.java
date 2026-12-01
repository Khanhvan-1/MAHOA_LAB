package week_04;
import javax.swing.*;
import java.awt.*;
public class frm_Menu extends JFrame {
 public frm_Menu(){super("LAB 4 - Diffie-Hellman và Socket");JPanel p=LabUI.column();LabUI.title(p,"LAB 4 - DIFFIE-HELLMAN VÀ TCP SOCKET");
  p.add(new JLabel("Chọn form cần mở (có thể mở nhiều form cùng lúc):"));p.add(Box.createVerticalStrut(12));
  JPanel b=new JPanel(new GridLayout(4,2,10,10));
  b.add(LabUI.button("4.1 Alice",()->new frm_Alice().setVisible(true)));b.add(LabUI.button("4.1 Bob",()->new frm_Bob().setVisible(true)));
  b.add(LabUI.button("4.1 DESCS",()->new frm_DESCS().setVisible(true)));b.add(LabUI.button("4.2 Socket Server",()->new frm_socket_Server().setVisible(true)));
  b.add(LabUI.button("4.2 Socket Client",()->new frm_socket_Client().setVisible(true)));b.add(LabUI.button("Kết nối SQL Server",()->new frm_KetNoiSQL().setVisible(true)));
  b.add(LabUI.button("Xem lịch sử",()->new frm_LichSu().setVisible(true)));b.setPreferredSize(new Dimension(660,260));p.add(b);LabUI.finish(this,p);setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
 }
 public static void main(String[] args){SwingUtilities.invokeLater(()->new frm_Menu().setVisible(true));}
}
