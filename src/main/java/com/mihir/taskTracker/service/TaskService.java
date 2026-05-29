package com.mihir.taskTracker.service;

import com.mihir.taskTracker.dto.TaskDTO;
import com.mihir.taskTracker.dto.TaskResponseDTO;
import com.mihir.taskTracker.entity.Task;
import com.mihir.taskTracker.entity.TaskPriority;
import com.mihir.taskTracker.entity.TaskStatus;
import com.mihir.taskTracker.exception.ResourceNotFoundException;
import com.mihir.taskTracker.repository.ProjectRepository;
import com.mihir.taskTracker.repository.TaskRepository;
import com.mihir.taskTracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    @Value("${task.default-priority}")
    private String defaultPriority;

    public TaskResponseDTO createTask(TaskDTO taskDTO) {
        // Validate project exists
        var project = projectRepository.findById(taskDTO.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + taskDTO.getProjectId()));

        Task task = new Task();
        task.setTitle(taskDTO.getTitle());
        task.setStatus(taskDTO.getStatus() != null ? taskDTO.getStatus() : TaskStatus.TODO);
        task.setPriority(taskDTO.getPriority() != null ? taskDTO.getPriority() : TaskPriority.valueOf(defaultPriority));
        task.setProject(project);
        task.setDueDate(taskDTO.getDueDate());

        // Validate assignee if provided
        if (taskDTO.getAssigneeId() != null) {
            var assignee = userRepository.findById(taskDTO.getAssigneeId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + taskDTO.getAssigneeId()));
            task.setAssignee(assignee);
        }

        Task savedTask = taskRepository.save(task);
        return mapToResponseDTO(savedTask);
    }

    public Page<TaskResponseDTO> getAllTasks(Long projectId, TaskStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        if (projectId != null && status != null) {
            return taskRepository.findByProjectIdAndStatus(projectId, status, pageable)
                    .map(this::mapToResponseDTO);
        } else if (projectId != null) {
            return taskRepository.findByProjectId(projectId, pageable)
                    .map(this::mapToResponseDTO);
        } else if (status != null) {
            return taskRepository.findByStatus(status, pageable)
                    .map(this::mapToResponseDTO);
        } else {
            return taskRepository.findAll(pageable)
                    .map(this::mapToResponseDTO);
        }
    }

    public Page<TaskResponseDTO> getTasksByProject(Long projectId, int page, int size) {
        // Validate project exists
        projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        Pageable pageable = PageRequest.of(page, size);
        return taskRepository.findByProjectId(projectId, pageable)
                .map(this::mapToResponseDTO);
    }

    public TaskResponseDTO getTaskById(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        return mapToResponseDTO(task);
    }

    public TaskResponseDTO updateTask(Long id, TaskDTO taskDTO) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));

        task.setTitle(taskDTO.getTitle());
        
        if (taskDTO.getStatus() != null) {
            task.setStatus(taskDTO.getStatus());
        }
        
        if (taskDTO.getPriority() != null) {
            task.setPriority(taskDTO.getPriority());
        }

        if (taskDTO.getProjectId() != null && !taskDTO.getProjectId().equals(task.getProject().getId())) {
            var newProject = projectRepository.findById(taskDTO.getProjectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + taskDTO.getProjectId()));
            task.setProject(newProject);
        }

        if (taskDTO.getAssigneeId() != null) {
            var assignee = userRepository.findById(taskDTO.getAssigneeId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + taskDTO.getAssigneeId()));
            task.setAssignee(assignee);
        } else {
            task.setAssignee(null);
        }

        task.setDueDate(taskDTO.getDueDate());

        Task updatedTask = taskRepository.save(task);
        return mapToResponseDTO(updatedTask);
    }

    public void deleteTask(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        taskRepository.delete(task);
    }
    //implement filter by status and apply pagination to get all tasks endpoint
    public Page<TaskResponseDTO> getTasksByStatus(TaskStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return taskRepository.findByStatus(status, pageable)
                .map(this::mapToResponseDTO);
    }

    private TaskResponseDTO mapToResponseDTO(Task task) {
        TaskResponseDTO dto = new TaskResponseDTO();
        dto.setId(task.getId());
        dto.setTitle(task.getTitle());
        dto.setStatus(task.getStatus());
        dto.setPriority(task.getPriority());
        dto.setProjectId(task.getProject().getId());
        dto.setAssigneeId(task.getAssignee() != null ? task.getAssignee().getId() : null);
        dto.setDueDate(task.getDueDate());
        return dto;
    }
}

