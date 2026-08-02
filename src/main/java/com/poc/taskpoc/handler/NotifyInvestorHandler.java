package com.poc.taskpoc.handler;

import org.kie.api.runtime.process.WorkItem;
import org.kie.api.runtime.process.WorkItemHandler;
import org.kie.api.runtime.process.WorkItemManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component("NotifyInvestorHandler")
public class NotifyInvestorHandler implements WorkItemHandler {

    private static final Logger log = LoggerFactory.getLogger(NotifyInvestorHandler.class);

    private final KafkaTemplate<String, String> kafkaTemplate;

    public NotifyInvestorHandler(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void executeWorkItem(WorkItem workItem, WorkItemManager manager) {
        log.info("Id={}", workItem.getProcessInstanceId());

        try {
            String investorEmail = (String) workItem.getParameter("investorEmail");
            String investorName = (String) workItem.getParameter("investorName");

            log.info("data: {} <{}>", investorName, investorEmail);

            String message = String.format(
                    "Dear %s, your investment registration is currently being processed. Status updates will be sent to %s.",
                    investorName, investorEmail);

            kafkaTemplate.send("investor-notifications", investorEmail, message);

            manager.completeWorkItem(workItem.getId(), null);
            log.info("send kafka {}", investorEmail);

        } catch (Exception e) {
            log.error("Kafka  failed: {}", e.getMessage());
            throw new RuntimeException("NOTIFICATION_ERROR", e);
        }
    }

    @Override
    public void abortWorkItem(WorkItem workItem, WorkItemManager manager) {
        log.warn("work id={}", workItem.getId());
        manager.abortWorkItem(workItem.getId());
    }
}
