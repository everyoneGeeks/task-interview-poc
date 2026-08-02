package com.poc.taskpoc.handler;

import org.kie.api.runtime.process.WorkItem;
import org.kie.api.runtime.process.WorkItemHandler;
import org.kie.api.runtime.process.WorkItemManager;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component("checkTaxClearance")
public class VerifyTaxClearanceHandler implements WorkItemHandler {

    @Override
    public void executeWorkItem(WorkItem workItem, WorkItemManager manager) {

        try {
            String taxId = (String) workItem.getParameter("taxId");

            boolean isTaxCleared = taxId != null && taxId.matches("\\d{14}");

            Map<String, Object> results = new HashMap<>();
            results.put("isTaxCleared", isTaxCleared);

            manager.completeWorkItem(workItem.getId(), results);

        } catch (Exception e) {
            throw new RuntimeException("REST_ERROR", e);
        }
    }

    @Override
    public void abortWorkItem(WorkItem workItem, WorkItemManager manager) {
        manager.abortWorkItem(workItem.getId());
    }

    private int extractInt(Object param) {
        return (param instanceof Number num) ? num.intValue() : 0;
    }
}
