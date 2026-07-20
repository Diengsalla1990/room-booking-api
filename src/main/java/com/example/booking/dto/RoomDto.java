package com.example.booking.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;


public class RoomDto {
	
	public record Response(
	        Long id,
	        String name,
	        int capacity,
	        String location,
	        String equipment
	    ) {}
	
	public record CreateRequest(
	        @NotBlank String name,
	        @Min(1) int capacity,
	        String location,
	        String equipment
	    ) {}

}
