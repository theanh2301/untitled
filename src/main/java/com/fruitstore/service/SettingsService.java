package com.fruitstore.service;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.math.BigDecimal;
@Service @Transactional
public class SettingsService {
 private final DemoData d;
 public SettingsService(DemoData d){this.d=d;}
 public Object settings(Map<String,Boolean> changes){var s=d.state();
  if(changes.containsKey("orderUpdates"))s.orderUpdates=Boolean.TRUE.equals(changes.get("orderUpdates"));
  if(changes.containsKey("promotions"))s.promotions=Boolean.TRUE.equals(changes.get("promotions"));
  if(changes.containsKey("emailUpdates"))s.emailUpdates=Boolean.TRUE.equals(changes.get("emailUpdates"));
  return Map.of("orderUpdates",s.orderUpdates,"promotions",s.promotions,"emailUpdates",s.emailUpdates);}
}
