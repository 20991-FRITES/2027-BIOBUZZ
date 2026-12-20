package org.firstinspires.ftc.teamcode.logic.field;

import androidx.annotation.NonNull;

/**
 * A sequence represents a set of 3 artifacts with differing colors and
 * ordering.
 */
public class ArtifactSequence {
    Artifact[] artifacts;

    public ArtifactSequence(Artifact[] artifacts) {
        if (artifacts.length != 3) {
            throw new IllegalArgumentException("A sequence must consist of exactly 3 artifacts.");
        }
        this.artifacts = artifacts;
    }

    @NonNull
    public String toString() {
        return artifacts[0].color.toString() + artifacts[1].color.toString()
            + artifacts[2].color.toString();
    }
}
