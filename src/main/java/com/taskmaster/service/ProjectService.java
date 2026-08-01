package com.taskmaster.service;

import com.taskmaster.dto.ProjectDTO;
import com.taskmaster.exception.ResourceNotFoundException;
import com.taskmaster.model.Project;
import com.taskmaster.model.Team;
import com.taskmaster.repository.ProjectRepository;
import com.taskmaster.repository.TeamRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final TeamRepository teamRepository;

    public ProjectDTO createProject(ProjectDTO projectDTO, Long createdById) {
        Team team = teamRepository.findById(projectDTO.getTeamId())
                .orElseThrow(() -> new ResourceNotFoundException("Team", "id", projectDTO.getTeamId()));

        Project project = Project.builder()
                .name(projectDTO.getName())
                .description(projectDTO.getDescription())
                .team(team)
                .startDate(projectDTO.getStartDate())
                .endDate(projectDTO.getEndDate())
                .status(Project.ProjectStatus.PLANNING)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Project savedProject = projectRepository.save(project);
        log.info("Project created: {}", savedProject.getId());
        return convertToDTO(savedProject);
    }

    public ProjectDTO getProjectById(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
        return convertToDTO(project);
    }

    public ProjectDTO updateProject(Long id, ProjectDTO projectDTO) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));

        if (projectDTO.getName() != null) {
            project.setName(projectDTO.getName());
        }
        if (projectDTO.getDescription() != null) {
            project.setDescription(projectDTO.getDescription());
        }
        if (projectDTO.getStartDate() != null) {
            project.setStartDate(projectDTO.getStartDate());
        }
        if (projectDTO.getEndDate() != null) {
            project.setEndDate(projectDTO.getEndDate());
        }
        if (projectDTO.getStatus() != null) {
            project.setStatus(Project.ProjectStatus.valueOf(projectDTO.getStatus().toUpperCase()));
        }

        project.setUpdatedAt(LocalDateTime.now());
        Project updatedProject = projectRepository.save(project);
        log.info("Project updated: {}", id);
        return convertToDTO(updatedProject);
    }

    public void deleteProject(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
        projectRepository.delete(project);
        log.info("Project deleted: {}", id);
    }

    public List<ProjectDTO> getProjectsByTeam(Long teamId) {
        return projectRepository.findProjectsByTeamId(teamId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ProjectDTO> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ProjectDTO> searchProjects(String searchTerm) {
        return projectRepository.searchProjects(searchTerm).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private ProjectDTO convertToDTO(Project project) {
        return ProjectDTO.builder()
                .id(project.getId())
                .name(project.getName())
                .description(project.getDescription())
                .teamId(project.getTeam().getId())
                .teamName(project.getTeam().getName())
                .startDate(project.getStartDate())
                .endDate(project.getEndDate())
                .status(project.getStatus().toString())
                .createdAt(project.getCreatedAt())
                .updatedAt(project.getUpdatedAt())
                .build();
    }
}
