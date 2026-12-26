package com.fruitstore.controller;
import com.fruitstore.service.SettingsService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.context.annotation.Profile;
import java.util.Map;
@RestController @RequestMapping("/api") @Profile("demo")
public class SettingsController {
 private final SettingsService s;
 public SettingsController(SettingsService s){this.s=s;}
 @GetMapping("/me/settings") public Object settings(){return s.settings(Map.of());}
 @PatchMapping("/me/settings") public Object settings(@RequestBody Map<String,Boolean>b){return s.settings(b);}
}
