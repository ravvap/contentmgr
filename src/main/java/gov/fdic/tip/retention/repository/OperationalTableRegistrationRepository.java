package gov.fdic.tip.retention.repository;

import gov.fdic.tip.retention.domain.OperationalTableRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OperationalTableRegistrationRepository extends JpaRepository<OperationalTableRegistration, UUID> {
    
    /**
     * Look up a configuration registration profile by unique database 
     * coordinates to prevent duplicate trigger attachments.
     */
    Optional<OperationalTableRegistration> findBySchemaNameAndTableName(String schemaName, String tableName);
}