package com.codealpha.taskmanager;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TaskTest {

    @Test
    void progressShouldBeNullWhenTaskHasNoMilestones() {
        Task task = new Task();
        assertNull(task.getProgressPercentage());
    }

    @Test
    void progressShouldBeZeroWhenNoMilestonesAreCompleted() {
        Task task = new Task();
        task.addMilestone(new Milestone("First milestone"));
        assertEquals(0, task.getProgressPercentage());
    }

    @Test
    void progressShouldBeFiftyWhenHalfOfMilestonesAreCompleted() {
        Task task = new Task();
        Milestone first = new Milestone("First milestone");
        Milestone second = new Milestone("Second milestone");

        task.addMilestone(first);
        task.addMilestone(second);
        task.setMilestoneCompleted(first, true);

        assertEquals(50, task.getProgressPercentage());
    }

    @Test
    void progressShouldBeOneHundredWhenAllMilestonesAreCompleted() {
        Task task = new Task();
        Milestone first = new Milestone("First milestone");
        Milestone second = new Milestone("Second milestone");

        task.addMilestone(first);
        task.addMilestone(second);
        task.setMilestoneCompleted(first, true);
        task.setMilestoneCompleted(second, true);

        assertEquals(100, task.getProgressPercentage());
    }

    @Test
    void taskShouldRemainPendingWhenMilestoneIsIncomplete() {
        Task task = new Task();
        task.addMilestone(new Milestone("First milestone"));

        assertEquals(TaskStatus.PENDING, task.getStatus());
    }

    @Test
    void taskShouldBecomeInProgressWhenSomeMilestonesAreCompleted() {
        Task task = new Task();
        Milestone first = new Milestone("First milestone");
        Milestone second = new Milestone("Second milestone");

        task.addMilestone(first);
        task.addMilestone(second);
        task.setMilestoneCompleted(first, true);

        assertEquals(TaskStatus.IN_PROGRESS, task.getStatus());
    }

    @Test
    void taskShouldBecomeCompletedWhenAllMilestonesAreCompleted() {
        Task task = new Task();
        Milestone first = new Milestone("First milestone");
        Milestone second = new Milestone("Second milestone");

        task.addMilestone(first);
        task.addMilestone(second);
        task.setMilestoneCompleted(first, true);
        task.setMilestoneCompleted(second, true);

        assertEquals(TaskStatus.COMPLETED, task.getStatus());
    }

    @Test
    void taskShouldReturnToPendingWhenCompletedMilestoneIsUnticked() {
        Task task = new Task();
        Milestone milestone = new Milestone("First milestone");

        task.addMilestone(milestone);
        task.setMilestoneCompleted(milestone, true);
        task.setMilestoneCompleted(milestone, false);

        assertEquals(TaskStatus.PENDING, task.getStatus());
        assertEquals(0, task.getProgressPercentage());
    }

    @Test
    void taskShouldAllowManualStatusChangeWhenItHasNoMilestones() {
        Task task = new Task();
        task.changeStatus(TaskStatus.IN_PROGRESS);

        assertEquals(TaskStatus.IN_PROGRESS, task.getStatus());
        assertNull(task.getProgressPercentage());
    }

    @Test
    void taskShouldRejectManualStatusChangeWhenItHasMilestones() {
        Task task = new Task();
        task.addMilestone(new Milestone("First milestone"));

        assertThrows(
            IllegalStateException.class,
            () -> task.changeStatus(TaskStatus.COMPLETED)
        );
    }

    @Test
    void taskShouldRejectNullStatus() {
        Task task = new Task();

        assertThrows(
            IllegalArgumentException.class,
            () -> task.changeStatus(null)
        );
    }

    @Test
    void taskShouldRejectAddingTheSameMilestoneTwice() {
        Task task = new Task();
        Milestone milestone = new Milestone("First milestone");

        task.addMilestone(milestone);

        assertThrows(
            IllegalArgumentException.class,
            () -> task.addMilestone(milestone)
        );
    }

    @Test
    void taskShouldRejectCompletingAnotherTasksMilestone() {
        Task firstTask = new Task();
        Task secondTask = new Task();
        Milestone milestone = new Milestone("First milestone");

        firstTask.addMilestone(milestone);

        assertThrows(
            IllegalArgumentException.class,
            () -> secondTask.setMilestoneCompleted(milestone, true)
        );
    }

    @Test
    void taskShouldRecalculateStatusAndProgressWhenMilestonesAreRemoved() {
        Task task = new Task();
        Milestone first = new Milestone("First milestone");
        Milestone second = new Milestone("Second milestone");

        task.addMilestone(first);
        task.addMilestone(second);
        task.setMilestoneCompleted(first, true);

        assertEquals(TaskStatus.IN_PROGRESS, task.getStatus());
        assertEquals(50, task.getProgressPercentage());

        task.removeMilestone(first);

        assertEquals(TaskStatus.PENDING, task.getStatus());
        assertEquals(0, task.getProgressPercentage());

        task.removeMilestone(second);

        assertEquals(TaskStatus.PENDING, task.getStatus());
        assertNull(task.getProgressPercentage());
    }

    @Test
    void taskShouldRejectNullMilestone() {
        Task task = new Task();

        assertThrows(
            IllegalArgumentException.class,
            () -> task.addMilestone(null)
        );
    }

    @Test
    void taskShouldRejectAddingAMilestoneThatBelongsToAnotherTask() {
        Task firstTask = new Task();
        Task secondTask = new Task();
        Milestone milestone = new Milestone("First milestone");

        firstTask.addMilestone(milestone);

        assertThrows(
            IllegalArgumentException.class,
            () -> secondTask.addMilestone(milestone)
        );
    }
}
