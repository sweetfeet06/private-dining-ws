package com.opentable.privatedining.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.opentable.privatedining.exception.GlobalExceptionHandler;
import com.opentable.privatedining.exception.ReportCreationException;
import com.opentable.privatedining.exception.RestaurantNotFoundException;
import com.opentable.privatedining.service.ReportService;

@WebMvcTest({AnalyticsController.class, GlobalExceptionHandler.class})
class AnalyticsControllerTest {
    @MockBean
    private ReportService reportService;

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() throws Exception {
    }

    @AfterEach
    void tearDown() throws Exception {
    }

    @Test
    void shouldReturnNotFoundIfRestaurantIsNotFound() throws Exception {
     // Given
        ObjectId restaurantId = ObjectId.get();
        LocalDateTime start = LocalDateTime.now();
        LocalDateTime end = LocalDateTime.now();
        when(reportService.createReservationReport(restaurantId, start, end)).thenThrow(new RestaurantNotFoundException(restaurantId));

        // When & Then
        mockMvc.perform(
                get("/v1/reports/restaurant/" + restaurantId.toString())
                .param("start", start.format(DateTimeFormatter.ISO_DATE_TIME))
                .param("end", end.format(DateTimeFormatter.ISO_DATE_TIME))
        ).andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn500IfReportCannotBeCreate() throws Exception {
     // Given
        ObjectId restaurantId = ObjectId.get();
        LocalDateTime start = LocalDateTime.now();
        LocalDateTime end = LocalDateTime.now();
        when(reportService.createReservationReport(restaurantId, start, end)).thenThrow(new ReportCreationException(restaurantId, new Throwable("some exception")));

        // When & Then
        mockMvc.perform(
                get("/v1/reports/restaurant/" + restaurantId.toString())
                .param("start", start.format(DateTimeFormatter.ISO_DATE_TIME))
                .param("end", end.format(DateTimeFormatter.ISO_DATE_TIME))
        ).andExpect(status().is5xxServerError());
    }

    @Test
    void shouldReturnReport() throws Exception {
        // Given
        ObjectId restaurantId = ObjectId.get();
        LocalDateTime start = LocalDateTime.now();
        LocalDateTime end = LocalDateTime.now();
        String reportContent = "A report";
        
        when(reportService.createReservationReport(restaurantId, start, end)).thenReturn(reportContent);

        // When & Then
        MvcResult result = mockMvc.perform(
                get("/v1/reports/restaurant/" + restaurantId.toString())
                    .param("start", start.format(DateTimeFormatter.ISO_DATE_TIME))
                    .param("end", end.format(DateTimeFormatter.ISO_DATE_TIME))
        ).andExpect(status().is2xxSuccessful())
            .andExpect(content().contentType(MediaType.TEXT_PLAIN_VALUE))
            .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, String.format("attachment; filename=restaurant-{}-usage.csv", restaurantId))) // Verify headers
            .andReturn();
        String actualContent = result.getResponse().getContentAsString();
        assertThat(actualContent).isEqualTo(reportContent);
    }
    
}
