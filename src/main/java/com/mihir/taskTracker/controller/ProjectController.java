package com.mihir.taskTracker.controller;

import com.mihir.taskTracker.dto.ProjectDTO;
import com.mihir.taskTracker.dto.ProjectResponseDTO;
import com.mihir.taskTracker.dto.TaskResponseDTO;
import com.mihir.taskTracker.service.ProjectService;
import com.mihir.taskTracker.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;
    private final TaskService taskService;

    @Value("${pagination.default-page-size}")
    private int defaultPageSize;

    @PostMapping
    public ResponseEntity<ProjectResponseDTO> createProject(@Valid @RequestBody ProjectDTO projectDTO) {
        ProjectResponseDTO response = projectService.createProject(projectDTO);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<Page<ProjectResponseDTO>> getAllProjects(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "${pagination.default-page-size}") int size) {
        if (size <= 0) size = defaultPageSize;
        Page<ProjectResponseDTO> response = projectService.getAllProjects(page, size);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> getProjectById(@PathVariable Long id) {
        ProjectResponseDTO response = projectService.getProjectById(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> updateProject(
            @PathVariable Long id,
            @Valid @RequestBody ProjectDTO projectDTO) {
        ProjectResponseDTO response = projectService.updateProject(id, projectDTO);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable Long id) {
        projectService.deleteProject(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/tasks")
    public ResponseEntity<Page<TaskResponseDTO>> getProjectTasks(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "${pagination.default-page-size}") int size) {
        if (size <= 0) size = defaultPageSize;
        Page<TaskResponseDTO> response = taskService.getTasksByProject(id, page, size);
        return ResponseEntity.ok(response);
    }
}


