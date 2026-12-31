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
import java.security.GeneralSecurityException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final String SUB = "12345678";
    private static final String EMAIL = "a@gmail.com";
    private static final String TOKEN = "good-token";

    @Mock private GoogleIdTokenVerifier verifier;
    @Mock private UserService userService;
    @InjectMocks private AuthService authService;

    private GoogleIdToken.Payload googleAccepts(String token) throws Exception {
        GoogleIdToken.Payload payload = new GoogleIdToken.Payload();
        payload.setSubject(SUB);
        payload.setEmail(EMAIL);
        payload.setEmailVerified(true);

        GoogleIdToken idToken = mock(GoogleIdToken.class);
        when(idToken.getPayload()).thenReturn(payload);
        when(verifier.verify(token)).thenReturn(idToken);
        return payload;
    }

    @Test
    void loginWithValidTokenPassesPayloadToUserService() throws Exception {
        GoogleIdToken.Payload payload = googleAccepts(TOKEN);
        User user = new User(SUB, EMAIL);
        when(userService.login(payload)).thenReturn(user);

        User result = authService.userLogin(TOKEN);

        assertSame(user, result);
        verify(userService).login(payload);
    }

    @Test
    void registerWithValidTokenPassesPayloadToUserService() throws Exception {
        GoogleIdToken.Payload payload = googleAccepts(TOKEN);
        User user = new User(SUB, EMAIL);
        when(userService.register(payload)).thenReturn(user);

        User result = authService.userRegister(TOKEN);

        assertSame(user, result);
        verify(userService).register(payload);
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
    void tokenWithoutPayloadGives401() throws Exception {
        GoogleIdToken idToken = mock(GoogleIdToken.class);
        when(idToken.getPayload()).thenReturn(null);
        when(verifier.verify(TOKEN)).thenReturn(idToken);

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

    @Test
    void securityErrorGivesServerError() throws Exception {
        when(verifier.verify(TOKEN)).thenThrow(new GeneralSecurityException("bad keys"));

        ResponseStatusException e =
                assertThrows(ResponseStatusException.class, () -> authService.userLogin(TOKEN));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, e.getStatusCode());
        verifyNoInteractions(userService);
    }
}
