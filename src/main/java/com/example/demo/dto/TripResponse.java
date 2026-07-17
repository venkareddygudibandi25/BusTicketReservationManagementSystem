package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TripResponse {
	private Long id;

    private String departureTime;
    private String arrivalTime;
    private double fare;
    private String source;
    private String destination;
    private double distance;
    private int duration;
    private String BusName;
    private String Bustype;
    private String BusNumber;

    

   

}
