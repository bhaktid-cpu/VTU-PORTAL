package portal.model;
import java.io.Serializable;
import portal.exception.InvalidMarksException;
public class Subject implements Serializable {
 public final int id,semester,credits; public final String code,name; private final double marks,max;
 public Subject(int id,int semester,String code,String name,int credits,double marks,double max) throws InvalidMarksException {
 if(!Double.isFinite(marks)||!Double.isFinite(max)||max<=0||marks<0||marks>max||credits<1||credits>30||semester<1||semester>8)throw new InvalidMarksException("Check marks, maximum, credits and semester.");
 this.id=id;this.semester=semester;this.code=code;this.name=name;this.credits=credits;this.marks=marks;this.max=max;
 }
 public double marks(){return marks;} public double max(){return max;} public Grade grade(){return Grade.from(marks/max*100);}
}
