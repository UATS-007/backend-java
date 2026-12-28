package com.uats007.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.uats007.backend.entity.User;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    private static final String EMAIL = "a@gmail.com";
    private static final String TOKEN = "good-token";

    @Mock private GoogleIdTokenVerifier verifier;
    @Mock private UserService userService;
    @InjectMocks private AuthService authService;

    private void googleAccepts(String token, String email, Boolean emailVerified) throws Exception {
        GoogleIdToken.Payload payload = new GoogleIdToken.Payload();
        payload.setEmail(email);
        payload.setEmailVerified(emailVerified);

        GoogleIdToken idToken = mock(GoogleIdToken.class);
        when(idToken.getPayload()).thenReturn(payload);
        when(verifier.verify(token)).thenReturn(idToken);
    }

    @Test
    void registerWithValidTokenCallsUserServiceRegister() throws Exception {
        googleAccepts(TOKEN, EMAIL, true);
        User user = new User(EMAIL);
        when(userService.register(EMAIL)).thenReturn(user);

        User result = authService.userRegister(TOKEN);

        assertSame(user, result);
        verify(userService).register(EMAIL);
    }

    @Test
    void loginWithValidTokenCallsUserServiceLogin() throws Exception {
        googleAccepts(TOKEN, EMAIL, true);
        User user = new User(EMAIL);
        when(userService.login(EMAIL)).thenReturn(user);

        User result = authService.userLogin(TOKEN);

        assertSame(user, result);
        verify(userService).login(EMAIL);
    }

    @Test
    void nullTokenGives400() {
        ResponseStatusException e =
                assertThrows(ResponseStatusException.class, () -> authService.userLogin(null));

        assertEquals(HttpStatus.BAD_REQUEST, e.getStatusCode());
        verifyNoInteractions(verifier, userService);
    }

    @Test
    void blankTokenGives400() {
        ResponseStatusException e =
                assertThrows(ResponseStatusException.class, () -> authService.userLogin("   "));

        assertEquals(HttpStatus.BAD_REQUEST, e.getStatusCode());
        verifyNoInteractions(verifier, userService);
    }

    @Test
    void forgedTokenGives401() throws Exception {
        when(verifier.verify("forged")).thenReturn(null);

        ResponseStatusException e =
                assertThrows(ResponseStatusException.class, () -> authService.userLogin("forged"));

        assertEquals(HttpStatus.UNAUTHORIZED, e.getStatusCode());
        verifyNoInteractions(userService);
    }

    @Test
    void garbageTokenGives401() throws Exception {
        when(verifier.verify("abc")).thenThrow(new IllegalArgumentException());

        ResponseStatusException e =
                assertThrows(ResponseStatusException.class, () -> authService.userLogin("abc"));

        assertEquals(HttpStatus.UNAUTHORIZED, e.getStatusCode());
        verifyNoInteractions(userService);
    }

    @Test
    void unverifiedEmailGives401() throws Exception {
        googleAccepts(TOKEN, EMAIL, false);

        ResponseStatusException e =
                assertThrows(ResponseStatusException.class, () -> authService.userLogin(TOKEN));

        assertEquals(HttpStatus.UNAUTHORIZED, e.getStatusCode());
        verifyNoInteractions(userService);
    }

    @Test
    void missingEmailVerifiedFlagGives401() throws Exception {
        googleAccepts(TOKEN, EMAIL, null);

        ResponseStatusException e =
                assertThrows(ResponseStatusException.class, () -> authService.userLogin(TOKEN));

        assertEquals(HttpStatus.UNAUTHORIZED, e.getStatusCode());
        verifyNoInteractions(userService);
    }

    @Test
    void googleUnavailableGivesServerError() throws Exception {
        when(verifier.verify(TOKEN)).thenThrow(new IOException("no network"));

        ResponseStatusException e =
                assertThrows(ResponseStatusException.class, () -> authService.userLogin(TOKEN));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, e.getStatusCode());
        verifyNoInteractions(userService);
    }
}
