package com.fruitstore.controller;
import com.fruitstore.service.ProfileService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.Map;
@RestController @RequestMapping("/api")
public class ProfileController {
 private final ProfileService s;
 public ProfileController(ProfileService s){this.s=s;}
 @GetMapping("/me") public Object me(){var user=(Map<String,Object>)s.profile(Map.of());return Map.of("user",user,"role",user.get("role"));}
 @PatchMapping("/me") public Object profile(@RequestBody Map<String,String>b){return s.profile(b);}
}
