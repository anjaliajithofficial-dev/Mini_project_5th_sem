package com.college.stock.util;
import java.util.*;

/** Integer proportional split using the largest remainder method. */
public final class AllocationUtil {
 private AllocationUtil() {}
 public static Map<Integer,Integer> distribute(int total, Map<Integer,Integer> requested){
  if(total<0)throw new IllegalArgumentException("Total must not be negative");
  Map<Integer,Integer> result=new LinkedHashMap<>();int sum=requested.values().stream().mapToInt(v->Math.max(0,v)).sum();
  if(sum==0||total==0){requested.keySet().forEach(k->result.put(k,0));return result;}
  int assigned=0;Map<Integer,Double> remainders=new HashMap<>();
  for(var e:requested.entrySet()){double exact=(double)total*Math.max(0,e.getValue())/sum;int base=(int)Math.floor(exact);result.put(e.getKey(),base);remainders.put(e.getKey(),exact-base);assigned+=base;}
  List<Integer> keys=new ArrayList<>(requested.keySet());keys.sort(Comparator.<Integer>comparingDouble(remainders::get).reversed().thenComparingInt(k->k));
  for(int i=0;i<total-assigned;i++){Integer key=keys.get(i%keys.size());result.put(key,result.get(key)+1);}return result;
 }
}
