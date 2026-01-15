package com.opentable.privatedining.service;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import java.util.UUID;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.opentable.privatedining.exception.InvalidPartySizeException;
import com.opentable.privatedining.model.Reservation;
import com.opentable.privatedining.model.Space;

class ConcurrentReservationsSpaceCapacityVerifierTest {
    
    private ConcurrentReservationsSpaceCapacityVerifier verifier;
    private Space space;

    @BeforeEach
    void setUp() throws Exception {
        space = new Space("test space", 5, 100);
        verifier = new ConcurrentReservationsSpaceCapacityVerifier(space);
    }

    @AfterEach
    void tearDown() throws Exception {
        space = null;
        verifier = null;
    }

    @Test
    void shouldAddReservationIfNoOthersAddedPreviouslyAndReservationIsWithinLimits() {
        Reservation reservation = new Reservation(
                ObjectId.get(), 
                UUID.randomUUID(), 
                "someCustomer@email.com", 
                LocalDateTime.now().plusDays(2).withHour(19).withMinute(0).withSecond(0).withNano(0),
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(30).withSecond(0).withNano(0),
                50,
                "some status"
        );
        
        verifier.add(reservation);
    }
   

    @Test
    void shouldAddReservationsIfOverlappingReservationAreWithinLimits() {
        Reservation reservation1 = new Reservation(
                ObjectId.get(), 
                UUID.randomUUID(), 
                "someCustomer@email.com", 
                LocalDateTime.now().plusDays(2).withHour(19).withMinute(0).withSecond(0).withNano(0),
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(30).withSecond(0).withNano(0),
                25,
                "some status"
        );
        Reservation reservation2 = new Reservation(
                ObjectId.get(), 
                UUID.randomUUID(), 
                "someCustomer@email.com", 
                LocalDateTime.now().plusDays(2).withHour(19).withMinute(0).withSecond(0).withNano(0),
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(30).withSecond(0).withNano(0),
                25,
                "some status"
        );
        Reservation reservation3 = new Reservation(
                ObjectId.get(), 
                UUID.randomUUID(), 
                "someCustomer@email.com", 
                LocalDateTime.now().plusDays(2).withHour(19).withMinute(0).withSecond(0).withNano(0),
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(30).withSecond(0).withNano(0),
                25,
                "some status"
        );
        
        verifier.add(reservation1);
        verifier.add(reservation2);
        verifier.add(reservation3);
    }
   
    @Test
    void shouldAddReservationsIfReservationDontOverlapAndAreWithinLimits() {
        Reservation reservation1 = new Reservation(
                ObjectId.get(), 
                UUID.randomUUID(), 
                "someCustomer@email.com", 
                LocalDateTime.now().plusDays(2).withHour(17).withMinute(0).withSecond(0).withNano(0),
                LocalDateTime.now().plusDays(2).withHour(18).withMinute(30).withSecond(0).withNano(0),
                51,
                "some status"
        );
        Reservation reservation2 = new Reservation(
                ObjectId.get(), 
                UUID.randomUUID(), 
                "someCustomer@email.com", 
                LocalDateTime.now().plusDays(2).withHour(19).withMinute(0).withSecond(0).withNano(0),
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(30).withSecond(0).withNano(0),
                51,
                "some status"
        );
        
        verifier.add(reservation1);
        verifier.add(reservation2);
    }

    @Test
    void shouldFailToAddReservationReservationIsForPartySizeGreaterThanMaximumCapacity() {
        Reservation reservation = new Reservation(
                ObjectId.get(), 
                UUID.randomUUID(), 
                "someCustomer@email.com", 
                LocalDateTime.now().plusDays(2).withHour(19).withMinute(0).withSecond(0).withNano(0),
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(30).withSecond(0).withNano(0),
                101,
                "some status"
        );
        
        assertThrows(
                InvalidPartySizeException.class, 
                () -> { verifier.add(reservation); }
        );
    }

    @Test
    void shouldFailToAddReservationReservationIsForPartySizeLessThanMinimumCapacity() {
        Reservation reservation = new Reservation(
                ObjectId.get(), 
                UUID.randomUUID(), 
                "someCustomer@email.com", 
                LocalDateTime.now().plusDays(2).withHour(19).withMinute(0).withSecond(0).withNano(0),
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(30).withSecond(0).withNano(0),
                4,
                "some status"
        );
        
        assertThrows(
                InvalidPartySizeException.class, 
                () -> { verifier.add(reservation); }
        );
    }
    
    @Test
    void shouldFailToAddReservationsIfOverlappingReservationIsGreaterThanMaximumLimit() {
        Reservation reservation1 = new Reservation(
                ObjectId.get(), 
                UUID.randomUUID(), 
                "someCustomer@email.com", 
                LocalDateTime.now().plusDays(2).withHour(19).withMinute(0).withSecond(0).withNano(0),
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(30).withSecond(0).withNano(0),
                50,
                "some status"
        );
        Reservation reservation2 = new Reservation(
                ObjectId.get(), 
                UUID.randomUUID(), 
                "someCustomer@email.com", 
                LocalDateTime.now().plusDays(2).withHour(19).withMinute(0).withSecond(0).withNano(0),
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(30).withSecond(0).withNano(0),
                51,
                "some status"
        );
        
        verifier.add(reservation1);
        assertThrows(
                InvalidPartySizeException.class, 
                () -> { verifier.add(reservation2); }
        );
    }
   
    
    @Test
    void shouldFailToAddReservationsIfAnyOverlapMakingCombinedPartySizeGreateThanMaximumLimits() {
        Reservation reservation1 = new Reservation(
                ObjectId.get(), 
                UUID.randomUUID(), 
                "someCustomer@email.com", 
                LocalDateTime.now().plusDays(2).withHour(17).withMinute(0).withSecond(0).withNano(0),
                LocalDateTime.now().plusDays(2).withHour(19).withMinute(0).withSecond(0).withNano(1),
                51,
                "some status"
        );
        Reservation reservation2 = new Reservation(
                ObjectId.get(), 
                UUID.randomUUID(), 
                "someCustomer@email.com", 
                LocalDateTime.now().plusDays(2).withHour(19).withMinute(0).withSecond(0).withNano(0),
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(30).withSecond(0).withNano(0),
                51,
                "some status"
        );
        
        verifier.add(reservation1);
        assertThrows(
                InvalidPartySizeException.class, 
                () -> { verifier.add(reservation2); }
        );
    }

}
