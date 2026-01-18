package com.opentable.privatedining.service;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.opentable.privatedining.exception.InvalidPartySizeException;
import com.opentable.privatedining.model.Reservation;
import com.opentable.privatedining.model.Space;

public class ConcurrentReservationsSpaceCapacityVerifier {
    private static final Logger logger = LoggerFactory.getLogger(ConcurrentReservationsSpaceCapacityVerifier.class);
    
    private List<Reservation> concurrentReservations;
    private Space space;
   

    public ConcurrentReservationsSpaceCapacityVerifier(Space space) {
        concurrentReservations = new ArrayList<Reservation>();
        this.space = space;
    }
    
    public void add(Reservation newReservation) {
        logger.atInfo().log(
                "Attempting to add reservation party size {} to space[{}] {} - {}", newReservation.getPartySize(), newReservation.getSpaceId(),
                newReservation.getStartTime(), newReservation.getStartTime()
        );
        //remove reservations that end on or before start of new reservation being added
        if (!concurrentReservations.isEmpty()) {
            for (Iterator<Reservation> iterator = concurrentReservations.iterator(); iterator.hasNext(); ) {
                Reservation reservation = iterator.next();
                if (!reservation.getEndTime().isAfter(newReservation.getStartTime())) {
                    logger.atInfo().log(
                            "Removing reservation[{}] {} - {} because end is before or equal to {}",
                            reservation.getId(), reservation.getStartTime(), reservation.getEndTime(), newReservation.getStartTime()
                    );
                    iterator.remove();
                }
            }
        }
        concurrentReservations.add(newReservation);
        
        //check that the single reservation is above minimum party size
        if (newReservation.getPartySize() < space.getMinCapacity()) {
            throw new InvalidPartySizeException(newReservation.getPartySize(), space.getMinCapacity(), space.getMaxCapacity());
        }
        //check total party size of concurrent reservations does not exceed capacity of space
        if (getTotalPartySize() > space.getMaxCapacity()) {
            throw new InvalidPartySizeException(getTotalPartySize(), space.getMinCapacity(), space.getMaxCapacity());
        }
    }
    
    private Integer getTotalPartySize() {
        Integer totalPartySize = concurrentReservations.stream()
                .map(reservation -> reservation.getPartySize())
                .collect(Collectors.summingInt(Integer::intValue));
        logger.atInfo().log("total party size of concurrent reservations: {}", totalPartySize);
        return totalPartySize;
        
    }

}
