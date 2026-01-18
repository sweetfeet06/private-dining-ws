package com.opentable.privatedining.model;

import java.time.LocalDateTime;
import java.util.UUID;

import org.bson.types.ObjectId;

public class ReservationTestFixture {

    public static Reservation reservation(
            LocalDateTime startTime,
            LocalDateTime endTime,
            Integer partySize
    ) {
        return reservation(
                ObjectId.get(), UUID.randomUUID(), startTime, endTime, partySize
        );
    };
    
    public static Reservation reservation(
            ObjectId restaurantId,
            UUID spaceId,
            LocalDateTime startTime,
            LocalDateTime endTime,
            Integer partySize
    ) {
        if (endTime.isBefore(startTime)) {
            throw new IllegalStateException("start time is after end time");
        }
                
        return new Reservation(
                restaurantId,
                spaceId,
                "someCustomer@email.com",
                startTime,
                endTime,
                partySize,
                "some status"
        );
    };
    
}
