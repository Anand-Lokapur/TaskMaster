package com.taskmaster.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationDTO {

    private Long id;
    private Long userId;
    private String type;
    private Long taskId;
    private String message;
    private Boolean isRead;
    private LocalDateTime createdAt;
    private Boolean isDeleted;
}
