package com.codealpha.taskmanager.controller;

import com.codealpha.taskmanager.repository.TaskRepository;
import com.codealpha.taskmanager.service.TaskService;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper objectMapper;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private TaskService taskService;

    @BeforeEach
    void cleanDatabase() {
        taskRepository.deleteAll();
        taskRepository.flush();
    }

    // --------------------------------------------------
    // CREATE TASK
    // --------------------------------------------------

    @Test
    void createTaskShouldReturn201AndCreatedTask() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Learn Spring Boot",
                                    "description": "Build a REST API"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Learn Spring Boot"))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.milestones", hasSize(0)))
                .andExpect(jsonPath("$.progressPercentage").value(nullValue()));
    }

    @Test
    void createTaskShouldRejectBlankTitle() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "   ",
                                    "description": "Invalid task"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.title").exists());
    }

    // --------------------------------------------------
    // GET TASKS
    // --------------------------------------------------

    @Test
    void getAllTasksShouldReturn200AndTaskList() throws Exception {
        createTask("First task");
        createTask("Second task");

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void getAllTasksShouldReturnEmptyListWhenNoTasksExist() throws Exception {
        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void getTaskByIdShouldReturn200ForExistingTask() throws Exception {
        Long taskId = createTask("Find this task");

        mockMvc.perform(get("/api/tasks/{id}", taskId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(taskId))
                .andExpect(jsonPath("$.title").value("Find this task"));
    }

    @Test
    void getTaskByIdShouldReturn404ForMissingTask() throws Exception {
        mockMvc.perform(get("/api/tasks/999"))
                .andExpect(status().isNotFound());
    }

    // --------------------------------------------------
    // UPDATE TASK
    // --------------------------------------------------

    @Test
    void updateTaskShouldReturn200AndUpdatedTask() throws Exception {
        Long taskId = createTask("Original title");

        mockMvc.perform(put("/api/tasks/{id}", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Updated title",
                                    "description": "Updated description",
                                    "status": "IN_PROGRESS"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated title"))
                .andExpect(jsonPath("$.description").value("Updated description"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    @Test
    void updateTaskShouldReturn404ForMissingTask() throws Exception {
        mockMvc.perform(put("/api/tasks/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Updated title",
                                    "description": "Description"
                                }
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateTaskShouldRejectBlankTitle() throws Exception {
        Long taskId = createTask("Original title");

        mockMvc.perform(put("/api/tasks/{id}", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "",
                                    "description": "Invalid update"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists());
    }

    @Test
    void updateTaskShouldReturn409WhenChangingMilestoneControlledStatus()
            throws Exception {

        Long taskId = createTask("Milestone task");
        createMilestone(taskId, "Complete implementation");

        mockMvc.perform(put("/api/tasks/{id}", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Milestone task",
                                    "description": "Updated description",
                                    "status": "COMPLETED"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    // --------------------------------------------------
    // DELETE TASK
    // --------------------------------------------------

    @Test
    void deleteTaskShouldReturn204ForExistingTask() throws Exception {
        Long taskId = createTask("Delete this task");

        mockMvc.perform(delete("/api/tasks/{id}", taskId))
                .andExpect(status().isNoContent());

        assertFalse(taskRepository.existsById(taskId));
    }

    @Test
    void deleteTaskShouldReturn404ForMissingTask() throws Exception {
        mockMvc.perform(delete("/api/tasks/999"))
                .andExpect(status().isNotFound());
    }

    // --------------------------------------------------
    // ADD MILESTONE
    // --------------------------------------------------

    @Test
    void addMilestoneShouldReturn200AndUpdatedTask() throws Exception {
        Long taskId = createTask("Task with milestone");

        mockMvc.perform(post("/api/tasks/{taskId}/milestones", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Configure database"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.milestones", hasSize(1)))
                .andExpect(jsonPath("$.milestones[0].id").isNumber())
                .andExpect(jsonPath("$.milestones[0].title")
                        .value("Configure database"))
                .andExpect(jsonPath("$.milestones[0].completed").value(false))
                .andExpect(jsonPath("$.progressPercentage").value(0));
    }

    @Test
    void addMilestoneShouldReturn404ForMissingTask() throws Exception {
        mockMvc.perform(post("/api/tasks/999/milestones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "New milestone"
                                }
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void addMilestoneShouldRejectBlankTitle() throws Exception {
        Long taskId = createTask("Existing task");

        mockMvc.perform(post("/api/tasks/{taskId}/milestones", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "   "
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists());
    }

    // --------------------------------------------------
    // UPDATE MILESTONE COMPLETION
    // --------------------------------------------------

    @Test
    void updateMilestoneShouldMarkItCompleted() throws Exception {
        Long taskId = createTask("Task with milestone");
        Long milestoneId = createMilestone(taskId, "Complete API");

        mockMvc.perform(patch(
                                "/api/tasks/{taskId}/milestones/{milestoneId}",
                                taskId,
                                milestoneId
                        )
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "completed": true
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.milestones[0].completed").value(true))
                .andExpect(jsonPath("$.progressPercentage").value(100))
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    void updateMilestoneShouldAllowUntickingIt() throws Exception {
        Long taskId = createTask("Task with milestone");
        Long milestoneId = createMilestone(taskId, "Complete API");

        mockMvc.perform(patch(
                                "/api/tasks/{taskId}/milestones/{milestoneId}",
                                taskId,
                                milestoneId
                        )
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "completed": true
                                }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(patch(
                                "/api/tasks/{taskId}/milestones/{milestoneId}",
                                taskId,
                                milestoneId
                        )
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "completed": false
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.milestones[0].completed").value(false))
                .andExpect(jsonPath("$.progressPercentage").value(0))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void updateMilestoneShouldReturn404ForMissingTask() throws Exception {
        mockMvc.perform(patch("/api/tasks/999/milestones/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "completed": true
                                }
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateMilestoneShouldReturn404ForMissingMilestone() throws Exception {
        Long taskId = createTask("Existing task");

        mockMvc.perform(patch(
                                "/api/tasks/{taskId}/milestones/999",
                                taskId
                        )
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "completed": true
                                }
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateMilestoneShouldRejectMissingCompletedField() throws Exception {
        Long taskId = createTask("Task with milestone");
        Long milestoneId = createMilestone(taskId, "Complete API");

        mockMvc.perform(patch(
                                "/api/tasks/{taskId}/milestones/{milestoneId}",
                                taskId,
                                milestoneId
                        )
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.completed")
                        .value("completed must be provided"));
    }

    @Test
    void updateMilestoneShouldRejectMisspelledCompletedField()
            throws Exception {

        Long taskId = createTask("Task with milestone");
        Long milestoneId = createMilestone(taskId, "Complete API");

        mockMvc.perform(patch(
                                "/api/tasks/{taskId}/milestones/{milestoneId}",
                                taskId,
                                milestoneId
                        )
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "complete": true
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    // --------------------------------------------------
    // DELETE MILESTONE
    // --------------------------------------------------

    @Test
    void deleteMilestoneShouldReturn200AndUpdatedTask() throws Exception {
        Long taskId = createTask("Task with milestone");
        Long milestoneId = createMilestone(taskId, "Remove this milestone");

        mockMvc.perform(delete(
                                "/api/tasks/{taskId}/milestones/{milestoneId}",
                                taskId,
                                milestoneId
                        ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.milestones", hasSize(0)))
                .andExpect(jsonPath("$.progressPercentage").value(nullValue()))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void deleteMilestoneShouldReturn404ForMissingTask() throws Exception {
        mockMvc.perform(delete("/api/tasks/999/milestones/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteMilestoneShouldReturn404ForMissingMilestone() throws Exception {
        Long taskId = createTask("Existing task");

        mockMvc.perform(delete(
                                "/api/tasks/{taskId}/milestones/999",
                                taskId
                        ))
                .andExpect(status().isNotFound());
    }

    // --------------------------------------------------
    // TEST HELPERS
    // --------------------------------------------------

    private Long createTask(String title) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                java.util.Map.of(
                                        "title", title,
                                        "description", "Controller test task"
                                )
                        )))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode response = objectMapper.readTree(
                result.getResponse().getContentAsString()
        );

        return response.get("id").asLong();
    }

    private Long createMilestone(Long taskId, String title) throws Exception {
        MvcResult result = mockMvc.perform(post(
                                "/api/tasks/{taskId}/milestones",
                                taskId
                        )
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                java.util.Map.of("title", title)
                        )))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode response = objectMapper.readTree(
                result.getResponse().getContentAsString()
        );

        return response.get("milestones").get(0).get("id").asLong();
    }
}
