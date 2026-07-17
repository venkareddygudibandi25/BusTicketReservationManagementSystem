package com.example.demo.bus.service;

import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.example.demo.dto.APIResponse;
import com.example.demo.dto.BusRequest;
import com.example.demo.entity.Bus;
import com.example.demo.exception.CustomException;
import com.example.demo.exception.ExceptionMessages;
import com.example.demo.repo.BusRepo;

@Service
public class BusService {

    @Autowired
    private BusRepo busRepo;

    public ResponseEntity<APIResponse> createBus(BusRequest busRequest) {
            if (busRepo.findByBusNumber(busRequest.getBusNumber()) != null) {
                throw new CustomException(ExceptionMessages.BUS_ALREADY_EXISTS + busRequest.getBusNumber());
            }

            Bus bus = new Bus();
            BeanUtils.copyProperties(busRequest, bus);
            busRepo.save(bus);

            APIResponse response = new APIResponse(HttpStatus.CREATED.value(), false, "Bus created successfully");
            return new ResponseEntity<>(response, HttpStatus.CREATED);

        } 
    

    public ResponseEntity<APIResponse> getAllBuses() {
            List<Bus> buses = busRepo.findAll();
            APIResponse response = new APIResponse(HttpStatus.OK.value(), false, buses);
            return ResponseEntity.ok(response);

        } 

    public ResponseEntity<APIResponse> getBusById(Long id) {
            Bus bus = busRepo.findById(id)
                    .orElseThrow(() -> new CustomException(ExceptionMessages.BUS_NOT_FOUND + id));

            APIResponse response = new APIResponse(HttpStatus.OK.value(), false, bus);
            return ResponseEntity.ok(response);

       
    }
    // ================= Update Bus =================
    public ResponseEntity<APIResponse> updateBus(Long id, BusRequest busRequest) {
            Bus bus = busRepo.findById(id)
                    .orElseThrow(() -> new CustomException(ExceptionMessages.BUS_NOT_FOUND + id));

            BeanUtils.copyProperties(busRequest, bus);
            busRepo.save(bus);

            APIResponse response = new APIResponse(HttpStatus.OK.value(), false, "Bus updated successfully");
            return ResponseEntity.ok(response);

        
    }

    public ResponseEntity<APIResponse> deleteBus(Long id) {
            Bus bus = busRepo.findById(id)
                    .orElseThrow(() -> new CustomException(ExceptionMessages.BUS_NOT_FOUND + id));

            busRepo.delete(bus);

            APIResponse response = new APIResponse(HttpStatus.OK.value(), false, "Bus deleted successfully with ID: " + id);
            return ResponseEntity.ok(response);

       
    
}
}
