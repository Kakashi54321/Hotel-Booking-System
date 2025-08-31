package com.booking.recruitment.hotel.service.impl;

import com.booking.recruitment.hotel.exception.BadRequestException;
import com.booking.recruitment.hotel.exception.ElementNotFoundException;
import com.booking.recruitment.hotel.model.Hotel;
import com.booking.recruitment.hotel.repository.HotelRepository;
import com.booking.recruitment.hotel.service.HotelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
class DefaultHotelService implements HotelService {
  private final HotelRepository hotelRepository;

  @Autowired
  DefaultHotelService(HotelRepository hotelRepository) {
    this.hotelRepository = hotelRepository;
  }

  @Override
  public List<Hotel> getAllHotels() {
    return hotelRepository.findAll();
  }

  @Override
  public List<Hotel> getHotelsByCity(Long cityId) {
    return hotelRepository.findAll().stream()
        .filter((hotel) -> cityId.equals(hotel.getCity().getId()))
        .collect(Collectors.toList());
  }

  @Override
  public Hotel createNewHotel(Hotel hotel) {
    if (hotel.getId() != null) {
      throw new BadRequestException("The ID must not be provided when creating a new Hotel");
    }

    return hotelRepository.save(hotel);
  }
  
  @Override
  public Optional<Hotel> getHotelById(Long id) {
    return hotelRepository.findById(id)
        .filter(hotel -> !hotel.isDeleted());
  }
  
  @Override
  public void deleteHotel(Long id) {
    Hotel hotel = hotelRepository.findById(id)
        .orElseThrow(() -> new ElementNotFoundException("Hotel with id " + id + " not found"));
    
    hotel.setDeleted(true);
    hotelRepository.save(hotel);
  }
  
  @Override
  public List<Hotel> searchHotelsByCity(Long cityId, String sortBy) {
    if (!"distance".equals(sortBy)) {
      throw new BadRequestException("Invalid sortBy parameter. Only 'distance' is supported.");
    }
    
    // Get non-deleted hotels for the city
    List<Hotel> hotels = hotelRepository.findAll().stream()
        .filter(hotel -> !hotel.isDeleted())
        .filter((hotel) -> cityId.equals(hotel.getCity().getId()))
        .collect(Collectors.toList());
    
    if (hotels.isEmpty()) {
      // Check if city exists by trying to find any hotel (even deleted) with this city
      boolean cityExists = hotelRepository.findAll().stream()
          .anyMatch(hotel -> cityId.equals(hotel.getCity().getId()));
      
      if (!cityExists) {
        throw new ElementNotFoundException("City with id " + cityId + " not found");
      }
    }
    
    return hotels.stream()
        .sorted(Comparator.comparingDouble(hotel -> calculateDistance(
            hotel.getLatitude(), hotel.getLongitude(),
            hotel.getCity().getCityCentreLatitude(), hotel.getCity().getCityCentreLongitude())))
        .limit(3)
        .collect(Collectors.toList());
  }
  
  /**
   * Calculate distance between two points using Haversine formula
   * @param lat1 Latitude of first point
   * @param lon1 Longitude of first point
   * @param lat2 Latitude of second point
   * @param lon2 Longitude of second point
   * @return Distance in kilometers
   */
  private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
    final int R = 6371; // Radius of the earth in km
    
    double latDistance = Math.toRadians(lat2 - lat1);
    double lonDistance = Math.toRadians(lon2 - lon1);
    double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
        + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
        * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
    double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    double distance = R * c; // Distance in km
    
    return distance;
  }
}
