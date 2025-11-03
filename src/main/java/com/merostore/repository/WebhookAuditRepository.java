package com.merostore.repository;

import com.merostore.entity.WebhookAudit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WebhookAuditRepository extends JpaRepository<WebhookAudit, Long> {
}
