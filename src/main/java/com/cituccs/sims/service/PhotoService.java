package com.cituccs.sims.service;

import com.cituccs.sims.dto.MemoryDto;
import com.cituccs.sims.dto.PhotoDto;
import com.cituccs.sims.entity.Memory;
import com.cituccs.sims.entity.Photo;
import com.cituccs.sims.repository.PhotoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

// face blurring is not done yet, so facesBlurred stays false for now
@Service
public class PhotoService {

    private static final int MAX_PHOTOS_PER_MEMORY = 5;

    private final PhotoRepository photoRepository;
    private final MemoryService memoryService;
    private final FileStorageService fileStorageService;

    public PhotoService(PhotoRepository photoRepository, MemoryService memoryService,
                        FileStorageService fileStorageService) {
        this.photoRepository = photoRepository;
        this.memoryService = memoryService;
        this.fileStorageService = fileStorageService;
    }

    public List<PhotoDto> getByMemory(Long memoryId) {
        return photoRepository.findByMemoryId(memoryId).stream().map(PhotoDto::from).toList();
    }

    // returns the whole memory so the frontend can just replace it
    @Transactional
    public MemoryDto uploadPhoto(Long memoryId, MultipartFile file, Long userId) {
        Memory memory = memoryService.findMemory(memoryId);
        checkOwner(memory, userId);
        if (memory.getPhotos().size() >= MAX_PHOTOS_PER_MEMORY) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A memory can only have " + MAX_PHOTOS_PER_MEMORY + " photos");
        }

        Photo photo = new Photo();
        photo.setFileUrl(fileStorageService.saveImage(file));
        photo.setFacesBlurred(false);
        photo.setMemory(memory);
        memory.getPhotos().add(photo);
        photoRepository.save(photo);
        return MemoryDto.from(memory);
    }

    @Transactional
    public MemoryDto deletePhoto(Long id, Long userId) {
        Photo photo = photoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Photo not found"));
        Memory memory = photo.getMemory();
        checkOwner(memory, userId);

        memory.getPhotos().remove(photo);
        photoRepository.delete(photo);
        fileStorageService.deleteImage(photo.getFileUrl());
        return MemoryDto.from(memory);
    }

    private void checkOwner(Memory memory, Long userId) {
        if (!memory.getAuthor().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only change photos on your own memories");
        }
    }
}
