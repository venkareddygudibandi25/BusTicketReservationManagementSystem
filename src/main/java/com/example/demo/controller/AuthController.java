package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.auth.service.AuthService;
import com.example.demo.dto.APIResponse;
import com.example.demo.dto.UserRequest;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "Auth Controller", description = "Handles user login, registration, and JWT authentication")
@RequestMapping("/auth")
public class AuthController {
	@Autowired
	private AuthService authService;
	
	
    @PostMapping("/login")
	public ResponseEntity<APIResponse> login(@RequestBody UserRequest request){
    	return authService.login(request);
		
	}
    @PostMapping("/refresh")
    public ResponseEntity<APIResponse> refresh(@RequestHeader("Authorization") String bearerToken) {
        String oldToken = bearerToken.replace("Bearer ", "");
        return authService.refreshToken(oldToken);
    }
}
