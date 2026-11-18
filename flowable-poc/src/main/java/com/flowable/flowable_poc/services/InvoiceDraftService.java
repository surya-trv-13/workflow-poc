package com.flowable.flowable_poc.services;

import com.flowable.flowable_poc.entities.Draft;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service("draftService")
@Slf4j
public class InvoiceDraftService {

    private final AtomicLong sequence = new AtomicLong(0);
    private final Map<Long, Draft> drafts = new ConcurrentHashMap<>();

    public Draft create(String orderNo) {
        Draft draft = new Draft(sequence.incrementAndGet(), orderNo);
        drafts.put(draft.getId(), draft);
        log.info("Draft {} created for order {}", draft.getId(), orderNo);
        return draft;
    }

    public Draft get(Long draftId) {
        Draft draft = drafts.get(draftId);
        if (draft == null) {
            throw new NoSuchElementException("Draft " + draftId + " not found");
        }
        return draft;
    }

    public Collection<Draft> list() {
        return drafts.values();
    }

    public void setStatus(Long draftId, String status) {
        Draft draft = get(draftId);
        synchronized (draft) {
            draft.updateStatus(status);
        }
        log.info("Draft {} -> {}", draftId, status);
    }

    public void escalate(Long draftId, String level) {
        Draft draft = get(draftId);
        draft.log("ESCALATED: no action from " + level);
        log.warn("Draft {} ESCALATED: {} did not act in time", draftId, level);
    }
}
