package portal.model;
import java.io.Serializable;
public class Backlog implements Serializable {
 public enum Status { PENDING,CLEARED }
 public final int id,semester; public final String code,name; public int attempts; public Status status=Status.PENDING;
 public Backlog(int id,int semester,String code,String name,int attempts){this.id=id;this.semester=semester;this.code=code;this.name=name;this.attempts=attempts;}
}
