package com.poc.taskpoc.handler;

import org.kie.api.runtime.process.WorkItem;
import org.kie.api.runtime.process.WorkItemHandler;
import org.kie.api.runtime.process.WorkItemManager;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component("verifyNationalId")
public class VerifyNationalIdHandler implements WorkItemHandler {

    @Override
    public void executeWorkItem(WorkItem workItem, WorkItemManager manager) {

        try {
            String nationalId = (String) workItem.getParameter("nationalId");
            boolean isIdVerified = nationalId != null && nationalId.matches("\\d{14}");
            Map<String, Object> results = new HashMap<>();
            results.put("isIdVerified", isIdVerified);

            manager.completeWorkItem(workItem.getId(), results);

        } catch (Exception e) {
            throw new RuntimeException("REST_ERROR", e);
        }
    }

    @Override
    public void abortWorkItem(WorkItem workItem, WorkItemManager manager) {

        manager.abortWorkItem(workItem.getId());
    }
}