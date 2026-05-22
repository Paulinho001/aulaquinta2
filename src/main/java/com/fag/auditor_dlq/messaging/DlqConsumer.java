package com.fag.auditor_dlq.messaging;

import com.fag.auditor_dlq.application.DlqAuditService;
import com.fag.auditor_dlq.persistence.DlqAuditRecordEntity;
import io.awspring.cloud.sqs.annotation.SqsListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

@Component
public class DlqConsumer {

    private static final Logger log = LoggerFactory.getLogger(DlqConsumer.class);

    private final DlqAuditService auditService;

    public DlqConsumer(DlqAuditService auditService) {
        this.auditService = auditService;
    }

    @SqsListener("${app.aws.dlq.queue-name}")
    public void consume(Message<String> message) {
        String payload = message.getPayload();
        String messageId = message.getHeaders().getId() != null
                ? message.getHeaders().getId().toString()
                : "UNKNOWN";

        log.info("Mensagem recebida da DLQ. messageId={}", messageId);

        DlqAuditRecordEntity auditRecord = auditService.audit(payload, messageId);

        log.info("Mensagem da DLQ persistida para auditoria. errorId={}, severity={}, status={}",
                auditRecord.getErrorId(), auditRecord.getSeverity(), auditRecord.getStatus());
    }
}
