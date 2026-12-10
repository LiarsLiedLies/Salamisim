package com.cituccs.sims.service;

import com.cituccs.sims.dto.PublicUserDto;
import com.cituccs.sims.dto.UserDto;
import com.cituccs.sims.entity.AppUser;
import com.cituccs.sims.repository.AppUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AppUserService {

    private final AppUserRepository userRepository;

    public AppUserService(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // includes the email, only for the logged in user themselves
    public UserDto getUser(Long id) {
        return UserDto.from(findUser(id));
    }

    public PublicUserDto getPublicUser(Long id) {
        return PublicUserDto.from(findUser(id));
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
