package com.eventmanagement.service;

import com.eventmanagement.exception.ResourceNotFoundException;
import com.eventmanagement.model.Venue;
import com.eventmanagement.repository.VenueRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class VenueService {

    private final VenueRepository venueRepository;

    public VenueService(VenueRepository venueRepository) {
        this.venueRepository = venueRepository;
    }

    public Venue createVenue(Venue venue) { return venueRepository.save(venue); }

    public Venue getVenue(Long id) {
        return venueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venue not found: " + id));
    }

    public List<Venue> getAllVenues() { return venueRepository.findAll(); }

    public List<Venue> getVenuesByCity(String city) { return venueRepository.findByCityIgnoreCase(city); }

    public List<Venue> getVenuesByCapacity(int minCapacity) {
        return venueRepository.findByMaxCapacityGreaterThanEqual(minCapacity);
    }

    public Venue updateVenue(Long id, Venue updated) {
        Venue venue = getVenue(id);
        venue.setName(updated.getName()); venue.setAddress(updated.getAddress());
        venue.setCity(updated.getCity()); venue.setState(updated.getState());
        venue.setMaxCapacity(updated.getMaxCapacity());
        venue.setContactEmail(updated.getContactEmail());
        venue.setContactPhone(updated.getContactPhone());
        venue.setAmenities(updated.getAmenities());
        return venueRepository.save(venue);
    }

    public void deleteVenue(Long id) {
        getVenue(id);
        venueRepository.deleteById(id);
    }
}
