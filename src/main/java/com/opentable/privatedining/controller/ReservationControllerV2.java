package com.opentable.privatedining.controller;

import com.opentable.privatedining.dto.ReservationDTO;
import com.opentable.privatedining.mapper.ReservationMapper;
import com.opentable.privatedining.model.Reservation;
import com.opentable.privatedining.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v2/reservations")
@Tag(name = "Reservation", description = "Reservation management API V2")
public class ReservationControllerV2 {

    private final ReservationService reservationService;
    private final ReservationMapper reservationMapper;

    public ReservationControllerV2(ReservationService reservationService, ReservationMapper reservationMapper) {
        this.reservationService = reservationService;
        this.reservationMapper = reservationMapper;
    }

    @PostMapping
    @Operation(summary = "Create new reservation V2", description = "Create a new reservation in the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Reservation created successfully",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ReservationDTO.class))),
            @ApiResponse(responseCode = "400", description = "Unable to make reservation due to validation"),
            @ApiResponse(responseCode = "404", description = "Restaurant or space not found"),
            @ApiResponse(responseCode = "409", description = "Reservation time slot conflicts with existing reservation")
    })
    public ResponseEntity<ReservationDTO> createReservation(
            @Parameter(description = "Reservation object to be created", required = true)
            @RequestBody ReservationDTO reservationDTO) {
        Reservation reservation = reservationMapper.toModel(reservationDTO);
        Reservation savedReservation = reservationService.createReservationV2(reservation);
        return ResponseEntity.status(HttpStatus.CREATED).body(reservationMapper.toDTO(savedReservation));
    }
}