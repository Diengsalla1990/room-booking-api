package com.example.booking.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import com.example.booking.dto.BookingDto;
import com.example.booking.dto.PageResponse;
import com.example.booking.entity.Booking;
import com.example.booking.service.BookingService;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@Tag(name = "Réservations", description = "Gestion des réservations de salles")
public class BookingController {
	
	private final BookingService bookingService;

    // Créer une réservation
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Créer une réservation",
            responses = {
                @ApiResponse(responseCode = "201", description = "Réservation créée"),
                @ApiResponse(responseCode = "409", description = "Créneau déjà réservé"),
                @ApiResponse(responseCode = "400", description = "Données invalides")
            }
        )
    public BookingDto.Response create(@RequestBody @Valid BookingDto.CreateRequest request) {
        return bookingService.createBooking(request);
    }

    // Annuler une réservation
    @PatchMapping("/{id}/cancel")
    @Operation(
            summary = "Annuler une réservation",
            responses = {
                @ApiResponse(responseCode = "200", description = "Réservation annulée"),
                @ApiResponse(responseCode = "403", description = "Non autorisé"),
                @ApiResponse(responseCode = "404", description = "Réservation introuvable")
            }
        )
    public BookingDto.Response cancel(@PathVariable Long id) {
        return bookingService.cancelBooking(id);
    }

    // Mes réservations (utilisateur connecté)
    @GetMapping("/my")
    @Operation(summary = "Mes réservations", description = "Retourne toutes les réservations de l'utilisateur connecté")
    public PageResponse<BookingDto.Response> getMyBookings(
    	    @RequestParam(required = false) Booking.BookingStatus status,
    	    @RequestParam(defaultValue = "0")  int page,
    	    @RequestParam(defaultValue = "10") int size
    	) {
    	    return bookingService.getMyBookings(status, page, size);
    	}
    
 // Réservations d'une salle (pour afficher le calendrier)
    @GetMapping("/room/{roomId}")
    @Operation(summary = "Réservations d'une salle")
    public List<BookingDto.Response> getByRoom(@PathVariable Long roomId) {
        return bookingService.getBookingsByRoom(roomId);
    }

}
