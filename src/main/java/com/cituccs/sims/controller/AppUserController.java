package com.cituccs.sims.controller;

import com.cituccs.sims.dto.UserDto;
import com.cituccs.sims.dto.UserRequest;
import com.cituccs.sims.service.AppUserService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class AppUserController {

    private final AppUserService userService;

    public AppUserController(AppUserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public List<UserDto> getAll() {
        return userService.getAllUsers();
    }

    @GetMapping("/{id}")
    public UserDto getOne(@PathVariable Long id) {
        return userService.getUser(id);
    }

    // only for testing for now, real accounts will come from google login
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserDto create(@RequestBody UserRequest request) {
        return userService.createUser(request);
    }

    @PutMapping("/{id}/username")
    public UserDto updateUsername(@PathVariable Long id, @RequestBody UserRequest request) {
        return userService.updateUsername(id, request.username());
    }
}
