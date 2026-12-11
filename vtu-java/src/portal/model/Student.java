package portal.model;
import portal.service.Repository;
public class Student extends Person {
 public final String usn,email,college,passwordHash; public final Branch branch; public final int semester;
 public final Repository<Integer,Subject> subjects=new Repository<>();
 public final Repository<Integer,Backlog> backlogs=new Repository<>();
 private int nextId=1;
 public Student(String name,String usn,String email,String college,Branch branch,int semester,String passwordHash){super(name);this.usn=usn;this.email=email;this.college=college;this.branch=branch;this.semester=semester;this.passwordHash=passwordHash;}
 public String role(){return "Student";}
 public int nextId(){return nextId++;}
}
