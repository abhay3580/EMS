package com.eventmanagement.config;

import com.eventmanagement.model.*;
import com.eventmanagement.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.LocalDateTime;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(UserRepository userRepo, EventRepository eventRepo,
                               VenueRepository venueRepo, PasswordEncoder encoder) {
        return args -> {
            if (userRepo.count() == 0) {
                User admin = User.builder()
                    .name("Admin User").email("admin@ems.com")
                    .password(encoder.encode("admin123")).role(User.Role.ADMIN).build();
                User organizer = User.builder()
                    .name("Event Organizer").email("organizer@ems.com")
                    .password(encoder.encode("org123")).role(User.Role.ORGANIZER).build();
                User user = User.builder()
                    .name("John Doe").email("john@ems.com")
                    .password(encoder.encode("user123")).role(User.Role.USER).build();
                userRepo.save(admin);
                userRepo.save(organizer);
                userRepo.save(user);

                Event event1 = Event.builder()
                    .title("Spring Boot Conference 2025")
                    .description("A full-day conference on Spring Boot best practices and microservices.")
                    .startDateTime(LocalDateTime.now().plusDays(30))
                    .endDateTime(LocalDateTime.now().plusDays(30).plusHours(8))
                    .location("Tech Hub, Mumbai")
                    .capacity(200).ticketPrice(499.0)
                    .category(Event.EventCategory.CONFERENCE)
                    .status(Event.EventStatus.UPCOMING)
                    .organizer(organizer).build();

                Event event2 = Event.builder()
                    .title("Java Workshop for Beginners")
                    .description("Hands-on Java programming workshop for beginners.")
                    .startDateTime(LocalDateTime.now().plusDays(15))
                    .endDateTime(LocalDateTime.now().plusDays(15).plusHours(6))
                    .location("Code Academy, Pune")
                    .capacity(50).ticketPrice(199.0)
                    .category(Event.EventCategory.WORKSHOP)
                    .status(Event.EventStatus.UPCOMING)
                    .organizer(organizer).build();

                eventRepo.save(event1);
                eventRepo.save(event2);

                Venue venue = Venue.builder()
                    .name("Tech Hub Auditorium").address("123 Tech Street")
                    .city("Mumbai").state("Maharashtra").maxCapacity(500)
                    .contactEmail("venue@techhub.com").contactPhone("+91-9876543210")
                    .amenities("Projector, WiFi, AC, Parking").build();
                venueRepo.save(venue);

                System.out.println("=== Sample data loaded ===");
                System.out.println("Admin: admin@ems.com / admin123");
                System.out.println("Organizer: organizer@ems.com / org123");
                System.out.println("User: john@ems.com / user123");
            }
        };
    }
}
