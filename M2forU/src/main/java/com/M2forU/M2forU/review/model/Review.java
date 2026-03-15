package com.M2forU.M2forU.review.model;

import com.M2forU.M2forU.property.model.Property;
import com.M2forU.M2forU.user.model.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "reviews")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Review {

    // generowany klucz główny
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // pole obowiązkowe
    @Column(nullable = false)
    private double rating;

    // opcjonalny komentarz
    private String comment;
    // data utworzenia
    private LocalDateTime createdAt;

    // relacja many to one
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id", nullable = false) // klucz obcy w bd
    private Property property;

    // wiele opinii od autora
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false) // klucz obcy wskazujący na autora
    private User author;

     // JPA callback- wykonuje się automatycznie tuż przed pierwszym zapisem do bazy
     // nie trzeba ustawiać daty
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}