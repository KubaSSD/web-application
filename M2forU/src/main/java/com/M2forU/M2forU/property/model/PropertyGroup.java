package com.M2forU.M2forU.property.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(name = "property_groups")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PropertyGroup {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;

    @OneToMany(mappedBy = "propertyGroup")
    private List<Property> properties;
}