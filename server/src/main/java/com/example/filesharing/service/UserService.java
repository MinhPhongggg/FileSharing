package com.example.filesharing.service;


import com.example.filesharing.model.UserEntity;
import com.example.filesharing.repository.UserRepository;

import org.springframework.context.annotation.Bean;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
public class UserService implements UserDetailsService {
private final UserRepository repo; 

private final PasswordEncoder encoder;
public UserService(UserRepository repo, PasswordEncoder encoder){ this.repo=repo; this.encoder=encoder; }


@Override
public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
UserEntity u = repo.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("Not found"));
return org.springframework.security.core.userdetails.User
.withUsername(u.getEmail())
.password(u.getPasswordHash())
.authorities("USER").build();
}


public UserEntity register(String email, String rawPassword, String displayName){
if (repo.existsByEmail(email)) throw new IllegalArgumentException("Email đã tồn tại");
UserEntity u = new UserEntity();
u.setEmail(email); u.setDisplayName(displayName); u.setPasswordHash(encoder.encode(rawPassword));
return repo.save(u);
}
}