package portal.service;
import portal.model.Subject;
import java.util.List;
public class ReportGenerator extends Thread {
 private final List<Subject> subjects; private final int semester; public double sgpa; public int credits,count;
 public ReportGenerator(List<Subject> subjects,int semester){super("semester-"+semester);this.subjects=subjects;this.semester=semester;}
 @Override public void run(){var list=subjects.stream().filter(s->s.semester==semester).toList();count=list.size();ResultCalculator calculator=new SGPACalculator();sgpa=calculator.calculate(list);credits=calculator.credits(list);}
 public static ReportGenerator[] generate(List<Subject> subjects) throws InterruptedException {ReportGenerator[] reports=new ReportGenerator[8];for(int i=0;i<8;i++){reports[i]=new ReportGenerator(subjects,i+1);reports[i].start();}for(var r:reports)r.join();return reports;}
}
