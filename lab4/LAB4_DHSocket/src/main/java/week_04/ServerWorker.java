package week_04;
import java.net.*;
import java.util.function.Consumer;
/** Server nền: đóng cả socket đang phục vụ khi Stop, cho phép mở lại cổng. */
public final class ServerWorker {
 private final int port;private final Consumer<String> log;
 private ServerSocket listener;private Socket active;private volatile boolean running;
 public ServerWorker(int port,Consumer<String> log){this.port=port;this.log=log;}
 public synchronized void start()throws Exception{
  if(running)throw new IllegalStateException("Server đang chạy.");
  listener=new ServerSocket(port);running=true;
  Thread t=new Thread(this::loop,"lab4-server-"+port);t.setDaemon(true);t.start();
  log.accept("Server đang nghe cổng "+listener.getLocalPort()+". Chờ client...");
 }
 public synchronized int getPort(){return listener.getLocalPort();}
 public boolean isRunning(){return running;}
 public synchronized void stop(){running=false;
  try{if(active!=null)active.close();}catch(Exception ignored){}
  try{if(listener!=null)listener.close();}catch(Exception ignored){}
 }
 private void loop(){try{
  while(running){
   try(Socket socket=listener.accept()){
    synchronized(this){if(!running)break;active=socket;}
    try(SocketProtocol.Channel ch=SocketProtocol.server(socket)){
     log.accept("Client kết nối: "+socket.getRemoteSocketAddress()+" | vân tay khóa AES = "+ch.keyFingerprint());
     HistoryDao.tryInsert("Server","ACCEPT "+socket.getRemoteSocketAddress(),"SUCCESS");
     while(running){String plain=ch.receive();log.accept("Ciphertext: "+ch.lastCiphertext);log.accept("Plaintext : "+plain);HistoryDao.tryInsert("Server","RECEIVE","SUCCESS");}
    }
   }catch(java.io.EOFException ex){if(running){log.accept("Client đã ngắt kết nối.");HistoryDao.tryInsert("Server","CLIENT_DISCONNECT","SUCCESS");}}
   catch(Exception ex){if(running){log.accept("Lỗi: "+ex.getMessage());HistoryDao.tryInsert("Server","RECEIVE","FAIL");}}
   finally{synchronized(this){active=null;}}
  }
 }finally{running=false;log.accept("Server đã dừng.");}}
}
