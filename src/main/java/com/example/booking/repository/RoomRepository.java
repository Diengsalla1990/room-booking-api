package com.example.booking.repository;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.booking.entity.Room;

public interface RoomRepository extends JpaRepository<Room, Long> {
	 // les méthodes de base (findAll, findById, save, delete) suffisent pour l'instant
	@Query("""
	        SELECT r FROM Room r
	        WHERE (:name IS NULL OR LOWER(r.name) LIKE LOWER(CONCAT('%', :name, '%')))
	        AND (:minCapacity IS NULL OR r.capacity >= :minCapacity)
	        AND (:location IS NULL OR LOWER(r.location) LIKE LOWER(CONCAT('%', :location, '%')))
	    """)
	    Page<Room> searchRooms(
	        @Param("name") String name,
	        @Param("minCapacity") Integer minCapacity,
	        @Param("location") String location,
	        Pageable pageable
	    );
}
