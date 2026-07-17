package com.example.demo.route.service;

import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.example.demo.dto.APIResponse;
import com.example.demo.dto.RouteRequest;
import com.example.demo.entity.Route;
import com.example.demo.exception.CustomException;
import com.example.demo.exception.ExceptionMessages;
import com.example.demo.repo.RouteRepo;

@Service
public class RouteService {

    @Autowired
    private RouteRepo routeRepo;

    public ResponseEntity<APIResponse> createRoute(RouteRequest routeRequest) {
      
            if (routeRepo.existsBySourceAndDestination(routeRequest.getSource(), routeRequest.getDestination())) {
                throw new CustomException(ExceptionMessages.ROUTE_ALREADY_EXISTS);
            }

            Route route = new Route();
            BeanUtils.copyProperties(routeRequest, route);
            routeRepo.save(route);

            APIResponse response = new APIResponse(HttpStatus.CREATED.value(), false, "Route created successfully");
            return new ResponseEntity<>(response, HttpStatus.CREATED);

        
    }

    public ResponseEntity<APIResponse> getAllRoutes() {
            List<Route> routes = routeRepo.findAll();

            APIResponse response = new APIResponse(HttpStatus.OK.value(), false, routes);
            return ResponseEntity.ok(response);

        
    }

    public ResponseEntity<APIResponse> getRouteById(Long id) {
            Route route = routeRepo.findById(id)
                    .orElseThrow(() -> new CustomException(ExceptionMessages.ROUTE_NOT_FOUND + id));

            APIResponse response = new APIResponse(HttpStatus.OK.value(), false, route);
            return ResponseEntity.ok(response);

        
    }

    public ResponseEntity<APIResponse> updateRoute(Long id, RouteRequest routeRequest) {
            Route route = routeRepo.findById(id)
                    .orElseThrow(() -> new CustomException(ExceptionMessages.ROUTE_NOT_FOUND + id));

            BeanUtils.copyProperties(routeRequest, route);
            routeRepo.save(route);

            APIResponse response = new APIResponse(HttpStatus.OK.value(), false, "Route updated successfully");
            return ResponseEntity.ok(response);

        
    }

    public ResponseEntity<APIResponse> deleteRoute(Long id) {
            Route route = routeRepo.findById(id)
                    .orElseThrow(() -> new CustomException(ExceptionMessages.ROUTE_NOT_FOUND + id));

            routeRepo.delete(route);

            APIResponse response = new APIResponse(HttpStatus.OK.value(), false, "Route deleted successfully with ID: " + id);
            return ResponseEntity.ok(response);

        
    }
}
