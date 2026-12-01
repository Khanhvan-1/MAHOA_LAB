package week_04;
import javax.swing.*;
import java.awt.*;
public class frm_DESCS extends JFrame {
 private final JTextField txt_key=new JTextField(20);
 private final JTextArea txt_plaintext=LabUI.area(4,true),txt_ciphertext=LabUI.area(4,true);
 private final JLabel lbl_status=new JLabel("Bấm Open Alice's Key hoặc Open Bob's Key.");
 public frm_DESCS(){super("DESCS - DES với khóa Diffie-Hellman");JPanel p=LabUI.column();
  LabUI.title(p,"MÃ HÓA DES BẰNG KHÓA CHUNG DIFFIE-HELLMAN");
  p.add(LabUI.row(new JLabel("Key (HEX):"),txt_key,LabUI.button("Open Alice's Key",()->load("A.txt")),LabUI.button("Open Bob's Key",()->load("B.txt"))));
  LabUI.field(p,"Plaintext:",txt_plaintext);LabUI.field(p,"Ciphertext:",txt_ciphertext);
  p.add(LabUI.row(LabUI.button("Encrypt",()->crypt(true)),LabUI.button("Decrypt",()->crypt(false)),LabUI.button("Save to File",this::save),LabUI.button("Open File",this::open)));
  lbl_status.setPreferredSize(new Dimension(740,60));p.add(lbl_status);LabUI.finish(this,p);
 }
 private void load(String file){try{txt_key.setText(LocalExchange.loadText(file));lbl_status.setText("Đã nạp khóa DES từ "+file);}catch(Exception ex){LabUI.error(this,"Không nạp được khóa",ex);}}
 private void crypt(boolean encrypt){String action=encrypt?"ENCRYPT":"DECRYPT";try{
  if(encrypt)txt_ciphertext.setText(CryptoUtil.encryptDes(txt_plaintext.getText(),txt_key.getText()));
  else txt_plaintext.setText(CryptoUtil.decryptDes(txt_ciphertext.getText(),txt_key.getText()));
  lbl_status.setText("<html>"+(encrypt?"Đã mã hóa DES. ":"Đã giải mã DES. ")+HistoryDao.tryInsert("DESCS",action,"SUCCESS")+"</html>");
 }catch(Exception ex){HistoryDao.tryInsert("DESCS",action,"FAIL");LabUI.error(this,encrypt?"Mã hóa thất bại":"Giải mã thất bại (sai khóa hoặc bản mã hỏng)",ex);}}
 private void save(){String path=FileTextIO.saveText(this,txt_ciphertext,"descs_ciphertext.txt");if(path!=null)lbl_status.setText("<html>Đã lưu: "+path+"</html>");}
 private void open(){String path=FileTextIO.openText(this,txt_ciphertext);if(path!=null)lbl_status.setText("<html>Đã mở: "+path+"</html>");}
 public static void main(String[] args){SwingUtilities.invokeLater(()->new frm_DESCS().setVisible(true));}
}
