package com.eventmanagement.service;

import com.eventmanagement.dto.*;
import com.eventmanagement.exception.*;
import com.eventmanagement.model.*;
import com.eventmanagement.repository.*;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    public EventService(EventRepository eventRepository, UserRepository userRepository) {
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    public EventResponse createEvent(EventRequest request, String organizerEmail) {
        User organizer = userRepository.findByEmail(organizerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Event event = Event.builder()
                .title(request.getTitle()).description(request.getDescription())
                .startDateTime(request.getStartDateTime()).endDateTime(request.getEndDateTime())
                .location(request.getLocation()).capacity(request.getCapacity())
                .ticketPrice(request.getTicketPrice())
                .category(request.getCategory() != null ? Event.EventCategory.valueOf(request.getCategory()) : null)
                .organizer(organizer).build();
        return toResponse(eventRepository.save(event));
    }

    public EventResponse getEvent(Long id) {
        return toResponse(eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id)));
    }

    public List<EventResponse> getAllEvents() {
        return eventRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<EventResponse> getAvailableEvents() {
        return eventRepository.findAvailableEvents().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<EventResponse> searchEvents(String keyword) {
        return eventRepository.findByTitleContainingIgnoreCase(keyword)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<EventResponse> getEventsByCategory(String category) {
        return eventRepository.findByCategory(Event.EventCategory.valueOf(category.toUpperCase()))
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<EventResponse> getMyEvents(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return eventRepository.findByOrganizer(user).stream().map(this::toResponse).collect(Collectors.toList());
    }

    public EventResponse updateEvent(Long id, EventRequest request, String email) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        if (!event.getOrganizer().getEmail().equals(email)) {
            throw new BadRequestException("Not authorized to update this event");
        }
        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setStartDateTime(request.getStartDateTime());
        event.setEndDateTime(request.getEndDateTime());
        event.setLocation(request.getLocation());
        event.setCapacity(request.getCapacity());
        event.setTicketPrice(request.getTicketPrice());
        if (request.getStatus() != null) event.setStatus(Event.EventStatus.valueOf(request.getStatus()));
        if (request.getCategory() != null) event.setCategory(Event.EventCategory.valueOf(request.getCategory()));
        return toResponse(eventRepository.save(event));
    }

    public void cancelEvent(Long id, String email) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        if (!event.getOrganizer().getEmail().equals(email)) {
            throw new BadRequestException("Not authorized to cancel this event");
        }
        event.setStatus(Event.EventStatus.CANCELLED);
        eventRepository.save(event);
    }

    public List<EventResponse> getEventsBetween(LocalDateTime from, LocalDateTime to) {
        return eventRepository.findEventsBetween(from, to)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    private EventResponse toResponse(Event e) {
        return EventResponse.builder()
                .id(e.getId()).title(e.getTitle()).description(e.getDescription())
                .startDateTime(e.getStartDateTime()).endDateTime(e.getEndDateTime())
                .location(e.getLocation()).capacity(e.getCapacity())
                .availableSeats(e.getAvailableSeats()).ticketPrice(e.getTicketPrice())
                .status(e.getStatus().name())
                .category(e.getCategory() != null ? e.getCategory().name() : null)
                .organizerName(e.getOrganizer().getName())
                .organizerEmail(e.getOrganizer().getEmail())
                .attendeeCount(e.getAttendees().size()).build();
    }
}
