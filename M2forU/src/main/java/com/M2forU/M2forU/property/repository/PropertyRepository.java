package com.M2forU.M2forU.property.repository;

import com.M2forU.M2forU.property.model.Property;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {

    List<Property> findByOwner_Id(Long ownerId);

    List<Property> findByTenant_Id(Long tenantId);

    List<Property> findByPropertyGroup_Id(Long propertyGroupId);

    List<Property> findByAddress_CityContaining(String city);

    List<Property> findByAddress_StreetContaining(String street);

    /**
     * Wyszukiwanie z dynamicznymi filtrami.
     * Konstrukcja (:param IS NULL OR ...) pozwala ignorować filtr, jeśli parametr jest nullem.
     * Zwraca tylko aktywne nieruchomości, które nie mają przypisanego najemcy.
     */
    @Query("SELECT p FROM Property p WHERE " +
            "p.isActive = true AND p.tenant IS NULL AND " +
            "(:city IS NULL OR LOWER(p.address.city) LIKE LOWER(CONCAT('%', :city, '%'))) AND " +
            "(:minPrice IS NULL OR p.price >= :minPrice) AND " +
            "(:maxPrice IS NULL OR p.price <= :maxPrice) AND " +
            "(:rooms IS NULL OR p.roomCount = :rooms)" +
            "ORDER BY p.isPromoted DESC, p.id DESC")
    List<Property> searchProperties(
            @Param("city") String city,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("rooms") Integer rooms
    );
}