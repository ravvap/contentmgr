package com.fdic.tip.retention.repository;

import com.fdic.tip.retention.entity.RetentionConfiguration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RetentionConfigurationRepository extends JpaRepository<RetentionConfiguration, String> {
}
