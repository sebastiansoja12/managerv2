package com.warehouse.platformadministration.domain.vo;

/** Where the dead letter sits in Kafka; collecting the same record twice is a no-op. */
public record DeadLetterSource(String topic, int partition, long offset) {
}
