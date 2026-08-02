package com.poc.taskpoc.service;

import org.jbpm.services.api.ProcessInstanceNotFoundException;
import org.jbpm.services.api.ProcessService;
import org.jbpm.services.api.RuntimeDataService;
import org.jbpm.services.api.UserTaskService;
import org.kie.api.task.model.TaskSummary;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class UserTaskWorkflowService {
    private static final Logger log = LoggerFactory.getLogger(UserTaskWorkflowService.class);

    private final UserTaskService userTaskService;
    private final RuntimeDataService runtimeDataService;
    private final ProcessService processService;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public UserTaskWorkflowService(UserTaskService userTaskService,
            RuntimeDataService runtimeDataService,
            ProcessService processService,
            KafkaTemplate<String, String> kafkaTemplate) {
        this.userTaskService = userTaskService;
        this.runtimeDataService = runtimeDataService;
        this.processService = processService;
        this.kafkaTemplate = kafkaTemplate;
    }

    public List<TaskSummary> getTasks(String userId) {
        return runtimeDataService.getTasksAssignedAsPotentialOwner(userId, null);
    }

    public void claim(Long taskId, String userId) {
        userTaskService.claim(taskId, userId);
    }

    public void start(Long taskId, String userId) {
        userTaskService.start(taskId, userId);
    }

    public void complete(Long taskId, String userId, Map<String, Object> results) {
        System.out.println(results);

        org.kie.api.task.model.Task task = userTaskService.getTask(taskId);
        Long processInstanceId = task.getTaskData().getProcessInstanceId();

        userTaskService.complete(taskId, userId, results);

        try {
            Map<String, Object> vars = processService.getProcessInstanceVariables(processInstanceId);
            System.out.println("vars: " + vars);
        } catch (ProcessInstanceNotFoundException e) {
            log.info("Process  {} ", processInstanceId);
        }
    }

    public List<TaskSummary> getUserTasks(String userId) {
        List<TaskSummary> tasks = runtimeDataService.getTasksAssignedAsPotentialOwner(userId, null);
        if (tasks == null) {
            return List.of();
        }
        return tasks.stream()
                .filter(t -> "Collect Missing Data".equals(t.getName()))
                .collect(Collectors.toList());
    }

    public List<TaskSummary> getActiveSlaTasks(String userId, Long processInstanceId) {
        List<TaskSummary> tasks;
        if (processInstanceId != null) {
            tasks = runtimeDataService.getTasksByStatusByProcessInstanceId(processInstanceId, null, null);
        } else {
            tasks = runtimeDataService.getTasksAssignedAsPotentialOwner(userId, null);
        }
        if (tasks == null) {
            return List.of();
        }
        return tasks.stream()
                .filter(t -> "Approve Investment".equals(t.getName()) || "SLA Escalation Action".equals(t.getName()))
                .collect(Collectors.toList());
    }

    public void confirmSlaTask(Long taskId, String userId) {
        log.info("Task  : {}  user: {}", taskId, userId);
        org.kie.api.task.model.Task task = userTaskService.getTask(taskId);
        if (task == null) {
            throw new IllegalArgumentException("Task not found: " + taskId);
        }
        Long processInstanceId = task.getTaskData().getProcessInstanceId();

        int approvalsCount = 0;
        String investorName = "Investor";
        String investorEmail = "";
        try {
            Map<String, Object> vars = processService.getProcessInstanceVariables(processInstanceId);
            if (vars != null) {
                if (vars.get("approvalsCount") != null) {
                    approvalsCount = (Integer) vars.get("approvalsCount");
                }
                if (vars.get("investorName") != null) {
                    investorName = (String) vars.get("investorName");
                }
                if (vars.get("investorEmail") != null) {
                    investorEmail = (String) vars.get("investorEmail");
                }
            }
        } catch (Exception e) {
            log.warn(" approvalsCount {}: {}", processInstanceId, e.getMessage());
        }

        log.info("Approvals Count={}", approvalsCount);

        if (approvalsCount >= 3) {
            log.info("{} approvals ", approvalsCount);
            try {
                try {
                    userTaskService.claim(taskId, userId);
                } catch (Exception e) {
                    log.warn(" Task {} : {}", userId, e.getMessage());
                }
                userTaskService.start(taskId, userId);
                Map<String, Object> results = new HashMap<>();
                results.put("taskApproved", true);
                userTaskService.complete(taskId, userId, results);
            } catch (Exception e) {
                log.warn(" {}  user {} : {}", taskId, userId, e.getMessage());
                try {
                    userTaskService.claim(taskId, "Administrator");
                } catch (Exception ex) {
                    log.warn(" Task {} : {}", userId, e.getMessage());
                }
                userTaskService.start(taskId, "Administrator");
                Map<String, Object> results = new HashMap<>();
                results.put("taskApproved", true);
                userTaskService.complete(taskId, "Administrator", results);
            }
        } else {
            log.info(" {} approvals ", approvalsCount);

            if (investorEmail != null && !investorEmail.isEmpty()) {
                try {
                    String message = String.format(
                            "Dear %s, your investment registration has been rejected because fewer than 3 department approvals were received within the SLA timeframe (received: %d).",
                            investorName, approvalsCount);
                    kafkaTemplate.send("investor-notifications", investorEmail, message);
                } catch (Exception e) {
                    log.error("Failed   Kafka  {}", e.getMessage());
                }
            }

            try {
                processService.abortProcessInstance(processInstanceId);
                log.info("Process {} done", processInstanceId);
            } catch (Exception e) {
                log.error("Failed {} : {}", processInstanceId, e.getMessage());
            }
        }
    }

    public void rejectSlaTask(Long taskId, String userId) {
        log.info("Escalation : {}  user: {}", taskId, userId);
        org.kie.api.task.model.Task task = userTaskService.getTask(taskId);
        if (task == null) {
            throw new IllegalArgumentException("Task not found: " + taskId);
        }
        Long processInstanceId = task.getTaskData().getProcessInstanceId();

        try {
            try {
                userTaskService.claim(taskId, userId);
            } catch (Exception e) {
                log.warn("Escalation2  user {} : {}", userId, e.getMessage());
            }
            userTaskService.start(taskId, userId);
            Map<String, Object> results = new HashMap<>();
            results.put("taskApproved", false);
            userTaskService.complete(taskId, userId, results);
        } catch (Exception e) {
            log.warn("Escalation4 : user {} : {}", userId, e.getMessage());
            try {
                userTaskService.claim(taskId, "Administrator");
            } catch (Exception ex) {
                log.warn("Escalation5 : user {} : {}", userId, e.getMessage());
            }
            userTaskService.start(taskId, "Administrator");
            Map<String, Object> results = new HashMap<>();
            results.put("taskApproved", false);
            userTaskService.complete(taskId, "Administrator", results);
        }

        String investorName = "Investor";
        String investorEmail = "";
        try {
            Map<String, Object> vars = processService.getProcessInstanceVariables(processInstanceId);
            if (vars.get("investorName") != null) {
                investorName = (String) vars.get("investorName");
            }
            if (vars.get("investorEmail") != null) {
                investorEmail = (String) vars.get("investorEmail");
            }
        } catch (Exception e) {
            log.warn(" variables: {}", e.getMessage());
        }

        if (investorEmail != null && !investorEmail.isEmpty()) {
            try {
                String message = String.format(
                        "Dear %s, your investment registration has been rejected by the supervisor.", investorName);
                kafkaTemplate.send("investor-notifications", investorEmail, message);
            } catch (Exception e) {
                log.error(" Kafka error : {}", e.getMessage());
            }
        }
        try {
            processService.abortProcessInstance(processInstanceId);
        } catch (Exception e) {
            log.error("error {}: {}", processInstanceId, e.getMessage());
        }
    }
}