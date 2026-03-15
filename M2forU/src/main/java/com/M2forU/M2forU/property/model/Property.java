package com.M2forU.M2forU.property.model;

import com.M2forU.M2forU.gallery.model.Image;
import com.M2forU.M2forU.model.Address;
import com.M2forU.M2forU.user.model.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Formula;
import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "properties")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Property {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 2000)
    private String description;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "address_id", referencedColumnName = "id")
    private Address address;

    private BigDecimal price;

    private Double area;

    private Integer roomCount;

    private boolean isPromoted = false;

    private boolean isActive = true;

    @Formula("(select avg(r.rating) from reviews r where r.property_id = id)")
    private Double averageRating;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_group_id")
    private PropertyGroup propertyGroup;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="tenant_id",  nullable = true)
    private User tenant;

    @OneToMany(mappedBy = "property", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Image> images;
}