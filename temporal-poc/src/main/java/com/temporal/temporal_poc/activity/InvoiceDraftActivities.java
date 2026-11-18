package com.temporal.temporal_poc.activity;

import io.temporal.activity.ActivityInterface;

@ActivityInterface
public interface InvoiceDraftActivities {
    void setStatus(long draftId, String status);
    void escalate(long draftId, String level);
}
