package com.fruitstore.service;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.math.BigDecimal;
@Service @Transactional
public class ProfileService {
 private final DemoData d;
 public ProfileService(DemoData d){this.d=d;}
 public Object profile(Map<String,String> changes){var u=d.currentUser();
  if(changes.containsKey("name"))u.fullName=changes.get("name");
  if(changes.containsKey("email")){
   String email=Objects.toString(changes.get("email"),"").trim().toLowerCase(Locale.ROOT);
   if(email.isBlank()||email.length()>150||!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))throw d.bad();
   long duplicates=d.em.createQuery("select count(u) from User u where lower(u.email)=:email and u.id<>:id",Long.class).setParameter("email",email).setParameter("id",u.id).getSingleResult();
   if(duplicates>0)throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT,"Email đã được sử dụng");
   u.email=email;
  }
  if(changes.containsKey("phone"))u.phone=changes.get("phone");
  if(changes.containsKey("address"))u.address=changes.get("address");
  Map<String,Object> m=new LinkedHashMap<>();m.put("id",u.id);m.put("name",u.fullName);m.put("email",u.email);m.put("role",u.role.name);
  m.put("phone",u.phone);m.put("address",u.address);return m;}
}
