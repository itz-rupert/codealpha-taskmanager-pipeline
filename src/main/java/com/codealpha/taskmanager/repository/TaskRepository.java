
package com.codealpha.taskmanager.repository;

import com.codealpha.taskmanager.Task;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {

    @Override
    @EntityGraph(attributePaths = "milestones")
    List<Task> findAll();

    @Override
    @EntityGraph(attributePaths = "milestones")
    Optional<Task> findById(Long id);
}
