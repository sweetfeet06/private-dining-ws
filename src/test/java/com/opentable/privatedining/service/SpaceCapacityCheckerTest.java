package com.opentable.privatedining.service;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.opentable.privatedining.exception.InvalidPartySizeException;
import com.opentable.privatedining.model.Reservation;
import com.opentable.privatedining.model.ReservationTestFixture;
import com.opentable.privatedining.model.Space;
import com.opentable.privatedining.model.SpaceTestFixture;

class SpaceCapacityCheckerTest {
    private SpaceCapacityChecker checker;

    @BeforeEach
    void setUp() throws Exception {
        this.checker = new SpaceCapacityChecker();
    }

    @AfterEach
    void tearDown() throws Exception {
        this.checker =  null;
    }

    @Test
    void shouldVerifyThatCapacityOfSpaceWillNotBeExceeded() {
        Space space = SpaceTestFixture.space("test space", 5, 100);
        Reservation reservation1 = ReservationTestFixture.reservation(
                LocalDateTime.now().plusDays(2).withHour(17).withMinute(0).withSecond(0).withNano(0), 
                LocalDateTime.now().plusDays(2).withHour(18).withMinute(30).withSecond(0).withNano(0), 
                75
        );
        Reservation reservation2 = ReservationTestFixture.reservation(
                LocalDateTime.now().plusDays(2).withHour(19).withMinute(0).withSecond(0).withNano(0), 
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(0).withSecond(0).withNano(0), 
                75
        );
        Reservation reservation3 = ReservationTestFixture.reservation(
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(0).withSecond(0).withNano(0), 
                LocalDateTime.now().plusDays(2).withHour(21).withMinute(30).withSecond(0).withNano(0), 
                75
        );
        List<Reservation> existingReservations = new ArrayList<Reservation>();
        existingReservations.add(reservation1);
        existingReservations.add(reservation2);
        existingReservations.add(reservation3);
        Reservation newReservation = ReservationTestFixture.reservation(
                LocalDateTime.now().plusDays(2).withHour(18).withMinute(0).withSecond(0).withNano(0), 
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(30).withSecond(0).withNano(0), 
                25
        );
        
        checker.verifyCapacityNotExceeded(space, existingReservations, newReservation);;
    }

    @Test
    void shouldFailToVerifyThatCapacityOfSpaceWillNotBeExceeded() {
        Space space = SpaceTestFixture.space("test space", 5, 100);
        Reservation reservation1 = ReservationTestFixture.reservation(
                LocalDateTime.now().plusDays(2).withHour(17).withMinute(0).withSecond(0).withNano(0), 
                LocalDateTime.now().plusDays(2).withHour(18).withMinute(30).withSecond(0).withNano(0), 
                30
        );
        Reservation reservation2 = ReservationTestFixture.reservation(
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(0).withSecond(0).withNano(0), 
                LocalDateTime.now().plusDays(2).withHour(21).withMinute(30).withSecond(0).withNano(0), 
                30
        );
        Reservation reservation3 = ReservationTestFixture.reservation(
                LocalDateTime.now().plusDays(2).withHour(19).withMinute(0).withSecond(0).withNano(0), 
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(0).withSecond(0).withNano(0), 
                80
        );
        List<Reservation> existingReservations = new ArrayList<Reservation>();
        existingReservations.add(reservation1);
        existingReservations.add(reservation2);
        existingReservations.add(reservation3);
        Reservation newReservation = ReservationTestFixture.reservation(
                LocalDateTime.now().plusDays(2).withHour(18).withMinute(0).withSecond(0).withNano(0), 
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(30).withSecond(0).withNano(0), 
                21
        );
        
        assertThrows(
                InvalidPartySizeException.class, 
                () -> { checker.verifyCapacityNotExceeded(space, existingReservations, newReservation); }
        );
    }

}
