package com.example.journalApp.controller;

import com.example.journalApp.dto.UserDTO;
import com.example.journalApp.entity.User;
import com.example.journalApp.service.UserDetailsServiceImpl;
import com.example.journalApp.service.UserService;
import com.example.journalApp.utilis.JwtUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/public")
@Tag(name= "Public APIs")
@Slf4j

public class PublicController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;
    @Autowired
    private UserService userService;


    @Autowired
    private JwtUtil jwtUtil;
    @GetMapping("/health-check")
    public String healthCheck(){
        return "ok";
    }

 @PostMapping("/signup")
    public void signup(@RequestBody UserDTO user){
        User newUser = new User();
     newUser.setEmail(user.getEmail());
     newUser.setUserName(user.getUserName());
     newUser.setPassword(user.getPassword());
     newUser.setSentimentAnalysis(user.isSentimentAnalysis());
       userService.saveNewUser(newUser);
 }
 @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody User user) {
     try {
         authenticationManager.authenticate(
                 new UsernamePasswordAuthenticationToken(user.getUserName(), user.getPassword()));
         UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUserName());
         String jwt = jwtUtil.generateToken(userDetails.getUsername());
         return new ResponseEntity<>(jwt, HttpStatus.OK);
     }catch (Exception e){
         log.error("Exception occured while createAuthenticationToken" ,e);
         return new ResponseEntity<>("Incorrect username or password", HttpStatus.BAD_REQUEST);

     }
 }


}
