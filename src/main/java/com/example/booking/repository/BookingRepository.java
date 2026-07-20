package com.example.booking.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.booking.entity.Booking;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Toutes les réservations d'un user
    List<Booking> findByUserIdOrderByStartTimeDesc(Long userId);

    // Toutes les réservations d'une salle
    List<Booking> findByRoomIdOrderByStartTimeAsc(Long roomId);
    
 // ⚠️ La requête clé : détection de chevauchement
    @Query("""
        SELECT COUNT(b) > 0 FROM Booking b
        WHERE b.room.id = :roomId
        AND b.status = 'CONFIRMED'
        AND b.startTime < :endTime
        AND b.endTime > :startTime
    """)
    
    boolean existsOverlappingBooking(
            @Param("roomId") Long roomId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
        );
    
    
    // Avec pagination + filtre par statut
    @Query("""
        SELECT b FROM Booking b
        WHERE b.user.id = :userId
        AND (:status IS NULL OR b.status = :status)
        ORDER BY b.startTime DESC
    """)
    Page<Booking> findByUserIdWithFilters(
        @Param("userId") Long userId,
        @Param("status") Booking.BookingStatus status,
        Pageable pageable
    );

   

    
   
}
