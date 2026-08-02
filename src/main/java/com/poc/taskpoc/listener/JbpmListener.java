package com.poc.taskpoc.listener;

import org.kie.api.runtime.process.WorkflowProcessInstance;
import org.kie.api.event.process.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class JbpmListener extends DefaultProcessEventListener {

    private static final Logger log = LoggerFactory.getLogger(JbpmListener.class);

    @Override
    public void beforeProcessStarted(ProcessStartedEvent event) {
        log.info("ProcessId      : {}", event.getProcessInstance().getProcessId());
        log.info("InstanceId     : {}", event.getProcessInstance().getId());
        log.info("event type     : {}", (Object) event.getProcessInstance().getEventTypes());
        log.info("name      : {}", (Object) event.getProcessInstance().getProcessName());
        log.info("parent      : {}", event.getProcessInstance().getParentProcessInstanceId());

    }

    @Override
    public void afterNodeTriggered(ProcessNodeTriggeredEvent event) {
        log.info(" Enter Node  : {}", event.getNodeInstance().getNodeName());
    }

    @Override
    public void afterNodeLeft(ProcessNodeLeftEvent event) {
        log.info(" Leave Node  : {}", event.getNodeInstance().getNodeName());
    }

    @Override
    public void afterProcessCompleted(ProcessCompletedEvent event) {
        log.info("Status         : {}", event.getProcessInstance().getState());
        log.info("name      : {}", (Object) event.getProcessInstance().getProcessName());
    }

    @Override
    public void beforeNodeTriggered(ProcessNodeTriggeredEvent event) {
    }

    @Override
    public void beforeNodeLeft(ProcessNodeLeftEvent event) {
    }

}