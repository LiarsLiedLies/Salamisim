package com.cituccs.sims.service;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;

class PromoFilterServiceTest {

    private final PromoFilterService filter = new PromoFilterService();

    @Test
    void normalStoryIsAllowed() {
        String story = "Every Sunday my lola would take us to the old cinema on Colon Street. "
                + "There was a sale at Gaisano once and we bought my first school shoes.";
        assertFalse(filter.isPromotional(story));
    }

    @Test
    void oneSellingWordAloneIsNotEnough() {
        String story = "Mura pa ang pandesal noon, piso lang isa! Si Mang Ben ang nagbebenta tuwing umaga.";
        assertEquals(2, filter.score(story));
        assertFalse(filter.isPromotional(story));
    }

    @Test
    void sellingPhrasesAreBlocked() {
        assertTrue(filter.isPromotional("Lumpia for sale! Order now, PM for price. COD available."));
    }

    @Test
    void linkAndPriceAreBlocked() {
        assertTrue(filter.isPromotional("Visit www.cheapbags.ph for the best price!!!"));
    }

    @Test
    void phoneNumberAndPriceAreBlocked() {
        assertTrue(filter.isPromotional("Pabili na po, 0917 123 4567, P150 lang"));
    }

    @Test
    void allCapsGiveawayIsBlocked() {
        assertTrue(filter.isPromotional("BIG GIVEAWAY THIS WEEKEND FOLLOW US NOW"));
    }

    @Test
    void wordsInsideOtherWordsDontCount() {
        // "cod" should not match "code"
        assertEquals(0, filter.score("The code to our old gate was 1995."));
    }

    @Test
    void emptyTextScoresZero() {
        assertEquals(0, filter.score(null));
        assertEquals(0, filter.score("   "));
    }

    @Test
    void checkThrowsForAds() {
        assertThrows(ResponseStatusException.class,
                () -> filter.check("Promo!", "Order now, free shipping nationwide"));
        assertDoesNotThrow(() -> filter.check("Lola's house", "We spent every summer here."));
    }
}
