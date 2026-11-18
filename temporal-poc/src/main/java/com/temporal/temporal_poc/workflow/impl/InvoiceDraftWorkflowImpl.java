package com.temporal.temporal_poc.workflow.impl;

import com.temporal.temporal_poc.activity.InvoiceDraftActivities;
import com.temporal.temporal_poc.workflow.InvoiceDraftWorkflow;
import io.temporal.activity.ActivityOptions;
import io.temporal.spring.boot.WorkflowImpl;
import io.temporal.workflow.Workflow;

import java.time.Duration;
import java.util.*;

@WorkflowImpl(taskQueues = "invoice-draft-queue")
public class InvoiceDraftWorkflowImpl implements InvoiceDraftWorkflow {

    private static final List<String> LEVELS   = List.of("SALES_MANAGER", "FINANCE_MANAGER", "CEO");
    private static final List<String> STATUSES = List.of("APPROVED", "INTERMEDIATE_APPROVED", "FINAL_APPROVED");
    private static final Duration ESCALATE_AFTER = Duration.ofSeconds(20);

    private final InvoiceDraftActivities activities = Workflow.newActivityStub(
            InvoiceDraftActivities.class,
            ActivityOptions.newBuilder().setStartToCloseTimeout(Duration.ofSeconds(30)).build());

    private String currentLevel;                              // level waiting for a decision
    private final Map<String, Boolean> decisions = new HashMap<>();
    private final Set<String> processed = new HashSet<>();    // levels whose status is already applied

    @Override
    public void run(long draftId) {
        for (int i = 0; i < LEVELS.size(); i++) {
            final String level = LEVELS.get(i);
            currentLevel = level;

            // wait for a decision; if the timer expires first, escalate once and keep waiting
            boolean acted = Workflow.await(ESCALATE_AFTER, () -> decisions.containsKey(level));
            if (!acted) {
                activities.escalate(draftId, level);
                Workflow.await(() -> decisions.containsKey(level));
            }

            boolean approved = decisions.get(level);
            activities.setStatus(draftId, approved ? STATUSES.get(i) : "REJECTED");
            processed.add(level);

            if (!approved) break;
        }
        currentLevel = null;
        Workflow.await(Workflow::isEveryHandlerFinished);
    }

    @Override
    public String decide(String level, boolean approved, String approver) {
        decisions.put(level, approved);
        Workflow.await(() -> processed.contains(level));
        return approved ? "APPROVED" : "REJECTED";
    }

    @Override
    public void validateDecide(String level, boolean approved, String approver) {
        if (!level.equals(currentLevel) || decisions.containsKey(level)) {
            throw new IllegalStateException("No pending approval for role " + level);
        }
    }
}
