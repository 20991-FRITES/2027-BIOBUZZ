package org.firstinspires.ftc.teamcode.logic.field;

import org.firstinspires.ftc.teamcode.logic.Team;

public class Goal {
    /// Goal place, depends on color.
    public enum Place {
        /// The goal tilted upwards at the beginning of the match, per color.
        FRONT,
        /// The goal tilted downwards at the beginning of the match, per color.
        BACK;

        public boolean isFront() { return this == FRONT; }
        public boolean isBack() { return this == BACK; }

        public Place inverted() { return isFront() ? BACK : FRONT; }
    }

    /// Goal place that does not depend on color.
    public enum AbsolutePlace {
        AUDIENCE,
        OPPOSITE;
    }

    public Team color;
    public Place place;

    public Goal(Team color, Place place) {
        this.color = color;
        this.place = place;
    }

    public Goal(Team color, AbsolutePlace absolutePlace) {
        this.color = color;
        this.place = absolutePlace == AbsolutePlace.AUDIENCE ? Place.FRONT : Place.BACK;
        if (color.isBlue())
            this.place = this.place.inverted();
    }
}
