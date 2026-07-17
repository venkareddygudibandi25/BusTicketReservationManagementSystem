package com.example.demo.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.Booking;
import com.example.demo.entity.Trip;

public interface BookingRepo extends JpaRepository<Booking, Long>{
	List<Booking> findByTrip(Trip trip);


}
