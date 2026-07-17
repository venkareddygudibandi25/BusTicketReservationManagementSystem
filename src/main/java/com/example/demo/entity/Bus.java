package com.example.demo.entity;

import com.example.demo.audit.Auditable;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="tbl_buses")
@Data 
@AllArgsConstructor 
@NoArgsConstructor
public class Bus extends Auditable<Long> {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String busNumber;
    private String type;           // AC Sleeper etc.
    private int totalSeats;
    private String operatorName;
}
