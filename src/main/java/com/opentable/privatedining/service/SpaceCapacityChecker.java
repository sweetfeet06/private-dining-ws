package com.opentable.privatedining.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Component;

import com.opentable.privatedining.model.Reservation;
import com.opentable.privatedining.model.Space;

@Component
public class SpaceCapacityChecker {
    
    public SpaceCapacityChecker() {
        
    }
    
    private Comparator<Reservation> reservationComparator = Comparator.comparing(Reservation::getStartTime)
            .thenComparing(Reservation::getEndTime);
    
    public void verifyCapacityNotExceeded(Space space, List<Reservation> existingReservations, Reservation newReservation) {
        List<Reservation> reservationsInOrder = orderedReservations(existingReservations, newReservation);
        
        ConcurrentReservationsSpaceCapacityVerifier spaceCapacityVerifier = new ConcurrentReservationsSpaceCapacityVerifier(space);
        reservationsInOrder.forEach(reservation -> spaceCapacityVerifier.add(reservation));
    }

    private List<Reservation> orderedReservations(List<Reservation> existingReservations, Reservation newReservation) {
        List<Reservation> allReservationsInOrder = new ArrayList<Reservation>(existingReservations);
        allReservationsInOrder.add(newReservation);
        allReservationsInOrder.sort(reservationComparator);
        return allReservationsInOrder;
    }
    
}

