package com.skg.eventorganisers.service.impl;

import com.skg.eventorganisers.dto.request.AddSeatsRequestDTO;
import com.skg.eventorganisers.dto.request.EventRequestDTO;
import com.skg.eventorganisers.dto.response.EventResponseDTO;
import com.skg.eventorganisers.entity.Event;
import com.skg.eventorganisers.entity.enums.EventCategory;
import com.skg.eventorganisers.exception.DuplicateResourceException;
import com.skg.eventorganisers.exception.EventNotFoundException;
import com.skg.eventorganisers.mapper.EventMapper;
import com.skg.eventorganisers.repository.EventRepository;
import com.skg.eventorganisers.service.EventService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Event catalogue management. Seat inventory changes performed here are
 * additive only; ticket reservations are handled by {@code BookingServiceImpl}.
 */
@Service
public class EventServiceImpl implements EventService {

    private final EventRepository eventRepository;

    public EventServiceImpl(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Override
    @Transactional
    public EventResponseDTO create(EventRequestDTO request) {
        String eventCode = normalizeEventCode(request.getEventCode());
        if (eventRepository.existsByEventCode(eventCode)) {
            throw new DuplicateResourceException("Event code already exists: " + eventCode);
        }

        Event event = new Event();
        event.setEventCode(eventCode);
        EventMapper.applyRequest(event, request);
        event.setAvailableSeats(event.getTotalSeats());

        return EventMapper.toResponse(eventRepository.save(event));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventResponseDTO> getAllEvents(boolean upcomingOnly) {
        List<Event> events = upcomingOnly
                ? eventRepository.findUpcoming(LocalDateTime.now())
                : eventRepository.findAllOrderedByEventDate();
        return events.stream().map(EventMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventResponseDTO> searchEvents(String name,
                                               String venue,
                                               EventCategory category,
                                               LocalDateTime dateFrom,
                                               LocalDateTime dateTo,
                                               BigDecimal minPrice,
                                               BigDecimal maxPrice) {
        return eventRepository
                .searchEvents(trimToNull(name), trimToNull(venue), category, dateFrom, dateTo, minPrice, maxPrice)
                .stream()
                .map(EventMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EventResponseDTO getEvent(Long id) {
        return EventMapper.toResponse(findEvent(id));
    }

    @Override
    @Transactional
    public EventResponseDTO update(Long id, EventRequestDTO request) {
        Event event = findEvent(id);
        String eventCode = normalizeEventCode(request.getEventCode());

        if (!event.getEventCode().equals(eventCode) && eventRepository.existsByEventCode(eventCode)) {
            throw new DuplicateResourceException("Event code already exists: " + eventCode);
        }

        int bookedSeats = event.getTotalSeats() - event.getAvailableSeats();
        if (request.getTotalSeats() < bookedSeats) {
            throw new IllegalArgumentException(
                    "Total seats cannot be lower than the " + bookedSeats + " already booked seat(s)");
        }

        event.setEventCode(eventCode);
        EventMapper.applyRequest(event, request);
        event.setAvailableSeats(event.getTotalSeats() - bookedSeats);

        return EventMapper.toResponse(eventRepository.save(event));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Event event = findEvent(id);
        eventRepository.delete(event);
    }

    @Override
    @Transactional
    public EventResponseDTO addSeats(Long id, AddSeatsRequestDTO request) {
        Event event = findEvent(id);
        int seats = request.getSeats();
        event.setTotalSeats(event.getTotalSeats() + seats);
        event.setAvailableSeats(event.getAvailableSeats() + seats);
        return EventMapper.toResponse(eventRepository.save(event));
    }

    private Event findEvent(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new EventNotFoundException(id));
    }

    private String normalizeEventCode(String eventCode) {
        return eventCode.trim().toUpperCase();
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
