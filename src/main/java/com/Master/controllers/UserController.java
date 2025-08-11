package com.Master.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.Master.models.Users;
import com.Master.service.UserService;

@RestController

@RequestMapping("api/user")
public class UserController {
    
    @Autowired
    private UserService userService;
//    @PostMapping("/signup")
//    public ResponseEntity<Users> Register(@RequestBody Users users)
//    {
//        Users savedUser=userService.registerUser(users);
//        return ResponseEntity.status(HttpStatus.CREATED).body(savedUser);
//    }

 @GetMapping("/findByEmail")
    public ResponseEntity<Users> getUserByEmail(@RequestParam("email") String email) {
         System.out.println(email);
        Users users = userService.getByEmail(email);
        return ResponseEntity.ok(users);
    }
 
 @GetMapping("/findByUsername")
 public ResponseEntity<Users> getUserByName(@RequestParam("username") String name) {
     Users users = userService.findByUsername(name);
     return ResponseEntity.ok(users);
 }
 
 @GetMapping("/searchByUsername")
 public ResponseEntity<List<Users>> searchUsers(@RequestParam("username") String username) {
     List<Users> users = userService.searchUsersByUsername(username);
     return ResponseEntity.ok(users);
 }
}
