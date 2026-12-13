package com.skg.eventorganisers.service;

import com.skg.eventorganisers.dto.request.AddSeatsRequestDTO;
import com.skg.eventorganisers.dto.request.EventRequestDTO;
import com.skg.eventorganisers.dto.response.EventResponseDTO;
import com.skg.eventorganisers.entity.enums.EventCategory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface EventService {

    EventResponseDTO create(EventRequestDTO request);

    List<EventResponseDTO> getAllEvents(boolean upcomingOnly);

    List<EventResponseDTO> searchEvents(String name,
                                        String venue,
                                        EventCategory category,
                                        LocalDateTime dateFrom,
                                        LocalDateTime dateTo,
                                        BigDecimal minPrice,
                                        BigDecimal maxPrice);

    EventResponseDTO getEvent(Long id);

    EventResponseDTO update(Long id, EventRequestDTO request);

    void delete(Long id);

    EventResponseDTO addSeats(Long id, AddSeatsRequestDTO request);
}
