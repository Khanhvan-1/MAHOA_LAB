package week_04;
import javax.swing.*;
import java.awt.*;
import java.net.*;
public class frm_socket_Client extends JFrame {
 private SocketProtocol.Channel channel;private volatile Socket pending;private boolean closed;
 private final JTextField txt_host=new JTextField("127.0.0.1",14),txt_port=new JTextField("12345",7);
 private final JTextArea txt_message=LabUI.area(3,true),txt_log=LabUI.area(8,false);
 private final JLabel lbl_status=new JLabel("Chưa kết nối.");
 private final JButton btn_connect=LabUI.button("Connect",this::connect),btn_disconnect=LabUI.button("Disconnect",this::disconnect),btn_send=LabUI.button("Send to Server",this::send);
 public frm_socket_Client(){super("Socket Client - DH + AES-GCM");JPanel p=LabUI.column();LabUI.title(p,"TCP SOCKET CLIENT (DIFFIE-HELLMAN + AES-GCM)");
  p.add(LabUI.row(new JLabel("Server IP:"),txt_host,new JLabel("Port:"),txt_port,btn_connect,btn_disconnect));
  LabUI.field(p,"Thông điệp:",txt_message);p.add(LabUI.row(btn_send));LabUI.field(p,"Nhật ký phía Client:",txt_log);
  lbl_status.setPreferredSize(new Dimension(720,55));p.add(lbl_status);buttons(false);LabUI.finish(this,p);
  addWindowListener(new java.awt.event.WindowAdapter(){public void windowClosing(java.awt.event.WindowEvent e){closed=true;try{if(pending!=null)pending.close();}catch(Exception ignored){}if(channel!=null)disconnect();}});
 }
 private void buttons(boolean connected){btn_connect.setEnabled(!connected);btn_disconnect.setEnabled(connected);btn_send.setEnabled(connected);txt_host.setEnabled(!connected);txt_port.setEnabled(!connected);}
 private void log(String text){txt_log.append(text+"\n");txt_log.setCaretPosition(txt_log.getDocument().getLength());}
 private void connect(){
  final String host=txt_host.getText().trim();final int port;
  try{port=Integer.parseInt(txt_port.getText().trim());if(port<1||port>65535)throw new IllegalArgumentException("Port phải từ 1 đến 65535.");}
  catch(Exception ex){LabUI.error(this,"Port không hợp lệ",ex);return;}
  btn_connect.setEnabled(false);lbl_status.setText("Đang kết nối và trao đổi khóa DH...");
  new SwingWorker<SocketProtocol.Channel,Void>(){
   protected SocketProtocol.Channel doInBackground()throws Exception{
    Socket socket=new Socket();pending=socket;
    try{if(closed)throw new java.io.IOException("Cửa sổ đã đóng.");socket.connect(new InetSocketAddress(host,port),5000);return SocketProtocol.client(socket);}
    catch(Exception ex){socket.close();throw ex;}finally{pending=null;}
   }
   protected void done(){try{SocketProtocol.Channel result=get();if(closed){result.close();return;}channel=result;
    log("Đã kết nối "+host+":"+port+" | vân tay khóa AES = "+channel.keyFingerprint());buttons(true);
    lbl_status.setText("<html>Đã kết nối. "+HistoryDao.tryInsert("Client","CONNECT "+host+":"+port,"SUCCESS")+"</html>");
   }catch(Exception ex){buttons(false);lbl_status.setText("Kết nối thất bại.");HistoryDao.tryInsert("Client","CONNECT","FAIL");if(!closed)LabUI.error(frm_socket_Client.this,"Không kết nối được (Server đã Start chưa?)",ex.getCause() instanceof Exception?(Exception)ex.getCause():ex);}}
  }.execute();
 }
 private void send(){String text=txt_message.getText();if(text.isEmpty()){JOptionPane.showMessageDialog(this,"Hãy nhập thông điệp.");return;}if(channel==null)return;
  SocketProtocol.Channel current=channel;btn_send.setEnabled(false);
  new SwingWorker<String,Void>(){protected String doInBackground()throws Exception{return current.send(text);}
   protected void done(){try{String ciphertext=get();if(!closed){log("Đã gửi ciphertext: "+ciphertext);lbl_status.setText("<html>Đã gửi "+text.length()+" ký tự. "+HistoryDao.tryInsert("Client","SEND","SUCCESS")+"</html>");}}
    catch(Exception ex){HistoryDao.tryInsert("Client","SEND","FAIL");if(!closed)LabUI.error(frm_socket_Client.this,"Gửi thất bại",ex.getCause() instanceof Exception?(Exception)ex.getCause():ex);}
    finally{btn_send.setEnabled(channel!=null&&!closed);}}
  }.execute();
 }
 private void disconnect(){try{if(channel!=null)channel.close();}catch(Exception ignored){}channel=null;buttons(false);log("Đã ngắt kết nối.");lbl_status.setText("<html>Đã ngắt kết nối. "+HistoryDao.tryInsert("Client","DISCONNECT","SUCCESS")+"</html>");}
 public static void main(String[] args){SwingUtilities.invokeLater(()->new frm_socket_Client().setVisible(true));}
}
