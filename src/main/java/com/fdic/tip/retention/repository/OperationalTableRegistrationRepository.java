package com.fdic.tip.retention.repository;

import com.fdic.tip.retention.entity.OperationalTableRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface OperationalTableRegistrationRepository extends JpaRepository<OperationalTableRegistration, UUID> {
    Optional<OperationalTableRegistration> findBySchemaNameAndTableName(String schemaName, String tableName);
    boolean existsBySchemaNameAndTableName(String schemaName, String tableName);
}
