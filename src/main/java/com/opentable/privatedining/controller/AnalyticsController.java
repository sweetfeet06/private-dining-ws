package com.opentable.privatedining.controller;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import org.bson.types.ObjectId;
import org.springframework.core.io.InputStreamResource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.opentable.privatedining.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

@RestController
@RequestMapping("/v1/reports")
public class AnalyticsController {
    
    private final ReportService reportService;
    
    public AnalyticsController(ReportService reportService) {
        this.reportService = reportService;
    }
    
    @GetMapping("restaurant/{id}")
    @Operation(summary = "Get usage report for restaurant by ID", description = "Create a restaurant usage report by its unique identifier")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Created report",
                    content = @Content(
                            mediaType = MediaType.TEXT_PLAIN_VALUE, 
                            schema = @Schema(type = "string"), 
                            examples = @ExampleObject(
                                    name = "Restaurant usage report",
                                    summary = "A list of the reservations",
                                    value = "Reservation header\nReservation details"
                                ))),
            @ApiResponse(responseCode = "404", description = "Restaurant not found"),
            @ApiResponse(responseCode = "500", description = "Unable to create the report")
    })
    public ResponseEntity<InputStreamResource> getRestaurantReportById(
            @Parameter(description = "ID of the restaurant to produce usage report", required = true)
            @PathVariable(name="id") String restaurantId,
            @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end
    ){
        String report = reportService.createReservationReport(new ObjectId(restaurantId), start, end);
        InputStream inputStream = new ByteArrayInputStream(report.getBytes(StandardCharsets.UTF_8));
        InputStreamResource resource = new InputStreamResource(inputStream);
        HttpHeaders headers = headers(restaurantId, report);

        return new ResponseEntity<>(resource, headers, HttpStatus.OK);
    }

    private HttpHeaders headers(String restaurantId, String report) {
        // Set headers for the file download
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, String.format("attachment; filename=restaurant-{}-usage.csv", restaurantId));
        headers.add(HttpHeaders.CONTENT_TYPE, MediaType.TEXT_PLAIN_VALUE);
        headers.add(HttpHeaders.CONTENT_LENGTH, String.valueOf(report.length()));
        return headers;
    }

}
