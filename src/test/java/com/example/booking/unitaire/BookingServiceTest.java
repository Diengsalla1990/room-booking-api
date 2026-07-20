package com.example.booking.unitaire;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import com.example.booking.dto.BookingDto;
import com.example.booking.entity.Booking;
import com.example.booking.entity.Room;
import com.example.booking.entity.User;
import com.example.booking.exception.BookingConflictException;
import com.example.booking.exception.ResourceNotFoundException;
import com.example.booking.repository.BookingRepository;
import com.example.booking.repository.RoomRepository;
import com.example.booking.repository.UserReposity;
import com.example.booking.service.BookingService;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// ✅ Active Mockito — pas besoin de Spring, c'est ultra rapide
@ExtendWith(MockitoExtension.class)
public class BookingServiceTest {

    // ✅ @Mock crée un faux objet — on contrôle ce qu'il retourne
    @Mock private BookingRepository bookingRepository;
    @Mock private RoomRepository roomRepository;
    @Mock private UserReposity userRepository;

    // ✅ @InjectMocks crée le vrai BookingService et injecte les mocks dedans
    @InjectMocks private BookingService bookingService;

    // Données de test réutilisables
    private User currentUser;
    private Room room;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

     @BeforeEach
    void setUp() {
        // On crée un user et une salle de test
        currentUser = User.builder()
            .id(1L)
            .email("jean@test.com")
            .role(User.Role.USER)
            .build();

        room = Room.builder()
            .id(1L)
            .name("Salle Einstein")
            .capacity(10)
            .build();

        startTime = LocalDateTime.now().plusHours(1);
        endTime   = LocalDateTime.now().plusHours(2);

        // On simule un utilisateur connecté dans Spring Security
        mockSecurityContext("jean@test.com");
    }


    // ─── Tests de création ───────────────────────────────────────────

    @Test
    @DisplayName("Devrait créer une réservation valide")
    void shouldCreateBookingSuccessfully() {
        // GIVEN — on définit ce que retournent les mocks
        when(userRepository.findByEmail("jean@test.com"))
            .thenReturn(Optional.of(currentUser));
        when(roomRepository.findById(1L))
            .thenReturn(Optional.of(room));
        when(bookingRepository.existsOverlappingBooking(1L, startTime, endTime))
            .thenReturn(false);  // pas de chevauchement
        when(bookingRepository.save(any(Booking.class)))
            .thenAnswer(invocation -> {
                Booking b = invocation.getArgument(0);
                b.setId(1L);  // simule l'ID généré par la base
                return b;
            });

        // WHEN — on appelle la méthode à tester
        BookingDto.CreateRequest request = new BookingDto.CreateRequest(
            1L, "Réunion équipe", startTime, endTime
        );
        BookingDto.Response response = bookingService.createBooking(request);

        // THEN — on vérifie le résultat
        assertThat(response).isNotNull();
        assertThat(response.roomId()).isEqualTo(1L);
        assertThat(response.title()).isEqualTo("Réunion équipe");
        assertThat(response.status()).isEqualTo(Booking.BookingStatus.CONFIRMED);

        // On vérifie que save() a bien été appelé exactement une fois
        verify(bookingRepository, times(1)).save(any(Booking.class));
    }


     @Test
    @DisplayName("Devrait rejeter si le créneau est déjà réservé")
    void shouldThrowWhenOverlappingBooking() {
        // GIVEN
        when(userRepository.findByEmail("jean@test.com"))
            .thenReturn(Optional.of(currentUser));
        when(roomRepository.findById(1L))
            .thenReturn(Optional.of(room));
        when(bookingRepository.existsOverlappingBooking(1L, startTime, endTime))
            .thenReturn(true);  // ← chevauchement détecté

        // WHEN + THEN
        BookingDto.CreateRequest request = new BookingDto.CreateRequest(
            1L, "Réunion", startTime, endTime
        );

        // On vérifie que l'exception est bien levée avec le bon message
        assertThatThrownBy(() -> bookingService.createBooking(request))
            .isInstanceOf(BookingConflictException.class)
            .hasMessageContaining("déjà réservée");

        // On vérifie que save() n'a PAS été appelé
        verify(bookingRepository, never()).save(any());
    }

