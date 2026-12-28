package com.uats007.backend.controller;

import com.uats007.backend.dto.UpdateSettingsRequest;
import com.uats007.backend.entity.User;
import com.uats007.backend.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/users", produces = "application/json")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(
            summary = "Get current user",
            description = "Returns profile and settings of the user."
    )
    @ApiResponse(responseCode = "200", description = "User found")
    @ApiResponse(responseCode = "404", description = "User not found")
    @GetMapping("/me")
    public User me(@RequestParam String email) {
        return userService.getByEmail(email);
    }

    @Operation(
            summary = "Update settings",
            description = "Updates only the fields that are sent. Missing fields stay unchanged."
    )
    @ApiResponse(responseCode = "200", description = "Settings updated")
    @ApiResponse(responseCode = "404", description = "User not found")
    @PatchMapping("/me")
    public User update(@RequestParam String email, @RequestBody UpdateSettingsRequest request) {
        return userService.updateSettings(email, request);
    }

}
