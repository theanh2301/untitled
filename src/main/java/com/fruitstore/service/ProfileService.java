package com.fruitstore.service;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.math.BigDecimal;
@Service @Transactional
public class ProfileService {
 private final DemoData d;
 public ProfileService(DemoData d){this.d=d;}
 public Object profile(Map<String,String> changes){var u=d.user("BUYER");
  if(changes.containsKey("name"))u.fullName=changes.get("name");
  if(changes.containsKey("email"))u.email=changes.get("email");
  if(changes.containsKey("phone"))u.phone=changes.get("phone");
  if(changes.containsKey("address"))u.address=changes.get("address");
  Map<String,Object> m=new LinkedHashMap<>();m.put("id",u.id);m.put("name",u.fullName);m.put("email",u.email);
  m.put("phone",u.phone);m.put("address",u.address);return m;}
}
