package com.fruitstore.controller;
import com.fruitstore.service.FollowService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.context.annotation.Profile;
import java.util.Map;
@RestController @RequestMapping("/api") @Profile("demo")
public class FollowController {
 private final FollowService s;
 public FollowController(FollowService s){this.s=s;}
 @PutMapping("/shops/{id}/follow") public Object follow(@PathVariable int id){return s.follow(id,true);}
 @DeleteMapping("/shops/{id}/follow") public Object unfollow(@PathVariable int id){return s.follow(id,false);}
}
