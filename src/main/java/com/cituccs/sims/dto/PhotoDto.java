package com.cituccs.sims.dto;

import com.cituccs.sims.entity.Photo;

public record PhotoDto(Long id, String fileUrl, boolean facesBlurred, Long memoryId) {

    public static PhotoDto from(Photo photo) {
        return new PhotoDto(photo.getId(), photo.getFileUrl(), photo.isFacesBlurred(),
                photo.getMemory().getId());
    }
}
