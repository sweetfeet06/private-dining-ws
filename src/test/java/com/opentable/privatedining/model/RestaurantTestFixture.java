package com.opentable.privatedining.model;

import java.time.LocalTime;

import org.bson.types.ObjectId;

public class RestaurantTestFixture {
    public static Restaurant restaurant(
            String name, Integer capacity, LocalTime openingTime,
            LocalTime closingTime
    ) {
        return restaurant(
                ObjectId.get(), name, "4 some street, somecity, somestate, postCode", "cuisineType",
                Integer.valueOf("50"), openingTime, closingTime
        );
    }
    
    public static Restaurant restaurant(
            ObjectId id, String name, String address, String cusineType, Integer capacity, LocalTime openingTime,
            LocalTime closingTime
    ) {
        Restaurant restaurant = new Restaurant(
                name, address, cusineType,
                capacity, openingTime, closingTime
        );
        restaurant.setId(id);
        
        return restaurant;
    }
}
