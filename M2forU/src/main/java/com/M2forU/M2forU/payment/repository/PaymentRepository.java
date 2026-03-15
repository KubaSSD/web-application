package com.M2forU.M2forU.payment.repository;

import com.M2forU.M2forU.payment.dto.PaymentSummaryDto;
import com.M2forU.M2forU.payment.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByPropertyIdOrderByDateDesc(Long propertyId);

    /**
     * Zapytanie agregujące:
     * 1. Grupuje płatności po roku i miesiącu.
     * 2. Sumuje kwoty dla każdej grupy.
     * 3. Tworzy obiekt PaymentSummaryDto bezpośrednio w zapytaniu (konstruktor).
     */
    @Query("SELECT new com.M2forU.M2forU.payment.dto.PaymentSummaryDto(YEAR(p.date), MONTH(p.date), SUM(p.amount)) " +
            "FROM Payment p WHERE p.property.id = :propertyId " +
            "GROUP BY YEAR(p.date), MONTH(p.date) " +
            "ORDER BY YEAR(p.date) DESC, MONTH(p.date) DESC")
    List<PaymentSummaryDto> getMonthlySummaryByPropertyId(@Param("propertyId") Long propertyId);
}