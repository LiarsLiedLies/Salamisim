package com.cituccs.sims.service;

import com.cituccs.sims.dto.PhotoDto;
import com.cituccs.sims.entity.Photo;
import com.cituccs.sims.repository.PhotoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

// upload and face blurring will be added in a later step
@Service
public class PhotoService {

    private final PhotoRepository photoRepository;

    public PhotoService(PhotoRepository photoRepository) {
        this.photoRepository = photoRepository;
    }

    public List<PhotoDto> getByMemory(Long memoryId) {
        return photoRepository.findByMemoryId(memoryId).stream().map(PhotoDto::from).toList();
    }

    public void deletePhoto(Long id) {
        Photo photo = photoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Photo not found"));
        photoRepository.delete(photo);
    }
}
