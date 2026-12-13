package com.skg.eventorganisers.service.impl;

import com.skg.eventorganisers.dto.request.AddSeatsRequestDTO;
import com.skg.eventorganisers.dto.request.EventRequestDTO;
import com.skg.eventorganisers.dto.response.EventResponseDTO;
import com.skg.eventorganisers.entity.Event;
import com.skg.eventorganisers.entity.enums.EventCategory;
import com.skg.eventorganisers.exception.DuplicateResourceException;
import com.skg.eventorganisers.exception.EventNotFoundException;
import com.skg.eventorganisers.repository.EventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EventServiceImplTest {

    @Mock
    private EventRepository eventRepository;

    private EventServiceImpl eventService;

    @BeforeEach
    void setUp() {
        eventService = new EventServiceImpl(eventRepository);
    }

    private EventRequestDTO eventRequest(String code) {
        EventRequestDTO request = new EventRequestDTO();
        request.setEventCode(code);
        request.setName("Tech Conference");
        request.setDescription("Annual technology conference");
        request.setVenue("Bengaluru Convention Centre");
        request.setCategory(EventCategory.CONFERENCE);
        request.setEventDate(LocalDateTime.now().plusDays(30).withNano(0));
        request.setTicketPrice(new BigDecimal("999.00"));
        request.setTotalSeats(200);
        return request;
    }

    private Event event(Long id) {
        Event event = new Event();
        event.setId(id);
        event.setEventCode("TECH-CONF-2026");
        event.setName("Tech Conference");
        event.setDescription("Annual technology conference");
        event.setVenue("Bengaluru Convention Centre");
        event.setCategory(EventCategory.CONFERENCE);
        event.setEventDate(LocalDateTime.now().plusDays(30).withNano(0));
        event.setEventTime(event.getEventDate().toLocalTime());
        event.setTicketPrice(new BigDecimal("999.00"));
        event.setTotalSeats(200);
        event.setAvailableSeats(200);
        return event;
    }

    @Test
    @DisplayName("Create event copies request data and opens the full seat inventory")
    void createEventInitialisesInventory() {
        EventRequestDTO request = eventRequest("tech-conf-2026");
        when(eventRepository.existsByEventCode("TECH-CONF-2026")).thenReturn(false);
        when(eventRepository.save(any(Event.class))).thenAnswer(inv -> {
            Event e = inv.getArgument(0);
            e.setId(1L);
            return e;
        });

        EventResponseDTO response = eventService.create(request);

        assertThat(response.getEventCode()).isEqualTo("TECH-CONF-2026");
        assertThat(response.getTotalSeats()).isEqualTo(200);
        assertThat(response.getAvailableSeats()).isEqualTo(200);
        assertThat(response.getEventTime()).isEqualTo(response.getEventDate().toLocalTime());
    }

    @Test
    @DisplayName("Duplicate event codes are rejected")
    void duplicateEventCodeIsRejected() {
        EventRequestDTO request = eventRequest("TECH-CONF-2026");
        when(eventRepository.existsByEventCode("TECH-CONF-2026")).thenReturn(true);

        assertThatThrownBy(() -> eventService.create(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("already exists");
        verify(eventRepository, never()).save(any(Event.class));
    }

    @Test
    @DisplayName("Update event changes editable fields and keeps inventory consistent")
    void updateEventKeepsInventoryConsistent() {
        Event existing = event(1L);
        existing.setAvailableSeats(150); // 50 seats already booked
        when(eventRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(eventRepository.save(any(Event.class))).thenAnswer(inv -> inv.getArgument(0));

        EventRequestDTO request = eventRequest("TECH-CONF-2026");
        request.setName("Tech Conference 2026");
        request.setTotalSeats(300);

        EventResponseDTO response = eventService.update(1L, request);

        assertThat(response.getName()).isEqualTo("Tech Conference 2026");
        assertThat(response.getTotalSeats()).isEqualTo(300);
        assertThat(response.getAvailableSeats()).isEqualTo(250);
    }

    @Test
    @DisplayName("Update event cannot shrink capacity below the booked seat count")
    void updateEventCannotShrinkBelowBookedSeats() {
        Event existing = event(1L);
        existing.setAvailableSeats(10); // 190 seats booked
        when(eventRepository.findById(1L)).thenReturn(Optional.of(existing));

        EventRequestDTO request = eventRequest("TECH-CONF-2026");
        request.setTotalSeats(100);

        assertThatThrownBy(() -> eventService.update(1L, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("booked");
    }

    @Test
    @DisplayName("Update event rejects a code that already belongs to another event")
    void updateEventRejectsTakenCode() {
        Event existing = event(1L);
        when(eventRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(eventRepository.existsByEventCode("OTHER-CODE")).thenReturn(true);

        EventRequestDTO request = eventRequest("OTHER-CODE");

        assertThatThrownBy(() -> eventService.update(1L, request))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    @DisplayName("Update of a missing event raises EventNotFoundException")
    void updateMissingEventThrows() {
        when(eventRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> eventService.update(99L, eventRequest("TECH-CONF-2026")))
                .isInstanceOf(EventNotFoundException.class);
    }

    @Test
    @DisplayName("Delete removes the event")
    void deleteRemovesEvent() {
        Event existing = event(1L);
        when(eventRepository.findById(1L)).thenReturn(Optional.of(existing));

        eventService.delete(1L);

        verify(eventRepository).delete(existing);
    }

    @Test
    @DisplayName("Delete of a missing event raises EventNotFoundException")
    void deleteMissingEventThrows() {
        when(eventRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> eventService.delete(99L))
                .isInstanceOf(EventNotFoundException.class);
    }

    @Test
    @DisplayName("Add seats increases total and available inventory")
    void addSeatsIncreasesInventory() {
        Event existing = event(1L);
        existing.setAvailableSeats(50);
        existing.setTotalSeats(200);
        when(eventRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(eventRepository.save(any(Event.class))).thenAnswer(inv -> inv.getArgument(0));

        EventResponseDTO response = eventService.addSeats(1L, new AddSeatsRequestDTO(100));

        assertThat(response.getTotalSeats()).isEqualTo(300);
        assertThat(response.getAvailableSeats()).isEqualTo(150);
    }

    @Test
    @DisplayName("Search delegates to the repository and maps the results")
    void searchDelegatesToRepository() {
        when(eventRepository.searchEvents(any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(List.of(event(1L)));

        List<EventResponseDTO> results = eventService.searchEvents(
                "tech", null, null, null, null, null, null);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).isEqualTo("Tech Conference");
    }

    @Test
    @DisplayName("upcomingOnly filters through the upcoming query")
    void upcomingOnlyUsesUpcomingQuery() {
        when(eventRepository.findUpcoming(any(LocalDateTime.class))).thenReturn(List.of(event(1L)));

        List<EventResponseDTO> results = eventService.getAllEvents(true);

        assertThat(results).hasSize(1);
        verify(eventRepository, never()).findAllOrderedByEventDate();
    }

    @Test
    @DisplayName("All seeded event categories are supported and map cleanly")
    void seededEventCategoriesMapCleanly() {
        List<String> seededCategories = List.of(
                "CONFERENCE", "CONCERT", "THEATRE", "CULTURAL",
                "SPORTS", "LITERARY", "EXHIBITION", "FOOD", "RELIGIOUS"
        );
        List<Event> events = seededCategories.stream().map(cat -> {
            Event e = event(1L);
            e.setCategory(EventCategory.valueOf(cat));
            return e;
        }).toList();
        when(eventRepository.findAllOrderedByEventDate()).thenReturn(events);

        List<EventResponseDTO> results = eventService.getAllEvents(false);

        assertThat(results)
                .extracting(r -> r.getCategory().name())
                .containsExactlyElementsOf(seededCategories);
    }
}
