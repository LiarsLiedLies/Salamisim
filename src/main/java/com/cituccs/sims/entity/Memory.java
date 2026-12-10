package com.cituccs.sims.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.*;

@Entity
public class Memory {
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getStory() {
        return story;
    }

    public void setStory(String story) {
        this.story = story;
    }

    public Integer getYearOfMemory() {
        return yearOfMemory;
    }

    public void setYearOfMemory(Integer yearOfMemory) {
        this.yearOfMemory = yearOfMemory;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public AppUser getAuthor() {
        return author;
    }

    public void setAuthor(AppUser author) {
        this.author = author;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public List<Photo> getPhotos() {
        return photos;
    }

    public void setPhotos(List<Photo> photos) {
        this.photos = photos;
    }

    public Set<AppUser> getSavedBy() {
        return savedBy;
    }

    public void setSavedBy(Set<AppUser> savedBy) {
        this.savedBy = savedBy;
    }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    @Column(columnDefinition = "TEXT")
    private String story;
    private Integer yearOfMemory;
    private LocalDateTime createdAt;

    @ManyToOne @JoinColumn(name = "author_id")
    private AppUser author;

    @ManyToOne @JoinColumn(name = "location_id")
    private Location location;

    @OneToMany(mappedBy = "memory", cascade = CascadeType.ALL)
    private List<Photo> photos = new ArrayList<>();

    @ManyToMany(mappedBy = "savedPins")
    private Set<AppUser> savedBy = new HashSet<>();
}