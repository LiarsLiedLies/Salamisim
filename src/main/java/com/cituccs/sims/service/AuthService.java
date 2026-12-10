package com.cituccs.sims.service;

import com.cituccs.sims.entity.AppUser;
import com.cituccs.sims.repository.AppUserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Map;

@Service
public class AuthService {

    public static final String SESSION_USER_ID = "userId";

    private final GoogleTokenVerifier tokenVerifier;
    private final AppUserRepository userRepository;

    public AuthService(GoogleTokenVerifier tokenVerifier, AppUserRepository userRepository) {
        this.tokenVerifier = tokenVerifier;
        this.userRepository = userRepository;
    }

    public AppUser loginWithGoogle(String idToken, HttpSession session) {
        Map<String, Object> info = tokenVerifier.verify(idToken);
        String googleId = String.valueOf(info.get("sub"));
        String email = String.valueOf(info.get("email"));

        // first login creates the account, after that we just find it
        AppUser user = userRepository.findByGoogleId(googleId).orElse(null);
        if (user == null) {
            user = new AppUser();
            user.setGoogleId(googleId);
            user.setEmail(email);
            user.setUsername(defaultUsername(info, email));
            user.setCreatedAt(LocalDateTime.now());
            user = userRepository.save(user);
        }

        session.setAttribute(SESSION_USER_ID, user.getId());
        return user;
    }

    public void logout(HttpSession session) {
        session.invalidate();
    }

    // throws 401 if nobody is logged in
    public Long getCurrentUserId(HttpSession session) {
        Object userId = session.getAttribute(SESSION_USER_ID);
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in first");
        }
        return (Long) userId;
    }

    private String defaultUsername(Map<String, Object> info, String email) {
        Object name = info.get("name");
        if (name != null && !String.valueOf(name).isBlank()) {
            return String.valueOf(name);
        }
        return email.substring(0, email.indexOf('@'));
    }
}
