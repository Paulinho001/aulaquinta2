package com.fag.auditor_dlq.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SeverityClassifierTest {

    @Test
    void classify_deveRetornarHighQuandoTotalForMaiorQue100() {
        OrderFailureEvent event = eventWithAmounts(70, 31);

        assertEquals(Severity.HIGH, SeverityClassifier.classify(event));
    }

    @Test
    void classify_deveRetornarMediumQuandoTotalForEntre50E100() {
        OrderFailureEvent event = eventWithAmounts(25, 25);

        assertEquals(Severity.MEDIUM, SeverityClassifier.classify(event));
    }

    @Test
    void classify_deveRetornarLowQuandoTotalForMenorQue50() {
        OrderFailureEvent event = eventWithAmounts(5, 3);

        assertEquals(Severity.LOW, SeverityClassifier.classify(event));
    }

    private OrderFailureEvent eventWithAmounts(int firstAmount, int secondAmount) {
        OrderItem firstItem = new OrderItem();
        firstItem.setAmount(firstAmount);

        OrderItem secondItem = new OrderItem();
        secondItem.setAmount(secondAmount);

        OrderFailureEvent event = new OrderFailureEvent();
        event.setOrderItems(List.of(firstItem, secondItem));
        return event;
    }
}
