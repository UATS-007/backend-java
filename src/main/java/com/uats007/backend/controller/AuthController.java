package com.uats007.backend.controller;

import com.uats007.backend.entity.User;
import com.uats007.backend.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping(value = "/auth/google", produces = "application/json")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(
            summary = "Sign in with Google",
            description = "Verifies Google ID token and returns the existing user.")
    @ApiResponse(responseCode = "200", description = "User signed in")
    @ApiResponse(responseCode = "401", description = "Invalid Google token")
    @ApiResponse(responseCode = "404", description = "You are not registered. Please sign up.")
    @ApiResponse(responseCode = "500", description = "Could not verify token with Google")
    @PostMapping("/sign-in")
    public User signIn(@RequestBody Map<String, String> request) {
        return authService.userLogin(request.get("idToken"));
    }

    @Operation(
            summary = "Sign up with Google",
            description = "Verifies Google ID token and creates a new user.")
    @ApiResponse(responseCode = "201", description = "User created")
    @ApiResponse(responseCode = "401", description = "Invalid Google token")
    @ApiResponse(responseCode = "409", description = "Already registered. Please log in.")
    @ApiResponse(responseCode = "500", description = "Could not verify token with Google")
    @PostMapping("/sign-up")
    @ResponseStatus(HttpStatus.CREATED)
    public User signUp(@RequestBody Map<String, String> request) {
        return authService.userRegister(request.get("idToken"));
    }
}
