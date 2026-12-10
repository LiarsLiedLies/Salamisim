package com.cituccs.sims.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LocationServiceTest {

    @Test
    void placesInThePhilippinesAreInside() {
        assertTrue(LocationService.isInsidePhilippines(10.296, 123.899));  // cebu city
        assertTrue(LocationService.isInsidePhilippines(14.599, 120.984));  // manila
        assertTrue(LocationService.isInsidePhilippines(7.190, 125.455));   // davao
    }

    @Test
    void placesOutsideThePhilippinesAreRejected() {
        assertFalse(LocationService.isInsidePhilippines(1.352, 103.820));  // singapore
        assertFalse(LocationService.isInsidePhilippines(35.676, 139.650)); // tokyo
    }

    @Test
    void boundingBoxIsAroundThePoint() {
        double[] box = LocationService.boundingBox(10.0, 123.0, 5);
        // 5 km is about 0.045 degrees of latitude
        assertEquals(10.0 - 5 / 111.0, box[0], 0.0001);
        assertEquals(10.0 + 5 / 111.0, box[1], 0.0001);
        assertTrue(box[2] < 123.0 && box[3] > 123.0);
    }
}
