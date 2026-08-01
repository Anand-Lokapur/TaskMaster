package com.taskmaster.repository;

import com.taskmaster.model.Task;
import com.taskmaster.model.User;
import com.taskmaster.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByAssignedTo(User assignedTo);

    List<Task> findByProject(Project project);

    List<Task> findByStatus(Task.TaskStatus status);

    List<Task> findByPriority(Task.TaskPriority priority);

    @Query("SELECT t FROM Task t WHERE t.assignedTo.id = :userId AND t.isDeleted = false")
    List<Task> findTasksAssignedToUser(@Param("userId") Long userId);

    @Query("SELECT t FROM Task t WHERE t.project.id = :projectId AND t.isDeleted = false")
    List<Task> findTasksByProjectId(@Param("projectId") Long projectId);

    @Query("SELECT t FROM Task t WHERE (t.title LIKE %:searchTerm% OR t.description LIKE %:searchTerm%) AND t.isDeleted = false")
    List<Task> searchTasks(@Param("searchTerm") String searchTerm);

    @Query("SELECT t FROM Task t WHERE t.status = :status AND t.isDeleted = false")
    List<Task> findTasksByStatus(@Param("status") Task.TaskStatus status);

    @Query("SELECT t FROM Task t WHERE t.priority = :priority AND t.isDeleted = false")
    List<Task> findTasksByPriority(@Param("priority") Task.TaskPriority priority);

    @Query("SELECT t FROM Task t WHERE t.project.team.id = :teamId AND t.isDeleted = false")
    List<Task> findTasksByTeamId(@Param("teamId") Long teamId);
}
