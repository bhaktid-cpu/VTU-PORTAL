package portal.model;
public enum Grade {
 O(90,10), A_PLUS(80,9), A(70,8), B_PLUS(60,7), B(55,6), C(50,5), P(40,4), F(0,0);
 public final int minimum, point;
 Grade(int minimum,int point){this.minimum=minimum;this.point=point;}
 public static Grade from(double percentage){for(Grade g:values()) if(percentage>=g.minimum)return g; return F;}
 public String toString(){return name().replace("_PLUS","+");}
}
