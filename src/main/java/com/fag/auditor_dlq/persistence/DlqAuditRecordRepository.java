package com.fag.auditor_dlq.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DlqAuditRecordRepository extends JpaRepository<DlqAuditRecordEntity, UUID> {
}
