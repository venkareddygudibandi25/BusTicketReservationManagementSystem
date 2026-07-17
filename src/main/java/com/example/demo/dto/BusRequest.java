package com.example.demo.dto;

import lombok.Data;

@Data
public class BusRequest {
	 private String busNumber;
	    private String type;           
	    private int totalSeats;
	    private String operatorName;

}
