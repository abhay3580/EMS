package com.eventmanagement.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EventResponse {
    private Long id;
    private String title;
    private String description;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private String location;
    private int capacity;
    private int availableSeats;
    private double ticketPrice;
    private String status;
    private String category;
    private String organizerName;
    private String organizerEmail;
    private int attendeeCount;
}
