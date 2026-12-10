package com.cituccs.sims.dto;

import com.cituccs.sims.entity.Memory;

import java.time.LocalDateTime;
import java.util.List;

public record MemoryDto(Long id, String title, String story, Integer yearOfMemory, LocalDateTime createdAt,
                        Long authorId, String authorName, LocationDto location, List<PhotoDto> photos) {

    public static MemoryDto from(Memory memory) {
        List<PhotoDto> photos = memory.getPhotos().stream().map(PhotoDto::from).toList();
        return new MemoryDto(memory.getId(), memory.getTitle(), memory.getStory(), memory.getYearOfMemory(),
                memory.getCreatedAt(), memory.getAuthor().getId(), memory.getAuthor().getUsername(),
                LocationDto.from(memory.getLocation()), photos);
    }
}
