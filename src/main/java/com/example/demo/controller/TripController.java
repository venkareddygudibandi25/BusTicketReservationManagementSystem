package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.APIResponse;
import com.example.demo.dto.TripRequest;
import com.example.demo.trip.service.TripService;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/trips")
@Tag(name = "Trip Controller", description = "Schedules and manages bus trips")
public class TripController {
	@Autowired
	private TripService tripService;
	@PostMapping("/create")
	public ResponseEntity<APIResponse> createtrip(@RequestBody TripRequest tripRequest){
		return tripService.createTrip(tripRequest);
		
	}
	@GetMapping
	public ResponseEntity<APIResponse> getAllTrips(){
		return tripService.getAllTrips();
	}
	@GetMapping("/{id}")
	public ResponseEntity<APIResponse> getTripById(@PathVariable Long id){
		return tripService.getTripById(id);
	}

}
