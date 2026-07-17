package com.example.demo.dto;

import lombok.Data;

@Data
public class RouteRequest {
	 private String source;
	    private String destination;
	    private double distance;
	    private int duration;


}
