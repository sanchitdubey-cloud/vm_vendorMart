package com.vendormart.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class IndiaStateMapUtilTest {

    @Test
    void returnsValidProjectedCoordinatesInsideSvgBounds() {
        String[] states = {"Rajasthan", "Tamil Nadu", "Assam", "Maharashtra", "Delhi (NCT)", "Gujarat", "Kerala"};
        for (String state : states) {
            IndiaStateMapUtil.MapPin pin = IndiaStateMapUtil.getPinForState(state);
            assertNotNull(pin);
            assertTrue(pin.x() >= 10 && pin.x() <= 195, "X out of bounds for " + state + ": " + pin.x());
            assertTrue(pin.y() >= 10 && pin.y() <= 220, "Y out of bounds for " + state + ": " + pin.y());
        }

        // Rajasthan (west/north) should be further west and north than Tamil Nadu (south)
        IndiaStateMapUtil.MapPin rj = IndiaStateMapUtil.getPinForState("Rajasthan");
        IndiaStateMapUtil.MapPin tn = IndiaStateMapUtil.getPinForState("Tamil Nadu");
        assertTrue(rj.x() < tn.x());
        assertTrue(rj.y() < tn.y());
    }
}
