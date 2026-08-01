AttachmentRepositorypackage com.taskmaster.service;

import com.taskmaster.dto.TaskDTO;
import com.taskmaster.exception.BadRequestException;
import com.taskmaster.exception.ResourceNotFoundException;
import com.taskmaster.model.Project;
import com.taskmaster.model.Task;
import com.taskmaster.model.Team;
import com.taskmaster.model.User;
import com.taskmaster.repository.TaskRepository;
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
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final TeamRepository teamRepository;
    private final UserService userService;
    private final NotificationService notificationService;

    public TaskDTO createTask(TaskDTO taskDTO, Long createdById) {
        User creator = userService.getUserById(createdById);
        Project project = projectRepository.findById(taskDTO.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", taskDTO.getProjectId()));
        Team team = teamRepository.findById(taskDTO.getTeamId())
                .orElseThrow(() -> new ResourceNotFoundException("Team", "id", taskDTO.getTeamId()));

        Task task = Task.builder()
                .title(taskDTO.getTitle())
                .description(taskDTO.getDescription())
                .project(project)
                .team(team)
                .priority(Task.TaskPriority.valueOf((taskDTO.getPriority() != null ? taskDTO.getPriority() : "MEDIUM").toUpperCase()))
                .status(Task.TaskStatus.TODO)
                .dueDate(taskDTO.getDueDate())
                .tags(taskDTO.getTags())
                .createdByUser(creator)
                .isDeleted(false)
                .build();

        if (taskDTO.getAssignedToId() != null) {
            User assignee = userService.getUserById(taskDTO.getAssignedToId());
            task.setAssignedTo(assignee);
            Task savedTask = taskRepository.save(task);
            notificationService.createNotification(assignee.getId(), "TASK_ASSIGNED", 
                    savedTask.getId(), "Task '" + savedTask.getTitle() + "' assigned to you");
            log.info("Task created and assigned to user: {}", assignee.getId());
            return convertToDTO(savedTask);
        }

        Task savedTask = taskRepository.save(task);
        log.info("Task created: {}", savedTask.getId());
        return convertToDTO(savedTask);
    }

    public TaskDTO getTaskById(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", id));
        return convertToDTO(task);
    }

    public TaskDTO updateTask(Long id, TaskDTO taskDTO) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", id));

        if (taskDTO.getTitle() != null) {
            task.setTitle(taskDTO.getTitle());
        }
        if (taskDTO.getDescription() != null) {
            task.setDescription(taskDTO.getDescription());
        }
        if (taskDTO.getPriority() != null) {
            task.setPriority(Task.TaskPriority.valueOf(taskDTO.getPriority().toUpperCase()));
        }
        if (taskDTO.getDueDate() != null) {
            task.setDueDate(taskDTO.getDueDate());
        }
        if (taskDTO.getTags() != null) {
            task.setTags(taskDTO.getTags());
        }

        task.setUpdatedAt(LocalDateTime.now());
        Task updatedTask = taskRepository.save(task);
        log.info("Task updated: {}", id);
        return convertToDTO(updatedTask);
    }

    public TaskDTO updateTaskStatus(Long id, String status) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", id));

        try {
            Task.TaskStatus newStatus = Task.TaskStatus.valueOf(status.toUpperCase());
            task.setStatus(newStatus);
            task.setUpdatedAt(LocalDateTime.now());
            Task updatedTask = taskRepository.save(task);
            
            if (task.getAssignedTo() != null) {
                notificationService.createNotification(task.getAssignedTo().getId(), "TASK_UPDATED",
                        task.getId(), "Task '" + task.getTitle() + "' status updated to " + status);
            }
            
            log.info("Task status updated: {} to {}", id, status);
            return convertToDTO(updatedTask);
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid task status: " + status);
        }
    }

    public TaskDTO assignTask(Long id, Long assigneeId) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", id));
        User assignee = userService.getUserById(assigneeId);

        task.setAssignedTo(assignee);
        task.setUpdatedAt(LocalDateTime.now());
        Task updatedTask = taskRepository.save(task);
        
        notificationService.createNotification(assignee.getId(), "TASK_ASSIGNED",
                task.getId(), "Task '" + task.getTitle() + "' assigned to you");
        
        log.info("Task assigned to user: {}", assigneeId);
        return convertToDTO(updatedTask);
    }

    public void deleteTask(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", id));
        task.setIsDeleted(true);
        task.setUpdatedAt(LocalDateTime.now());
        taskRepository.save(task);
        log.info("Task deleted: {}", id);
    }

    public List<TaskDTO> getTasksAssignedToUser(Long userId) {
        return taskRepository.findTasksAssignedToUser(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<TaskDTO> getTasksByProject(Long projectId) {
        return taskRepository.findTasksByProjectId(projectId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<TaskDTO> getTasksByTeam(Long teamId) {
        return taskRepository.findTasksByTeamId(teamId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<TaskDTO> getTasksByStatus(String status) {
        try {
            Task.TaskStatus taskStatus = Task.TaskStatus.valueOf(status.toUpperCase());
            return taskRepository.findTasksByStatus(taskStatus).stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid task status: " + status);
        }
    }

    public List<TaskDTO> getTasksByPriority(String priority) {
        try {
            Task.TaskPriority taskPriority = Task.TaskPriority.valueOf(priority.toUpperCase());
            return taskRepository.findTasksByPriority(taskPriority).stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid task priority: " + priority);
        }
    }

    public List<TaskDTO> searchTasks(String searchTerm) {
        return taskRepository.searchTasks(searchTerm).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private TaskDTO convertToDTO(Task task) {
        return TaskDTO.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .projectId(task.getProject().getId())
                .teamId(task.getTeam().getId())
                .assignedToId(task.getAssignedTo() != null ? task.getAssignedTo().getId() : null)
                .createdByUserId(task.getCreatedByUser().getId())
                .priority(task.getPriority().toString())
                .status(task.getStatus().toString())
                .dueDate(task.getDueDate())
                .tags(task.getTags())
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .isDeleted(task.getIsDeleted())
                .build();
    }
}
