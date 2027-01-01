package com.uats007.backend.service;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.uats007.backend.entity.User;
import java.io.IOException;
import java.security.GeneralSecurityException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final UserService userService;
    private final GoogleIdTokenVerifier verifier;

    public AuthService(UserService userService, GoogleIdTokenVerifier verifier) {
        this.userService = userService;
        this.verifier = verifier;
    }

    public GoogleIdToken.Payload checkGoogleId(String idToken) {
        try {
            if (idToken == null || idToken.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "idToken is required");
            }
            GoogleIdToken token = verifier.verify(idToken);
            if (token == null) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid Google token");
            }
            GoogleIdToken.Payload payload = token.getPayload();
            if (payload == null) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unable to create user");
            }
            return payload;
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid Google token");
        } catch (GeneralSecurityException | IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR, "Could not verify Google token", e);
        }
    }

    public User userLogin(String idToken) {
        GoogleIdToken.Payload userPayLoad = checkGoogleId(idToken);
        return userService.login(userPayLoad);
    }

    public User userRegister(String idToken) {
        GoogleIdToken.Payload userPayLoad = checkGoogleId(idToken);
        return userService.register(userPayLoad);
    }
}
