package com.opentable.privatedining.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Example;

import com.opentable.privatedining.exception.RestaurantNotFoundException;
import com.opentable.privatedining.model.Reservation;
import com.opentable.privatedining.model.ReservationTestFixture;
import com.opentable.privatedining.model.Restaurant;
import com.opentable.privatedining.model.RestaurantTestFixture;
import com.opentable.privatedining.repository.ReservationRepository;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private RestaurantService restaurantService;

    @InjectMocks
    private ReportService reportService;

    @Test
    void shouldNotProduceReportIfRestaurantNotFound() {
        ObjectId restaurantId = ObjectId.get();
        when(restaurantService.getRestaurantById(restaurantId)).thenThrow(new RestaurantNotFoundException(restaurantId));

        //when
        //then
        assertThrows(RestaurantNotFoundException.class, () -> {
            reportService.createReservationReport(
                    restaurantId, 
                    LocalDateTime.now().plusDays(1).withHour(20).withMinute(0).withSecond(0).withNano(0),
                    LocalDateTime.now().plusDays(2).withHour(20).withMinute(30).withSecond(0).withNano(0)
           );
        });
        
    }

    @SuppressWarnings("unchecked")
    @Test
    void shouldProduceReport() {
        UUID spaceId = UUID.randomUUID();
        Restaurant restaurant = RestaurantTestFixture.restaurant(
                "someRestaurant", Integer.valueOf(50), LocalTime.of(10,  0), LocalTime.of(23,  0)
        );
        Reservation reservation1 = ReservationTestFixture.reservation(
                restaurant.getId(),
                spaceId,
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(0).withSecond(0).withNano(0), 
                LocalDateTime.now().plusDays(2).withHour(21).withMinute(30).withSecond(0).withNano(0), 
                75
        );
        Reservation reservation2 = ReservationTestFixture.reservation(
                restaurant.getId(),
                spaceId,
                LocalDateTime.now().plusDays(1).withHour(20).withMinute(0).withSecond(0).withNano(0), 
                LocalDateTime.now().plusDays(1).withHour(21).withMinute(30).withSecond(0).withNano(0), 
                75
        );
        Reservation reservation3 = ReservationTestFixture.reservation(
                restaurant.getId(),
                spaceId,
                LocalDateTime.now().plusDays(2).withHour(18).withMinute(0).withSecond(0).withNano(0), 
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(30).withSecond(0).withNano(0), 
                75
       );
        List<Reservation> reservations = new ArrayList<Reservation>();
        reservations.add(reservation1);
        reservations.add(reservation2);
        reservations.add(reservation3);
        when(restaurantService.getRestaurantById(restaurant.getId())).thenReturn(Optional.of(restaurant));
        when(reservationRepository.findAll(any(Example.class))).thenReturn(reservations);

        //when
        String result = reportService.createReservationReport(
                restaurant.getId(), 
                LocalDateTime.now().plusDays(1).withHour(20).withMinute(0).withSecond(0).withNano(0),
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(30).withSecond(0).withNano(0)
        );

        //then
        String[] resultLines = result.split("\n");
        assertEquals(4, resultLines.length); //reservation lines + header
        assertEquals(
                "\"CUSTOMEREMAIL\",\"ENDTIME\",\"ID\",\"PARTYSIZE\",\"RESTAURANTID\",\"SPACEID\",\"STARTTIME\",\"STATUS\""
                , resultLines[0]
        );
        assertEquals(
                "\"" + reservation2.getCustomerEmail() + "\",\"" + reservation2.getEndTime() + "\",\"\",\"" + reservation2.getPartySize() + "\",\"" + reservation2.getRestaurantId() + "\",\"" + reservation2.getSpaceId() + "\",\"" + reservation2.getStartTime() + "\",\"" + reservation2.getStatus() + "\"", 
                resultLines[1]
        );
        assertEquals(
                "\"" + reservation3.getCustomerEmail() + "\",\"" + reservation3.getEndTime() + "\",\"\",\"" + reservation3.getPartySize() + "\",\"" + reservation3.getRestaurantId() + "\",\"" + reservation3.getSpaceId() + "\",\"" + reservation3.getStartTime() + "\",\"" + reservation3.getStatus() + "\"", 
                resultLines[2]
        );
        assertEquals(
                "\"" + reservation1.getCustomerEmail() + "\",\"" + reservation1.getEndTime() + "\",\"\",\"" + reservation1.getPartySize() + "\",\"" + reservation1.getRestaurantId() + "\",\"" + reservation1.getSpaceId() + "\",\"" + reservation1.getStartTime() + "\",\"" + reservation1.getStatus() + "\"", 
                resultLines[3]
       );
    }

    @SuppressWarnings("unchecked")
    @Test
    void shouldProduceReportAndOnlyIncludeReservationsOverlapingProvidedWindow() {
        UUID spaceId = UUID.randomUUID();
        Restaurant restaurant = RestaurantTestFixture.restaurant(
                "someRestaurant", Integer.valueOf(50), LocalTime.of(10,  0), LocalTime.of(23,  0)
        );
        Reservation reservation1 = ReservationTestFixture.reservation(
                restaurant.getId(),
                spaceId,
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(0).withSecond(0).withNano(0), 
                LocalDateTime.now().plusDays(2).withHour(21).withMinute(30).withSecond(0).withNano(0), 
                75
        );
        Reservation reservation2 = ReservationTestFixture.reservation(
                restaurant.getId(),
                spaceId,
                LocalDateTime.now().plusDays(1).withHour(20).withMinute(0).withSecond(0).withNano(0), 
                LocalDateTime.now().plusDays(1).withHour(21).withMinute(30).withSecond(0).withNano(0), 
                75
        );
        Reservation reservation3 = ReservationTestFixture.reservation(
                restaurant.getId(),
                spaceId,
                LocalDateTime.now().plusDays(2).withHour(18).withMinute(0).withSecond(0).withNano(0), 
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(30).withSecond(0).withNano(0), 
                75
        );
        List<Reservation> reservations = new ArrayList<Reservation>();
        reservations.add(reservation1);
        reservations.add(reservation2);
        reservations.add(reservation3);
        when(restaurantService.getRestaurantById(restaurant.getId())).thenReturn(Optional.of(restaurant));
        when(reservationRepository.findAll(any(Example.class))).thenReturn(reservations);

        //when
        String result = reportService.createReservationReport(
                restaurant.getId(), 
                LocalDateTime.now().plusDays(1).withHour(20).withMinute(0).withSecond(0).withNano(0),
                LocalDateTime.now().plusDays(2).withHour(19).withMinute(0).withSecond(0).withNano(0)
       );

        //then
        String[] resultLines = result.split("\n");
        assertEquals(3, resultLines.length); //reservation lines + header
        assertEquals(
                "\"CUSTOMEREMAIL\",\"ENDTIME\",\"ID\",\"PARTYSIZE\",\"RESTAURANTID\",\"SPACEID\",\"STARTTIME\",\"STATUS\""
                , resultLines[0]
        );
        assertEquals(
                "\"" + reservation2.getCustomerEmail() + "\",\"" + reservation2.getEndTime() + "\",\"\",\"" + reservation2.getPartySize() + "\",\"" + reservation2.getRestaurantId() + "\",\"" + reservation2.getSpaceId() + "\",\"" + reservation2.getStartTime() + "\",\"" + reservation2.getStatus() + "\"", 
                resultLines[1]
        );
        assertEquals(
                "\"" + reservation3.getCustomerEmail() + "\",\"" + reservation3.getEndTime() + "\",\"\",\"" + reservation3.getPartySize() + "\",\"" + reservation3.getRestaurantId() + "\",\"" + reservation3.getSpaceId() + "\",\"" + reservation3.getStartTime() + "\",\"" + reservation3.getStatus() + "\"", 
                resultLines[2]
        );
    }


    @SuppressWarnings("unchecked")
    @Test
    void shouldProduceEmptyReportIfNoReservationsProvidedWindowIsBeforeReservations() {
        UUID spaceId = UUID.randomUUID();
        Restaurant restaurant = RestaurantTestFixture.restaurant(
                "someRestaurant", Integer.valueOf(50), LocalTime.of(10,  0), LocalTime.of(23,  0)
        );
        Reservation reservation1 = ReservationTestFixture.reservation(
                restaurant.getId(),
                spaceId,
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(0).withSecond(0).withNano(0), 
                LocalDateTime.now().plusDays(2).withHour(21).withMinute(30).withSecond(0).withNano(0), 
                75
        );
        Reservation reservation2 = ReservationTestFixture.reservation(
                restaurant.getId(),
                spaceId,
                LocalDateTime.now().plusDays(1).withHour(20).withMinute(0).withSecond(0).withNano(0), 
                LocalDateTime.now().plusDays(1).withHour(21).withMinute(30).withSecond(0).withNano(0), 
                75
        );
        Reservation reservation3 = ReservationTestFixture.reservation(
                restaurant.getId(),
                spaceId,
                LocalDateTime.now().plusDays(2).withHour(18).withMinute(0).withSecond(0).withNano(0), 
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(30).withSecond(0).withNano(0), 
                75
        );
        List<Reservation> reservations = new ArrayList<Reservation>();
        reservations.add(reservation1);
        reservations.add(reservation2);
        reservations.add(reservation3);
        when(restaurantService.getRestaurantById(restaurant.getId())).thenReturn(Optional.of(restaurant));
        when(reservationRepository.findAll(any(Example.class))).thenReturn(reservations);

        //when
        String result = reportService.createReservationReport(
                restaurant.getId(), 
                LocalDateTime.now().withHour(17).withMinute(0).withSecond(0).withNano(0),
                LocalDateTime.now().withHour(23).withMinute(0).withSecond(0).withNano(0)
        );

        //then
        String[] resultLines = result.split("\n");
        assertEquals(1, resultLines.length); // header
        assertEquals(
                ""
                , resultLines[0]
        );
    }

    @SuppressWarnings("unchecked")
    @Test
    void shouldProduceEmptyReportIfNoReservationsProvidedWindowIsAftereReservations() {
        UUID spaceId = UUID.randomUUID();
        Restaurant restaurant = RestaurantTestFixture.restaurant(
                "someRestaurant", Integer.valueOf(50), LocalTime.of(10,  0), LocalTime.of(23,  0)
        );
        Reservation reservation1 = ReservationTestFixture.reservation(
                restaurant.getId(),
                spaceId,
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(0).withSecond(0).withNano(0), 
                LocalDateTime.now().plusDays(2).withHour(21).withMinute(30).withSecond(0).withNano(0), 
                75
       );
        Reservation reservation2 = ReservationTestFixture.reservation(
                restaurant.getId(),
                spaceId,
                LocalDateTime.now().plusDays(1).withHour(20).withMinute(0).withSecond(0).withNano(0), 
                LocalDateTime.now().plusDays(1).withHour(21).withMinute(30).withSecond(0).withNano(0), 
                75
       );
        Reservation reservation3 = ReservationTestFixture.reservation(
                restaurant.getId(),
                spaceId,
                LocalDateTime.now().plusDays(2).withHour(18).withMinute(0).withSecond(0).withNano(0), 
                LocalDateTime.now().plusDays(2).withHour(20).withMinute(30).withSecond(0).withNano(0), 
                75
       );
        List<Reservation> reservations = new ArrayList<Reservation>();
        reservations.add(reservation1);
        reservations.add(reservation2);
        reservations.add(reservation3);
        when(restaurantService.getRestaurantById(restaurant.getId())).thenReturn(Optional.of(restaurant));
        when(reservationRepository.findAll(any(Example.class))).thenReturn(reservations);

        //when
        String result = reportService.createReservationReport(
                restaurant.getId(), 
                LocalDateTime.now().plusDays(3).withHour(17).withMinute(0).withSecond(0).withNano(0),
                LocalDateTime.now().plusDays(5).withHour(23).withMinute(0).withSecond(0).withNano(0)
       );

        //then
        String[] resultLines = result.split("\n");
        assertEquals(1, resultLines.length); // header
        assertEquals(
                ""
                , resultLines[0]
       );
    }

}
