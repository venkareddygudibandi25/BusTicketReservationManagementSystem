package com.example.demo.entity;

import java.time.LocalDateTime;
import java.util.List;

import com.example.demo.audit.Auditable;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="tbl_trips")
@Data
@AllArgsConstructor 
@NoArgsConstructor
public class Trip extends Auditable<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private double fare;

    @ManyToOne 
    @JoinColumn(name="bus_id")
    private Bus bus;

    @ManyToOne 
    @JoinColumn(name="route_id")
    private Route route;
                                 
    @OneToMany(mappedBy="trip")
    private List<Seat> seats;

    @OneToMany(mappedBy="trip")
    private List<Booking> bookings;
}
