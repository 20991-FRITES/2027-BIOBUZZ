package org.firstinspires.ftc.teamcode.utils.pidfl;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PIDFLCoefficientsTest {
    @Test
    void storesAllCoefficients() {
        PIDFLCoefficients coefficients =
            new PIDFLCoefficients(1.25, -2.5, 3.75, 4.0, -0.5);

        assertEquals(1.25, coefficients.Kp);
        assertEquals(-2.5, coefficients.Ki);
        assertEquals(3.75, coefficients.Kd);
        assertEquals(4.0, coefficients.Kf);
        assertEquals(-0.5, coefficients.Kl);
    }

    @Test
    void toStringUsesFourDecimalPlacesAndEnglishLocale() {
        PIDFLCoefficients coefficients =
            new PIDFLCoefficients(1.0, 2.5, -3.75, 0.125, 1000.0);

        assertEquals(
            "Kp: 1.0000, Ki: 2.5000, Kd: -3.7500, Kf: 0.1250, Kl: 1000.0000",
            coefficients.toString()
        );
    }
}
