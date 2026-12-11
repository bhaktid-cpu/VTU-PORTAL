package portal.service;
import portal.model.Subject;
import java.util.List;
public class SGPACalculator extends AcademicResult {
 @Override public double calculate(List<Subject> subjects){return ResultCalculator.weighted(subjects);}
}
