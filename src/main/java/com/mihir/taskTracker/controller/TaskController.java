package com.mihir.taskTracker.controller;

import com.mihir.taskTracker.dto.TaskDTO;
import com.mihir.taskTracker.dto.TaskResponseDTO;
import com.mihir.taskTracker.entity.TaskStatus;
import com.mihir.taskTracker.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @Value("${pagination.default-page-size}")
    private int defaultPageSize;

    @PostMapping
    public ResponseEntity<TaskResponseDTO> createTask(@Valid @RequestBody TaskDTO taskDTO) {
        TaskResponseDTO response = taskService.createTask(taskDTO);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<Page<TaskResponseDTO>> getAllTasks(
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "${pagination.default-page-size}") int size) {
        if (size <= 0) size = defaultPageSize;
        Page<TaskResponseDTO> response = taskService.getAllTasks(projectId, status, page, size);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> getTaskById(@PathVariable Long id) {
        TaskResponseDTO response = taskService.getTaskById(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskDTO taskDTO) {
        TaskResponseDTO response = taskService.updateTask(id, taskDTO);
        return ResponseEntity.ok(response);
    }
    //filter by status and apply pagination to get all tasks endpoint
    @GetMapping("/status/{status}")
    public ResponseEntity<Page<TaskResponseDTO>> getTasksByStatus(
            @PathVariable TaskStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "${pagination.default-page-size}") int size) {
        if (size <= 0) size = defaultPageSize;
        Page<TaskResponseDTO> response = taskService.getTasksByStatus(status, page, size);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }
}


