package portal.service;
import portal.model.Subject;
import java.util.List;
public abstract class AcademicResult implements ResultCalculator {
 public double calculate(List<Subject> subjects,int semester){return calculate(subjects.stream().filter(s->s.semester==semester).toList());}
}
