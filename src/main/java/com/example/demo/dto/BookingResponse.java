package com.example.demo.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookingResponse {
    private Long bookingId;
    private String status;
    private double totalAmount;
    private String bookingDate;

    private Long tripId;
    private String departureTime;
    private String arrivalTime;
    private double fare;

    private String busNumber;
    private String busType;

    private String source;
    private String destination;

    private String userName;
    private String userEmail;

    private List<String> seatNumbers;

    private String paymentStatus;
    private String paymentMethod;
    private String transactionId;
}
