package com.eventmanagement.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EventRequest {
    @NotBlank
    private String title;
    private String description;
    @NotNull
    private LocalDateTime startDateTime;
    @NotNull
    private LocalDateTime endDateTime;
    @NotBlank
    private String location;
    @Min(1)
    private int capacity;
    private double ticketPrice;
    private String status;
    private String category;
}
