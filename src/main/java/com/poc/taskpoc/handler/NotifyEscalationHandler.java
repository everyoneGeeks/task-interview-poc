package com.poc.taskpoc.handler;

import org.kie.api.runtime.process.WorkItem;
import org.kie.api.runtime.process.WorkItemHandler;
import org.kie.api.runtime.process.WorkItemManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component("NotifyEscalationHandler")
public class NotifyEscalationHandler implements WorkItemHandler {

    private static final Logger log = LoggerFactory.getLogger(NotifyEscalationHandler.class);

    private final KafkaTemplate<String, String> kafkaTemplate;

    public NotifyEscalationHandler(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void executeWorkItem(WorkItem workItem, WorkItemManager manager) {

        try {
            String investorEmail = (String) workItem.getParameter("investorEmail");
            String investorName = (String) workItem.getParameter("investorName");

            String message = String.format(
                    "ALERT: Investment process for investor %s (%s) has exceeded SLA duration and requires escalation action.",
                    investorName, investorEmail);

            kafkaTemplate.send("escalation-notifications", investorEmail, message);

            manager.completeWorkItem(workItem.getId(), null);
            log.info("escalation  for {}", investorEmail);

        } catch (Exception e) {
            throw new RuntimeException("NOTIFICATION_ESCALATION_ERROR", e);
        }
    }

    @Override
    public void abortWorkItem(WorkItem workItem, WorkItemManager manager) {
        log.warn(" escalation id={}", workItem.getId());
        manager.abortWorkItem(workItem.getId());
    }
}
