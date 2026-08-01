package com.taskmaster.service;

import com.taskmaster.dto.CommentDTO;
import com.taskmaster.exception.ResourceNotFoundException;
import com.taskmaster.model.Comment;
import com.taskmaster.model.Task;
import com.taskmaster.model.User;
import com.taskmaster.repository.CommentRepository;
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
public class CommentService {

    private final CommentRepository commentRepository;
    private final TaskRepository taskRepository;
    private final UserService userService;
    private final NotificationService notificationService;

    public CommentDTO addComment(Long taskId, CommentDTO commentDTO, Long userId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));
        User user = userService.getUserById(userId);

        Comment comment = Comment.builder()
                .task(task)
                .user(user)
                .content(commentDTO.getContent())
                .isDeleted(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Comment savedComment = commentRepository.save(comment);

        // Notify task assignee and creator
        if (task.getAssignedTo() != null && !task.getAssignedTo().getId().equals(userId)) {
            notificationService.createNotification(task.getAssignedTo().getId(), "COMMENT_ADDED",
                    taskId, "New comment on task '" + task.getTitle() + "'");
        }
        if (!task.getCreatedByUser().getId().equals(userId)) {
            notificationService.createNotification(task.getCreatedByUser().getId(), "COMMENT_ADDED",
                    taskId, "New comment on task '" + task.getTitle() + "'");
        }

        log.info("Comment added to task: {}", taskId);
        return convertToDTO(savedComment);
    }

    public CommentDTO getCommentById(Long id) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", id));
        return convertToDTO(comment);
    }

    public CommentDTO updateComment(Long id, CommentDTO commentDTO) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", id));

        if (commentDTO.getContent() != null) {
            comment.setContent(commentDTO.getContent());
        }

        comment.setUpdatedAt(LocalDateTime.now());
        Comment updatedComment = commentRepository.save(comment);
        log.info("Comment updated: {}", id);
        return convertToDTO(updatedComment);
    }

    public void deleteComment(Long id) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", id));
        comment.setIsDeleted(true);
        comment.setUpdatedAt(LocalDateTime.now());
        commentRepository.save(comment);
        log.info("Comment deleted: {}", id);
    }

    public List<CommentDTO> getCommentsByTaskId(Long taskId) {
        return commentRepository.findCommentsByTaskId(taskId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<CommentDTO> getCommentsByUserId(Long userId) {
        return commentRepository.findCommentsByUserId(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private CommentDTO convertToDTO(Comment comment) {
        return CommentDTO.builder()
                .id(comment.getId())
                .taskId(comment.getTask().getId())
                .userId(comment.getUser().getId())
                .userName(comment.getUser().getFirstName() + " " + comment.getUser().getLastName())
                .content(comment.getContent())
                .createdAt(comment.getCreatedAt())
                .updatedAt(comment.getUpdatedAt())
                .isDeleted(comment.getIsDeleted())
                .build();
    }
}
