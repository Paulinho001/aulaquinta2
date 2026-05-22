package com.fag.auditor_dlq.domain;

import java.time.Instant;
import java.util.List;

public class OrderFailureEvent {

    private String zipCode;

    private Integer customerId;

    private List<OrderItem> orderItems;

    private String origin;

    private Instant occurredAt;

    public String getZipCode() {
        return zipCode;
    }

    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public List<OrderItem> getOrderItems() {
        return orderItems;
    }

    public void setOrderItems(List<OrderItem> orderItems) {
        this.orderItems = orderItems;
    }

    public String getOrigin() {
        return origin;
    }

    public void setOrigin(String origin) {
        this.origin = origin;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(Instant occurredAt) {
        this.occurredAt = occurredAt;
    }

    public int totalAmount() {
        if (orderItems == null) {
            return 0;
        }

        return orderItems.stream()
                .mapToInt(OrderItem::getAmount)
                .sum();
    }
}
