package com.eventmanagement.service;

import com.eventmanagement.dto.*;
import com.eventmanagement.exception.*;
import com.eventmanagement.model.*;
import com.eventmanagement.repository.*;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    public RegistrationService(RegistrationRepository registrationRepository,
                                EventRepository eventRepository, UserRepository userRepository) {
        this.registrationRepository = registrationRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    public RegistrationResponse registerForEvent(Long eventId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));

        if (registrationRepository.existsByUserAndEvent(user, event)) {
            throw new BadRequestException("Already registered for this event");
        }
        if (event.getStatus() == Event.EventStatus.CANCELLED) {
            throw new BadRequestException("Cannot register for a cancelled event");
        }
        if (event.getAvailableSeats() <= 0) {
            throw new BadRequestException("No seats available for this event");
        }

        Registration registration = Registration.builder()
                .user(user).event(event)
                .confirmationCode(UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .status(Registration.RegistrationStatus.CONFIRMED)
                .build();
        event.getAttendees().add(user);
        eventRepository.save(event);
        return toResponse(registrationRepository.save(registration));
    }

    public void cancelRegistration(Long registrationId, String userEmail) {
        Registration registration = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found"));
        if (!registration.getUser().getEmail().equals(userEmail)) {
            throw new BadRequestException("Not authorized to cancel this registration");
        }
        registration.setStatus(Registration.RegistrationStatus.CANCELLED);
        Event event = registration.getEvent();
        event.getAttendees().remove(registration.getUser());
        eventRepository.save(event);
        registrationRepository.save(registration);
    }

    public List<RegistrationResponse> getMyRegistrations(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return registrationRepository.findByUser(user)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<RegistrationResponse> getEventRegistrations(Long eventId, String organizerEmail) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        if (!event.getOrganizer().getEmail().equals(organizerEmail)) {
            throw new BadRequestException("Not authorized to view these registrations");
        }
        return registrationRepository.findByEvent(event)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public RegistrationResponse getByConfirmationCode(String code) {
        Registration r = registrationRepository.findByConfirmationCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found for code: " + code));
        return toResponse(r);
    }

    private RegistrationResponse toResponse(Registration r) {
        return RegistrationResponse.builder()
                .id(r.getId()).confirmationCode(r.getConfirmationCode())
                .status(r.getStatus().name()).registeredAt(r.getRegisteredAt())
                .eventTitle(r.getEvent().getTitle())
                .eventStartDateTime(r.getEvent().getStartDateTime())
                .eventLocation(r.getEvent().getLocation())
                .userName(r.getUser().getName()).userEmail(r.getUser().getEmail()).build();
    }
}
