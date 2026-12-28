package com.uats007.backend.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.uats007.backend.entity.User;
import com.uats007.backend.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

@WebMvcTest(AuthController.class)
public class AuthControllerTest {
    private static final String TOKEN = "token";
    private static final String EMAIL = "a@gmail.com";

    @MockitoBean private AuthService authService;
    @Autowired private MockMvc mockMvc;

    @Test
    void signUpReturns201() throws Exception {
        when(authService.userRegister(TOKEN)).thenReturn(new User(EMAIL));

        mockMvc.perform(
                        post("/auth/google/sign-up")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"idToken\":\"token\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(EMAIL));
    }

    @Test
    void signInWithBadTokenReturns401() throws Exception {
        when(authService.userLogin(TOKEN))
                .thenThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        mockMvc.perform(
                        post("/auth/google/sign-in")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"idToken\":\"token\"}"))
                .andExpect(status().isUnauthorized());
    }
}
