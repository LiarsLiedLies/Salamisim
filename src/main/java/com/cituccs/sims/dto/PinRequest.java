package com.cituccs.sims.dto;

// used when the user clicks a new spot on the map, creates the place and the memory together
public record PinRequest(String placeName, String province, double latitude, double longitude,
                         String title, String story, Integer yearOfMemory) {
}
