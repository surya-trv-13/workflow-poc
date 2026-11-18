package com.temporal.temporal_poc.activity.impl;

import com.temporal.temporal_poc.activity.InvoiceDraftActivities;
import com.temporal.temporal_poc.services.InvoiceDraftService;
import io.temporal.spring.boot.ActivityImpl;
import org.springframework.stereotype.Component;

@Component
@ActivityImpl(taskQueues = "invoice-draft-queue")
public class InvoiceDraftActivitiesImpl implements InvoiceDraftActivities {
    private final InvoiceDraftService invoiceDraftService;

    public InvoiceDraftActivitiesImpl(InvoiceDraftService invoiceDraftService) {
        this.invoiceDraftService = invoiceDraftService;
    }

    @Override public void setStatus(long draftId, String status) {
        invoiceDraftService.setStatus(draftId, status);
    }

    @Override public void escalate(long draftId, String level)   {
        invoiceDraftService.escalate(draftId, level);
    }
}
