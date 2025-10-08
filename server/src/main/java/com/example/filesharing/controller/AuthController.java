package com.example.filesharing.controller;


import com.example.filesharing.dto.AuthDtos.*;
import com.example.filesharing.model.UserEntity;
import com.example.filesharing.security.JwtTokenProvider;
import com.example.filesharing.service.UserService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/auth")
public class AuthController {
private final UserService users; private final AuthenticationManager authManager; private final JwtTokenProvider jwt;
public AuthController(UserService users, AuthenticationManager authManager, JwtTokenProvider jwt){this.users=users; this.authManager=authManager; this.jwt=jwt;}


@PostMapping("/register")
public UserEntity register(@RequestBody RegisterRequest req){
return users.register(req.email, req.password, req.displayName);
}


@PostMapping("/login")
public AuthResponse login(@RequestBody LoginRequest req){
Authentication auth = authManager.authenticate(new UsernamePasswordAuthenticationToken(req.email, req.password));
SecurityContextHolder.getContext().setAuthentication(auth);
String token = jwt.generateToken(req.email);
var u = users.loadUserByUsername(req.email);
return new AuthResponse(token, req.email, req.email);
}


@GetMapping("/me")
public String me(){ return SecurityContextHolder.getContext().getAuthentication().getName(); }
}