package com.example.booking.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.booking.dto.BookingDto;
import com.example.booking.dto.PageResponse;
import com.example.booking.entity.Booking;
import com.example.booking.entity.Room;
import com.example.booking.entity.User;
import com.example.booking.exception.BookingConflictException;
import com.example.booking.exception.ResourceNotFoundException;
import com.example.booking.repository.BookingRepository;
import com.example.booking.repository.RoomRepository;
import com.example.booking.repository.UserReposity;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BookingService {

	private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final UserReposity userRepository;
    
    // ─── Créer une réservation ───────────────────────────────────────────────

    @Transactional
    public BookingDto.Response createBooking(BookingDto.CreateRequest request) {

        // 1. Récupérer l'utilisateur connecté (via Spring Security)
        User currentUser = getCurrentUser();

        // 2. Vérifier que la salle existe
        Room room = roomRepository.findById(request.roomId())
            .orElseThrow(() -> new ResourceNotFoundException("Salle introuvable : " + request.roomId()));

        // 3. Validation métier : startTime doit être avant endTime
        if (!request.startTime().isBefore(request.endTime())) {
            throw new IllegalArgumentException("La date de début doit être avant la date de fin");
        }

        // 4. Validation métier : pas de réservation dans le passé
        if (request.startTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Impossible de réserver dans le passé");
        }

        // 5. Vérification du chevauchement ← la règle métier clé
        boolean overlap = bookingRepository.existsOverlappingBooking(
            room.getId(),
            request.startTime(),
            request.endTime()
        );

        if (overlap) {
            throw new BookingConflictException("Cette salle est déjà réservée sur ce créneau");
        }

        // 6. Créer et sauvegarder
        Booking booking = Booking.builder()
            .room(room)
            .user(currentUser)
            .title(request.title())
            .startTime(request.startTime())
            .endTime(request.endTime())
            .status(Booking.BookingStatus.CONFIRMED)
            .build();

        Booking saved = bookingRepository.save(booking);
        return toResponse(saved);
    }
    
    // ─── Helpers privés ──────────────────────────────────────────────────────

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext()
            .getAuthentication()
            .getName(); // Spring Security stocke l'email dans le "name"
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable"));
    }
    
    @Transactional
    public BookingDto.Response cancelBooking(Long bookingId) {

        User currentUser = getCurrentUser();

        Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable : " + bookingId));

        boolean isOwner = booking.getUser().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == User.Role.ADMIN;

        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("Vous ne pouvez pas annuler cette réservation");
        }

        if (booking.getStatus() == Booking.BookingStatus.CANCELLED) {
            throw new IllegalStateException("Cette réservation est déjà annulée");
        }

        booking.setStatus(Booking.BookingStatus.CANCELLED);
        return toResponse(bookingRepository.save(booking));
    }
    
 // ─── Mes réservations ─────────────────────────────────────────────

    public List<BookingDto.Response> getMyBookings() {
        User currentUser = getCurrentUser();
        return bookingRepository
            .findByUserIdOrderByStartTimeDesc(currentUser.getId())
            .stream()
            .map(this::toResponse)
            .toList();
    }
    
 // ─── Réservations d'une salle ─────────────────────────────────────

    public List<BookingDto.Response> getBookingsByRoom(Long roomId) {
        if (!roomRepository.existsById(roomId)) {
            throw new ResourceNotFoundException("Salle introuvable : " + roomId);
        }
        return bookingRepository
            .findByRoomIdOrderByStartTimeAsc(roomId)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    private BookingDto.Response toResponse(Booking booking) {
        return new BookingDto.Response(
            booking.getId(),
            booking.getRoom().getId(),
            booking.getRoom().getName(),
            booking.getTitle(),
            booking.getStartTime(),
            booking.getEndTime(),
            booking.getStatus()
        );
    }
    
    public PageResponse<BookingDto.Response> getMyBookings(
    	    Booking.BookingStatus status,
    	    int page,
    	    int size
    	) {
    	    User currentUser = getCurrentUser();

    	    Pageable pageable = PageRequest.of(page, size);

    	    return PageResponse.from(
    	        bookingRepository.findByUserIdWithFilters(
    	            currentUser.getId(),
    	            status,
    	            pageable
    	        ).map(this::toResponse)
    	    );
    	}
}
