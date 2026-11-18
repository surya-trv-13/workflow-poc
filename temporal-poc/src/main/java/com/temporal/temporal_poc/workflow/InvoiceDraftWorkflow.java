package com.temporal.temporal_poc.workflow;

import io.temporal.workflow.*;

@WorkflowInterface
public interface InvoiceDraftWorkflow {
    @WorkflowMethod
    void run(long draftId);

    @UpdateMethod
    String decide(String level, boolean approved, String approver);

    @UpdateValidatorMethod(updateName = "decide")
    void validateDecide(String level, boolean approved, String approver);

}
