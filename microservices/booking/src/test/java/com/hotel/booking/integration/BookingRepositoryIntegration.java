package com.hotel.booking.integration;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
// import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import com.hotel.booking.persistence.Booking;
import com.hotel.booking.repository.BookingRepository;

import jakarta.transaction.Transactional;


// @DataJpaTest
@ActiveProfiles("test")
@Transactional
public class BookingRepositoryIntegration {
     @Autowired
    private BookingRepository bookingRepository;

    @Test
    void shouldSaveBooking() {

        Booking booking = Booking.builder()
                .roomId(1L)
                .userId(1L)
                .totalAmount(100.0)
                .build();

        Booking saved =
                bookingRepository.save(booking);

        assertNotNull(saved.getId());
    }
}
