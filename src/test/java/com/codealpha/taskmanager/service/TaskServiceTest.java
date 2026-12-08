
package com.codealpha.taskmanager.service;

import com.codealpha.taskmanager.TaskStatus;
import com.codealpha.taskmanager.dto.request.CreateTaskRequest;
import com.codealpha.taskmanager.dto.request.MilestoneRequest;
import com.codealpha.taskmanager.dto.request.UpdateMilestoneRequest;
import com.codealpha.taskmanager.dto.request.UpdateTaskRequest;
import com.codealpha.taskmanager.dto.response.TaskResponse;
import com.codealpha.taskmanager.repository.TaskRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class TaskServiceTest {

    @Autowired
    private TaskService taskService;

    @Autowired
    private TaskRepository taskRepository;

    @BeforeEach
    void cleanDatabase() {
        taskRepository.deleteAll();
        taskRepository.flush();
    }

    // --------------------------------------------------
    // TASK CREATION
    // --------------------------------------------------

    @Test
    void createTaskShouldSaveTaskWithDefaultStatus() {
        TaskResponse response = taskService.createTask(
                new CreateTaskRequest("Learn Gradle", "Study Gradle builds", null)
        );

        assertNotNull(response.id());
        assertEquals("Learn Gradle", response.title());
        assertEquals("Study Gradle builds", response.description());
        assertEquals(TaskStatus.PENDING, response.status());
        assertTrue(response.milestones().isEmpty());
        assertNull(response.progressPercentage());
    }

    @Test
    void createTaskShouldAcceptAnExplicitStatus() {
        TaskResponse response = taskService.createTask(
                new CreateTaskRequest(
                        "Build API",
                        "Develop REST endpoints",
                        TaskStatus.IN_PROGRESS
                )
        );

        assertEquals(TaskStatus.IN_PROGRESS, response.status());
    }

    // --------------------------------------------------
    // TASK RETRIEVAL
    // --------------------------------------------------

    @Test
    void getAllTasksShouldReturnAllSavedTasks() {
        taskService.createTask(
                new CreateTaskRequest("Task One", "First task", null)
        );

        taskService.createTask(
                new CreateTaskRequest("Task Two", "Second task", null)
        );

        List<TaskResponse> responses = taskService.getAllTasks();

        assertEquals(2, responses.size());
    }

    @Test
    void getAllTasksShouldReturnAnEmptyListWhenNoTasksExist() {
        assertTrue(taskService.getAllTasks().isEmpty());
    }

    @Test
    void getTaskByIdShouldReturnExistingTask() {
        TaskResponse created = createTask("Find this task");

        Optional<TaskResponse> result =
                taskService.getTaskById(created.id());

        assertTrue(result.isPresent());
        assertEquals(created.id(), result.get().id());
        assertEquals("Find this task", result.get().title());
    }

    @Test
    void getTaskByIdShouldReturnEmptyForMissingTask() {
        assertTrue(taskService.getTaskById(999L).isEmpty());
    }

    // --------------------------------------------------
    // TASK UPDATING
    // --------------------------------------------------

    @Test
    void updateTaskShouldUpdateExistingTaskDetails() {
        TaskResponse created = createTask("Original title");

        Optional<TaskResponse> result = taskService.updateTask(
                created.id(),
                new UpdateTaskRequest(
                        "Updated title",
                        "Updated description",
                        TaskStatus.IN_PROGRESS
                )
        );

        assertTrue(result.isPresent());
        assertEquals("Updated title", result.get().title());
        assertEquals("Updated description", result.get().description());
        assertEquals(TaskStatus.IN_PROGRESS, result.get().status());
    }

    @Test
    void updateTaskShouldClearDescriptionWhenNullIsProvided() {
        TaskResponse created = taskService.createTask(
                new CreateTaskRequest(
                        "Task with description",
                        "Existing description",
                        null
                )
        );

        Optional<TaskResponse> result = taskService.updateTask(
                created.id(),
                new UpdateTaskRequest("Updated task", null, null)
        );

        assertTrue(result.isPresent());
        assertNull(result.get().description());
    }

    @Test
    void updateTaskShouldReturnEmptyForMissingTask() {
        Optional<TaskResponse> result = taskService.updateTask(
                999L,
                new UpdateTaskRequest("Updated", "Description", null)
        );

        assertTrue(result.isEmpty());
    }

    @Test
    void updateTaskShouldAllowUnchangedStatusWhenMilestonesExist() {
        TaskResponse created = createTask("Milestone task");

        TaskResponse withMilestone = taskService.addMilestone(
                created.id(),
                new MilestoneRequest("Complete first step")
        ).orElseThrow();

        Long milestoneId = withMilestone.milestones().get(0).id();

        TaskResponse completed = taskService.updateMilestoneCompletion(
                created.id(),
                milestoneId,
                new UpdateMilestoneRequest(true)
        ).orElseThrow();

        assertEquals(TaskStatus.COMPLETED, completed.status());

        Optional<TaskResponse> result = taskService.updateTask(
                created.id(),
                new UpdateTaskRequest(
                        "Updated milestone task",
                        "Updated description",
                        TaskStatus.COMPLETED
                )
        );

        assertTrue(result.isPresent());
        assertEquals(TaskStatus.COMPLETED, result.get().status());
        assertEquals("Updated milestone task", result.get().title());
    }

    @Test
    void updateTaskShouldRejectStatusChangeWhenMilestonesExist() {
        TaskResponse created = createTask("Milestone task");

        taskService.addMilestone(
                created.id(),
                new MilestoneRequest("Complete first step")
        );

        assertThrows(IllegalStateException.class, () ->
                taskService.updateTask(
                        created.id(),
                        new UpdateTaskRequest(
                                "Changed title",
                                "Changed description",
                                TaskStatus.COMPLETED
                        )
                )
        );

        TaskResponse unchanged =
                taskService.getTaskById(created.id()).orElseThrow();

        assertEquals("Milestone task", unchanged.title());
        assertEquals(TaskStatus.PENDING, unchanged.status());
    }

    @Test
    void updateTaskShouldKeepExistingStatusWhenStatusIsNull() {
        TaskResponse created = taskService.createTask(
                new CreateTaskRequest(
                        "Existing task",
                        "Description",
                        TaskStatus.IN_PROGRESS
                )
        );

        TaskResponse updated = taskService.updateTask(
                created.id(),
                new UpdateTaskRequest("Updated task", "New description", null)
        ).orElseThrow();

        assertEquals(TaskStatus.IN_PROGRESS, updated.status());
    }

    // --------------------------------------------------
    // TASK DELETION
    // --------------------------------------------------

    @Test
    void deleteTaskShouldRemoveExistingTask() {
        TaskResponse created = createTask("Delete this task");

        boolean deleted = taskService.deleteTask(created.id());

        assertTrue(deleted);
        assertFalse(taskRepository.existsById(created.id()));
    }

    @Test
    void deleteTaskShouldReturnFalseForMissingTask() {
        assertFalse(taskService.deleteTask(999L));
    }

    // --------------------------------------------------
    // MILESTONE CREATION
    // --------------------------------------------------

    @Test
    void addMilestoneShouldCreateAndReturnMilestone() {
        TaskResponse created = createTask("Task with milestone");

        Optional<TaskResponse> result = taskService.addMilestone(
                created.id(),
                new MilestoneRequest("Configure database")
        );

        assertTrue(result.isPresent());
        assertEquals(1, result.get().milestones().size());

        var milestone = result.get().milestones().get(0);

        assertNotNull(milestone.id());
        assertEquals("Configure database", milestone.title());
        assertFalse(milestone.completed());
        assertEquals(0, result.get().progressPercentage());
        assertEquals(TaskStatus.PENDING, result.get().status());
    }

    @Test
    void addMilestoneShouldReturnEmptyForMissingTask() {
        Optional<TaskResponse> result = taskService.addMilestone(
                999L,
                new MilestoneRequest("New milestone")
        );

        assertTrue(result.isEmpty());
    }

    // --------------------------------------------------
    // MILESTONE COMPLETION
    // --------------------------------------------------

    @Test
    void updateMilestoneCompletionShouldRecalculateProgressAndStatus() {
        TaskResponse created = createTask("Progress task");

        TaskResponse first = taskService.addMilestone(
                created.id(),
                new MilestoneRequest("First milestone")
        ).orElseThrow();

        TaskResponse second = taskService.addMilestone(
                created.id(),
                new MilestoneRequest("Second milestone")
        ).orElseThrow();

        Long firstId = first.milestones().get(0).id();
        Long secondId = second.milestones().get(1).id();

        TaskResponse halfway = taskService.updateMilestoneCompletion(
                created.id(),
                firstId,
                new UpdateMilestoneRequest(true)
        ).orElseThrow();

        assertEquals(50, halfway.progressPercentage());
        assertEquals(TaskStatus.IN_PROGRESS, halfway.status());

        TaskResponse completed = taskService.updateMilestoneCompletion(
                created.id(),
                secondId,
                new UpdateMilestoneRequest(true)
        ).orElseThrow();

        assertEquals(100, completed.progressPercentage());
        assertEquals(TaskStatus.COMPLETED, completed.status());
    }

    @Test
    void updateMilestoneCompletionShouldRevertStatusWhenUnticked() {
        TaskResponse created = createTask("Revert progress task");

        TaskResponse withMilestone = taskService.addMilestone(
                created.id(),
                new MilestoneRequest("Finish implementation")
        ).orElseThrow();

        Long milestoneId = withMilestone.milestones().get(0).id();

        taskService.updateMilestoneCompletion(
                created.id(),
                milestoneId,
                new UpdateMilestoneRequest(true)
        );

        TaskResponse reverted = taskService.updateMilestoneCompletion(
                created.id(),
                milestoneId,
                new UpdateMilestoneRequest(false)
        ).orElseThrow();

        assertEquals(0, reverted.progressPercentage());
        assertEquals(TaskStatus.PENDING, reverted.status());
    }

    @Test
    void updateMilestoneCompletionShouldReturnEmptyForMissingTask() {
        assertTrue(taskService.updateMilestoneCompletion(
                999L,
                1L,
                new UpdateMilestoneRequest(true)
        ).isEmpty());
    }

    @Test
    void updateMilestoneCompletionShouldReturnEmptyForMissingMilestone() {
        TaskResponse created = createTask("Existing task");

        assertTrue(taskService.updateMilestoneCompletion(
                created.id(),
                999L,
                new UpdateMilestoneRequest(true)
        ).isEmpty());
    }

    // --------------------------------------------------
    // MILESTONE DELETION
    // --------------------------------------------------

    @Test
    void deleteMilestoneShouldRecalculateProgressAndStatus() {
        TaskResponse created = createTask("Delete milestone task");

        TaskResponse first = taskService.addMilestone(
                created.id(),
                new MilestoneRequest("First milestone")
        ).orElseThrow();

        TaskResponse second = taskService.addMilestone(
                created.id(),
                new MilestoneRequest("Second milestone")
        ).orElseThrow();

        Long firstId = first.milestones().get(0).id();
        Long secondId = second.milestones().get(1).id();

        taskService.updateMilestoneCompletion(
                created.id(),
                firstId,
                new UpdateMilestoneRequest(true)
        );

        TaskResponse afterDeletion = taskService.deleteMilestone(
                created.id(),
                firstId
        ).orElseThrow();

        assertEquals(1, afterDeletion.milestones().size());
        assertEquals(0, afterDeletion.progressPercentage());
        assertEquals(TaskStatus.PENDING, afterDeletion.status());
        assertEquals(secondId, afterDeletion.milestones().get(0).id());
    }

    @Test
    void deleteLastMilestoneShouldClearProgressAndResetStatus() {
        TaskResponse created = createTask("Last milestone task");

        TaskResponse withMilestone = taskService.addMilestone(
                created.id(),
                new MilestoneRequest("Only milestone")
        ).orElseThrow();

        Long milestoneId = withMilestone.milestones().get(0).id();

        taskService.updateMilestoneCompletion(
                created.id(),
                milestoneId,
                new UpdateMilestoneRequest(true)
        );

        TaskResponse result = taskService.deleteMilestone(
                created.id(),
                milestoneId
        ).orElseThrow();

        assertTrue(result.milestones().isEmpty());
        assertNull(result.progressPercentage());
        assertEquals(TaskStatus.PENDING, result.status());
    }

    @Test
    void deleteMilestoneShouldReturnEmptyForMissingTask() {
        assertTrue(taskService.deleteMilestone(999L, 1L).isEmpty());
    }

    @Test
    void deleteMilestoneShouldReturnEmptyForMissingMilestone() {
        TaskResponse created = createTask("Existing task");

        assertTrue(taskService.deleteMilestone(
                created.id(),
                999L
        ).isEmpty());
    }

    // --------------------------------------------------
    // TEST HELPERS
    // --------------------------------------------------

    private TaskResponse createTask(String title) {
        return taskService.createTask(
                new CreateTaskRequest(title, "Test description", null)
        );
    }
}
