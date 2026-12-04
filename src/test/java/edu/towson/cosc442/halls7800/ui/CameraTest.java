package edu.towson.cosc442.halls7800.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CameraTest {

    @Test
    void centersSmallFloorsAndClampsLargeFloorView() {
        assertEquals(-2, Camera.origin(4, 10, 5));
        assertEquals(0, Camera.origin(2, 5, 10));
        assertEquals(2, Camera.origin(4, 5, 10));
        assertEquals(5, Camera.origin(100, 5, 10));
    }
}
