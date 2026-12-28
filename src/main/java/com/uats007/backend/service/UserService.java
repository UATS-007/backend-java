package com.uats007.backend.service;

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

    @Transactional(readOnly = true)
    public User login(String email) {
        return repo.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "You are not registered. Please sign up."));
    }

    @Transactional
    public User register(String email) {
        if (repo.findByEmail(email).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Already registered. Please log in.");
        }
        return repo.save(new User(email));
    }

    @Transactional(readOnly = true)
    public User getByEmail(String email) {
        return repo.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "User not found: " + email));
    }

    @Transactional(readOnly = true)
    public User getById(Long id) {
        return repo.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + id));
    }

    @Transactional
    public User updateSettings(String email, UpdateSettingsRequest request) {
        User user = getByEmail(email);

        if (request.locale() != null) user.setLocale(request.locale());
        if (request.theme() != null) user.setTheme(request.theme());
        if (request.dayStart() != null) user.setDayStart(request.dayStart());
        if (request.dayEnd() != null) user.setDayEnd(request.dayEnd());
        if (request.rolloverHour() != null) user.setRolloverHour(request.rolloverHour());
        if (request.waterGoal() != null) user.setWaterGoal(request.waterGoal());

        return repo.save(user);
    }
}
