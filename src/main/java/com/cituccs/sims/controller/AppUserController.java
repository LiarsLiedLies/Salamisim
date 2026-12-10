package com.cituccs.sims.controller;

import com.cituccs.sims.dto.PublicUserDto;
import com.cituccs.sims.dto.UserDto;
import com.cituccs.sims.dto.UserRequest;
import com.cituccs.sims.service.AppUserService;
import com.cituccs.sims.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class AppUserController {

    private final AppUserService userService;
    private final AuthService authService;

    public AppUserController(AppUserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }

    @GetMapping("/{id}")
    public PublicUserDto getOne(@PathVariable Long id) {
        return userService.getPublicUser(id);
    }

    // users can only rename themselves
    @PutMapping("/me/username")
    public UserDto updateUsername(@RequestBody UserRequest request, HttpSession session) {
        return userService.updateUsername(authService.getCurrentUserId(session), request.username());
    }
}
