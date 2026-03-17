package com.eventmanagement.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RegistrationResponse {
    private Long id;
    private String confirmationCode;
    private String status;
    private LocalDateTime registeredAt;
    private String eventTitle;
    private LocalDateTime eventStartDateTime;
    private String eventLocation;
    private String userName;
    private String userEmail;
}
