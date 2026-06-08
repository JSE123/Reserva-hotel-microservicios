package com.hotel.booking.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotel.booking.client.RoomClient;
import com.hotel.booking.client.UserClient;
import com.hotel.booking.dtos.RoomDTO;
import com.hotel.booking.dtos.UserDTO;
import com.hotel.booking.dtos.createBookingDTO;
import com.hotel.booking.enums.RoomStatus;
import com.hotel.booking.persistence.Booking;
import com.hotel.booking.repository.BookingRepository;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class BookingIControllerntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RoomClient roomClient;

    @MockitoBean
    private UserClient userClient;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void cleanDatabase() {

        bookingRepository.deleteAll();

    }

    @Test
    void shouldCreateBookingSuccessfully() throws Exception {
        createBookingDTO request = new createBookingDTO(
                "testuser",
                1L,
                LocalDate.of(2026, 6, 10),
                LocalDate.of(2026, 6, 12));

        RoomDTO room = new RoomDTO(
                1L,
                "Room 1",
                "Description",
                RoomStatus.AVAILABLE,
                50.0);

        UserDTO user = new UserDTO(
                1L,
                "testuser",
                "password@mail.com");

        when(roomClient.getRoomById(1L))
                .thenReturn(room);

        when(userClient.getUserByUsername("testuser"))
                .thenReturn(user);

        mockMvc.perform(

                post("/bookings/create")

                        .with(
                                SecurityMockMvcRequestPostProcessors.jwt())

                        .contentType(MediaType.APPLICATION_JSON)

                        .content(
                                objectMapper.writeValueAsString(request))

        )

                .andExpect(status().isOk())

                .andExpect(
                        content().string(
                                "Booking created for room: Room 1"));

        List<Booking> bookings = bookingRepository.findAll();

        assertEquals(1, bookings.size());

        Booking savedBooking = bookings.getFirst();

        assertEquals(100.0, savedBooking.getTotalAmount());

        verify(roomClient)
                .occupyRoom(1L);
    }

}
