package com.example.demo.auth.service;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

import com.example.demo.dto.APIResponse;
import com.example.demo.dto.UserRequest;
import com.example.demo.entity.User;
import com.example.demo.entity.UserToken;
import com.example.demo.exception.CustomException;
import com.example.demo.repo.UserRepo;
import com.example.demo.repo.UserTokenRepo;
import com.example.demo.security.JwtService;

import jakarta.transaction.Transactional;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepo userRepo;
    private final UserTokenRepo tokenRepo;

    public AuthService(AuthenticationManager authenticationManager, JwtService jwtService,
                       UserRepo userRepo, UserTokenRepo tokenRepo) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userRepo = userRepo;
        this.tokenRepo = tokenRepo;
    }
    APIResponse response = new APIResponse();


    /**
     * Authenticate user, generate token and store it in DB.
     */
    @Transactional
    public ResponseEntity<APIResponse> login(UserRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        User user = userRepo.findByEmail(request.getEmail());
        if (user == null) {
            throw new CustomException("Invalid email or user not found");
        }

        String token = jwtService.generateToken(user);

        // Store or update token
        tokenRepo.deleteByUserId(user.getId());
        tokenRepo.save(new UserToken(user.getId(), token));

        response.setStatusCode(HttpStatus.OK.value());
        response.setIsError(false);
        response.setResult(token);

        return ResponseEntity.ok(response);
    }

    /**
     * Refresh the token when expired.
     */
    @Transactional
    public ResponseEntity<APIResponse> refreshToken(String oldToken) {

        if (!jwtService.isTokenExpired(oldToken)) {
            throw new CustomException("Token is not expired yet. No need to refresh.");
        }

        Long userId = jwtService.extractUserId(oldToken);

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new CustomException("User not found"));

        String newToken = jwtService.generateToken(user);

        tokenRepo.deleteByUserId(userId);
        tokenRepo.save(new UserToken(userId, newToken));

        response.setStatusCode(HttpStatus.OK.value());
        response.setIsError(false);
        response.setResult(newToken);

        return ResponseEntity.ok(response);
    }
}

