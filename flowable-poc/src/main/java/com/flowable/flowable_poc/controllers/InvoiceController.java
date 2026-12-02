package com.flowable.flowable_poc.controllers;

import com.flowable.flowable_poc.entities.Draft;
import com.flowable.flowable_poc.services.InvoiceDraftService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.task.api.Task;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collection;
import java.util.Map;

@RestController
@RequestMapping("/drafts")
public class InvoiceController {

    private final InvoiceDraftService draftService;
    private final RuntimeService runtimeService;
    private final TaskService taskService;

    public InvoiceController(InvoiceDraftService draftService,
                           RuntimeService runtimeService,
                           TaskService taskService) {
        this.draftService = draftService;
        this.runtimeService = runtimeService;
        this.taskService = taskService;
    }

    @PostMapping
    public Draft create(@RequestParam String orderNo) {
        Draft draft = draftService.create(orderNo);
        runtimeService.startProcessInstanceByKey(
                "invoiceDraftApproval",
                String.valueOf(draft.getId()),
                Map.of("draftId", draft.getId()));
        return draft;
    }

    @GetMapping("/{id}")
    public Draft get(@PathVariable Long id) {
        return draftService.get(id);
    }

    @PostMapping("/{id}/approve")
    public Draft approve(@PathVariable Long id,
                         @RequestParam String level,
                         @RequestParam(defaultValue = "demo-user") String approver) {
        return decide(id, level, approver, true);
    }

    @PostMapping("/{id}/reject")
    public Draft reject(@PathVariable Long id,
                        @RequestParam String level,
                        @RequestParam(defaultValue = "demo-user") String approver) {
        return decide(id, level, approver, false);
    }

    private Draft decide(Long id, String level, String approver, boolean approved) {
       // Step 1: Find the step of id for the draft
        Task task = taskService.createTaskQuery()
                .processInstanceBusinessKey(String.valueOf(id))
                .taskCandidateGroup(level)
                .singleResult();

        // Step 2: If the task is null mean out-of-order level tried to approve/reject
        if (task == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No pending approval for role " + level + " on draft " + id);
        }

        // Step 3: Record the task for history.
        taskService.claim(task.getId(), approver);
        taskService.complete(task.getId(), Map.of("approved", approved));

        return draftService.get(id);
    }

    @GetMapping
    public Collection<Draft> list() { return draftService.list(); }
}
