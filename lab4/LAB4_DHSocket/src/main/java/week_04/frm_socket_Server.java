package week_04;
import javax.swing.*;
import java.awt.*;
public class frm_socket_Server extends JFrame {
 private ServerWorker worker;
 private final JTextField txt_port=new JTextField("12345",8);
 private final JTextArea txt_log=LabUI.area(13,false);
 private final JLabel lbl_status=new JLabel("Server chưa chạy.");
 private final JButton btn_start=LabUI.button("Start",this::start),btn_stop=LabUI.button("Stop",this::stop);
 public frm_socket_Server(){super("Socket Server - DH + AES-GCM");JPanel p=LabUI.column();
  LabUI.title(p,"TCP SOCKET SERVER (DIFFIE-HELLMAN + AES-GCM)");
  p.add(LabUI.row(new JLabel("Port:"),txt_port,btn_start,btn_stop));btn_stop.setEnabled(false);
  LabUI.field(p,"Nhật ký: bản mã nhận được và bản rõ sau giải mã",txt_log);lbl_status.setPreferredSize(new Dimension(720,50));p.add(lbl_status);LabUI.finish(this,p);
  addWindowListener(new java.awt.event.WindowAdapter(){public void windowClosing(java.awt.event.WindowEvent e){if(worker!=null&&worker.isRunning())stop();}});
 }
 private void log(String line){SwingUtilities.invokeLater(()->{txt_log.append(line+"\n");txt_log.setCaretPosition(txt_log.getDocument().getLength());});}
 private void start(){try{int port=Integer.parseInt(txt_port.getText().trim());if(port<1||port>65535)throw new IllegalArgumentException("Port phải từ 1 đến 65535.");
  worker=new ServerWorker(port,this::log);worker.start();btn_start.setEnabled(false);btn_stop.setEnabled(true);txt_port.setEnabled(false);
  lbl_status.setText("<html>Đang chạy cổng "+port+". "+HistoryDao.tryInsert("Server","START "+port,"SUCCESS")+"</html>");
 }catch(Exception ex){HistoryDao.tryInsert("Server","START","FAIL");LabUI.error(this,"Không mở được cổng",ex);}}
 private void stop(){if(worker!=null)worker.stop();btn_start.setEnabled(true);btn_stop.setEnabled(false);txt_port.setEnabled(true);lbl_status.setText("<html>Đã dừng server. "+HistoryDao.tryInsert("Server","STOP","SUCCESS")+"</html>");}
 public static void main(String[] args){SwingUtilities.invokeLater(()->new frm_socket_Server().setVisible(true));}
}
