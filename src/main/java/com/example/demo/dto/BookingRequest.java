package com.example.demo.dto;

import java.util.List;

import com.example.demo.enums.PaymentMethod;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Data;
@Data
public class BookingRequest {
	    private Long tripId;
	    private List<Long> seatIds;
	    @Enumerated(EnumType.STRING)
	    private PaymentMethod paymentMethod;

}
