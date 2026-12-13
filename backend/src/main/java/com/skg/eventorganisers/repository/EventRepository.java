package com.skg.eventorganisers.repository;

import com.skg.eventorganisers.entity.Event;
import com.skg.eventorganisers.entity.enums.EventCategory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface EventRepository extends JpaRepository<Event, Long> {

    /**
     * Loads an event with a pessimistic write lock (SELECT ... FOR UPDATE) so
     * concurrent booking transactions serialize on the same inventory row.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM Event e WHERE e.id = :id")
    Optional<Event> findByIdForUpdate(@Param("id") Long id);

    boolean existsByEventCode(String eventCode);

    @Query("SELECT e FROM Event e ORDER BY e.eventDate ASC")
    List<Event> findAllOrderedByEventDate();

    @Query("SELECT e FROM Event e WHERE e.eventDate >= :from ORDER BY e.eventDate ASC")
    List<Event> findUpcoming(@Param("from") LocalDateTime from);

    /**
     * Multi-criteria search. Every criterion is optional; {@code null} disables it.
     */
    @Query("SELECT e FROM Event e WHERE "
            + "(:name IS NULL OR LOWER(e.name) LIKE LOWER(CONCAT('%', :name, '%'))) "
            + "AND (:venue IS NULL OR LOWER(e.venue) LIKE LOWER(CONCAT('%', :venue, '%'))) "
            + "AND (:category IS NULL OR e.category = :category) "
            + "AND (:dateFrom IS NULL OR e.eventDate >= :dateFrom) "
            + "AND (:dateTo IS NULL OR e.eventDate <= :dateTo) "
            + "AND (:minPrice IS NULL OR e.ticketPrice >= :minPrice) "
            + "AND (:maxPrice IS NULL OR e.ticketPrice <= :maxPrice) "
            + "ORDER BY e.eventDate ASC")
    List<Event> searchEvents(@Param("name") String name,
                             @Param("venue") String venue,
                             @Param("category") EventCategory category,
                             @Param("dateFrom") LocalDateTime dateFrom,
                             @Param("dateTo") LocalDateTime dateTo,
                             @Param("minPrice") BigDecimal minPrice,
                             @Param("maxPrice") BigDecimal maxPrice);

    /**
     * Atomically decreases the available seat count. The guard clause makes the
     * statement safe under concurrency: the update affects zero rows when there
     * is not enough inventory, which the service translates into a conflict.
     */
    @Modifying
    @Query("UPDATE Event e SET e.availableSeats = e.availableSeats - :seats, e.updatedAt = CURRENT_TIMESTAMP "
            + "WHERE e.id = :id AND e.availableSeats >= :seats")
    int decreaseAvailableSeats(@Param("id") Long id, @Param("seats") int seats);

    /**
     * Atomically returns seats to inventory (cancellation). The guard clause
     * protects the invariant available_seats &lt;= total_seats.
     */
    @Modifying
    @Query("UPDATE Event e SET e.availableSeats = e.availableSeats + :seats, e.updatedAt = CURRENT_TIMESTAMP "
            + "WHERE e.id = :id AND e.availableSeats + :seats <= e.totalSeats")
    int increaseAvailableSeats(@Param("id") Long id, @Param("seats") int seats);
}
