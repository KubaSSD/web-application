package com.M2forU.M2forU.calendar.repository;

import com.M2forU.M2forU.calendar.model.CalendarEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CalendarEventRepository extends JpaRepository<CalendarEvent, Long> {
    List<CalendarEvent> findByPropertyIdOrderByEventDateAsc(Long propertyId);
}