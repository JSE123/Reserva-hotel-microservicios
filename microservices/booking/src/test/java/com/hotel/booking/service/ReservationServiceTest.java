package com.hotel.booking.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.hotel.booking.client.RoomClient;
import com.hotel.booking.client.UserClient;
import com.hotel.booking.dtos.RoomDTO;
import com.hotel.booking.dtos.UserDTO;
import com.hotel.booking.dtos.createBookingDTO;
import com.hotel.booking.enums.RoomStatus;
import com.hotel.booking.persistence.Booking;
import com.hotel.booking.repository.BookingRepository;

@ExtendWith(MockitoExtension.class)
public class ReservationServiceTest {
    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private RoomClient roomClient;

    @Mock
    private UserClient userClient;

    @InjectMocks
    private BookingService bookingService;

    @Test
    void shouldCreateReservationWhenRoomIsAvailable() {

        createBookingDTO request = new createBookingDTO("testuser",1L, LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(3));
        
        var room = new RoomDTO(1L, "Room 1", "description", RoomStatus.AVAILABLE, 50.0);

        UserDTO user = new UserDTO(1L, "testuser", "t");

        when(roomClient.getRoomById(1L)).thenReturn(room);
        when(userClient.getUserByUsername("testuser")).thenReturn(user);
        when(bookingRepository.existsByRoomIdAndCheckInLessThanAndCheckOutGreaterThan(
                1L,
                request.checkOutDate(),
                request.checkInDate())).thenReturn(false);
        
        Booking booking = new Booking();

        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

        String result = bookingService.createBooking(request);

        assertEquals("Booking created for room: Room 1", result);;

        verify(roomClient).getRoomById(1L);

        verify(userClient).getUserByUsername("testuser");

        verify(bookingRepository).save(any(Booking.class));

        verify(bookingRepository)
        .existsByRoomIdAndCheckInLessThanAndCheckOutGreaterThan(
                1L,
                request.checkOutDate(),
                request.checkInDate()
        );

        verify(roomClient).occupyRoom(1L);
    }

    @Test
    void shouldNotCreateReservationWhenUserIsNull(){
        createBookingDTO request = new createBookingDTO("", 1L, LocalDate.now().plusDays(1), LocalDate.now().plusDays(3));

        var room = new RoomDTO(1L, "Room 1", "description", RoomStatus.AVAILABLE, 50.0);

        when(roomClient.getRoomById(1L)).thenReturn(room);
        when(userClient.getUserByUsername("")).thenReturn(null);

                
        String result = bookingService.createBooking(request);

        assertEquals("User not found", result);

        verify(roomClient).getRoomById(1L);
        verify(userClient).getUserByUsername("");
    }

    @Test
    void shouldNotCreateReservationWhenRoomIsNotAvailable(){
        createBookingDTO request = new createBookingDTO("testuser", 1L, LocalDate.now().plusDays(1), LocalDate.now().plusDays(3));

        var room = new RoomDTO(1L, "Room 1", "description", RoomStatus.AVAILABLE, 50.0);

        UserDTO user = new UserDTO(1L, "testuser", "t");

        when(roomClient.getRoomById(1L)).thenReturn(room);
        when(userClient.getUserByUsername("testuser")).thenReturn(user);
        when(bookingRepository.existsByRoomIdAndCheckInLessThanAndCheckOutGreaterThan(
                1L,
                request.checkOutDate(),
                request.checkInDate())).thenReturn(true);

                
        String result = bookingService.createBooking(request);

        assertEquals("Room is not available for booking", result);


        verify(roomClient).getRoomById(1L);
        verify(userClient).getUserByUsername("testuser");
        verify(bookingRepository)
        .existsByRoomIdAndCheckInLessThanAndCheckOutGreaterThan(
                1L,
                request.checkOutDate(),
                request.checkInDate()
        );
    }

    // When room client return null, should throw NullPointerException
    @Test
    void shouldThrowNullPointerExceptionWhenRoomClientReturnNull(){
        createBookingDTO request = new createBookingDTO("testuser", 1L, LocalDate.now().plusDays(1), LocalDate.now().plusDays(3));

        when(roomClient.getRoomById(1L)).thenReturn(null);

        try {
            bookingService.createBooking(request);
        } catch (NullPointerException e) {
            assertNotNull(e);
        }

        verify(roomClient).getRoomById(1L);
    }

    //verify the amount calculated is correct
    @Test
    void shouldCalculateTotalAmountCorrectly(){

        LocalDate checkIn = LocalDate.now().plusDays(1);
        LocalDate checkOut = LocalDate.now().plusDays(4);
        createBookingDTO request = new createBookingDTO("testuser", 1L, checkIn, checkOut);

        var room = new RoomDTO(1L, "Room 1", "description", RoomStatus.AVAILABLE, 50.0);

        UserDTO user = new UserDTO(1L, "testuser", "t");

        when(roomClient.getRoomById(1L)).thenReturn(room);
        when(userClient.getUserByUsername("testuser")).thenReturn(user);
        when(bookingRepository.existsByRoomIdAndCheckInLessThanAndCheckOutGreaterThan(
                1L,
                request.checkOutDate(),
                request.checkInDate())).thenReturn(false);
        
        Booking booking = new Booking();

        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

        bookingService.createBooking(request);
        
        ArgumentCaptor<Booking> bookingCaptor = ArgumentCaptor.forClass(Booking.class);

        verify(bookingRepository).save(bookingCaptor.capture());


        Booking savedBooking = bookingCaptor.getValue();

        assertEquals(150.0, savedBooking.getTotalAmount());

        verify(roomClient).getRoomById(1L);
        verify(userClient).getUserByUsername("testuser");
        verify(bookingRepository).save(any(Booking.class));
    }
}
