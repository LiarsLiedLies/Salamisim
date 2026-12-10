package com.cituccs.sims.dto;

import com.cituccs.sims.entity.AppUser;

import java.time.LocalDateTime;

// what other people can see about a user, no email here
public record PublicUserDto(Long id, String username, LocalDateTime createdAt) {

    public static PublicUserDto from(AppUser user) {
        return new PublicUserDto(user.getId(), user.getUsername(), user.getCreatedAt());
    }
}
