package com.taskmaster.repository;

import com.taskmaster.model.Team;
import com.taskmaster.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeamRepository extends JpaRepository<Team, Long> {

    List<Team> findByTeamLead(User teamLead);

    List<Team> findByStatus(Team.TeamStatus status);

    @Query("SELECT t FROM Team t WHERE t.teamLead.id = :userId OR " +
           "EXISTS (SELECT 1 FROM TeamMember tm WHERE tm.team = t AND tm.user.id = :userId)")
    List<Team> findTeamsByUserId(@Param("userId") Long userId);

    @Query("SELECT t FROM Team t WHERE t.name LIKE %:searchTerm%")
    List<Team> searchTeams(@Param("searchTerm") String searchTerm);
}
