package portal.service;
import portal.model.Subject;
import java.util.List;
public interface ResultCalculator {
 double calculate(List<Subject> subjects);
 default int credits(List<Subject> subjects){int n=0;for(Subject s:subjects)n+=s.credits;return n;}
 static double weighted(List<Subject> subjects){int credits=0,points=0;for(Subject s:subjects){credits+=s.credits;points+=s.credits*s.grade().point;}return credits==0?0:(double)points/credits;}
}
