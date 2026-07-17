package com.example.demo.dto;

import java.time.LocalDateTime;

import lombok.Data;



@Data
public class TripRequest {
	 private LocalDateTime departureTime;
	    private LocalDateTime arrivalTime;
	    private double fare;

	   
	    private Long busId;

	    private Long routeId;

}
