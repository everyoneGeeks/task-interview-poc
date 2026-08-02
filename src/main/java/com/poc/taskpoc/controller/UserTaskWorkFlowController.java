package com.poc.taskpoc.controller;

import com.poc.taskpoc.dto.UserTaskRequest;
import com.poc.taskpoc.service.UserTaskWorkflowService;
import org.kie.api.task.model.TaskSummary;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("api/user/tasks")
public class UserTaskWorkFlowController {

    private static final Logger log = LoggerFactory.getLogger(UserTaskWorkFlowController.class);

    private final UserTaskWorkflowService taskService;

    public UserTaskWorkFlowController(UserTaskWorkflowService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/{userId}")
    public List<TaskSummary> getTasks(@PathVariable String userId) {
        return taskService.getTasks(userId);
    }

    @PostMapping("/{taskId}/claim")
    public void claim(
            @PathVariable Long taskId,
            @RequestParam String userId) {
        taskService.claim(taskId, userId);
    }

    @PostMapping("/{taskId}/start")
    public void start(
            @PathVariable Long taskId,
            @RequestParam String userId) {
        taskService.start(taskId, userId);
    }

    @PostMapping("/complete")
    public ResponseEntity<Void> completeTask(
            @RequestParam Long taskId,
            @RequestParam String userId,
            @RequestBody(required = false) Map<String, Object> results) {
        log.debug(" task {}  user {}  results: {}", taskId, userId, results);
        taskService.complete(taskId, userId, results);
        return ResponseEntity.ok().build();
    }
}