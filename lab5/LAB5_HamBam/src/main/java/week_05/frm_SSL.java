package week_05;
import java.awt.*;
import java.security.cert.X509Certificate;
import javax.swing.*;

/** Bài 5.4 - Tạo chứng chỉ X.509 tự ký (RSA 2048 + SHA256withRSA). */
public class frm_SSL extends JFrame {
    private X509Certificate certificate; // chứng chỉ vừa tạo
    private final JTextField txt_cn=new JTextField("lab5.local",18);
    private final JTextField txt_o=new JTextField("Truong Dai hoc",18);
    private final JTextField txt_ou=new JTextField("Khoa CNTT",18);
    private final JTextField txt_l=new JTextField("Ho Chi Minh",18);
    private final JTextField txt_st=new JTextField("Ho Chi Minh",18);
    private final JTextField txt_c=new JTextField("VN",18);
    private final JTextArea txt_info=LabUI.mono(LabUI.area(6,false));
    private final JTextArea txt_certificate=LabUI.mono(LabUI.area(8,false));
    private final JLabel lbl_status=LabUI.status("Nhập thông tin rồi bấm Generate Certificate.",700);
    public frm_SSL() {
        super("X.509 Certificate"); JPanel p=LabUI.column();
        LabUI.title(p,"CHỨNG CHỈ X.509 TỰ KÝ (RSA 2048 + SHA256withRSA)");
        JPanel g=new JPanel(new GridLayout(3,4,8,6)); g.setAlignmentX(0);
        g.add(new JLabel("CN (tên miền):"));g.add(txt_cn);g.add(new JLabel("O (tổ chức):"));g.add(txt_o);
        g.add(new JLabel("OU (đơn vị):"));g.add(txt_ou);g.add(new JLabel("L (thành phố):"));g.add(txt_l);
        g.add(new JLabel("ST (tỉnh):"));g.add(txt_st);g.add(new JLabel("C (quốc gia):"));g.add(txt_c);
        g.setMaximumSize(new Dimension(Integer.MAX_VALUE,g.getPreferredSize().height)); p.add(g);
        p.add(LabUI.row(LabUI.button("Generate Certificate",this::generate),LabUI.button("Save Certificate",this::save)));
        txt_certificate.setLineWrap(false);
        LabUI.field(p,"Thông tin:",txt_info);
        LabUI.field(p,"PEM:",txt_certificate);
        p.add(lbl_status); LabUI.finish(this,p);
    }
    private void generate() {
        try {
            certificate=SSLUtil.generate(txt_cn.getText(),txt_o.getText(),txt_ou.getText(),
                txt_l.getText(),txt_st.getText(),txt_c.getText());
            txt_info.setText(SSLUtil.describe(certificate)); txt_info.setCaretPosition(0);
            txt_certificate.setText(SSLUtil.toPem(certificate)); txt_certificate.setCaretPosition(0);
            lbl_status.setText("<html>Đã tạo chứng chỉ. "+HistoryDao.tryInsertCertificate(certificate)+"</html>");
        } catch(Exception ex){LabUI.error(this,"Không tạo được chứng chỉ:",ex);}
    }
    private void save() {
        if(certificate==null){JOptionPane.showMessageDialog(this,"Hãy Generate Certificate trước.");return;}
        String path=FileTextIO.saveString(this,txt_certificate.getText(),"lab5_certificate.pem.txt");
        if(path!=null) lbl_status.setText("<html>Đã lưu chứng chỉ PEM: "+path+"</html>");
    }
    public static void main(String[] args){SwingUtilities.invokeLater(()->new frm_SSL().setVisible(true));}
}
