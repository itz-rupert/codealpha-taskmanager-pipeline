
package com.codealpha.taskmanager;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "tasks")
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Task title cannot be blank")
    @Size(max = 150, message = "Task title cannot exceed 150 characters")
    @Column(nullable = false, length = 150)
    private String title;

    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    @Column(length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status = TaskStatus.PENDING;

    @OneToMany(
        mappedBy = "task",
        cascade = CascadeType.ALL,
        orphanRemoval = true,
        fetch = FetchType.LAZY
    )
    @OrderBy("id ASC")
    private List<Milestone> milestones = new ArrayList<>();

    public Task() {
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void changeStatus(TaskStatus newStatus) {
        if (newStatus == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }

        if (!milestones.isEmpty()) {
            throw new IllegalStateException(
                "Status is derived from milestones for this task"
            );
        }

        this.status = newStatus;
    }

    public List<Milestone> getMilestones() {
        return Collections.unmodifiableList(milestones);
    }

    public void addMilestone(Milestone milestone) {
        if (milestone == null) {
            throw new IllegalArgumentException("Milestone cannot be null");
        }

        if (ownsMilestone(milestone)) {
            throw new IllegalArgumentException(
                "Milestone already belongs to this task"
            );
        }

        if (milestone.getTask() != null
                && milestone.getTask() != this) {
            throw new IllegalArgumentException(
                "Milestone already belongs to another task"
            );
        }

        milestones.add(milestone);
        milestone.setTask(this);

        updateStatusFromMilestones();
    }

    public void removeMilestone(Milestone milestone) {
        Milestone existing = findOwnedMilestone(milestone);

        if (existing != null) {
            milestones.remove(existing);
            existing.setTask(null);

            updateStatusFromMilestones();
        }
    }

    public void setMilestoneCompleted(
            Milestone milestone,
            boolean completed) {

        Milestone existing = findOwnedMilestone(milestone);

        if (existing == null) {
            throw new IllegalArgumentException(
                "Milestone does not belong to this task"
            );
        }

        existing.setCompleted(completed);

        updateStatusFromMilestones();
    }

    public Integer getProgressPercentage() {
        if (milestones.isEmpty()) {
            return null;
        }

        long completedCount = milestones.stream()
            .filter(Milestone::isCompleted)
            .count();

        return (int) Math.round(
            (double) completedCount / milestones.size() * 100
        );
    }

    public boolean hasMilestones() {
        return !milestones.isEmpty();
    }

    private boolean ownsMilestone(Milestone milestone) {
        return findOwnedMilestone(milestone) != null;
    }

    private Milestone findOwnedMilestone(Milestone milestone) {
        if (milestone == null) {
            return null;
        }

        return milestones.stream()
            .filter(existing ->
                existing == milestone
                || (existing.getId() != null
                    && existing.getId().equals(milestone.getId()))
            )
            .findFirst()
            .orElse(null);
    }

    private void updateStatusFromMilestones() {
        if (milestones.isEmpty()) {
            status = TaskStatus.PENDING;
            return;
        }

        long completedCount = milestones.stream()
            .filter(Milestone::isCompleted)
            .count();

        if (completedCount == milestones.size()) {
            status = TaskStatus.COMPLETED;
        } else if (completedCount > 0) {
            status = TaskStatus.IN_PROGRESS;
        } else {
            status = TaskStatus.PENDING;
        }
    }
}
