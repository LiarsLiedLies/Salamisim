package com.cituccs.sims.entity;

import jakarta.persistence.*;

@Entity
public class Photo {
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFileUrl() {
        return fileUrl;
    }

    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public boolean isFacesBlurred() {
        return facesBlurred;
    }

    public void setFacesBlurred(boolean facesBlurred) {
        this.facesBlurred = facesBlurred;
    }

    public Memory getMemory() {
        return memory;
    }

    public void setMemory(Memory memory) {
        this.memory = memory;
    }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String fileUrl;
    private boolean facesBlurred;

    @ManyToOne @JoinColumn(name = "memory_id")
    private Memory memory;
}