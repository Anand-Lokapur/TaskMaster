package com.taskmaster.service;

import com.taskmaster.dto.NotificationDTO;
import com.taskmaster.exception.ResourceNotFoundException;
import com.taskmaster.model.Notification;
import com.taskmaster.model.Task;
import com.taskmaster.model.User;
import com.taskmaster.repository.NotificationRepository;
import com.taskmaster.repository.TaskRepository;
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
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final TaskRepository taskRepository;
    private final UserService userService;

    public NotificationDTO createNotification(Long userId, String type, Long taskId, String message) {
        User user = userService.getUserById(userId);
        
        Task task = null;
        if (taskId != null) {
            task = taskRepository.findById(taskId)
                    .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));
        }

        Notification notification = Notification.builder()
                .user(user)
                .type(Notification.NotificationType.valueOf(type))
                .task(task)
                .message(message)
                .isRead(false)
                .isDeleted(false)
                .createdAt(LocalDateTime.now())
                .build();

        Notification savedNotification = notificationRepository.save(notification);
        log.info("Notification created for user: {}", userId);
        return convertToDTO(savedNotification);
    }

    public NotificationDTO getNotificationById(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", "id", id));
        return convertToDTO(notification);
    }

    public NotificationDTO markAsRead(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", "id", id));

        notification.setIsRead(true);
        Notification updatedNotification = notificationRepository.save(notification);
        log.info("Notification marked as read: {}", id);
        return convertToDTO(updatedNotification);
    }

    public void deleteNotification(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", "id", id));

        notification.setIsDeleted(true);
        notificationRepository.save(notification);
        log.info("Notification deleted: {}", id);
    }

    public List<NotificationDTO> getNotificationsByUserId(Long userId) {
        return notificationRepository.findNotificationsByUserId(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<NotificationDTO> getUnreadNotifications(Long userId) {
        return notificationRepository.findUnreadNotifications(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Long getUnreadNotificationCount(Long userId) {
        return notificationRepository.countUnreadNotifications(userId);
    }

    public void markAllAsRead(Long userId) {
        List<Notification> unreadNotifications = notificationRepository.findUnreadNotifications(userId);
        unreadNotifications.forEach(notification -> notification.setIsRead(true));
        notificationRepository.saveAll(unreadNotifications);
        log.info("All notifications marked as read for user: {}", userId);
    }

    private NotificationDTO convertToDTO(Notification notification) {
        return NotificationDTO.builder()
                .id(notification.getId())
                .userId(notification.getUser().getId())
                .type(notification.getType().toString())
                .taskId(notification.getTask() != null ? notification.getTask().getId() : null)
                .message(notification.getMessage())
                .isRead(notification.getIsRead())
                .createdAt(notification.getCreatedAt())
                .isDeleted(notification.getIsDeleted())
                .build();
    }
}
