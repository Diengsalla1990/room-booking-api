package com.example.booking.controller;

import lombok.RequiredArgsConstructor;


import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import com.example.booking.dto.PageResponse;
import com.example.booking.dto.RoomDto;
import com.example.booking.service.RoomService;

import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
@Tag(name = "Chambre", description = "Gestion des chambres")
public class RoomController {
	
	private final RoomService roomService;
	

    @GetMapping
    @Operation(summary = "Liste des salles avec filtres et pagination")
    public PageResponse<RoomDto.Response> getAll(
        @RequestParam(required = false) String name,
        @RequestParam(required = false) Integer minCapacity,
        @RequestParam(required = false) String location,
        @RequestParam(defaultValue = "0")  int page,
        @RequestParam(defaultValue = "10") int size
    ) {
        return roomService.searchRooms(name, minCapacity, location, page, size);
    }

    @GetMapping("/{id}")
    public RoomDto.Response getById(@PathVariable Long id) {
        return roomService.getRoomById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Créer une chambre",
            responses = {
                @ApiResponse(responseCode = "201", description = "chambre créée"),
                @ApiResponse(responseCode = "400", description = "Données invalides")
            }
        )
    public RoomDto.Response create(@RequestBody @Valid RoomDto.CreateRequest request) {
        return roomService.createRoom(request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Annuler une chambre",
            responses = {
                @ApiResponse(responseCode = "200", description = "Chambre annulée"),
                @ApiResponse(responseCode = "403", description = "Non autorisé"),
                @ApiResponse(responseCode = "404", description = "Chambre introuvable")
            }
        )
    public void delete(@PathVariable Long id) {
        roomService.deleteRoom(id);
    }
    
   

}
