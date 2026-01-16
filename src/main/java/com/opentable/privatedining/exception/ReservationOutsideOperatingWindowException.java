package com.opentable.privatedining.exception;

import org.bson.types.ObjectId;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

public class ReservationOutsideOperatingWindowException extends RuntimeException {

    public ReservationOutsideOperatingWindowException(
            ObjectId restaurantId, LocalDateTime reservationStartTime, LocalDateTime reservationEndTime,
            LocalTime restaurantOpeningTime, LocalTime restaurantClosingTime
    ) {
        super("Reservation outside Window: the requested time slot (" + reservationStartTime + " to " + reservationEndTime +
              ") is outside restaurant " + restaurantId + "operating window [" + restaurantOpeningTime + ", " + restaurantClosingTime);
    }

    public ReservationOutsideOperatingWindowException(String message) {
        super(message);
    }
}