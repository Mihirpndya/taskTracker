package com.mihir.taskTracker.service;

import com.mihir.taskTracker.dto.TaskDTO;
import com.mihir.taskTracker.dto.TaskResponseDTO;
import com.mihir.taskTracker.entity.Project;
import com.mihir.taskTracker.entity.Task;
import com.mihir.taskTracker.entity.TaskPriority;
import com.mihir.taskTracker.entity.TaskStatus;
import com.mihir.taskTracker.entity.User;
import com.mihir.taskTracker.exception.ResourceNotFoundException;
import com.mihir.taskTracker.repository.ProjectRepository;
import com.mihir.taskTracker.repository.TaskRepository;
import com.mihir.taskTracker.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TaskService taskService;

    private TaskDTO taskDTO;
    private Task task;
    private Project project;
    private User user;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(taskService, "defaultPriority", "MEDIUM");

        taskDTO = new TaskDTO("Test Task", TaskStatus.TODO, TaskPriority.HIGH, 1L, 1L, LocalDate.now());

        project = new Project();
        project.setId(1L);
        project.setName("Test Project");
        project.setTasks(new ArrayList<>());

        user = new User();
        user.setId(1L);
        user.setName("John Doe");
        user.setEmail("john@example.com");
        user.setRole("DEVELOPER");

        task = new Task();
        task.setId(1L);
        task.setTitle("Test Task");
        task.setStatus(TaskStatus.TODO);
        task.setPriority(TaskPriority.HIGH);
        task.setProject(project);
        task.setAssignee(user);
        task.setDueDate(LocalDate.now());
    }

    @Test
    void testCreateTask_Success() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        TaskResponseDTO response = taskService.createTask(taskDTO);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Test Task", response.getTitle());
        verify(projectRepository, times(1)).findById(1L);
        verify(userRepository, times(1)).findById(1L);
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    void testCreateTask_ProjectNotFound() {
        when(projectRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> taskService.createTask(taskDTO));
    }

    @Test
    void testGetTaskById_Success() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        TaskResponseDTO response = taskService.getTaskById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Test Task", response.getTitle());
        verify(taskRepository, times(1)).findById(1L);
    }

    @Test
    void testGetTaskById_NotFound() {
        when(taskRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> taskService.getTaskById(999L));
    }

    @Test
    void testGetAllTasks_Success() {
        List<Task> tasks = new ArrayList<>();
        tasks.add(task);
        Page<Task> page = new PageImpl<>(tasks, PageRequest.of(0, 10), 1);

        when(taskRepository.findAll(any(PageRequest.class))).thenReturn(page);

        Page<TaskResponseDTO> response = taskService.getAllTasks(null, null, 0, 10);

        assertNotNull(response);
        assertEquals(1, response.getTotalElements());
        verify(taskRepository, times(1)).findAll(any(PageRequest.class));
    }

    @Test
    void testGetTasksByProject_Success() {
        List<Task> tasks = new ArrayList<>();
        tasks.add(task);
        Page<Task> page = new PageImpl<>(tasks, PageRequest.of(0, 10), 1);

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(taskRepository.findByProjectId(1L, PageRequest.of(0, 10))).thenReturn(page);

        Page<TaskResponseDTO> response = taskService.getTasksByProject(1L, 0, 10);

        assertNotNull(response);
        assertEquals(1, response.getTotalElements());
        verify(projectRepository, times(1)).findById(1L);
        verify(taskRepository, times(1)).findByProjectId(1L, PageRequest.of(0, 10));
    }

    @Test
    void testUpdateTask_Success() {
        TaskDTO updateDTO = new TaskDTO("Updated Task", TaskStatus.IN_PROGRESS, TaskPriority.MEDIUM, 1L, null, null);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        TaskResponseDTO response = taskService.updateTask(1L, updateDTO);

        assertNotNull(response);
        verify(taskRepository, times(1)).findById(1L);
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    void testDeleteTask_Success() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        taskService.deleteTask(1L);

        verify(taskRepository, times(1)).findById(1L);
        verify(taskRepository, times(1)).delete(any(Task.class));
    }

    @Test
    void testDeleteTask_NotFound() {
        when(taskRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> taskService.deleteTask(999L));
    }
}

