package com.cituccs.sims.controller;

import com.cituccs.sims.dto.GoogleLoginRequest;
import com.cituccs.sims.dto.UserDto;
import com.cituccs.sims.service.AppUserService;
import com.cituccs.sims.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final AppUserService userService;

    public AuthController(AuthService authService, AppUserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @PostMapping("/google")
    public UserDto googleLogin(@RequestBody GoogleLoginRequest request, HttpSession session) {
        return UserDto.from(authService.loginWithGoogle(request.credential(), session));
    }

    @GetMapping("/me")
    public UserDto me(HttpSession session) {
        return userService.getUser(authService.getCurrentUserId(session));
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpSession session) {
        authService.logout(session);
    }
}
