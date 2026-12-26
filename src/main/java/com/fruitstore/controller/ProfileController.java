package com.fruitstore.controller;
import com.fruitstore.service.ProfileService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.context.annotation.Profile;
import java.util.Map;
@RestController @RequestMapping("/api") @Profile("demo")
public class ProfileController {
 private final ProfileService s;
 public ProfileController(ProfileService s){this.s=s;}
 @GetMapping("/me") public Object me(){return Map.of("user",s.profile(Map.of()),"role","buyer");}
 @PatchMapping("/me") public Object profile(@RequestBody Map<String,String>b){return s.profile(b);}
}
