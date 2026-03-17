package com.eventmanagement.controller;

import com.eventmanagement.dto.*;
import com.eventmanagement.service.RegistrationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/registrations")
@CrossOrigin(origins = "*")
public class RegistrationController {

    private final RegistrationService registrationService;
    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping("/event/{eventId}")
    public ResponseEntity<ApiResponse<RegistrationResponse>> register(
            @PathVariable Long eventId,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.success("Registered successfully",
                registrationService.registerForEvent(eventId, userDetails.getUsername())));
    }

    @DeleteMapping("/{registrationId}")
    public ResponseEntity<ApiResponse<Void>> cancel(
            @PathVariable Long registrationId,
            @AuthenticationPrincipal UserDetails userDetails) {
        registrationService.cancelRegistration(registrationId, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Registration cancelled", null));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<RegistrationResponse>>> myRegistrations(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.success("My registrations",
                registrationService.getMyRegistrations(userDetails.getUsername())));
    }

    @GetMapping("/event/{eventId}")
    @PreAuthorize("hasAnyRole('ORGANIZER','ADMIN')")
    public ResponseEntity<ApiResponse<List<RegistrationResponse>>> eventRegistrations(
            @PathVariable Long eventId,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.success("Event registrations",
                registrationService.getEventRegistrations(eventId, userDetails.getUsername())));
    }

    @GetMapping("/confirm/{code}")
    public ResponseEntity<ApiResponse<RegistrationResponse>> byCode(@PathVariable String code) {
        return ResponseEntity.ok(ApiResponse.success("Registration found",
                registrationService.getByConfirmationCode(code)));
    }
}
