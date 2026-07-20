package com.example.booking.dto;

import java.time.LocalDateTime;

import com.example.booking.entity.Booking;

public class BookingDto {
	public record Response(
	        Long id,
	        Long roomId,
	        String roomName,
	        String title,
	        LocalDateTime startTime,
	        LocalDateTime endTime,
	        Booking.BookingStatus status
	    ) {}

	    public record CreateRequest(
	        @jakarta.validation.constraints.NotNull Long roomId,
	        @jakarta.validation.constraints.NotBlank String title,
	        @jakarta.validation.constraints.NotNull LocalDateTime startTime,
	        @jakarta.validation.constraints.NotNull LocalDateTime endTime
	    ) {}

}
