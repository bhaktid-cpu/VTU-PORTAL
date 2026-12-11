package portal.service;
import portal.model.Subject;
import java.util.List;
public class CGPACalculator extends AcademicResult {
 @Override public double calculate(List<Subject> subjects){return ResultCalculator.weighted(subjects);}
 public double percentage(double cgpa){return Math.max(0,(cgpa-.75)*10);}
}
