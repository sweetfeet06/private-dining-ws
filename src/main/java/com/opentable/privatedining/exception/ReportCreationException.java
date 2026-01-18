package com.opentable.privatedining.exception;

import org.bson.types.ObjectId;

public class ReportCreationException extends RuntimeException {

    public ReportCreationException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public ReportCreationException(ObjectId restaurantId, Throwable cause) {
        super("Unable to create report for restaurant" + restaurantId, cause);
    }  
}