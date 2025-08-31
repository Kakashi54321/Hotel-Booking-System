package com.booking.recruitment.hotel.controller;

import com.booking.recruitment.hotel.repository.HotelRepository;
import com.booking.testing.SlowTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.equalTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@AutoConfigureMockMvc
@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD, scripts = "classpath:data.sql")
@SlowTest
class HotelControllerNewFeaturesTest {
  @Autowired private MockMvc mockMvc;
  @Autowired private HotelRepository repository;

  @Test
  @DisplayName("When a hotel is requested by ID then it is returned")
  void getHotelByIdReturnsHotel() throws Exception {
    mockMvc
        .perform(get("/hotel/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id", equalTo(1)))
        .andExpect(jsonPath("$.name", equalTo("Monaghan Hotel")))
        .andExpect(jsonPath("$.rating", equalTo(9.2)))
        .andExpect(jsonPath("$.city.id", equalTo(1)))
        .andExpect(jsonPath("$.city.name", equalTo("Amsterdam")))
        .andExpect(jsonPath("$.address", equalTo("Weesperbuurt en Plantage")))
        .andExpect(jsonPath("$.latitude", equalTo(52.364799)))
        .andExpect(jsonPath("$.longitude", equalTo(4.908971)))
        .andExpect(jsonPath("$.deleted", equalTo(false)));
  }

  @Test
  @DisplayName("When a deleted hotel is requested by ID then 404 is returned")
  void getDeletedHotelByIdReturns404() throws Exception {
    mockMvc
        .perform(get("/hotel/2")) // Hotel ID 2 is deleted in data.sql
        .andExpect(status().isNotFound());
  }

  @Test
  @DisplayName("When a non-existent hotel is requested by ID then 404 is returned")
  void getNonExistentHotelByIdReturns404() throws Exception {
    mockMvc
        .perform(get("/hotel/999"))
        .andExpect(status().isNotFound());
  }

  @Test
  @DisplayName("When a hotel is deleted then it is soft deleted")
  void deleteHotelSoftDeletes() throws Exception {
    // First verify hotel exists
    mockMvc
        .perform(get("/hotel/1"))
        .andExpect(status().isOk());

    // Delete the hotel
    mockMvc
        .perform(delete("/hotel/1"))
        .andExpect(status().isOk());

    // Verify hotel is no longer accessible via get by ID
    mockMvc
        .perform(get("/hotel/1"))
        .andExpect(status().isNotFound());

    // Verify hotel still exists in database but is marked as deleted
    var hotel = repository.findById(1L);
    assert hotel.isPresent();
    assert hotel.get().isDeleted();
  }

  @Test
  @DisplayName("When a non-existent hotel is deleted then 404 is returned")
  void deleteNonExistentHotelReturns404() throws Exception {
    mockMvc
        .perform(delete("/hotel/999"))
        .andExpect(status().isNotFound());
  }
} 