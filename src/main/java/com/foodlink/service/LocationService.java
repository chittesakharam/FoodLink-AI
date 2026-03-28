package com.foodlink.service;

import com.foodlink.entity.Location;
import com.foodlink.entity.User;
import com.foodlink.repository.LocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service

public class LocationService {

    @Autowired private LocationRepository locationRepository;

    private static final double EARTH_RADIUS_KM = 6371;

    public void saveUserLocation(User user, double latitude, double longitude) {
        Location location = locationRepository.findByUserId(user.getId()).orElse(new Location());
        location.setUser(user);
        location.setLatitude(latitude);
        location.setLongitude(longitude);
        locationRepository.save(location);
    }

    public Optional<Location> getUserLocation(Long userId) {
        return locationRepository.findByUserId(userId);
    }

    public List<User> findNearbyUsers(double latitude, double longitude, double maxDistanceKm) {
        List<Location> allLocations = locationRepository.findAll();
        
        return allLocations.stream()
                .filter(loc -> calculateDistance(latitude, longitude, loc.getLatitude(), loc.getLongitude()) <= maxDistanceKm)
                .map(Location::getUser)
                .collect(Collectors.toList());
    }

    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        
        lat1 = Math.toRadians(lat1);
        lat2 = Math.toRadians(lat2);
        
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.sin(dLon / 2) * Math.sin(dLon / 2) * Math.cos(lat1) * Math.cos(lat2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return EARTH_RADIUS_KM * c;
    }
}

