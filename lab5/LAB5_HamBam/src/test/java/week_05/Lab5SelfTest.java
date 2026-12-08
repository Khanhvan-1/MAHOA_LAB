package week_05;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

public final class Lab5SelfTest {
 private static int checks;
 interface Action{void run()throws Exception;}
 static void check(boolean ok,String name){if(!ok)throw new AssertionError(name);checks++;}
 static void fails(Action a,String name)throws Exception{try{a.run();}catch(Exception ex){checks++;return;}throw new AssertionError(name);}
 public static void main(String[] args)throws Exception{
  // 5.1 - 5.2: giá trị chuẩn
  check(MD5Util.md5("abc").equals("900150983cd24fb0d6963f7d28e17f72"),"MD5(abc)");
  check(MD5Util.md5("").equals("d41d8cd98f00b204e9800998ecf8427e"),"MD5(\"\")");
  check(SHAUtil.sha1("abc").equals("a9993e364706816aba3e25717850c26c9cd0d89d"),"SHA-1(abc)");
  check(SHAUtil.sha256("abc").equals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"),"SHA-256(abc)");
  check(SHAUtil.sha512("abc").startsWith("ddaf35a193617aba")&&SHAUtil.sha512("abc").length()==128,"SHA-512(abc)");
  check(!MD5Util.md5("abc").equals(MD5Util.md5("abd")),"avalanche");
  check(MD5Util.md5("x".repeat(5000)).length()==32,"MD5 fixed length");
  check(SHAUtil.sha256("Xin chào Việt Nam").length()==64,"UTF-8 text");
  // 5.3: tệp
  Path dir=Files.createTempDirectory("lab5");Path f=dir.resolve("hopdong.txt");
  Files.writeString(f,"Hợp đồng số 01/2026. Bên A trả cho bên B 10.000.000 đồng.",StandardCharsets.UTF_8);
  check(FileHashUtil.sha256(f).equals(SHAUtil.sha256(Files.readString(f,StandardCharsets.UTF_8))),"file hash = text hash");
  fails(()->FileHashUtil.verify(f),"verify without sidecar");
  Path side=FileHashUtil.saveHash(f);check(Files.readString(side).startsWith(FileHashUtil.sha256(f)),"sidecar format");
  check(FileHashUtil.verify(f),"MATCH");
  Files.writeString(f,"Hợp đồng số 01/2026. Bên A trả cho bên B 90.000.000 đồng.",StandardCharsets.UTF_8);
  check(!FileHashUtil.verify(f),"MISMATCH");
  Files.writeString(f,"Hợp đồng số 01/2026. Bên A trả cho bên B 10.000.000 đồng.",StandardCharsets.UTF_8);
  check(FileHashUtil.verify(f),"MATCH again");
  Files.delete(side);Files.delete(f);Files.delete(dir);
  // 5.4: X.509
  var cert=SSLUtil.generate("lab5.local","Truong Dai hoc","Khoa CNTT","Ho Chi Minh","Ho Chi Minh","vn");
  check(cert.getSigAlgName().equals("SHA256withRSA"),"sig alg");
  check(cert.getSubjectX500Principal().equals(cert.getIssuerX500Principal()),"self-signed");
  check(cert.getSubjectX500Principal().getName().contains("CN=lab5.local")&&cert.getSubjectX500Principal().getName().contains("C=VN"),"subject");
  cert.verify(cert.getPublicKey());cert.checkValidity();checks++;
  String pem=SSLUtil.toPem(cert);check(pem.startsWith("-----BEGIN CERTIFICATE-----\n")&&pem.endsWith("-----END CERTIFICATE-----\n"),"PEM");
  var parsed=(java.security.cert.X509Certificate)java.security.cert.CertificateFactory.getInstance("X.509")
   .generateCertificate(new java.io.ByteArrayInputStream(pem.getBytes(StandardCharsets.US_ASCII)));
  check(parsed.equals(cert),"PEM parse");check(SSLUtil.fingerprint(cert).length()==64,"fingerprint");
  fails(()->SSLUtil.generate(" ","","","","",""),"blank CN");fails(()->SSLUtil.generate("a","","","","","VNM"),"bad country");
  // 5.5: BCrypt
  String h1=BCryptUtil.hash("MatKhau@123"),h2=BCryptUtil.hash("MatKhau@123");
  check(h1.length()==60&&h1.startsWith("$2a$12$"),"bcrypt format");check(!h1.equals(h2),"random salt");
  check(BCryptUtil.verify("MatKhau@123",h1)&&BCryptUtil.verify("MatKhau@123",h2),"verify ok");
  check(!BCryptUtil.verify("MatKhau@124",h1),"verify wrong");
  fails(()->BCryptUtil.hash("123"),"short password");fails(()->BCryptUtil.verify("x","abc"),"invalid hash");
  // Chưa kết nối SQL
  check(HistoryDao.tryInsertDigest("MD5","TEXT",null,"x").contains("Chưa kết nối"),"no SQL config");
  System.out.println("LAB5 self-test: "+checks+" checks passed");
 }
}
