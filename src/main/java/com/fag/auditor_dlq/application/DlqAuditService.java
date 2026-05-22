package com.fag.auditor_dlq.application;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fag.auditor_dlq.domain.AuditStatus;
import com.fag.auditor_dlq.domain.OrderFailureEvent;
import com.fag.auditor_dlq.domain.Severity;
import com.fag.auditor_dlq.domain.SeverityClassifier;
import com.fag.auditor_dlq.persistence.DlqAuditRecordEntity;
import com.fag.auditor_dlq.persistence.DlqAuditRecordRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DlqAuditService {

    private final DlqAuditRecordRepository repository;

    private final ObjectMapper objectMapper;

    private final String originalQueueName;

    public DlqAuditService(
            DlqAuditRecordRepository repository,
            ObjectMapper objectMapper,
            @Value("${app.audit.original-queue-name}") String originalQueueName
    ) {
        this.repository = repository;
        this.objectMapper = objectMapper;
        this.originalQueueName = originalQueueName;
    }

    @Transactional
    public DlqAuditRecordEntity audit(String rawPayload, String dlqMessageId) {
        OrderFailureEvent event = readEvent(rawPayload);
        Severity severity = SeverityClassifier.classify(event);

        DlqAuditRecordEntity entity = new DlqAuditRecordEntity();
        entity.setQueueName(originalQueueName);
        entity.setPayload(rawPayload);
        entity.setStatus(AuditStatus.PENDING_ANALYSIS);
        entity.setSeverity(severity);
        entity.setDlqMessageId(dlqMessageId);
        entity.setFailureReason("MESSAGE_REDIRECTED_TO_DLQ");

        return repository.save(entity);
    }

    private OrderFailureEvent readEvent(String rawPayload) {
        try {
            JsonNode root = objectMapper.readTree(rawPayload);
            if (root.has("Message")) {
                return objectMapper.readValue(root.get("Message").asText(), OrderFailureEvent.class);
            }

            return objectMapper.readValue(rawPayload, OrderFailureEvent.class);
        } catch (Exception e) {
            throw new IllegalArgumentException("Mensagem da DLQ nao segue o contrato esperado", e);
        }
    }
}
