package com.example.filesharing.security;

import java.io.IOException;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;                 // ✅ JAKARTA
import jakarta.servlet.ServletException;            // ✅ JAKARTA
import jakarta.servlet.http.HttpServletRequest;     // ✅ JAKARTA
import jakarta.servlet.http.HttpServletResponse;    // ✅ JAKARTA

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

  private final JwtTokenProvider jwt;
  private final UserDetailsService uds;

  public JwtAuthFilter(JwtTokenProvider jwt, UserDetailsService uds) {
    this.jwt = jwt; this.uds = uds;
  }

  @Override
  protected void doFilterInternal(HttpServletRequest request,
                                  HttpServletResponse response,
                                  FilterChain chain)
      throws ServletException, IOException {

    String header = request.getHeader(HttpHeaders.AUTHORIZATION);
    if (header != null && header.startsWith("Bearer ")) {
      String token = header.substring(7);
      if (jwt.validate(token) && SecurityContextHolder.getContext().getAuthentication() == null) {
        String username = jwt.getUsername(token);
        UserDetails user = uds.loadUserByUsername(username);

        var auth = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
        auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(auth);
      }
    }
    chain.doFilter(request, response);
  }
}
