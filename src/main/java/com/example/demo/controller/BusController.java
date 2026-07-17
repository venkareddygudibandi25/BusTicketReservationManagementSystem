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

import com.example.demo.bus.service.BusService;
import com.example.demo.dto.APIResponse;
import com.example.demo.dto.BusRequest;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/buses")
@Tag(name = "Bus Controller", description = "Handles bus-related operations")

public class BusController {

    @Autowired
    private BusService busService;

    @PostMapping("/create")
    public ResponseEntity<APIResponse> createBus(@RequestBody BusRequest busRequest) {
        return busService.createBus(busRequest);
    }

    @GetMapping
    public ResponseEntity<APIResponse> getAllBuses() {
        return busService.getAllBuses();
    }

    @GetMapping("/{id}")
    public ResponseEntity<APIResponse> getBusById(@PathVariable Long id) {
        return busService.getBusById(id);
    }

    @PutMapping("/{id}")
    public ResponseEntity<APIResponse> updateBus(@PathVariable Long id, @RequestBody BusRequest busRequest) {
        return busService.updateBus(id, busRequest);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse> deleteBus(@PathVariable Long id) {
        return busService.deleteBus(id);
    }
}
