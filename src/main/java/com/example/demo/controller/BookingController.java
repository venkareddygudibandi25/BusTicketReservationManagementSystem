package com.example.demo.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.booking.service.BookingService;
import com.example.demo.dto.APIResponse;
import com.example.demo.dto.BookingRequest;
import com.example.demo.dto.BookingResponse;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/bookings")
@Tag(name = "Booking Controller", description = "Handles ticket booking and payment processing")

public class BookingController {
	@Autowired
	private BookingService bookingservice;
	@PostMapping("/create")
	public  ResponseEntity<APIResponse> createBooking(@RequestBody BookingRequest bookingRequest,HttpServletRequest request,Principal principal) {
		System.out.println(principal.getName());
		return bookingservice.createBooking(bookingRequest,request);
		
	}
	@GetMapping("/{id}")
	public ResponseEntity<BookingResponse> getBookingById(@PathVariable Long id){
		return bookingservice.getBookingDetails(id);
	}
	@GetMapping("/trip/{id}")
	public ResponseEntity<APIResponse> getAllBookingDetailsOfTrip(@PathVariable Long id){
		return bookingservice.getAllBookingDetailsOfTrip(id);
		
	}
	 @PostMapping("/{id}/cancel")
	    public ResponseEntity<APIResponse> cancelBooking(@PathVariable Long id) {
	        return bookingservice.cancelBooking(id);
	    }
	

}
