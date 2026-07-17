package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.APIResponse;
import com.example.demo.dto.RouteRequest;
import com.example.demo.route.service.RouteService;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/routes")
@Tag(name = "Route Controller", description = "Manages routes and destinations")
public class RouteController {

    @Autowired
    private RouteService routeService;

    @PostMapping("/create")
    public ResponseEntity<APIResponse> createRoute(@RequestBody RouteRequest routeRequest) {
        return routeService.createRoute(routeRequest);
    }

    @GetMapping
    public ResponseEntity<APIResponse> getAllRoutes() {
        return routeService.getAllRoutes();
    }

    @GetMapping("/{id}")
    public ResponseEntity<APIResponse> getRouteById(@PathVariable Long id) {
        return routeService.getRouteById(id);
    }

    @PutMapping("/{id}")
    public ResponseEntity<APIResponse> updateRoute(@PathVariable Long id,
                                                   @RequestBody RouteRequest routeRequest) {
        return routeService.updateRoute(id, routeRequest);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse> deleteRoute(@PathVariable Long id) {
        return routeService.deleteRoute(id);
    }
}
