package com.opentable.privatedining.service;

import java.util.LinkedList;
import java.util.Queue;
import java.util.stream.Collectors;

import com.opentable.privatedining.exception.InvalidPartySizeException;
import com.opentable.privatedining.model.Reservation;
import com.opentable.privatedining.model.Space;

public class ConcurrentReservationsSpaceCapacityVerifier {
    private Queue<Reservation> concurrentReservations;
    private Space space;
   

    public ConcurrentReservationsSpaceCapacityVerifier(Space space) {
        concurrentReservations = new LinkedList<Reservation>();
        this.space = space;
    }
    
    public void add(Reservation newReservation) {
        //remove reservations that end on or before start of new reservation being added
        if (!concurrentReservations.isEmpty()) {
            while (!concurrentReservations.isEmpty() && !concurrentReservations.peek().getEndTime().isAfter(newReservation.getStartTime())) {
                concurrentReservations.poll();
            }
        }
        concurrentReservations.add(newReservation);
        
        //check total party size of concurrent reservations does not exceed capacity of space
        if (getTotalPartySize() > space.getMaxCapacity() || getTotalPartySize() < space.getMinCapacity()) {
            throw new InvalidPartySizeException(getTotalPartySize(), space.getMinCapacity(), space.getMaxCapacity());
        }
    }
    
    private Integer getTotalPartySize() {
        return concurrentReservations.stream()
            .map(reservation -> reservation.getPartySize())
            .collect(Collectors.summingInt(Integer::intValue));
        
    }

}
