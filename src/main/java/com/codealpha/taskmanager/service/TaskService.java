
package com.codealpha.taskmanager.service;

import com.codealpha.taskmanager.Milestone;
import com.codealpha.taskmanager.Task;
import com.codealpha.taskmanager.dto.request.CreateTaskRequest;
import com.codealpha.taskmanager.dto.request.MilestoneRequest;
import com.codealpha.taskmanager.dto.request.UpdateMilestoneRequest;
import com.codealpha.taskmanager.dto.request.UpdateTaskRequest;
import com.codealpha.taskmanager.dto.response.MilestoneResponse;
import com.codealpha.taskmanager.dto.response.TaskResponse;
import com.codealpha.taskmanager.repository.TaskRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Transactional
    public TaskResponse createTask(CreateTaskRequest request) {
        Task task = new Task();
        task.setTitle(request.title());
        task.setDescription(request.description());

        if (request.status() != null) {
            task.changeStatus(request.status());
        }

        return toTaskResponse(taskRepository.save(task));
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getAllTasks() {
        return taskRepository.findAll()
                .stream()
                .map(this::toTaskResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<TaskResponse> getTaskById(Long id) {
        return taskRepository.findById(id)
                .map(this::toTaskResponse);
    }

    @Transactional
    public Optional<TaskResponse> updateTask(
            Long id,
            UpdateTaskRequest request
    ) {
        return taskRepository.findById(id)
                .map(existingTask -> {
                    existingTask.setTitle(request.title());

                    // PUT replaces the editable task details.
                    // A null description explicitly clears the existing value.
                    existingTask.setDescription(request.description());

                    if (request.status() != null
                            && request.status() != existingTask.getStatus()) {
                        existingTask.changeStatus(request.status());
                    }

                    // JPA dirty checking persists changes on transaction commit.
                    return toTaskResponse(existingTask);
                });
    }

    @Transactional
    public boolean deleteTask(Long id) {
        return taskRepository.findById(id)
                .map(task -> {
                    taskRepository.delete(task);
                    return true;
                })
                .orElse(false);
    }

    @Transactional
    public Optional<TaskResponse> addMilestone(
            Long taskId,
            MilestoneRequest request
    ) {
        return taskRepository.findById(taskId)
                .map(task -> {
                    Milestone milestone = new Milestone(request.title());

                    task.addMilestone(milestone);

                    // Persist pending changes and obtain the generated milestone ID.
                    taskRepository.flush();

                    return toTaskResponse(task);
                });
    }

    @Transactional
    public Optional<TaskResponse> updateMilestoneCompletion(
            Long taskId,
            Long milestoneId,
            UpdateMilestoneRequest request
    ) {
        Optional<Task> taskOptional = taskRepository.findById(taskId);

        if (taskOptional.isEmpty()) {
            return Optional.empty();
        }

        Task task = taskOptional.get();

        Optional<Milestone> milestoneOptional = task.getMilestones()
                .stream()
                .filter(milestone ->
                        milestoneId.equals(milestone.getId()))
                .findFirst();

        if (milestoneOptional.isEmpty()) {
            return Optional.empty();
        }

        task.setMilestoneCompleted(
                milestoneOptional.get(),
                request.completed()
        );

        return Optional.of(toTaskResponse(task));
    }

    @Transactional
    public Optional<TaskResponse> deleteMilestone(
            Long taskId,
            Long milestoneId
    ) {
        Optional<Task> taskOptional = taskRepository.findById(taskId);

        if (taskOptional.isEmpty()) {
            return Optional.empty();
        }

        Task task = taskOptional.get();

        Optional<Milestone> milestoneOptional = task.getMilestones()
                .stream()
                .filter(milestone ->
                        milestoneId.equals(milestone.getId()))
                .findFirst();

        if (milestoneOptional.isEmpty()) {
            return Optional.empty();
        }

        task.removeMilestone(milestoneOptional.get());

        return Optional.of(toTaskResponse(task));
    }

    private TaskResponse toTaskResponse(Task task) {
        List<MilestoneResponse> milestones = task.getMilestones()
                .stream()
                .map(m -> new MilestoneResponse(
                        m.getId(),
                        m.getTitle(),
                        m.isCompleted()
                ))
                .toList();

        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                milestones,
                task.getProgressPercentage()
        );
    }
}
