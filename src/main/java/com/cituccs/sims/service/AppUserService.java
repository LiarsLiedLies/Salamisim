package com.cituccs.sims.service;

import com.cituccs.sims.dto.UserDto;
import com.cituccs.sims.dto.UserRequest;
import com.cituccs.sims.entity.AppUser;
import com.cituccs.sims.repository.AppUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AppUserService {

    private final AppUserRepository userRepository;

    public AppUserService(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream().map(UserDto::from).toList();
    }

    public UserDto getUser(Long id) {
        return UserDto.from(findUser(id));
    }

    public UserDto createUser(UserRequest request) {
        if (request.username() == null || request.username().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username is required");
        }
        AppUser user = new AppUser();
        user.setUsername(request.username().trim());
        user.setEmail(request.email());
        user.setCreatedAt(LocalDateTime.now());
        return UserDto.from(userRepository.save(user));
    }

    @Transactional
    public UserDto updateUsername(Long id, String username) {
        if (username == null || username.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username is required");
        }
        AppUser user = findUser(id);
        user.setUsername(username.trim());
        return UserDto.from(userRepository.save(user));
    }

    public AppUser findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }
}
