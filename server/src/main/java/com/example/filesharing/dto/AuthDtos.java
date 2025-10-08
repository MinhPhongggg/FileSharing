package com.example.filesharing.dto;


public class AuthDtos {
public static class RegisterRequest {
public String email; public String password; public String displayName;
}
public static class LoginRequest {
public String email; public String password;
}
public static class AuthResponse {
public String token; public String email; public String displayName;
public AuthResponse(String t, String e, String d){this.token=t;this.email=e;this.displayName=d;}
}
}