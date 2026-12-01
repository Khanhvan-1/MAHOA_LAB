package week_04;
import java.util.*;
import java.util.concurrent.*;
import java.net.*;
import java.io.*;

public final class Lab4SelfTest {
 private static int checks;
 interface Action{void run()throws Exception;}
 static void check(boolean ok,String name){if(!ok)throw new AssertionError(name);checks++;}
 static void fails(Action a,String name)throws Exception{try{a.run();}catch(Exception ex){checks++;return;}throw new AssertionError(name);}
 public static void main(String[] args)throws Exception{
  var a=CryptoUtil.generateDhKeyPair();var b=CryptoUtil.generateDhKeyPair(a.getPublic());
  var sa=CryptoUtil.sharedSecret(a.getPrivate(),b.getPublic());var sb=CryptoUtil.sharedSecret(b.getPrivate(),a.getPublic());
  check(Arrays.equals(sa,sb),"DH secrets equal");check(sa.length==256,"DH 2048-bit secret");
  check(CryptoUtil.fingerprint(sa).equals(CryptoUtil.fingerprint(sb)),"fingerprints equal");
  check(Arrays.equals(CryptoUtil.deriveDesKey(sa),CryptoUtil.deriveDesKey(sb)),"DES keys equal");
  check(Arrays.equals(CryptoUtil.deriveAesKey(sa),CryptoUtil.deriveAesKey(sb)),"AES keys equal");
  check(CryptoUtil.importPublicKey(a.getPublic().getEncoded()).equals(a.getPublic()),"public key import");
  String key=CryptoUtil.toHex(CryptoUtil.deriveDesKey(sa));check(key.length()==16,"DES HEX length");
  for(String plain:new String[]{"","HELLO LAB4","Xin chào Việt Nam\nDòng thứ hai","abc".repeat(2000)}){
   String cipher=CryptoUtil.encryptDes(plain,key);check(CryptoUtil.decryptDes(cipher,key).equals(plain),"DES UTF8 roundtrip");
   String aes=CryptoUtil.encryptAesGcm(plain,CryptoUtil.deriveAesKey(sa));check(CryptoUtil.decryptAesGcm(aes,CryptoUtil.deriveAesKey(sb)).equals(plain),"AES UTF8 roundtrip");
  }
  fails(()->CryptoUtil.encryptDes("test","123"),"odd HEX");fails(()->CryptoUtil.encryptDes("test","GG".repeat(8)),"invalid HEX");
  fails(()->CryptoUtil.encryptDes("test","ABCD"),"short key");fails(()->CryptoUtil.decryptDes("?",key),"invalid Base64");
  String aes=CryptoUtil.encryptAesGcm("integrity",CryptoUtil.deriveAesKey(sa));byte[] data=CryptoUtil.fromBase64(aes);data[data.length-1]^=1;
  fails(()->CryptoUtil.decryptAesGcm(CryptoUtil.toBase64(data),CryptoUtil.deriveAesKey(sa)),"GCM tampering rejected");
  fails(()->CryptoUtil.decryptAesGcm(aes,new byte[16]),"GCM wrong key rejected");
  check(!CryptoUtil.encryptDes("random",key).equals(CryptoUtil.encryptDes("random",key)),"DES random IV");
  check(!CryptoUtil.encryptAesGcm("random",new byte[16]).equals(CryptoUtil.encryptAesGcm("random",new byte[16])),"GCM random nonce");
  ExecutorService pool=Executors.newSingleThreadExecutor();
  try(ServerSocket listener=new ServerSocket(0)){
   Future<String> future=pool.submit(()->{try(Socket socket=listener.accept();SocketProtocol.Channel ch=SocketProtocol.server(socket)){
    String fp=ch.keyFingerprint();check(ch.receive().equals("Xin chào\nLAB4"),"socket message 1");
    check(ch.receive().equals("second"),"socket message 2");ch.send("ACK");return fp;
   }});
   try(Socket socket=new Socket("127.0.0.1",listener.getLocalPort());SocketProtocol.Channel ch=SocketProtocol.client(socket)){
    socket.setSoTimeout(5000);ch.send("Xin chào\nLAB4");ch.send("second");check(ch.receive().equals("ACK"),"socket reply");
    check(ch.keyFingerprint().equals(future.get(5,TimeUnit.SECONDS)),"socket fingerprints equal");
    fails(()->ch.send("x".repeat(16001)),"oversize message rejected");
   }
  }finally{pool.shutdownNow();}
  BlockingQueue<String> logs=new LinkedBlockingQueue<>();ServerWorker worker=new ServerWorker(0,logs::add);worker.start();int port=worker.getPort();
  String first;
  try(Socket socket=new Socket("127.0.0.1",port);SocketProtocol.Channel ch=SocketProtocol.client(socket)){
   first=ch.keyFingerprint();ch.send("worker-first");awaitLog(logs,"Plaintext : worker-first");check(true,"worker receive");
  }
  awaitLog(logs,"Client đã ngắt kết nối.");
  try(Socket socket=new Socket("127.0.0.1",port);SocketProtocol.Channel ch=SocketProtocol.client(socket)){
   check(!first.equals(ch.keyFingerprint()),"reconnect creates new session key");
   ch.send("worker-second");awaitLog(logs,"Plaintext : worker-second");worker.stop();
   socket.setSoTimeout(3000);fails(ch::receive,"Stop closes active client");
  }finally{worker.stop();}
  awaitLog(logs,"Server đã dừng.");check(!worker.isRunning(),"server stopped");
  try(ServerSocket rebound=new ServerSocket(port)){check(true,"port reusable after Stop");}
  System.out.println("PASS: "+checks+" checks - DH, DES, AES-GCM, TCP, reconnect and Stop.");
 }
 static void awaitLog(BlockingQueue<String> logs,String expected)throws Exception{
  long end=System.nanoTime()+TimeUnit.SECONDS.toNanos(8);
  while(System.nanoTime()<end){String s=logs.poll(100,TimeUnit.MILLISECONDS);if(s!=null&&s.contains(expected))return;}
  throw new AssertionError("Missing log: "+expected);
 }
}
