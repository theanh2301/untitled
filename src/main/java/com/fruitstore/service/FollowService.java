package com.fruitstore.service;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.math.BigDecimal;
@Service @Transactional
public class FollowService {
 private final DemoData d;
 public FollowService(DemoData d){this.d=d;}
 public Object follow(int id,boolean on){if(d.em.find(com.fruitstore.entity.User.class,id)==null)throw d.missing();
  if(on)d.state().following.add(id);else d.state().following.remove(id);return Map.of("following",on);}
}
