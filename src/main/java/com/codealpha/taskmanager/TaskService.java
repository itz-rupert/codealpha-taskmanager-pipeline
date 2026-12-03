package com.codealpha.taskmanager;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TaskService {

    private final ConcurrentHashMap<Long, Task> tasks = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(0);

    public Task createTask(Task task) {
        Long id = idCounter.incrementAndGet();

        task.setId(id);

        if (task.getStatus() == null) {
            task.setStatus(TaskStatus.PENDING);
        }

        tasks.put(id, task);

        return task;
    }

    public List<Task> getAllTasks() {
        return List.copyOf(tasks.values());
    }

    public Optional<Task> getTaskById(Long id) {
        return Optional.ofNullable(tasks.get(id));
    }

    public Optional<Task> updateTask(Long id, Task updatedTask) {
        if (!tasks.containsKey(id)) {
            return Optional.empty();
        }

        updatedTask.setId(id);

        if (updatedTask.getStatus() == null) {
            updatedTask.setStatus(TaskStatus.PENDING);
        }

        tasks.put(id, updatedTask);

        return Optional.of(updatedTask);
    }

    public boolean deleteTask(Long id) {
        return tasks.remove(id) != null;
    }
}
