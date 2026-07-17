package com.example.demo.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.Route;

public interface RouteRepo extends JpaRepository<Route, Long> {
	boolean existsBySourceAndDestination(String source, String destination);


}
