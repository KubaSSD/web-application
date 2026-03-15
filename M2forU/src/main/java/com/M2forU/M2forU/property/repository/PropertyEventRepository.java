package com.M2forU.M2forU.property.repository;

import com.M2forU.M2forU.property.model.PropertyEvent;
import com.M2forU.M2forU.property.model.PropertyEventType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PropertyEventRepository extends JpaRepository<PropertyEvent, Long> {
    List<PropertyEvent> findByPropertyIdOrderByStartDateDesc(Long propertyId);

    Optional<PropertyEvent> findFirstByPropertyIdAndTypeAndEndDateIsNullOrderByStartDateDesc(
            Long propertyId, PropertyEventType type);
}