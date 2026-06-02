package com.fdic.tip.retention.repository;

import com.fdic.tip.retention.entity.CmDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CmDocumentRepository extends JpaRepository<CmDocument, UUID> {

    Optional<CmDocument> findBySourceSystemAndSourceReference(String sourceSystem, String sourceReference);

    Page<CmDocument> findBySubCategoryId(UUID subCategoryId, Pageable pageable);

    @Query("SELECT d FROM CmDocument d WHERE d.eligibilityDate IS NULL AND d.deletedAt IS NULL")
    Page<CmDocument> findWithNullEligibilityDate(Pageable pageable);
}
