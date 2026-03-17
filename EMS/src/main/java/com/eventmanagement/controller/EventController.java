package com.eventmanagement.controller;

import com.eventmanagement.dto.*;
import com.eventmanagement.service.EventService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/events")
@CrossOrigin(origins = "*")
public class EventController {

    private final EventService eventService;
    public EventController(EventService eventService) { this.eventService = eventService; }

    @PostMapping
    @PreAuthorize("hasAnyRole('ORGANIZER','ADMIN')")
    public ResponseEntity<ApiResponse<EventResponse>> createEvent(
            @Valid @RequestBody EventRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.success("Event created",
                eventService.createEvent(request, userDetails.getUsername())));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<EventResponse>>> getAllEvents() {
        return ResponseEntity.ok(ApiResponse.success("Events fetched", eventService.getAllEvents()));
    }

    @GetMapping("/available")
    public ResponseEntity<ApiResponse<List<EventResponse>>> getAvailable() {
        return ResponseEntity.ok(ApiResponse.success("Available events", eventService.getAvailableEvents()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EventResponse>> getEvent(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Event fetched", eventService.getEvent(id)));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<EventResponse>>> search(@RequestParam String keyword) {
        return ResponseEntity.ok(ApiResponse.success("Search results", eventService.searchEvents(keyword)));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponse<List<EventResponse>>> byCategory(@PathVariable String category) {
        return ResponseEntity.ok(ApiResponse.success("Events by category", eventService.getEventsByCategory(category)));
    }

    @GetMapping("/my-events")
    @PreAuthorize("hasAnyRole('ORGANIZER','ADMIN')")
    public ResponseEntity<ApiResponse<List<EventResponse>>> myEvents(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.success("My events",
                eventService.getMyEvents(userDetails.getUsername())));
    }

    @GetMapping("/between")
    public ResponseEntity<ApiResponse<List<EventResponse>>> between(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return ResponseEntity.ok(ApiResponse.success("Events in range", eventService.getEventsBetween(from, to)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ORGANIZER','ADMIN')")
    public ResponseEntity<ApiResponse<EventResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody EventRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.success("Event updated",
                eventService.updateEvent(id, request, userDetails.getUsername())));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ORGANIZER','ADMIN')")
    public ResponseEntity<ApiResponse<Void>> cancel(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        eventService.cancelEvent(id, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Event cancelled", null));
    }
}
