package week_04;
import java.security.*;
import javax.swing.*;
import java.awt.*;
public class frm_Alice extends JFrame {
 private KeyPair myKeys; private PublicKey peerKey; private byte[] secret;
 private final JTextArea txt_mykey=LabUI.area(2,false),txt_peerkey=LabUI.area(2,false),txt_secret=LabUI.area(2,false);
 private final JTextField txt_fingerprint=new JTextField(20),txt_deskey=new JTextField(20);
 private final JLabel lbl_status=new JLabel("Sẵn sàng.");
 public frm_Alice(){
  super("Alice - Diffie-Hellman");JPanel p=LabUI.column();LabUI.title(p,"ALICE - TRAO ĐỔI KHÓA DIFFIE-HELLMAN");
  p.add(LabUI.row(LabUI.button("Alice's Key Generate",this::generate),new JLabel("→ lưu data_lab4/A.pub")));
  LabUI.field(p,"Alice public key:",txt_mykey);
  p.add(LabUI.row(LabUI.button("Bob's Key Display",this::display),new JLabel("← đọc data_lab4/B.pub")));
  LabUI.field(p,"Bob public key:",txt_peerkey);
  p.add(LabUI.row(LabUI.button("Make Secret Key",this::makeSecret)));LabUI.field(p,"Shared secret:",txt_secret);
  txt_fingerprint.setEditable(false);txt_deskey.setEditable(false);
  p.add(LabUI.row(new JLabel("Vân tay SHA-256:"),txt_fingerprint,new JLabel("So sánh với bên kia")));
  p.add(LabUI.row(LabUI.button("Encrypt Secret Key",this::derive),new JLabel("→ tạo khóa DES, lưu data_lab4/A.txt")));
  p.add(LabUI.row(new JLabel("Khóa DES (HEX):"),txt_deskey));
  lbl_status.setPreferredSize(new Dimension(700,60));lbl_status.setAlignmentX(0);p.add(lbl_status);LabUI.finish(this,p);
 }
 private void status(String message,String action){lbl_status.setText("<html>"+message+" "+HistoryDao.tryInsert("Alice",action,"SUCCESS")+"</html>");}
 private void failure(String action,Exception ex){HistoryDao.tryInsert("Alice",action,"FAIL");LabUI.error(this,"Thao tác thất bại",ex);}
 private void resetSecret(){secret=null;txt_secret.setText("");txt_fingerprint.setText("");txt_deskey.setText("");}
 private void generate(){try{
  myKeys=CryptoUtil.generateDhKeyPair();LocalExchange.savePublicKey("A.pub",myKeys.getPublic());
  peerKey=null;txt_peerkey.setText("");resetSecret();txt_mykey.setText(CryptoUtil.toBase64(myKeys.getPublic().getEncoded()));txt_mykey.setCaretPosition(0);
  status("Đã tạo khóa Alice: "+LocalExchange.path("A.pub"),"GENERATE_KEY");
 }catch(Exception ex){failure("GENERATE_KEY",ex);}}
 private void display(){try{
  peerKey=LocalExchange.loadPublicKey("B.pub");resetSecret();txt_peerkey.setText(CryptoUtil.toBase64(peerKey.getEncoded()));txt_peerkey.setCaretPosition(0);
  status("Đã đọc khóa công khai của Bob.","READ_B.PUB");
 }catch(Exception ex){failure("READ_B.PUB",ex);}}
 private void makeSecret(){try{
  if(myKeys==null||peerKey==null)throw new IllegalStateException("Cần bấm Alice's Key Generate và Bob's Key Display trước.");
  secret=CryptoUtil.sharedSecret(myKeys.getPrivate(),peerKey);txt_secret.setText(CryptoUtil.toHex(secret));txt_secret.setCaretPosition(0);
  txt_fingerprint.setText(CryptoUtil.fingerprint(secret));status("Bí mật chung "+secret.length+" byte.","MAKE_SECRET");
 }catch(Exception ex){failure("MAKE_SECRET",ex);}}
 private void derive(){try{
  if(secret==null)throw new IllegalStateException("Hãy bấm Make Secret Key trước.");
  String key=CryptoUtil.toHex(CryptoUtil.deriveDesKey(secret));LocalExchange.saveText("A.txt",key);txt_deskey.setText(key);
  status("Đã lưu khóa DES: "+LocalExchange.path("A.txt"),"SAVE_A.TXT");
 }catch(Exception ex){failure("SAVE_A.TXT",ex);}}
 public static void main(String[] args){SwingUtilities.invokeLater(()->new frm_Alice().setVisible(true));}
}
