package com.uats007.backend.service;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.uats007.backend.dto.UpdateSettingsRequest;
import com.uats007.backend.entity.User;
import com.uats007.backend.repository.UsersRepo;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {
    private final UsersRepo repo;

    public UserService(UsersRepo repo) {
        this.repo = repo;
    }

    @Transactional
    public User login(GoogleIdToken.Payload payload) {
        User user =
                repo.findBySub(payload.getSubject())
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "You are not registered. Please sign up."));

        String newEmail = payload.getEmail();
        if (Boolean.TRUE.equals(payload.getEmailVerified())
                && newEmail != null
                && !newEmail.equals(user.getEmail())) {
            user.setEmail(newEmail);
        }
        return user;
    }

    @Transactional
    public User register(GoogleIdToken.Payload userPayLoad) {
        if (repo.findBySub(userPayLoad.getSubject()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Already registered. Please log in.");
        }
        if (!Boolean.TRUE.equals(userPayLoad.getEmailVerified())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Email is not verified");
        }
        return repo.save(new User(userPayLoad.getSubject(), userPayLoad.getEmail()));
    }

    @Transactional(readOnly = true)
    public User getBySub(String sub) {
        return repo.findBySub(sub)
                .orElseThrow(
                        () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    @Transactional
    public User updateSettings(String sub, UpdateSettingsRequest request) {
        User user = getBySub(sub);

        if (request.locale() != null) user.setLocale(request.locale());
        if (request.theme() != null) user.setTheme(request.theme());
        if (request.dayStart() != null) user.setDayStart(request.dayStart());
        if (request.dayEnd() != null) user.setDayEnd(request.dayEnd());
        if (request.rolloverHour() != null) user.setRolloverHour(request.rolloverHour());
        if (request.waterGoal() != null) user.setWaterGoal(request.waterGoal());

        return repo.save(user);
    }
}
