package com.uats007.backend.service;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;

import com.uats007.backend.entity.User;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.List;

@Service
public class AuthService {
    private final UserService userService;
    private final GoogleIdTokenVerifier verifier;

    public AuthService(
            UserService userService,
            GoogleIdTokenVerifier verifier
    ){
        this.userService = userService;
        this.verifier = verifier;
    }

    public String checkGoogleId(String idToken) {
        try {
            if(idToken == null || idToken.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "idToken is required");
            }
            GoogleIdToken token = verifier.verify(idToken);
            if(token == null) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid Google token");
            }
            GoogleIdToken.Payload payload = token.getPayload();
            if(payload == null || payload.getEmailVerified() == null || !payload.getEmailVerified()) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email not verified");
            }
            return payload.getEmail();
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid Google token");
        } catch(GeneralSecurityException | IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not verify Google token", e);
        }
    }

    public User userLogin(String idToken) {
        String userEmail = checkGoogleId(idToken);
        return userService.login(userEmail);
    }

    public User userRegister(String idToken) {
        String userEmail = checkGoogleId(idToken);
        return userService.register(userEmail);
    }
}
