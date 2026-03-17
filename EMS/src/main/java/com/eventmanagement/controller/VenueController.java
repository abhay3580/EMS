package com.eventmanagement.controller;

import com.eventmanagement.dto.ApiResponse;
import com.eventmanagement.model.Venue;
import com.eventmanagement.service.VenueService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/venues")
@CrossOrigin(origins = "*")
public class VenueController {

    private final VenueService venueService;
    public VenueController(VenueService venueService) { this.venueService = venueService; }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Venue>> create(@RequestBody Venue venue) {
        return ResponseEntity.ok(ApiResponse.success("Venue created", venueService.createVenue(venue)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Venue>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("Venues fetched", venueService.getAllVenues()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Venue>> get(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Venue fetched", venueService.getVenue(id)));
    }

    @GetMapping("/city/{city}")
    public ResponseEntity<ApiResponse<List<Venue>>> byCity(@PathVariable String city) {
        return ResponseEntity.ok(ApiResponse.success("Venues in " + city, venueService.getVenuesByCity(city)));
    }

    @GetMapping("/capacity/{min}")
    public ResponseEntity<ApiResponse<List<Venue>>> byCapacity(@PathVariable int min) {
        return ResponseEntity.ok(ApiResponse.success("Venues with capacity >= " + min, venueService.getVenuesByCapacity(min)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Venue>> update(@PathVariable Long id, @RequestBody Venue venue) {
        return ResponseEntity.ok(ApiResponse.success("Venue updated", venueService.updateVenue(id, venue)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        venueService.deleteVenue(id);
        return ResponseEntity.ok(ApiResponse.success("Venue deleted", null));
    }
}
