package com.M2forU.M2forU.model;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "addresses")
@Data
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String city;
    private String street;
    private String zipCode;
    private String houseNumber;
}