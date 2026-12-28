package com.uats007.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.uats007.backend.dto.UpdateSettingsRequest;
import com.uats007.backend.entity.User;
import com.uats007.backend.repository.UsersRepo;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    private static final String EMAIL = "a@gmail.com";

    @Mock private UsersRepo repo;
    @InjectMocks private UserService userService;

    @Test
    void registerCreatesNewUser() {
        when(repo.findByEmail(EMAIL)).thenReturn(Optional.empty());
        when(repo.save(any(User.class))).thenAnswer(call -> call.getArgument(0));

        User result = userService.register(EMAIL);

        assertEquals(EMAIL, result.getEmail());
        verify(repo).save(any(User.class));
    }

    @Test
    void registerRejectsExistingUser() {
        when(repo.findByEmail(EMAIL)).thenReturn(Optional.of(new User(EMAIL)));

        ResponseStatusException e =
                assertThrows(ResponseStatusException.class, () -> userService.register(EMAIL));

        assertEquals(HttpStatus.CONFLICT, e.getStatusCode());
        assertEquals("Already registered. Please log in.", e.getReason());
        verify(repo, never()).save(any());
    }

    @Test
    void loginReturnsExistingUser() {
        when(repo.findByEmail(EMAIL)).thenReturn(Optional.of(new User(EMAIL)));

        User result = userService.login(EMAIL);

        assertEquals(EMAIL, result.getEmail());
    }

    @Test
    void loginRejectsUnknownUser() {
        when(repo.findByEmail(EMAIL)).thenReturn(Optional.empty());

        ResponseStatusException e =
                assertThrows(ResponseStatusException.class, () -> userService.login(EMAIL));
        assertEquals(HttpStatus.NOT_FOUND, e.getStatusCode());
        assertEquals("You are not registered. Please sign up.", e.getReason());
        verify(repo, never()).save(any());
    }

    @Test
    void getByEmailReturnsUser() {
        User result = new User(EMAIL);

        when(repo.findByEmail(EMAIL)).thenReturn(Optional.of(result));

        assertEquals(result, userService.getByEmail(EMAIL));
    }

    @Test
    void getByEmailThrowsWhenMissing() {
        when(repo.findByEmail(EMAIL)).thenReturn(Optional.empty());

        ResponseStatusException e =
                assertThrows(ResponseStatusException.class, () -> userService.getByEmail(EMAIL));

        assertEquals(HttpStatus.NOT_FOUND, e.getStatusCode());
    }

    @Test
    void updateSettingsChangesOnlySentFields() {
        User user = new User(EMAIL);
        when(repo.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(repo.save(any(User.class))).thenAnswer(call -> call.getArgument(0));

        user.setTheme("light");
        user.setLocale("uk-UA");

        UpdateSettingsRequest request =
                new UpdateSettingsRequest(null, "dark", null, null, null, 2000);
        User result = userService.updateSettings(EMAIL, request);

        assertEquals("dark", result.getTheme());
        assertEquals(2000, result.getWaterGoal());
        assertEquals("uk-UA", result.getLocale());
        verify(repo).save(user);
    }
}
