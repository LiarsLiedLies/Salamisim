package com.cituccs.sims.dto;

import com.cituccs.sims.entity.Location;

public record LocationDto(Long id, String placeName, String province, double latitude, double longitude) {

    public static LocationDto from(Location location) {
        return new LocationDto(location.getId(), location.getPlaceName(), location.getProvince(),
                location.getLatitude(), location.getLongitude());
    }
}
