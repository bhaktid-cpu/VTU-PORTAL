package portal.service;
import java.io.Serializable;
import java.util.*;
public class Repository<K,V> implements Serializable {
 private final Map<K,V> data=new LinkedHashMap<>();
 public void save(K key,V value){data.put(key,value);} public V find(K key){return data.get(key);} public void remove(K key){data.remove(key);} public List<V> all(){return new ArrayList<>(data.values());}
}
