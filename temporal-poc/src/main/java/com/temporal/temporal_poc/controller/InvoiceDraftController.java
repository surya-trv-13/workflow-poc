package com.temporal.temporal_poc.controller;

import com.temporal.temporal_poc.entities.Draft;
import com.temporal.temporal_poc.services.InvoiceDraftService;
import com.temporal.temporal_poc.workflow.InvoiceDraftWorkflow;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowException;
import io.temporal.client.WorkflowOptions;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/drafts")
public class InvoiceDraftController {
    private static final String TASK_QUEUE = "invoice-draft-queue";

    private final InvoiceDraftService draftService;
    private final WorkflowClient client;

    public InvoiceDraftController(InvoiceDraftService draftService, WorkflowClient client) {
        this.draftService = draftService;
        this.client = client;
    }

    private static String workflowId(Long draftId) { return "invoice-draft-" + draftId; }

    @PostMapping
    public Draft create(@RequestParam String orderNo) {
        Draft draft = draftService.create(orderNo);
        InvoiceDraftWorkflow wf = client.newWorkflowStub(
                InvoiceDraftWorkflow.class,
                WorkflowOptions.newBuilder()
                        .setTaskQueue(TASK_QUEUE)
                        .setWorkflowId(workflowId(draft.getId()))
                        .build());
        WorkflowClient.start(wf::run, draft.getId());
        return draft;
    }

    @GetMapping("/{id}")
    public Draft get(@PathVariable Long id) { return draftService.get(id); }

    @PostMapping("/{id}/approve")
    public Draft approve(@PathVariable Long id, @RequestParam String level,
                         @RequestParam(defaultValue = "demo-user") String approver) {
        return decide(id, level, approver, true);
    }

    @PostMapping("/{id}/reject")
    public Draft reject(@PathVariable Long id, @RequestParam String level,
                        @RequestParam(defaultValue = "demo-user") String approver) {
        return decide(id, level, approver, false);
    }

    private Draft decide(Long id, String level, String approver, boolean approved) {
        InvoiceDraftWorkflow wf = client.newWorkflowStub(InvoiceDraftWorkflow.class, workflowId(id));
        try {
            wf.decide(level, approved, approver);
        } catch (WorkflowException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No pending approval for role " + level + " on draft " + id);
        }
        return draftService.get(id);
    }
}
