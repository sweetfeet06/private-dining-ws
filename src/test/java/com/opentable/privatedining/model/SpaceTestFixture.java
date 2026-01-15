package com.opentable.privatedining.model;

public class SpaceTestFixture {
    public static Space space(
            String name,
            Integer minimumCapacity,
            Integer maximumCapacity
    ) {
        if (minimumCapacity > maximumCapacity) {
            throw new IllegalArgumentException("minimum is greater than maximum");
        }
        return new Space(
               name,
               minimumCapacity,
               maximumCapacity
        );
    }

}
