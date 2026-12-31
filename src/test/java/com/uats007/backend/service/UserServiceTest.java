package com.uats007.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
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
class UserServiceTest {

    private static final String SUB = "12345678";
    private static final String EMAIL = "a@gmail.com";

    @Mock private UsersRepo repo;
    @InjectMocks private UserService userService;

    private static GoogleIdToken.Payload payload(Boolean emailVerified) {
        GoogleIdToken.Payload payload = new GoogleIdToken.Payload();
        payload.setSubject(SUB);
        payload.setEmail(EMAIL);
        payload.setEmailVerified(emailVerified);
        return payload;
    }

    @Test
    void registerCreatesNewUser() {
        when(repo.findBySub(SUB)).thenReturn(Optional.empty());
        when(repo.save(any(User.class))).thenAnswer(call -> call.getArgument(0));

        User result = userService.register(payload(true));

        assertEquals(SUB, result.getSub());
        assertEquals(EMAIL, result.getEmail());
        verify(repo).save(any(User.class));
    }

    @Test
    void registerRejectsExistingUser() {
        when(repo.findBySub(SUB)).thenReturn(Optional.of(new User(SUB, EMAIL)));

        ResponseStatusException e =
                assertThrows(
                        ResponseStatusException.class, () -> userService.register(payload(true)));

        assertEquals(HttpStatus.CONFLICT, e.getStatusCode());
        assertEquals("Already registered. Please log in.", e.getReason());
        verify(repo, never()).save(any());
    }

    @Test
    void registerRejectsUnverifiedEmail() {
        when(repo.findBySub(SUB)).thenReturn(Optional.empty());

        ResponseStatusException e =
                assertThrows(
                        ResponseStatusException.class, () -> userService.register(payload(false)));

        assertEquals(HttpStatus.FORBIDDEN, e.getStatusCode());
        verify(repo, never()).save(any());
    }

    @Test
    void registerRejectsMissingEmailVerifiedFlag() {
        when(repo.findBySub(SUB)).thenReturn(Optional.empty());

        ResponseStatusException e =
                assertThrows(
                        ResponseStatusException.class, () -> userService.register(payload(null)));

        assertEquals(HttpStatus.FORBIDDEN, e.getStatusCode());
        verify(repo, never()).save(any());
    }

    @Test
    void loginReturnsExistingUser() {
        User user = new User(SUB, EMAIL);
        when(repo.findBySub(SUB)).thenReturn(Optional.of(user));

        assertSame(user, userService.login(payload(true)));
    }

    @Test
    void loginRejectsUnknownUser() {
        when(repo.findBySub(SUB)).thenReturn(Optional.empty());

        ResponseStatusException e =
                assertThrows(ResponseStatusException.class, () -> userService.login(payload(true)));

        assertEquals(HttpStatus.NOT_FOUND, e.getStatusCode());
        assertEquals("You are not registered. Please sign up.", e.getReason());
    }

    @Test
    void getBySubReturnsUser() {
        User user = new User(SUB, EMAIL);
        when(repo.findBySub(SUB)).thenReturn(Optional.of(user));

        assertSame(user, userService.getBySub(SUB));
    }

    @Test
    void getBySubThrowsWhenMissing() {
        when(repo.findBySub(SUB)).thenReturn(Optional.empty());

        ResponseStatusException e =
                assertThrows(ResponseStatusException.class, () -> userService.getBySub(SUB));

        assertEquals(HttpStatus.NOT_FOUND, e.getStatusCode());
    }

    @Test
    void updateSettingsChangesOnlySentFields() {
        User user = new User(SUB, EMAIL);
        user.setTheme("light");
        user.setLocale("uk-UA");
        when(repo.findBySub(SUB)).thenReturn(Optional.of(user));
        when(repo.save(any(User.class))).thenAnswer(call -> call.getArgument(0));

        UpdateSettingsRequest request =
                new UpdateSettingsRequest(null, "dark", null, null, null, 2000);
        User result = userService.updateSettings(SUB, request);

        assertEquals("dark", result.getTheme());
        assertEquals(2000, result.getWaterGoal());
        assertEquals("uk-UA", result.getLocale());
        assertEquals(EMAIL, result.getEmail());
        verify(repo).save(user);
    }
}
