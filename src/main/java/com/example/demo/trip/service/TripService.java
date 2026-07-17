package com.example.demo.trip.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.example.demo.dto.APIResponse;
import com.example.demo.dto.TripRequest;
import com.example.demo.dto.TripResponse;
import com.example.demo.entity.Bus;
import com.example.demo.entity.Route;
import com.example.demo.entity.Seat;
import com.example.demo.entity.Trip;
import com.example.demo.exception.CustomException;
import com.example.demo.exception.ExceptionMessages;
import com.example.demo.repo.BusRepo;
import com.example.demo.repo.RouteRepo;
import com.example.demo.repo.SeatRepo;
import com.example.demo.repo.TripRepo;

@Service
public class TripService {
	
	private final TripRepo tripRepo;

	private final BusRepo busRepo;

	private final RouteRepo routeRepo;
	private final SeatRepo seatRepo;
	

	public TripService(TripRepo tripRepo, BusRepo busRepo, RouteRepo routeRepo, SeatRepo seatRepo) {
		this.tripRepo = tripRepo;
		this.busRepo = busRepo;
		this.routeRepo = routeRepo;
		this.seatRepo = seatRepo;
	}
    APIResponse response = new APIResponse();


	public ResponseEntity<APIResponse> createTrip(TripRequest tripRequest) {

	    Route route = routeRepo.findById(tripRequest.getRouteId())
	            .orElseThrow(() -> new CustomException("Route not found"));
	    Bus bus = busRepo.findById(tripRequest.getBusId())
	            .orElseThrow(() -> new CustomException("Bus not found"));

	    Trip trip = new Trip();
	    trip.setDepartureTime(tripRequest.getDepartureTime());
	    trip.setArrivalTime(tripRequest.getArrivalTime());
	    trip.setRoute(route);
	    trip.setBus(bus);
	    trip.setFare(tripRequest.getFare());
	    tripRepo.save(trip);

	    List<Seat> seats = new ArrayList<>();
	    for (int i = 1; i <= bus.getTotalSeats(); i++) {
	        Seat seat = new Seat();
	        seat.setSeatNumber("S" + i);
	        seat.setSeatType(i % 2 == 0 ? "WINDOW" : "NORMAL");
	        seat.setBooked(false);
	        seat.setTrip(trip);
	        seats.add(seat);
	    }
	    seatRepo.saveAll(seats);

	    response.setIsError(false);
	    response.setStatusCode(HttpStatus.CREATED.value());
	    response.setResult("Trip created successfully");
	    return new ResponseEntity<>(response, HttpStatus.CREATED);
	}

	public ResponseEntity<APIResponse> getAllTrips() {
	    List<Trip> trips = tripRepo.findAll();

	    List<TripResponse> tripResponses = trips.stream().map(trip -> {
	        TripResponse dto = new TripResponse();
	        dto.setId(trip.getId());
	        dto.setDepartureTime(trip.getDepartureTime().toString());
	        dto.setArrivalTime(trip.getArrivalTime().toString());
	        dto.setFare(trip.getFare());
	        dto.setSource(trip.getRoute().getSource());
	        dto.setDestination(trip.getRoute().getDestination());
	        dto.setDistance(trip.getRoute().getDistance());
	        dto.setDuration(trip.getRoute().getDuration());
	        dto.setBusName(trip.getBus().getOperatorName());
	        dto.setBusNumber(trip.getBus().getBusNumber());
	        dto.setBustype(trip.getBus().getType());
	        return dto;
	    }).toList();

	    response.setIsError(false);
	    response.setStatusCode(HttpStatus.OK.value());
	    response.setResult(tripResponses);

	    return new ResponseEntity<>(response, HttpStatus.OK);
	}

	public ResponseEntity<APIResponse> getTripById(Long id){
		Trip trip=tripRepo.findById(id).orElseThrow(() -> new CustomException(ExceptionMessages.TRIP_NOT_FOUND+" "+id));
		TripResponse tripResponse=new TripResponse();
		tripResponse.setId(trip.getId());
		tripResponse.setDepartureTime(trip.getDepartureTime().toString());
		tripResponse.setArrivalTime(trip.getArrivalTime().toString());
		tripResponse.setFare(trip.getFare());
		tripResponse.setSource(trip.getRoute().getSource());
		tripResponse.setDestination(trip.getRoute().getDestination());
		tripResponse.setDistance(trip.getRoute().getDistance());
		tripResponse.setDuration(trip.getRoute().getDuration());
		tripResponse.setBusName(trip.getBus().getOperatorName());
		tripResponse.setBusNumber(trip.getBus().getBusNumber());
		tripResponse.setBustype(trip.getBus().getType());
		response.setIsError(false);
		response.setStatusCode(HttpStatus.OK.value());
		response.setResult(tripResponse);
		return new ResponseEntity<>(response,HttpStatus.OK);
		
		
	}
}
