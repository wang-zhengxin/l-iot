package com.example.iot.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class BuildSmokeTest {
    @Test
    void projectBuildsWithJdk21() {
        assertTrue(Runtime.version().feature() >= 21);
    }
}
