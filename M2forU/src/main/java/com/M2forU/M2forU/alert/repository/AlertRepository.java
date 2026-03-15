package com.M2forU.M2forU.alert.repository;

import com.M2forU.M2forU.alert.model.Alert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertRepository extends JpaRepository<Alert, Long> {
    List<Alert> findByPropertyIdOrderByCreatedAtDesc(Long propertyId);
}