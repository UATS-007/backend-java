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
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.server.ResponseStatusException;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    private static final String TOKEN = "token";
    private static final String SUB = "12345678";
    private static final String EMAIL = "a@gmail.com";
    private static final String BODY = "{\"idToken\":\"token\"}";

    @Autowired private MockMvc mockMvc;
    @MockitoBean private AuthService authService;

    private ResultActions postJson(String url) throws Exception {
        return mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(BODY));
    }

    @Test
    void signInReturnsUser() throws Exception {
        when(authService.userLogin(TOKEN)).thenReturn(new User(SUB, EMAIL));

        postJson("/auth/google/sign-in")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sub").value(SUB))
                .andExpect(jsonPath("$.email").value(EMAIL));
    }

    @Test
    void signInReturns404WhenNotRegistered() throws Exception {
        when(authService.userLogin(TOKEN))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));

        postJson("/auth/google/sign-in").andExpect(status().isNotFound());
    }

    @Test
    void signInWithBadTokenReturns401() throws Exception {
        when(authService.userLogin(TOKEN))
                .thenThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        postJson("/auth/google/sign-in").andExpect(status().isUnauthorized());
    }

    @Test
    void signUpReturns201() throws Exception {
        when(authService.userRegister(TOKEN)).thenReturn(new User(SUB, EMAIL));

        postJson("/auth/google/sign-up")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sub").value(SUB))
                .andExpect(jsonPath("$.email").value(EMAIL));
    }

    @Test
    void signUpReturns409WhenAlreadyRegistered() throws Exception {
        when(authService.userRegister(TOKEN))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT));

        postJson("/auth/google/sign-up").andExpect(status().isConflict());
    }

    @Test
    void signUpReturns403WhenEmailNotVerified() throws Exception {
        when(authService.userRegister(TOKEN))
                .thenThrow(new ResponseStatusException(HttpStatus.FORBIDDEN));

        postJson("/auth/google/sign-up").andExpect(status().isForbidden());
    }
}
