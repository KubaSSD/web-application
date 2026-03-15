package com.M2forU.M2forU.review.repository;

import com.M2forU.M2forU.review.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByPropertyIdOrderByCreatedAtDesc(Long propertyId);
    boolean existsByPropertyIdAndAuthorId(Long propertyId, Long authorId);
    Optional<Review> findByPropertyIdAndAuthorId(Long propertyId, Long authorId);
}