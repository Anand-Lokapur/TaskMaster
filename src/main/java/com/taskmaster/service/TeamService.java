package com.taskmaster.service;

import com.taskmaster.dto.TeamDTO;
import com.taskmaster.exception.BadRequestException;
import com.taskmaster.exception.ResourceNotFoundException;
import com.taskmaster.model.Team;
import com.taskmaster.model.TeamMember;
import com.taskmaster.model.User;
import com.taskmaster.repository.TeamRepository;
import com.taskmaster.repository.TeamMemberRepository;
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
public class TeamService {

    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final UserService userService;

    public TeamDTO createTeam(TeamDTO teamDTO, Long teamLeadId) {
        User teamLead = userService.getUserById(teamLeadId);

        Team team = Team.builder()
                .name(teamDTO.getName())
                .description(teamDTO.getDescription())
                .teamLead(teamLead)
                .status(Team.TeamStatus.ACTIVE)
                .createdByUser(teamLead)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Team savedTeam = teamRepository.save(team);

        // Add team lead as a team member
        TeamMember teamLeadMember = TeamMember.builder()
                .team(savedTeam)
                .user(teamLead)
                .role(TeamMember.TeamMemberRole.TEAM_LEAD)
                .build();
        teamMemberRepository.save(teamLeadMember);

        log.info("Team created: {} by user: {}", savedTeam.getId(), teamLeadId);
        return convertToDTO(savedTeam);
    }

    public TeamDTO getTeamById(Long id) {
        Team team = teamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Team", "id", id));
        return convertToDTO(team);
    }

    public TeamDTO updateTeam(Long id, TeamDTO teamDTO) {
        Team team = teamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Team", "id", id));

        if (teamDTO.getName() != null) {
            team.setName(teamDTO.getName());
        }
        if (teamDTO.getDescription() != null) {
            team.setDescription(teamDTO.getDescription());
        }

        team.setUpdatedAt(LocalDateTime.now());
        Team updatedTeam = teamRepository.save(team);
        log.info("Team updated: {}", id);
        return convertToDTO(updatedTeam);
    }

    public void deleteTeam(Long id) {
        Team team = teamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Team", "id", id));
        team.setStatus(Team.TeamStatus.INACTIVE);
        team.setUpdatedAt(LocalDateTime.now());
        teamRepository.save(team);
        log.info("Team deleted: {}", id);
    }

    public List<TeamDTO> getTeamsByUserId(Long userId) {
        return teamRepository.findTeamsByUserId(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<TeamDTO> getAllTeams() {
        return teamRepository.findAll().stream()
                .filter(team -> team.getStatus() == Team.TeamStatus.ACTIVE)
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public void addTeamMember(Long teamId, Long userId, String role) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team", "id", teamId));
        User user = userService.getUserById(userId);

        // Check if user is already a member
        if (teamMemberRepository.isUserMemberOfTeam(teamId, userId)) {
            throw new BadRequestException("User is already a member of this team");
        }

        try {
            TeamMember.TeamMemberRole memberRole = TeamMember.TeamMemberRole.valueOf(role.toUpperCase());
            TeamMember teamMember = TeamMember.builder()
                    .team(team)
                    .user(user)
                    .role(memberRole)
                    .build();
            teamMemberRepository.save(teamMember);
            log.info("User {} added to team: {} with role: {}", userId, teamId, role);
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid team member role: " + role);
        }
    }

    public void removeTeamMember(Long teamId, Long userId) {
        List<TeamMember> members = teamMemberRepository.findMembersByTeamId(teamId);
        TeamMember memberToRemove = members.stream()
                .filter(tm -> tm.getUser().getId().equals(userId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("TeamMember", "userId", userId));

        teamMemberRepository.delete(memberToRemove);
        log.info("User {} removed from team: {}", userId, teamId);
    }

    public List<User> getTeamMembers(Long teamId) {
        return teamMemberRepository.findMembersByTeamId(teamId).stream()
                .map(TeamMember::getUser)
                .collect(Collectors.toList());
    }

    public List<TeamDTO> searchTeams(String searchTerm) {
        return teamRepository.searchTeams(searchTerm).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private TeamDTO convertToDTO(Team team) {
        return TeamDTO.builder()
                .id(team.getId())
                .name(team.getName())
                .description(team.getDescription())
                .teamLeadId(team.getTeamLead().getId())
                .teamLeadName(team.getTeamLead().getFirstName() + " " + team.getTeamLead().getLastName())
                .status(team.getStatus().toString())
                .createdAt(team.getCreatedAt())
                .updatedAt(team.getUpdatedAt())
                .build();
    }
}
