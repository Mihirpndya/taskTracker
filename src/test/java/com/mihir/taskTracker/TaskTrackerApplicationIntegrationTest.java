package com.mihir.taskTracker;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mihir.taskTracker.dto.ProjectDTO;
import com.mihir.taskTracker.dto.UserDTO;
import com.mihir.taskTracker.dto.TaskDTO;
import com.mihir.taskTracker.entity.TaskStatus;
import com.mihir.taskTracker.entity.TaskPriority;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class TaskTrackerApplicationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testGetInfo() throws Exception {
        mockMvc.perform(get("/api/info")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Task Tracker API"))
                .andExpect(jsonPath("$.version").value("1.0.0"));
    }

    @Test
    void testCreateAndRetrieveProject() throws Exception {
        ProjectDTO projectDTO = new ProjectDTO("Integration Test Project", "Test Description");

        String createResponse = mockMvc.perform(post("/api/projects")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(projectDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Integration Test Project"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        mockMvc.perform(get("/api/projects")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(greaterThanOrEqualTo(1)));
    }

    @Test
    void testCreateAndRetrieveUser() throws Exception {
        UserDTO userDTO = new UserDTO("Integration Test User", "integration@example.com", "DEVELOPER");

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Integration Test User"))
                .andExpect(jsonPath("$.email").value("integration@example.com"));

        mockMvc.perform(get("/api/users")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(greaterThanOrEqualTo(1)));
    }

    @Test
    void testCreateProjectAndTask() throws Exception {
        // Create Project
        ProjectDTO projectDTO = new ProjectDTO("Task Integration Project", "Test");
        String projectResponse = mockMvc.perform(post("/api/projects")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(projectDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        // Extract project ID from response
        String projectId = objectMapper.readTree(projectResponse).get("id").asText();

        // Create Task
        TaskDTO taskDTO = new TaskDTO("Integration Test Task", TaskStatus.TODO, TaskPriority.HIGH, Long.parseLong(projectId), null, LocalDate.now());

        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(taskDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").value("Integration Test Task"))
                .andExpect(jsonPath("$.status").value("TODO"));

        // Retrieve tasks by project
        mockMvc.perform(get("/api/projects/" + projectId + "/tasks")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(greaterThanOrEqualTo(1)));
    }

    @Test
    void testUpdateTask() throws Exception {
        // Create Project
        ProjectDTO projectDTO = new ProjectDTO("Update Task Project", "Test");
        String projectResponse = mockMvc.perform(post("/api/projects")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(projectDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String projectId = objectMapper.readTree(projectResponse).get("id").asText();

        // Create Task
        TaskDTO taskDTO = new TaskDTO("Original Task", TaskStatus.TODO, TaskPriority.LOW, Long.parseLong(projectId), null, null);
        String taskResponse = mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(taskDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String taskId = objectMapper.readTree(taskResponse).get("id").asText();

        // Update Task
        TaskDTO updateDTO = new TaskDTO("Updated Task", TaskStatus.IN_PROGRESS, TaskPriority.HIGH, Long.parseLong(projectId), null, null);
        mockMvc.perform(put("/api/tasks/" + taskId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Task"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    @Test
    void testDeleteProject() throws Exception {
        // Create Project
        ProjectDTO projectDTO = new ProjectDTO("Delete Project", "Test");
        String projectResponse = mockMvc.perform(post("/api/projects")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(projectDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String projectId = objectMapper.readTree(projectResponse).get("id").asText();

        // Delete Project
        mockMvc.perform(delete("/api/projects/" + projectId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());

        // Verify deletion (should return 404)
        mockMvc.perform(get("/api/projects/" + projectId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void testValidationError() throws Exception {
        // Missing required field: name
        ProjectDTO invalidProjectDTO = new ProjectDTO("", "Test Description");

        mockMvc.perform(post("/api/projects")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidProjectDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Error"));
    }

    @Test
    void testInvalidEmail() throws Exception {
        UserDTO invalidUserDTO = new UserDTO("Test User", "invalid-email", "DEVELOPER");

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidUserDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Error"));
    }

    @Test
    void testDuplicateEmail() throws Exception {
        UserDTO userDTO = new UserDTO("Test User 1", "duplicate@example.com", "DEVELOPER");

        // Create first user
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userDTO)))
                .andExpect(status().isCreated());

        // Try to create another user with same email
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userDTO)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Email Already Exists"));
    }
}

