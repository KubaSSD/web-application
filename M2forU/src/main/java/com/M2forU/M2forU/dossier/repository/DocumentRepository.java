package com.M2forU.M2forU.dossier.repository;

import com.M2forU.M2forU.dossier.model.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {
    List<Document> findByPropertyId(Long propertyId);
}