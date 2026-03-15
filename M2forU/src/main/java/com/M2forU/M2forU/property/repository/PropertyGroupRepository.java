package com.M2forU.M2forU.property.repository;

import com.M2forU.M2forU.property.model.PropertyGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PropertyGroupRepository extends JpaRepository<PropertyGroup, Long> {
}