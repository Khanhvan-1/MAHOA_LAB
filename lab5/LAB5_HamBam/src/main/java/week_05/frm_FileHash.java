package week_05;
import java.awt.*;
import java.nio.file.Path;
import javax.swing.*;

/** Bài 5.3 - Kiểm tra tính toàn vẹn tệp bằng SHA-256. */
public class frm_FileHash extends JFrame {
    private final JTextField txt_path=new JTextField(40);
    private final JTextField txt_hash=LabUI.mono(new JTextField(66));
    private final JLabel lbl_result=new JLabel(" ");
    private final JLabel lbl_status=LabUI.status("Bấm Choose File để chọn tệp.",620);
    public frm_FileHash() {
        super("File Hash - SHA-256"); JPanel p=LabUI.column();
        LabUI.title(p,"KIỂM TRA TÍNH TOÀN VẸN TỆP (SHA-256)");
        p.add(LabUI.row(LabUI.label("Tệp:",70),txt_path,LabUI.button("Choose File",this::choose)));
        p.add(LabUI.row(LabUI.button("File Hash",this::hash),LabUI.button("Save Hash",this::save),
            LabUI.button("Verify Hash",this::verify)));
        txt_hash.setEditable(false);
        p.add(LabUI.row(LabUI.label("SHA-256:",70),txt_hash));
        lbl_result.setFont(new Font("Segoe UI",Font.BOLD,22));lbl_result.setPreferredSize(new Dimension(300,41));
        p.add(LabUI.row(LabUI.label("Kết quả:",70),lbl_result));
        p.add(lbl_status); LabUI.finish(this,p);
    }
    /** Tệp đang chọn; báo lỗi nếu ô đường dẫn trống. */
    private Path selectedFile() {
        if(txt_path.getText().isBlank()) throw new IllegalStateException("Hãy bấm Choose File để chọn tệp.");
        return Path.of(txt_path.getText().trim());
    }
    private void choose() {
        JFileChooser chooser=new JFileChooser();
        if(chooser.showOpenDialog(this)==JFileChooser.APPROVE_OPTION){
            txt_path.setText(chooser.getSelectedFile().getAbsolutePath());
            txt_hash.setText(""); lbl_result.setText(" ");
        }
    }
    private void hash() {
        try {
            Path file=selectedFile(); String hash=FileHashUtil.sha256(file);
            txt_hash.setText(hash);
            lbl_status.setText("<html>Đã băm tệp "+file.getFileName()+". "
                +HistoryDao.tryInsertDigest("SHA-256","FILE",file.getFileName().toString(),hash)+"</html>");
        } catch(Exception ex){LabUI.error(this,"Không băm được tệp",ex);}
    }
    private void save() {
        try {
            Path side=FileHashUtil.saveHash(selectedFile());
            lbl_status.setText("<html>Đã lưu "+side+"</html>");
        } catch(Exception ex){LabUI.error(this,"Không lưu được tệp băm",ex);}
    }
    private void verify() {
        try {
            boolean ok=FileHashUtil.verify(selectedFile());
            lbl_result.setText(ok?"MATCH":"MISMATCH");
            lbl_result.setForeground(ok?new Color(0,128,0):Color.RED);
            lbl_status.setText(ok?"Tệp KHÔNG bị thay đổi so với lúc Save Hash.":"Tệp ĐÃ BỊ THAY ĐỔI so với lúc Save Hash!");
        } catch(Exception ex){LabUI.error(this,"Không kiểm tra được",ex);}
    }
    public static void main(String[] args){SwingUtilities.invokeLater(()->new frm_FileHash().setVisible(true));}
}
