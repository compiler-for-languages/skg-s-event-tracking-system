package com.skg.eventorganisers.repository;

import com.skg.eventorganisers.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUserIdOrderByBookingDateDesc(Long userId);

    List<Booking> findByEventIdOrderByBookingDateDesc(Long eventId);

    /**
     * Fetches the next value of the booking reference sequence maintained by
     * PostgreSQL (created in the initial Flyway migration).
     */
    @Query(value = "SELECT nextval('booking_reference_seq')", nativeQuery = true)
    Long nextBookingReferenceSequence();
}
