package com.college.stock.security;
import java.time.*; import java.util.concurrent.ConcurrentHashMap; import org.springframework.stereotype.Service;
@Service public class LoginAttemptService {
 private record Attempts(int count,Instant since){} private final ConcurrentHashMap<String,Attempts> attempts=new ConcurrentHashMap<>();
 public boolean isBlocked(String key){Attempts a=attempts.get(key);if(a==null)return false;if(a.since().isBefore(Instant.now().minus(Duration.ofMinutes(15)))){attempts.remove(key);return false;}return a.count()>=5;}
 public void failure(String key){attempts.compute(key,(k,a)->a==null||a.since().isBefore(Instant.now().minus(Duration.ofMinutes(15)))?new Attempts(1,Instant.now()):new Attempts(a.count()+1,a.since()));}
 public void success(String key){attempts.remove(key);}
}
