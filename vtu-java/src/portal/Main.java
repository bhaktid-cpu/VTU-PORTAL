package portal;
import com.sun.net.httpserver.*;
import portal.model.*;
import portal.service.*;
import portal.exception.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.*;
public class Main {
 static final Path DATA=Path.of(System.getenv().getOrDefault("DATA_FILE","data/students.bin"));
 static Repository<String,Student> students=load();
 static final Map<String,Student> sessions=new HashMap<>();
 static final SecureRandom random=new SecureRandom();
 @SuppressWarnings("unchecked") static Repository<String,Student> load(){if(!Files.exists(DATA))return new Repository<>();try(var in=new ObjectInputStream(Files.newInputStream(DATA))){return (Repository<String,Student>)in.readObject();}catch(Exception e){throw new IllegalStateException("Cannot read student data",e);}}
 static void save() throws IOException {Path parent=DATA.toAbsolutePath().getParent();Files.createDirectories(parent);Path tmp=Files.createTempFile(parent,"students",".tmp");try(var out=new ObjectOutputStream(Files.newOutputStream(tmp))){out.writeObject(students);}Files.move(tmp,DATA,StandardCopyOption.REPLACE_EXISTING);}
 static String token(){byte[] b=new byte[32];random.nextBytes(b);return HexFormat.of().formatHex(b);}
 static String hash(String password,String salt) throws Exception {var spec=new PBEKeySpec(password.toCharArray(),HexFormat.of().parseHex(salt),120000,256);return HexFormat.of().formatHex(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded());}
 static String cookie(HttpExchange e){String c=e.getRequestHeaders().getFirst("Cookie");if(c!=null)for(String p:c.split(";"))if(p.trim().startsWith("sid="))return p.trim().substring(4);return "";}
 static void session(HttpExchange e,Student s){String t=token();sessions.put(t,s);e.getResponseHeaders().add("Set-Cookie","sid="+t+"; Path=/; HttpOnly; SameSite=Strict"+("true".equals(System.getenv("SECURE_COOKIE"))?"; Secure":""));}
 public static void main(String[] args)throws IOException {int port=Integer.parseInt(System.getenv().getOrDefault("PORT","8080"));var server=HttpServer.create(new InetSocketAddress("0.0.0.0",port),0);server.createContext("/",Main::handle);server.start();System.out.println("Open http://localhost:"+port);}
 static Map<String,String> parse(String raw){var m=new HashMap<String,String>();if(raw!=null)for(String p:raw.split("&")){String[] a=p.split("=",2);if(a.length==2)m.put(URLDecoder.decode(a[0],StandardCharsets.UTF_8),URLDecoder.decode(a[1],StandardCharsets.UTF_8));}return m;}
 static String req(Map<String,String> m,String k){String v=m.getOrDefault(k,"").trim();if(v.isEmpty()||v.length()>250)throw new IllegalArgumentException("Enter a valid "+k);return v;}
 static int num(Map<String,String> m,String k){return Integer.valueOf(req(m,k));}
 static int sem(Map<String,String> m){int n=num(m,"semester");if(n<1||n>8)throw new IllegalArgumentException("Semester must be 1–8");return n;}
 static void redirect(HttpExchange e,String path)throws IOException{e.getResponseHeaders().set("Location",path);e.sendResponseHeaders(303,-1);e.close();}
 static synchronized void handle(HttpExchange e)throws IOException {String path=e.getRequestURI().getPath();Student s=sessions.get(cookie(e));String error="";try{
 if(path.equals("/style.css")||path.equals("/app.js")){byte[] b=Files.readAllBytes(Path.of("web"+path));e.getResponseHeaders().set("Content-Type",path.endsWith("css")?"text/css":"text/javascript");e.sendResponseHeaders(200,b.length);e.getResponseBody().write(b);e.close();return;}
 if(e.getRequestMethod().equals("POST")){String origin=e.getRequestHeaders().getFirst("Origin"),host=e.getRequestHeaders().getFirst("Host");if(origin!=null&&!Objects.equals(URI.create(origin).getAuthority(),host))throw new IllegalArgumentException("Invalid request origin");byte[] body=e.getRequestBody().readNBytes(65537);if(body.length>65536)throw new IllegalArgumentException("Request too large");var m=parse(new String(body,StandardCharsets.UTF_8));
 if(path.equals("/register")){String email=req(m,"email").toLowerCase(Locale.ROOT),pw=req(m,"password");if(students.find(email)!=null)throw new IllegalArgumentException("Email already registered");if(pw.length()<8)throw new IllegalArgumentException("Password needs 8 characters");String salt=token();s=new Student(req(m,"name"),req(m,"usn"),email,req(m,"college"),Branch.valueOf(req(m,"branch")),sem(m),salt+":"+hash(pw,salt));students.save(email,s);save();session(e,s);redirect(e,"/");return;}
 if(path.equals("/login")){Student found=students.find(req(m,"email").toLowerCase(Locale.ROOT));if(found==null)throw new IllegalArgumentException("Invalid email or password");String[] h=found.passwordHash.split(":");if(!MessageDigest.isEqual(h[1].getBytes(),hash(req(m,"password"),h[0]).getBytes()))throw new IllegalArgumentException("Invalid email or password");session(e,found);redirect(e,"/");return;}
 if(s==null)throw new IllegalArgumentException("Please sign in");
 switch(path){case "/logout":sessions.remove(cookie(e));redirect(e,"/");return;
 case "/subject":{int id=m.getOrDefault("id","").isBlank()?s.nextId():num(m,"id");if(!m.getOrDefault("id","").isBlank()&&s.subjects.find(id)==null)throw new IllegalArgumentException("Subject not found");var sub=new Subject(id,sem(m),req(m,"code"),req(m,"name"),num(m,"credits"),Double.parseDouble(req(m,"marks")),Double.parseDouble(req(m,"max")));s.subjects.save(id,sub);break;}
 case "/delete-subject":s.subjects.remove(num(m,"id"));break;
 case "/backlog":{int attempts=num(m,"attempts");if(attempts<1)throw new IllegalArgumentException("Attempts must be positive");int id=s.nextId();s.backlogs.save(id,new Backlog(id,sem(m),req(m,"code"),req(m,"name"),attempts));break;}
 case "/toggle":{var b=s.backlogs.find(num(m,"id"));if(b==null)throw new IllegalArgumentException("Backlog not found");b.status=b.status==Backlog.Status.PENDING?Backlog.Status.CLEARED:Backlog.Status.PENDING;break;}
 case "/attempt":{var b=s.backlogs.find(num(m,"id"));if(b==null)throw new IllegalArgumentException("Backlog not found");b.attempts++;break;}
 case "/delete-backlog":s.backlogs.remove(num(m,"id"));break;
 default:throw new IllegalArgumentException("Unknown action");}save();redirect(e,path.contains("backlog")||path.equals("/toggle")||path.equals("/attempt")?"/backlogs":"/semesters");return;}
 }catch(InvalidMarksException|IllegalArgumentException ex){error=ex.getMessage();}catch(Exception ex){ex.printStackTrace();error="Unable to complete request.";}
 String html;try{html=Views.page(s,path,parse(e.getRequestURI().getRawQuery()),error);}catch(InterruptedException ex){Thread.currentThread().interrupt();html="Report interrupted";}byte[] bytes=html.getBytes(StandardCharsets.UTF_8);e.getResponseHeaders().set("Content-Type","text/html; charset=utf-8");e.getResponseHeaders().set("Cache-Control","no-store");e.sendResponseHeaders(200,bytes.length);try(var out=e.getResponseBody()){out.write(bytes);}finally{e.close();}}
}
