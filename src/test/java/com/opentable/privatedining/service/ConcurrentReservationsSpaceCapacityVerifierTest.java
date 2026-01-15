package com.opentable.privatedining.service;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.opentable.privatedining.exception.InvalidPartySizeException;
import com.opentable.privatedining.model.Reservation;
import com.opentable.privatedining.model.ReservationTestFixture;
import com.opentable.privatedining.model.Space;
import com.opentable.privatedining.model.SpaceTestFixture;

class ConcurrentReservationsSpaceCapacityVerifierTest {
    
    private ConcurrentReservationsSpaceCapacityVerifier verifier;
    private Space space;

    @BeforeEach
    void setUp() throws Exception {
        space = SpaceTestFixture.space("test space", 5, 100);
        verifier = new ConcurrentReservationsSpaceCapacityVerifier(space);
    }

    @AfterEach
    void tearDown() throws Exception {
        space = null;
        verifier = null;
    }

    @Test
    void shouldAddReservationIfNoOthersAddedPreviouslyAndReservationIsWithinLimits() {
        Reservation reservation = ReservationTestFixture.reservation(
                LocalDateTime.now().plusDays(2).withHour(19).withMinute(0).withSecond(0).withNano(0),
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(30).withSecond(0).withNano(0),
                50
        );
        
        verifier.add(reservation);
    }
   

    @Test
    void shouldAddReservationsIfOverlappingReservationAreWithinLimits() {
        Reservation reservation1 = ReservationTestFixture.reservation(
                LocalDateTime.now().plusDays(2).withHour(19).withMinute(0).withSecond(0).withNano(0),
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(30).withSecond(0).withNano(0),
                25
        );
        Reservation reservation2 = ReservationTestFixture.reservation(
                LocalDateTime.now().plusDays(2).withHour(19).withMinute(0).withSecond(0).withNano(0),
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(30).withSecond(0).withNano(0),
                25
        );
        Reservation reservation3 = ReservationTestFixture.reservation(
                LocalDateTime.now().plusDays(2).withHour(19).withMinute(0).withSecond(0).withNano(0),
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(30).withSecond(0).withNano(0),
                25
        );
        
        verifier.add(reservation1);
        verifier.add(reservation2);
        verifier.add(reservation3);
    }
   
    @Test
    void shouldAddReservationsIfReservationDontOverlapAndAreWithinLimits() {
        Reservation reservation1 = ReservationTestFixture.reservation(
                LocalDateTime.now().plusDays(2).withHour(17).withMinute(0).withSecond(0).withNano(0),
                LocalDateTime.now().plusDays(2).withHour(18).withMinute(30).withSecond(0).withNano(0),
                51
        );
        Reservation reservation2 = ReservationTestFixture.reservation(
                LocalDateTime.now().plusDays(2).withHour(19).withMinute(0).withSecond(0).withNano(0),
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(30).withSecond(0).withNano(0),
                51
        );
        
        verifier.add(reservation1);
        verifier.add(reservation2);
    }

    @Test
    void shouldFailToAddReservationReservationIsForPartySizeGreaterThanMaximumCapacity() {
        Reservation reservation = ReservationTestFixture.reservation(
                LocalDateTime.now().plusDays(2).withHour(19).withMinute(0).withSecond(0).withNano(0),
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(30).withSecond(0).withNano(0),
                101
        );
        
        assertThrows(
                InvalidPartySizeException.class, 
                () -> { verifier.add(reservation); }
        );
    }

    @Test
    void shouldFailToAddReservationReservationIsForPartySizeLessThanMinimumCapacity() {
        Reservation reservation = ReservationTestFixture.reservation(
                LocalDateTime.now().plusDays(2).withHour(19).withMinute(0).withSecond(0).withNano(0),
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(30).withSecond(0).withNano(0),
                4
        );
        
        assertThrows(
                InvalidPartySizeException.class, 
                () -> { verifier.add(reservation); }
        );
    }
    
    @Test
    void shouldFailToAddReservationsIfOverlappingReservationIsGreaterThanMaximumLimit() {
        Reservation reservation1 = ReservationTestFixture.reservation(
                LocalDateTime.now().plusDays(2).withHour(19).withMinute(0).withSecond(0).withNano(0),
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(30).withSecond(0).withNano(0),
                50
        );
        Reservation reservation2 = ReservationTestFixture.reservation(
                LocalDateTime.now().plusDays(2).withHour(19).withMinute(0).withSecond(0).withNano(0),
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(30).withSecond(0).withNano(0),
                51
        );
        
        verifier.add(reservation1);
        assertThrows(
                InvalidPartySizeException.class, 
                () -> { verifier.add(reservation2); }
        );
    }
   
    
    @Test
    void shouldFailToAddReservationsIfAnyOverlapMakingCombinedPartySizeGreateThanMaximumLimits() {
        Reservation reservation1 = ReservationTestFixture.reservation( 
                LocalDateTime.now().plusDays(2).withHour(17).withMinute(0).withSecond(0).withNano(0),
                LocalDateTime.now().plusDays(2).withHour(19).withMinute(0).withSecond(0).withNano(1),
                51
        );
        Reservation reservation2 = ReservationTestFixture.reservation(
                LocalDateTime.now().plusDays(2).withHour(19).withMinute(0).withSecond(0).withNano(0),
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(30).withSecond(0).withNano(0),
                51
        );
        
        verifier.add(reservation1);
        assertThrows(
                InvalidPartySizeException.class, 
                () -> { verifier.add(reservation2); }
        );
    }

}
