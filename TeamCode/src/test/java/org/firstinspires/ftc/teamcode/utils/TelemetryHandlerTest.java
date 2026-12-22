package org.firstinspires.ftc.teamcode.utils;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class TelemetryHandlerTest {
    @Test
    void updateRequiresInstantiation() {
        assertThrows(IllegalStateException.class, TelemetryHandler::update);
    }

    @Test
    void addDataRequiresInstantiation() {
        assertThrows(
            IllegalStateException.class,
            () -> TelemetryHandler.addData("Key", 1.0)
        );
        assertThrows(
            IllegalStateException.class,
            () -> TelemetryHandler.addData("Key", "%s", "value")
        );
    }

    @Test
    void addLineAndClearRequireInstantiation() {
        assertThrows(
            IllegalStateException.class,
            () -> TelemetryHandler.addLine("message")
        );
        assertThrows(IllegalStateException.class, TelemetryHandler::clear);
    }
}
