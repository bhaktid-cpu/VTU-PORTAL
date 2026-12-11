package portal.model;
import java.io.Serializable;
public abstract class Person implements Serializable {
 private final String name;
 protected Person(String name){this.name=name;}
 public String getName(){return name;}
 public abstract String role();
}
