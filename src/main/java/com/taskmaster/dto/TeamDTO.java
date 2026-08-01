package com.taskmaster.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeamDTO {

    private Long id;

    @NotBlank(message = "Team name is required")
    private String name;

    private String description;

    private Long teamLeadId;
    private String teamLeadName;

    private String status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
