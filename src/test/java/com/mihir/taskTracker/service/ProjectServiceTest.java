package com.mihir.taskTracker.service;

import com.mihir.taskTracker.dto.ProjectDTO;
import com.mihir.taskTracker.dto.ProjectResponseDTO;
import com.mihir.taskTracker.entity.Project;
import com.mihir.taskTracker.exception.ResourceNotFoundException;
import com.mihir.taskTracker.repository.ProjectRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private ProjectService projectService;

    private ProjectDTO projectDTO;
    private Project project;

    @BeforeEach
    void setUp() {
        projectDTO = new ProjectDTO("Test Project", "Test Description");
        project = new Project();
        project.setId(1L);
        project.setName("Test Project");
        project.setDescription("Test Description");
        project.setCreatedAt(LocalDateTime.now());
        project.setTasks(new ArrayList<>());
    }

    @Test
    void testCreateProject_Success() {
        when(projectRepository.save(any(Project.class))).thenReturn(project);

        ProjectResponseDTO response = projectService.createProject(projectDTO);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Test Project", response.getName());
        assertEquals("Test Description", response.getDescription());
        verify(projectRepository, times(1)).save(any(Project.class));
    }

    @Test
    void testGetProjectById_Success() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        ProjectResponseDTO response = projectService.getProjectById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Test Project", response.getName());
        verify(projectRepository, times(1)).findById(1L);
    }

    @Test
    void testGetProjectById_NotFound() {
        when(projectRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> projectService.getProjectById(999L));
    }

    @Test
    void testGetAllProjects_Success() {
        List<Project> projects = new ArrayList<>();
        projects.add(project);
        Page<Project> page = new PageImpl<>(projects, PageRequest.of(0, 10), 1);

        when(projectRepository.findAll(any(PageRequest.class))).thenReturn(page);

        Page<ProjectResponseDTO> response = projectService.getAllProjects(0, 10);

        assertNotNull(response);
        assertEquals(1, response.getTotalElements());
        verify(projectRepository, times(1)).findAll(any(PageRequest.class));
    }

    @Test
    void testUpdateProject_Success() {
        ProjectDTO updateDTO = new ProjectDTO("Updated Project", "Updated Description");
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(projectRepository.save(any(Project.class))).thenReturn(project);

        ProjectResponseDTO response = projectService.updateProject(1L, updateDTO);

        assertNotNull(response);
        verify(projectRepository, times(1)).findById(1L);
        verify(projectRepository, times(1)).save(any(Project.class));
    }

    @Test
    void testDeleteProject_Success() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        projectService.deleteProject(1L);

        verify(projectRepository, times(1)).findById(1L);
        verify(projectRepository, times(1)).delete(any(Project.class));
    }

    @Test
    void testDeleteProject_NotFound() {
        when(projectRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> projectService.deleteProject(999L));
    }
}

