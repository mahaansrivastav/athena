package com.athena.controller;

import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import com.athena.model.User;
import com.athena.repository.UserRepository;

/**
 * Returns info about the currently logged-in user. This endpoint is protected:
 * without a valid token, SecurityConfig rejects the request with 401/403.
 */
@RestController
@RequestMapping("/api")
public class UserController {

    private final UserRepository users;

    public UserController(UserRepository users) {
        this.users = users;
    }

    @GetMapping("/me")
    public Map<String, String> me(Authentication authentication) {
        // Spring fills in "authentication" from the JWT filter; getName() is the email.
        String email = authentication.getName();
        User user = users.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        return Map.of("name", user.getName(), "email", user.getEmail());
    }
}
