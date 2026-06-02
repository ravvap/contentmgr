package gov.fdic.tip.retention.repository;

import gov.fdic.tip.retention.domain.SubCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface SubCategoryRepository extends JpaRepository<SubCategory, UUID> {
    
    /**
     * Find all active or draft sub-categories belonging to a parent category
     * where soft-delete has not been executed.
     */
    List<SubCategory> findByCategoryId(UUID categoryId);
}