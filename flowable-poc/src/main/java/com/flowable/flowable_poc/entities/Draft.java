package com.flowable.flowable_poc.entities;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Getter
@Slf4j
public class Draft {
    private final Long id;
    private volatile String status = "PENDING";
    private final String orderId;
    private final List<String> history = new CopyOnWriteArrayList<>();

    public Draft(Long id, String orderNo) {
        this.orderId = orderNo;
        this.id = id;
    }

    public void updateStatus(String newStatus) {
        log.info("Status updated {} to {}", status, newStatus);
        this.status = newStatus;
    }

    public void log(String message) {
        history.add(Instant.now() + "  " + message);
    }


}
