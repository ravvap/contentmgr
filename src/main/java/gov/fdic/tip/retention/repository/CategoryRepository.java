package gov.fdic.tip.retention.repository;

import gov.fdic.tip.retention.domain.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface CategoryRepository extends JpaRepository<Category, UUID> {}