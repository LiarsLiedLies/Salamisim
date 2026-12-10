package com.cituccs.sims.dto;

import com.cituccs.sims.entity.AppUser;

import java.time.LocalDateTime;

public record UserDto(Long id, String username, String email, LocalDateTime createdAt) {

    public static UserDto from(AppUser user) {
        return new UserDto(user.getId(), user.getUsername(), user.getEmail(), user.getCreatedAt());
    }
}
