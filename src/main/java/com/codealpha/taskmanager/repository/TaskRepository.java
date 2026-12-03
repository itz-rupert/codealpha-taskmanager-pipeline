package com.codealpha.taskmanager.repository;

import com.codealpha.taskmanager.Task;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
}
