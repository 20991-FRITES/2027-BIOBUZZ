package org.firstinspires.ftc.teamcode.utils.geometry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.junit.jupiter.api.Test;

class Transform2DTest {
    @Test
    void storesAndExposesTranslationAndRotation() {
        Vector2D translation = new Vector2D(DistanceUnit.METER, 1.0, 2.0);
        Angle rotation = Angle.fromDegrees(45.0);
        Transform2D transform = new Transform2D(translation, rotation);

        assertSame(translation, transform.getTranslation());
        assertSame(rotation, transform.getRotation());
    }

    @Test
    void toStringIncludesTranslationAndUnnormalizedRotation() {
        Transform2D transform = new Transform2D(
            new Vector2D(DistanceUnit.METER, 1.0, 2.0),
            Angle.fromDegrees(450.0)
        );

        assertEquals(
            "(Transform2D) translation=(Vector2D) x=1.000 m, y=2.000 m, rotation=450.00 DEGREES",
            transform.toString()
        );
    }
}
