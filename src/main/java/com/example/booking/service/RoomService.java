package com.example.booking.service;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.example.booking.dto.PageResponse;
import com.example.booking.dto.RoomDto;
import com.example.booking.entity.Room;
import com.example.booking.exception.ResourceNotFoundException;
import com.example.booking.repository.RoomRepository;

import java.util.List;

@Service
@RequiredArgsConstructor

public class RoomService {
	
	private final RoomRepository roomRepository;

    public List<RoomDto.Response> getAllRooms() {
        return roomRepository.findAll()
            .stream()
            .map(this::toResponse)
            .toList();
    }
    
    public RoomDto.Response getRoomById(Long id) {
        return roomRepository.findById(id)
            .map(this::toResponse)
            .orElseThrow(() -> new ResourceNotFoundException("Salle introuvable : " + id));
    }

    public RoomDto.Response createRoom(RoomDto.CreateRequest request) {
        Room room = Room.builder()
            .name(request.name())
            .capacity(request.capacity())
            .location(request.location())
            .equipment(request.equipment())
            .build();
        return toResponse(roomRepository.save(room));
    }
    
    public void deleteRoom(Long id) {
        if (!roomRepository.existsById(id)) {
            throw new ResourceNotFoundException("Salle introuvable : " + id);
        }
        roomRepository.deleteById(id);
    }

    private RoomDto.Response toResponse(Room room) {
        return new RoomDto.Response(
            room.getId(),
            room.getName(),
            room.getCapacity(),
            room.getLocation(),
            room.getEquipment()
        );
    }
    
    public PageResponse<RoomDto.Response> searchRooms(
            String name,
            Integer minCapacity,
            String location,
            int page,
            int size
        ) {
            Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("name").ascending()   // tri par nom par défaut
            );

            return PageResponse.from(
                roomRepository.searchRooms(name, minCapacity, location, pageable)
                    .map(this::toResponse)
            );
        }

    
    
}
