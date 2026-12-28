package com.uats007.backend.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.uats007.backend.dto.UpdateSettingsRequest;
import com.uats007.backend.entity.User;
import com.uats007.backend.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

@WebMvcTest(UserController.class)
public class UserControllerTest {

    private static final String EMAIL = "a@gmail.com";
    private static final UpdateSettingsRequest REQUEST =
            new UpdateSettingsRequest(null, "dark", null, null, null, 2000);

    @Autowired private MockMvc mockMvc;
    @MockitoBean private UserService userService;

    @Test
    void meReturnsUser() throws Exception {
        when(userService.getByEmail(EMAIL)).thenReturn(new User(EMAIL));

        mockMvc.perform(get("/users/me").param("email", EMAIL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(EMAIL));
    }

    @Test
    void meReturns404WhenUserMissing() throws Exception {
        when(userService.getByEmail(EMAIL))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));

        mockMvc.perform(get("/users/me").param("email", EMAIL)).andExpect(status().isNotFound());
    }

    @Test
    void updateReturnsUpdatedUser() throws Exception {
        User user = new User(EMAIL);
        user.setTheme("dark");
        user.setWaterGoal(2000);

        when(userService.updateSettings(EMAIL, REQUEST)).thenReturn(user);

        mockMvc.perform(
                        patch("/users/me")
                                .param("email", EMAIL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"theme\":\"dark\",\"waterGoal\":2000}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.theme").value("dark"))
                .andExpect(jsonPath("$.waterGoal").value(2000));
    }

    @Test
    void updateReturns404WhenUserMissing() throws Exception {

        when(userService.updateSettings(EMAIL, REQUEST))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));

        mockMvc.perform(
                        patch("/users/me")
                                .param("email", EMAIL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"theme\":\"dark\",\"waterGoal\":2000}"))
                .andExpect(status().isNotFound());
    }
}
