package week_05;
import javax.swing.*;

/** Bài 5.1 - Hàm băm MD5. */
public class frm_MD5 extends JFrame {
    private final JTextArea txt_plaintext=LabUI.area(3,true);
    private final JTextField txt_hash=LabUI.mono(new JTextField(40));
    private final JLabel lbl_status=LabUI.status("Nhập văn bản rồi bấm MD5 Hash.",600);
    public frm_MD5() {
        super("MD5 Hash"); JPanel p=LabUI.column();
        LabUI.title(p,"HÀM BĂM MD5");
        LabUI.field(p,"Plaintext:",txt_plaintext);
        p.add(LabUI.row(LabUI.button("MD5 Hash",this::hash),new JLabel("(kết quả: 128 bit = 32 ký tự HEX)")));
        txt_hash.setEditable(false);
        p.add(LabUI.row(LabUI.label("MD5:",50),txt_hash));
        p.add(lbl_status); LabUI.finish(this,p);
    }
    private void hash() {
        String text=txt_plaintext.getText();
        try {
            String hash=MD5Util.md5(text);
            txt_hash.setText(hash);
            lbl_status.setText("<html>Độ dài "+hash.length()+" ký tự HEX. "
                +HistoryDao.tryInsertDigest("MD5","TEXT",null,hash)+"</html>");
        } catch(Exception ex){LabUI.error(this,"Không băm được",ex);}
    }
    public static void main(String[] args){SwingUtilities.invokeLater(()->new frm_MD5().setVisible(true));}
}