      void shouldThrowWhenStartTimeIsInPast() {
        // GIVEN
        when(userRepository.findByEmail("jean@test.com"))
            .thenReturn(Optional.of(currentUser));
        when(roomRepository.findById(1L))
            .thenReturn(Optional.of(room));

        LocalDateTime pastStart = LocalDateTime.now().minusHours(1); // ← dans le passé
        LocalDateTime pastEnd   = LocalDateTime.now().plusHours(1);

        // WHEN + THEN
        BookingDto.CreateRequest request = new BookingDto.CreateRequest(
            1L, "Réunion", pastStart, pastEnd
        );

        assertThatThrownBy(() -> bookingService.createBooking(request))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("passé");
    }

     @Test
    @DisplayName("Devrait rejeter si startTime est après endTime")
    void shouldThrowWhenStartTimeIsAfterEndTime() {
        // GIVEN
        when(userRepository.findByEmail("jean@test.com"))
            .thenReturn(Optional.of(currentUser));
        when(roomRepository.findById(1L))
            .thenReturn(Optional.of(room));

        LocalDateTime wrongStart = LocalDateTime.now().plusHours(2);
        LocalDateTime wrongEnd   = LocalDateTime.now().plusHours(1); // ← end avant start

        // WHEN + THEN
        BookingDto.CreateRequest request = new BookingDto.CreateRequest(
            1L, "Réunion", wrongStart, wrongEnd
        );

        assertThatThrownBy(() -> bookingService.createBooking(request))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("début doit être avant");
    }

     @Test
    @DisplayName("Devrait rejeter si la salle n'existe pas")
    void shouldThrowWhenRoomNotFound() {
        // GIVEN
        when(userRepository.findByEmail("jean@test.com"))
            .thenReturn(Optional.of(currentUser));
        when(roomRepository.findById(99L))
            .thenReturn(Optional.empty()); // ← salle inexistante

        // WHEN + THEN
        BookingDto.CreateRequest request = new BookingDto.CreateRequest(
            99L, "Réunion", startTime, endTime
        );

        assertThatThrownBy(() -> bookingService.createBooking(request))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("Salle introuvable");
    }

    // ─── Tests d'annulation ──────────────────────────────────────────

    @Test
    @DisplayName("Le propriétaire devrait pouvoir annuler sa réservation")
    void ownerShouldCancelBooking() {
        // GIVEN
        Booking booking = Booking.builder()
            .id(1L)
            .user(currentUser)
            .room(room)
            .status(Booking.BookingStatus.CONFIRMED)
            .startTime(startTime)
            .endTime(endTime)
            .title("Réunion")
            .build();

        when(userRepository.findByEmail("jean@test.com"))
            .thenReturn(Optional.of(currentUser));
        when(bookingRepository.findById(1L))
            .thenReturn(Optional.of(booking));
        when(bookingRepository.save(any()))
            .thenAnswer(i -> i.getArgument(0));

        // WHEN
        BookingDto.Response response = bookingService.cancelBooking(1L);

        // THEN
        assertThat(response.status()).isEqualTo(Booking.BookingStatus.CANCELLED);
    }

     @Test
    @DisplayName("Un autre user ne devrait pas pouvoir annuler la réservation")
    void otherUserShouldNotCancelBooking() {
        // GIVEN — la réservation appartient à un autre user (id=2)
        User otherUser = User.builder().id(2L).email("autre@test.com").role(User.Role.USER).build();
        Booking booking = Booking.builder()
            .id(1L)
            .user(otherUser)   // ← appartient à otherUser
            .room(room)
            .status(Booking.BookingStatus.CONFIRMED)
            .build();

        // currentUser (id=1) est connecté
        when(userRepository.findByEmail("jean@test.com"))
            .thenReturn(Optional.of(currentUser));
        when(bookingRepository.findById(1L))
            .thenReturn(Optional.of(booking));

        // WHEN + THEN
        assertThatThrownBy(() -> bookingService.cancelBooking(1L))
            .isInstanceOf(org.springframework.security.access.AccessDeniedException.class);
    }






    // ─── Helper privé ────────────────────────────────────────────────

    private void mockSecurityContext(String email) {
        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);
        when(authentication.getName()).thenReturn(email);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
    }
    
}
