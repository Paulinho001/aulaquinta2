package com.fag.auditor_dlq.domain;

public class SeverityClassifier {

    private SeverityClassifier() {
    }

    public static Severity classify(OrderFailureEvent event) {
        int totalAmount = event.totalAmount();

        if (totalAmount > 100) {
            return Severity.HIGH;
        }
        if (totalAmount >= 50) {
            return Severity.MEDIUM;
        }
        return Severity.LOW;
    }
}
