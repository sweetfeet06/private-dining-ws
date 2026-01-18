package com.opentable.privatedining.service;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.bson.types.ObjectId;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.stereotype.Service;

import com.opencsv.bean.StatefulBeanToCsv;
import com.opencsv.bean.StatefulBeanToCsvBuilder;
import com.opencsv.exceptions.CsvDataTypeMismatchException;
import com.opencsv.exceptions.CsvRequiredFieldEmptyException;
import com.opentable.privatedining.exception.ReportCreationException;
import com.opentable.privatedining.exception.RestaurantNotFoundException;
import com.opentable.privatedining.model.Reservation;
import com.opentable.privatedining.model.Restaurant;
import com.opentable.privatedining.repository.ReservationRepository;

@Service
public class ReportService {
        private final ReservationRepository reservationRepository;
        
        private final RestaurantService restaurantService;
    
    public ReportService(ReservationRepository reservationRepository, RestaurantService restaurantService) {
        this.reservationRepository = reservationRepository;
        this.restaurantService = restaurantService;
    }
    
    private Comparator<Reservation> reservationComparator = Comparator.comparing(Reservation::getStartTime)
            .thenComparing(Reservation::getEndTime);

    public String createReservationReport(ObjectId restaurantId, LocalDateTime start, LocalDateTime end) {
        String report = null;
        Restaurant restaurant = restaurant(restaurantId);
        try (Writer writer = new StringWriter()) {
            List<Reservation> orderedReservations = orderReservations(reservations(restaurant, start, end));
            
            StatefulBeanToCsv<Reservation> beanToCsv = new StatefulBeanToCsvBuilder<Reservation>(writer)
                    .build();
            beanToCsv.write(orderedReservations);
            report = writer.toString();
        } catch (IOException| CsvDataTypeMismatchException | CsvRequiredFieldEmptyException e) {
            throw new ReportCreationException("Unable to create report for restaurant" + restaurant.getId(), e);
        }
        return report;
    }
   

    private Restaurant restaurant(ObjectId restaurantId) {
        Optional<com.opentable.privatedining.model.Restaurant> restaurantOpt = 
                restaurantService.getRestaurantById(restaurantId);
        if (restaurantOpt.isEmpty()) {
            throw new RestaurantNotFoundException(restaurantId);
        }

        return restaurantOpt.get();
    }

    private List<Reservation> reservations(Restaurant restaurant, LocalDateTime start, LocalDateTime end) {
            List<Reservation> reservationsForRestaurant = reservationsForRestaurant(restaurant);
            return reservationsForRestaurant.stream()
                    .filter(reservation -> 
                            reservation.getStartTime().isBefore(end) && 
                                reservation.getEndTime().isAfter(start)
                    )
                    .collect(Collectors.toList());
        }

    private List<Reservation> reservationsForRestaurant(Restaurant restaurant) {
        Reservation probe = new Reservation();
        probe.setRestaurantId(restaurant.getId()); 

        // Configure the matcher
        ExampleMatcher matcher = ExampleMatcher.matching()
                .withIgnoreNullValues();
          
        Example<Reservation> example = Example.of(probe, matcher);
        return reservationRepository.findAll(example);
    }

    private List<Reservation> orderReservations(List<Reservation> reservations) {
        List<Reservation> orderedReservations = new ArrayList<Reservation>(reservations);
        orderedReservations.sort(reservationComparator);
        return orderedReservations;
    }

}
