package com.poc.taskpoc.handler;

import org.kie.api.runtime.process.WorkItem;
import org.kie.api.runtime.process.WorkItemHandler;
import org.kie.api.runtime.process.WorkItemManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component("RegisterCompanyHandler")
public class RegisterCompanyHandler implements WorkItemHandler {

    private static final Logger log = LoggerFactory.getLogger(RegisterCompanyHandler.class);

    @Override
    public void executeWorkItem(WorkItem workItem, WorkItemManager manager) {

        try {
            String companyName = (String) workItem.getParameter("companyName");
            Object amountObj = workItem.getParameter("investmentAmount");
            Float investmentAmount = null;
            if (amountObj instanceof Number) {
                investmentAmount = ((Number) amountObj).floatValue();
            }

            Map<String, Object> results = new HashMap<>();
            results.put("isCompanyRegistered", true);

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
