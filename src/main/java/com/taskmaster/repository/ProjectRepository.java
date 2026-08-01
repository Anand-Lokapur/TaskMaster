package com.taskmaster.repository;

import com.taskmaster.model.Project;
import com.taskmaster.model.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByTeam(Team team);

    List<Project> findByStatus(Project.ProjectStatus status);

    @Query("SELECT p FROM Project p WHERE p.team.id = :teamId")
    List<Project> findProjectsByTeamId(@Param("teamId") Long teamId);

    @Query("SELECT p FROM Project p WHERE p.name LIKE %:searchTerm% OR p.description LIKE %:searchTerm%")
    List<Project> searchProjects(@Param("searchTerm") String searchTerm);
}
