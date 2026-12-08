package week_05;
import javax.swing.*;

/** Bài 5.2 - Họ hàm băm SHA. */
public class frm_SHA extends JFrame {
    private final JTextArea txt_plaintext=LabUI.area(2,true);
    private final JTextArea txt_sha1=LabUI.mono(LabUI.area(1,false));
    private final JTextArea txt_sha256=LabUI.mono(LabUI.area(1,false));
    private final JTextArea txt_sha512=LabUI.mono(LabUI.area(2,false));
    private final JLabel lbl_status=LabUI.status("Nhập văn bản rồi bấm SHA Hash.",600);
    public frm_SHA() {
        super("SHA Hash"); JPanel p=LabUI.column();
        LabUI.title(p,"HỌ HÀM BĂM SHA (SHA-1, SHA-256, SHA-512)");
        LabUI.field(p,"Plaintext:",txt_plaintext);
        p.add(LabUI.row(LabUI.button("SHA Hash",this::hash)));
        txt_sha1.setLineWrap(true);txt_sha1.setWrapStyleWord(false);
        txt_sha256.setWrapStyleWord(false);txt_sha512.setWrapStyleWord(false);
        LabUI.field(p,"SHA-1:",txt_sha1);
        LabUI.field(p,"SHA-256:",txt_sha256);
        LabUI.field(p,"SHA-512:",txt_sha512);
        p.add(lbl_status); LabUI.finish(this,p);
    }
    private void hash() {
        String text=txt_plaintext.getText();
        try {
            txt_sha1.setText(SHAUtil.sha1(text));
            txt_sha256.setText(SHAUtil.sha256(text));
            txt_sha512.setText(SHAUtil.sha512(text));
            HistoryDao.tryInsertDigest("SHA-1","TEXT",null,txt_sha1.getText());
            HistoryDao.tryInsertDigest("SHA-512","TEXT",null,txt_sha512.getText());
            lbl_status.setText("<html>Độ dài: 40 / 64 / 128 ký tự HEX. "
                +HistoryDao.tryInsertDigest("SHA-256","TEXT",null,txt_sha256.getText())+"</html>");
        } catch(Exception ex){LabUI.error(this,"Không băm được",ex);}
    }
    public static void main(String[] args){SwingUtilities.invokeLater(()->new frm_SHA().setVisible(true));}
}
