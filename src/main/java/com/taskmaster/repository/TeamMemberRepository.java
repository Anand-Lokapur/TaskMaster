package com.taskmaster.repository;

import com.taskmaster.model.TeamMember;
import com.taskmaster.model.Team;
import com.taskmaster.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeamMemberRepository extends JpaRepository<TeamMember, Long> {

    @Query("SELECT tm FROM TeamMember tm WHERE tm.team.id = :teamId")
    List<TeamMember> findMembersByTeamId(@Param("teamId") Long teamId);

    @Query("SELECT tm FROM TeamMember tm WHERE tm.user.id = :userId")
    List<TeamMember> findTeamsByUserId(@Param("userId") Long userId);

    Optional<TeamMember> findByTeamAndUser(Team team, User user);

    @Query("SELECT CASE WHEN COUNT(tm) > 0 THEN true ELSE false END FROM TeamMember tm WHERE tm.team.id = :teamId AND tm.user.id = :userId")
    Boolean isUserMemberOfTeam(@Param("teamId") Long teamId, @Param("userId") Long userId);
}
