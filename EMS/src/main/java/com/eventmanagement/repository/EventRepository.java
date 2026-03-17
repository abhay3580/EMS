package com.eventmanagement.repository;

import com.eventmanagement.model.Event;
import com.eventmanagement.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findByOrganizer(User organizer);
    List<Event> findByStatus(Event.EventStatus status);
    List<Event> findByCategory(Event.EventCategory category);
    List<Event> findByTitleContainingIgnoreCase(String keyword);

    @Query("SELECT e FROM Event e WHERE e.startDateTime >= :from AND e.startDateTime <= :to")
    List<Event> findEventsBetween(LocalDateTime from, LocalDateTime to);

    @Query("SELECT e FROM Event e WHERE SIZE(e.attendees) < e.capacity AND e.status = 'UPCOMING'")
    List<Event> findAvailableEvents();

    List<Event> findByLocationContainingIgnoreCase(String location);
}
