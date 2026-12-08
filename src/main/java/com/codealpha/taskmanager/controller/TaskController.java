
package com.codealpha.taskmanager.controller;

import com.codealpha.taskmanager.dto.request.CreateTaskRequest;
import com.codealpha.taskmanager.dto.request.MilestoneRequest;
import com.codealpha.taskmanager.dto.request.UpdateMilestoneRequest;
import com.codealpha.taskmanager.dto.request.UpdateTaskRequest;
import com.codealpha.taskmanager.dto.response.TaskResponse;
import com.codealpha.taskmanager.service.TaskService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    public ResponseEntity<TaskResponse> createTask(
            @Valid @RequestBody CreateTaskRequest request) {

        TaskResponse createdTask = taskService.createTask(request);

        return ResponseEntity
                .created(URI.create("/api/tasks/" + createdTask.id()))
                .body(createdTask);
    }

    @GetMapping
    public List<TaskResponse> getAllTasks() {
        return taskService.getAllTasks();
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTaskById(
            @PathVariable Long id) {

        return taskService.getTaskById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTaskRequest request) {

        return taskService.updateTask(id, request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {

        if (taskService.deleteTask(id)) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }

    @PostMapping("/{taskId}/milestones")
    public ResponseEntity<TaskResponse> addMilestone(
            @PathVariable Long taskId,
            @Valid @RequestBody MilestoneRequest request) {

        return taskService.addMilestone(taskId, request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{taskId}/milestones/{milestoneId}")
    public ResponseEntity<TaskResponse> updateMilestoneCompletion(
            @PathVariable Long taskId,
            @PathVariable Long milestoneId,
            @Valid @RequestBody UpdateMilestoneRequest request) {

        return taskService.updateMilestoneCompletion(
                        taskId,
                        milestoneId,
                        request
                )
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{taskId}/milestones/{milestoneId}")
    public ResponseEntity<TaskResponse> deleteMilestone(
            @PathVariable Long taskId,
            @PathVariable Long milestoneId) {

        return taskService.deleteMilestone(taskId, milestoneId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
