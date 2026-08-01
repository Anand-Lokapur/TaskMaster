package com.taskmaster.repository;

import com.taskmaster.model.Comment;
import com.taskmaster.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    @Query("SELECT c FROM Comment c WHERE c.task.id = :taskId AND c.isDeleted = false ORDER BY c.createdAt DESC")
    List<Comment> findCommentsByTaskId(@Param("taskId") Long taskId);

    List<Comment> findByTask(Task task);

    @Query("SELECT c FROM Comment c WHERE c.user.id = :userId AND c.isDeleted = false")
    List<Comment> findCommentsByUserId(@Param("userId") Long userId);
}
